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
package org.sonar.server.v2.api.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RestErrorTest {

  @Test
  void constructor_withMessageOnly_setsMessageAndNullRelatedField() {
    RestError restError = new RestError("Error message");

    assertThat(restError.message()).isEqualTo("Error message");
    assertThat(restError.relatedField()).isNull();
  }

  @Test
  void constructor_withMessageAndRelatedField_setsBothValues() {
    RestError restError = new RestError("Error message", "fieldName");

    assertThat(restError.message()).isEqualTo("Error message");
    assertThat(restError.relatedField()).isEqualTo("fieldName");
  }

  @Test
  void record_equality_worksCorrectly() {
    RestError error1 = new RestError("Error", "field");
    RestError error2 = new RestError("Error", "field");
    RestError error3 = new RestError("Different", "field");

    assertThat(error1).isEqualTo(error2);
    assertThat(error1).isNotEqualTo(error3);
  }

  @Test
  void record_hashCode_isConsistent() {
    RestError error1 = new RestError("Error", "field");
    RestError error2 = new RestError("Error", "field");

    assertThat(error1.hashCode()).isEqualTo(error2.hashCode());
  }
}
