package ru.practicum.shareit.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserUpdateRequestDto {

    @Pattern(regexp = ".*\\S.*", message = "Имя не может быть пустым")
    private String name;

    @Email(message = "Некорректный email")
    @Pattern(regexp = ".*\\S.*", message = "Email не может быть пустым")
    private String email;
}