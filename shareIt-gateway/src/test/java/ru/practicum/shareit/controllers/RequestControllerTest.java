package ru.practicum.shareit.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.request.RequestClient;
import ru.practicum.shareit.request.RequestController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RequestController.class)
class RequestControllerTest {

    private static final String USER_HEADER = "X-Sharer-User-Id";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RequestClient requestClient;

    @Test
    void addRequest_shouldReturnOk() throws Exception {
        when(requestClient.addRequest(any(), eq(1L)))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(post("/requests")
                        .header(USER_HEADER, 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "description": "Нужна дрель"
                                }
                                """))
                .andExpect(status().isOk());

        verify(requestClient).addRequest(any(), eq(1L));
    }

    @Test
    void addRequest_shouldReturnBadRequest_whenDescriptionIsBlank() throws Exception {
        mockMvc.perform(post("/requests")
                        .header(USER_HEADER, 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "description": "   "
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(requestClient);
    }

    @Test
    void addRequest_shouldReturnBadRequest_whenUserIdIsNotPositive() throws Exception {
        mockMvc.perform(post("/requests")
                        .header(USER_HEADER, 0)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "description": "Нужна дрель"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(requestClient);
    }

    @Test
    void getRequestsByUser_shouldReturnOk() throws Exception {
        when(requestClient.getRequestsByUser(1L))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(get("/requests")
                        .header(USER_HEADER, 1))
                .andExpect(status().isOk());

        verify(requestClient).getRequestsByUser(1L);
    }

    @Test
    void getRequestsByUser_shouldReturnBadRequest_whenUserIdIsNotPositive() throws Exception {
        mockMvc.perform(get("/requests")
                        .header(USER_HEADER, 0))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(requestClient);
    }

    @Test
    void getOthersRequests_shouldReturnOk() throws Exception {
        when(requestClient.getOthersRequests(1L))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(get("/requests/all")
                        .header(USER_HEADER, 1))
                .andExpect(status().isOk());

        verify(requestClient).getOthersRequests(1L);
    }

    @Test
    void getOthersRequests_shouldReturnBadRequest_whenUserIdIsNotPositive() throws Exception {
        mockMvc.perform(get("/requests/all")
                        .header(USER_HEADER, 0))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(requestClient);
    }

    @Test
    void getRequestInfo_shouldReturnOk() throws Exception {
        when(requestClient.getRequestInfo(1L))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(get("/requests/1"))
                .andExpect(status().isOk());

        verify(requestClient).getRequestInfo(1L);
    }

    @Test
    void getRequestInfo_shouldReturnBadRequest_whenRequestIdIsNotPositive() throws Exception {
        mockMvc.perform(get("/requests/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(requestClient);
    }
}
