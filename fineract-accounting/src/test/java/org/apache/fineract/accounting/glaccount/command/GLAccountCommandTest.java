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

import org.apache.fineract.accounting.glaccount.domain.GLAccountType;
import org.apache.fineract.accounting.glaccount.domain.GLAccountUsage;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GLAccountCommandTest {

    @Test
    void validateForCreate_shouldNotThrowWithValidInputs() {
        GLAccountCommand command = new GLAccountCommand(1L, "Test Account", null, "GL001", false, true, GLAccountType.ASSET.getValue(),
                GLAccountUsage.DETAIL.getValue(), "Description", null);
        assertThatCode(command::validateForCreate).doesNotThrowAnyException();
    }

    @Test
    void validateForCreate_shouldThrowWhenNameIsBlank() {
        GLAccountCommand command = new GLAccountCommand(1L, "", null, "GL001", false, true, GLAccountType.ASSET.getValue(),
                GLAccountUsage.DETAIL.getValue(), "Description", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldThrowWhenGlCodeIsNull() {
        GLAccountCommand command = new GLAccountCommand(1L, "Test Account", null, null, false, true, GLAccountType.ASSET.getValue(),
                GLAccountUsage.DETAIL.getValue(), "Description", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldThrowWhenTypeIsNull() {
        GLAccountCommand command = new GLAccountCommand(1L, "Test Account", null, "GL001", false, true, null,
                GLAccountUsage.DETAIL.getValue(), "Description", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldThrowWhenManualEntriesAllowedIsNull() {
        GLAccountCommand command = new GLAccountCommand(1L, "Test Account", null, "GL001", false, null, GLAccountType.ASSET.getValue(),
                GLAccountUsage.DETAIL.getValue(), "Description", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForUpdate_shouldNotThrowWithValidInputs() {
        GLAccountCommand command = new GLAccountCommand(1L, "Updated Name", null, null, null, null, null, null, null, null);
        assertThatCode(command::validateForUpdate).doesNotThrowAnyException();
    }

    @Test
    void validateForUpdate_shouldThrowWhenAllFieldsAreNull() {
        GLAccountCommand command = new GLAccountCommand(1L, null, null, null, null, null, null, null, null, null);
        assertThatThrownBy(command::validateForUpdate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void isHeaderAccount_shouldReturnTrueForHeaderUsage() {
        GLAccountCommand command = new GLAccountCommand(1L, "Header Account", null, "GL001", false, true, GLAccountType.ASSET.getValue(),
                GLAccountUsage.HEADER.getValue(), "Description", null);
        assertThat(command.isHeaderAccount()).isTrue();
    }

    @Test
    void isHeaderAccount_shouldReturnFalseForDetailUsage() {
        GLAccountCommand command = new GLAccountCommand(1L, "Detail Account", null, "GL001", false, true, GLAccountType.ASSET.getValue(),
                GLAccountUsage.DETAIL.getValue(), "Description", null);
        assertThat(command.isHeaderAccount()).isFalse();
    }
}
