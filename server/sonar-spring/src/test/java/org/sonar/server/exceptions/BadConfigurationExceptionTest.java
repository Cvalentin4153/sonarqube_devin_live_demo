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

class BadConfigurationExceptionTest {

  @Test
  void constructor_setsScopeAndErrorMessage() {
    BadConfigurationException exception = new BadConfigurationException("project", "Invalid configuration");

    assertThat(exception.scope()).isEqualTo("project");
    assertThat(exception.getMessage()).isEqualTo("Invalid configuration");
    assertThat(exception.httpCode()).isEqualTo(HTTP_BAD_REQUEST);
  }

  @Test
  void errors_returnsSingletonListWithErrorMessage() {
    BadConfigurationException exception = new BadConfigurationException("global", "Missing property");

    assertThat(exception.errors()).containsExactly("Missing property");
  }

  @Test
  void toString_containsScopeAndErrors() {
    BadConfigurationException exception = new BadConfigurationException("organization", "Config error");

    String result = exception.toString();

    assertThat(result).contains("scope=organization");
    assertThat(result).contains("errors=[Config error]");
  }

  @Test
  void exception_extendsServerException() {
    BadConfigurationException exception = new BadConfigurationException("scope", "error");

    assertThat(exception).isInstanceOf(ServerException.class);
  }
}
