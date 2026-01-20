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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MessageTest {

  @Test
  void of_createsMessageWithSimpleString() {
    Message message = Message.of("Simple message");

    assertThat(message.getMessage()).isEqualTo("Simple message");
  }

  @Test
  void of_createsMessageWithFormattedString() {
    Message message = Message.of("Error in %s at line %d", "file.java", 42);

    assertThat(message.getMessage()).isEqualTo("Error in file.java at line 42");
  }

  @Test
  void of_throwsIllegalArgumentException_whenFormatIsNull() {
    assertThatThrownBy(() -> Message.of(null))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Message cannot be empty");
  }

  @Test
  void of_throwsIllegalArgumentException_whenFormatIsEmpty() {
    assertThatThrownBy(() -> Message.of(""))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Message cannot be empty");
  }

  @Test
  void getMessage_returnsFormattedMessage() {
    Message message = Message.of("Value: %s", "test");

    assertThat(message.getMessage()).isEqualTo("Value: test");
  }

  @Test
  void equals_returnsTrueForSameMessage() {
    Message message1 = Message.of("Same message");
    Message message2 = Message.of("Same message");

    assertThat(message1).isEqualTo(message2);
  }

  @Test
  void equals_returnsFalseForDifferentMessage() {
    Message message1 = Message.of("Message 1");
    Message message2 = Message.of("Message 2");

    assertThat(message1).isNotEqualTo(message2);
  }

  @Test
  void equals_returnsTrueForSameInstance() {
    Message message = Message.of("Test");

    assertThat(message).isEqualTo(message);
  }

  @Test
  void equals_returnsFalseForNull() {
    Message message = Message.of("Test");

    assertThat(message).isNotEqualTo(null);
  }

  @Test
  void equals_returnsFalseForDifferentClass() {
    Message message = Message.of("Test");

    assertThat(message).isNotEqualTo("Test");
  }

  @Test
  void hashCode_isSameForEqualMessages() {
    Message message1 = Message.of("Same message");
    Message message2 = Message.of("Same message");

    assertThat(message1.hashCode()).isEqualTo(message2.hashCode());
  }

  @Test
  void toString_returnsMessage() {
    Message message = Message.of("Test message");

    assertThat(message.toString()).isEqualTo("Test message");
  }
}
