package ru.practicum.shareit.dal_unit_tests;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.booking.dto.BookingInfoDto;
import ru.practicum.shareit.item.comment.CommentDto;
import ru.practicum.shareit.item.dal.ItemMapper;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.ItemRequestAnswerDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.user.model.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ItemMapperTest {

    @Test
    void constructorShouldCreateMapper() {
        assertNotNull(new ItemMapper());
    }

    @Test
    void mapToDtoShouldMapItemWithRequest() {
        User owner = new User(10L, "Owner", "owner@mail.ru");
        ItemRequest request = new ItemRequest();
        request.setId(5L);

        Item item = new Item();
        item.setId(1L);
        item.setName("Drill");
        item.setDescription("Electric drill");
        item.setAvailable(true);
        item.setOwner(owner);
        item.setRequest(request);

        List<CommentDto> comments = List.of();
        BookingInfoDto lastBooking = new BookingInfoDto(2L, 3L);
        BookingInfoDto nextBooking = new BookingInfoDto(4L, 5L);

        ItemDto result = ItemMapper.map(
                item, comments, lastBooking, nextBooking
        );

        assertAll(
                () -> assertEquals(1L, result.getId()),
                () -> assertEquals("Drill", result.getName()),
                () -> assertEquals("Electric drill", result.getDescription()),
                () -> assertTrue(result.getAvailable()),
                () -> assertEquals(5L, result.getRequestId()),
                () -> assertEquals(comments, result.getComments()),
                () -> assertEquals(lastBooking, result.getLastBooking()),
                () -> assertEquals(nextBooking, result.getNextBooking())
        );
    }

    @Test
    void mapToDtoShouldMapItemWithoutRequest() {
        Item item = new Item();
        item.setId(1L);
        item.setName("Drill");
        item.setDescription("Electric drill");
        item.setAvailable(true);
        item.setRequest(null);

        ItemDto result = ItemMapper.map(item, List.of(), null, null);

        assertNull(result.getRequestId());
    }

    @Test
    void mapToItemShouldMapDto() {
        ItemDto dto = new ItemDto(
                1L,
                "Drill",
                "Electric drill",
                true,
                5L,
                List.of(),
                null,
                null
        );

        Item result = ItemMapper.map(dto);

        assertAll(
                () -> assertEquals(1L, result.getId()),
                () -> assertEquals("Drill", result.getName()),
                () -> assertEquals("Electric drill", result.getDescription()),
                () -> assertTrue(result.getAvailable())
        );
    }

    @Test
    void itemRequestAnswerDtoShouldMapItem() {
        User owner = new User(10L, "Owner", "owner@mail.ru");

        Item item = new Item();
        item.setId(1L);
        item.setName("Drill");
        item.setOwner(owner);

        ItemRequestAnswerDto result = ItemMapper.itemRequestAnswerDto(item);

        assertAll(
                () -> assertEquals(1L, result.getId()),
                () -> assertEquals("Drill", result.getName()),
                () -> assertEquals(10L, result.getOwnerId())
        );
    }
}
