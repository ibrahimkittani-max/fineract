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
package org.apache.fineract.accounting.journalentry.data;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.apache.fineract.infrastructure.core.serialization.FromJsonHelper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JournalEntryDataValidatorTest {

    @Mock
    private FromJsonHelper fromApiJsonHelper;

    @InjectMocks
    private JournalEntryDataValidator validator;

    @Test
    void validateForUpdateRunningBalance_shouldPassWithValidOfficeId() {
        String json = "{\"officeId\": 1}";
        JsonElement element = JsonParser.parseString(json);

        JsonCommand command = JsonCommand.from(json, element, fromApiJsonHelper, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null);

        when(fromApiJsonHelper.parameterExists("officeId", element)).thenReturn(true);
        when(fromApiJsonHelper.extractStringNamed("officeId", element)).thenReturn("1");

        assertThatCode(() -> validator.validateForUpdateRunningBalance(command)).doesNotThrowAnyException();
    }

    @Test
    void validateForUpdateRunningBalance_shouldPassWhenOfficeIdNotPresent() {
        String json = "{}";
        JsonElement element = JsonParser.parseString(json);

        JsonCommand command = JsonCommand.from(json, element, fromApiJsonHelper, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null);

        when(fromApiJsonHelper.parameterExists("officeId", element)).thenReturn(false);

        assertThatCode(() -> validator.validateForUpdateRunningBalance(command)).doesNotThrowAnyException();
    }

    @Test
    void validateForUpdateRunningBalance_shouldFailWithInvalidOfficeId() {
        String json = "{\"officeId\": \"abc\"}";
        JsonElement element = JsonParser.parseString(json);

        JsonCommand command = JsonCommand.from(json, element, fromApiJsonHelper, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null);

        when(fromApiJsonHelper.parameterExists("officeId", element)).thenReturn(true);
        when(fromApiJsonHelper.extractStringNamed("officeId", element)).thenReturn("abc");

        assertThatThrownBy(() -> validator.validateForUpdateRunningBalance(command)).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateForUpdateRunningBalance_shouldFailWithNegativeOfficeId() {
        String json = "{\"officeId\": \"-1\"}";
        JsonElement element = JsonParser.parseString(json);

        JsonCommand command = JsonCommand.from(json, element, fromApiJsonHelper, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null);

        when(fromApiJsonHelper.parameterExists("officeId", element)).thenReturn(true);
        when(fromApiJsonHelper.extractStringNamed("officeId", element)).thenReturn("-1");

        assertThatThrownBy(() -> validator.validateForUpdateRunningBalance(command)).isInstanceOf(PlatformApiDataValidationException.class);
    }
}
