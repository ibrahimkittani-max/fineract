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
package org.apache.fineract.accounting.common;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountingValidationsTest {

    @Test
    void isCashBasedAccounting_shouldReturnTrueForCashBased() {
        assertThat(AccountingValidations.isCashBasedAccounting(AccountingRuleType.CASH_BASED.getValue())).isTrue();
    }

    @Test
    void isCashBasedAccounting_shouldReturnFalseForNone() {
        assertThat(AccountingValidations.isCashBasedAccounting(AccountingRuleType.NONE.getValue())).isFalse();
    }

    @Test
    void isCashBasedAccounting_shouldReturnFalseForAccrualPeriodic() {
        assertThat(AccountingValidations.isCashBasedAccounting(AccountingRuleType.ACCRUAL_PERIODIC.getValue())).isFalse();
    }

    @Test
    void isCashBasedAccounting_shouldReturnFalseForAccrualUpfront() {
        assertThat(AccountingValidations.isCashBasedAccounting(AccountingRuleType.ACCRUAL_UPFRONT.getValue())).isFalse();
    }

    @Test
    void isCashBasedAccounting_shouldReturnFalseForNull() {
        assertThat(AccountingValidations.isCashBasedAccounting(null)).isFalse();
    }

    @Test
    void isAccrualPeriodicBasedAccounting_shouldReturnTrueForAccrualPeriodic() {
        assertThat(AccountingValidations.isAccrualPeriodicBasedAccounting(AccountingRuleType.ACCRUAL_PERIODIC.getValue())).isTrue();
    }

    @Test
    void isAccrualPeriodicBasedAccounting_shouldReturnFalseForNone() {
        assertThat(AccountingValidations.isAccrualPeriodicBasedAccounting(AccountingRuleType.NONE.getValue())).isFalse();
    }

    @Test
    void isAccrualPeriodicBasedAccounting_shouldReturnFalseForCashBased() {
        assertThat(AccountingValidations.isAccrualPeriodicBasedAccounting(AccountingRuleType.CASH_BASED.getValue())).isFalse();
    }

    @Test
    void isAccrualPeriodicBasedAccounting_shouldReturnFalseForAccrualUpfront() {
        assertThat(AccountingValidations.isAccrualPeriodicBasedAccounting(AccountingRuleType.ACCRUAL_UPFRONT.getValue())).isFalse();
    }

    @Test
    void isAccrualPeriodicBasedAccounting_shouldReturnFalseForNull() {
        assertThat(AccountingValidations.isAccrualPeriodicBasedAccounting(null)).isFalse();
    }

    @Test
    void isUpfrontAccrualAccounting_shouldReturnTrueForAccrualUpfront() {
        assertThat(AccountingValidations.isUpfrontAccrualAccounting(AccountingRuleType.ACCRUAL_UPFRONT.getValue())).isTrue();
    }

    @Test
    void isUpfrontAccrualAccounting_shouldReturnFalseForNone() {
        assertThat(AccountingValidations.isUpfrontAccrualAccounting(AccountingRuleType.NONE.getValue())).isFalse();
    }

    @Test
    void isUpfrontAccrualAccounting_shouldReturnFalseForCashBased() {
        assertThat(AccountingValidations.isUpfrontAccrualAccounting(AccountingRuleType.CASH_BASED.getValue())).isFalse();
    }

    @Test
    void isUpfrontAccrualAccounting_shouldReturnFalseForAccrualPeriodic() {
        assertThat(AccountingValidations.isUpfrontAccrualAccounting(AccountingRuleType.ACCRUAL_PERIODIC.getValue())).isFalse();
    }

    @Test
    void isUpfrontAccrualAccounting_shouldReturnFalseForNull() {
        assertThat(AccountingValidations.isUpfrontAccrualAccounting(null)).isFalse();
    }

    @Test
    void isAccrualBasedAccounting_shouldReturnTrueForAccrualPeriodic() {
        assertThat(AccountingValidations.isAccrualBasedAccounting(AccountingRuleType.ACCRUAL_PERIODIC.getValue())).isTrue();
    }

    @Test
    void isAccrualBasedAccounting_shouldReturnTrueForAccrualUpfront() {
        assertThat(AccountingValidations.isAccrualBasedAccounting(AccountingRuleType.ACCRUAL_UPFRONT.getValue())).isTrue();
    }

    @Test
    void isAccrualBasedAccounting_shouldReturnFalseForNone() {
        assertThat(AccountingValidations.isAccrualBasedAccounting(AccountingRuleType.NONE.getValue())).isFalse();
    }

    @Test
    void isAccrualBasedAccounting_shouldReturnFalseForCashBased() {
        assertThat(AccountingValidations.isAccrualBasedAccounting(AccountingRuleType.CASH_BASED.getValue())).isFalse();
    }

    @Test
    void isAccrualBasedAccounting_shouldReturnFalseForNull() {
        assertThat(AccountingValidations.isAccrualBasedAccounting(null)).isFalse();
    }

    @Test
    void isCashOrAccrualBasedAccounting_shouldReturnTrueForCashBased() {
        assertThat(AccountingValidations.isCashOrAccrualBasedAccounting(AccountingRuleType.CASH_BASED.getValue())).isTrue();
    }

    @Test
    void isCashOrAccrualBasedAccounting_shouldReturnTrueForAccrualPeriodic() {
        assertThat(AccountingValidations.isCashOrAccrualBasedAccounting(AccountingRuleType.ACCRUAL_PERIODIC.getValue())).isTrue();
    }

    @Test
    void isCashOrAccrualBasedAccounting_shouldReturnTrueForAccrualUpfront() {
        assertThat(AccountingValidations.isCashOrAccrualBasedAccounting(AccountingRuleType.ACCRUAL_UPFRONT.getValue())).isTrue();
    }

    @Test
    void isCashOrAccrualBasedAccounting_shouldReturnFalseForNone() {
        assertThat(AccountingValidations.isCashOrAccrualBasedAccounting(AccountingRuleType.NONE.getValue())).isFalse();
    }

    @Test
    void isCashOrAccrualBasedAccounting_shouldReturnFalseForNull() {
        assertThat(AccountingValidations.isCashOrAccrualBasedAccounting(null)).isFalse();
    }
}
