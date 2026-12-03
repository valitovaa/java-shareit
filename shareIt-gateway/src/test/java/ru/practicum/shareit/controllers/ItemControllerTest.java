package ru.practicum.shareit.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.item.ItemClient;
import ru.practicum.shareit.item.ItemController;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ItemController.class)
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ItemClient itemClient;

    @Test
    void addItem_shouldReturnOk() throws Exception {
        ItemDto itemDto = new ItemDto();
        itemDto.setName("Дрель");
        itemDto.setDescription("Дрель для ремонта");
        itemDto.setAvailable(true);

        when(itemClient.addItem(any(ItemDto.class), eq(1L)))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemDto)))
                .andExpect(status().isOk());

        verify(itemClient).addItem(any(ItemDto.class), eq(1L));
    }

    @Test
    void addItem_shouldReturnBadRequest_whenUserIdIsNotPositive() throws Exception {
        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 0L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemClient);
    }

    @Test
    void updateItem_shouldReturnOk() throws Exception {
        ItemDto itemDto = new ItemDto();
        itemDto.setName("Новая дрель");
        itemDto.setDescription("Новое описание");
        itemDto.setAvailable(true);

        when(itemClient.updateItem(eq(1L), any(ItemDto.class), eq(2L)))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(patch("/items/1")
                        .header("X-Sharer-User-Id", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemDto)))
                .andExpect(status().isOk());

        verify(itemClient).updateItem(eq(1L), any(ItemDto.class), eq(2L));
    }

    @Test
    void updateItem_shouldReturnBadRequest_whenItemIdIsNotPositive() throws Exception {
        mockMvc.perform(patch("/items/0")
                        .header("X-Sharer-User-Id", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemClient);
    }

    @Test
    void updateItem_shouldReturnBadRequest_whenUserIdIsNotPositive() throws Exception {
        mockMvc.perform(patch("/items/1")
                        .header("X-Sharer-User-Id", 0L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemClient);
    }

    @Test
    void getItemById_shouldReturnOk() throws Exception {
        when(itemClient.getItemById(1L, 2L))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(get("/items/1")
                        .header("X-Sharer-User-Id", 2L))
                .andExpect(status().isOk());

        verify(itemClient).getItemById(1L, 2L);
    }

    @Test
    void getItemById_shouldReturnBadRequest_whenItemIdIsNotPositive() throws Exception {
        mockMvc.perform(get("/items/0")
                        .header("X-Sharer-User-Id", 2L))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemClient);
    }

    @Test
    void findAllByOwnerId_shouldReturnOk() throws Exception {
        when(itemClient.findAllByOwnerId(1L))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(get("/items")
                        .header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk());

        verify(itemClient).findAllByOwnerId(1L);
    }

    @Test
    void searchItems_shouldReturnOk() throws Exception {
        when(itemClient.searchItems("дрель"))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(get("/items/search")
                        .param("text", "дрель"))
                .andExpect(status().isOk());

        verify(itemClient).searchItems("дрель");
    }

    @Test
    void postComment_shouldReturnOk() throws Exception {
        CommentDto commentDto = new CommentDto();
        commentDto.setText("Хорошая вещь");

        when(itemClient.postComment(eq(1L), eq(2L), any(CommentDto.class)))
                .thenReturn(ResponseEntity.ok().build());

        mockMvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(commentDto)))
                .andExpect(status().isOk());

        verify(itemClient).postComment(eq(1L), eq(2L), any(CommentDto.class));
    }

    @Test
    void postComment_shouldReturnBadRequest_whenItemIdIsNotPositive() throws Exception {
        mockMvc.perform(post("/items/0/comment")
                        .header("X-Sharer-User-Id", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Хорошая вещь\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemClient);
    }

    @Test
    void postComment_shouldReturnBadRequest_whenCommentIsInvalid() throws Exception {
        mockMvc.perform(post("/items/1/comment")
                        .header("X-Sharer-User-Id", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"\"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemClient);
    }
}
