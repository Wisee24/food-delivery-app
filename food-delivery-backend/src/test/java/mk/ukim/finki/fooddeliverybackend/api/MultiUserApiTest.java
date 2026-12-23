package mk.ukim.finki.fooddeliverybackend.api;

import mk.ukim.finki.fooddeliverybackend.helpers.JwtHelper;
import mk.ukim.finki.fooddeliverybackend.model.domain.Dish;
import mk.ukim.finki.fooddeliverybackend.model.domain.Restaurant;
import mk.ukim.finki.fooddeliverybackend.model.domain.User;
import mk.ukim.finki.fooddeliverybackend.model.enums.OrderStatus;
import mk.ukim.finki.fooddeliverybackend.model.enums.Role;
import mk.ukim.finki.fooddeliverybackend.repository.DishRepository;
import mk.ukim.finki.fooddeliverybackend.repository.OrderRepository;
import mk.ukim.finki.fooddeliverybackend.repository.RestaurantRepository;
import mk.ukim.finki.fooddeliverybackend.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MultiUserApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtHelper jwtHelper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private OrderRepository orderRepository;

    private User customer;
    private Dish dish;
    private Dish outOfStockDish;
    private String customerToken;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        dishRepository.deleteAll();
        restaurantRepository.deleteAll();
        userRepository.deleteAll();
        customer = userRepository.save(new User("testcustomer", "pass",
                "Test", "Customer", "customer@email.com", Role.ROLE_CUSTOMER));
        Restaurant restaurant = restaurantRepository.save(new Restaurant("Test Restaurant", "desc"));
        dish = dishRepository.save(new Dish("Pizza", "Cheesy pizza", 10.0, 5, restaurant));
        outOfStockDish = dishRepository.save(new Dish("Sold Out Dish", "Not available", 5.0, 0, restaurant));
        customerToken = jwtHelper.generateToken(customer);
        add = "/api/dishes/" + dish.getId() + "/add-to-order";
        otherUsers();
    }

    private String bearer() {
        return "Bearer " + customerToken;
    }

    private String second;
    private String owner;
    private String add;
    private static final String PENDING = "/api/orders/pending";

    void otherUsers() {
        second = token("other", Role.ROLE_CUSTOMER);
        owner = token("cook", Role.ROLE_OWNER);
    }

    private String token(String name, Role role) {
        return "Bearer " + jwtHelper.generateToken(userRepository.save(
                new User(name, "unused", name, name, name + "@example.test", role)));
    }

    private java.util.List<Integer> race(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder... inputs)
            throws Exception {
        var start = new CyclicBarrier(inputs.length);
        try (var pool = Executors.newFixedThreadPool(inputs.length)) {
            var tasks = new java.util.ArrayList<java.util.concurrent.Future<Integer>>();
            for (var input : inputs) {
                tasks.add(pool.submit(() -> {
                    start.await(8, TimeUnit.SECONDS);
                    return mockMvc.perform(input).andReturn().getResponse().getStatus();
                }));
            }
            var codes = new java.util.ArrayList<Integer>();
            for (var task : tasks) codes.add(task.get(15, TimeUnit.SECONDS));
            return codes;
        }
    }

    private int stock() {
        return dishRepository.findById(dish.getId()).orElseThrow().getQuantity();
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder reserve(String token) {
        return post(add).header("Authorization", token);
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder edit(String token, Long version) {
        return put("/api/dishes/" + dish.getId() + "/edit").header("Authorization", token)
                .header("If-Match", "\"" + version + "\"").contentType("application/json")
                .content("""
                    {"name":"Pizza","description":"Updated","price":12,"quantity":5,"restaurantId":%d}
                    """.formatted(dish.getRestaurant().getId()));
    }

    @Test
    void mu02_onlyOneLastPortion() throws Exception {
        dish.setQuantity(1);
        dishRepository.saveAndFlush(dish);
        assertThat(race(reserve(bearer()), reserve(second))).containsExactlyInAnyOrder(200, 400);
        assertThat(stock()).isZero();
        assertThat(orderRepository.count()).isOne();
    }

    @Test
    void mu03_twoCustomersReserveTwoPortions() throws Exception {
        assertThat(race(reserve(bearer()), reserve(second))).containsOnly(200);
        assertThat(stock()).isEqualTo(3);
        assertThat(orderRepository.count()).isEqualTo(2);
    }

    @Test
    void mu04_cancelPreservesOtherCart() throws Exception {
        mockMvc.perform(reserve(bearer())).andExpect(status().isOk());
        mockMvc.perform(reserve(second)).andExpect(status().isOk());
        mockMvc.perform(put(PENDING + "/cancel").header("Authorization", bearer())).andExpect(status().isOk());
        mockMvc.perform(get(PENDING).header("Authorization", second))
                .andExpect(jsonPath("$.username").value("other")).andExpect(jsonPath("$.dishes", hasSize(1)));
        assertThat(stock()).isEqualTo(4);
    }

    @Test
    void mu05_ignoresAnotherIdentityAndDeniesDirectOrderLookup() throws Exception {
        mockMvc.perform(reserve(bearer())).andExpect(status().isOk());
        mockMvc.perform(get(PENDING).param("username", "testcustomer").header("Authorization", second))
                .andExpect(jsonPath("$.username").value("other")).andExpect(jsonPath("$.dishes", empty()));
        mockMvc.perform(get("/api/orders/" + orderRepository.findAll().getFirst().getId())
                .header("Authorization", second)).andExpect(status().isForbidden());
    }

    @Test
    void mu06_ownerEditCannotOverwriteReservation() throws Exception {
        var results = race(reserve(bearer()), edit(owner, dish.getVersion()));
        assertThat(results.get(0)).isEqualTo(200);
        assertThat(results.get(1)).isIn(200, 409);
        assertThat(stock()).isEqualTo(4);
        mockMvc.perform(edit(owner, dish.getVersion())).andExpect(status().isConflict());
        assertThat(stock()).isEqualTo(4);
    }

    @Test
    void mu07_simultaneousCancellation() throws Exception {
        assertThat(race(reserve(bearer()), reserve(second))).containsOnly(200);
        assertThat(race(put(PENDING + "/cancel").header("Authorization", bearer()),
                put(PENDING + "/cancel").header("Authorization", second))).containsOnly(200);
        assertThat(stock()).isEqualTo(5);
    }

    @Test
    void mu10_fourRequestsCannotOversell() throws Exception {
        dish.setQuantity(3);
        dishRepository.saveAndFlush(dish);
        assertThat(race(reserve(bearer()), reserve(second), reserve(bearer()), reserve(second)))
                .containsExactlyInAnyOrder(200, 200, 200, 400);
        assertThat(stock()).isZero();
    }

    @Test
    void mu11_customerCannotEditCatalog() throws Exception {
        mockMvc.perform(edit(second, dish.getVersion())).andExpect(status().isForbidden());
        assertThat(stock()).isEqualTo(5);
    }

    @Test
    void mu12_replayIsScopedToUserAndDish() throws Exception {
        var key = java.util.UUID.randomUUID().toString();
        assertThat(race(reserve(bearer()).header("Idempotency-Key", key),
                reserve(bearer()).header("Idempotency-Key", key))).containsOnly(200);
        assertThat(stock()).isEqualTo(4);
        mockMvc.perform(post("/api/dishes/" + outOfStockDish.getId() + "/add-to-order")
                .header("Authorization", bearer()).header("Idempotency-Key", key)).andExpect(status().isConflict());
        mockMvc.perform(reserve(second).header("Idempotency-Key", key)).andExpect(status().isOk());
        assertThat(stock()).isEqualTo(3);
    }
}
