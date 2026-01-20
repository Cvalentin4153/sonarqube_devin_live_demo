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
package org.sonar.test;

import org.hamcrest.Description;
import org.hamcrest.StringDescription;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.sonar.test.ExceptionCauseMatcher.hasType;

public class ExceptionCauseMatcherTest {

  @Test
  public void hasType_matches_exact_type() {
    ExceptionCauseMatcher matcher = hasType(IllegalArgumentException.class);

    assertThat(matcher.matches(new IllegalArgumentException())).isTrue();
    assertThat(matcher.matches(new IllegalStateException())).isFalse();
    assertThat(matcher.matches(new RuntimeException())).isFalse();
  }

  @Test
  public void hasType_matches_subtype() {
    ExceptionCauseMatcher matcher = hasType(RuntimeException.class);

    assertThat(matcher.matches(new IllegalArgumentException())).isTrue();
    assertThat(matcher.matches(new IllegalStateException())).isTrue();
    assertThat(matcher.matches(new RuntimeException())).isTrue();
    assertThat(matcher.matches(new Exception())).isFalse();
  }

  @Test
  public void andMessage_matches_when_message_contains_expected() {
    ExceptionCauseMatcher matcher = hasType(IllegalArgumentException.class)
      .andMessage("expected message");

    assertThat(matcher.matches(new IllegalArgumentException("this is the expected message here"))).isTrue();
    assertThat(matcher.matches(new IllegalArgumentException("expected message"))).isTrue();
    assertThat(matcher.matches(new IllegalArgumentException("different message"))).isFalse();
  }

  @Test
  public void andMessage_does_not_match_wrong_type() {
    ExceptionCauseMatcher matcher = hasType(IllegalArgumentException.class)
      .andMessage("expected message");

    assertThat(matcher.matches(new IllegalStateException("expected message"))).isFalse();
  }

  @Test
  public void andMessage_requires_non_null() {
    assertThatThrownBy(() -> hasType(IllegalArgumentException.class).andMessage(null))
      .isInstanceOf(NullPointerException.class);
  }

  @Test
  public void andNoMessage_matches_when_message_is_null() {
    ExceptionCauseMatcher matcher = hasType(IllegalArgumentException.class)
      .andNoMessage();

    assertThat(matcher.matches(new IllegalArgumentException())).isTrue();
    assertThat(matcher.matches(new IllegalArgumentException((String) null))).isTrue();
    assertThat(matcher.matches(new IllegalArgumentException("some message"))).isFalse();
  }

  @Test
  public void andNoMessage_does_not_match_wrong_type() {
    ExceptionCauseMatcher matcher = hasType(IllegalArgumentException.class)
      .andNoMessage();

    assertThat(matcher.matches(new IllegalStateException())).isFalse();
  }

  @Test
  public void describeTo_with_type_only() {
    ExceptionCauseMatcher matcher = hasType(IllegalArgumentException.class);
    Description description = new StringDescription();

    matcher.describeTo(description);

    assertThat(description.toString())
      .contains("of type")
      .contains("IllegalArgumentException")
      .contains("but");
  }

  @Test
  public void describeTo_with_message() {
    ExceptionCauseMatcher matcher = hasType(IllegalArgumentException.class)
      .andMessage("expected");
    Description description = new StringDescription();

    matcher.describeTo(description);

    assertThat(description.toString())
      .contains("of type")
      .contains("IllegalArgumentException")
      .contains("and message")
      .contains("expected")
      .contains("but");
  }

  @Test
  public void describeTo_with_no_message() {
    ExceptionCauseMatcher matcher = hasType(IllegalArgumentException.class)
      .andNoMessage();
    Description description = new StringDescription();

    matcher.describeTo(description);

    assertThat(description.toString())
      .contains("of type")
      .contains("IllegalArgumentException")
      .contains("and no message")
      .contains("but");
  }
}
