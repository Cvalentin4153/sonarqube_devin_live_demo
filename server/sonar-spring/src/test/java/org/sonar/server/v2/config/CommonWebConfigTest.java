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
package org.sonar.server.v2.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sonar.server.v2.common.RestResponseEntityExceptionHandler;
import org.springframework.validation.Validator;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.assertj.core.api.Assertions.assertThat;

class CommonWebConfigTest {

  private CommonWebConfig commonWebConfig;

  @BeforeEach
  void setUp() {
    commonWebConfig = new CommonWebConfig();
  }

  @Test
  void commonWebConfig_implementsWebMvcConfigurer() {
    assertThat(commonWebConfig).isInstanceOf(WebMvcConfigurer.class);
  }

  @Test
  void getValidator_returnsSpringValidatorAdapter() {
    Validator validator = commonWebConfig.getValidator();

    assertThat(validator).isNotNull();
    assertThat(validator.getClass().getSimpleName()).isEqualTo("SpringValidatorAdapter");
  }

  @Test
  void restResponseEntityExceptionHandler_returnsNewInstance() {
    RestResponseEntityExceptionHandler handler = commonWebConfig.restResponseEntityExceptionHandler();

    assertThat(handler).isNotNull();
    assertThat(handler).isInstanceOf(RestResponseEntityExceptionHandler.class);
  }

  @Test
  void restResponseEntityExceptionHandler_returnsNewInstanceEachTime() {
    RestResponseEntityExceptionHandler handler1 = commonWebConfig.restResponseEntityExceptionHandler();
    RestResponseEntityExceptionHandler handler2 = commonWebConfig.restResponseEntityExceptionHandler();

    assertThat(handler1).isNotSameAs(handler2);
  }
}
