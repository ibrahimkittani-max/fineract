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
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Map;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.organisation.office.domain.Office;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GLClosureTest {

    @Mock
    private Office office;

    @Mock
    private JsonCommand jsonCommand;

    @Test
    void constructor_shouldSetFieldsCorrectly() {
        LocalDate closingDate = LocalDate.of(2024, 1, 15);
        GLClosure closure = new GLClosure(office, closingDate, "Test comments");

        assertThat(closure.getOffice()).isEqualTo(office);
        assertThat(closure.getClosingDate()).isEqualTo(closingDate);
        assertThat(closure.getComments()).isEqualTo("Test comments");
        assertThat(closure.isDeleted()).isFalse();
    }

    @Test
    void constructor_shouldTrimComments() {
        GLClosure closure = new GLClosure(office, LocalDate.now(), "  spaces around  ");

        assertThat(closure.getComments()).isEqualTo("spaces around");
    }

    @Test
    void constructor_shouldSetNullForEmptyComments() {
        GLClosure closure = new GLClosure(office, LocalDate.now(), "");

        assertThat(closure.getComments()).isNull();
    }

    @Test
    void constructor_shouldHandleNullComments() {
        GLClosure closure = new GLClosure(office, LocalDate.now(), null);

        assertThat(closure.getComments()).isNull();
    }

    @Test
    void fromJson_shouldCreateFromCommand() {
        LocalDate closingDate = LocalDate.of(2024, 6, 30);
        when(jsonCommand.localDateValueOfParameterNamed("closingDate")).thenReturn(closingDate);
        when(jsonCommand.stringValueOfParameterNamed("comments")).thenReturn("From JSON");

        GLClosure closure = GLClosure.fromJson(office, jsonCommand);

        assertThat(closure.getOffice()).isEqualTo(office);
        assertThat(closure.getClosingDate()).isEqualTo(closingDate);
        assertThat(closure.getComments()).isEqualTo("From JSON");
    }

    @Test
    void update_shouldReturnChangesWhenCommentsChanged() {
        GLClosure closure = new GLClosure(office, LocalDate.now(), "Old comments");

        when(jsonCommand.isChangeInStringParameterNamed("comments", "Old comments")).thenReturn(true);
        when(jsonCommand.stringValueOfParameterNamed("comments")).thenReturn("New comments");

        Map<String, Object> changes = closure.update(jsonCommand);

        assertThat(changes).containsEntry("comments", "New comments");
        assertThat(closure.getComments()).isEqualTo("New comments");
    }

    @Test
    void update_shouldReturnEmptyMapWhenNoChanges() {
        GLClosure closure = new GLClosure(office, LocalDate.now(), "Same comments");

        when(jsonCommand.isChangeInStringParameterNamed("comments", "Same comments")).thenReturn(false);

        Map<String, Object> changes = closure.update(jsonCommand);

        assertThat(changes).isEmpty();
    }
}
