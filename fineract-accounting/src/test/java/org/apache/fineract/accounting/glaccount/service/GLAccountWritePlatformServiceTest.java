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
package org.apache.fineract.accounting.glaccount.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.apache.fineract.accounting.glaccount.command.GLAccountCommand;
import org.apache.fineract.accounting.glaccount.domain.GLAccount;
import org.apache.fineract.accounting.glaccount.domain.GLAccountRepository;
import org.apache.fineract.accounting.glaccount.domain.GLAccountUsage;
import org.apache.fineract.accounting.glaccount.exception.GLAccountDuplicateException;
import org.apache.fineract.accounting.glaccount.exception.GLAccountInvalidDeleteException;
import org.apache.fineract.accounting.glaccount.exception.GLAccountInvalidParentException;
import org.apache.fineract.accounting.glaccount.exception.GLAccountNotFoundException;
import org.apache.fineract.accounting.glaccount.serialization.GLAccountCommandFromApiJsonDeserializer;
import org.apache.fineract.accounting.journalentry.domain.JournalEntryRepository;
import org.apache.fineract.accounting.producttoaccountmapping.domain.ProductToGLAccountMappingRepository;
import org.apache.fineract.infrastructure.codes.domain.CodeValueRepositoryWrapper;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.infrastructure.core.data.CommandProcessingResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
class GLAccountWritePlatformServiceTest {

    @Mock
    private GLAccountRepository glAccountRepository;

    @Mock
    private JournalEntryRepository glJournalEntryRepository;

    @Mock
    private ProductToGLAccountMappingRepository productToGLAccountMappingRepository;

    @Mock
    private GLAccountCommandFromApiJsonDeserializer fromApiJsonDeserializer;

    @Mock
    private CodeValueRepositoryWrapper codeValueRepositoryWrapper;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private GLAccountWritePlatformServiceJpaRepositoryImpl service;

    @Mock
    private JsonCommand jsonCommand;

    @Test
    void createGLAccount_shouldSucceedWithValidInput() {
        GLAccountCommand accountCommand = new GLAccountCommand(null, "Test", null, "GL001", false, true, 1, 1, "desc", null);

        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(accountCommand);
        when(jsonCommand.json()).thenReturn("{}");
        when(jsonCommand.longValueOfParameterNamed("parentId")).thenReturn(null);
        when(jsonCommand.longValueOfParameterNamed("tagId")).thenReturn(null);
        when(jsonCommand.longValueOfParameterNamed("type")).thenReturn(1L);
        when(jsonCommand.stringValueOfParameterNamed("name")).thenReturn("Test");
        when(jsonCommand.stringValueOfParameterNamed("glCode")).thenReturn("GL001");
        when(jsonCommand.stringValueOfParameterNamed("description")).thenReturn("desc");
        when(jsonCommand.booleanPrimitiveValueOfParameterNamed("manualEntriesAllowed")).thenReturn(true);
        when(jsonCommand.integerValueSansLocaleOfParameterNamed("usage")).thenReturn(1);
        when(jsonCommand.integerValueSansLocaleOfParameterNamed("type")).thenReturn(1);
        when(jsonCommand.booleanPrimitiveValueOfParameterNamed("disabled")).thenReturn(false);
        when(glAccountRepository.saveAndFlush(any(GLAccount.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CommandProcessingResult result = service.createGLAccount(jsonCommand);

        assertThat(result).isNotNull();
    }

    @Test
    void createGLAccount_shouldValidateParentIsHeaderAccount() {
        GLAccountCommand accountCommand = new GLAccountCommand(null, "Test", 1L, "GL001", false, true, 1, 1, "desc", null);
        GLAccount parentAccount = new GLAccount();
        parentAccount.setUsage(GLAccountUsage.DETAIL.getValue());

        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(accountCommand);
        when(jsonCommand.json()).thenReturn("{}");
        when(jsonCommand.longValueOfParameterNamed("parentId")).thenReturn(1L);
        when(glAccountRepository.findById(1L)).thenReturn(Optional.of(parentAccount));

        assertThatThrownBy(() -> service.createGLAccount(jsonCommand)).isInstanceOf(GLAccountInvalidParentException.class);
    }

    @Test
    void createGLAccount_shouldThrowOnDuplicateGlCode() {
        GLAccountCommand accountCommand = new GLAccountCommand(null, "Test", null, "GL001", false, true, 1, 1, "desc", null);

        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(accountCommand);
        when(jsonCommand.json()).thenReturn("{}");
        when(jsonCommand.longValueOfParameterNamed("parentId")).thenReturn(null);
        when(jsonCommand.longValueOfParameterNamed("tagId")).thenReturn(null);
        when(jsonCommand.longValueOfParameterNamed("type")).thenReturn(1L);
        when(jsonCommand.stringValueOfParameterNamed("name")).thenReturn("Test");
        when(jsonCommand.stringValueOfParameterNamed("glCode")).thenReturn("GL001");
        when(jsonCommand.stringValueOfParameterNamed("description")).thenReturn("desc");
        when(jsonCommand.booleanPrimitiveValueOfParameterNamed("manualEntriesAllowed")).thenReturn(true);
        when(jsonCommand.integerValueSansLocaleOfParameterNamed("usage")).thenReturn(1);
        when(jsonCommand.integerValueSansLocaleOfParameterNamed("type")).thenReturn(1);
        when(jsonCommand.booleanPrimitiveValueOfParameterNamed("disabled")).thenReturn(false);
        when(glAccountRepository.saveAndFlush(any(GLAccount.class))).thenThrow(new DataIntegrityViolationException("acc_gl_code"));

        assertThatThrownBy(() -> service.createGLAccount(jsonCommand)).isInstanceOf(GLAccountDuplicateException.class);
    }

    @Test
    void deleteGLAccount_shouldThrowWhenAccountNotFound() {
        when(glAccountRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteGLAccount(999L)).isInstanceOf(GLAccountNotFoundException.class);
    }

    @Test
    void deleteGLAccount_shouldThrowWhenAccountHasChildren() {
        GLAccount headerAccount = new GLAccount();
        headerAccount.setUsage(GLAccountUsage.HEADER.getValue());
        headerAccount.getChildren().add(new GLAccount());

        when(glAccountRepository.findById(1L)).thenReturn(Optional.of(headerAccount));

        assertThatThrownBy(() -> service.deleteGLAccount(1L)).isInstanceOf(GLAccountInvalidDeleteException.class);
    }

    @Test
    void deleteGLAccount_shouldThrowWhenJournalEntriesExist() {
        GLAccount detailAccount = new GLAccount();
        detailAccount.setUsage(GLAccountUsage.DETAIL.getValue());

        when(glAccountRepository.findById(1L)).thenReturn(Optional.of(detailAccount));
        when(glJournalEntryRepository.exists(any(Specification.class))).thenReturn(true);

        assertThatThrownBy(() -> service.deleteGLAccount(1L)).isInstanceOf(GLAccountInvalidDeleteException.class);
    }

    @Test
    void deleteGLAccount_shouldThrowWhenProductMappingsExist() {
        GLAccount detailAccount = new GLAccount();
        detailAccount.setUsage(GLAccountUsage.DETAIL.getValue());

        when(glAccountRepository.findById(1L)).thenReturn(Optional.of(detailAccount));
        when(glJournalEntryRepository.exists(any(Specification.class))).thenReturn(false);
        when(productToGLAccountMappingRepository.exists(any(Specification.class))).thenReturn(true);

        assertThatThrownBy(() -> service.deleteGLAccount(1L)).isInstanceOf(GLAccountInvalidDeleteException.class);
    }

    @Test
    void deleteGLAccount_shouldSucceedWhenNoConstraints() {
        GLAccount detailAccount = new GLAccount();
        detailAccount.setUsage(GLAccountUsage.DETAIL.getValue());

        when(glAccountRepository.findById(1L)).thenReturn(Optional.of(detailAccount));
        when(glJournalEntryRepository.exists(any(Specification.class))).thenReturn(false);
        when(productToGLAccountMappingRepository.exists(any(Specification.class))).thenReturn(false);

        CommandProcessingResult result = service.deleteGLAccount(1L);

        assertThat(result).isNotNull();
        verify(glAccountRepository).delete(detailAccount);
    }
}
