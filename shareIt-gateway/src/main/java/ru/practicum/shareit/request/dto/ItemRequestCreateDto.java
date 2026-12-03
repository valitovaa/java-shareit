package ru.practicum.shareit.request.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ItemRequestCreateDto {

    @NotBlank(message = "Описание запроса не может быть пустым")
    private String description;
}