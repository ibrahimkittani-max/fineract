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
package org.apache.fineract.accounting.closure.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import org.apache.fineract.accounting.closure.command.GLClosureCommand;
import org.apache.fineract.accounting.closure.domain.GLClosure;
import org.apache.fineract.accounting.closure.domain.GLClosureRepository;
import org.apache.fineract.accounting.closure.exception.GLClosureDuplicateException;
import org.apache.fineract.accounting.closure.exception.GLClosureInvalidDeleteException;
import org.apache.fineract.accounting.closure.exception.GLClosureInvalidException;
import org.apache.fineract.accounting.closure.exception.GLClosureNotFoundException;
import org.apache.fineract.accounting.closure.serialization.GLClosureCommandFromApiJsonDeserializer;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.infrastructure.core.data.CommandProcessingResult;
import org.apache.fineract.organisation.office.domain.Office;
import org.apache.fineract.organisation.office.domain.OfficeRepositoryWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class GLClosureWritePlatformServiceTest {

    @Mock
    private GLClosureRepository glClosureRepository;

    @Mock
    private OfficeRepositoryWrapper officeRepositoryWrapper;

    @Mock
    private GLClosureCommandFromApiJsonDeserializer fromApiJsonDeserializer;

    @InjectMocks
    private GLClosureWritePlatformServiceJpaRepositoryImpl service;

    @Test
    void createGLClosure_shouldSucceedWithValidInputs() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.commandId()).thenReturn(1L);
        when(command.longValueOfParameterNamed("officeId")).thenReturn(1L);
        LocalDate pastDate = LocalDate.now().minusDays(1);
        when(command.localDateValueOfParameterNamed("closingDate")).thenReturn(pastDate);
        when(command.stringValueOfParameterNamed("comments")).thenReturn("Test closure");

        GLClosureCommand closureCommand = new GLClosureCommand(null, 1L, pastDate, "Test closure");
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(closureCommand);

        Office office = mock(Office.class);
        when(officeRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(office);
        when(glClosureRepository.getLatestGLClosureByBranch(1L)).thenReturn(null);

        GLClosure savedClosure = mock(GLClosure.class);
        when(savedClosure.getId()).thenReturn(10L);
        when(glClosureRepository.saveAndFlush(any(GLClosure.class))).thenReturn(savedClosure);

        CommandProcessingResult result = service.createGLClosure(command);
        assertThat(result).isNotNull();
        verify(glClosureRepository).saveAndFlush(any(GLClosure.class));
    }

    @Test
    void createGLClosure_shouldThrowWhenDateIsInFuture() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        LocalDate futureDate = LocalDate.now().plusDays(10);
        when(command.longValueOfParameterNamed("officeId")).thenReturn(1L);
        when(command.localDateValueOfParameterNamed("closingDate")).thenReturn(futureDate);

        GLClosureCommand closureCommand = new GLClosureCommand(null, 1L, futureDate, "Test");
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(closureCommand);

        Office office = mock(Office.class);
        when(officeRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(office);

        assertThatThrownBy(() -> service.createGLClosure(command)).isInstanceOf(GLClosureInvalidException.class);
    }

    @Test
    void createGLClosure_shouldThrowWhenDateIsBeforeExistingClosure() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        LocalDate closureDate = LocalDate.now().minusDays(10);
        when(command.longValueOfParameterNamed("officeId")).thenReturn(1L);
        when(command.localDateValueOfParameterNamed("closingDate")).thenReturn(closureDate);

        GLClosureCommand closureCommand = new GLClosureCommand(null, 1L, closureDate, "Test");
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(closureCommand);

        Office office = mock(Office.class);
        when(officeRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(office);

        GLClosure existingClosure = mock(GLClosure.class);
        when(existingClosure.getClosingDate()).thenReturn(LocalDate.now().minusDays(1));
        when(glClosureRepository.getLatestGLClosureByBranch(1L)).thenReturn(existingClosure);

        assertThatThrownBy(() -> service.createGLClosure(command)).isInstanceOf(GLClosureInvalidException.class);
    }

    @Test
    void createGLClosure_shouldThrowGLClosureDuplicateExceptionOnDuplicateConstraint() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        LocalDate pastDate = LocalDate.now().minusDays(1);
        when(command.longValueOfParameterNamed("officeId")).thenReturn(1L);
        when(command.localDateValueOfParameterNamed("closingDate")).thenReturn(pastDate);
        when(command.stringValueOfParameterNamed("comments")).thenReturn("Test");

        GLClosureCommand closureCommand = new GLClosureCommand(null, 1L, pastDate, "Test");
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(closureCommand);

        Office office = mock(Office.class);
        when(officeRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(office);
        when(glClosureRepository.getLatestGLClosureByBranch(1L)).thenReturn(null);

        DataIntegrityViolationException dve = mock(DataIntegrityViolationException.class);
        Throwable cause = new RuntimeException("office_id_closing_date unique constraint violated");
        when(dve.getMostSpecificCause()).thenReturn(cause);
        when(glClosureRepository.saveAndFlush(any(GLClosure.class))).thenThrow(dve);

        assertThatThrownBy(() -> service.createGLClosure(command)).isInstanceOf(GLClosureDuplicateException.class);
    }

    @Test
    void updateGLClosure_shouldSucceedWithValidInputs() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");
        when(command.commandId()).thenReturn(1L);
        when(command.isChangeInStringParameterNamed(anyString(), any())).thenReturn(false);

        GLClosureCommand closureCommand = new GLClosureCommand(null, null, null, "Updated comments");
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(closureCommand);

        Office office = mock(Office.class);
        when(office.getId()).thenReturn(1L);

        GLClosure glClosure = mock(GLClosure.class);
        when(glClosure.getId()).thenReturn(1L);
        when(glClosure.getOffice()).thenReturn(office);
        when(glClosure.update(command)).thenReturn(java.util.Collections.emptyMap());
        when(glClosureRepository.findById(1L)).thenReturn(Optional.of(glClosure));

        CommandProcessingResult result = service.updateGLClosure(1L, command);
        assertThat(result).isNotNull();
    }

    @Test
    void updateGLClosure_shouldThrowWhenClosureNotFound() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.json()).thenReturn("{}");

        GLClosureCommand closureCommand = new GLClosureCommand(null, null, null, "Updated");
        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(closureCommand);

        when(glClosureRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateGLClosure(999L, command)).isInstanceOf(GLClosureNotFoundException.class);
    }

    @Test
    void deleteGLClosure_shouldSucceedWhenClosureIsLatest() {
        Office office = mock(Office.class);
        when(office.getId()).thenReturn(1L);

        GLClosure glClosure = mock(GLClosure.class);
        when(glClosure.getId()).thenReturn(1L);
        when(glClosure.getOffice()).thenReturn(office);
        LocalDate closingDate = LocalDate.now().minusDays(5);
        when(glClosure.getClosingDate()).thenReturn(closingDate);

        when(glClosureRepository.findById(1L)).thenReturn(Optional.of(glClosure));

        GLClosure latestClosure = mock(GLClosure.class);
        when(latestClosure.getClosingDate()).thenReturn(closingDate);
        when(glClosureRepository.getLatestGLClosureByBranch(1L)).thenReturn(latestClosure);

        CommandProcessingResult result = service.deleteGLClosure(1L);
        assertThat(result).isNotNull();
        verify(glClosureRepository).delete(glClosure);
    }

    @Test
    void deleteGLClosure_shouldThrowWhenNotLatestClosure() {
        Office office = mock(Office.class);
        when(office.getId()).thenReturn(1L);
        when(office.getName()).thenReturn("Head Office");

        GLClosure glClosure = mock(GLClosure.class);
        when(glClosure.getOffice()).thenReturn(office);
        LocalDate olderDate = LocalDate.now().minusDays(10);
        when(glClosure.getClosingDate()).thenReturn(olderDate);

        when(glClosureRepository.findById(1L)).thenReturn(Optional.of(glClosure));

        GLClosure latestClosure = mock(GLClosure.class);
        when(latestClosure.getClosingDate()).thenReturn(LocalDate.now().minusDays(1));
        when(latestClosure.getOffice()).thenReturn(office);
        when(glClosureRepository.getLatestGLClosureByBranch(1L)).thenReturn(latestClosure);

        assertThatThrownBy(() -> service.deleteGLClosure(1L)).isInstanceOf(GLClosureInvalidDeleteException.class);
    }

    @Test
    void deleteGLClosure_shouldThrowWhenClosureNotFound() {
        when(glClosureRepository.findById(anyLong())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.deleteGLClosure(999L)).isInstanceOf(GLClosureNotFoundException.class);
    }
}
