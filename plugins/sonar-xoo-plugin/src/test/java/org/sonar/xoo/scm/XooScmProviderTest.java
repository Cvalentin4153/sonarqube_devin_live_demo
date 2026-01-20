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
package org.sonar.xoo.scm;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import org.apache.commons.io.FileUtils;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

public class XooScmProviderTest {

  @Rule
  public TemporaryFolder temp = new TemporaryFolder();

  private XooScmProvider provider;
  private File baseDir;

  @Before
  public void prepare() throws IOException {
    baseDir = temp.newFolder();
    XooBlameCommand blameCommand = mock(XooBlameCommand.class);
    XooIgnoreCommand ignoreCommand = mock(XooIgnoreCommand.class);
    provider = new XooScmProvider(blameCommand, ignoreCommand);
  }

  @Test
  public void testKey() {
    assertThat(provider.key()).isEqualTo("xoo");
  }

  @Test
  public void testSupportsWithXooMarkerFile() throws IOException {
    new File(baseDir, ".xoo").createNewFile();
    assertThat(provider.supports(baseDir)).isTrue();
  }

  @Test
  public void testSupportsWithoutXooMarkerFile() {
    assertThat(provider.supports(baseDir)).isFalse();
  }

  @Test
  public void testBlameCommand() {
    assertThat(provider.blameCommand()).isNotNull();
  }

  @Test
  public void testIgnoreCommand() {
    assertThat(provider.ignoreCommand()).isNotNull();
  }

  @Test
  public void testRevisionId() {
    assertThat(provider.revisionId(baseDir.toPath())).isEqualTo("fakeSha1FromXoo");
  }
}
