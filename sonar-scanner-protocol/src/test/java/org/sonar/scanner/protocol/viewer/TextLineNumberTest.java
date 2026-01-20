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
package org.sonar.scanner.protocol.viewer;

import java.awt.Color;
import java.awt.GraphicsEnvironment;
import javax.swing.JTextArea;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIf;

import static org.assertj.core.api.Assertions.assertThat;

@DisabledIf("isHeadless")
class TextLineNumberTest {

  private JTextArea textComponent;
  private TextLineNumber underTest;

  static boolean isHeadless() {
    return GraphicsEnvironment.isHeadless();
  }

  @BeforeEach
  void setUp() {
    textComponent = new JTextArea();
    textComponent.setText("Line 1\nLine 2\nLine 3");
    underTest = new TextLineNumber(textComponent);
  }

  @Test
  void constructor_with_default_minimum_display_digits() {
    TextLineNumber lineNumber = new TextLineNumber(textComponent);
    assertThat(lineNumber.getMinimumDisplayDigits()).isEqualTo(3);
  }

  @Test
  void constructor_with_custom_minimum_display_digits() {
    TextLineNumber lineNumber = new TextLineNumber(textComponent, 5);
    assertThat(lineNumber.getMinimumDisplayDigits()).isEqualTo(5);
  }

  @Test
  void getUpdateFont_returns_false_by_default() {
    assertThat(underTest.getUpdateFont()).isFalse();
  }

  @Test
  void setUpdateFont_updates_value() {
    underTest.setUpdateFont(true);
    assertThat(underTest.getUpdateFont()).isTrue();
  }

  @Test
  void getBorderGap_returns_default_value() {
    assertThat(underTest.getBorderGap()).isEqualTo(5);
  }

  @Test
  void setBorderGap_updates_value() {
    underTest.setBorderGap(10);
    assertThat(underTest.getBorderGap()).isEqualTo(10);
  }

  @Test
  void getCurrentLineForeground_returns_red_by_default() {
    assertThat(underTest.getCurrentLineForeground()).isEqualTo(Color.RED);
  }

  @Test
  void setCurrentLineForeground_updates_value() {
    underTest.setCurrentLineForeground(Color.BLUE);
    assertThat(underTest.getCurrentLineForeground()).isEqualTo(Color.BLUE);
  }

  @Test
  void getCurrentLineForeground_returns_foreground_when_null() {
    underTest.setCurrentLineForeground(null);
    assertThat(underTest.getCurrentLineForeground()).isEqualTo(underTest.getForeground());
  }

  @Test
  void getDigitAlignment_returns_right_by_default() {
    assertThat(underTest.getDigitAlignment()).isEqualTo(TextLineNumber.RIGHT);
  }

  @Test
  void setDigitAlignment_updates_value() {
    underTest.setDigitAlignment(TextLineNumber.LEFT);
    assertThat(underTest.getDigitAlignment()).isEqualTo(TextLineNumber.LEFT);

    underTest.setDigitAlignment(TextLineNumber.CENTER);
    assertThat(underTest.getDigitAlignment()).isEqualTo(TextLineNumber.CENTER);
  }

  @Test
  void setDigitAlignment_clamps_value_to_valid_range() {
    underTest.setDigitAlignment(2.0f);
    assertThat(underTest.getDigitAlignment()).isEqualTo(1.0f);

    underTest.setDigitAlignment(-1.0f);
    assertThat(underTest.getDigitAlignment()).isEqualTo(-1.0f);
  }

  @Test
  void getMinimumDisplayDigits_returns_value() {
    assertThat(underTest.getMinimumDisplayDigits()).isEqualTo(3);
  }

  @Test
  void setMinimumDisplayDigits_updates_value() {
    underTest.setMinimumDisplayDigits(5);
    assertThat(underTest.getMinimumDisplayDigits()).isEqualTo(5);
  }

  @Test
  void alignment_constants_have_correct_values() {
    assertThat(TextLineNumber.LEFT).isEqualTo(0.0f);
    assertThat(TextLineNumber.CENTER).isEqualTo(0.5f);
    assertThat(TextLineNumber.RIGHT).isEqualTo(1.0f);
  }
}
