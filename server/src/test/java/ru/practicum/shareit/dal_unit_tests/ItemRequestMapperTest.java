package ru.practicum.shareit.dal_unit_tests;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.request.dal.ItemRequestMapper;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ItemRequestMapperTest {

    @Test
    void constructorShouldCreateMapper() {
        assertNotNull(new ItemRequestMapper());
    }

    @Test
    void mapToEntityShouldMapRequestDto() {
        LocalDateTime created = LocalDateTime.of(2026, 12, 4, 10, 0);
        User requestor = new User(1L, "User", "user@mail.ru");

        ItemRequestDto dto = new ItemRequestDto(
                2L,
                "Need a drill",
                1L,
                created,
                List.of()
        );

        ItemRequest result = ItemRequestMapper.map(dto, requestor);

        assertAll(
                () -> assertEquals(2L, result.getId()),
                () -> assertEquals("Need a drill", result.getDescription()),
                () -> assertEquals(requestor, result.getRequestor()),
                () -> assertEquals(created, result.getCreated())
        );
    }

    @Test
    void mapToDtoShouldMapRequest() {
        LocalDateTime created = LocalDateTime.of(2026, 12, 4, 10, 0);
        User requestor = new User(1L, "User", "user@mail.ru");

        ItemRequest request = new ItemRequest(
                2L,
                "Need a drill",
                requestor,
                created
        );

        ItemRequestDto result = ItemRequestMapper.map(request);

        assertAll(
                () -> assertEquals(2L, result.getId()),
                () -> assertEquals("Need a drill", result.getDescription()),
                () -> assertEquals(1L, result.getRequestorId()),
                () -> assertEquals(created, result.getCreated()),
                () -> assertNotNull(result.getItems()),
                () -> assertTrue(result.getItems().isEmpty())
        );
    }

    @Test
    void mapListShouldReturnMappedRequests() {
        User requestor = new User(1L, "User", "user@mail.ru");

        ItemRequest first = new ItemRequest(
                2L, "First request", requestor, LocalDateTime.now()
        );
        ItemRequest second = new ItemRequest(
                3L, "Second request", requestor, LocalDateTime.now()
        );

        List<ItemRequestDto> result = ItemRequestMapper.mapList(
                List.of(first, second)
        );

        assertAll(
                () -> assertEquals(2, result.size()),
                () -> assertEquals(2L, result.get(0).getId()),
                () -> assertEquals("First request", result.get(0).getDescription()),
                () -> assertEquals(3L, result.get(1).getId()),
                () -> assertEquals("Second request", result.get(1).getDescription())
        );
    }

    @Test
    void mapListShouldReturnEmptyListForEmptyInput() {
        List<ItemRequestDto> result = ItemRequestMapper.mapList(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
