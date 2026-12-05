
package ru.practicum.shareit.service_unit_tests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.shareit.booking.dal.BookingMapper;
import ru.practicum.shareit.booking.dto.BookingInfoDto;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.repository.BookingRepository;
import ru.practicum.shareit.exception.ConditionsNotMetException;
import ru.practicum.shareit.exception.ForbiddenException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.comment.Comment;
import ru.practicum.shareit.item.comment.CommentRepository;
import ru.practicum.shareit.item.dal.ItemMapper;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.dto.OwnerItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.item.service.ItemServiceImp;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceImpTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private ItemServiceImp itemService;

    @Test
    void addItemShouldSaveItem() {
        Item item = new Item();
        when(itemRepository.save(item)).thenReturn(item);

        assertEquals(item, itemService.addItem(item, null));
        verify(itemRepository).save(item);
    }

    @Test
    void findItemByIdShouldReturnItem() {
        Item item = new Item();
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

        assertEquals(item, itemService.findItemById(1L));
    }

    @Test
    void findItemByIdShouldThrowWhenItemNotFound() {
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> itemService.findItemById(1L));
    }

    @Test
    void updateItemShouldSaveChanges() {
        Item item = mock(Item.class);
        ItemDto itemDto = mock(ItemDto.class);
        User owner = mock(User.class);

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(item.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(10L);
        when(itemDto.getName()).thenReturn("New name");
        when(itemDto.getDescription()).thenReturn("New description");
        when(itemRepository.save(item)).thenReturn(item);

        assertEquals(item, itemService.updateItem(1L, itemDto, 10L));

        verify(item).setName("New name");
        verify(item).setDescription("New description");
        verify(itemRepository).save(item);
    }

    @Test
    void updateItemShouldThrowWhenUserIsNotOwner() {
        Item item = mock(Item.class);
        ItemDto itemDto = mock(ItemDto.class);
        User owner = mock(User.class);

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(item.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(10L);

        assertThrows(ForbiddenException.class,
                () -> itemService.updateItem(1L, itemDto, 20L));

        verify(itemRepository, never()).save(any());
    }

    @Test
    void findAllByOwnerIdShouldReturnEmptyListWhenNoItems() {
        when(itemRepository.findAllByOwnerId(10L)).thenReturn(List.of());

        assertTrue(itemService.findAllByOwnerId(10L).isEmpty());

        verifyNoInteractions(bookingRepository, commentRepository);
    }

    @Test
    void searchItemsShouldReturnEmptyListWhenTextIsNull() {
        assertTrue(itemService.searchItems(null).isEmpty());

        verify(itemRepository, never()).search(anyString());
    }

    @Test
    void searchItemsShouldReturnEmptyListForBlankText() {
        assertTrue(itemService.searchItems("  ").isEmpty());

        verify(itemRepository, never()).search(anyString());
    }

    @Test
    void searchItemsShouldCallRepository() {
        List<Item> items = List.of(new Item());
        when(itemRepository.search("bike")).thenReturn(items);

        assertEquals(items, itemService.searchItems("bike"));
    }

    @Test
    void findCommentsByItemIdShouldReturnEmptyList() {
        when(commentRepository.findAllByItem_IdOrderByCreatedDesc(1L))
                .thenReturn(List.of());

        assertTrue(itemService.findCommentsByItemId(1L).isEmpty());
    }

    @Test
    void postCommentShouldThrowWhenBookingIsNotCompleted() {
        when(bookingRepository.existsByBookerIdAndItem_IdAndStatusAndEndBefore(
                eq(2L), eq(1L), any(), any()))
                .thenReturn(false);

        assertThrows(ConditionsNotMetException.class,
                () -> itemService.postComment(1L, 2L, "Good item"));

        verifyNoInteractions(commentRepository);
    }

    @Test
    void getItemByIdShouldThrowWhenItemNotFound() {
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> itemService.getItemById(1L, 10L));
    }

    @Test
    void getItemByIdShouldReturnDtoForNonOwner() {
        Item item = mock(Item.class);
        User owner = mock(User.class);
        ItemDto expected = new ItemDto();

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(item.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(10L);
        when(commentRepository.findAllByItem_IdOrderByCreatedDesc(1L))
                .thenReturn(List.of());

        try (MockedStatic<ItemMapper> mapper = mockStatic(ItemMapper.class)) {
            mapper.when(() ->
                    ItemMapper.map(
                            eq(item),
                            anyList(),
                            isNull(),
                            isNull()
                    )).thenReturn(expected);

            assertEquals(expected, itemService.getItemById(1L, 20L));
        }

        verifyNoInteractions(bookingRepository);
    }

    @Test
    void findAllByOwnerIdShouldReturnItemsWithBookings() {
        Item firstItem = new Item();
        firstItem.setId(1L);

        Item secondItem = new Item();
        secondItem.setId(2L);

        Booking pastBooking = new Booking();
        pastBooking.setId(101L);
        pastBooking.setItem(firstItem);

        Booking olderPastBooking = new Booking();
        olderPastBooking.setId(102L);
        olderPastBooking.setItem(firstItem);

        Booking futureBooking = new Booking();
        futureBooking.setId(103L);
        futureBooking.setItem(secondItem);

        when(itemRepository.findAllByOwnerId(10L))
                .thenReturn(List.of(firstItem, secondItem));

        when(bookingRepository
                .findAllByItem_IdInAndStatusAndEndBeforeOrderByStartDesc(
                        eq(List.of(1L, 2L)),
                        eq(BookingStatus.APPROVED),
                        any(LocalDateTime.class)))
                .thenReturn(List.of(pastBooking, olderPastBooking));

        when(bookingRepository
                .findAllByItem_IdInAndStatusAndStartAfterOrderByStartAsc(
                        eq(List.of(1L, 2L)),
                        eq(BookingStatus.APPROVED),
                        any(LocalDateTime.class)))
                .thenReturn(List.of(futureBooking));

        when(commentRepository.findAllByItem_IdOrderByCreatedDesc(anyLong()))
                .thenReturn(List.of());

        BookingInfoDto lastInfo = mock(BookingInfoDto.class);
        BookingInfoDto nextInfo = mock(BookingInfoDto.class);

        try (MockedStatic<BookingMapper> mapper =
                     mockStatic(BookingMapper.class)) {

            mapper.when(() -> BookingMapper.mapToInfo(pastBooking))
                    .thenReturn(lastInfo);

            mapper.when(() -> BookingMapper.mapToInfo(futureBooking))
                    .thenReturn(nextInfo);

            List<OwnerItemDto> result = itemService.findAllByOwnerId(10L);

            assertEquals(2, result.size());

            mapper.verify(() -> BookingMapper.mapToInfo(pastBooking));
            mapper.verify(() -> BookingMapper.mapToInfo(futureBooking));
            mapper.verify(
                    () -> BookingMapper.mapToInfo(olderPastBooking),
                    never()
            );
        }

        verify(commentRepository).findAllByItem_IdOrderByCreatedDesc(1L);
        verify(commentRepository).findAllByItem_IdOrderByCreatedDesc(2L);
    }

    @Test
    void postCommentShouldSaveCommentWhenBookingIsCompleted() {
        Item item = new Item();
        User author = new User();

        when(bookingRepository.existsByBookerIdAndItem_IdAndStatusAndEndBefore(
                eq(2L),
                eq(1L),
                eq(BookingStatus.APPROVED),
                any(LocalDateTime.class)))
                .thenReturn(true);

        when(itemRepository.findById(1L))
                .thenReturn(Optional.of(item));

        when(userService.findUserById(2L))
                .thenReturn(author);

        when(commentRepository.save(any(Comment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Comment result = itemService.postComment(1L, 2L, "Good item");

        assertEquals("Good item", result.getText());
        assertEquals(item, result.getItem());
        assertEquals(author, result.getAuthor());
        assertNotNull(result.getCreated());

        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void getItemByIdShouldReturnDtoWithBookingsForOwner() {
        Item item = mock(Item.class);
        User owner = mock(User.class);

        Booking pastBooking = new Booking();
        pastBooking.setId(101L);

        Booking futureBooking = new Booking();
        futureBooking.setId(102L);

        ItemDto expected = new ItemDto();

        BookingInfoDto lastInfo = mock(BookingInfoDto.class);
        BookingInfoDto nextInfo = mock(BookingInfoDto.class);

        when(itemRepository.findById(1L))
                .thenReturn(Optional.of(item));
        when(item.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(10L);

        when(commentRepository.findAllByItem_IdOrderByCreatedDesc(1L))
                .thenReturn(List.of());

        when(bookingRepository
                .findAllByItem_IdInAndStatusAndEndBeforeOrderByStartDesc(
                        eq(List.of(1L)),
                        eq(BookingStatus.APPROVED),
                        any(LocalDateTime.class)))
                .thenReturn(List.of(pastBooking));

        when(bookingRepository
                .findAllByItem_IdInAndStatusAndStartAfterOrderByStartAsc(
                        eq(List.of(1L)),
                        eq(BookingStatus.APPROVED),
                        any(LocalDateTime.class)))
                .thenReturn(List.of(futureBooking));

        try (MockedStatic<BookingMapper> bookingMapper =
                     mockStatic(BookingMapper.class);
             MockedStatic<ItemMapper> itemMapper =
                     mockStatic(ItemMapper.class)) {

            bookingMapper.when(() -> BookingMapper.mapToInfo(pastBooking))
                    .thenReturn(lastInfo);

            bookingMapper.when(() -> BookingMapper.mapToInfo(futureBooking))
                    .thenReturn(nextInfo);

            itemMapper.when(() ->
                    ItemMapper.map(
                            eq(item),
                            anyList(),
                            eq(lastInfo),
                            eq(nextInfo)
                    )).thenReturn(expected);

            assertEquals(expected, itemService.getItemById(1L, 10L));
        }
    }

    @Test
    void getItemByIdShouldReturnDtoWithoutBookingsForOwner() {
        Item item = mock(Item.class);
        User owner = mock(User.class);

        ItemDto expected = new ItemDto();

        when(itemRepository.findById(1L))
                .thenReturn(Optional.of(item));
        when(item.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(10L);

        when(commentRepository.findAllByItem_IdOrderByCreatedDesc(1L))
                .thenReturn(List.of());

        when(bookingRepository
                .findAllByItem_IdInAndStatusAndEndBeforeOrderByStartDesc(
                        eq(List.of(1L)),
                        eq(BookingStatus.APPROVED),
                        any(LocalDateTime.class)))
                .thenReturn(List.of());

        when(bookingRepository
                .findAllByItem_IdInAndStatusAndStartAfterOrderByStartAsc(
                        eq(List.of(1L)),
                        eq(BookingStatus.APPROVED),
                        any(LocalDateTime.class)))
                .thenReturn(List.of());

        try (MockedStatic<ItemMapper> itemMapper =
                     mockStatic(ItemMapper.class)) {

            itemMapper.when(() ->
                    ItemMapper.map(
                            eq(item),
                            anyList(),
                            isNull(),
                            isNull()
                    )).thenReturn(expected);

            assertEquals(expected, itemService.getItemById(1L, 10L));
        }
    }
}
