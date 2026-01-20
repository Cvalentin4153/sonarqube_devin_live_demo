/*
 * SonarQube
 * Copyright (C) 2009-2025 SonarSource Sàrl
 * mailto:info AT sonarsource DOT com
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */
package org.sonar.server.v2.common;

import java.io.FileNotFoundException;
import java.nio.file.AccessDeniedException;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sonar.server.exceptions.BadRequestException;
import org.sonar.server.exceptions.ServerException;
import org.sonar.server.exceptions.TooManyRequestsException;
import org.sonar.server.v2.api.model.RestError;
import org.springframework.core.convert.ConversionFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class RestResponseEntityExceptionHandlerTest {

  private RestResponseEntityExceptionHandler handler;

  @BeforeEach
  void setUp() {
    handler = new RestResponseEntityExceptionHandler();
  }

  @Test
  void handleHttpMessageNotReadableException_returnsBadRequest() {
    HttpMessageNotReadableException ex = mock(HttpMessageNotReadableException.class);

    ResponseEntity<RestError> response = handler.handleHttpMessageNotReadableException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Invalid request format.");
  }

  @Test
  void handleMethodArgumentTypeMismatchException_returnsBadRequest() {
    MethodArgumentTypeMismatchException ex = mock(MethodArgumentTypeMismatchException.class);

    ResponseEntity<RestError> response = handler.handleMethodArgumentTypeMismatchException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Invalid parameter type.");
  }

  @Test
  void handleConversionFailedException_returnsBadRequest() {
    ConversionFailedException ex = mock(ConversionFailedException.class);

    ResponseEntity<RestError> response = handler.handleConversionFailedException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Failed to convert value.");
  }

  @Test
  void handleHttpRequestMethodNotSupportedException_returnsMethodNotAllowed() {
    HttpRequestMethodNotSupportedException ex = mock(HttpRequestMethodNotSupportedException.class);

    ResponseEntity<RestError> response = handler.handleHttpRequestMethodNotSupportedException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Method not supported.");
  }

  @Test
  void handleHttpMediaTypeNotSupportedException_returnsUnsupportedMediaType() {
    HttpMediaTypeNotSupportedException ex = mock(HttpMediaTypeNotSupportedException.class);

    ResponseEntity<RestError> response = handler.handleHttpMediaTypeNotSupportedException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Unsupported media type.");
  }

  @Test
  void handleHttpMediaTypeNotAcceptableException_returnsNotAcceptable() {
    HttpMediaTypeNotAcceptableException ex = mock(HttpMediaTypeNotAcceptableException.class);

    ResponseEntity<RestError> response = handler.handleHttpMediaTypeNotAcceptableException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_ACCEPTABLE);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("The requested media type is not acceptable.");
  }

  @Test
  void handleIllegalArgumentException_returnsBadRequestWithExceptionMessage() {
    IllegalArgumentException ex = new IllegalArgumentException("Invalid argument provided");

    ResponseEntity<RestError> response = handler.handleIllegalArgumentException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Invalid argument provided");
  }

  @Test
  void handleBadRequests_withNoSuchElementException_returnsBadRequest() {
    NoSuchElementException ex = new NoSuchElementException("Element not found");

    ResponseEntity<RestError> response = handler.handleBadRequests(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Bad request.");
  }

  @Test
  void handleMaxUploadSizeExceededException_returnsPayloadTooLarge() {
    MaxUploadSizeExceededException ex = new MaxUploadSizeExceededException(1024);

    ResponseEntity<RestError> response = handler.handleMaxUploadSizeExceededException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("The uploaded file exceeds the maximum allowed size.");
  }

  @Test
  void handleTooManyRequestsException_returnsTooManyRequests() {
    TooManyRequestsException ex = new TooManyRequestsException("Rate limit exceeded");

    ResponseEntity<RestError> response = handler.handleTooManyRequestsException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Rate limit exceeded");
  }

  @Test
  void handleTooManyRequestsException_withNullMessage_returnsDefaultMessage() {
    TooManyRequestsException ex = new TooManyRequestsException(null);

    ResponseEntity<RestError> response = handler.handleTooManyRequestsException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Too many requests. Please try again later.");
  }

  @Test
  void handleAccessDeniedException_returnsForbidden() {
    AccessDeniedException ex = new AccessDeniedException("Access denied");

    ResponseEntity<RestError> response = handler.handleAccessDeniedException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Access denied.");
  }

  @Test
  void handleIllegalStateException_returnsInternalServerError() {
    IllegalStateException ex = new IllegalStateException("Invalid state");

    ResponseEntity<RestError> response = handler.handleIllegalStateException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Invalid state");
  }

  @Test
  void handleResourceNotFoundException_withFileNotFoundException_returnsNotFound() {
    FileNotFoundException ex = new FileNotFoundException("File not found");

    ResponseEntity<RestError> response = handler.handleResourceNotFoundException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Resource not found.");
  }

  @Test
  void handleAsyncRequestTimeoutException_returnsServiceUnavailable() {
    AsyncRequestTimeoutException ex = new AsyncRequestTimeoutException();

    ResponseEntity<RestError> response = handler.handleAsyncRequestTimeoutException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("The request timed out.");
  }

  @Test
  void handleServerException_returnsCorrectHttpStatus() {
    ServerException ex = new ServerException(403, "Forbidden access");

    ResponseEntity<RestError> response = handler.handleServerException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Forbidden access");
  }

  @Test
  void handleServerException_withUnknownHttpCode_returnsInternalServerError() {
    ServerException ex = new ServerException(999, "Unknown error");

    ResponseEntity<RestError> response = handler.handleServerException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Unknown error");
  }

  @Test
  void handleBadRequestException_withRelatedField_returnsFieldInResponse() {
    BadRequestException ex = BadRequestException.createWithRelatedField("Invalid value", "fieldName");

    ResponseEntity<RestError> response = handler.handleBadRequestException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Invalid value");
    assertThat(response.getBody().relatedField()).isEqualTo("fieldName");
  }

  @Test
  void handleBadRequestException_withoutRelatedField_delegatesToServerExceptionHandler() {
    BadRequestException ex = BadRequestException.create("Simple error");

    ResponseEntity<RestError> response = handler.handleBadRequestException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("Simple error");
    assertThat(response.getBody().relatedField()).isNull();
  }

  @Test
  void handleUnhandledException_returnsInternalServerError() {
    Exception ex = new Exception("Unexpected error");

    ResponseEntity<RestError> response = handler.handleUnhandledException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().message()).isEqualTo("An unexpected error occurred. Please contact support if the problem persists.");
  }
}
