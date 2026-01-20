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

import org.junit.jupiter.api.Test;

import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static org.assertj.core.api.Assertions.assertThat;

class TemplateMatchingKeyExceptionTest {

  @Test
  void constructor_setsErrorMessageAndHttpCode() {
    TemplateMatchingKeyException exception = new TemplateMatchingKeyException("Key collision detected");

    assertThat(exception.getMessage()).isEqualTo("Key collision detected");
    assertThat(exception.httpCode()).isEqualTo(HTTP_BAD_REQUEST);
  }

  @Test
  void errors_returnsSingletonListWithErrorMessage() {
    TemplateMatchingKeyException exception = new TemplateMatchingKeyException("Duplicate key");

    assertThat(exception.errors()).containsExactly("Duplicate key");
  }

  @Test
  void toString_containsErrors() {
    TemplateMatchingKeyException exception = new TemplateMatchingKeyException("Template error");

    assertThat(exception.toString()).contains("errors=[Template error]");
  }

  @Test
  void exception_extendsServerException() {
    TemplateMatchingKeyException exception = new TemplateMatchingKeyException("Error");

    assertThat(exception).isInstanceOf(ServerException.class);
  }
}
