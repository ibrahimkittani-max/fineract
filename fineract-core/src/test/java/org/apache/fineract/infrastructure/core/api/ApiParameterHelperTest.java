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
package org.apache.fineract.infrastructure.core.api;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApiParameterHelperTest {

    // ── commandId ──────────────────────────────────────────────

    @Test
    void commandId_shouldReturnParsedLong_whenParamPresent() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("commandId", "42");

        Long result = ApiParameterHelper.commandId(params);

        assertThat(result).isEqualTo(42L);
    }

    @Test
    void commandId_shouldReturnNull_whenParamMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        Long result = ApiParameterHelper.commandId(params);

        assertThat(result).isNull();
    }

    @Test
    void commandId_shouldReturnNull_whenParamIsBlank() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("commandId", "   ");

        Long result = ApiParameterHelper.commandId(params);

        assertThat(result).isNull();
    }

    // ── extractFieldsForResponseIfProvided ─────────────────────

    @Test
    void extractFields_shouldReturnFieldSet_whenCommaSeparated() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("fields", "id, name, status");

        Set<String> fields = ApiParameterHelper.extractFieldsForResponseIfProvided(params);

        assertThat(fields).containsExactlyInAnyOrder("id", "name", "status");
    }

    @Test
    void extractFields_shouldReturnEmpty_whenParamMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        Set<String> fields = ApiParameterHelper.extractFieldsForResponseIfProvided(params);

        assertThat(fields).isEmpty();
    }

    @Test
    void extractFields_shouldReturnEmpty_whenParamIsBlank() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("fields", "   ");

        Set<String> fields = ApiParameterHelper.extractFieldsForResponseIfProvided(params);

        assertThat(fields).isEmpty();
    }

    // ── extractAssociationsForResponseIfProvided ───────────────

    @Test
    void extractAssociations_shouldReturnSet_whenCommaSeparated() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("associations", "loans,savings");

        Set<String> assoc = ApiParameterHelper.extractAssociationsForResponseIfProvided(params);

        assertThat(assoc).containsExactlyInAnyOrder("loans", "savings");
    }

    @Test
    void extractAssociations_shouldReturnEmpty_whenMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        Set<String> assoc = ApiParameterHelper.extractAssociationsForResponseIfProvided(params);

        assertThat(assoc).isEmpty();
    }

    // ── excludeAssociationsForResponseIfProvided (String) ──────

    @Test
    void excludeAssociations_shouldRemoveMatchingEntries() {
        Set<String> fields = new java.util.HashSet<>(java.util.Arrays.asList("loans", "savings", "groups"));

        ApiParameterHelper.excludeAssociationsForResponseIfProvided("loans,groups", fields);

        assertThat(fields).containsExactly("savings");
    }

    @Test
    void excludeAssociations_shouldDoNothing_whenBlank() {
        Set<String> fields = new java.util.HashSet<>(java.util.Arrays.asList("loans", "savings"));

        ApiParameterHelper.excludeAssociationsForResponseIfProvided("", fields);

        assertThat(fields).containsExactlyInAnyOrder("loans", "savings");
    }

    // ── excludeAssociationsForResponseIfProvided (MultivaluedMap) ─

    @Test
    void excludeAssociationsFromMap_shouldRemoveMatchingEntries() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("exclude", "loans");

        Set<String> fields = new java.util.HashSet<>(java.util.Arrays.asList("loans", "savings"));

        ApiParameterHelper.excludeAssociationsForResponseIfProvided(params, fields);

        assertThat(fields).containsExactly("savings");
    }

    @Test
    void excludeAssociationsFromMap_shouldDoNothing_whenExcludeMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        Set<String> fields = new java.util.HashSet<>(java.util.Arrays.asList("loans", "savings"));

        ApiParameterHelper.excludeAssociationsForResponseIfProvided(params, fields);

        assertThat(fields).containsExactlyInAnyOrder("loans", "savings");
    }

    // ── parameterType ─────────────────────────────────────────

    @Test
    void parameterType_shouldReturnTrue_whenSetToTrue() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("parameterType", "true");

        assertThat(ApiParameterHelper.parameterType(params)).isTrue();
    }

    @Test
    void parameterType_shouldReturnFalse_whenSetToFalse() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("parameterType", "false");

        assertThat(ApiParameterHelper.parameterType(params)).isFalse();
    }

    @Test
    void parameterType_shouldReturnFalse_whenMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        assertThat(ApiParameterHelper.parameterType(params)).isFalse();
    }

    // ── template ──────────────────────────────────────────────

    @Test
    void template_shouldReturnTrue_whenSetToTrue() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("template", "true");

        assertThat(ApiParameterHelper.template(params)).isTrue();
    }

    @Test
    void template_shouldReturnFalse_whenMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        assertThat(ApiParameterHelper.template(params)).isFalse();
    }

    // ── makerCheckerable ──────────────────────────────────────

    @Test
    void makerCheckerable_shouldReturnTrue_whenSetToTrueCaseInsensitive() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("makerCheckerable", "TRUE");

        assertThat(ApiParameterHelper.makerCheckerable(params)).isTrue();
    }

    @Test
    void makerCheckerable_shouldReturnFalse_whenMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        assertThat(ApiParameterHelper.makerCheckerable(params)).isFalse();
    }

    // ── includeJson ───────────────────────────────────────────

    @Test
    void includeJson_shouldReturnTrue_whenSetToTrue() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("includeJson", "true");

        assertThat(ApiParameterHelper.includeJson(params)).isTrue();
    }

    @Test
    void includeJson_shouldReturnFalse_whenMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        assertThat(ApiParameterHelper.includeJson(params)).isFalse();
    }

    // ── genericResultSet ──────────────────────────────────────

    @Test
    void genericResultSet_shouldReturnTrue_whenSetToTrue() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("genericResultSet", "true");

        assertThat(ApiParameterHelper.genericResultSet(params)).isTrue();
    }

    @Test
    void genericResultSet_shouldReturnFalse_whenMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        assertThat(ApiParameterHelper.genericResultSet(params)).isFalse();
    }

    // ── genericResultSetPassed ─────────────────────────────────

    @Test
    void genericResultSetPassed_shouldReturnTrue_whenParamPresent() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("genericResultSet", "false");

        assertThat(ApiParameterHelper.genericResultSetPassed(params)).isTrue();
    }

    @Test
    void genericResultSetPassed_shouldReturnFalse_whenParamMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        assertThat(ApiParameterHelper.genericResultSetPassed(params)).isFalse();
    }
}
