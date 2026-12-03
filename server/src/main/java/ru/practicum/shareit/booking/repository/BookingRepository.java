
package ru.practicum.shareit.booking.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {


    List<Booking> findAllByBookerIdOrderByStartDesc(
            Long userId, Pageable pageable
    );

    List<Booking> findAllByBookerIdAndStatusOrderByStartDesc(
            Long userId, BookingStatus status, Pageable pageable
    );

    List<Booking> findAllByBookerIdAndStartBeforeAndEndAfterOrderByStartDesc(
            Long userId, LocalDateTime start, LocalDateTime end, Pageable pageable
    );

    List<Booking> findAllByBookerIdAndEndBeforeOrderByStartDesc(
            Long userId, LocalDateTime now, Pageable pageable
    );

    List<Booking> findAllByBookerIdAndStartAfterOrderByStartDesc(
            Long userId, LocalDateTime now, Pageable pageable
    );

    // Бронирования вещей, владельцем которых является пользователь

    List<Booking> findAllByItem_Owner_IdOrderByStartDesc(
            Long userId, Pageable pageable
    );

    List<Booking> findAllByItem_Owner_IdAndStatusOrderByStartDesc(
            Long userId, BookingStatus status, Pageable pageable
    );

    List<Booking> findAllByItem_Owner_IdAndStartBeforeAndEndAfterOrderByStartDesc(
            Long userId, LocalDateTime start, LocalDateTime end, Pageable pageable
    );

    List<Booking> findAllByItem_Owner_IdAndEndBeforeOrderByStartDesc(
            Long userId, LocalDateTime now, Pageable pageable
    );

    List<Booking> findAllByItem_Owner_IdAndStartAfterOrderByStartDesc(
            Long userId, LocalDateTime now, Pageable pageable
    );


    List<Booking> findAllByItem_IdInAndStatusAndEndBeforeOrderByStartDesc(
            List<Long> itemIds,
            BookingStatus status,
            LocalDateTime now
    );

    boolean existsByBookerIdAndItem_IdAndStatusAndEndBefore(
            Long userId,
            Long itemId,
            BookingStatus bookingStatus,
            LocalDateTime now
    );

    List<Booking> findAllByItem_IdInAndStatusAndStartAfterOrderByStartAsc(
            List<Long> itemIds,
            BookingStatus bookingStatus,
            LocalDateTime now
    );
}
