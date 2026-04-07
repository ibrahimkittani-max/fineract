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
package org.apache.fineract.accounting.closure.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Map;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.organisation.office.domain.Office;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GLClosureTest {

    @Test
    void constructor_shouldSetFieldsCorrectly() {
        Office office = mock(Office.class);
        LocalDate closingDate = LocalDate.of(2024, 1, 15);
        String comments = "Test comments";

        GLClosure closure = new GLClosure(office, closingDate, comments);

        assertThat(closure.getOffice()).isEqualTo(office);
        assertThat(closure.getClosingDate()).isEqualTo(closingDate);
        assertThat(closure.getComments()).isEqualTo("Test comments");
        assertThat(closure.isDeleted()).isFalse();
    }

    @Test
    void constructor_shouldTrimComments() {
        Office office = mock(Office.class);
        LocalDate closingDate = LocalDate.of(2024, 1, 15);

        GLClosure closure = new GLClosure(office, closingDate, "  spaced comments  ");

        assertThat(closure.getComments()).isEqualTo("spaced comments");
    }

    @Test
    void constructor_shouldSetEmptyCommentsToNull() {
        Office office = mock(Office.class);
        LocalDate closingDate = LocalDate.of(2024, 1, 15);

        GLClosure closure = new GLClosure(office, closingDate, "");

        assertThat(closure.getComments()).isNull();
    }

    @Test
    void update_shouldReturnChangesMapWhenCommentsChanged() {
        Office office = mock(Office.class);
        GLClosure closure = new GLClosure(office, LocalDate.of(2024, 1, 15), "Old comments");

        JsonCommand command = mock(JsonCommand.class);
        when(command.isChangeInStringParameterNamed("comments", "Old comments")).thenReturn(true);
        when(command.stringValueOfParameterNamed("comments")).thenReturn("New comments");

        Map<String, Object> changes = closure.update(command);

        assertThat(changes).containsEntry("comments", "New comments");
    }

    @Test
    void update_shouldReturnEmptyMapWhenCommentsUnchanged() {
        Office office = mock(Office.class);
        GLClosure closure = new GLClosure(office, LocalDate.of(2024, 1, 15), "Same comments");

        JsonCommand command = mock(JsonCommand.class);
        when(command.isChangeInStringParameterNamed("comments", "Same comments")).thenReturn(false);

        Map<String, Object> changes = closure.update(command);

        assertThat(changes).isEmpty();
    }
}
