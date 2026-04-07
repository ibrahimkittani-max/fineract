/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.fineract.accounting.glaccount.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.apache.fineract.accounting.glaccount.domain.GLAccountUsage;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GLAccountCommandTest {

    @Test
    void validateForCreate_shouldPassWithValidInput() {
        GLAccountCommand command = new GLAccountCommand(1L, "Test Account", null, "GL001", false, true, 1, 1, "desc", null);
        assertThatCode(command::validateForCreate).doesNotThrowAnyException();
    }

    @Test
    void validateForCreate_shouldFailWhenNameIsBlank() {
        GLAccountCommand command = new GLAccountCommand(1L, "", null, "GL001", false, true, 1, 1, "desc", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldFailWhenNameIsNull() {
        GLAccountCommand command = new GLAccountCommand(1L, null, null, "GL001", false, true, 1, 1, "desc", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldFailWhenNameExceeds200Chars() {
        String longName = "a".repeat(201);
        GLAccountCommand command = new GLAccountCommand(1L, longName, null, "GL001", false, true, 1, 1, "desc", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldPassWhenNameIsExactly200Chars() {
        String name = "a".repeat(200);
        GLAccountCommand command = new GLAccountCommand(1L, name, null, "GL001", false, true, 1, 1, "desc", null);
        assertThatCode(command::validateForCreate).doesNotThrowAnyException();
    }

    @Test
    void validateForCreate_shouldFailWhenGlCodeIsBlank() {
        GLAccountCommand command = new GLAccountCommand(1L, "Test Account", null, "", false, true, 1, 1, "desc", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldFailWhenTypeIsNull() {
        GLAccountCommand command = new GLAccountCommand(1L, "Test Account", null, "GL001", false, true, null, 1, "desc", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldFailWhenManualEntriesAllowedIsNull() {
        GLAccountCommand command = new GLAccountCommand(1L, "Test Account", null, "GL001", false, null, 1, 1, "desc", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForUpdate_shouldPassWithValidInput() {
        GLAccountCommand command = new GLAccountCommand(1L, "Updated Name", null, null, null, null, null, null, null, null);
        assertThatCode(command::validateForUpdate).doesNotThrowAnyException();
    }

    @Test
    void validateForUpdate_shouldFailWhenAllFieldsAreNull() {
        GLAccountCommand command = new GLAccountCommand(1L, null, null, null, null, null, null, null, null, null);
        assertThatThrownBy(command::validateForUpdate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForUpdate_shouldFailWhenNameIsBlank() {
        GLAccountCommand command = new GLAccountCommand(1L, "", null, null, null, null, null, null, null, null);
        assertThatThrownBy(command::validateForUpdate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void isHeaderAccount_shouldReturnTrueForHeaderUsage() {
        GLAccountCommand command = new GLAccountCommand(1L, "Test", null, "GL001", false, true, 1, GLAccountUsage.HEADER.getValue(), "desc",
                null);
        assertThat(command.isHeaderAccount()).isTrue();
    }

    @Test
    void isHeaderAccount_shouldReturnFalseForDetailUsage() {
        GLAccountCommand command = new GLAccountCommand(1L, "Test", null, "GL001", false, true, 1, GLAccountUsage.DETAIL.getValue(), "desc",
                null);
        assertThat(command.isHeaderAccount()).isFalse();
    }

    @Test
    void isHeaderAccount_shouldReturnFalseForNullUsage() {
        GLAccountCommand command = new GLAccountCommand(1L, "Test", null, "GL001", false, true, 1, null, "desc", null);
        assertThat(command.isHeaderAccount()).isFalse();
    }
}
