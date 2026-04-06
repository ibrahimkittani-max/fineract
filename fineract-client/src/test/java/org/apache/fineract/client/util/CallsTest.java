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
import static org.mockito.Mockito.when;

import java.io.IOException;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Call;
import retrofit2.Response;

@ExtendWith(MockitoExtension.class)
class CallsTest {

    @Mock
    Call<String> call;

    // ── ok() ──

    @Test
    void okSuccessful() throws IOException {
        when(call.execute()).thenReturn(Response.success("hello"));
        String result = Calls.ok(call);
        assertThat(result).isEqualTo("hello");
    }

    @Test
    void okFailed() throws IOException {
        when(call.request()).thenReturn(new Request.Builder().url("http://localhost/test").build());
        ResponseBody errorBody = ResponseBody.create("error", MediaType.get("application/json"));
        when(call.execute()).thenReturn(Response.error(400, errorBody));
        assertThatThrownBy(() -> Calls.ok(call)).isInstanceOf(CallFailedRuntimeException.class);
    }

    // ── okR() ──

    @Test
    void okRSuccessful() throws IOException {
        Response<String> response = Response.success("world");
        when(call.execute()).thenReturn(response);
        Response<String> result = Calls.okR(call);
        assertThat(result.body()).isEqualTo("world");
    }

    @Test
    void okRFailed() throws IOException {
        when(call.request()).thenReturn(new Request.Builder().url("http://localhost/test").build());
        ResponseBody errorBody = ResponseBody.create("error", MediaType.get("application/json"));
        when(call.execute()).thenReturn(Response.error(500, errorBody));
        assertThatThrownBy(() -> Calls.okR(call)).isInstanceOf(CallFailedRuntimeException.class);
    }

    // ── executeU() ──

    @Test
    void executeUIOException() throws IOException {
        when(call.request()).thenReturn(new Request.Builder().url("http://localhost/test").build());
        when(call.execute()).thenThrow(new IOException("connection refused"));
        assertThatThrownBy(() -> Calls.executeU(call)).isInstanceOf(CallFailedRuntimeException.class).hasCauseInstanceOf(IOException.class);
    }

    @Test
    void executeUSuccess() throws IOException {
        Response<String> response = Response.success("ok");
        when(call.execute()).thenReturn(response);
        Response<String> result = Calls.executeU(call);
        assertThat(result.body()).isEqualTo("ok");
    }
}
