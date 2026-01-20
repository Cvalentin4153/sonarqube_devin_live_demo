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

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIf;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

@DisabledIf("isHeadless")
class ScannerReportViewerAppTest {

  @TempDir
  File tempDir;

  static boolean isHeadless() {
    return GraphicsEnvironment.isHeadless();
  }

  @Test
  void constructor_creates_instance() {
    ScannerReportViewerApp app = new ScannerReportViewerApp();
    assertThat(app).isNotNull();
  }

  @Test
  void createSourceEditor_returns_editor() {
    ScannerReportViewerApp app = new ScannerReportViewerApp();
    assertThat(app.createSourceEditor()).isNotNull();
  }

  @Test
  void createTextLineNumber_returns_text_line_number() {
    ScannerReportViewerApp app = new ScannerReportViewerApp();
    assertThat(app.createTextLineNumber()).isNotNull();
  }

  @Test
  void getComponentTree_returns_tree() {
    ScannerReportViewerApp app = new ScannerReportViewerApp();
    assertThat(app.getComponentTree()).isNotNull();
  }

  @Test
  void getComponentEditor_returns_editor() {
    ScannerReportViewerApp app = new ScannerReportViewerApp();
    assertThat(app.getComponentEditor()).isNotNull();
  }

  @Test
  void last_used_report_file_location() throws IOException {
    File lastReportFile = new File(System.getProperty("java.io.tmpdir"), ".last_batch_report_dir");
    if (lastReportFile.exists()) {
      lastReportFile.delete();
    }

    assertThat(lastReportFile.exists()).isFalse();

    FileUtils.write(lastReportFile, tempDir.getAbsolutePath(), StandardCharsets.UTF_8);
    assertThat(lastReportFile.exists()).isTrue();

    String content = FileUtils.readFileToString(lastReportFile, StandardCharsets.UTF_8);
    assertThat(content).isEqualTo(tempDir.getAbsolutePath());

    lastReportFile.delete();
  }
}
