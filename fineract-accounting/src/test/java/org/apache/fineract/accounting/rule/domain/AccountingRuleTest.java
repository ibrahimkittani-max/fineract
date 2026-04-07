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
package org.apache.fineract.accounting.rule.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.fineract.accounting.glaccount.domain.GLAccount;
import org.apache.fineract.accounting.journalentry.domain.JournalEntryType;
import org.apache.fineract.infrastructure.codes.domain.CodeValue;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.organisation.office.domain.Office;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountingRuleTest {

    @Mock
    private Office office;

    @Mock
    private GLAccount debitAccount;

    @Mock
    private GLAccount creditAccount;

    @Mock
    private JsonCommand jsonCommand;

    @Mock
    private CodeValue codeValue;

    @Test
    void fromJson_shouldCreateAccountingRuleWithCorrectFields() {
        when(jsonCommand.stringValueOfParameterNamed("name")).thenReturn("Test Rule");
        when(jsonCommand.stringValueOfParameterNamed("description")).thenReturn("Test Description");

        AccountingRule rule = AccountingRule.fromJson(office, debitAccount, creditAccount, jsonCommand, true, false);

        assertThat(rule.getName()).isEqualTo("Test Rule");
        assertThat(rule.getDescription()).isEqualTo("Test Description");
        assertThat(rule.getOffice()).isEqualTo(office);
        assertThat(rule.getAccountToDebit()).isEqualTo(debitAccount);
        assertThat(rule.getAccountToCredit()).isEqualTo(creditAccount);
        assertThat(rule.isAllowMultipleCreditEntries()).isTrue();
        assertThat(rule.isAllowMultipleDebitEntries()).isFalse();
        assertThat(rule.getSystemDefined()).isFalse();
    }

    @Test
    void fromJson_shouldTrimDescription() {
        when(jsonCommand.stringValueOfParameterNamed("name")).thenReturn("Rule");
        when(jsonCommand.stringValueOfParameterNamed("description")).thenReturn("  trimmed  ");

        AccountingRule rule = AccountingRule.fromJson(office, debitAccount, creditAccount, jsonCommand, false, false);

        assertThat(rule.getDescription()).isEqualTo("trimmed");
    }

    @Test
    void update_shouldDetectNameChange() {
        when(jsonCommand.stringValueOfParameterNamed("name")).thenReturn("Old Name");
        when(jsonCommand.stringValueOfParameterNamed("description")).thenReturn(null);
        AccountingRule rule = AccountingRule.fromJson(office, debitAccount, creditAccount, jsonCommand, false, false);

        when(office.getId()).thenReturn(1L);
        when(debitAccount.getId()).thenReturn(2L);
        when(creditAccount.getId()).thenReturn(3L);
        when(jsonCommand.isChangeInLongParameterNamed("officeId", 1L)).thenReturn(false);
        when(jsonCommand.isChangeInLongParameterNamed("accountToDebit", 2L)).thenReturn(false);
        when(jsonCommand.isChangeInLongParameterNamed("accountToCredit", 3L)).thenReturn(false);
        when(jsonCommand.isChangeInStringParameterNamed("name", "Old Name")).thenReturn(true);
        when(jsonCommand.stringValueOfParameterNamed("name")).thenReturn("New Name");
        when(jsonCommand.isChangeInStringParameterNamed("description", null)).thenReturn(false);
        when(jsonCommand.isChangeInBooleanParameterNamed("systemDefined", false)).thenReturn(false);
        when(jsonCommand.isChangeInBooleanParameterNamed("allowMultipleCreditEntries", false)).thenReturn(false);
        when(jsonCommand.isChangeInBooleanParameterNamed("allowMultipleDebitEntries", false)).thenReturn(false);

        Map<String, Object> changes = rule.update(jsonCommand);

        assertThat(changes).containsEntry("name", "New Name");
        assertThat(rule.getName()).isEqualTo("New Name");
    }

    @Test
    void update_shouldReturnEmptyMapWhenNoChanges() {
        when(jsonCommand.stringValueOfParameterNamed("name")).thenReturn("Same");
        when(jsonCommand.stringValueOfParameterNamed("description")).thenReturn(null);
        AccountingRule rule = AccountingRule.fromJson(office, debitAccount, creditAccount, jsonCommand, false, false);

        when(office.getId()).thenReturn(1L);
        when(debitAccount.getId()).thenReturn(2L);
        when(creditAccount.getId()).thenReturn(3L);
        when(jsonCommand.isChangeInLongParameterNamed("officeId", 1L)).thenReturn(false);
        when(jsonCommand.isChangeInLongParameterNamed("accountToDebit", 2L)).thenReturn(false);
        when(jsonCommand.isChangeInLongParameterNamed("accountToCredit", 3L)).thenReturn(false);
        when(jsonCommand.isChangeInStringParameterNamed("name", "Same")).thenReturn(false);
        when(jsonCommand.isChangeInStringParameterNamed("description", null)).thenReturn(false);
        when(jsonCommand.isChangeInBooleanParameterNamed("systemDefined", false)).thenReturn(false);
        when(jsonCommand.isChangeInBooleanParameterNamed("allowMultipleCreditEntries", false)).thenReturn(false);
        when(jsonCommand.isChangeInBooleanParameterNamed("allowMultipleDebitEntries", false)).thenReturn(false);

        Map<String, Object> changes = rule.update(jsonCommand);

        assertThat(changes).isEmpty();
    }

    @Test
    void updateAccountingRuleForTags_shouldAddTagsAndSetRule() {
        AccountingRule rule = new AccountingRule();
        rule.setSystemDefined(false);
        AccountingTagRule tagRule = AccountingTagRule.create(codeValue, JournalEntryType.DEBIT.getValue());

        List<AccountingTagRule> tags = new ArrayList<>();
        tags.add(tagRule);

        rule.updateAccountingRuleForTags(tags);

        assertThat(rule.getAccountingTagRules()).hasSize(1);
        assertThat(rule.getAccountingTagRules().get(0).getAccountingRule()).isEqualTo(rule);
    }

    @Test
    void updateTags_shouldRetainOnlyCreditTagsWhenCreditType() {
        AccountingRule rule = new AccountingRule();
        rule.setSystemDefined(false);
        AccountingTagRule creditTag = AccountingTagRule.create(codeValue, JournalEntryType.CREDIT.getValue());
        creditTag.setAccountingRule(rule);
        AccountingTagRule debitTag = AccountingTagRule.create(codeValue, JournalEntryType.DEBIT.getValue());
        debitTag.setAccountingRule(rule);
        rule.getAccountingTagRules().add(creditTag);
        rule.getAccountingTagRules().add(debitTag);

        rule.updateTags(JournalEntryType.CREDIT);

        assertThat(rule.getAccountingTagRules()).hasSize(1);
        assertThat(rule.getAccountingTagRules().get(0).getAccountType()).isEqualTo(JournalEntryType.CREDIT.getValue());
    }

    @Test
    void updateTags_shouldRetainOnlyDebitTagsWhenDebitType() {
        AccountingRule rule = new AccountingRule();
        rule.setSystemDefined(false);
        AccountingTagRule creditTag = AccountingTagRule.create(codeValue, JournalEntryType.CREDIT.getValue());
        creditTag.setAccountingRule(rule);
        AccountingTagRule debitTag = AccountingTagRule.create(codeValue, JournalEntryType.DEBIT.getValue());
        debitTag.setAccountingRule(rule);
        rule.getAccountingTagRules().add(creditTag);
        rule.getAccountingTagRules().add(debitTag);

        rule.updateTags(JournalEntryType.DEBIT);

        assertThat(rule.getAccountingTagRules()).hasSize(1);
        assertThat(rule.getAccountingTagRules().get(0).getAccountType()).isEqualTo(JournalEntryType.DEBIT.getValue());
    }

    @Test
    void getAccountingTagRulesByType_shouldReturnOnlyMatchingType() {
        AccountingRule rule = new AccountingRule();
        rule.setSystemDefined(false);
        AccountingTagRule creditTag = AccountingTagRule.create(codeValue, JournalEntryType.CREDIT.getValue());
        AccountingTagRule debitTag = AccountingTagRule.create(codeValue, JournalEntryType.DEBIT.getValue());
        rule.getAccountingTagRules().add(creditTag);
        rule.getAccountingTagRules().add(debitTag);

        Set<AccountingTagRule> creditTags = rule.getAccountingTagRulesByType(JournalEntryType.CREDIT);

        assertThat(creditTags).hasSize(1);
    }

    @Test
    void removeOldTags_shouldRemoveSpecifiedTags() {
        AccountingRule rule = new AccountingRule();
        rule.setSystemDefined(false);
        AccountingTagRule tag1 = AccountingTagRule.create(codeValue, JournalEntryType.CREDIT.getValue());
        AccountingTagRule tag2 = AccountingTagRule.create(codeValue, JournalEntryType.DEBIT.getValue());
        rule.getAccountingTagRules().add(tag1);
        rule.getAccountingTagRules().add(tag2);

        rule.removeOldTags(List.of(tag1));

        assertThat(rule.getAccountingTagRules()).hasSize(1);
        assertThat(rule.getAccountingTagRules().get(0)).isEqualTo(tag2);
    }
}
