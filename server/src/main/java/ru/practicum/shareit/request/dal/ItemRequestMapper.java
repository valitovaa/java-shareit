package ru.practicum.shareit.request.dal;

import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.model.User;

import java.util.List;

public class ItemRequestMapper {

    public static ItemRequest map(ItemRequestDto requestDto, User requestor) {

        return new ItemRequest(
                requestDto.getId(),
                requestDto.getDescription(),
                requestor,
                requestDto.getCreated()
        );
    }


    public static ItemRequestDto map(ItemRequest request) {

        return new ItemRequestDto(
                request.getId(),
                request.getDescription(),
                request.getRequestor().getId(),
                request.getCreated(),
                List.of()
        );

    }

    public static List<ItemRequestDto> mapList(List<ItemRequest> requestList) {
        return requestList.stream().map(ItemRequestMapper::map).toList();
    }

}
