package ru.practicum.shareit.request.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dal.ItemMapper;
import ru.practicum.shareit.item.dto.ItemRequestAnswerDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.request.dal.ItemRequestMapper;
import ru.practicum.shareit.request.dto.ItemRequestDto;
import ru.practicum.shareit.request.model.ItemRequest;
import ru.practicum.shareit.request.repository.ItemRequestRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemRequestServiceImpl implements ItemRequestService {
    private final ItemRequestRepository itemRequestRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;

    @Override
    public ItemRequestDto addRequest(Long userId, ItemRequestDto itemRequestDto) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        ItemRequest itemRequest = ItemRequestMapper.map(itemRequestDto, user);
        itemRequest.setCreated(LocalDateTime.now());

        return ItemRequestMapper.map(itemRequestRepository.save(itemRequest));

    }

    @Override
    public List<ItemRequestDto> getOthersRequests(Long userId) {

        List<ItemRequest> requestList =
                itemRequestRepository.findAllByRequestor_IdNotOrderByCreatedDesc(userId);

        return ItemRequestMapper.mapList(requestList);

    }


    @Override
    public List<ItemRequestDto> getRequestsByUser(Long userId) {

        List<ItemRequest> requests = itemRequestRepository.findAllByRequestor_IdOrderByCreatedDesc(userId);

        if (requests.isEmpty()) {
            return List.of();
        }

        List<Long> requestIds = requests.stream()
                .map(ItemRequest::getId)
                .toList();

        List<Item> items = itemRepository.findAllByRequest_IdIn(requestIds);

        Map<Long, List<ItemRequestAnswerDto>> answersByRequestId = items.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getRequest().getId(),
                        Collectors.mapping(
                                ItemMapper::itemRequestAnswerDto,
                                Collectors.toList()
                        )
                ));

        List<ItemRequestDto> result = ItemRequestMapper.mapList(requests);

        result.forEach(request ->
                request.setItems(
                        answersByRequestId.getOrDefault(request.getId(), List.of())
                )
        );

        return result;
    }

    @Override
    public ItemRequestDto getRequestInfo(Long requestId) {

        ItemRequest request = itemRequestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Запрос не найден"));

        List<Item> items = itemRepository.findAllByRequest_Id(requestId);

        ItemRequestDto requestDto = ItemRequestMapper.map(request);

        List<ItemRequestAnswerDto> itemsDto = items.stream()
                .map(ItemMapper::itemRequestAnswerDto)
                .toList();

        requestDto.setItems(itemsDto);

        return requestDto;

    }
}
