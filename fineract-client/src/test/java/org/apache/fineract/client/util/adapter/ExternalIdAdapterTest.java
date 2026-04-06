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
package org.apache.fineract.client.util.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import org.apache.fineract.client.models.ExternalId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExternalIdAdapterTest {

    private final ExternalIdAdapter adapter = new ExternalIdAdapter();

    // ── write() ──

    @Test
    void writeNonNullNotEmpty() throws IOException {
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        ExternalId externalId = new ExternalId().empty(false).value("abc-123");
        adapter.write(writer, externalId);
        writer.flush();
        assertThat(sw.toString()).isEqualTo("\"abc-123\"");
    }

    @Test
    void writeNonNullEmpty() throws IOException {
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        ExternalId externalId = new ExternalId().empty(true);
        adapter.write(writer, externalId);
        writer.flush();
        assertThat(sw.toString()).isEqualTo("null");
    }

    @Test
    void writeNull() throws IOException {
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        adapter.write(writer, null);
        writer.flush();
        assertThat(sw.toString()).isEqualTo("null");
    }

    // ── read() ──

    @Test
    void readNull() throws IOException {
        JsonReader reader = new JsonReader(new StringReader("null"));
        ExternalId result = adapter.read(reader);
        assertThat(result.getEmpty()).isTrue();
    }

    @Test
    void readStringValue() throws IOException {
        JsonReader reader = new JsonReader(new StringReader("\"ext-456\""));
        ExternalId result = adapter.read(reader);
        assertThat(result.getEmpty()).isFalse();
        assertThat(result.getValue()).isEqualTo("ext-456");
    }
}
