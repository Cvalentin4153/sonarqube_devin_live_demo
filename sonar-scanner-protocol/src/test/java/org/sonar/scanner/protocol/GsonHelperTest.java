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
package org.sonar.scanner.protocol;

import com.google.gson.Gson;
import java.util.Date;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GsonHelperTest {

  @Test
  void create_returns_gson_instance() {
    Gson gson = GsonHelper.create();

    assertThat(gson).isNotNull();
  }

  @Test
  void create_returns_gson_with_pretty_printing() {
    Gson gson = GsonHelper.create();

    TestObject obj = new TestObject("test", 123);
    String json = gson.toJson(obj);

    assertThat(json).contains("\n");
  }

  @Test
  void create_returns_gson_with_date_format() {
    Gson gson = GsonHelper.create();

    Date date = new Date(1609459200000L);
    DateWrapper wrapper = new DateWrapper(date);
    String json = gson.toJson(wrapper);

    assertThat(json).contains("2021-01-01");
  }

  @Test
  void create_can_serialize_and_deserialize_objects() {
    Gson gson = GsonHelper.create();

    TestObject original = new TestObject("value", 42);
    String json = gson.toJson(original);
    TestObject deserialized = gson.fromJson(json, TestObject.class);

    assertThat(deserialized.name).isEqualTo(original.name);
    assertThat(deserialized.count).isEqualTo(original.count);
  }

  private static class TestObject {
    String name;
    int count;

    TestObject(String name, int count) {
      this.name = name;
      this.count = count;
    }
  }

  private static class DateWrapper {
    Date date;

    DateWrapper(Date date) {
      this.date = date;
    }
  }
}
