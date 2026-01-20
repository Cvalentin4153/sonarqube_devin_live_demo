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
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sonar.core.util.CloseableIterator;
import org.sonar.scanner.protocol.Constants;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScannerReportReaderTest {

  @TempDir
  public File temp;

  private FileStructure fileStructure;
  private ScannerReportWriter writer;
  private ScannerReportReader underTest;

  @BeforeEach
  void setUp() {
    fileStructure = new FileStructure(temp);
    writer = new ScannerReportWriter(fileStructure);
    underTest = new ScannerReportReader(fileStructure);
  }

  @Test
  void getFileStructure_returns_file_structure() {
    assertThat(underTest.getFileStructure()).isEqualTo(fileStructure);
  }

  @Test
  void readMetadata_throws_when_file_missing() {
    assertThatThrownBy(() -> underTest.readMetadata())
      .isInstanceOf(IllegalStateException.class)
      .hasMessageContaining("Metadata file is missing");
  }

  @Test
  void readComponent_throws_when_file_missing() {
    assertThatThrownBy(() -> underTest.readComponent(1))
      .isInstanceOf(IllegalStateException.class)
      .hasMessageContaining("Unable to find report for component #1");
  }

  @Test
  void hasIssues_returns_false_when_no_issues() {
    assertThat(underTest.hasIssues(1)).isFalse();
  }

  @Test
  void hasIssues_returns_true_when_issues_exist() {
    ScannerReport.Issue issue = ScannerReport.Issue.newBuilder()
      .setMsg("test issue")
      .build();
    writer.writeComponentIssues(1, List.of(issue));

    assertThat(underTest.hasIssues(1)).isTrue();
  }

  @Test
  void hasSyntaxHighlighting_returns_false_when_no_highlighting() {
    assertThat(underTest.hasSyntaxHighlighting(1)).isFalse();
  }

  @Test
  void hasSyntaxHighlighting_returns_true_when_highlighting_exists() {
    writer.writeComponentSyntaxHighlighting(1, List.of(
      ScannerReport.SyntaxHighlightingRule.newBuilder()
        .setRange(ScannerReport.TextRange.newBuilder()
          .setStartLine(1)
          .setEndLine(1)
          .build())
        .setType(ScannerReport.SyntaxHighlightingRule.HighlightingType.ANNOTATION)
        .build()));

    assertThat(underTest.hasSyntaxHighlighting(1)).isTrue();
  }

  @Test
  void hasSignificantCode_returns_false_when_no_significant_code() {
    assertThat(underTest.hasSignificantCode(1)).isFalse();
  }

  @Test
  void hasSignificantCode_returns_true_when_significant_code_exists() {
    writer.writeComponentSignificantCode(1, List.of(
      ScannerReport.LineSgnificantCode.newBuilder()
        .setLine(1)
        .setStartOffset(0)
        .setEndOffset(10)
        .build()));

    assertThat(underTest.hasSignificantCode(1)).isTrue();
  }

  @Test
  void hasCoverage_returns_false_when_no_coverage() {
    assertThat(underTest.hasCoverage(1)).isFalse();
  }

  @Test
  void hasCoverage_returns_true_when_coverage_exists() {
    writer.writeComponentCoverage(1, List.of(
      ScannerReport.LineCoverage.newBuilder()
        .setLine(1)
        .setHits(true)
        .build()));

    assertThat(underTest.hasCoverage(1)).isTrue();
  }

  @Test
  void readActiveRules_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.ActiveRule> iterator = underTest.readActiveRules()) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readActiveRules_returns_rules_when_file_exists() {
    ScannerReport.ActiveRule activeRule = ScannerReport.ActiveRule.newBuilder()
      .setRuleRepository("java")
      .setRuleKey("S1234")
      .setSeverity(Constants.Severity.MAJOR)
      .build();
    writer.writeActiveRules(List.of(activeRule));

    try (CloseableIterator<ScannerReport.ActiveRule> iterator = underTest.readActiveRules()) {
      assertThat(iterator).toIterable().hasSize(1);
    }
  }

  @Test
  void readAdHocRules_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.AdHocRule> iterator = underTest.readAdHocRules()) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readAdHocRules_returns_rules_when_file_exists() {
    ScannerReport.AdHocRule adHocRule = ScannerReport.AdHocRule.newBuilder()
      .setEngineId("eslint")
      .setRuleId("no-console")
      .setName("No Console")
      .build();
    writer.appendAdHocRule(adHocRule);

    try (CloseableIterator<ScannerReport.AdHocRule> iterator = underTest.readAdHocRules()) {
      assertThat(iterator).toIterable().hasSize(1);
    }
  }

  @Test
  void readComponentSignificantCode_returns_null_when_no_file() {
    assertThat(underTest.readComponentSignificantCode(1)).isNull();
  }

  @Test
  void readComponentSignificantCode_returns_iterator_when_file_exists() {
    writer.writeComponentSignificantCode(1, List.of(
      ScannerReport.LineSgnificantCode.newBuilder()
        .setLine(1)
        .setStartOffset(0)
        .setEndOffset(10)
        .build()));

    try (CloseableIterator<ScannerReport.LineSgnificantCode> iterator = underTest.readComponentSignificantCode(1)) {
      assertThat(iterator).isNotNull();
      assertThat(iterator).toIterable().hasSize(1);
    }
  }

  @Test
  void readComponentChangedLines_returns_null_when_no_file() {
    assertThat(underTest.readComponentChangedLines(1)).isNull();
  }

  @Test
  void readComponentChangedLines_returns_data_when_file_exists() {
    ScannerReport.ChangedLines changedLines = ScannerReport.ChangedLines.newBuilder()
      .addLine(1)
      .addLine(5)
      .addLine(10)
      .build();
    writer.writeComponentChangedLines(1, changedLines);

    ScannerReport.ChangedLines result = underTest.readComponentChangedLines(1);
    assertThat(result).isNotNull();
    assertThat(result.getLineList()).containsExactly(1, 5, 10);
  }

  @Test
  void readContextProperties_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.ContextProperty> iterator = underTest.readContextProperties()) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readContextProperties_returns_properties_when_file_exists() {
    ScannerReport.ContextProperty property = ScannerReport.ContextProperty.newBuilder()
      .setKey("key")
      .setValue("value")
      .build();
    writer.writeContextProperties(List.of(property));

    try (CloseableIterator<ScannerReport.ContextProperty> iterator = underTest.readContextProperties()) {
      assertThat(iterator).toIterable().hasSize(1);
    }
  }

  @Test
  void readAnalysisWarnings_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.AnalysisWarning> iterator = underTest.readAnalysisWarnings()) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readAnalysisWarnings_returns_warnings_when_file_exists() {
    ScannerReport.AnalysisWarning warning = ScannerReport.AnalysisWarning.newBuilder()
      .setText("warning text")
      .build();
    writer.writeAnalysisWarnings(List.of(warning));

    try (CloseableIterator<ScannerReport.AnalysisWarning> iterator = underTest.readAnalysisWarnings()) {
      assertThat(iterator).toIterable().hasSize(1);
    }
  }

  @Test
  void readAnalysisData_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.AnalysisData> iterator = underTest.readAnalysisData()) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readAnalysisData_returns_data_when_file_exists() {
    ScannerReport.AnalysisData analysisData = ScannerReport.AnalysisData.newBuilder()
      .setKey("key")
      .setMimeType("text/plain")
      .build();
    writer.appendAnalysisData(analysisData);

    try (CloseableIterator<ScannerReport.AnalysisData> iterator = underTest.readAnalysisData()) {
      assertThat(iterator).toIterable().hasSize(1);
    }
  }

  @Test
  void readFileSource_returns_null_when_no_file() {
    assertThat(underTest.readFileSource(1)).isNull();
  }

  @Test
  void readDependencyFilesArchive_returns_null_when_no_file() {
    assertThat(underTest.readDependencyFilesArchive()).isNull();
  }

  @Test
  void readComponentMeasures_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.Measure> iterator = underTest.readComponentMeasures(1)) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readChangesets_returns_null_when_no_file() {
    assertThat(underTest.readChangesets(1)).isNull();
  }

  @Test
  void readComponentIssues_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.Issue> iterator = underTest.readComponentIssues(1)) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readComponentExternalIssues_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.ExternalIssue> iterator = underTest.readComponentExternalIssues(1)) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readComponentDuplications_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.Duplication> iterator = underTest.readComponentDuplications(1)) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readCpdTextBlocks_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.CpdTextBlock> iterator = underTest.readCpdTextBlocks(1)) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readComponentSymbols_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.Symbol> iterator = underTest.readComponentSymbols(1)) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readComponentSyntaxHighlighting_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.SyntaxHighlightingRule> iterator = underTest.readComponentSyntaxHighlighting(1)) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readComponentCoverage_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.LineCoverage> iterator = underTest.readComponentCoverage(1)) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void readTelemetryEntries_returns_empty_when_no_file() {
    try (CloseableIterator<ScannerReport.TelemetryEntry> iterator = underTest.readTelemetryEntries()) {
      assertThat(iterator).isExhausted();
    }
  }

  @Test
  void getAnalysisCache_returns_null_when_no_file() {
    assertThat(underTest.getAnalysisCache()).isNull();
  }
}
