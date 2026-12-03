package ru.practicum.shareit.service_unit_tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.request.dal.ItemRequestMapper;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.request.repository.ItemRequestRepository;
import ru.practicum.shareit.request.service.ItemRequestServiceImpl;
import ru.practicum.shareit.user.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemRequestServiceImplTest {

    @Mock
    private ItemRequestRepository itemRequestRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ItemRequestServiceImpl itemRequestService;

    @Test
    void addRequestShouldThrowWhenUserNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> itemRequestService.addRequest(1L, mock(ItemRequestDto.class)));

        verify(itemRequestRepository, never()).save(any());
    }

    @Test
    void getOthersRequestsShouldReturnMappedRequests() {
        List<ItemRequest> requests = List.of(mock(ItemRequest.class));
        List<ItemRequestDto> expected = List.of(mock(ItemRequestDto.class));

        when(itemRequestRepository.findAllByRequestor_IdNotOrderByCreatedDesc(1L))
                .thenReturn(requests);

        try (MockedStatic<ItemRequestMapper> mapper = mockStatic(ItemRequestMapper.class)) {
            mapper.when(() -> ItemRequestMapper.mapList(requests)).thenReturn(expected);

            assertEquals(expected, itemRequestService.getOthersRequests(1L));
        }
    }

    @Test
    void getRequestsByUserShouldReturnEmptyListWhenNoRequests() {
        when(itemRequestRepository.findAllByRequestor_IdOrderByCreatedDesc(1L))
                .thenReturn(List.of());

        assertTrue(itemRequestService.getRequestsByUser(1L).isEmpty());

        verifyNoInteractions(itemRepository);
    }

    @Test
    void getRequestInfoShouldThrowWhenRequestNotFound() {
        when(itemRequestRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> itemRequestService.getRequestInfo(1L));

        verifyNoInteractions(itemRepository);
    }

    @Test
    void getRequestInfoShouldReturnRequestDto() {
        ItemRequest request = mock(ItemRequest.class);
        ItemRequestDto expected = mock(ItemRequestDto.class);

        when(itemRequestRepository.findById(1L)).thenReturn(Optional.of(request));
        when(itemRepository.findAllByRequest_Id(1L)).thenReturn(List.of());

        try (MockedStatic<ItemRequestMapper> mapper = mockStatic(ItemRequestMapper.class)) {
            mapper.when(() -> ItemRequestMapper.map(request)).thenReturn(expected);

            assertEquals(expected, itemRequestService.getRequestInfo(1L));
            verify(expected).setItems(List.of());
        }
    }
}
