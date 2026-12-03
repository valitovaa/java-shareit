package ru.practicum.shareit.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.BookingController;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingState;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.service.BookingService;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.model.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    private Booking createBooking() {
        User owner = new User(1L, "Иван", "ivan@mail.ru");
        User booker = new User(2L, "Анна", "anna@mail.ru");

        Item item = new Item();
        item.setId(10L);
        item.setName("Дрель");
        item.setOwner(owner);

        Booking booking = new Booking();
        booking.setId(100L);
        booking.setStart(LocalDateTime.of(2026, 12, 10, 10, 0));
        booking.setEnd(LocalDateTime.of(2026, 12, 11, 10, 0));
        booking.setStatus(BookingStatus.WAITING);
        booking.setItem(item);
        booking.setBooker(booker);

        return booking;
    }

    @Test
    void createBooking_shouldCreateBooking() throws Exception {
        Booking booking = createBooking();

        when(bookingService.createBooking(any(Booking.class), eq(10L), eq(2L)))
                .thenReturn(booking);

        mockMvc.perform(post("/bookings")
                        .header("X-Sharer-User-Id", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "itemId": 10,
                                    "start": "2026-12-10T10:00:00",
                                    "end": "2026-12-11T10:00:00"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(jsonPath("$.booker.id").value(2))
                .andExpect(jsonPath("$.item.id").value(10))
                .andExpect(jsonPath("$.item.name").value("Дрель"));

        verify(bookingService).createBooking(
                argThat(b -> b.getStart().equals(booking.getStart())
                        && b.getEnd().equals(booking.getEnd())),
                eq(10L),
                eq(2L)
        );
    }

    @Test
    void bookingApproval_shouldApproveBooking() throws Exception {
        Booking booking = createBooking();
        booking.setStatus(BookingStatus.APPROVED);

        when(bookingService.bookingApproval(100L, 1L, true))
                .thenReturn(booking);

        mockMvc.perform(patch("/bookings/100")
                        .header("X-Sharer-User-Id", 1L)
                        .param("approved", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.status").value("APPROVED"));

        verify(bookingService).bookingApproval(100L, 1L, true);
    }

    @Test
    void getBookingInfo_shouldReturnBooking() throws Exception {
        Booking booking = createBooking();

        when(bookingService.getBookingInfo(100L, 2L)).thenReturn(booking);

        mockMvc.perform(get("/bookings/100")
                        .header("X-Sharer-User-Id", 2L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(jsonPath("$.booker.id").value(2))
                .andExpect(jsonPath("$.item.name").value("Дрель"));

        verify(bookingService).getBookingInfo(100L, 2L);
    }

    @Test
    void getUserBookingsByState_shouldReturnBookings() throws Exception {
        Booking booking = createBooking();

        when(bookingService.getBookings(2L, BookingState.ALL, 0, 10))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/bookings")
                        .header("X-Sharer-User-Id", 2L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(100))
                .andExpect(jsonPath("$[0].status").value("WAITING"));

        verify(bookingService).getBookings(2L, BookingState.ALL, 0, 10);
    }

    @Test
    void getBookingsByOwner_shouldReturnBookings() throws Exception {
        Booking booking = createBooking();

        when(bookingService.getBookingsByOwner(1L, BookingState.ALL, 0, 10))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/bookings/owner")
                        .header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(100))
                .andExpect(jsonPath("$[0].item.id").value(10));

        verify(bookingService).getBookingsByOwner(
                1L, BookingState.ALL, 0, 10);
    }

    @Test
    void getUserBookingsByState_shouldPassCustomParameters() throws Exception {
        Booking booking = createBooking();

        when(bookingService.getBookings(2L, BookingState.WAITING, 5, 20))
                .thenReturn(List.of(booking));

        mockMvc.perform(get("/bookings")
                        .header("X-Sharer-User-Id", 2L)
                        .param("state", "WAITING")
                        .param("from", "5")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(bookingService).getBookings(
                2L, BookingState.WAITING, 5, 20);
    }
}
