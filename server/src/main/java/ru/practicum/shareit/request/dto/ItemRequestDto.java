package ru.practicum.shareit.request.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Setter;
import ru.practicum.shareit.item.dto.ItemRequestAnswerDto;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@Setter
public class ItemRequestDto {

    Long id;
    String description;
    Long requestorId;
    LocalDateTime created;
    private List<ItemRequestAnswerDto> items;

}
