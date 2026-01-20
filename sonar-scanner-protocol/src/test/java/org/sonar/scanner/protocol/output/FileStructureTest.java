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
package org.sonar.scanner.protocol.output;

import java.io.File;
import java.nio.charset.Charset;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileStructureTest {

  @TempDir
  public File temp;

  @Test
  void fail_if_dir_does_not_exist() {
    File dir = temp;
    FileUtils.deleteQuietly(dir);

    assertThatThrownBy(() -> new FileStructure(dir))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessageContaining("Directory of analysis report does not exist");
  }

  @Test
  void fail_if_invalid_dir() {
    // not a dir but a file
    File dir = new File(temp, "newFile");

    assertThatThrownBy(() -> new FileStructure(dir))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessageContaining("Directory of analysis report does not exist");
  }

  @Test
  void locate_files() throws Exception {
    File dir = temp;
    FileUtils.write(new File(dir, "metadata.pb"), "metadata content", Charset.defaultCharset());
    FileUtils.write(new File(dir, "issues-3.pb"), "external issues of component 3", Charset.defaultCharset());
    FileUtils.write(new File(dir, "external-issues-3.pb"), "issues of component 3", Charset.defaultCharset());
    FileUtils.write(new File(dir, "component-42.pb"), "details of component 42", Charset.defaultCharset());

    FileStructure structure = new FileStructure(dir);
    assertThat(structure.metadataFile()).exists().isFile();
    assertThat(structure.fileFor(FileStructure.Domain.COMPONENT, 42)).exists().isFile();
    assertThat(structure.fileFor(FileStructure.Domain.ISSUES, 3)).exists().isFile();
    assertThat(structure.fileFor(FileStructure.Domain.ISSUES, 42)).doesNotExist();
    assertThat(structure.fileFor(FileStructure.Domain.EXTERNAL_ISSUES, 3)).exists().isFile();
    assertThat(structure.fileFor(FileStructure.Domain.EXTERNAL_ISSUES, 42)).doesNotExist();
  }

  @Test
  void contextProperties_file() throws Exception {
    File dir = temp;
    File file = new File(dir, "context-props.pb");
    FileUtils.write(file, "content", Charset.defaultCharset());

    FileStructure structure = new FileStructure(dir);
    assertThat(structure.contextProperties()).exists().isFile().isEqualTo(file);
  }

  @Test
  void telemetryFile_hasTheCorrectName() throws Exception {
    File dir = temp;
    File file = new File(dir, "telemetry-entries.pb");
    FileUtils.write(file, "content", Charset.defaultCharset());

    FileStructure structure = new FileStructure(dir);
    assertThat(structure.telemetryEntries()).exists().isFile().isEqualTo(file);
  }

  @Test
  void scaDir_shouldExist() {
    File sca = new File(temp, "sca");

    FileStructure structure = new FileStructure(temp);
    assertThat(structure.scaDir()).exists().isDirectory().isEqualTo(sca);
  }

  @Test
  void analysisCache_hasTheCorrectName() throws Exception {
    File dir = temp;
    File file = new File(dir, "analysis-cache2.pb");
    FileUtils.write(file, "content", Charset.defaultCharset());

    FileStructure structure = new FileStructure(dir);
    assertThat(structure.analysisCache()).exists().isFile().isEqualTo(file);
  }

  @Test
  void analysisLog_hasTheCorrectName() throws Exception {
    File dir = temp;
    File file = new File(dir, "analysis.log");
    FileUtils.write(file, "content", Charset.defaultCharset());

    FileStructure structure = new FileStructure(dir);
    assertThat(structure.analysisLog()).exists().isFile().isEqualTo(file);
  }

  @Test
  void activeRules_hasTheCorrectName() throws Exception {
    File dir = temp;
    File file = new File(dir, "activerules.pb");
    FileUtils.write(file, "content", Charset.defaultCharset());

    FileStructure structure = new FileStructure(dir);
    assertThat(structure.activeRules()).exists().isFile().isEqualTo(file);
  }

  @Test
  void adHocRules_hasTheCorrectName() throws Exception {
    File dir = temp;
    File file = new File(dir, "adhocrules.pb");
    FileUtils.write(file, "content", Charset.defaultCharset());

    FileStructure structure = new FileStructure(dir);
    assertThat(structure.adHocRules()).exists().isFile().isEqualTo(file);
  }

  @Test
  void analysisWarnings_hasTheCorrectName() throws Exception {
    File dir = temp;
    File file = new File(dir, "analysis-warnings.pb");
    FileUtils.write(file, "content", Charset.defaultCharset());

    FileStructure structure = new FileStructure(dir);
    assertThat(structure.analysisWarnings()).exists().isFile().isEqualTo(file);
  }

  @Test
  void analysisData_hasTheCorrectName() throws Exception {
    File dir = temp;
    File file = new File(dir, "analysis-data.pb");
    FileUtils.write(file, "content", Charset.defaultCharset());

    FileStructure structure = new FileStructure(dir);
    assertThat(structure.analysisData()).exists().isFile().isEqualTo(file);
  }

  @Test
  void root_returnsTheDirectory() {
    FileStructure structure = new FileStructure(temp);
    assertThat(structure.root()).isEqualTo(temp);
  }

  @Test
  void dependencyFilesArchive_hasTheCorrectName() throws Exception {
    FileStructure structure = new FileStructure(temp);
    File scaDir = structure.scaDir();
    File file = new File(scaDir, "dependency-files.tar.xz");
    FileUtils.write(file, "content", Charset.defaultCharset());

    assertThat(structure.dependencyFilesArchive()).exists().isFile().isEqualTo(file);
  }

  @Test
  void fileFor_allDomains() {
    FileStructure structure = new FileStructure(temp);

    assertThat(structure.fileFor(FileStructure.Domain.ISSUES, 1).getName()).isEqualTo("issues-1.pb");
    assertThat(structure.fileFor(FileStructure.Domain.EXTERNAL_ISSUES, 1).getName()).isEqualTo("external-issues-1.pb");
    assertThat(structure.fileFor(FileStructure.Domain.COMPONENT, 1).getName()).isEqualTo("component-1.pb");
    assertThat(structure.fileFor(FileStructure.Domain.MEASURES, 1).getName()).isEqualTo("measures-1.pb");
    assertThat(structure.fileFor(FileStructure.Domain.DUPLICATIONS, 1).getName()).isEqualTo("duplications-1.pb");
    assertThat(structure.fileFor(FileStructure.Domain.CPD_TEXT_BLOCKS, 1).getName()).isEqualTo("cpd-text-block-1.pb");
    assertThat(structure.fileFor(FileStructure.Domain.SYNTAX_HIGHLIGHTINGS, 1).getName()).isEqualTo("syntax-highlightings-1.pb");
    assertThat(structure.fileFor(FileStructure.Domain.CHANGESETS, 1).getName()).isEqualTo("changesets-1.pb");
    assertThat(structure.fileFor(FileStructure.Domain.SYMBOLS, 1).getName()).isEqualTo("symbols-1.pb");
    assertThat(structure.fileFor(FileStructure.Domain.COVERAGES, 1).getName()).isEqualTo("coverages-1.pb");
    assertThat(structure.fileFor(FileStructure.Domain.SOURCE, 1).getName()).isEqualTo("source-1.txt");
    assertThat(structure.fileFor(FileStructure.Domain.SGNIFICANT_CODE, 1).getName()).isEqualTo("sgnificant-code-1.pb");
    assertThat(structure.fileFor(FileStructure.Domain.CHANGED_LINES, 1).getName()).isEqualTo("changed-lines-1.pb");
  }
}
