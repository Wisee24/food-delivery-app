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
class OrderApiTest {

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
    }

    private String bearer() {
        return "Bearer " + customerToken;
    }

    @Test
    @Order(1)
    void getPendingOrderCreatesNewEmptyPendingOrder() throws Exception {
        mockMvc.perform(get("/api/orders/pending").header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testcustomer"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.dishes", empty()));
        assertThat(orderRepository.findByUserAndStatus(customer, OrderStatus.PENDING)).isPresent();
        mockMvc.perform(get("/api/orders/pending").header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dishes", empty()));
        assertThat(orderRepository.count()).isEqualTo(1);
    }

    @Test
    @Order(17)
    void simultaneousFirstLoadsShareOnePendingOrder() throws Exception {
        int clients = 4;
        CyclicBarrier start = new CyclicBarrier(clients);
        try (var pool = Executors.newFixedThreadPool(clients)) {
            var requests = new java.util.ArrayList<java.util.concurrent.Future<Void>>();
            for (int i = 0; i < clients; i++) {
                requests.add(pool.submit(() -> {
                    start.await(5, TimeUnit.SECONDS);
                    mockMvc.perform(get("/api/orders/pending").header("Authorization", bearer()))
                            .andExpect(status().isOk())
                            .andExpect(jsonPath("$.status").value("PENDING"));
                    return null;
                }));
            }
            for (var request : requests) request.get(15, TimeUnit.SECONDS);
        }
        assertThat(orderRepository.count()).isEqualTo(1);
        mockMvc.perform(post("/api/dishes/" + dish.getId() + "/add-to-order")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dishes", hasSize(1)));
        assertThat(orderRepository.count()).isEqualTo(1);
        assertThat(dishRepository.findById(dish.getId()).orElseThrow().getQuantity()).isEqualTo(4);
    }

    @Test
    @Order(2)
    void addDishToOrderReturns200AndDecrementsQuantity() throws Exception {
        mockMvc.perform(post("/api/dishes/" + dish.getId() + "/add-to-order")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.dishes", hasSize(1)))
                .andExpect(jsonPath("$.dishes[0].name").value("Pizza"));
        assertThat(dishRepository.findById(dish.getId()).get().getQuantity()).isEqualTo(4);
    }

    @Test
    @Order(3)
    void addOutOfStockDishToOrderReturns400() throws Exception {
        mockMvc.perform(post("/api/dishes/" + outOfStockDish.getId() + "/add-to-order")
                    .header("Authorization", bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
        assertThat(dishRepository.findById(outOfStockDish.getId()).orElseThrow().getQuantity()).isZero();
        mockMvc.perform(get("/api/orders/pending").header("Authorization", bearer()))
                .andExpect(jsonPath("$.dishes", empty()));
    }

    @Test
    @Order(4)
    void addNonExistingDishToOrderReturns404() throws Exception {
        mockMvc.perform(post("/api/dishes/999999/add-to-order")
                        .header("Authorization", bearer()))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(5)
    void removeDishFromOrderReturns200AndIncrementsQuantity() throws Exception {
        mockMvc.perform(post("/api/dishes/" + dish.getId() + "/add-to-order")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/dishes/" + dish.getId() + "/remove-from-order")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dishes", empty()));
        assertThat(dishRepository.findById(dish.getId()).get().getQuantity()).isEqualTo(5);
    }

    @Test
    @Order(6)
    void confirmOrderWithDishesReturns200Confirmed() throws Exception {
        mockMvc.perform(post("/api/dishes/" + dish.getId() + "/add-to-order")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/orders/pending/confirm").header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @Order(7)
    void confirmEmptyOrderReturns400() throws Exception {
        mockMvc.perform(get("/api/orders/pending").header("Authorization", bearer()))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/orders/pending/confirm").header("Authorization", bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
        assertThat(orderRepository.findByUserAndStatus(customer, OrderStatus.PENDING)).isPresent();
    }

    @Test
    @Order(8)
    void cancelOrderWithDishesReturns200Canceled() throws Exception {
        mockMvc.perform(post("/api/dishes/" + dish.getId() + "/add-to-order")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/dishes/" + dish.getId() + "/add-to-order")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk());
        assertThat(dishRepository.findById(dish.getId()).orElseThrow().getQuantity()).isEqualTo(3);

        mockMvc.perform(put("/api/orders/pending/cancel").header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELED"));

        assertThat(dishRepository.findById(dish.getId()).orElseThrow().getQuantity()).isEqualTo(5);
    }

    @Test
    @Order(9)
    void cancelEmptyOrderReturns400() throws Exception {
        mockMvc.perform(get("/api/orders/pending").header("Authorization", bearer()))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/orders/pending/cancel").header("Authorization", bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
        assertThat(orderRepository.findByUserAndStatus(customer, OrderStatus.PENDING)).isPresent();
    }

    @Test
    @Order(10)
    void unauthenticatedOrderAccessReturns401() throws Exception {
        mockMvc.perform(get("/api/orders/pending"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(11)
    void confirmOrderWhenNoPendingOrderReturns404() throws Exception {
        mockMvc.perform(put("/api/orders/pending/confirm").header("Authorization", bearer()))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(12)
    void cancelOrderWhenNoPendingOrderReturns404() throws Exception {
        mockMvc.perform(put("/api/orders/pending/cancel").header("Authorization", bearer()))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(13)
    void addDishWithQuantityOneSucceedsThenNextAddReturns400() throws Exception {
        Dish lastOne = dishRepository.save(new Dish("Last Slice", "Only 1 left", 4.0, 1, dish.getRestaurant()));

        mockMvc.perform(post("/api/dishes/" + lastOne.getId() + "/add-to-order")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dishes", hasSize(1)));
        assertThat(dishRepository.findById(lastOne.getId()).orElseThrow().getQuantity()).isZero();

        mockMvc.perform(post("/api/dishes/" + lastOne.getId() + "/add-to-order")
                    .header("Authorization", bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
        assertThat(dishRepository.findById(lastOne.getId()).orElseThrow().getQuantity()).isZero();
        mockMvc.perform(get("/api/orders/pending").header("Authorization", bearer()))
                .andExpect(jsonPath("$.dishes", hasSize(1)));
    }

    @Test
    @Order(14)
    void removeDishNotInOrderLeavesStockUnchanged_DEF01() throws Exception {
        mockMvc.perform(post("/api/dishes/" + dish.getId() + "/remove-from-order")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dishes", empty()));
        assertThat(dishRepository.findById(dish.getId()).orElseThrow().getQuantity()).isEqualTo(5);
    }

    @Test
    @Order(15)
    void addSameDishTwiceCreatesDuplicateOrderEntries_DEF07() throws Exception {
        mockMvc.perform(post("/api/dishes/" + dish.getId() + "/add-to-order")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/dishes/" + dish.getId() + "/add-to-order")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dishes", hasSize(2)));
        assertThat(dishRepository.findById(dish.getId()).orElseThrow().getQuantity()).isEqualTo(3);
    }

    @Test
    @Order(16)
    void ownerCanAccessOrderEndpointDueToRoleHierarchy() throws Exception {
        User owner = userRepository.save(new User("testowner", "pass",
                "Test", "Owner", "owner@email.com", Role.ROLE_OWNER));
        String ownerToken = jwtHelper.generateToken(owner);

        mockMvc.perform(get("/api/orders/pending")
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testowner"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }
}
