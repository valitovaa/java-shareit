package ru.practicum.shareit.request;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.service.ItemRequestService;

import java.util.List;


@RestController
@RequestMapping(path = "/requests")
@RequiredArgsConstructor
public class ItemRequestController {

    private final ItemRequestService itemRequestService;

    @PostMapping
    public ItemRequestDto addRequest(
            @RequestBody ItemRequestDto itemRequestDto,
            @RequestHeader("X-Sharer-User-Id") Long userId
    ) {

        return itemRequestService.addRequest(userId, itemRequestDto);

    }

    @GetMapping
    public List<ItemRequestDto> getRequestsByUser(
            @RequestHeader("X-Sharer-User-Id") Long userId
    ) {
        return itemRequestService.getRequestsByUser(userId);
    }

    @GetMapping("/all")
    public List<ItemRequestDto> getOthersRequests(
            @RequestHeader("X-Sharer-User-Id") Long userId
    ) {
        return itemRequestService.getOthersRequests(userId);
    }

    @GetMapping("{requestId}")
    public ItemRequestDto getRequestInfo(
            @PathVariable Long requestId
    ) {
        return itemRequestService.getRequestInfo(requestId);
    }

}
