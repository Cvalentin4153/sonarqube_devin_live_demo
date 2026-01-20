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

public class XooTest {

  @Test
  public void testKey() {
    Configuration config = mock(Configuration.class);
    Xoo xoo = new Xoo(config);
    assertThat(xoo.getKey()).isEqualTo("xoo");
  }

  @Test
  public void testName() {
    Configuration config = mock(Configuration.class);
    Xoo xoo = new Xoo(config);
    assertThat(xoo.getName()).isEqualTo("Xoo");
  }

  @Test
  public void testFileSuffixes() {
    Configuration config = mock(Configuration.class);
    when(config.getStringArray(Xoo.FILE_SUFFIXES_KEY)).thenReturn(new String[] {".xoo"});
    Xoo xoo = new Xoo(config);
    assertThat(xoo.getFileSuffixes()).containsExactly(".xoo");
  }

  @Test
  public void testFileSuffixesEmpty() {
    Configuration config = mock(Configuration.class);
    when(config.getStringArray(Xoo.FILE_SUFFIXES_KEY)).thenReturn(new String[] {});
    Xoo xoo = new Xoo(config);
    assertThat(xoo.getFileSuffixes()).isEmpty();
  }

  @Test
  public void testPublishAllFiles() {
    Configuration config = mock(Configuration.class);
    Xoo xoo = new Xoo(config);
    assertThat(xoo.publishAllFiles()).isTrue();
  }
}
