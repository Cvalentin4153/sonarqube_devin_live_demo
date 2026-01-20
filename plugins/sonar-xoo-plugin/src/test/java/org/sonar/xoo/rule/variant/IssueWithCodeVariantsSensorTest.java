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
package org.sonar.xoo.rule.variant;

import java.io.IOException;
import java.nio.charset.Charset;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.sonar.api.batch.fs.internal.DefaultFileSystem;
import org.sonar.api.batch.fs.internal.DefaultInputFile;
import org.sonar.api.batch.fs.internal.TestInputFileBuilder;
import org.sonar.api.batch.rule.ActiveRule;
import org.sonar.api.batch.rule.ActiveRules;
import org.sonar.api.batch.sensor.internal.DefaultSensorDescriptor;
import org.sonar.api.batch.sensor.internal.SensorContextTester;
import org.sonar.api.config.internal.MapSettings;
import org.sonar.xoo.Xoo;
import org.sonar.xoo.rule.XooRulesDefinition;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class IssueWithCodeVariantsSensorTest {

  @Rule
  public TemporaryFolder temp = new TemporaryFolder();

  private final ActiveRules activeRules = mock(ActiveRules.class);

  @Before
  public void before() {
    when(activeRules.find(any())).thenReturn(mock(ActiveRule.class));
  }

  @Test
  public void testDescriptor() throws IOException {
    MapSettings settings = new MapSettings();
    DefaultFileSystem fs = new DefaultFileSystem(temp.newFolder());
    IssueWithCodeVariantsSensor sensor = new IssueWithCodeVariantsSensor(settings.asConfig(), fs, activeRules);

    DefaultSensorDescriptor descriptor = new DefaultSensorDescriptor();
    sensor.describe(descriptor);

    assertThat(descriptor.languages()).containsOnly(Xoo.KEY);
    assertThat(descriptor.ruleRepositories()).containsOnly(XooRulesDefinition.XOO_REPOSITORY);
  }

  @Test
  public void testExecuteWithNoVariantsProperty() throws IOException {
    MapSettings settings = new MapSettings();
    SensorContextTester context = SensorContextTester.create(temp.newFolder().toPath());

    DefaultInputFile inputFile = new TestInputFileBuilder("foo", "src/Foo.xoo")
      .setLanguage(Xoo.KEY)
      .setContents("variant1 content\n")
      .setCharset(Charset.defaultCharset())
      .build();
    context.fileSystem().add(inputFile);

    IssueWithCodeVariantsSensor sensor = new IssueWithCodeVariantsSensor(settings.asConfig(), context.fileSystem(), activeRules);
    sensor.execute(context);

    assertThat(context.allIssues()).isEmpty();
  }

  @Test
  public void testExecuteWithVariantsPropertyAndMatchingContent() throws IOException {
    MapSettings settings = new MapSettings();
    settings.setProperty("sonar.variants", "variant1,variant2");
    SensorContextTester context = SensorContextTester.create(temp.newFolder().toPath());

    DefaultInputFile inputFile = new TestInputFileBuilder("foo", "src/Foo.xoo")
      .setLanguage(Xoo.KEY)
      .setContents("this file contains variant1 code\n")
      .setCharset(Charset.defaultCharset())
      .build();
    context.fileSystem().add(inputFile);

    IssueWithCodeVariantsSensor sensor = new IssueWithCodeVariantsSensor(settings.asConfig(), context.fileSystem(), activeRules);
    sensor.execute(context);

    assertThat(context.allIssues()).hasSize(1);
  }

  @Test
  public void testExecuteWithVariantsPropertyAndNoMatchingContent() throws IOException {
    MapSettings settings = new MapSettings();
    settings.setProperty("sonar.variants", "variant1,variant2");
    SensorContextTester context = SensorContextTester.create(temp.newFolder().toPath());

    DefaultInputFile inputFile = new TestInputFileBuilder("foo", "src/Foo.xoo")
      .setLanguage(Xoo.KEY)
      .setContents("this file has no matching variants\n")
      .setCharset(Charset.defaultCharset())
      .build();
    context.fileSystem().add(inputFile);

    IssueWithCodeVariantsSensor sensor = new IssueWithCodeVariantsSensor(settings.asConfig(), context.fileSystem(), activeRules);
    sensor.execute(context);

    assertThat(context.allIssues()).isEmpty();
  }

  @Test
  public void testExecuteWithMultipleMatchingVariants() throws IOException {
    MapSettings settings = new MapSettings();
    settings.setProperty("sonar.variants", "variant1,variant2,variant3");
    SensorContextTester context = SensorContextTester.create(temp.newFolder().toPath());

    DefaultInputFile inputFile = new TestInputFileBuilder("foo", "src/Foo.xoo")
      .setLanguage(Xoo.KEY)
      .setContents("this file contains variant1 and variant2 code\n")
      .setCharset(Charset.defaultCharset())
      .build();
    context.fileSystem().add(inputFile);

    IssueWithCodeVariantsSensor sensor = new IssueWithCodeVariantsSensor(settings.asConfig(), context.fileSystem(), activeRules);
    sensor.execute(context);

    assertThat(context.allIssues()).hasSize(1);
  }

  @Test
  public void testExecuteWithNoXooFiles() throws IOException {
    MapSettings settings = new MapSettings();
    settings.setProperty("sonar.variants", "variant1");
    SensorContextTester context = SensorContextTester.create(temp.newFolder().toPath());

    DefaultInputFile inputFile = new TestInputFileBuilder("foo", "src/Foo.java")
      .setLanguage("java")
      .setContents("variant1 content\n")
      .setCharset(Charset.defaultCharset())
      .build();
    context.fileSystem().add(inputFile);

    IssueWithCodeVariantsSensor sensor = new IssueWithCodeVariantsSensor(settings.asConfig(), context.fileSystem(), activeRules);
    sensor.execute(context);

    assertThat(context.allIssues()).isEmpty();
  }
}
