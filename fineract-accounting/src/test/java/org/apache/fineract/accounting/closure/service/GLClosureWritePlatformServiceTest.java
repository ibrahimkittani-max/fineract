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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Optional;
import org.apache.fineract.accounting.closure.command.GLClosureCommand;
import org.apache.fineract.accounting.closure.domain.GLClosure;
import org.apache.fineract.accounting.closure.domain.GLClosureRepository;
import org.apache.fineract.accounting.closure.exception.GLClosureDuplicateException;
import org.apache.fineract.accounting.closure.exception.GLClosureInvalidException;
import org.apache.fineract.accounting.closure.exception.GLClosureNotFoundException;
import org.apache.fineract.accounting.closure.serialization.GLClosureCommandFromApiJsonDeserializer;
import org.apache.fineract.infrastructure.businessdate.domain.BusinessDateType;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.infrastructure.core.data.CommandProcessingResult;
import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenant;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.apache.fineract.organisation.office.domain.Office;
import org.apache.fineract.organisation.office.domain.OfficeRepositoryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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

    @Mock
    private JsonCommand jsonCommand;

    @Mock
    private Office office;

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
    void createGLClosure_shouldSucceedWithValidInput() {
        LocalDate closingDate = LocalDate.now().minusDays(1);
        GLClosureCommand closureCommand = new GLClosureCommand(null, 1L, closingDate, "test");

        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(closureCommand);
        when(jsonCommand.json()).thenReturn("{}");
        when(jsonCommand.longValueOfParameterNamed("officeId")).thenReturn(1L);
        when(jsonCommand.localDateValueOfParameterNamed("closingDate")).thenReturn(closingDate);
        when(officeRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(office);
        when(glClosureRepository.getLatestGLClosureByBranch(1L)).thenReturn(null);
        when(jsonCommand.stringValueOfParameterNamed("comments")).thenReturn("test");
        when(glClosureRepository.saveAndFlush(any(GLClosure.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CommandProcessingResult result = service.createGLClosure(jsonCommand);

        assertThat(result).isNotNull();
        verify(glClosureRepository).saveAndFlush(any(GLClosure.class));
    }

    @Test
    void createGLClosure_shouldThrowWhenClosingDateIsInFuture() {
        LocalDate futureDate = LocalDate.now().plusDays(10);
        GLClosureCommand closureCommand = new GLClosureCommand(null, 1L, futureDate, "test");

        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(closureCommand);
        when(jsonCommand.json()).thenReturn("{}");
        when(jsonCommand.longValueOfParameterNamed("officeId")).thenReturn(1L);
        when(jsonCommand.localDateValueOfParameterNamed("closingDate")).thenReturn(futureDate);
        when(officeRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(office);

        assertThatThrownBy(() -> service.createGLClosure(jsonCommand)).isInstanceOf(GLClosureInvalidException.class);
    }

    @Test
    void createGLClosure_shouldThrowOnDuplicateConstraint() {
        LocalDate closingDate = LocalDate.now().minusDays(1);
        GLClosureCommand closureCommand = new GLClosureCommand(null, 1L, closingDate, "test");

        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(closureCommand);
        when(jsonCommand.json()).thenReturn("{}");
        when(jsonCommand.longValueOfParameterNamed("officeId")).thenReturn(1L);
        when(jsonCommand.localDateValueOfParameterNamed("closingDate")).thenReturn(closingDate);
        when(officeRepositoryWrapper.findOneWithNotFoundDetection(1L)).thenReturn(office);
        when(glClosureRepository.getLatestGLClosureByBranch(1L)).thenReturn(null);
        when(jsonCommand.stringValueOfParameterNamed("comments")).thenReturn("test");
        when(glClosureRepository.saveAndFlush(any(GLClosure.class)))
                .thenThrow(new DataIntegrityViolationException("office_id_closing_date"));

        assertThatThrownBy(() -> service.createGLClosure(jsonCommand)).isInstanceOf(GLClosureDuplicateException.class);
    }

    @Test
    void updateGLClosure_shouldThrowWhenClosureNotFound() {
        GLClosureCommand closureCommand = new GLClosureCommand(1L, null, null, "updated");

        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(closureCommand);
        when(jsonCommand.json()).thenReturn("{}");
        when(glClosureRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateGLClosure(999L, jsonCommand)).isInstanceOf(GLClosureNotFoundException.class);
    }

    @Test
    void updateGLClosure_shouldSucceedWithValidInput() {
        GLClosureCommand closureCommand = new GLClosureCommand(1L, null, null, "updated");
        GLClosure existingClosure = new GLClosure(office, LocalDate.now().minusDays(1), "old");

        when(fromApiJsonDeserializer.commandFromApiJson(anyString())).thenReturn(closureCommand);
        when(jsonCommand.json()).thenReturn("{}");
        when(glClosureRepository.findById(1L)).thenReturn(Optional.of(existingClosure));
        when(jsonCommand.isChangeInStringParameterNamed("comments", "old")).thenReturn(true);
        when(jsonCommand.stringValueOfParameterNamed("comments")).thenReturn("updated");

        CommandProcessingResult result = service.updateGLClosure(1L, jsonCommand);

        assertThat(result).isNotNull();
    }

    @Test
    void deleteGLClosure_shouldThrowWhenClosureNotFound() {
        when(glClosureRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteGLClosure(999L)).isInstanceOf(GLClosureNotFoundException.class);
    }

    @Test
    void deleteGLClosure_shouldSucceedWithValidClosure() {
        GLClosure existingClosure = new GLClosure(office, LocalDate.now().minusDays(5), "Test");

        when(glClosureRepository.findById(1L)).thenReturn(Optional.of(existingClosure));
        when(office.getId()).thenReturn(1L);
        when(glClosureRepository.getLatestGLClosureByBranch(1L)).thenReturn(existingClosure);

        CommandProcessingResult result = service.deleteGLClosure(1L);

        assertThat(result).isNotNull();
        verify(glClosureRepository).delete(existingClosure);
    }
}
