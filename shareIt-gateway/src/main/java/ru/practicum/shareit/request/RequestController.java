package ru.practicum.shareit.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.request.dto.ItemRequestCreateDto;

@RestController
@RequestMapping(path = "/requests")
@RequiredArgsConstructor
@Validated
public class RequestController {

    private final RequestClient requestClient;

    @PostMapping
    public ResponseEntity<Object> addRequest(
            @RequestBody @Valid ItemRequestCreateDto itemRequestDto,
            @RequestHeader("X-Sharer-User-Id") @Positive Long userId) {
        return requestClient.addRequest(itemRequestDto, userId);
    }

    @GetMapping
    public ResponseEntity<Object> getRequestsByUser(
            @RequestHeader("X-Sharer-User-Id") @Positive Long userId) {
        return requestClient.getRequestsByUser(userId);
    }

    @GetMapping("/all")
    public ResponseEntity<Object> getOthersRequests(
            @RequestHeader("X-Sharer-User-Id") @Positive Long userId) {
        return requestClient.getOthersRequests(userId);
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<Object> getRequestInfo(
            @PathVariable @Positive Long requestId) {
        return requestClient.getRequestInfo(requestId);
    }
}