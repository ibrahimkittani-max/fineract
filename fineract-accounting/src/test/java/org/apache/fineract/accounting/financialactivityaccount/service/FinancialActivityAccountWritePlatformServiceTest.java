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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;
import org.apache.fineract.accounting.common.AccountingConstants.FinancialActivity;
import org.apache.fineract.accounting.financialactivityaccount.api.FinancialActivityAccountsJsonInputParams;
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

    @Test
    void createMapping_shouldSucceedWithValidInputs() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.commandId()).thenReturn(1L);
        when(command.integerValueSansLocaleOfParameterNamed(FinancialActivityAccountsJsonInputParams.FINANCIAL_ACTIVITY_ID.getValue()))
                .thenReturn(FinancialActivity.ASSET_TRANSFER.getValue());
        when(command.longValueOfParameterNamed(FinancialActivityAccountsJsonInputParams.GL_ACCOUNT_ID.getValue())).thenReturn(1L);

        GLAccount glAccount = mock(GLAccount.class);
        when(glAccount.getType()).thenReturn(GLAccountType.ASSET.getValue());
        when(glAccountRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(glAccount);

        FinancialActivityAccount savedAccount = mock(FinancialActivityAccount.class);
        when(savedAccount.getId()).thenReturn(10L);
        when(financialActivityAccountRepository.saveAndFlush(any(FinancialActivityAccount.class))).thenReturn(savedAccount);

        CommandProcessingResult result = service.createFinancialActivityAccountMapping(command);
        assertThat(result).isNotNull();
    }

    @Test
    void createMapping_shouldThrowWhenAccountTypeInvalid() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.integerValueSansLocaleOfParameterNamed(FinancialActivityAccountsJsonInputParams.FINANCIAL_ACTIVITY_ID.getValue()))
                .thenReturn(FinancialActivity.ASSET_TRANSFER.getValue());
        when(command.longValueOfParameterNamed(FinancialActivityAccountsJsonInputParams.GL_ACCOUNT_ID.getValue())).thenReturn(1L);

        GLAccount glAccount = mock(GLAccount.class);
        when(glAccount.getType()).thenReturn(GLAccountType.LIABILITY.getValue());
        when(glAccountRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(glAccount);

        assertThatThrownBy(() -> service.createFinancialActivityAccountMapping(command))
                .isInstanceOf(FinancialActivityAccountInvalidException.class);
    }

    @Test
    void createMapping_shouldThrowDuplicateException() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.integerValueSansLocaleOfParameterNamed(FinancialActivityAccountsJsonInputParams.FINANCIAL_ACTIVITY_ID.getValue()))
                .thenReturn(FinancialActivity.ASSET_TRANSFER.getValue());
        when(command.longValueOfParameterNamed(FinancialActivityAccountsJsonInputParams.GL_ACCOUNT_ID.getValue())).thenReturn(1L);

        GLAccount glAccount = mock(GLAccount.class);
        when(glAccount.getType()).thenReturn(GLAccountType.ASSET.getValue());
        when(glAccountRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(glAccount);

        DataIntegrityViolationException dve = mock(DataIntegrityViolationException.class);
        Throwable cause = new RuntimeException("financial_activity_type unique constraint");
        when(dve.getMostSpecificCause()).thenReturn(cause);
        when(financialActivityAccountRepository.saveAndFlush(any(FinancialActivityAccount.class))).thenThrow(dve);

        assertThatThrownBy(() -> service.createFinancialActivityAccountMapping(command))
                .isInstanceOf(DuplicateFinancialActivityAccountFoundException.class);
    }

    @Test
    void updateMapping_shouldSkipSaveWhenNoChanges() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.commandId()).thenReturn(1L);

        FinancialActivityAccount existingAccount = mock(FinancialActivityAccount.class);
        GLAccount existingGlAccount = mock(GLAccount.class);
        when(existingGlAccount.getId()).thenReturn(1L);
        when(existingAccount.getGlAccount()).thenReturn(existingGlAccount);
        when(existingAccount.getFinancialActivityType()).thenReturn(FinancialActivity.ASSET_TRANSFER.getValue());
        when(financialActivityAccountRepository.findOneWithNotFoundDetection(10L)).thenReturn(existingAccount);

        when(command.isChangeInLongParameterNamed(anyString(), any())).thenReturn(false);
        when(command.isChangeInIntegerSansLocaleParameterNamed(anyString(), any())).thenReturn(false);

        CommandProcessingResult result = service.updateGLAccountActivityMapping(10L, command);
        assertThat(result).isNotNull();
        verify(financialActivityAccountRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateMapping_shouldSaveWhenGlAccountChanges() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.commandId()).thenReturn(1L);

        FinancialActivityAccount existingAccount = mock(FinancialActivityAccount.class);
        GLAccount existingGlAccount = mock(GLAccount.class);
        when(existingGlAccount.getId()).thenReturn(1L);
        when(existingGlAccount.getType()).thenReturn(GLAccountType.ASSET.getValue());
        when(existingAccount.getGlAccount()).thenReturn(existingGlAccount);
        when(existingAccount.getFinancialActivityType()).thenReturn(FinancialActivity.ASSET_TRANSFER.getValue());
        when(financialActivityAccountRepository.findOneWithNotFoundDetection(10L)).thenReturn(existingAccount);

        when(command.isChangeInLongParameterNamed(FinancialActivityAccountsJsonInputParams.GL_ACCOUNT_ID.getValue(), 1L)).thenReturn(true);
        when(command.longValueOfParameterNamed(FinancialActivityAccountsJsonInputParams.GL_ACCOUNT_ID.getValue())).thenReturn(2L);
        when(command.isChangeInIntegerSansLocaleParameterNamed(anyString(), any())).thenReturn(false);

        GLAccount newGlAccount = mock(GLAccount.class);
        when(newGlAccount.getType()).thenReturn(GLAccountType.ASSET.getValue());
        when(glAccountRepositoryWrapper.findOneWithNotFoundDetection(2L)).thenReturn(newGlAccount);

        CommandProcessingResult result = service.updateGLAccountActivityMapping(10L, command);
        assertThat(result).isNotNull();
        verify(financialActivityAccountRepository).saveAndFlush(any());
    }

    @Test
    void deleteMapping_shouldVerifyDeleteCalled() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.commandId()).thenReturn(1L);
        FinancialActivityAccount existingAccount = mock(FinancialActivityAccount.class);
        when(financialActivityAccountRepository.findOneWithNotFoundDetection(10L)).thenReturn(existingAccount);

        CommandProcessingResult result = service.deleteGLAccountActivityMapping(10L, command);
        assertThat(result).isNotNull();
        verify(financialActivityAccountRepository).delete(existingAccount);
    }

    @Test
    void findChanges_shouldReturnChangedGlAccountId() {
        JsonCommand command = mock(JsonCommand.class);
        FinancialActivityAccount financialActivityAccount = mock(FinancialActivityAccount.class);
        GLAccount glAccount = mock(GLAccount.class);
        when(glAccount.getId()).thenReturn(1L);
        when(financialActivityAccount.getGlAccount()).thenReturn(glAccount);
        when(financialActivityAccount.getFinancialActivityType()).thenReturn(FinancialActivity.ASSET_TRANSFER.getValue());

        when(command.isChangeInLongParameterNamed(FinancialActivityAccountsJsonInputParams.GL_ACCOUNT_ID.getValue(), 1L)).thenReturn(true);
        when(command.longValueOfParameterNamed(FinancialActivityAccountsJsonInputParams.GL_ACCOUNT_ID.getValue())).thenReturn(2L);
        when(command.isChangeInIntegerSansLocaleParameterNamed(anyString(), any())).thenReturn(false);

        Map<String, Object> changes = service.findChanges(command, financialActivityAccount);
        assertThat(changes).containsKey(FinancialActivityAccountsJsonInputParams.GL_ACCOUNT_ID.getValue());
    }

    @Test
    void findChanges_shouldReturnEmptyMapWhenNoChanges() {
        JsonCommand command = mock(JsonCommand.class);
        FinancialActivityAccount financialActivityAccount = mock(FinancialActivityAccount.class);
        GLAccount glAccount = mock(GLAccount.class);
        when(glAccount.getId()).thenReturn(1L);
        when(financialActivityAccount.getGlAccount()).thenReturn(glAccount);
        when(financialActivityAccount.getFinancialActivityType()).thenReturn(FinancialActivity.ASSET_TRANSFER.getValue());

        when(command.isChangeInLongParameterNamed(anyString(), any())).thenReturn(false);
        when(command.isChangeInIntegerSansLocaleParameterNamed(anyString(), any())).thenReturn(false);

        Map<String, Object> changes = service.findChanges(command, financialActivityAccount);
        assertThat(changes).isEmpty();
    }
}
