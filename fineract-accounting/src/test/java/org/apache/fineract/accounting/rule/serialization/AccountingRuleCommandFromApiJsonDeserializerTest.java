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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.apache.fineract.infrastructure.core.data.DataValidatorBuilder;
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
    void validateForCreate_shouldThrowInvalidJsonExceptionWhenJsonIsBlank() {
        assertThatThrownBy(() -> deserializer.validateForCreate("")).isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void validateForCreate_shouldThrowInvalidJsonExceptionWhenJsonIsNull() {
        assertThatThrownBy(() -> deserializer.validateForCreate(null)).isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void validateForCreate_shouldThrowWhenBothCreditAccountAndCreditTagsAreMissing() {
        String json = "{\"name\": \"Rule1\", \"officeId\": 1, \"accountToDebitId\": 1}";
        doNothing().when(fromApiJsonHelper).checkForUnsupportedParameters(any(), anyString(), any());
        JsonElement element = JsonParser.parseString(json);
        when(fromApiJsonHelper.parse(json)).thenReturn(element);
        when(fromApiJsonHelper.extractLongNamed(anyString(), any(JsonElement.class))).thenReturn(null);
        when(fromApiJsonHelper.extractStringNamed(anyString(), any(JsonElement.class))).thenReturn(null);
        when(fromApiJsonHelper.extractArrayNamed(anyString(), any(JsonElement.class))).thenReturn(null);
        when(fromApiJsonHelper.extractBooleanNamed(anyString(), any(JsonElement.class))).thenReturn(null);

        assertThatThrownBy(() -> deserializer.validateForCreate(json)).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldPassWithValidAccountIds() {
        String json = "{\"name\": \"Rule1\", \"officeId\": 1, \"accountToDebitId\": 1, \"accountToCreditId\": 2}";
        doNothing().when(fromApiJsonHelper).checkForUnsupportedParameters(any(), anyString(), any());
        JsonElement element = JsonParser.parseString(json);
        when(fromApiJsonHelper.parse(json)).thenReturn(element);
        when(fromApiJsonHelper.extractLongNamed("accountToDebitId", element)).thenReturn(1L);
        when(fromApiJsonHelper.extractLongNamed("accountToCreditId", element)).thenReturn(2L);
        when(fromApiJsonHelper.extractLongNamed("officeId", element)).thenReturn(1L);
        when(fromApiJsonHelper.extractStringNamed("name", element)).thenReturn("Rule1");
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
    void validateForUpdate_shouldThrowInvalidJsonExceptionWhenJsonIsBlank() {
        assertThatThrownBy(() -> deserializer.validateForUpdate("")).isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void validateForUpdate_shouldPassWithValidPartialUpdate() {
        String json = "{\"name\": \"Updated Rule\"}";
        doNothing().when(fromApiJsonHelper).checkForUnsupportedParameters(any(), anyString(), any());
        JsonElement element = JsonParser.parseString(json);
        when(fromApiJsonHelper.parse(json)).thenReturn(element);
        when(fromApiJsonHelper.extractLongNamed(anyString(), any(JsonElement.class))).thenReturn(null);
        when(fromApiJsonHelper.extractStringNamed(anyString(), any(JsonElement.class))).thenReturn(null);
        when(fromApiJsonHelper.extractArrayNamed(anyString(), any(JsonElement.class))).thenReturn(null);
        when(fromApiJsonHelper.extractBooleanNamed(anyString(), any(JsonElement.class))).thenReturn(null);

        assertThatCode(() -> deserializer.validateForUpdate(json)).doesNotThrowAnyException();
    }

    @Test
    void validateCreditOrDebitTagArray_shouldPassWithValidTags() {
        String[] tags = { "1", "2", "3" };
        DataValidatorBuilder baseDataValidator = new DataValidatorBuilder(new java.util.ArrayList<>()).resource("AccountingRule");
        assertThatCode(() -> deserializer.validateCreditOrDebitTagArray(tags, baseDataValidator, "creditTags")).doesNotThrowAnyException();
    }

    @Test
    void validateCreditOrDebitTagArray_shouldBeNoOpWithNullArray() {
        DataValidatorBuilder baseDataValidator = new DataValidatorBuilder(new java.util.ArrayList<>()).resource("AccountingRule");
        assertThatCode(() -> deserializer.validateCreditOrDebitTagArray(null, baseDataValidator, "creditTags")).doesNotThrowAnyException();
    }
}
