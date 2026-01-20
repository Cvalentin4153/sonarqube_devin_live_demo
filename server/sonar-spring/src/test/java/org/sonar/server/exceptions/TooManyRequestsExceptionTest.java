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

import static org.assertj.core.api.Assertions.assertThat;

class TooManyRequestsExceptionTest {

  @Test
  void constructor_setsMessage() {
    TooManyRequestsException exception = new TooManyRequestsException("Rate limit exceeded");

    assertThat(exception.getMessage()).isEqualTo("Rate limit exceeded");
  }

  @Test
  void exception_isRuntimeException() {
    TooManyRequestsException exception = new TooManyRequestsException("Too many requests");

    assertThat(exception).isInstanceOf(RuntimeException.class);
  }
}
