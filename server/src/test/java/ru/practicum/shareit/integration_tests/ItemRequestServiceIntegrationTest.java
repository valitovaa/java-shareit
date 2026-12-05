package ru.practicum.shareit.integration_tests;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.request.repository.ItemRequestRepository;
import ru.practicum.shareit.request.service.ItemRequestService;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class ItemRequestServiceIntegrationTest {

    @Autowired
    private ItemRequestService itemRequestService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRequestRepository itemRequestRepository;

    @Test
    void shouldReturnRequestsOfRequestedUser() {
        User user = new User();
        user.setName("Пользователь");
        user.setEmail("user@test.com");
        user = userRepository.save(user);

        ItemRequest request = new ItemRequest();
        request.setDescription("Нужна дрель");
        request.setRequestor(user);
        request.setCreated(LocalDateTime.now());
        itemRequestRepository.save(request);

        List<ItemRequestDto> result =
                itemRequestService.getRequestsByUser(user.getId());

        assertEquals(1, result.size());
        assertEquals("Нужна дрель", result.get(0).getDescription());
        assertEquals(user.getId(), result.get(0).getRequestorId());
    }
}