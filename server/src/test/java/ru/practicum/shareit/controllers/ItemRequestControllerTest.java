package ru.practicum.shareit.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.request.ItemRequestController;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.service.ItemRequestService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ItemRequestController.class)
class ItemRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItemRequestService itemRequestService;

    private ItemRequestDto createRequest(Long id, String description) {
        return new ItemRequestDto(
                id,
                description,
                1L,
                LocalDateTime.of(2026, 12, 1, 10, 0),
                List.of()
        );
    }

    @Test
    void addRequest_shouldCreateRequest() throws Exception {
        ItemRequestDto request = createRequest(10L, "Нужна дрель");

        when(itemRequestService.addRequest(eq(1L), any(ItemRequestDto.class)))
                .thenReturn(request);

        mockMvc.perform(post("/requests")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Нужна дрель\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.description").value("Нужна дрель"))
                .andExpect(jsonPath("$.requestorId").value(1));

        verify(itemRequestService).addRequest(
                eq(1L), any(ItemRequestDto.class));
    }

    @Test
    void getRequestsByUser_shouldReturnRequests() throws Exception {
        when(itemRequestService.getRequestsByUser(1L))
                .thenReturn(List.of(
                        createRequest(10L, "Нужна дрель"),
                        createRequest(11L, "Нужен шуруповёрт")
                ));

        mockMvc.perform(get("/requests")
                        .header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].description").value("Нужна дрель"))
                .andExpect(jsonPath("$[1].id").value(11));

        verify(itemRequestService).getRequestsByUser(1L);
    }

    @Test
    void getRequestsByUser_shouldReturnEmptyList() throws Exception {
        when(itemRequestService.getRequestsByUser(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/requests")
                        .header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(itemRequestService).getRequestsByUser(1L);
    }

    @Test
    void getOthersRequests_shouldReturnRequests() throws Exception {
        when(itemRequestService.getOthersRequests(1L))
                .thenReturn(List.of(
                        createRequest(20L, "Нужен велосипед")
                ));

        mockMvc.perform(get("/requests/all")
                        .header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(20))
                .andExpect(jsonPath("$[0].description").value("Нужен велосипед"));

        verify(itemRequestService).getOthersRequests(1L);
    }

    @Test
    void getOthersRequests_shouldReturnEmptyList() throws Exception {
        when(itemRequestService.getOthersRequests(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/requests/all")
                        .header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(itemRequestService).getOthersRequests(1L);
    }

    @Test
    void getRequestInfo_shouldReturnRequest() throws Exception {
        ItemRequestDto request = createRequest(10L, "Нужна дрель");

        when(itemRequestService.getRequestInfo(10L)).thenReturn(request);

        mockMvc.perform(get("/requests/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.description").value("Нужна дрель"))
                .andExpect(jsonPath("$.requestorId").value(1));

        verify(itemRequestService).getRequestInfo(10L);
    }
}
