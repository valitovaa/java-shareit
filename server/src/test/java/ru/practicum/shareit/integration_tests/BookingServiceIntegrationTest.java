package ru.practicum.shareit.integration_tests;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.model.Booking;
import ru.practicum.shareit.booking.model.BookingStatus;
import ru.practicum.shareit.booking.repository.BookingRepository;
import ru.practicum.shareit.booking.service.BookingService;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserRepository;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class BookingServiceIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void shouldCreateBooking() {
        User owner = new User();
        owner.setName("Владелец");
        owner.setEmail("owner@test.com");
        owner = userRepository.save(owner);

        User booker = new User();
        booker.setName("Арендатор");
        booker.setEmail("booker@test.com");
        booker = userRepository.save(booker);

        Item item = new Item();
        item.setName("Дрель");
        item.setDescription("Дрель для ремонта");
        item.setAvailable(true);
        item.setOwner(owner);
        item = itemRepository.save(item);

        Booking booking = new Booking();
        booking.setStart(LocalDateTime.now().plusDays(1));
        booking.setEnd(LocalDateTime.now().plusDays(2));

        Booking result = bookingService.createBooking(
                booking, item.getId(), booker.getId()
        );

        assertNotNull(result.getId());

        Booking savedBooking = bookingRepository.findById(result.getId())
                .orElseThrow();

        assertEquals(item.getId(), savedBooking.getItem().getId());
        assertEquals(booker.getId(), savedBooking.getBooker().getId());
        assertEquals(BookingStatus.WAITING, savedBooking.getStatus());
    }
}