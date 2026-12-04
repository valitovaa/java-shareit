package ru.practicum.shareit.request;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import ru.practicum.shareit.client.BaseClient;
import ru.practicum.shareit.request.dto.ItemRequestCreateDto;

public class RequestClient extends BaseClient {

    private static final String API_PREFIX = "/requests";

    public RequestClient(RestTemplate rest) {
        super(rest, API_PREFIX);
    }

    public ResponseEntity<Object> addRequest(
            ItemRequestCreateDto itemRequestDto,
            Long userId) {
        return post("", userId, itemRequestDto);
    }

    public ResponseEntity<Object> getRequestsByUser(Long userId) {
        return get("", userId);
    }

    public ResponseEntity<Object> getOthersRequests(Long userId) {
        return get("/all", userId);
    }

    public ResponseEntity<Object> getRequestInfo(Long requestId) {
        return get("/" + requestId);
    }
}
