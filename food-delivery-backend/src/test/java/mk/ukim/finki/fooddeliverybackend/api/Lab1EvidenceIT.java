package mk.ukim.finki.fooddeliverybackend.api;

import mk.ukim.finki.fooddeliverybackend.helpers.JwtHelper;
import mk.ukim.finki.fooddeliverybackend.model.domain.Restaurant;
import mk.ukim.finki.fooddeliverybackend.model.domain.User;
import mk.ukim.finki.fooddeliverybackend.repository.DishRepository;
import mk.ukim.finki.fooddeliverybackend.model.enums.Role;
import mk.ukim.finki.fooddeliverybackend.repository.RestaurantRepository;
import mk.ukim.finki.fooddeliverybackend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// Additional live HTTP checks, separate from the MockMvc suite.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.address=127.0.0.1")
@ActiveProfiles("test")
class Lab1EvidenceIT {
    @Autowired private TestRestTemplate http;
    @Autowired private JwtHelper jwt;
    @Autowired private UserRepository users;
    @Autowired private RestaurantRepository restaurants;
    @Autowired private DishRepository dishes;

    private HttpHeaders headers(Role role) {
        String name = "lab1" + java.util.UUID.randomUUID().toString().substring(0, 10);
        User user = users.save(new User(name, "fixture", "Lab", "One",
                name + "@example.com", role));
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(jwt.generateToken(user));
        return headers;
    }

    @Test
    void tc15_blankRestaurantNameReturns400WithoutSaving() {
        var owner = headers(Role.ROLE_OWNER);
        long before = restaurants.count();
        for (var body : List.of(
                Map.of("name", "", "description", "missing name"),
                Map.of("name", "  ", "description", "spaces"),
                Map.of("description", "no name field"))) {
            var result = http.postForEntity("/api/restaurants/add",
                    new HttpEntity<>(body, owner), String.class);
            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(restaurants.count()).isEqualTo(before);
        }
    }

    @Test
    void tc38_missingDishRemovalReturns404() {
        var result = http.postForEntity("/api/dishes/999999/remove-from-order",
                new HttpEntity<Void>(headers(Role.ROLE_CUSTOMER)), String.class);
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void missingCredentialsAndInvalidEmailReturn400WithoutSaving() {
        long before = users.count();
        for (var input : List.of(Map.of("username", "missing"),
                Map.of("username", "  ", "password", "sample"),
                Map.of("username", "test", "password", "  "),
                Map.of("password", "sample"))) {
            for (String endpoint : List.of("login", "register")) {
                var response = http.postForEntity("/api/user/" + endpoint, input, String.class);
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                assertThat(response.getBody()).contains("\"message\"").doesNotContain("sample");
            }
        }
        for (String address : List.of("invalid", "missing@domain", "name@.org")) {
            var input = Map.of("username", "badmail", "password", "sample", "email", address);
            assertThat(http.postForEntity("/api/user/register", input, String.class).getStatusCode())
                    .isEqualTo(HttpStatus.BAD_REQUEST);
        }
        assertThat(users.count()).isEqualTo(before);
    }

    @Test
    void invalidDishWritesAreRejectedAndZeroStockIsAllowed() {
        var owner = headers(Role.ROLE_OWNER);
        var restaurant = restaurants.save(new Restaurant("Test kitchen", "Fixture"));
        var valid = Map.<String, Object>of("name", "Soup", "description", "Fixture",
                "quantity", 0, "price", 3.5, "restaurantId", restaurant.getId());
        long before = dishes.count();
        var created = http.postForEntity("/api/dishes/add", new HttpEntity<>(valid, owner), Map.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.OK);
        long id = ((Number) created.getBody().get("id")).longValue();
        for (var entry : Map.<String, List<?>>of(
                "name", List.of(" ", ""),
                "quantity", List.of(-1, 1.5),
                "price", List.of(0, -1, "NaN", "Infinity"),
                "restaurantId", List.of(0, -1)).entrySet()) {
            var input = new HashMap<>(valid);
            input.remove(entry.getKey());
            rejectDishWrite(input, owner, id);
            for (var value : entry.getValue()) {
                input.put(entry.getKey(), value);
                rejectDishWrite(input, owner, id);
            }
        }
        assertThat(dishes.count()).isEqualTo(before + 1);
        var dish = dishes.findById(id).orElseThrow();
        assertThat(dish.getName()).isEqualTo("Soup");
        assertThat(dish.getQuantity()).isZero();
        assertThat(dish.getPrice()).isEqualTo(3.5);
    }

    private void rejectDishWrite(Map<String, Object> input, HttpHeaders owner, long id) {
        var request = new HttpEntity<>(input, owner);
        assertThat(http.postForEntity("/api/dishes/add", request, String.class).getStatusCode())
                .as("create %s", input).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(http.exchange("/api/dishes/" + id + "/edit", HttpMethod.PUT, request, String.class)
                .getStatusCode()).as("update %s", input).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void malformedJsonAndInvalidRestaurantEditReturn400() {
        var owner = headers(Role.ROLE_OWNER);
        owner.setContentType(MediaType.APPLICATION_JSON);
        var invalid = http.postForEntity("/api/restaurants/add", new HttpEntity<>("{", owner), String.class);
        assertThat(invalid.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(invalid.getBody()).contains("Invalid request format");
        var existing = restaurants.save(new Restaurant("Original", "Fixture"));
        var blank = new HttpEntity<>(Map.of("name", " "), owner);
        var response = http.exchange("/api/restaurants/" + existing.getId() + "/edit",
                HttpMethod.PUT, blank, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(restaurants.findById(existing.getId()).orElseThrow().getName()).isEqualTo("Original");
    }
}
