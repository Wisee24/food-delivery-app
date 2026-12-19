package mk.ukim.finki.fooddeliverybackend.dto.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import mk.ukim.finki.fooddeliverybackend.model.domain.Dish;
import mk.ukim.finki.fooddeliverybackend.model.domain.Restaurant;

public record CreateDishDto(
        @NotBlank String name,
        String description,
        @NotNull @Positive Double price,
        @NotNull @PositiveOrZero Integer quantity,
        @NotNull @Positive Long restaurantId
) {

    @JsonIgnore
    @AssertTrue(message = "price must be finite")
    public boolean isFinitePrice() {
        return price == null || Double.isFinite(price);
    }

    public Dish toDish(Restaurant restaurant) {
        return new Dish(
                name,
                description,
                price,
                quantity,
                restaurant
        );
    }

}
