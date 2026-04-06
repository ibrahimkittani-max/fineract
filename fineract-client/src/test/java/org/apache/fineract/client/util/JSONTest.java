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
package org.apache.fineract.client.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.lang.annotation.Annotation;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import org.apache.fineract.client.util.JSON.DateTypeAdapter;
import org.apache.fineract.client.util.JSON.GsonCustomConverterFactory;
import org.apache.fineract.client.util.JSON.GsonResponseBodyConverterToString;
import org.apache.fineract.client.util.JSON.LocalDateTypeAdapter;
import org.apache.fineract.client.util.JSON.OffsetDateTimeTypeAdapter;
import org.apache.fineract.client.util.JSON.SqlDateTypeAdapter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Converter;
import retrofit2.Retrofit;

@ExtendWith(MockitoExtension.class)
class JSONTest {

    // ── LocalDateTypeAdapter ──

    @Test
    void localDateReadArray() throws IOException {
        LocalDateTypeAdapter adapter = new LocalDateTypeAdapter();
        JsonReader reader = new JsonReader(new StringReader("[2009,1,1]"));
        LocalDate result = adapter.read(reader);
        assertThat(result).isEqualTo(LocalDate.of(2009, 1, 1));
    }

    @Test
    void localDateReadString() throws IOException {
        LocalDateTypeAdapter adapter = new LocalDateTypeAdapter();
        JsonReader reader = new JsonReader(new StringReader("\"2009-01-01\""));
        LocalDate result = adapter.read(reader);
        assertThat(result).isEqualTo(LocalDate.of(2009, 1, 1));
    }

    @Test
    void localDateReadNull() throws IOException {
        LocalDateTypeAdapter adapter = new LocalDateTypeAdapter();
        JsonReader reader = new JsonReader(new StringReader("null"));
        LocalDate result = adapter.read(reader);
        assertThat(result).isNull();
    }

    @Test
    void localDateReadEmptyString() throws IOException {
        LocalDateTypeAdapter adapter = new LocalDateTypeAdapter();
        JsonReader reader = new JsonReader(new StringReader("\"\""));
        LocalDate result = adapter.read(reader);
        assertThat(result).isNull();
    }

    @Test
    void localDateWriteNonNull() throws IOException {
        LocalDateTypeAdapter adapter = new LocalDateTypeAdapter();
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        adapter.write(writer, LocalDate.of(2009, 1, 1));
        writer.flush();
        assertThat(sw.toString()).isEqualTo("\"2009-01-01\"");
    }

    @Test
    void localDateWriteNull() throws IOException {
        LocalDateTypeAdapter adapter = new LocalDateTypeAdapter();
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        adapter.write(writer, null);
        writer.flush();
        assertThat(sw.toString()).isEqualTo("null");
    }

    // ── OffsetDateTimeTypeAdapter ──

    @Test
    void offsetDateTimeReadStandard() throws IOException {
        OffsetDateTimeTypeAdapter adapter = new OffsetDateTimeTypeAdapter();
        JsonReader reader = new JsonReader(new StringReader("\"2023-06-15T10:30:00Z\""));
        OffsetDateTime result = adapter.read(reader);
        assertThat(result).isEqualTo(OffsetDateTime.of(2023, 6, 15, 10, 30, 0, 0, ZoneOffset.UTC));
    }

    @Test
    void offsetDateTimeReadPlusZeroSuffix() throws IOException {
        OffsetDateTimeTypeAdapter adapter = new OffsetDateTimeTypeAdapter();
        JsonReader reader = new JsonReader(new StringReader("\"2023-06-15T10:30:00+0000\""));
        OffsetDateTime result = adapter.read(reader);
        assertThat(result).isEqualTo(OffsetDateTime.of(2023, 6, 15, 10, 30, 0, 0, ZoneOffset.UTC));
    }

    @Test
    void offsetDateTimeReadNull() throws IOException {
        OffsetDateTimeTypeAdapter adapter = new OffsetDateTimeTypeAdapter();
        JsonReader reader = new JsonReader(new StringReader("null"));
        OffsetDateTime result = adapter.read(reader);
        assertThat(result).isNull();
    }

    @Test
    void offsetDateTimeWriteNonNull() throws IOException {
        OffsetDateTimeTypeAdapter adapter = new OffsetDateTimeTypeAdapter();
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        adapter.write(writer, OffsetDateTime.of(2023, 6, 15, 10, 30, 0, 0, ZoneOffset.UTC));
        writer.flush();
        assertThat(sw.toString()).isEqualTo("\"2023-06-15T10:30:00Z\"");
    }

    @Test
    void offsetDateTimeWriteNull() throws IOException {
        OffsetDateTimeTypeAdapter adapter = new OffsetDateTimeTypeAdapter();
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        adapter.write(writer, null);
        writer.flush();
        assertThat(sw.toString()).isEqualTo("null");
    }

    // ── SqlDateTypeAdapter ──

    @Test
    void sqlDateReadIso8601() throws IOException {
        SqlDateTypeAdapter adapter = new SqlDateTypeAdapter();
        JsonReader reader = new JsonReader(new StringReader("\"2023-06-15T00:00:00Z\""));
        java.sql.Date result = adapter.read(reader);
        assertThat(result).isNotNull();
    }

    @Test
    void sqlDateReadNull() throws IOException {
        SqlDateTypeAdapter adapter = new SqlDateTypeAdapter();
        JsonReader reader = new JsonReader(new StringReader("null"));
        java.sql.Date result = adapter.read(reader);
        assertThat(result).isNull();
    }

    @Test
    void sqlDateWriteNonNull() throws IOException {
        SqlDateTypeAdapter adapter = new SqlDateTypeAdapter();
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        java.sql.Date date = java.sql.Date.valueOf("2023-06-15");
        adapter.write(writer, date);
        writer.flush();
        assertThat(sw.toString()).isEqualTo("\"2023-06-15\"");
    }

    @Test
    void sqlDateWriteNull() throws IOException {
        SqlDateTypeAdapter adapter = new SqlDateTypeAdapter();
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        adapter.write(writer, null);
        writer.flush();
        assertThat(sw.toString()).isEqualTo("null");
    }

    // ── DateTypeAdapter ──

    @Test
    void dateReadIso8601() throws IOException {
        DateTypeAdapter adapter = new DateTypeAdapter();
        JsonReader reader = new JsonReader(new StringReader("\"2023-06-15T10:30:00Z\""));
        Date result = adapter.read(reader);
        assertThat(result).isNotNull();
    }

    @Test
    void dateReadNull() throws IOException {
        DateTypeAdapter adapter = new DateTypeAdapter();
        JsonReader reader = new JsonReader(new StringReader("null"));
        Date result = adapter.read(reader);
        assertThat(result).isNull();
    }

    @Test
    void dateWriteNonNull() throws IOException {
        DateTypeAdapter adapter = new DateTypeAdapter();
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        Date date = new Date(1686826200000L);
        adapter.write(writer, date);
        writer.flush();
        assertThat(sw.toString()).startsWith("\"");
        assertThat(sw.toString()).endsWith("\"");
    }

    @Test
    void dateWriteNull() throws IOException {
        DateTypeAdapter adapter = new DateTypeAdapter();
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        adapter.write(writer, null);
        writer.flush();
        assertThat(sw.toString()).isEqualTo("null");
    }

    @Test
    void dateReadUnparseable() {
        DateTypeAdapter adapter = new DateTypeAdapter();
        JsonReader reader = new JsonReader(new StringReader("\"not-a-date\""));
        assertThatThrownBy(() -> adapter.read(reader)).isInstanceOf(JsonParseException.class);
    }

    // ── GsonResponseBodyConverterToString ──

    @Test
    void gsonConverterToStringValidJson() throws IOException {
        Gson gson = new Gson();
        GsonResponseBodyConverterToString<Integer> converter = new GsonResponseBodyConverterToString<>(gson, Integer.class);
        ResponseBody body = ResponseBody.create("42", MediaType.get("application/json"));
        Integer result = converter.convert(body);
        assertThat(result).isEqualTo(42);
    }

    @Test
    void gsonConverterToStringFallback() throws IOException {
        Gson gson = new Gson();
        GsonResponseBodyConverterToString<String> converter = new GsonResponseBodyConverterToString<>(gson, String.class);
        ResponseBody body = ResponseBody.create("not valid json {{{", MediaType.get("application/json"));
        String result = converter.convert(body);
        assertThat(result).isEqualTo("not valid json {{{");
    }

    // ── GsonCustomConverterFactory ──

    @Test
    void gsonCustomConverterFactoryNullGson() {
        assertThatThrownBy(() -> GsonCustomConverterFactory.create(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void gsonCustomConverterFactoryStringType() {
        Gson gson = new Gson();
        GsonCustomConverterFactory factory = GsonCustomConverterFactory.create(gson);
        Retrofit retrofit = new Retrofit.Builder().baseUrl("http://localhost/").addConverterFactory(factory).build();
        Converter<ResponseBody, ?> converter = factory.responseBodyConverter(String.class, new Annotation[0], retrofit);
        assertThat(converter).isInstanceOf(GsonResponseBodyConverterToString.class);
    }

    @Test
    void gsonCustomConverterFactoryNonStringType() {
        Gson gson = new Gson();
        GsonCustomConverterFactory factory = GsonCustomConverterFactory.create(gson);
        Retrofit retrofit = new Retrofit.Builder().baseUrl("http://localhost/").addConverterFactory(factory).build();
        Converter<ResponseBody, ?> converter = factory.responseBodyConverter(Integer.class, new Annotation[0], retrofit);
        assertThat(converter).isNotInstanceOf(GsonResponseBodyConverterToString.class);
    }

    // ── JSON constructor ──

    @Test
    void jsonConstructorReturnsNonNullGson() {
        JSON json = new JSON();
        assertThat(json.getGson()).isNotNull();
    }
}
