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

public class HtmlParagraphAssertTest {

  @Test
  public void withText_verifies_paragraph_text() {
    String html = "<p>Hello World</p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html).hasParagraph().withText("Hello World");

    assertThat(result).isNotNull();
  }

  @Test
  public void withText_fails_when_text_does_not_match() {
    String html = "<p>Hello World</p>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html).hasParagraph().withText("Different"))
      .isInstanceOf(AssertionError.class);
  }

  @Test
  public void hasParagraph_navigates_to_next_paragraph() {
    String html = "<p>First</p><p>Second</p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasParagraph("Second");

    assertThat(result).isNotNull();
  }

  @Test
  public void hasParagraph_fails_when_no_more_blocks() {
    String html = "<p>Only one</p>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html).hasParagraph().hasParagraph())
      .isInstanceOf(AssertionError.class)
      .hasMessageContaining("no more bloc");
  }

  @Test
  public void hasEmptyParagraph_passes_for_empty_paragraph() {
    String html = "<p>First</p><p></p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasEmptyParagraph();

    assertThat(result).isNotNull();
  }

  @Test
  public void hasEmptyParagraph_passes_for_nbsp_paragraph() {
    String html = "<p>First</p><p>&nbsp;</p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasEmptyParagraph();

    assertThat(result).isNotNull();
  }

  @Test
  public void noMoreBlock_passes_when_no_more_blocks() {
    String html = "<p>Only one</p>";

    HtmlFragmentAssert.assertThat(html).hasParagraph().noMoreBlock();
  }

  @Test
  public void noMoreBlock_fails_when_more_blocks_exist() {
    String html = "<p>First</p><p>Second</p>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html).hasParagraph().noMoreBlock())
      .isInstanceOf(AssertionError.class)
      .hasMessageContaining("there are still some paragraph");
  }

  @Test
  public void withLines_verifies_lines_separated_by_br() {
    String html = "<p>Line 1<br>Line 2</p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .withLines("Line 1", "Line 2");

    assertThat(result).isNotNull();
  }

  @Test
  public void withLines_fails_when_lines_do_not_match() {
    String html = "<p>Line 1<br>Line 2</p>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html).hasParagraph().withLines("Wrong", "Lines"))
      .isInstanceOf(AssertionError.class);
  }

  @Test
  public void withLinkOn_verifies_link_text() {
    String html = "<p><a href=\"http://example.com\">Click here</a></p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .withLinkOn("Click here");

    assertThat(result).isNotNull();
  }

  @Test
  public void withLinkOn_fails_when_link_not_found() {
    String html = "<p>No links here</p>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html).hasParagraph().withLinkOn("Click here"))
      .isInstanceOf(AssertionError.class)
      .hasMessageContaining("no link in bloc");
  }

  @Test
  public void withLink_verifies_link_text_and_href() {
    String html = "<p><a href=\"http://example.com\">Click here</a></p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .withLink("Click here", "http://example.com");

    assertThat(result).isNotNull();
  }

  @Test
  public void withLink_fails_when_href_does_not_match() {
    String html = "<p><a href=\"http://example.com\">Click here</a></p>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html).hasParagraph().withLink("Click here", "http://wrong.com"))
      .isInstanceOf(AssertionError.class)
      .hasMessageContaining("link with text");
  }

  @Test
  public void withoutLink_passes_when_no_links() {
    String html = "<p>No links here</p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .withoutLink();

    assertThat(result).isNotNull();
  }

  @Test
  public void withoutLink_fails_when_links_exist() {
    String html = "<p><a href=\"http://example.com\">Link</a></p>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html).hasParagraph().withoutLink())
      .isInstanceOf(AssertionError.class);
  }

  @Test
  public void withEmphasisOn_verifies_em_text() {
    String html = "<p>This is <em>emphasized</em> text</p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .withEmphasisOn("emphasized");

    assertThat(result).isNotNull();
  }

  @Test
  public void withEmphasisOn_fails_when_no_em() {
    String html = "<p>No emphasis here</p>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html).hasParagraph().withEmphasisOn("emphasized"))
      .isInstanceOf(AssertionError.class)
      .hasMessageContaining("no <em> in block");
  }

  @Test
  public void withSmallOn_verifies_small_text() {
    String html = "<p>This is <small>small</small> text</p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .withSmallOn("small");

    assertThat(result).isNotNull();
  }

  @Test
  public void withSmallOn_fails_when_no_small() {
    String html = "<p>No small text here</p>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html).hasParagraph().withSmallOn("small"))
      .isInstanceOf(AssertionError.class)
      .hasMessageContaining("no <small> in block");
  }

  @Test
  public void hasList_navigates_to_list() {
    String html = "<p>Intro</p><ul><li>Item 1</li><li>Item 2</li></ul>";

    HtmlListAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasList();

    assertThat(result).isNotNull();
  }

  @Test
  public void hasList_with_items_verifies_item_texts() {
    String html = "<p>Intro</p><ul><li>Item 1</li><li>Item 2</li></ul>";

    HtmlListAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasList("Item 1", "Item 2");

    assertThat(result).isNotNull();
  }
}
