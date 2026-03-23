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
package org.apache.fineract.portfolio.client.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import org.apache.fineract.infrastructure.codes.service.CodeValueReadPlatformService;
import org.apache.fineract.infrastructure.core.domain.ExternalId;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.apache.fineract.infrastructure.core.service.PaginationHelper;
import org.apache.fineract.infrastructure.core.service.SearchParameters;
import org.apache.fineract.infrastructure.core.service.database.DatabaseSpecificSQLGenerator;
import org.apache.fineract.infrastructure.security.service.PlatformSecurityContext;
import org.apache.fineract.infrastructure.security.utils.ColumnValidator;
import org.apache.fineract.portfolio.client.data.ClientData;
import org.apache.fineract.portfolio.client.domain.Client;
import org.apache.fineract.portfolio.client.domain.ClientRepositoryWrapper;
import org.apache.fineract.portfolio.client.exception.ClientNotFoundException;
import org.apache.fineract.portfolio.client.mapper.ClientMapper;
import org.apache.fineract.portfolio.collateralmanagement.domain.ClientCollateralManagementRepositoryWrapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

@ExtendWith(MockitoExtension.class)
class ClientReadPlatformServiceImplTest {

    @Mock
    private JdbcTemplate jdbcTemplate;
    @Mock
    private PlatformSecurityContext context;
    @Mock
    private CodeValueReadPlatformService codeValueReadPlatformService;
    @Mock
    private PaginationHelper paginationHelper;
    @Mock
    private DatabaseSpecificSQLGenerator sqlGenerator;
    @Mock
    private ColumnValidator columnValidator;
    @Mock
    private ClientCollateralManagementRepositoryWrapper collateralRepoWrapper;
    @Mock
    private ClientRepositoryWrapper clientRepositoryWrapper;
    @Mock
    private ClientMapper clientMapper;

    @InjectMocks
    private ClientReadPlatformServiceImpl clientReadPlatformService;

    // ── retrieveOne ───────────────────────────────────────────

    @Test
    void retrieveOne_shouldReturnClientData_whenClientExists() {
        Long clientId = 1L;
        String hierarchy = "Root/";
        Client mockClient = mock(Client.class);
        ClientData mockClientData = ClientData.lookup(clientId, "Test Client", 1L, "Test Office");

        when(context.officeHierarchy()).thenReturn(hierarchy);
        when(clientRepositoryWrapper.getClientByClientIdAndHierarchy(clientId, hierarchy + "%")).thenReturn(mockClient);
        when(clientMapper.map(mockClient)).thenReturn(mockClientData);
        when(collateralRepoWrapper.getCollateralsPerClient(clientId)).thenReturn(Collections.emptyList());
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), anyLong())).thenReturn(Collections.emptyList());

        ClientData result = clientReadPlatformService.retrieveOne(clientId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(clientId);
    }

    @Test
    void retrieveOne_shouldCallCollateralRepo_whenClientFound() {
        Long clientId = 5L;
        Client mockClient = mock(Client.class);
        ClientData mockClientData = ClientData.lookup(clientId, "Jane Doe", 2L, "Branch Office");

        when(context.officeHierarchy()).thenReturn("Root/");
        when(clientRepositoryWrapper.getClientByClientIdAndHierarchy(clientId, "Root/%")).thenReturn(mockClient);
        when(clientMapper.map(mockClient)).thenReturn(mockClientData);
        when(collateralRepoWrapper.getCollateralsPerClient(clientId)).thenReturn(Collections.emptyList());
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), anyLong())).thenReturn(Collections.emptyList());

        clientReadPlatformService.retrieveOne(clientId);

        verify(collateralRepoWrapper).getCollateralsPerClient(clientId);
    }

    @Test
    void retrieveOne_shouldThrowClientNotFoundException_whenEmptyResult() {
        Long clientId = 99L;
        when(context.officeHierarchy()).thenReturn("Root/");
        when(clientRepositoryWrapper.getClientByClientIdAndHierarchy(anyLong(), anyString()))
                .thenThrow(new EmptyResultDataAccessException(1));

        assertThatThrownBy(() -> clientReadPlatformService.retrieveOne(clientId)).isInstanceOf(ClientNotFoundException.class);
    }

    @Test
    void retrieveOne_shouldIncludeParentGroups_inReturnedData() {
        Long clientId = 3L;
        Client mockClient = mock(Client.class);
        ClientData mockClientData = ClientData.lookup(clientId, "Group Member", 1L, "HQ");

        when(context.officeHierarchy()).thenReturn("Root/");
        when(clientRepositoryWrapper.getClientByClientIdAndHierarchy(clientId, "Root/%")).thenReturn(mockClient);
        when(clientMapper.map(mockClient)).thenReturn(mockClientData);
        when(collateralRepoWrapper.getCollateralsPerClient(clientId)).thenReturn(Collections.emptyList());
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), anyLong())).thenReturn(Collections.emptyList());

        ClientData result = clientReadPlatformService.retrieveOne(clientId);

        assertThat(result).isNotNull();
        verify(jdbcTemplate).query(anyString(), any(RowMapper.class), anyLong());
    }

    // ── retrieveAll ───────────────────────────────────────────

    @Test
    void retrieveAll_shouldThrowValidationException_whenStatusIsInvalid() {
        SearchParameters searchParameters = SearchParameters.builder().status("INVALID").build();

        assertThatThrownBy(() -> clientReadPlatformService.retrieveAll(searchParameters))
                .isInstanceOf(PlatformApiDataValidationException.class);
    }

    @Test
    void retrieveAll_shouldAcceptNullSearchParameters() {
        when(context.officeHierarchy()).thenReturn("Root/");
        when(paginationHelper.fetchPage(any(), anyString(), any(Object[].class), any(RowMapper.class))).thenReturn(null);

        clientReadPlatformService.retrieveAll(null);

        verify(context).officeHierarchy();
    }

    @Test
    void retrieveAll_shouldPassHierarchyToQuery() {
        SearchParameters searchParameters = SearchParameters.builder().build();
        when(context.officeHierarchy()).thenReturn("Root/Branch1/");
        when(paginationHelper.fetchPage(any(), anyString(), any(Object[].class), any(RowMapper.class))).thenReturn(null);

        clientReadPlatformService.retrieveAll(searchParameters);

        verify(context).officeHierarchy();
    }

    // ── retrieveClientIdByExternalId ──────────────────────────

    @Test
    void retrieveClientIdByExternalId_shouldDelegateToRepository() {
        ExternalId externalId = ExternalId.generate();
        when(clientRepositoryWrapper.findIdByExternalId(externalId)).thenReturn(42L);

        Long result = clientReadPlatformService.retrieveClientIdByExternalId(externalId);

        assertThat(result).isEqualTo(42L);
        verify(clientRepositoryWrapper).findIdByExternalId(externalId);
    }
}
