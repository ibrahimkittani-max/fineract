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
package org.apache.fineract.accounting.financialactivityaccount.serialization;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.apache.fineract.accounting.common.AccountingConstants.FinancialActivity;
import org.apache.fineract.infrastructure.core.exception.InvalidJsonException;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.apache.fineract.infrastructure.core.serialization.FromJsonHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FinancialActivityAccountDataValidatorTest {

    @Mock
    private FromJsonHelper fromApiJsonHelper;

    @InjectMocks
    private FinancialActivityAccountDataValidator validator;

    @Test
    void validateForCreate_shouldThrowInvalidJsonExceptionWhenJsonIsBlank() {
        assertThatThrownBy(() -> validator.validateForCreate("")).isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void validateForCreate_shouldThrowInvalidJsonExceptionWhenJsonIsNull() {
        assertThatThrownBy(() -> validator.validateForCreate(null)).isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void validateForCreate_shouldThrowWhenFinancialActivityIdIsNull() {
        String json = "{\"financialActivityId\": null, \"glAccountId\": null}";
        doNothing().when(fromApiJsonHelper).checkForUnsupportedParameters(any(), anyString(), any());
        JsonElement element = JsonParser.parseString(json);
        when(fromApiJsonHelper.parse(json)).thenReturn(element);
        when(fromApiJsonHelper.extractIntegerSansLocaleNamed(anyString(), any(JsonElement.class))).thenReturn(null);
        when(fromApiJsonHelper.extractLongNamed(anyString(), any(JsonElement.class))).thenReturn(null);

        assertThatThrownBy(() -> validator.validateForCreate(json)).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForCreate_shouldPassWithValidInput() {
        String json = "{\"financialActivityId\": 100, \"glAccountId\": 1}";
        doNothing().when(fromApiJsonHelper).checkForUnsupportedParameters(any(), anyString(), any());
        JsonElement element = JsonParser.parseString(json);
        when(fromApiJsonHelper.parse(json)).thenReturn(element);
        when(fromApiJsonHelper.extractIntegerSansLocaleNamed(anyString(), any(JsonElement.class)))
                .thenReturn(FinancialActivity.ASSET_TRANSFER.getValue());
        when(fromApiJsonHelper.extractLongNamed(anyString(), any(JsonElement.class))).thenReturn(1L);

        assertThatCode(() -> validator.validateForCreate(json)).doesNotThrowAnyException();
    }

    @Test
    void validateForUpdate_shouldThrowInvalidJsonExceptionWhenJsonIsBlank() {
        assertThatThrownBy(() -> validator.validateForUpdate("")).isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void validateForUpdate_shouldPassWithValidPartialUpdate() {
        String json = "{\"glAccountId\": 2}";
        doNothing().when(fromApiJsonHelper).checkForUnsupportedParameters(any(), anyString(), any());
        JsonElement element = JsonParser.parseString(json);
        when(fromApiJsonHelper.parse(json)).thenReturn(element);
        when(fromApiJsonHelper.parameterExists(anyString(), any(JsonElement.class))).thenReturn(false);

        assertThatCode(() -> validator.validateForUpdate(json)).doesNotThrowAnyException();
    }
}
