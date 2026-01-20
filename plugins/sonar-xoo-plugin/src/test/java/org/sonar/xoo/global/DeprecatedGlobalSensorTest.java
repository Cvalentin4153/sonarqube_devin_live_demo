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
package org.sonar.xoo.global;

import java.io.IOException;
import java.nio.charset.Charset;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.sonar.api.batch.fs.internal.DefaultInputFile;
import org.sonar.api.batch.fs.internal.TestInputFileBuilder;
import org.sonar.api.batch.sensor.internal.DefaultSensorDescriptor;
import org.sonar.api.batch.sensor.internal.SensorContextTester;
import org.sonar.api.config.internal.MapSettings;
import org.sonar.xoo.Xoo;

import static org.assertj.core.api.Assertions.assertThat;

public class DeprecatedGlobalSensorTest {

  @Rule
  public TemporaryFolder temp = new TemporaryFolder();

  @Test
  public void testDescriptor() {
    DeprecatedGlobalSensor sensor = new DeprecatedGlobalSensor();

    DefaultSensorDescriptor descriptor = new DefaultSensorDescriptor();
    sensor.describe(descriptor);

    assertThat(descriptor.name()).isEqualTo("Deprecated Global Sensor");
    assertThat(descriptor.isGlobal()).isTrue();
  }

  @Test
  public void testDescriptorOnlyWhenConfigurationHasKey() {
    DeprecatedGlobalSensor sensor = new DeprecatedGlobalSensor();

    DefaultSensorDescriptor descriptor = new DefaultSensorDescriptor();
    sensor.describe(descriptor);

    MapSettings settings = new MapSettings();
    assertThat(descriptor.configurationPredicate().test(settings.asConfig())).isFalse();

    settings.setProperty(DeprecatedGlobalSensor.ENABLE_PROP, "true");
    assertThat(descriptor.configurationPredicate().test(settings.asConfig())).isTrue();
  }

  @Test
  public void testExecuteWithFiles() throws IOException {
    SensorContextTester context = SensorContextTester.create(temp.newFolder().toPath());

    DefaultInputFile inputFile = new TestInputFileBuilder("foo", "src/Foo.xoo")
      .setLanguage(Xoo.KEY)
      .setContents("some content\n")
      .setCharset(Charset.defaultCharset())
      .build();
    context.fileSystem().add(inputFile);

    DeprecatedGlobalSensor sensor = new DeprecatedGlobalSensor();
    sensor.execute(context);
  }

  @Test
  public void testExecuteWithNoFiles() throws IOException {
    SensorContextTester context = SensorContextTester.create(temp.newFolder().toPath());

    DeprecatedGlobalSensor sensor = new DeprecatedGlobalSensor();
    sensor.execute(context);
  }

  @Test
  public void testEnablePropConstant() {
    assertThat(DeprecatedGlobalSensor.ENABLE_PROP).isEqualTo("sonar.scanner.mediumtest.deprecatedGlobalSensor");
  }
}
