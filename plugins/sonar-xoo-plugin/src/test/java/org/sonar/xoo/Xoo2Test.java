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
package org.sonar.xoo;

import org.junit.Test;
import org.sonar.api.config.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class Xoo2Test {

  @Test
  public void testKey() {
    Configuration config = mock(Configuration.class);
    Xoo2 xoo2 = new Xoo2(config);
    assertThat(xoo2.getKey()).isEqualTo("xoo2");
  }

  @Test
  public void testName() {
    Configuration config = mock(Configuration.class);
    Xoo2 xoo2 = new Xoo2(config);
    assertThat(xoo2.getName()).isEqualTo("Xoo2");
  }

  @Test
  public void testFileSuffixes() {
    Configuration config = mock(Configuration.class);
    when(config.getStringArray(Xoo2.FILE_SUFFIXES_KEY)).thenReturn(new String[] {".xoo2"});
    Xoo2 xoo2 = new Xoo2(config);
    assertThat(xoo2.getFileSuffixes()).containsExactly(".xoo2");
  }

  @Test
  public void testFileSuffixesFiltersEmptyStrings() {
    Configuration config = mock(Configuration.class);
    when(config.getStringArray(Xoo2.FILE_SUFFIXES_KEY)).thenReturn(new String[] {".xoo2", "", "  ", ".xoo2b"});
    Xoo2 xoo2 = new Xoo2(config);
    assertThat(xoo2.getFileSuffixes()).containsExactly(".xoo2", ".xoo2b");
  }

  @Test
  public void testFileSuffixesFiltersNulls() {
    Configuration config = mock(Configuration.class);
    when(config.getStringArray(Xoo2.FILE_SUFFIXES_KEY)).thenReturn(new String[] {".xoo2", null, ".xoo2b"});
    Xoo2 xoo2 = new Xoo2(config);
    assertThat(xoo2.getFileSuffixes()).containsExactly(".xoo2", ".xoo2b");
  }

  @Test
  public void testFileSuffixesEmpty() {
    Configuration config = mock(Configuration.class);
    when(config.getStringArray(Xoo2.FILE_SUFFIXES_KEY)).thenReturn(new String[] {});
    Xoo2 xoo2 = new Xoo2(config);
    assertThat(xoo2.getFileSuffixes()).isEmpty();
  }

  @Test
  public void testPublishAllFiles() {
    Configuration config = mock(Configuration.class);
    Xoo2 xoo2 = new Xoo2(config);
    assertThat(xoo2.publishAllFiles()).isTrue();
  }
}
