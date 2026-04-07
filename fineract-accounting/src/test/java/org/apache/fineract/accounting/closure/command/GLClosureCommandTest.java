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
package org.apache.fineract.accounting.closure.command;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GLClosureCommandTest {

    @Test
    void validateForCreate_shouldPassWithValidInput() {
        GLClosureCommand command = new GLClosureCommand(1L, 1L, LocalDate.now(), "Valid comments");
        assertThatCode(command::validateForCreate).doesNotThrowAnyException();
    }

    @Test
    void validateForCreate_shouldFailWhenOfficeIdIsNull() {
        GLClosureCommand command = new GLClosureCommand(1L, null, LocalDate.now(), "comments");
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldFailWhenClosingDateIsNull() {
        GLClosureCommand command = new GLClosureCommand(1L, 1L, null, "comments");
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldPassWithNullComments() {
        GLClosureCommand command = new GLClosureCommand(1L, 1L, LocalDate.now(), null);
        assertThatCode(command::validateForCreate).doesNotThrowAnyException();
    }

    @Test
    void validateForCreate_shouldFailWhenCommentsExceed500Chars() {
        String longComments = "a".repeat(501);
        GLClosureCommand command = new GLClosureCommand(1L, 1L, LocalDate.now(), longComments);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldPassWhenCommentsExactly500Chars() {
        String comments = "a".repeat(500);
        GLClosureCommand command = new GLClosureCommand(1L, 1L, LocalDate.now(), comments);
        assertThatCode(command::validateForCreate).doesNotThrowAnyException();
    }

    @Test
    void validateForUpdate_shouldPassWithValidComments() {
        GLClosureCommand command = new GLClosureCommand(1L, null, null, "Updated comments");
        assertThatCode(command::validateForUpdate).doesNotThrowAnyException();
    }

    @Test
    void validateForUpdate_shouldFailWhenCommentsExceed500Chars() {
        String longComments = "a".repeat(501);
        GLClosureCommand command = new GLClosureCommand(1L, null, null, longComments);
        assertThatThrownBy(command::validateForUpdate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForUpdate_shouldFailWhenAllFieldsAreNull() {
        GLClosureCommand command = new GLClosureCommand(1L, null, null, null);
        assertThatThrownBy(command::validateForUpdate).isInstanceOf(PlatformApiDataValidationException.class);
    }
}
