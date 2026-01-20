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
package org.sonar.server.exceptions;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BadRequestExceptionTest {

  @Test
  void create_withSingleMessage() {
    BadRequestException exception = BadRequestException.create("Invalid input");

    assertThat(exception.getMessage()).isEqualTo("Invalid input");
    assertThat(exception.errors()).containsExactly("Invalid input");
    assertThat(exception.httpCode()).isEqualTo(HTTP_BAD_REQUEST);
  }

  @Test
  void create_withMultipleMessages() {
    BadRequestException exception = BadRequestException.create("Error 1", "Error 2", "Error 3");

    assertThat(exception.getMessage()).isEqualTo("Error 1");
    assertThat(exception.errors()).containsExactly("Error 1", "Error 2", "Error 3");
  }

  @Test
  void create_withList() {
    List<String> errors = Arrays.asList("First error", "Second error");

    BadRequestException exception = BadRequestException.create(errors);

    assertThat(exception.errors()).containsExactly("First error", "Second error");
  }

  @Test
  void create_throwsIllegalArgumentException_whenEmptyList() {
    assertThatThrownBy(() -> BadRequestException.create(Collections.emptyList()))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("At least one error message is required");
  }

  @Test
  void create_throwsIllegalArgumentException_whenNullMessageInList() {
    List<String> errors = Arrays.asList("Valid", null);

    assertThatThrownBy(() -> BadRequestException.create(errors))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Message cannot be empty");
  }

  @Test
  void create_throwsIllegalArgumentException_whenEmptyMessageInList() {
    List<String> errors = Arrays.asList("Valid", "");

    assertThatThrownBy(() -> BadRequestException.create(errors))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Message cannot be empty");
  }

  @Test
  void createWithRelatedField_setsMessageAndField() {
    BadRequestException exception = BadRequestException.createWithRelatedField("Invalid value", "fieldName");

    assertThat(exception.getMessage()).isEqualTo("Invalid value");
    assertThat(exception.getRelatedField()).contains("fieldName");
  }

  @Test
  void createWithRelatedField_throwsIllegalArgumentException_whenMessageIsEmpty() {
    assertThatThrownBy(() -> BadRequestException.createWithRelatedField("", "field"))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Message cannot be empty");
  }

  @Test
  void createWithRelatedField_throwsIllegalArgumentException_whenFieldIsEmpty() {
    assertThatThrownBy(() -> BadRequestException.createWithRelatedField("message", ""))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Related field cannot be empty");
  }

  @Test
  void checkRequest_doesNotThrow_whenExpressionIsTrue() {
    BadRequestException.checkRequest(true, "Should not throw");
  }

  @Test
  void checkRequest_throwsBadRequestException_whenExpressionIsFalse() {
    assertThatThrownBy(() -> BadRequestException.checkRequest(false, "Value %s is invalid", "xyz"))
      .isInstanceOf(BadRequestException.class)
      .hasMessage("Value xyz is invalid");
  }

  @Test
  void checkRequest_withList_doesNotThrow_whenExpressionIsTrue() {
    BadRequestException.checkRequest(true, Arrays.asList("Error 1", "Error 2"));
  }

  @Test
  void checkRequest_withList_throwsBadRequestException_whenExpressionIsFalse() {
    List<String> errors = Arrays.asList("Error 1", "Error 2");

    assertThatThrownBy(() -> BadRequestException.checkRequest(false, errors))
      .isInstanceOf(BadRequestException.class)
      .hasMessage("Error 1");
  }

  @Test
  void throwBadRequestException_throwsException() {
    assertThatThrownBy(() -> BadRequestException.throwBadRequestException("Error %s", "message"))
      .isInstanceOf(BadRequestException.class)
      .hasMessage("Error message");
  }

  @Test
  void getRelatedField_returnsEmptyOptional_whenNoRelatedField() {
    BadRequestException exception = BadRequestException.create("Error");

    assertThat(exception.getRelatedField()).isEmpty();
  }

  @Test
  void toString_containsErrors() {
    BadRequestException exception = BadRequestException.create("Test error");

    assertThat(exception.toString()).contains("errors=[Test error]");
  }

  @Test
  void toString_containsRelatedField_whenPresent() {
    BadRequestException exception = BadRequestException.createWithRelatedField("Error", "myField");

    String result = exception.toString();

    assertThat(result).contains("errors=[Error]");
    assertThat(result).contains("relatedField=myField");
  }

  @Test
  void toString_omitsRelatedField_whenNull() {
    BadRequestException exception = BadRequestException.create("Error");

    String result = exception.toString();

    assertThat(result).contains("errors=[Error]");
    assertThat(result).doesNotContain("relatedField");
  }

  @Test
  void exception_extendsServerException() {
    BadRequestException exception = BadRequestException.create("Error");

    assertThat(exception).isInstanceOf(ServerException.class);
  }
}
