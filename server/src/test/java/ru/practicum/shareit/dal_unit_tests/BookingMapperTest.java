package ru.practicum.shareit.dal_unit_tests;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.booking.dal.BookingMapper;
import ru.practicum.shareit.booking.dto.BookingInfoDto;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.user.model.User;

import static org.junit.jupiter.api.Assertions.*;

class BookingMapperTest {

    @Test
    void constructorShouldCreateMapper() {
        assertNotNull(new BookingMapper());
    }

    @Test
    void mapToInfoShouldReturnNullForNullBooking() {
        assertNull(BookingMapper.mapToInfo(null));
    }

    @Test
    void mapToInfoShouldMapBooking() {
        User booker = new User(10L, "Booker", "booker@mail.ru");

        Booking booking = new Booking();
        booking.setId(1L);
        booking.setBooker(booker);

        BookingInfoDto result = BookingMapper.mapToInfo(booking);

        assertAll(
                () -> assertEquals(1L, result.getId()),
                () -> assertEquals(10L, result.getBookerId())
        );
    }
}
