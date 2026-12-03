package ru.practicum.shareit.user;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.dal.UserMapper;
import ru.practicum.shareit.user.service.UserService;

import java.util.List;


@RestController
@RequestMapping(path = "/users")
@AllArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping
    public List<UserDto> findAll() {
        List<User> userList = userService.findAll();

        return userList.stream()
                .map(UserMapper::map)
                .toList();
    }

    @PostMapping
    public UserDto addUser(@RequestBody UserDto userDto) {
        User user = UserMapper.map(userDto);
        User adddedUser = userService.addUser(user);
        return UserMapper.map(adddedUser);

    }

    @PatchMapping("/{userId}")
    public UserDto update(
            @PathVariable Long userId,
            @RequestBody UserDto userDto) {
        User user = UserMapper.map(userDto);
        user.setId(userId);
        User updatedUser = userService.update(userId, user);
        return UserMapper.map(updatedUser);
    }

    @GetMapping("/{id}")
    public UserDto findUserById(@PathVariable Long id) {
        User user = userService.findUserById(id);
        return UserMapper.map(user);
    }

    @DeleteMapping("/{userId}")
    public void deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
    }

}
