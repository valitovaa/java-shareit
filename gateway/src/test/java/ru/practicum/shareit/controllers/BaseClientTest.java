package ru.practicum.shareit.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import ru.practicum.shareit.client.BaseClient;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class BaseClientTest {

    private static MockRestServiceServer server;
    private static TestClient client;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        server = MockRestServiceServer.bindTo(restTemplate).build();
        client = new TestClient(restTemplate);
    }

    @Test
    void getShouldSendRequestWithUserId() {
        server.expect(requestTo("/test"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess());

        client.getRequest("/test", 1L);

        server.verify();
    }

    @Test
    void getShouldSendRequestWithoutUserId() {
        server.expect(requestTo("/test"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess());

        client.getRequest("/test");

        server.verify();
    }

    @Test
    void getShouldSendRequestWithParameters() {
        server.expect(requestTo("/test?text=drill"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess());

        client.getRequest("/test?text={text}", 1L, Map.of("text", "drill"));

        server.verify();
    }

    @Test
    void postShouldSendRequestWithBody() {
        server.expect(requestTo("/test"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string("body"))
                .andRespond(withSuccess());

        client.postRequest("/test", "body");

        server.verify();
    }

    @Test
    void postShouldSendRequestWithUserId() {
        server.expect(requestTo("/test"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess());

        client.postRequest("/test", 1L, "body");

        server.verify();
    }

    @Test
    void postShouldSendRequestWithParameters() {
        server.expect(requestTo("/test?value=one"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess());

        client.postRequest("/test?value={value}", null, Map.of("value", "one"), "body");

        server.verify();
    }

    @Test
    void putShouldSendRequest() {
        server.expect(requestTo("/test"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess());

        client.putRequest("/test", 1L, "body");

        server.verify();
    }

    @Test
    void putShouldSendRequestWithParameters() {
        server.expect(requestTo("/test?value=one"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withSuccess());

        client.putRequest("/test?value={value}", 1L, Map.of("value", "one"), "body");

        server.verify();
    }

    @Test
    void patchShouldSendRequestWithBody() {
        server.expect(requestTo("/test"))
                .andExpect(method(HttpMethod.PATCH))
                .andRespond(withSuccess());

        client.patchRequest("/test", "body");

        server.verify();
    }

    @Test
    void patchShouldSendRequestWithUserIdAndBody() {
        server.expect(requestTo("/test"))
                .andExpect(method(HttpMethod.PATCH))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess());

        client.patchRequest("/test", 1L, "body");

        server.verify();
    }

    @Test
    void patchShouldSendRequestWithUserIdWithoutBody() {
        server.expect(requestTo("/test"))
                .andExpect(method(HttpMethod.PATCH))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess());

        client.patchRequest("/test", 1L);

        server.verify();
    }

    @Test
    void patchShouldSendRequestWithParameters() {
        server.expect(requestTo("/test?approved=true"))
                .andExpect(method(HttpMethod.PATCH))
                .andRespond(withSuccess());

        client.patchRequest("/test?approved={approved}", 1L, Map.of("approved", true), null);

        server.verify();
    }

    @Test
    void deleteShouldSendRequestWithUserId() {
        server.expect(requestTo("/test"))
                .andExpect(method(HttpMethod.DELETE))
                .andExpect(header("X-Sharer-User-Id", "1"))
                .andRespond(withSuccess());

        client.deleteRequest("/test", 1L);

        server.verify();
    }

    @Test
    void deleteShouldSendRequestWithoutUserId() {
        server.expect(requestTo("/test"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withSuccess());

        client.deleteRequest("/test");

        server.verify();
    }

    @Test
    void deleteShouldSendRequestWithParameters() {
        server.expect(requestTo("/test?value=one"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withSuccess());

        client.deleteRequest("/test?value={value}", null, Map.of("value", "one"));

        server.verify();
    }

    @Test
    void shouldReturnErrorResponseBody() {
        server.expect(requestTo("/test"))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).body("error"));

        ResponseEntity<Object> response = client.getRequest("/test");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("error", new String((byte[]) response.getBody()));

        server.verify();
    }

    @Test
    void shouldReturnRedirectResponseWithBody() {
        server.expect(requestTo("/test"))
                .andRespond(withStatus(HttpStatus.MOVED_PERMANENTLY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("\"redirect\""));

        ResponseEntity<Object> response = client.getRequest("/test");

        assertEquals(HttpStatus.MOVED_PERMANENTLY, response.getStatusCode());
        assertEquals("redirect", response.getBody());

        server.verify();
    }

    @Test
    void shouldReturnRedirectResponseWithoutBody() {
        server.expect(requestTo("/test"))
                .andRespond(withStatus(HttpStatus.PERMANENT_REDIRECT));

        ResponseEntity<Object> response = client.getRequest("/test");

        assertEquals(HttpStatus.PERMANENT_REDIRECT, response.getStatusCode());
        assertNull(response.getBody());

        server.verify();
    }

    private static class TestClient extends BaseClient {

        TestClient(RestTemplate restTemplate) {
            super(restTemplate, "");
        }

        ResponseEntity<Object> getRequest(String path) {
            return get(path);
        }

        ResponseEntity<Object> getRequest(String path, Long userId) {
            return get(path, userId);
        }

        ResponseEntity<Object> getRequest(String path, Long userId, Map<String, Object> parameters) {
            return get(path, userId, parameters);
        }

        ResponseEntity<Object> postRequest(String path, Object body) {
            return post(path, body);
        }

        ResponseEntity<Object> postRequest(String path, long userId, Object body) {
            return post(path, userId, body);
        }

        ResponseEntity<Object> postRequest(String path, Long userId,
                                           Map<String, Object> parameters, Object body) {
            return post(path, userId, parameters, body);
        }

        ResponseEntity<Object> putRequest(String path, long userId, Object body) {
            return put(path, userId, body);
        }

        ResponseEntity<Object> putRequest(String path, long userId,
                                          Map<String, Object> parameters, Object body) {
            return put(path, userId, parameters, body);
        }

        ResponseEntity<Object> patchRequest(String path, Object body) {
            return patch(path, body);
        }

        ResponseEntity<Object> patchRequest(String path, long userId) {
            return patch(path, userId);
        }

        ResponseEntity<Object> patchRequest(String path, long userId, Object body) {
            return patch(path, userId, body);
        }

        ResponseEntity<Object> patchRequest(String path, Long userId,
                                            Map<String, Object> parameters, Object body) {
            return patch(path, userId, parameters, body);
        }

        ResponseEntity<Object> deleteRequest(String path) {
            return delete(path);
        }

        ResponseEntity<Object> deleteRequest(String path, long userId) {
            return delete(path, userId);
        }

        ResponseEntity<Object> deleteRequest(String path, Long userId,
                                             Map<String, Object> parameters) {
            return delete(path, userId, parameters);
        }
    }
}
