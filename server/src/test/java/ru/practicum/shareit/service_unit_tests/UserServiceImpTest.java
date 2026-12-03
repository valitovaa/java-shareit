package ru.practicum.shareit.service_unit_tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.exception.EmailAlreadyExistsException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserRepository;
import ru.practicum.shareit.user.service.UserServiceImp;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImpTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImp userService;

    @Test
    void findAllShouldReturnUsers() {
        List<User> users = List.of(new User(), new User());
        when(userRepository.findAll()).thenReturn(users);

        assertEquals(users, userService.findAll());
    }

    @Test
    void addUserShouldSaveUser() {
        User user = new User();
        user.setEmail("test@mail.ru");

        when(userRepository.existsByEmailIgnoreCase(user.getEmail())).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        assertEquals(user, userService.addUser(user));
        verify(userRepository).save(user);
    }

    @Test
    void addUserShouldThrowWhenEmailExists() {
        User user = new User();
        user.setEmail("test@mail.ru");

        when(userRepository.existsByEmailIgnoreCase(user.getEmail())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.addUser(user));

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateShouldChangeUserFields() {
        User oldUser = new User();
        oldUser.setName("Old name");
        oldUser.setEmail("old@mail.ru");

        User newUser = new User();
        newUser.setName("New name");
        newUser.setEmail("new@mail.ru");

        when(userRepository.findById(1L)).thenReturn(Optional.of(oldUser));
        when(userRepository.existsByEmailIgnoreCase("new@mail.ru")).thenReturn(false);
        when(userRepository.save(oldUser)).thenReturn(oldUser);

        User result = userService.update(1L, newUser);

        assertEquals("New name", result.getName());
        assertEquals("new@mail.ru", result.getEmail());
        verify(userRepository).save(oldUser);
    }

    @Test
    void updateShouldThrowWhenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> userService.update(1L, new User()));
    }

    @Test
    void updateShouldThrowWhenEmailBelongsToAnotherUser() {
        User oldUser = new User();
        oldUser.setEmail("old@mail.ru");

        User newUser = new User();
        newUser.setEmail("used@mail.ru");

        when(userRepository.findById(1L)).thenReturn(Optional.of(oldUser));
        when(userRepository.existsByEmailIgnoreCase("used@mail.ru")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.update(1L, newUser));

        verify(userRepository, never()).save(any());
    }

    @Test
    void findUserByIdShouldReturnUser() {
        User user = new User();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertEquals(user, userService.findUserById(1L));
    }

    @Test
    void findUserByIdShouldThrowWhenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> userService.findUserById(1L));
    }

    @Test
    void deleteUserShouldCallRepository() {
        userService.deleteUser(1L);

        verify(userRepository).deleteById(1L);
    }
}
