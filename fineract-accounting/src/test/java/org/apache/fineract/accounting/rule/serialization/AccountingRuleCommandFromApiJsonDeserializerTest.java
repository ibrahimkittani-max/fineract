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
package org.apache.fineract.accounting.rule.serialization;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.apache.fineract.infrastructure.core.exception.InvalidJsonException;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.apache.fineract.infrastructure.core.serialization.FromJsonHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountingRuleCommandFromApiJsonDeserializerTest {

    @Mock
    private FromJsonHelper fromApiJsonHelper;

    @InjectMocks
    private AccountingRuleCommandFromApiJsonDeserializer deserializer;

    @Test
    void validateForCreate_shouldThrowWhenJsonIsBlank() {
        assertThatThrownBy(() -> deserializer.validateForCreate("")).isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void validateForCreate_shouldThrowWhenJsonIsNull() {
        assertThatThrownBy(() -> deserializer.validateForCreate(null)).isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void validateForCreate_shouldThrowWhenCreditAndDebitAccountsBothMissing() {
        String json = "{\"officeId\": 1, \"name\": \"Test Rule\"}";
        JsonElement element = JsonParser.parseString(json);

        when(fromApiJsonHelper.parse(json)).thenReturn(element);
        when(fromApiJsonHelper.extractLongNamed("accountToDebit", element)).thenReturn(null);
        when(fromApiJsonHelper.extractLongNamed("accountToCredit", element)).thenReturn(null);
        when(fromApiJsonHelper.extractLongNamed("officeId", element)).thenReturn(1L);
        when(fromApiJsonHelper.extractStringNamed("name", element)).thenReturn("Test Rule");
        when(fromApiJsonHelper.extractStringNamed("description", element)).thenReturn(null);
        when(fromApiJsonHelper.extractArrayNamed("creditTags", element)).thenReturn(null);
        when(fromApiJsonHelper.extractArrayNamed("debitTags", element)).thenReturn(null);
        when(fromApiJsonHelper.extractStringNamed("allowMultipleCreditEntries", element)).thenReturn(null);
        when(fromApiJsonHelper.extractBooleanNamed("allowMultipleCreditEntries", element)).thenReturn(null);
        when(fromApiJsonHelper.extractStringNamed("allowMultipleDebitEntries", element)).thenReturn(null);
        when(fromApiJsonHelper.extractBooleanNamed("allowMultipleDebitEntries", element)).thenReturn(null);

        assertThatThrownBy(() -> deserializer.validateForCreate(json)).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldPassWhenCreditAccountProvided() {
        String json = "{\"officeId\": 1, \"name\": \"Test Rule\", \"accountToCredit\": 1, \"accountToDebit\": 2}";
        JsonElement element = JsonParser.parseString(json);

        when(fromApiJsonHelper.parse(json)).thenReturn(element);
        when(fromApiJsonHelper.extractLongNamed("accountToDebit", element)).thenReturn(2L);
        when(fromApiJsonHelper.extractLongNamed("accountToCredit", element)).thenReturn(1L);
        when(fromApiJsonHelper.extractLongNamed("officeId", element)).thenReturn(1L);
        when(fromApiJsonHelper.extractStringNamed("name", element)).thenReturn("Test Rule");
        when(fromApiJsonHelper.extractStringNamed("description", element)).thenReturn(null);
        when(fromApiJsonHelper.extractArrayNamed("creditTags", element)).thenReturn(null);
        when(fromApiJsonHelper.extractArrayNamed("debitTags", element)).thenReturn(null);
        when(fromApiJsonHelper.extractStringNamed("allowMultipleCreditEntries", element)).thenReturn(null);
        when(fromApiJsonHelper.extractBooleanNamed("allowMultipleCreditEntries", element)).thenReturn(null);
        when(fromApiJsonHelper.extractStringNamed("allowMultipleDebitEntries", element)).thenReturn(null);
        when(fromApiJsonHelper.extractBooleanNamed("allowMultipleDebitEntries", element)).thenReturn(null);

        assertThatCode(() -> deserializer.validateForCreate(json)).doesNotThrowAnyException();
    }

    @Test
    void validateForUpdate_shouldThrowWhenJsonIsBlank() {
        assertThatThrownBy(() -> deserializer.validateForUpdate("")).isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void validateForUpdate_shouldThrowWhenJsonIsNull() {
        assertThatThrownBy(() -> deserializer.validateForUpdate(null)).isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void validateForUpdate_shouldPassWithValidInput() {
        String json = "{\"name\": \"Updated Rule\"}";
        JsonElement element = JsonParser.parseString(json);

        when(fromApiJsonHelper.parse(json)).thenReturn(element);
        when(fromApiJsonHelper.extractLongNamed("accountToDebit", element)).thenReturn(null);
        when(fromApiJsonHelper.extractLongNamed("accountToCredit", element)).thenReturn(null);
        when(fromApiJsonHelper.extractLongNamed("officeId", element)).thenReturn(null);
        when(fromApiJsonHelper.extractStringNamed("name", element)).thenReturn("Updated Rule");
        when(fromApiJsonHelper.extractStringNamed("description", element)).thenReturn(null);
        when(fromApiJsonHelper.extractArrayNamed("creditTags", element)).thenReturn(null);
        when(fromApiJsonHelper.extractArrayNamed("debitTags", element)).thenReturn(null);
        when(fromApiJsonHelper.extractStringNamed("allowMultipleCreditEntries", element)).thenReturn(null);
        when(fromApiJsonHelper.extractBooleanNamed("allowMultipleCreditEntries", element)).thenReturn(null);
        when(fromApiJsonHelper.extractStringNamed("allowMultipleDebitEntries", element)).thenReturn(null);
        when(fromApiJsonHelper.extractBooleanNamed("allowMultipleDebitEntries", element)).thenReturn(null);

        assertThatCode(() -> deserializer.validateForUpdate(json)).doesNotThrowAnyException();
    }

    @Test
    void validateForCreate_shouldThrowWhenNameIsMissing() {
        String json = "{\"officeId\": 1, \"accountToDebit\": 1, \"accountToCredit\": 2}";
        JsonElement element = JsonParser.parseString(json);

        when(fromApiJsonHelper.parse(json)).thenReturn(element);
        when(fromApiJsonHelper.extractLongNamed("accountToDebit", element)).thenReturn(1L);
        when(fromApiJsonHelper.extractLongNamed("accountToCredit", element)).thenReturn(2L);
        when(fromApiJsonHelper.extractLongNamed("officeId", element)).thenReturn(1L);
        when(fromApiJsonHelper.extractStringNamed("name", element)).thenReturn(null);
        when(fromApiJsonHelper.extractStringNamed("description", element)).thenReturn(null);
        when(fromApiJsonHelper.extractArrayNamed("creditTags", element)).thenReturn(null);
        when(fromApiJsonHelper.extractArrayNamed("debitTags", element)).thenReturn(null);
        when(fromApiJsonHelper.extractStringNamed("allowMultipleCreditEntries", element)).thenReturn(null);
        when(fromApiJsonHelper.extractBooleanNamed("allowMultipleCreditEntries", element)).thenReturn(null);
        when(fromApiJsonHelper.extractStringNamed("allowMultipleDebitEntries", element)).thenReturn(null);
        when(fromApiJsonHelper.extractBooleanNamed("allowMultipleDebitEntries", element)).thenReturn(null);

        assertThatThrownBy(() -> deserializer.validateForCreate(json)).isInstanceOf(PlatformApiDataValidationException.class);
    }
}
