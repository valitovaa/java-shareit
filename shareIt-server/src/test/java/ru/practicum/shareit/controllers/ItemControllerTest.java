package ru.practicum.shareit.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.item.ItemController;
import ru.practicum.shareit.item.comment.Comment;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.OwnerItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.service.ItemService;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ItemController.class)
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItemService itemService;

    @MockBean
    private UserService userService;

    @Test
    void addItem_shouldCreateItem() throws Exception {
        User owner = new User(1L, "Иван", "ivan@mail.ru");

        Item item = new Item();
        item.setId(10L);
        item.setName("Дрель");
        item.setDescription("Электрическая дрель");
        item.setAvailable(true);
        item.setOwner(owner);

        when(userService.findUserById(1L)).thenReturn(owner);
        when(itemService.addItem(any(Item.class))).thenReturn(item);
        when(itemService.findCommentsByItemId(10L)).thenReturn(List.of());

        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Дрель",
                                    "description": "Электрическая дрель",
                                    "available": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Дрель"))
                .andExpect(jsonPath("$.description")
                        .value("Электрическая дрель"))
                .andExpect(jsonPath("$.available").value(true));

        verify(userService).findUserById(1L);
        verify(itemService).addItem(argThat(savedItem ->
                savedItem.getOwner().equals(owner)
                        && "Дрель".equals(savedItem.getName())
        ));
    }

    @Test
    void updateItem_shouldUpdateItem() throws Exception {
        Item item = new Item();
        item.setId(10L);
        item.setName("Новая дрель");
        item.setDescription("Обновлённое описание");
        item.setAvailable(true);

        when(itemService.updateItem(eq(10L), any(ItemDto.class), eq(1L)))
                .thenReturn(item);
        when(itemService.findCommentsByItemId(10L)).thenReturn(List.of());

        mockMvc.perform(patch("/items/10")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Новая дрель",
                                    "description": "Обновлённое описание"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Новая дрель"))
                .andExpect(jsonPath("$.description")
                        .value("Обновлённое описание"));

        verify(itemService).updateItem(eq(10L), any(ItemDto.class), eq(1L));
    }

    @Test
    void getItemById_shouldReturnItem() throws Exception {
        ItemDto itemDto = new ItemDto(
                10L,
                "Дрель",
                "Электрическая дрель",
                true,
                null,
                List.of(),
                null,
                null
        );

        when(itemService.getItemById(10L, 1L)).thenReturn(itemDto);

        mockMvc.perform(get("/items/10")
                        .header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Дрель"))
                .andExpect(jsonPath("$.available").value(true));

        verify(itemService).getItemById(10L, 1L);
    }

    @Test
    void findAllByOwnerId_shouldReturnOwnerItems() throws Exception {
        OwnerItemDto item = new OwnerItemDto(
                10L,
                "Дрель",
                "Электрическая дрель",
                true,
                null,
                null,
                List.of()
        );

        when(itemService.findAllByOwnerId(1L)).thenReturn(List.of(item));

        mockMvc.perform(get("/items")
                        .header("X-Sharer-User-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].name").value("Дрель"));

        verify(itemService).findAllByOwnerId(1L);
    }

    @Test
    void searchItems_shouldReturnMatchingItems() throws Exception {
        Item item = new Item();
        item.setId(10L);
        item.setName("Дрель");
        item.setDescription("Электрическая дрель");
        item.setAvailable(true);

        when(itemService.searchItems("дрель")).thenReturn(List.of(item));
        when(itemService.findCommentsByItemId(10L)).thenReturn(List.of());

        mockMvc.perform(get("/items/search")
                        .param("text", "дрель"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].name").value("Дрель"));

        verify(itemService).searchItems("дрель");
        verify(itemService).findCommentsByItemId(10L);
    }

    @Test
    void postComment_shouldCreateComment() throws Exception {
        User author = new User(1L, "Иван", "ivan@mail.ru");

        Item item = new Item();
        item.setId(10L);
        item.setName("Дрель");
        item.setOwner(author);

        Comment comment = new Comment();
        comment.setId(100L);
        comment.setText("Всё отлично");
        comment.setItem(item);
        comment.setAuthor(author);
        comment.setCreated(LocalDateTime.of(2026, 12, 1, 12, 0));

        when(itemService.postComment(10L, 1L, "Всё отлично"))
                .thenReturn(comment);

        mockMvc.perform(post("/items/10/comment")
                        .header("X-Sharer-User-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "text": "Всё отлично"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.text").value("Всё отлично"))
                .andExpect(jsonPath("$.authorName").value("Иван"));

        verify(itemService).postComment(10L, 1L, "Всё отлично");
    }
}
