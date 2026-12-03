
package ru.practicum.shareit.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void findAll_shouldReturnUsers() throws Exception {
        User user1 = new User(1L, "Иван", "ivan@mail.ru");
        User user2 = new User(2L, "Анна", "anna@mail.ru");

        when(userService.findAll()).thenReturn(List.of(user1, user2));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Иван"))
                .andExpect(jsonPath("$[0].email").value("ivan@mail.ru"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Анна"));

        verify(userService).findAll();
    }

    @Test
    void addUser_shouldCreateUser() throws Exception {
        User savedUser = new User(1L, "Иван", "ivan@mail.ru");

        when(userService.addUser(any(User.class))).thenReturn(savedUser);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Иван",
                                    "email": "ivan@mail.ru"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.email").value("ivan@mail.ru"));

        verify(userService).addUser(argThat(user ->
                "Иван".equals(user.getName())
                        && "ivan@mail.ru".equals(user.getEmail())
        ));
    }

    @Test
    void update_shouldUpdateUser() throws Exception {
        User updatedUser = new User(1L, "Пётр", "petr@mail.ru");

        when(userService.update(eq(1L), any(User.class)))
                .thenReturn(updatedUser);

        mockMvc.perform(patch("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Пётр",
                                    "email": "petr@mail.ru"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Пётр"))
                .andExpect(jsonPath("$.email").value("petr@mail.ru"));

        verify(userService).update(eq(1L), argThat(user ->
                user.getId().equals(1L)
                        && "Пётр".equals(user.getName())
                        && "petr@mail.ru".equals(user.getEmail())
        ));
    }

    @Test
    void findUserById_shouldReturnUser() throws Exception {
        User user = new User(1L, "Иван", "ivan@mail.ru");

        when(userService.findUserById(1L)).thenReturn(user);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.email").value("ivan@mail.ru"));

        verify(userService).findUserById(1L);
    }

    @Test
    void deleteUser_shouldDeleteUser() throws Exception {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(userService).deleteUser(1L);
    }
}
