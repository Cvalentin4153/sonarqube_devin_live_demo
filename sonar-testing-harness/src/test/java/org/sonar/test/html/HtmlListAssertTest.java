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

public class HtmlListAssertTest {

  @Test
  public void withItemTexts_verifies_list_items() {
    String html = "<p>Intro</p><ul><li>Item 1</li><li>Item 2</li></ul>";

    HtmlListAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasList()
      .withItemTexts("Item 1", "Item 2");

    assertThat(result).isNotNull();
  }

  @Test
  public void withItemTexts_works_with_ordered_list() {
    String html = "<p>Intro</p><ol><li>First</li><li>Second</li></ol>";

    HtmlListAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasList()
      .withItemTexts("First", "Second");

    assertThat(result).isNotNull();
  }

  @Test
  public void withItemTexts_fails_when_items_do_not_match() {
    String html = "<p>Intro</p><ul><li>Item 1</li><li>Item 2</li></ul>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasList()
      .withItemTexts("Wrong", "Items"))
      .isInstanceOf(AssertionError.class);
  }

  @Test
  public void hasParagraph_navigates_from_list_to_paragraph() {
    String html = "<p>Intro</p><ul><li>Item</li></ul><p>After list</p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasList()
      .hasParagraph("After list");

    assertThat(result).isNotNull();
  }

  @Test
  public void hasParagraph_fails_when_no_more_blocks() {
    String html = "<p>Intro</p><ul><li>Item</li></ul>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasList()
      .hasParagraph())
      .isInstanceOf(AssertionError.class)
      .hasMessageContaining("no more block");
  }

  @Test
  public void hasEmptyParagraph_passes_for_empty_paragraph_after_list() {
    String html = "<p>Intro</p><ul><li>Item</li></ul><p></p>";

    HtmlParagraphAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasList()
      .hasEmptyParagraph();

    assertThat(result).isNotNull();
  }

  @Test
  public void withLinkOn_verifies_link_in_list() {
    String html = "<p>Intro</p><ul><li><a href=\"http://example.com\">Link</a></li></ul>";

    HtmlListAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasList()
      .withLinkOn("Link");

    assertThat(result).isNotNull();
  }

  @Test
  public void withLink_verifies_link_text_and_href_in_list() {
    String html = "<p>Intro</p><ul><li><a href=\"http://example.com\">Link</a></li></ul>";

    HtmlListAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasList()
      .withLink("Link", "http://example.com");

    assertThat(result).isNotNull();
  }

  @Test
  public void withoutLink_passes_when_no_links_in_list() {
    String html = "<p>Intro</p><ul><li>No link</li></ul>";

    HtmlListAssert result = HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasList()
      .withoutLink();

    assertThat(result).isNotNull();
  }

  @Test
  public void verifyIsList_fails_for_non_list_element() {
    String html = "<p>Intro</p><div>Not a list</div>";

    assertThatThrownBy(() -> HtmlFragmentAssert.assertThat(html)
      .hasParagraph()
      .hasList())
      .isInstanceOf(AssertionError.class)
      .hasMessageContaining("next block is neither a <ul> nor a <ol>");
  }
}
