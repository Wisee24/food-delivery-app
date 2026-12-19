package mk.ukim.finki.fooddeliverybackend.dto.domain;

import jakarta.validation.constraints.NotBlank;

public record LoginUserRequestDto(
        @NotBlank String username,
        @NotBlank String password
) {
}
