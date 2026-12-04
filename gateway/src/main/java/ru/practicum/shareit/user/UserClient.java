package ru.practicum.shareit.user;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import ru.practicum.shareit.client.BaseClient;
import ru.practicum.shareit.user.dto.UserRequestDto;
import ru.practicum.shareit.user.dto.UserUpdateRequestDto;

public class UserClient extends BaseClient {

    private static final String API_PREFIX = "/users";

    public UserClient(RestTemplate rest) {
        super(rest, API_PREFIX);
    }

    public ResponseEntity<Object> findAll() {
        return get("");
    }

    public ResponseEntity<Object> addUser(UserRequestDto userDto) {
        return post("", userDto);
    }

    public ResponseEntity<Object> update(Long userId, UserUpdateRequestDto userDto) {
        return patch("/" + userId, userDto);
    }

    public ResponseEntity<Object> findUserById(Long id) {
        return get("/" + id);
    }

    public ResponseEntity<Object> deleteUser(Long userId) {
        return delete("/" + userId);
    }
}
