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
package org.apache.fineract.accounting.financialactivityaccount.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.fineract.accounting.common.AccountingConstants.FinancialActivity;
import org.apache.fineract.accounting.financialactivityaccount.domain.FinancialActivityAccount;
import org.apache.fineract.accounting.financialactivityaccount.domain.FinancialActivityAccountRepositoryWrapper;
import org.apache.fineract.accounting.financialactivityaccount.exception.DuplicateFinancialActivityAccountFoundException;
import org.apache.fineract.accounting.financialactivityaccount.exception.FinancialActivityAccountInvalidException;
import org.apache.fineract.accounting.financialactivityaccount.serialization.FinancialActivityAccountDataValidator;
import org.apache.fineract.accounting.glaccount.domain.GLAccount;
import org.apache.fineract.accounting.glaccount.domain.GLAccountRepositoryWrapper;
import org.apache.fineract.accounting.glaccount.domain.GLAccountType;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.infrastructure.core.data.CommandProcessingResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class FinancialActivityAccountWritePlatformServiceTest {

    @Mock
    private FinancialActivityAccountRepositoryWrapper financialActivityAccountRepository;

    @Mock
    private FinancialActivityAccountDataValidator fromApiJsonDeserializer;

    @Mock
    private GLAccountRepositoryWrapper glAccountRepositoryWrapper;

    @InjectMocks
    private FinancialActivityAccountWritePlatformServiceImpl service;

    @Mock
    private JsonCommand jsonCommand;

    @Mock
    private GLAccount glAccount;

    @Test
    void createFinancialActivityAccountMapping_shouldSucceed() {
        when(jsonCommand.json()).thenReturn("{}");
        when(jsonCommand.integerValueSansLocaleOfParameterNamed("financialActivityId"))
                .thenReturn(FinancialActivity.ASSET_TRANSFER.getValue());
        when(jsonCommand.longValueOfParameterNamed("glAccountId")).thenReturn(1L);
        when(glAccountRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(glAccount);
        when(glAccount.getType()).thenReturn(GLAccountType.ASSET.getValue());

        CommandProcessingResult result = service.createFinancialActivityAccountMapping(jsonCommand);

        assertThat(result).isNotNull();
        verify(financialActivityAccountRepository).saveAndFlush(any(FinancialActivityAccount.class));
    }

    @Test
    void createFinancialActivityAccountMapping_shouldThrowOnAccountTypeMismatch() {
        when(jsonCommand.json()).thenReturn("{}");
        when(jsonCommand.integerValueSansLocaleOfParameterNamed("financialActivityId"))
                .thenReturn(FinancialActivity.ASSET_TRANSFER.getValue());
        when(jsonCommand.longValueOfParameterNamed("glAccountId")).thenReturn(1L);
        when(glAccountRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(glAccount);
        when(glAccount.getType()).thenReturn(GLAccountType.LIABILITY.getValue());

        assertThatThrownBy(() -> service.createFinancialActivityAccountMapping(jsonCommand))
                .isInstanceOf(FinancialActivityAccountInvalidException.class);
    }

    @Test
    void createFinancialActivityAccountMapping_shouldThrowOnDuplicateActivity() {
        when(jsonCommand.json()).thenReturn("{}");
        when(jsonCommand.integerValueSansLocaleOfParameterNamed("financialActivityId"))
                .thenReturn(FinancialActivity.ASSET_TRANSFER.getValue());
        when(jsonCommand.longValueOfParameterNamed("glAccountId")).thenReturn(1L);
        when(glAccountRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(glAccount);
        when(glAccount.getType()).thenReturn(GLAccountType.ASSET.getValue());
        doThrow(new DataIntegrityViolationException("financial_activity_type")).when(financialActivityAccountRepository)
                .saveAndFlush(any(FinancialActivityAccount.class));

        assertThatThrownBy(() -> service.createFinancialActivityAccountMapping(jsonCommand))
                .isInstanceOf(DuplicateFinancialActivityAccountFoundException.class);
    }

    @Test
    void updateGLAccountActivityMapping_shouldSucceed() {
        FinancialActivityAccount existingMapping = FinancialActivityAccount.createNew(glAccount,
                FinancialActivity.ASSET_TRANSFER.getValue());

        when(jsonCommand.json()).thenReturn("{}");
        when(financialActivityAccountRepository.findOneWithNotFoundDetection(1L)).thenReturn(existingMapping);
        when(glAccount.getId()).thenReturn(1L);
        when(jsonCommand.isChangeInLongParameterNamed("glAccountId", 1L)).thenReturn(false);
        when(jsonCommand.isChangeInIntegerSansLocaleParameterNamed("financialActivityId", FinancialActivity.ASSET_TRANSFER.getValue()))
                .thenReturn(false);

        CommandProcessingResult result = service.updateGLAccountActivityMapping(1L, jsonCommand);

        assertThat(result).isNotNull();
    }

    @Test
    void deleteGLAccountActivityMapping_shouldSucceed() {
        FinancialActivityAccount existingMapping = FinancialActivityAccount.createNew(glAccount,
                FinancialActivity.ASSET_TRANSFER.getValue());
        when(financialActivityAccountRepository.findOneWithNotFoundDetection(1L)).thenReturn(existingMapping);

        CommandProcessingResult result = service.deleteGLAccountActivityMapping(1L, jsonCommand);

        assertThat(result).isNotNull();
        verify(financialActivityAccountRepository).delete(existingMapping);
    }
}
