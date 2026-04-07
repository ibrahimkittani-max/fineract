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
package org.apache.fineract.accounting.journalentry.command;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JournalEntryCommandTest {

    private SingleDebitOrCreditEntryCommand[] validCredits() {
        return new SingleDebitOrCreditEntryCommand[] { new SingleDebitOrCreditEntryCommand(1L, BigDecimal.TEN, "credit comment", null) };
    }

    private SingleDebitOrCreditEntryCommand[] validDebits() {
        return new SingleDebitOrCreditEntryCommand[] { new SingleDebitOrCreditEntryCommand(2L, BigDecimal.ONE, "debit comment", null) };
    }

    @Test
    void validateForCreate_shouldNotThrowWithValidInputs() {
        JournalEntryCommand command = new JournalEntryCommand(1L, "USD", LocalDate.now(), "comments", "REF001", null, BigDecimal.TEN, null,
                null, null, null, null, null, validCredits(), validDebits(), "en", "dd MMMM yyyy", null);
        assertThatCode(command::validateForCreate).doesNotThrowAnyException();
    }

    @Test
    void validateForCreate_shouldThrowWhenOfficeIdIsNull() {
        JournalEntryCommand command = new JournalEntryCommand(null, "USD", LocalDate.now(), "comments", "REF001", null, BigDecimal.TEN,
                null, null, null, null, null, null, validCredits(), validDebits(), "en", "dd MMMM yyyy", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldThrowWhenCurrencyCodeIsBlank() {
        JournalEntryCommand command = new JournalEntryCommand(1L, "", LocalDate.now(), "comments", "REF001", null, BigDecimal.TEN, null,
                null, null, null, null, null, validCredits(), validDebits(), "en", "dd MMMM yyyy", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldThrowWhenTransactionDateIsNull() {
        JournalEntryCommand command = new JournalEntryCommand(1L, "USD", null, "comments", "REF001", null, BigDecimal.TEN, null, null, null,
                null, null, null, validCredits(), validDebits(), "en", "dd MMMM yyyy", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldThrowWhenCreditsArrayIsEmptyTriggersGlAccountValidation() {
        SingleDebitOrCreditEntryCommand[] emptyCredits = new SingleDebitOrCreditEntryCommand[] {};
        JournalEntryCommand command = new JournalEntryCommand(1L, "USD", LocalDate.now(), "comments", "REF001", null, BigDecimal.TEN, null,
                null, null, null, null, null, emptyCredits, validDebits(), "en", "dd MMMM yyyy", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldThrowWhenDebitsArrayIsEmptyTriggersGlAccountValidation() {
        SingleDebitOrCreditEntryCommand[] emptyDebits = new SingleDebitOrCreditEntryCommand[] {};
        JournalEntryCommand command = new JournalEntryCommand(1L, "USD", LocalDate.now(), "comments", "REF001", null, BigDecimal.TEN, null,
                null, null, null, null, null, validCredits(), emptyDebits, "en", "dd MMMM yyyy", null);
        assertThatThrownBy(command::validateForCreate).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldNotThrowWhenCreditsAndDebitsAreNull() {
        JournalEntryCommand command = new JournalEntryCommand(1L, "USD", LocalDate.now(), "comments", "REF001", null, BigDecimal.TEN, null,
                null, null, null, null, null, null, null, "en", "dd MMMM yyyy", null);
        assertThatCode(command::validateForCreate).doesNotThrowAnyException();
    }
}
