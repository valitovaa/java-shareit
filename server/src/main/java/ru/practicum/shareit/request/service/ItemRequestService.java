package ru.practicum.shareit.request.service;

import jakarta.validation.Valid;
import ru.practicum.shareit.request.dto.ItemRequestDto;

import java.util.List;

public interface ItemRequestService {

    ItemRequestDto addRequest(Long userId, @Valid ItemRequestDto itemRequestDto);

    List<ItemRequestDto> getOthersRequests(Long userId);

    List<ItemRequestDto> getRequestsByUser(Long userId);

    ItemRequestDto getRequestInfo(Long requestId);

}
