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

import java.util.Optional;
import org.junit.jupiter.api.Test;

import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NotFoundExceptionTest {

  @Test
  void constructor_setsMessageAndHttpCode() {
    NotFoundException exception = new NotFoundException("Resource not found");

    assertThat(exception.getMessage()).isEqualTo("Resource not found");
    assertThat(exception.httpCode()).isEqualTo(HTTP_NOT_FOUND);
  }

  @Test
  void checkFound_returnsValue_whenNotNull() {
    String value = "test";

    String result = NotFoundException.checkFound(value, "Not found");

    assertThat(result).isEqualTo("test");
  }

  @Test
  void checkFound_throwsNotFoundException_whenNull() {
    assertThatThrownBy(() -> NotFoundException.checkFound(null, "Resource %s not found", "xyz"))
      .isInstanceOf(NotFoundException.class)
      .hasMessage("Resource xyz not found");
  }

  @Test
  void checkFoundWithOptional_returnsValue_whenPresent() {
    Optional<String> value = Optional.of("test");

    String result = NotFoundException.checkFoundWithOptional(value, "Not found");

    assertThat(result).isEqualTo("test");
  }

  @Test
  void checkFoundWithOptional_throwsNotFoundException_whenEmpty() {
    Optional<String> value = Optional.empty();

    assertThatThrownBy(() -> NotFoundException.checkFoundWithOptional(value, "Item %s not found", "abc"))
      .isInstanceOf(NotFoundException.class)
      .hasMessage("Item abc not found");
  }

  @Test
  void exception_extendsServerException() {
    NotFoundException exception = new NotFoundException("Error");

    assertThat(exception).isInstanceOf(ServerException.class);
  }
}
