package ru.practicum.shareit.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.BookingClient;
import ru.practicum.shareit.booking.BookingController;
import ru.practicum.shareit.booking.dto.BookItemRequestDto;
import ru.practicum.shareit.booking.dto.BookingState;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingClient bookingClient;

    private static final String USER_HEADER = "X-Sharer-User-Id";

    @Test
    void getBookings_shouldReturnOk() throws Exception {
        when(bookingClient.getBookings(
                1L, BookingState.ALL, 0, 10))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(get("/bookings")
                        .header(USER_HEADER, 1)
                        .param("state", "ALL")
                        .param("from", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());

        verify(bookingClient).getBookings(1L, BookingState.ALL, 0, 10);
    }

    @Test
    void getBookings_shouldReturnBadRequest_whenUserIdIsNotPositive() throws Exception {
        mockMvc.perform(get("/bookings")
                        .header(USER_HEADER, 0))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingClient);
    }

    @Test
    void getBookings_shouldReturnBadRequest_whenFromIsNegative() throws Exception {
        mockMvc.perform(get("/bookings")
                        .header(USER_HEADER, 1)
                        .param("from", "-1"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingClient);
    }

    @Test
    void getBookings_shouldReturnBadRequest_whenSizeIsZero() throws Exception {
        mockMvc.perform(get("/bookings")
                        .header(USER_HEADER, 1)
                        .param("size", "0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingClient);
    }

    @Test
    void getBookings_shouldReturnBadRequest_whenStateIsUnknown() throws Exception {
        mockMvc.perform(get("/bookings")
                        .header(USER_HEADER, 1)
                        .param("state", "UNKNOWN"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingClient);
    }

    @Test
    void bookItem_shouldReturnOk() throws Exception {
        BookItemRequestDto dto = new BookItemRequestDto(
                1L,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2)
        );

        when(bookingClient.bookItem(eq(1L), any(BookItemRequestDto.class)))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(post("/bookings")
                        .header(USER_HEADER, 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(bookingClient).bookItem(eq(1L), any(BookItemRequestDto.class));
    }

    @Test
    void bookItem_shouldReturnBadRequest_whenUserIdIsNotPositive() throws Exception {
        BookItemRequestDto dto = new BookItemRequestDto(
                1L,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2)
        );

        mockMvc.perform(post("/bookings")
                        .header(USER_HEADER, 0)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingClient);
    }

    @Test
    void bookItem_shouldReturnBadRequest_whenItemIdIsNull() throws Exception {
        String json = """
                {
                    "itemId": null,
                    "start": "%s",
                    "end": "%s"
                }
                """.formatted(
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2)
        );

        mockMvc.perform(post("/bookings")
                        .header(USER_HEADER, 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingClient);
    }

    @Test
    void bookItem_shouldReturnBadRequest_whenStartIsInPast() throws Exception {
        BookItemRequestDto dto = new BookItemRequestDto(
                1L,
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(2)
        );

        mockMvc.perform(post("/bookings")
                        .header(USER_HEADER, 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingClient);
    }

    @Test
    void bookItem_shouldReturnBadRequest_whenEndIsInPast() throws Exception {
        BookItemRequestDto dto = new BookItemRequestDto(
                1L,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().minusDays(1)
        );

        mockMvc.perform(post("/bookings")
                        .header(USER_HEADER, 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingClient);
    }

    @Test
    void getBooking_shouldReturnOk() throws Exception {
        when(bookingClient.getBooking(1L, 10L))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(get("/bookings/10")
                        .header(USER_HEADER, 1))
                .andExpect(status().isOk());

        verify(bookingClient).getBooking(1L, 10L);
    }

    @Test
    void getBooking_shouldReturnBadRequest_whenBookingIdIsNotPositive() throws Exception {
        mockMvc.perform(get("/bookings/0")
                        .header(USER_HEADER, 1))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingClient);
    }

    @Test
    void bookingApproval_shouldReturnOk() throws Exception {
        when(bookingClient.bookingApproval(1L, 10L, true))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(patch("/bookings/10")
                        .header(USER_HEADER, 1)
                        .param("approved", "true"))
                .andExpect(status().isOk());

        verify(bookingClient).bookingApproval(1L, 10L, true);
    }

    @Test
    void bookingApproval_shouldReturnBadRequest_whenBookingIdIsNotPositive() throws Exception {
        mockMvc.perform(patch("/bookings/0")
                        .header(USER_HEADER, 1)
                        .param("approved", "true"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingClient);
    }

    @Test
    void getBookingsByOwner_shouldReturnOk() throws Exception {
        when(bookingClient.getBookingsByOwner(
                1L, BookingState.ALL, 0, 10))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(get("/bookings/owner")
                        .header(USER_HEADER, 1)
                        .param("state", "ALL")
                        .param("from", "0")
                        .param("size", "10"))
                .andExpect(status().isOk());

        verify(bookingClient).getBookingsByOwner(1L, BookingState.ALL, 0, 10);
    }

    @Test
    void getBookingsByOwner_shouldReturnBadRequest_whenStateIsUnknown() throws Exception {
        mockMvc.perform(get("/bookings/owner")
                        .header(USER_HEADER, 1)
                        .param("state", "UNKNOWN"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(bookingClient);
    }
}
