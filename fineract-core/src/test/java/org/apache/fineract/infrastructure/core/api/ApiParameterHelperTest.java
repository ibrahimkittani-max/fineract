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
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApiParameterHelperTest {

    // ── commandId ─────────────────────────────────────────────

    @Test
    void commandId_shouldReturnValue_whenParamIsPresent() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("commandId", "42");

        Long result = ApiParameterHelper.commandId(params);

        assertThat(result).isEqualTo(42L);
    }

    @Test
    void commandId_shouldReturnNull_whenParamIsMissing() {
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

    // ── extractFieldsForResponseIfProvided ────────────────────

    @Test
    void extractFields_shouldReturnFieldSet_whenFieldsProvided() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("fields", "id,name,status");

        Set<String> result = ApiParameterHelper.extractFieldsForResponseIfProvided(params);

        assertThat(result).containsExactlyInAnyOrder("id", "name", "status");
    }

    @Test
    void extractFields_shouldReturnEmptySet_whenParamIsMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        Set<String> result = ApiParameterHelper.extractFieldsForResponseIfProvided(params);

        assertThat(result).isEmpty();
    }

    @Test
    void extractFields_shouldReturnEmptySet_whenParamIsBlank() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("fields", "  ");

        Set<String> result = ApiParameterHelper.extractFieldsForResponseIfProvided(params);

        assertThat(result).isEmpty();
    }

    // ── extractAssociationsForResponseIfProvided ──────────────

    @Test
    void extractAssociations_shouldReturnSet_whenAssociationsProvided() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("associations", "loans,savings");

        Set<String> result = ApiParameterHelper.extractAssociationsForResponseIfProvided(params);

        assertThat(result).containsExactlyInAnyOrder("loans", "savings");
    }

    @Test
    void extractAssociations_shouldReturnEmptySet_whenParamIsMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        Set<String> result = ApiParameterHelper.extractAssociationsForResponseIfProvided(params);

        assertThat(result).isEmpty();
    }

    @Test
    void extractAssociations_shouldReturnEmptySet_whenParamIsBlank() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("associations", "");

        Set<String> result = ApiParameterHelper.extractAssociationsForResponseIfProvided(params);

        assertThat(result).isEmpty();
    }

    // ── excludeAssociationsForResponseIfProvided (String) ─────

    @Test
    void excludeAssociations_shouldRemoveMatchingEntries() {
        Set<String> fields = new HashSet<>();
        fields.add("loans");
        fields.add("savings");
        fields.add("transactions");

        ApiParameterHelper.excludeAssociationsForResponseIfProvided("loans,transactions", fields);

        assertThat(fields).containsExactly("savings");
    }

    @Test
    void excludeAssociations_shouldDoNothing_whenStringIsBlank() {
        Set<String> fields = new HashSet<>();
        fields.add("loans");

        ApiParameterHelper.excludeAssociationsForResponseIfProvided("", fields);

        assertThat(fields).containsExactly("loans");
    }

    // ── excludeAssociationsForResponseIfProvided (Map) ────────

    @Test
    void excludeAssociationsMap_shouldRemoveEntries_whenExcludeParamPresent() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("exclude", "savings");

        Set<String> fields = new HashSet<>();
        fields.add("loans");
        fields.add("savings");

        ApiParameterHelper.excludeAssociationsForResponseIfProvided(params, fields);

        assertThat(fields).containsExactly("loans");
    }

    @Test
    void excludeAssociationsMap_shouldDoNothing_whenExcludeParamMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        Set<String> fields = new HashSet<>();
        fields.add("loans");

        ApiParameterHelper.excludeAssociationsForResponseIfProvided(params, fields);

        assertThat(fields).containsExactly("loans");
    }

    // ── parameterType ─────────────────────────────────────────

    @Test
    void parameterType_shouldReturnTrue_whenValueIsTrue() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("parameterType", "true");

        assertThat(ApiParameterHelper.parameterType(params)).isTrue();
    }

    @Test
    void parameterType_shouldReturnFalse_whenValueIsFalse() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("parameterType", "false");

        assertThat(ApiParameterHelper.parameterType(params)).isFalse();
    }

    @Test
    void parameterType_shouldReturnFalse_whenParamIsMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        assertThat(ApiParameterHelper.parameterType(params)).isFalse();
    }

    // ── template ──────────────────────────────────────────────

    @Test
    void template_shouldReturnTrue_whenValueIsTrue() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("template", "true");

        assertThat(ApiParameterHelper.template(params)).isTrue();
    }

    @Test
    void template_shouldReturnFalse_whenParamIsMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        assertThat(ApiParameterHelper.template(params)).isFalse();
    }

    // ── makerCheckerable ──────────────────────────────────────

    @Test
    void makerCheckerable_shouldReturnTrue_whenValueIsTrue() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("makerCheckerable", "TRUE");

        assertThat(ApiParameterHelper.makerCheckerable(params)).isTrue();
    }

    @Test
    void makerCheckerable_shouldReturnFalse_whenParamIsMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        assertThat(ApiParameterHelper.makerCheckerable(params)).isFalse();
    }

    // ── includeJson ───────────────────────────────────────────

    @Test
    void includeJson_shouldReturnTrue_whenValueIsTrue() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("includeJson", "true");

        assertThat(ApiParameterHelper.includeJson(params)).isTrue();
    }

    @Test
    void includeJson_shouldReturnFalse_whenParamIsMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        assertThat(ApiParameterHelper.includeJson(params)).isFalse();
    }

    // ── genericResultSet ──────────────────────────────────────

    @Test
    void genericResultSet_shouldReturnTrue_whenValueIsTrue() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();
        params.putSingle("genericResultSet", "true");

        assertThat(ApiParameterHelper.genericResultSet(params)).isTrue();
    }

    @Test
    void genericResultSet_shouldReturnFalse_whenParamIsMissing() {
        MultivaluedMap<String, String> params = new MultivaluedHashMap<>();

        assertThat(ApiParameterHelper.genericResultSet(params)).isFalse();
    }

    // ── genericResultSetPassed ────────────────────────────────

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
