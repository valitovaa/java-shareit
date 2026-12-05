package ru.practicum.shareit.integration_tests;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.item.dto.OwnerItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.item.service.ItemService;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class ItemServiceIntegrationTest {

    @Autowired
    private ItemService itemService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Test
    void shouldReturnOnlyItemsOfRequestedOwner() {
        User firstUser = new User();
        firstUser.setName("Первый пользователь");
        firstUser.setEmail("first@test.com");
        firstUser = userRepository.save(firstUser);

        User secondUser = new User();
        secondUser.setName("Второй пользователь");
        secondUser.setEmail("second@test.com");
        secondUser = userRepository.save(secondUser);

        Item firstItem = new Item();
        firstItem.setName("Первая вещь");
        firstItem.setDescription("Описание первой вещи");
        firstItem.setAvailable(true);
        firstItem.setOwner(firstUser);
        itemRepository.save(firstItem);

        Item secondItem = new Item();
        secondItem.setName("Вторая вещь");
        secondItem.setDescription("Описание второй вещи");
        secondItem.setAvailable(true);
        secondItem.setOwner(secondUser);
        itemRepository.save(secondItem);

        List<OwnerItemDto> result =
                itemService.findAllByOwnerId(firstUser.getId());

        assertEquals(1, result.size());
        assertEquals("Первая вещь", result.get(0).getName());
    }
}