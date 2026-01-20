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
package org.sonar.test.html;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class HtmlFragmentAssertTest {

  @Test
  public void hasParagraph_returns_paragraph_assert() {
    String html = "<p>Hello World</p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html).hasParagraph();

    assertThat(result).isNotNull();
  }

  @Test
  public void hasParagraph_with_text_verifies_text() {
    String html = "<p>Hello World</p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html).hasParagraph("Hello World");

    assertThat(result).isNotNull();
  }

  @Test
  public void hasParagraph_fails_when_no_block_elements() {
    String html = "plain text without blocks";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html).hasParagraph())
      .isInstanceOf(AssertionError.class)
      .hasMessageContaining("no bloc in fragment");
  }

  @Test
  public void hasParagraph_fails_when_first_block_is_not_paragraph() {
    String html = "<div>Not a paragraph</div>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html).hasParagraph())
      .isInstanceOf(AssertionError.class)
      .hasMessageContaining("next block is not a <p>");
  }

  @Test
  public void hasParagraph_with_text_fails_when_text_does_not_match() {
    String html = "<p>Hello World</p>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html).hasParagraph("Different Text"))
      .isInstanceOf(AssertionError.class);
  }

  @Test
  public void hasParagraph_works_with_multiple_paragraphs() {
    String html = "<p>First</p><p>Second</p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html).hasParagraph("First");

    assertThat(result).isNotNull();
  }

  @Test
  public void hasParagraph_ignores_inline_elements() {
    String html = "<span>inline</span><p>Paragraph</p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html).hasParagraph("Paragraph");

    assertThat(result).isNotNull();
  }
}
