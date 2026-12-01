
package dk.via.sep3.drivia.tier2.controller;

import dk.via.sep3.drivia.tier2.dto.response.ErrorResponse;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

  private GlobalExceptionHandler exceptionHandler;

  @BeforeEach
  void setUp() {
    exceptionHandler = new GlobalExceptionHandler();
  }

  @Test
  void notFoundReturns404() {
    StatusRuntimeException exception =
        new StatusRuntimeException(
            Status.NOT_FOUND.withDescription("Vehicle not found"));

    ResponseEntity<ErrorResponse> response =
        exceptionHandler.handleGrpcException(exception);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertEquals("Vehicle not found", response.getBody().message());
  }

  @Test
  void invalidArgumentReturns400() {
    StatusRuntimeException exception =
        new StatusRuntimeException(
            Status.INVALID_ARGUMENT.withDescription("Invalid input"));

    ResponseEntity<ErrorResponse> response =
        exceptionHandler.handleGrpcException(exception);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("Invalid input", response.getBody().message());
  }

  @Test
  void alreadyExistsReturns409() {
    StatusRuntimeException exception =
        new StatusRuntimeException(
            Status.ALREADY_EXISTS.withDescription("Already exists"));

    ResponseEntity<ErrorResponse> response =
        exceptionHandler.handleGrpcException(exception);

    assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    assertEquals("Already exists", response.getBody().message());
  }

  @Test
  void failedPreconditionReturns409() {
    StatusRuntimeException exception =
        new StatusRuntimeException(
            Status.FAILED_PRECONDITION.withDescription("Operation not allowed"));

    ResponseEntity<ErrorResponse> response =
        exceptionHandler.handleGrpcException(exception);

    assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    assertEquals("Operation not allowed", response.getBody().message());
  }

  @Test
  void unauthenticatedReturns401() {
    StatusRuntimeException exception =
        new StatusRuntimeException(
            Status.UNAUTHENTICATED.withDescription("Not authenticated"));

    ResponseEntity<ErrorResponse> response =
        exceptionHandler.handleGrpcException(exception);

    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    assertEquals("Not authenticated", response.getBody().message());
  }

  @Test
  void permissionDeniedReturns403() {
    StatusRuntimeException exception =
        new StatusRuntimeException(
            Status.PERMISSION_DENIED.withDescription("Access denied"));

    ResponseEntity<ErrorResponse> response =
        exceptionHandler.handleGrpcException(exception);

    assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    assertEquals("Access denied", response.getBody().message());
  }

  @Test
  void unavailableReturns503WithGenericMessage() {
    StatusRuntimeException exception =
        new StatusRuntimeException(
            Status.UNAVAILABLE.withDescription("Internal Tier 3 details"));

    ResponseEntity<ErrorResponse> response =
        exceptionHandler.handleGrpcException(exception);

    assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
    assertEquals(
        "Something went wrong. Please try again later.",
        response.getBody().message()
    );
  }

  @Test
  void internalErrorReturns500WithGenericMessage() {
    StatusRuntimeException exception =
        new StatusRuntimeException(
            Status.INTERNAL.withDescription("Internal server details"));

    ResponseEntity<ErrorResponse> response =
        exceptionHandler.handleGrpcException(exception);

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    assertEquals(
        "Something went wrong. Please try again later.",
        response.getBody().message()
    );
  }

  @Test
  void clientErrorWithoutDescriptionReturnsGenericMessage() {
    StatusRuntimeException exception =
        new StatusRuntimeException(Status.NOT_FOUND);

    ResponseEntity<ErrorResponse> response =
        exceptionHandler.handleGrpcException(exception);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertEquals(
        "Something went wrong. Please try again later.",
        response.getBody().message()
    );
  }
}
