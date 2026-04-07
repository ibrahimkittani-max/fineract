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
package org.apache.fineract.accounting.accrual.serialization;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.time.LocalDate;
import java.util.HashMap;
import org.apache.fineract.infrastructure.businessdate.domain.BusinessDateType;
import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenant;
import org.apache.fineract.infrastructure.core.exception.InvalidJsonException;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.apache.fineract.infrastructure.core.serialization.FromJsonHelper;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccrualAccountingDataValidatorTest {

    @Mock
    private FromJsonHelper fromApiJsonHelper;

    @InjectMocks
    private AccrualAccountingDataValidator validator;

    @BeforeEach
    void setUp() {
        ThreadLocalContextUtil.setTenant(new FineractPlatformTenant(1L, "default", "Default", "UTC", null));
        HashMap<BusinessDateType, LocalDate> businessDates = new HashMap<>();
        businessDates.put(BusinessDateType.BUSINESS_DATE, LocalDate.now());
        businessDates.put(BusinessDateType.COB_DATE, LocalDate.now().minusDays(1));
        ThreadLocalContextUtil.setBusinessDates(businessDates);
    }

    @AfterEach
    void tearDown() {
        ThreadLocalContextUtil.reset();
    }

    @Test
    void validateLoanPeriodicAccrualData_shouldThrowWhenJsonIsBlank() {
        assertThatThrownBy(() -> validator.validateLoanPeriodicAccrualData("")).isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void validateLoanPeriodicAccrualData_shouldThrowWhenJsonIsNull() {
        assertThatThrownBy(() -> validator.validateLoanPeriodicAccrualData(null)).isInstanceOf(InvalidJsonException.class);
    }

    @Test
    void validateLoanPeriodicAccrualData_shouldThrowWhenDateIsNull() {
        String json = "{\"tillDate\": null}";
        JsonElement element = JsonParser.parseString(json);

        when(fromApiJsonHelper.parse(json)).thenReturn(element);
        when(fromApiJsonHelper.extractLocalDateNamed("tillDate", element)).thenReturn(null);

        assertThatThrownBy(() -> validator.validateLoanPeriodicAccrualData(json)).isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void validateLoanPeriodicAccrualData_shouldPassWithValidPastDate() {
        String json = "{\"tillDate\": \"01 January 2024\"}";
        JsonElement element = JsonParser.parseString(json);
        LocalDate pastDate = LocalDate.now().minusDays(1);

        when(fromApiJsonHelper.parse(json)).thenReturn(element);
        when(fromApiJsonHelper.extractLocalDateNamed("tillDate", element)).thenReturn(pastDate);

        assertThatCode(() -> validator.validateLoanPeriodicAccrualData(json)).doesNotThrowAnyException();
    }
}
