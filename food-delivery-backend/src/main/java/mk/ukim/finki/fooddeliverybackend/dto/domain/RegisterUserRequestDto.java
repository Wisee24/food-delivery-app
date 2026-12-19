package mk.ukim.finki.fooddeliverybackend.dto.domain;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import mk.ukim.finki.fooddeliverybackend.model.domain.User;

public record RegisterUserRequestDto(
        @NotBlank String username,
        @NotBlank String password,
        String name,
        String surname,
        @Email(regexp = ".+@.+[.].+") String email
) {

    public User toUser() {
        return new User(username, password, name, surname, email);
    }

}
