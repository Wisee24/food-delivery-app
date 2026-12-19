package mk.ukim.finki.fooddeliverybackend.dto.domain;

import jakarta.validation.constraints.NotBlank;
import mk.ukim.finki.fooddeliverybackend.model.domain.Restaurant;

public record CreateRestaurantDto(
        @NotBlank String name,
        String description
) {

    public Restaurant toRestaurant() {
        return new Restaurant(name, description);
    }

}
