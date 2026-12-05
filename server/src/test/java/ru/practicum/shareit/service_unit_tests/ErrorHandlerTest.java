
package ru.practicum.shareit.service_unit_tests;

import org.junit.jupiter.api.Test;
import ru.practicum.shareit.exception.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorHandlerTest {

    private final ErrorHandler errorHandler = new ErrorHandler();

    @Test
    void errorResponseShouldStoreErrorMessage() {
        ErrorResponse response = new ErrorResponse("Something went wrong");

        assertEquals("Something went wrong", response.error());
    }

    @Test
    void handleConditionsNotMetShouldReturnErrorResponse() {
        ConditionsNotMetException exception =
                new ConditionsNotMetException("Conditions not met");

        ErrorResponse response =
                errorHandler.handleConditionsNotMet(exception);

        assertEquals("Conditions not met", response.error());
    }

    @Test
    void handleNotFoundShouldReturnErrorResponse() {
        NotFoundException exception =
                new NotFoundException("Not found");

        ErrorResponse response = errorHandler.handleNotFound(exception);

        assertEquals("Not found", response.error());
    }

    @Test
    void handleEmailAlreadyExistsShouldReturnErrorResponse() {
        EmailAlreadyExistsException exception =
                new EmailAlreadyExistsException("Email already exists");

        ErrorResponse response =
                errorHandler.handleEmailAlreadyExists(exception);

        assertEquals("Email already exists", response.error());
    }

    @Test
    void handleForbiddenShouldReturnErrorResponse() {
        ForbiddenException exception =
                new ForbiddenException("Forbidden");

        ErrorResponse response = errorHandler.handleForbidden(exception);

        assertEquals("Forbidden", response.error());
    }
}
