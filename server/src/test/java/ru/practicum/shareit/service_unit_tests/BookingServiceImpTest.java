package ru.practicum.shareit.service_unit_tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingState;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.repository.BookingRepository;
import ru.practicum.shareit.booking.service.BookingServiceImp;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImpTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private BookingServiceImp bookingService;

    private Booking booking;

    @BeforeEach
    void setUp() {
        booking = createWaitingBooking();
    }

    @Test
    void createBookingShouldCreateBooking() {
        Item item = createAvailableItem();
        User booker = createBooker();

        Booking newBooking = createBookingWithDates();

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(userRepository.findById(20L)).thenReturn(Optional.of(booker));
        when(bookingRepository.save(newBooking)).thenReturn(newBooking);

        Booking result = bookingService.createBooking(newBooking, 1L, 20L);

        assertEquals(item, result.getItem());
        assertEquals(booker, result.getBooker());
        assertEquals(BookingStatus.WAITING, result.getStatus());

        verify(itemRepository).findById(1L);
        verify(userRepository).findById(20L);
        verify(bookingRepository).save(newBooking);
    }

    @Test
    void createBookingShouldThrowWhenItemNotFound() {
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> bookingService.createBooking(createBookingWithDates(), 1L, 20L));

        verify(itemRepository).findById(1L);
        verifyNoInteractions(userRepository, bookingRepository);
    }

    @Test
    void createBookingShouldThrowWhenUserNotFound() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(createAvailableItem()));
        when(userRepository.findById(20L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> bookingService.createBooking(createBookingWithDates(), 1L, 20L));

        verify(itemRepository).findById(1L);
        verify(userRepository).findById(20L);
        verifyNoInteractions(bookingRepository);
    }

    @Test
    void createBookingShouldThrowWhenItemIsUnavailable() {
        Item item = createAvailableItem();
        item.setAvailable(false);

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(userRepository.findById(20L)).thenReturn(Optional.of(createBooker()));

        assertThrows(RuntimeException.class,
                () -> bookingService.createBooking(createBookingWithDates(), 1L, 20L));

        verifyNoInteractions(bookingRepository);
    }

    @Test
    void createBookingShouldThrowWhenBookerIsOwner() {
        Item item = createAvailableItem();
        User owner = item.getOwner();

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(userRepository.findById(10L)).thenReturn(Optional.of(owner));

        assertThrows(RuntimeException.class,
                () -> bookingService.createBooking(createBookingWithDates(), 1L, 10L));

        verifyNoInteractions(bookingRepository);
    }

    @Test
    void createBookingShouldThrowWhenStartDateIsNotInFuture() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(createAvailableItem()));
        when(userRepository.findById(20L)).thenReturn(Optional.of(createBooker()));

        Booking newBooking = new Booking();
        newBooking.setStart(LocalDateTime.now().minusDays(1));
        newBooking.setEnd(LocalDateTime.now().plusDays(1));

        assertThrows(RuntimeException.class,
                () -> bookingService.createBooking(newBooking, 1L, 20L));

        verifyNoInteractions(bookingRepository);
    }

    @Test
    void createBookingShouldThrowWhenEndDateIsNotAfterStartDate() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(createAvailableItem()));
        when(userRepository.findById(20L)).thenReturn(Optional.of(createBooker()));

        Booking newBooking = new Booking();
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        newBooking.setStart(start);
        newBooking.setEnd(start.minusDays(1));

        assertThrows(RuntimeException.class,
                () -> bookingService.createBooking(newBooking, 1L, 20L));

        verifyNoInteractions(bookingRepository);
    }


    @Test
    void bookingApprovalShouldApproveBooking() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(booking)).thenReturn(booking);

        Booking result = bookingService.bookingApproval(1L, 10L, true);

        assertEquals(BookingStatus.APPROVED, result.getStatus());
        verify(bookingRepository).save(booking);
    }

    @Test
    void bookingApprovalShouldRejectBooking() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(booking)).thenReturn(booking);

        Booking result = bookingService.bookingApproval(1L, 10L, false);

        assertEquals(BookingStatus.REJECTED, result.getStatus());
        verify(bookingRepository).save(booking);
    }

    @Test
    void bookingApprovalShouldRejectBookingWhenApprovedIsNull() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(booking)).thenReturn(booking);

        Booking result = bookingService.bookingApproval(1L, 10L, null);

        assertEquals(BookingStatus.REJECTED, result.getStatus());
        verify(bookingRepository).save(booking);
    }

    @Test
    void bookingApprovalShouldThrowWhenBookingNotFound() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> bookingService.bookingApproval(1L, 10L, true));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void bookingApprovalShouldThrowWhenUserIsNotOwner() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertThrows(RuntimeException.class,
                () -> bookingService.bookingApproval(1L, 99L, true));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void bookingApprovalShouldThrowWhenStatusAlreadyChanged() {
        booking.setStatus(BookingStatus.APPROVED);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertThrows(RuntimeException.class,
                () -> bookingService.bookingApproval(1L, 10L, false));

        verify(bookingRepository, never()).save(any());
    }


    @Test
    void getBookingInfoShouldReturnBookingForOwner() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        Booking result = bookingService.getBookingInfo(1L, 10L);

        assertEquals(booking, result);
    }

    @Test
    void getBookingInfoShouldReturnBookingForBooker() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        Booking result = bookingService.getBookingInfo(1L, 20L);

        assertEquals(booking, result);
    }

    @Test
    void getBookingInfoShouldThrowWhenUserHasNoAccess() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertThrows(RuntimeException.class,
                () -> bookingService.getBookingInfo(1L, 99L));
    }

    @Test
    void getBookingInfoShouldThrowWhenBookingNotFound() {
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> bookingService.getBookingInfo(1L, 10L));
    }


    @ParameterizedTest
    @EnumSource(BookingState.class)
    void getBookingsShouldCallCorrectRepositoryMethod(BookingState state) {
        Long userId = 20L;

        bookingService.getBookings(userId, state, 0, 10);

        switch (state) {
            case ALL -> verify(bookingRepository)
                    .findAllByBookerIdOrderByStartDesc(
                            eq(userId), any(Pageable.class));

            case WAITING -> verify(bookingRepository)
                    .findAllByBookerIdAndStatusOrderByStartDesc(
                            eq(userId), eq(BookingStatus.WAITING), any(Pageable.class));

            case REJECTED -> verify(bookingRepository)
                    .findAllByBookerIdAndStatusOrderByStartDesc(
                            eq(userId), eq(BookingStatus.REJECTED), any(Pageable.class));

            case CURRENT -> verify(bookingRepository)
                    .findAllByBookerIdAndStartBeforeAndEndAfterOrderByStartDesc(
                            eq(userId), any(LocalDateTime.class),
                            any(LocalDateTime.class), any(Pageable.class));

            case PAST -> verify(bookingRepository)
                    .findAllByBookerIdAndEndBeforeOrderByStartDesc(
                            eq(userId), any(LocalDateTime.class), any(Pageable.class));

            case FUTURE -> verify(bookingRepository)
                    .findAllByBookerIdAndStartAfterOrderByStartDesc(
                            eq(userId), any(LocalDateTime.class), any(Pageable.class));
        }

        verifyNoMoreInteractions(bookingRepository);
    }


    @ParameterizedTest
    @EnumSource(BookingState.class)
    void getBookingsByOwnerShouldCallCorrectRepositoryMethod(BookingState state) {
        Long userId = 10L;

        when(userRepository.existsById(userId)).thenReturn(true);

        bookingService.getBookingsByOwner(userId, state, 0, 10);

        switch (state) {
            case ALL -> verify(bookingRepository)
                    .findAllByItem_Owner_IdOrderByStartDesc(
                            eq(userId), any(Pageable.class));

            case WAITING -> verify(bookingRepository)
                    .findAllByItem_Owner_IdAndStatusOrderByStartDesc(
                            eq(userId), eq(BookingStatus.WAITING), any(Pageable.class));

            case REJECTED -> verify(bookingRepository)
                    .findAllByItem_Owner_IdAndStatusOrderByStartDesc(
                            eq(userId), eq(BookingStatus.REJECTED), any(Pageable.class));

            case CURRENT -> verify(bookingRepository)
                    .findAllByItem_Owner_IdAndStartBeforeAndEndAfterOrderByStartDesc(
                            eq(userId), any(LocalDateTime.class),
                            any(LocalDateTime.class), any(Pageable.class));

            case PAST -> verify(bookingRepository)
                    .findAllByItem_Owner_IdAndEndBeforeOrderByStartDesc(
                            eq(userId), any(LocalDateTime.class), any(Pageable.class));

            case FUTURE -> verify(bookingRepository)
                    .findAllByItem_Owner_IdAndStartAfterOrderByStartDesc(
                            eq(userId), any(LocalDateTime.class), any(Pageable.class));
        }

        verify(userRepository).existsById(userId);
        verifyNoMoreInteractions(bookingRepository, userRepository);
    }

    @Test
    void getBookingsByOwnerShouldThrowWhenUserNotFound() {
        when(userRepository.existsById(10L)).thenReturn(false);

        assertThrows(NotFoundException.class,
                () -> bookingService.getBookingsByOwner(
                        10L, BookingState.ALL, 0, 10));

        verify(userRepository).existsById(10L);
        verifyNoInteractions(bookingRepository);
    }

    private Booking createWaitingBooking() {
        User owner = new User();
        owner.setId(10L);

        User booker = createBooker();

        Item item = new Item();
        item.setOwner(owner);
        item.setAvailable(true);

        Booking booking = new Booking();
        booking.setItem(item);
        booking.setBooker(booker);
        booking.setStatus(BookingStatus.WAITING);

        return booking;
    }

    private Item createAvailableItem() {
        User owner = new User();
        owner.setId(10L);

        Item item = new Item();
        item.setId(1L);
        item.setOwner(owner);
        item.setAvailable(true);

        return item;
    }

    private User createBooker() {
        User booker = new User();
        booker.setId(20L);
        return booker;
    }

    private Booking createBookingWithDates() {
        Booking newBooking = new Booking();
        newBooking.setStart(LocalDateTime.now().plusDays(1));
        newBooking.setEnd(LocalDateTime.now().plusDays(2));
        return newBooking;
    }
}