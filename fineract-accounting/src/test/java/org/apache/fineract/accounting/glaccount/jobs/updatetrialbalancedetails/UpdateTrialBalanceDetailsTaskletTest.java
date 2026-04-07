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
package org.apache.fineract.accounting.glaccount.jobs.updatetrialbalancedetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import javax.sql.DataSource;
import org.apache.fineract.accounting.glaccount.domain.TrialBalance;
import org.apache.fineract.accounting.glaccount.domain.TrialBalanceRepository;
import org.apache.fineract.accounting.glaccount.domain.TrialBalanceRepositoryWrapper;
import org.apache.fineract.accounting.journalentry.domain.JournalEntryRepository;
import org.apache.fineract.infrastructure.businessdate.domain.BusinessDateType;
import org.apache.fineract.infrastructure.core.domain.FineractPlatformTenant;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.apache.fineract.infrastructure.core.service.database.RoutingDataSourceService;
import org.apache.fineract.infrastructure.core.service.database.RoutingDataSourceServiceFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.repeat.RepeatStatus;

@ExtendWith(MockitoExtension.class)
class UpdateTrialBalanceDetailsTaskletTest {

    @Mock
    private RoutingDataSourceServiceFactory dataSourceServiceFactory;

    @Mock
    private TrialBalanceRepositoryWrapper trialBalanceRepositoryWrapper;

    @Mock
    private TrialBalanceRepository trialBalanceRepository;

    @Mock
    private JournalEntryRepository journalEntryRepository;

    @InjectMocks
    private UpdateTrialBalanceDetailsTasklet tasklet;

    @Mock
    private StepContribution stepContribution;

    @Mock
    private ChunkContext chunkContext;

    @Mock
    private RoutingDataSourceService routingDataSourceService;

    @Mock
    private DataSource dataSource;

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
    void execute_shouldReturnFinished() throws Exception {
        when(dataSourceServiceFactory.determineDataSourceService()).thenReturn(routingDataSourceService);
        when(routingDataSourceService.retrieveDataSource()).thenReturn(dataSource);
        when(trialBalanceRepository.findMaxCreatedDate()).thenReturn(null);
        when(journalEntryRepository.findTransactionDatesAfter(any(LocalDate.class))).thenReturn(Collections.emptyList());
        when(trialBalanceRepository.findDistinctOfficeIdsWithNullClosingBalance()).thenReturn(Collections.emptyList());

        RepeatStatus status = tasklet.execute(stepContribution, chunkContext);

        assertThat(status).isEqualTo(RepeatStatus.FINISHED);
    }

    @Test
    void execute_shouldProcessGapsWhenTransactionDatesExist() throws Exception {
        LocalDate pastDate = LocalDate.now().minusDays(5);
        List<LocalDate> gaps = List.of(pastDate);

        when(dataSourceServiceFactory.determineDataSourceService()).thenReturn(routingDataSourceService);
        when(routingDataSourceService.retrieveDataSource()).thenReturn(dataSource);
        when(trialBalanceRepository.findMaxCreatedDate()).thenReturn(null);
        when(journalEntryRepository.findTransactionDatesAfter(any(LocalDate.class))).thenReturn(gaps);
        List<Object[]> trialBalanceLines = new ArrayList<>();
        trialBalanceLines.add(new Object[] { 1L, 1L, BigDecimal.TEN, pastDate, pastDate, BigDecimal.TEN });
        when(journalEntryRepository.findTrialBalanceLinesForDate(pastDate)).thenReturn(trialBalanceLines);
        when(trialBalanceRepository.findDistinctOfficeIdsWithNullClosingBalance()).thenReturn(Collections.emptyList());

        RepeatStatus status = tasklet.execute(stepContribution, chunkContext);

        assertThat(status).isEqualTo(RepeatStatus.FINISHED);
        verify(trialBalanceRepositoryWrapper).save(any());
    }

    @Test
    void execute_shouldUpdateClosingBalancesForOfficesWithNullBalance() throws Exception {
        when(dataSourceServiceFactory.determineDataSourceService()).thenReturn(routingDataSourceService);
        when(routingDataSourceService.retrieveDataSource()).thenReturn(dataSource);
        when(trialBalanceRepository.findMaxCreatedDate()).thenReturn(LocalDate.now());
        when(journalEntryRepository.findTransactionDatesAfter(any(LocalDate.class))).thenReturn(Collections.emptyList());
        when(trialBalanceRepository.findDistinctOfficeIdsWithNullClosingBalance()).thenReturn(List.of(1L));
        when(trialBalanceRepository.findDistinctAccountIdsWithNullClosingBalanceByOfficeId(1L)).thenReturn(List.of(10L));

        List<BigDecimal> closingBalances = List.of(BigDecimal.valueOf(100));
        when(trialBalanceRepository.findLastClosingBalance(1L, 10L)).thenReturn(closingBalances);

        TrialBalance tb = new TrialBalance();
        tb.setAmount(BigDecimal.valueOf(50));
        List<TrialBalance> tbRows = new ArrayList<>();
        tbRows.add(tb);
        when(trialBalanceRepositoryWrapper.findNewByOfficeAndAccount(1L, 10L)).thenReturn(tbRows);

        RepeatStatus status = tasklet.execute(stepContribution, chunkContext);

        assertThat(status).isEqualTo(RepeatStatus.FINISHED);
        assertThat(tb.getClosingBalance()).isEqualByComparingTo(BigDecimal.valueOf(150));
    }

    @Test
    void execute_shouldUseZeroWhenNoPreviousClosingBalance() throws Exception {
        when(dataSourceServiceFactory.determineDataSourceService()).thenReturn(routingDataSourceService);
        when(routingDataSourceService.retrieveDataSource()).thenReturn(dataSource);
        when(trialBalanceRepository.findMaxCreatedDate()).thenReturn(LocalDate.now());
        when(journalEntryRepository.findTransactionDatesAfter(any(LocalDate.class))).thenReturn(Collections.emptyList());
        when(trialBalanceRepository.findDistinctOfficeIdsWithNullClosingBalance()).thenReturn(List.of(1L));
        when(trialBalanceRepository.findDistinctAccountIdsWithNullClosingBalanceByOfficeId(1L)).thenReturn(List.of(10L));
        when(trialBalanceRepository.findLastClosingBalance(1L, 10L)).thenReturn(Collections.emptyList());

        TrialBalance tb1 = new TrialBalance();
        tb1.setAmount(BigDecimal.valueOf(30));
        TrialBalance tb2 = new TrialBalance();
        tb2.setAmount(BigDecimal.valueOf(20));
        List<TrialBalance> tbRows = new ArrayList<>();
        tbRows.add(tb1);
        tbRows.add(tb2);
        when(trialBalanceRepositoryWrapper.findNewByOfficeAndAccount(1L, 10L)).thenReturn(tbRows);

        RepeatStatus status = tasklet.execute(stepContribution, chunkContext);

        assertThat(status).isEqualTo(RepeatStatus.FINISHED);
        assertThat(tb1.getClosingBalance()).isEqualByComparingTo(BigDecimal.valueOf(30));
        assertThat(tb2.getClosingBalance()).isEqualByComparingTo(BigDecimal.valueOf(50));
    }
}
