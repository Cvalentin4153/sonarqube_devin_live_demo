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
package org.sonar.xoo.rule;

import org.junit.Test;
import org.sonar.api.rule.RuleKey;
import org.sonar.api.server.profile.BuiltInQualityProfilesDefinition;
import org.sonar.api.server.profile.BuiltInQualityProfilesDefinition.BuiltInQualityProfile;
import org.sonar.xoo.Xoo;
import org.sonar.xoo.rule.hotspot.HotspotWithContextsSensor;
import org.sonar.xoo.rule.hotspot.HotspotWithSingleContextSensor;
import org.sonar.xoo.rule.hotspot.HotspotWithoutContextSensor;

import static org.assertj.core.api.Assertions.assertThat;

public class XooSonarWayProfileTest {

  private final XooSonarWayProfile underTest = new XooSonarWayProfile();

  @Test
  public void testDefine() {
    BuiltInQualityProfilesDefinition.Context context = new BuiltInQualityProfilesDefinition.Context();

    underTest.define(context);

    BuiltInQualityProfile profile = context.profile(Xoo.KEY, "Sonar way");
    assertThat(profile).isNotNull();
    assertThat(profile.isDefault()).isFalse();
    assertThat(profile.name()).isEqualTo("Sonar way");
    assertThat(profile.language()).isEqualTo("xoo");
    assertThat(profile.rules()).hasSize(6);
    assertThat(profile.rule(RuleKey.of(XooRulesDefinition.XOO_REPOSITORY, HasTagSensor.RULE_KEY))).isNotNull();
    assertThat(profile.rule(RuleKey.of(XooRulesDefinition.XOO_REPOSITORY, OneIssuePerLineSensor.RULE_KEY))).isNotNull();
    assertThat(profile.rule(RuleKey.of(XooRulesDefinition.XOO_REPOSITORY, OneIssuePerFileSensor.RULE_KEY))).isNotNull();
    assertThat(profile.rule(RuleKey.of(XooRulesDefinition.XOO_REPOSITORY, HotspotWithoutContextSensor.RULE_KEY))).isNotNull();
    assertThat(profile.rule(RuleKey.of(XooRulesDefinition.XOO_REPOSITORY, HotspotWithContextsSensor.RULE_KEY))).isNotNull();
    assertThat(profile.rule(RuleKey.of(XooRulesDefinition.XOO_REPOSITORY, HotspotWithSingleContextSensor.RULE_KEY))).isNotNull();
  }

  @Test
  public void testSeverityOverrides() {
    BuiltInQualityProfilesDefinition.Context context = new BuiltInQualityProfilesDefinition.Context();

    underTest.define(context);

    BuiltInQualityProfile profile = context.profile(Xoo.KEY, "Sonar way");
    assertThat(profile.rule(RuleKey.of(XooRulesDefinition.XOO_REPOSITORY, HasTagSensor.RULE_KEY)).overriddenSeverity()).isEqualTo("MAJOR");
    assertThat(profile.rule(RuleKey.of(XooRulesDefinition.XOO_REPOSITORY, OneIssuePerLineSensor.RULE_KEY)).overriddenSeverity()).isEqualTo("INFO");
    assertThat(profile.rule(RuleKey.of(XooRulesDefinition.XOO_REPOSITORY, OneIssuePerFileSensor.RULE_KEY)).overriddenSeverity()).isEqualTo("CRITICAL");
  }
}
