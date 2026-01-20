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
import org.hamcrest.Matcher;
import org.hamcrest.StringDescription;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.sonar.test.Matchers.regexMatcher;

public class MatchersTest {

  @Test
  public void hasOnlyPrivateConstructors() {
    assertThat(TestUtils.hasOnlyPrivateConstructors(Matchers.class)).isTrue();
  }

  @Test
  public void regexMatcher_matches_when_string_matches_regex() {
    Matcher<String> matcher = regexMatcher("hello.*world");

    assertThat(matcher.matches("hello world")).isTrue();
    assertThat(matcher.matches("hello beautiful world")).isTrue();
    assertThat(matcher.matches("helloworld")).isTrue();
  }

  @Test
  public void regexMatcher_does_not_match_when_string_does_not_match_regex() {
    Matcher<String> matcher = regexMatcher("hello.*world");

    assertThat(matcher.matches("goodbye world")).isFalse();
    assertThat(matcher.matches("hello")).isFalse();
    assertThat(matcher.matches("world")).isFalse();
    assertThat(matcher.matches("")).isFalse();
  }

  @Test
  public void regexMatcher_matches_exact_pattern() {
    Matcher<String> matcher = regexMatcher("^exact$");

    assertThat(matcher.matches("exact")).isTrue();
    assertThat(matcher.matches("not exact")).isFalse();
    assertThat(matcher.matches("exact not")).isFalse();
  }

  @Test
  public void regexMatcher_matches_with_special_characters() {
    Matcher<String> matcher = regexMatcher("\\d{3}-\\d{4}");

    assertThat(matcher.matches("123-4567")).isTrue();
    assertThat(matcher.matches("abc-defg")).isFalse();
  }

  @Test
  public void regexMatcher_describeTo_includes_regex() {
    Matcher<String> matcher = regexMatcher("test.*pattern");
    Description description = new StringDescription();

    matcher.describeTo(description);

    assertThat(description.toString())
      .contains("matching regex")
      .contains("test.*pattern");
  }
}
