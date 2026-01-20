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
package org.sonar.scanner.protocol.input;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FileDataTest {

  @Test
  void constructor_sets_hash_and_revision() {
    FileData fileData = new FileData("abc123", "rev456");

    assertThat(fileData.hash()).isEqualTo("abc123");
    assertThat(fileData.revision()).isEqualTo("rev456");
  }

  @Test
  void constructor_accepts_null_hash() {
    FileData fileData = new FileData(null, "rev456");

    assertThat(fileData.hash()).isNull();
    assertThat(fileData.revision()).isEqualTo("rev456");
  }

  @Test
  void constructor_accepts_null_revision() {
    FileData fileData = new FileData("abc123", null);

    assertThat(fileData.hash()).isEqualTo("abc123");
    assertThat(fileData.revision()).isNull();
  }

  @Test
  void constructor_accepts_both_null() {
    FileData fileData = new FileData(null, null);

    assertThat(fileData.hash()).isNull();
    assertThat(fileData.revision()).isNull();
  }

  @Test
  void hash_returns_hash_value() {
    FileData fileData = new FileData("hashValue", "revValue");

    assertThat(fileData.hash()).isEqualTo("hashValue");
  }

  @Test
  void revision_returns_revision_value() {
    FileData fileData = new FileData("hashValue", "revValue");

    assertThat(fileData.revision()).isEqualTo("revValue");
  }
}
