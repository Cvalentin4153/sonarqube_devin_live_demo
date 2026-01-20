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
package org.sonar.xoo.extensions;

import org.junit.Test;
import org.sonar.api.batch.fs.InputFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class XooExcludeFileFilterTest {

  private final XooExcludeFileFilter filter = new XooExcludeFileFilter();

  @Test
  public void testAcceptRegularFile() {
    InputFile inputFile = mock(InputFile.class);
    when(inputFile.filename()).thenReturn("Foo.xoo");

    assertThat(filter.accept(inputFile)).isTrue();
  }

  @Test
  public void testRejectExcludeFile() {
    InputFile inputFile = mock(InputFile.class);
    when(inputFile.filename()).thenReturn("Foo_exclude.xoo");

    assertThat(filter.accept(inputFile)).isFalse();
  }

  @Test
  public void testAcceptFileWithExcludeInMiddle() {
    InputFile inputFile = mock(InputFile.class);
    when(inputFile.filename()).thenReturn("Foo_exclude_bar.xoo");

    assertThat(filter.accept(inputFile)).isTrue();
  }

  @Test
  public void testAcceptNonXooFile() {
    InputFile inputFile = mock(InputFile.class);
    when(inputFile.filename()).thenReturn("Foo.java");

    assertThat(filter.accept(inputFile)).isTrue();
  }
}
