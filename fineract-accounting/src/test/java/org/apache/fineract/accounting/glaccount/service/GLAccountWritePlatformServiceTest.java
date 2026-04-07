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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Optional;
import org.apache.fineract.accounting.glaccount.api.GLAccountJsonInputParams;
import org.apache.fineract.accounting.glaccount.command.GLAccountCommand;
import org.apache.fineract.accounting.glaccount.domain.GLAccount;
import org.apache.fineract.accounting.glaccount.domain.GLAccountRepository;
import org.apache.fineract.accounting.glaccount.domain.GLAccountType;
import org.apache.fineract.accounting.glaccount.exception.GLAccountDisableException;
import org.apache.fineract.accounting.glaccount.exception.GLAccountDuplicateException;
import org.apache.fineract.accounting.glaccount.exception.GLAccountInvalidDeleteException;
import org.apache.fineract.accounting.glaccount.exception.GLAccountInvalidParentException;
import org.apache.fineract.accounting.glaccount.exception.GLAccountNotFoundException;
import org.apache.fineract.accounting.glaccount.exception.InvalidParentGLAccountHeadException;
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

    @Test
    void createGLAccount_shouldSucceedWithNoParentAndNoTag() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.commandId()).thenReturn(1L);
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.PARENT_ID.getValue())).thenReturn(null);
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.TAGID.getValue())).thenReturn(null);
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.TYPE.getValue())).thenReturn(1L);

        GLAccountCommand accountCommand = new GLAccountCommand(null, "Test Account", null, "GL001", false, true,
                GLAccountType.ASSET.getValue(), 1, "Description", null);
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(accountCommand);

        GLAccount savedAccount = mock(GLAccount.class);
        when(savedAccount.getId()).thenReturn(10L);
        when(glAccountRepository.saveAndFlush(any(GLAccount.class))).thenReturn(savedAccount);

        CommandProcessingResult result = service.createGLAccount(command);
        assertThat(result).isNotNull();
    }

    @Test
    void createGLAccount_shouldSucceedWithValidParent() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.commandId()).thenReturn(1L);
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.PARENT_ID.getValue())).thenReturn(5L);
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.TAGID.getValue())).thenReturn(null);
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.TYPE.getValue())).thenReturn(1L);

        GLAccountCommand accountCommand = new GLAccountCommand(null, "Test Account", 5L, "GL001", false, true,
                GLAccountType.ASSET.getValue(), 1, "Description", null);
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(accountCommand);

        GLAccount parentAccount = mock(GLAccount.class);
        when(parentAccount.isDetailAccount()).thenReturn(false);
        when(glAccountRepository.findById(5L)).thenReturn(Optional.of(parentAccount));

        GLAccount savedAccount = mock(GLAccount.class);
        when(savedAccount.getId()).thenReturn(10L);
        when(glAccountRepository.saveAndFlush(any(GLAccount.class))).thenReturn(savedAccount);

        CommandProcessingResult result = service.createGLAccount(command);
        assertThat(result).isNotNull();
    }

    @Test
    void createGLAccount_shouldThrowWhenParentIsDetailAccount() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.PARENT_ID.getValue())).thenReturn(5L);
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.TYPE.getValue())).thenReturn(1L);
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.TAGID.getValue())).thenReturn(null);

        GLAccountCommand accountCommand = new GLAccountCommand(null, "Test Account", 5L, "GL001", false, true,
                GLAccountType.ASSET.getValue(), 1, "Description", null);
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(accountCommand);

        GLAccount parentAccount = mock(GLAccount.class);
        when(parentAccount.isDetailAccount()).thenReturn(true);
        when(glAccountRepository.findById(5L)).thenReturn(Optional.of(parentAccount));

        assertThatThrownBy(() -> service.createGLAccount(command)).isInstanceOf(GLAccountInvalidParentException.class);
    }

    @Test
    void createGLAccount_shouldThrowGLAccountDuplicateExceptionOnDuplicateGlCode() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.PARENT_ID.getValue())).thenReturn(null);
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.TAGID.getValue())).thenReturn(null);
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.TYPE.getValue())).thenReturn(1L);
        when(command.stringValueOfParameterNamed(GLAccountJsonInputParams.GL_CODE.getValue())).thenReturn("GL001");

        GLAccountCommand accountCommand = new GLAccountCommand(null, "Test Account", null, "GL001", false, true,
                GLAccountType.ASSET.getValue(), 1, "Description", null);
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(accountCommand);

        DataIntegrityViolationException dve = mock(DataIntegrityViolationException.class);
        Throwable cause = new RuntimeException("acc_gl_code unique constraint violated");
        when(dve.getMostSpecificCause()).thenReturn(cause);
        when(glAccountRepository.saveAndFlush(any(GLAccount.class))).thenThrow(dve);

        assertThatThrownBy(() -> service.createGLAccount(command)).isInstanceOf(GLAccountDuplicateException.class);
    }

    @Test
    void updateGLAccount_shouldThrowWhenAccountNotFound() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.hasParameter(GLAccountJsonInputParams.DISABLED.getValue())).thenReturn(false);
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.PARENT_ID.getValue())).thenReturn(null);

        GLAccountCommand accountCommand = new GLAccountCommand(null, "Updated", null, null, null, null, null, null, null, null);
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(accountCommand);

        when(glAccountRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateGLAccount(999L, command)).isInstanceOf(GLAccountNotFoundException.class);
    }

    @Test
    void updateGLAccount_shouldThrowWhenParentIdEqualsSelfId() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.hasParameter(GLAccountJsonInputParams.DISABLED.getValue())).thenReturn(false);
        when(command.longValueOfParameterNamed(GLAccountJsonInputParams.PARENT_ID.getValue())).thenReturn(1L);

        GLAccountCommand accountCommand = new GLAccountCommand(null, "Updated", 1L, null, null, null, null, null, null, null);
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(accountCommand);

        assertThatThrownBy(() -> service.updateGLAccount(1L, command)).isInstanceOf(InvalidParentGLAccountHeadException.class);
    }

    @Test
    void updateGLAccount_shouldThrowGLAccountDisableExceptionWhenProductAttached() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.hasParameter(GLAccountJsonInputParams.DISABLED.getValue())).thenReturn(true);
        when(command.booleanPrimitiveValueOfParameterNamed(GLAccountJsonInputParams.DISABLED.getValue())).thenReturn(true);

        GLAccountCommand accountCommand = new GLAccountCommand(null, "Updated", null, null, true, null, null, null, null, null);
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(accountCommand);

        when(jdbcTemplate.queryForObject(anyString(), any(Class.class), anyLong())).thenReturn(1);

        assertThatThrownBy(() -> service.updateGLAccount(1L, command)).isInstanceOf(GLAccountDisableException.class);
    }

    @Test
    void deleteGLAccount_shouldThrowWhenHeaderAccountHasChildren() {
        GLAccount glAccount = mock(GLAccount.class);
        when(glAccount.isHeaderAccount()).thenReturn(true);
        ArrayList<GLAccount> children = new ArrayList<>();
        children.add(mock(GLAccount.class));
        when(glAccount.getChildren()).thenReturn(children);
        when(glAccountRepository.findById(1L)).thenReturn(Optional.of(glAccount));

        assertThatThrownBy(() -> service.deleteGLAccount(1L)).isInstanceOf(GLAccountInvalidDeleteException.class);
    }

    @Test
    void deleteGLAccount_shouldThrowWhenJournalEntriesExist() {
        GLAccount glAccount = mock(GLAccount.class);
        when(glAccount.isHeaderAccount()).thenReturn(false);
        when(glAccountRepository.findById(1L)).thenReturn(Optional.of(glAccount));
        when(glJournalEntryRepository.exists(any())).thenReturn(true);

        assertThatThrownBy(() -> service.deleteGLAccount(1L)).isInstanceOf(GLAccountInvalidDeleteException.class);
    }

    @Test
    void deleteGLAccount_shouldThrowWhenProductMappingExists() {
        GLAccount glAccount = mock(GLAccount.class);
        when(glAccount.isHeaderAccount()).thenReturn(false);
        when(glAccountRepository.findById(1L)).thenReturn(Optional.of(glAccount));
        when(glJournalEntryRepository.exists(any())).thenReturn(false);
        when(productToGLAccountMappingRepository.exists(any())).thenReturn(true);

        assertThatThrownBy(() -> service.deleteGLAccount(1L)).isInstanceOf(GLAccountInvalidDeleteException.class);
    }

    @Test
    void deleteGLAccount_shouldSucceedWithValidDelete() {
        GLAccount glAccount = mock(GLAccount.class);
        when(glAccount.getId()).thenReturn(1L);
        when(glAccount.isHeaderAccount()).thenReturn(false);
        when(glAccountRepository.findById(1L)).thenReturn(Optional.of(glAccount));
        when(glJournalEntryRepository.exists(any())).thenReturn(false);
        when(productToGLAccountMappingRepository.exists(any())).thenReturn(false);

        CommandProcessingResult result = service.deleteGLAccount(1L);
        assertThat(result).isNotNull();
        verify(glAccountRepository).delete(glAccount);
    }
}
