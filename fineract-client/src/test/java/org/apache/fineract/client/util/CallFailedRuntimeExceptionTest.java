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
class CallFailedRuntimeExceptionTest {

    @Mock
    Call<String> call;

    // ── Constructor with Throwable ──

    @Test
    void constructorWithThrowable() {
        Request request = new Request.Builder().url("http://localhost/api").build();
        when(call.request()).thenReturn(request);
        IOException cause = new IOException("timeout");

        CallFailedRuntimeException ex = new CallFailedRuntimeException(call, cause);

        assertThat(ex.getMessage()).contains("http://localhost/api");
        assertThat(ex.getCause()).isSameAs(cause);
        assertThat(ex.<String>getResponse()).isNull();
        assertThat(ex.<String>getCall()).isSameAs(call);
    }

    // ── Constructor with Response ──

    @Test
    void constructorWithResponse() {
        Request request = new Request.Builder().url("http://localhost/api").build();
        when(call.request()).thenReturn(request);
        ResponseBody errorBody = ResponseBody.create("bad request body", MediaType.get("text/plain"));
        Response<String> response = Response.error(400, errorBody);

        CallFailedRuntimeException ex = new CallFailedRuntimeException(call, response);

        assertThat(ex.getMessage()).contains("http://localhost/api");
        assertThat(ex.getMessage()).contains("bad request body");
        assertThat(ex.<String>getResponse()).isSameAs(response);
        assertThat(ex.<String>getCall()).isSameAs(call);
    }

    // ── message() edge cases ──

    @Test
    void responseWithEmptyMessage() {
        Request request = new Request.Builder().url("http://localhost/api").build();
        when(call.request()).thenReturn(request);
        okhttp3.Response rawResponse = new okhttp3.Response.Builder().request(request).protocol(okhttp3.Protocol.HTTP_1_1).code(500)
                .message("").body(ResponseBody.create("err", MediaType.get("text/plain"))).build();
        Response<String> response = Response.error(ResponseBody.create("err", MediaType.get("text/plain")), rawResponse);

        CallFailedRuntimeException ex = new CallFailedRuntimeException(call, response);

        // The message should not contain "; message:" when the response message is empty
        assertThat(ex.getMessage()).doesNotContain("; message:");
    }

    @Test
    void responseWithNullErrorBody() {
        Request request = new Request.Builder().url("http://localhost/api").build();
        when(call.request()).thenReturn(request);
        // Use a successful-code response to simulate null errorBody scenario,
        // but we construct via the response constructor path
        okhttp3.Response rawResponse = new okhttp3.Response.Builder().request(request).protocol(okhttp3.Protocol.HTTP_1_1).code(400)
                .message("Bad Request").body(null).build();
        Response<String> response = Response.error(ResponseBody.create("err", MediaType.get("text/plain")), rawResponse);

        CallFailedRuntimeException ex = new CallFailedRuntimeException(call, response);

        assertThat(ex.getMessage()).contains("http://localhost/api");
        assertThat(ex.getMessage()).contains("Bad Request");
    }
}
