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
import static org.mockito.Mockito.mock;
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
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountingRuleTest {

    @Test
    void fromJson_shouldSetFieldsCorrectly() {
        Office office = mock(Office.class);
        GLAccount debitAccount = mock(GLAccount.class);
        GLAccount creditAccount = mock(GLAccount.class);
        JsonCommand command = mock(JsonCommand.class);
        when(command.stringValueOfParameterNamed("name")).thenReturn("Test Rule");
        when(command.stringValueOfParameterNamed("description")).thenReturn("Test Description");

        AccountingRule rule = AccountingRule.fromJson(office, debitAccount, creditAccount, command, true, false);

        assertThat(rule.getName()).isEqualTo("Test Rule");
        assertThat(rule.getDescription()).isEqualTo("Test Description");
        assertThat(rule.getSystemDefined()).isFalse();
        assertThat(rule.getOffice()).isEqualTo(office);
        assertThat(rule.getAccountToDebit()).isEqualTo(debitAccount);
        assertThat(rule.getAccountToCredit()).isEqualTo(creditAccount);
        assertThat(rule.isAllowMultipleCreditEntries()).isTrue();
        assertThat(rule.isAllowMultipleDebitEntries()).isFalse();
    }

    @Test
    void update_shouldReturnChangesWhenNameChanged() {
        JsonCommand command = mock(JsonCommand.class);
        when(command.isChangeInStringParameterNamed("name", "Old Name")).thenReturn(true);
        when(command.stringValueOfParameterNamed("name")).thenReturn("New Name");
        when(command.isChangeInStringParameterNamed("description", null)).thenReturn(false);
        when(command.isChangeInBooleanParameterNamed("systemDefined", false)).thenReturn(false);
        when(command.isChangeInBooleanParameterNamed("allowMultipleCreditEntries", false)).thenReturn(false);
        when(command.isChangeInBooleanParameterNamed("allowMultipleDebitEntries", false)).thenReturn(false);
        when(command.isChangeInLongParameterNamed("officeId", 0L)).thenReturn(false);
        when(command.isChangeInLongParameterNamed("accountToDebitId", 0L)).thenReturn(false);
        when(command.isChangeInLongParameterNamed("accountToCreditId", 0L)).thenReturn(false);

        AccountingRule rule = new AccountingRule();
        rule.setName("Old Name");
        rule.setSystemDefined(false);
        rule.setAllowMultipleCreditEntries(false);
        rule.setAllowMultipleDebitEntries(false);

        Map<String, Object> changes = rule.update(command);

        assertThat(changes).containsEntry("name", "New Name");
        assertThat(rule.getName()).isEqualTo("New Name");
    }

    @Test
    void updateAccountingRuleForTags_shouldAddTagsAndSetRuleReference() {
        AccountingRule rule = new AccountingRule();

        CodeValue tagId = mock(CodeValue.class);
        AccountingTagRule tagRule = AccountingTagRule.create(tagId, JournalEntryType.CREDIT.getValue());

        List<AccountingTagRule> tags = new ArrayList<>();
        tags.add(tagRule);

        rule.updateAccountingRuleForTags(tags);

        assertThat(rule.getAccountingTagRules()).hasSize(1);
        assertThat(rule.getAccountingTagRules().get(0).getAccountingRule()).isEqualTo(rule);
    }

    @Test
    void getAccountingTagRulesByType_shouldReturnOnlyCreditTypeTags() {
        AccountingRule rule = new AccountingRule();

        CodeValue tagId1 = mock(CodeValue.class);
        CodeValue tagId2 = mock(CodeValue.class);
        AccountingTagRule creditTag = AccountingTagRule.create(tagId1, JournalEntryType.CREDIT.getValue());
        creditTag.setAccountingRule(rule);
        AccountingTagRule debitTag = AccountingTagRule.create(tagId2, JournalEntryType.DEBIT.getValue());
        debitTag.setAccountingRule(rule);

        rule.getAccountingTagRules().add(creditTag);
        rule.getAccountingTagRules().add(debitTag);

        Set<AccountingTagRule> creditTags = rule.getAccountingTagRulesByType(JournalEntryType.CREDIT);

        assertThat(creditTags).hasSize(1);
        assertThat(creditTags.iterator().next().getAccountType()).isEqualTo(JournalEntryType.CREDIT.getValue());
    }

    @Test
    void updateTags_shouldRetainOnlyCreditTags() {
        AccountingRule rule = new AccountingRule();

        CodeValue tagId1 = mock(CodeValue.class);
        CodeValue tagId2 = mock(CodeValue.class);
        AccountingTagRule creditTag = AccountingTagRule.create(tagId1, JournalEntryType.CREDIT.getValue());
        creditTag.setAccountingRule(rule);
        AccountingTagRule debitTag = AccountingTagRule.create(tagId2, JournalEntryType.DEBIT.getValue());
        debitTag.setAccountingRule(rule);

        rule.getAccountingTagRules().add(creditTag);
        rule.getAccountingTagRules().add(debitTag);

        rule.updateTags(JournalEntryType.CREDIT);

        assertThat(rule.getAccountingTagRules()).hasSize(1);
        assertThat(rule.getAccountingTagRules().get(0).getAccountType()).isEqualTo(JournalEntryType.CREDIT.getValue());
    }

    @Test
    void updateTags_shouldRetainOnlyDebitTags() {
        AccountingRule rule = new AccountingRule();

        CodeValue tagId1 = mock(CodeValue.class);
        CodeValue tagId2 = mock(CodeValue.class);
        AccountingTagRule creditTag = AccountingTagRule.create(tagId1, JournalEntryType.CREDIT.getValue());
        creditTag.setAccountingRule(rule);
        AccountingTagRule debitTag = AccountingTagRule.create(tagId2, JournalEntryType.DEBIT.getValue());
        debitTag.setAccountingRule(rule);

        rule.getAccountingTagRules().add(creditTag);
        rule.getAccountingTagRules().add(debitTag);

        rule.updateTags(JournalEntryType.DEBIT);

        assertThat(rule.getAccountingTagRules()).hasSize(1);
        assertThat(rule.getAccountingTagRules().get(0).getAccountType()).isEqualTo(JournalEntryType.DEBIT.getValue());
    }

    @Test
    void removeOldTags_shouldRemoveSpecifiedTags() {
        AccountingRule rule = new AccountingRule();

        CodeValue tagId1 = mock(CodeValue.class);
        CodeValue tagId2 = mock(CodeValue.class);
        AccountingTagRule tag1 = AccountingTagRule.create(tagId1, JournalEntryType.CREDIT.getValue());
        AccountingTagRule tag2 = AccountingTagRule.create(tagId2, JournalEntryType.DEBIT.getValue());

        rule.getAccountingTagRules().add(tag1);
        rule.getAccountingTagRules().add(tag2);

        List<AccountingTagRule> tagsToRemove = new ArrayList<>();
        tagsToRemove.add(tag1);

        rule.removeOldTags(tagsToRemove);

        assertThat(rule.getAccountingTagRules()).hasSize(1);
        assertThat(rule.getAccountingTagRules().get(0)).isEqualTo(tag2);
    }
}
