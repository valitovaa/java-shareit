package ru.practicum.shareit.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.DefaultUriBuilderFactory;
import ru.practicum.shareit.booking.BookingClient;
import ru.practicum.shareit.booking.dto.BookItemRequestDto;
import ru.practicum.shareit.booking.dto.BookingState;
import ru.practicum.shareit.item.ItemClient;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.request.RequestClient;
import ru.practicum.shareit.request.dto.ItemRequestCreateDto;
import ru.practicum.shareit.user.UserClient;
import ru.practicum.shareit.user.dto.UserRequestDto;
import ru.practicum.shareit.user.dto.UserUpdateRequestDto;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ClientMethodsTest {

    private MockRestServiceServer bookingServer;
    private MockRestServiceServer itemServer;
    private MockRestServiceServer userServer;
    private MockRestServiceServer requestServer;

    private BookingClient bookingClient;
    private ItemClient itemClient;
    private UserClient userClient;
    private RequestClient requestClient;

    @BeforeEach
    void setUp() {
        RestTemplate bookingRestTemplate = createRestTemplate();
        RestTemplate itemRestTemplate = createRestTemplate();
        RestTemplate userRestTemplate = createRestTemplate();
        RestTemplate requestRestTemplate = createRestTemplate();

        bookingClient = new BookingClient(bookingRestTemplate);
        itemClient = new ItemClient(itemRestTemplate);
        userClient = new UserClient(userRestTemplate);
        requestClient = new RequestClient(requestRestTemplate);

        bookingServer = MockRestServiceServer.bindTo(bookingRestTemplate).build();
        itemServer = MockRestServiceServer.bindTo(itemRestTemplate).build();
        userServer = MockRestServiceServer.bindTo(userRestTemplate).build();
        requestServer = MockRestServiceServer.bindTo(requestRestTemplate).build();
    }

    private RestTemplate createRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setUriTemplateHandler(
                new DefaultUriBuilderFactory("http://localhost")
        );
        return restTemplate;
    }

    @Test
    void bookingClientShouldSendAllRequests() {
        BookItemRequestDto bookingDto = new BookItemRequestDto();

        bookingServer.expect(requestTo("http://localhost/bookings?state=ALL&from=0&size=10"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        bookingServer.expect(requestTo("http://localhost/bookings/10?approved=true"))
                .andExpect(method(HttpMethod.PATCH))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        bookingServer.expect(requestTo("http://localhost/bookings/owner?state=ALL&from=0&size=10"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        bookingServer.expect(requestTo("http://localhost/bookings"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        bookingServer.expect(requestTo("http://localhost/bookings/10"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        bookingClient.getBookings(1L, BookingState.ALL, 0, 10);
        bookingClient.bookingApproval(1L, 10L, true);
        bookingClient.getBookingsByOwner(1L, BookingState.ALL, 0, 10);
        bookingClient.bookItem(1L, bookingDto);
        bookingClient.getBooking(1L, 10L);

        bookingServer.verify();
    }

    @Test
    void itemClientShouldSendAllRequests() {
        ItemDto itemDto = new ItemDto();
        CommentDto commentDto = new CommentDto();

        itemServer.expect(requestTo("http://localhost/items"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        itemServer.expect(requestTo("http://localhost/items/10"))
                .andExpect(method(HttpMethod.PATCH))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        itemServer.expect(requestTo("http://localhost/items/10"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        itemServer.expect(requestTo("http://localhost/items"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        itemServer.expect(requestTo(
                        "http://localhost/items/search?text=%D0%B4%D1%80%D0%B5%D0%BB%D1%8C"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        itemServer.expect(requestTo("http://localhost/items/10/comment"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        itemClient.addItem(itemDto, 1L);
        itemClient.updateItem(10L, itemDto, 1L);
        itemClient.getItemById(10L, 1L);
        itemClient.findAllByOwnerId(1L);
        itemClient.searchItems("дрель");
        itemClient.postComment(10L, 1L, commentDto);

        itemServer.verify();
    }

    @Test
    void userClientShouldSendAllRequests() {
        UserRequestDto userDto = new UserRequestDto();
        UserUpdateRequestDto updateDto = new UserUpdateRequestDto();

        userServer.expect(requestTo("http://localhost/users"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        userServer.expect(requestTo("http://localhost/users"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        userServer.expect(requestTo("http://localhost/users/1"))
                .andExpect(method(HttpMethod.PATCH))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        userServer.expect(requestTo("http://localhost/users/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        userServer.expect(requestTo("http://localhost/users/1"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withSuccess());

        userClient.findAll();
        userClient.addUser(userDto);
        userClient.update(1L, updateDto);
        userClient.findUserById(1L);
        userClient.deleteUser(1L);

        userServer.verify();
    }

    @Test
    void requestClientShouldSendAllRequests() {
        ItemRequestCreateDto requestDto = new ItemRequestCreateDto();

        requestServer.expect(requestTo("http://localhost/requests"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        requestServer.expect(requestTo("http://localhost/requests"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        requestServer.expect(requestTo("http://localhost/requests/all"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        requestServer.expect(requestTo("http://localhost/requests/10"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        requestClient.addRequest(requestDto, 1L);
        requestClient.getRequestsByUser(1L);
        requestClient.getOthersRequests(1L);
        requestClient.getRequestInfo(10L);

        requestServer.verify();
    }
}
