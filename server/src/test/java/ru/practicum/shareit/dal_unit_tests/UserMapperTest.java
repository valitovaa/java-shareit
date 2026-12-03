package ru.practicum.shareit.dal_unit_tests;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.user.dal.UserMapper;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.model.User;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    @Test
    void constructorShouldCreateMapper() {
        assertNotNull(new UserMapper());
    }

    @Test
    void mapToDtoShouldMapUser() {
        User user = new User(1L, "User", "user@mail.ru");

        UserDto result = UserMapper.map(user);

        assertAll(
                () -> assertEquals(1L, result.getId()),
                () -> assertEquals("User", result.getName()),
                () -> assertEquals("user@mail.ru", result.getEmail())
        );
    }

    @Test
    void mapToEntityShouldMapUserDto() {
        UserDto dto = new UserDto(1L, "User", "user@mail.ru");

        User result = UserMapper.map(dto);

        assertAll(
                () -> assertEquals(1L, result.getId()),
                () -> assertEquals("User", result.getName()),
                () -> assertEquals("user@mail.ru", result.getEmail())
        );
    }
}
