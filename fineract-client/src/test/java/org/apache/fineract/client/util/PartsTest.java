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

import java.io.File;
import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;

@ExtendWith(MockitoExtension.class)
public class PartsTest {

    @Test
    void validMediaType() {
        assertThat(Parts.mediaType("test.jpg")).isEqualTo(MediaType.get("image/jpeg"));
    }

    @Test
    void dotMediaType() {
        assertThat(Parts.mediaType("test.")).isNull();
    }

    @Test
    void emptyMediaType() {
        assertThat(Parts.mediaType("")).isNull();
    }

    @Test
    void nullMediaType() {
        assertThat(Parts.mediaType(null)).isNull();
    }

    @Test
    void fileName() {
        assertThat(Parts.fileName(Response.success(null, Headers.of("Content-Disposition", "attachment; filename=\"doc.pdf\""))))
                .hasValue("doc.pdf");
    }

    @Test
    void fileNameWithoutContentDisposition() {
        assertThat(Parts.fileName(Response.success(null))).isEmpty();
    }

    // ── mediaType() — additional extensions ──

    @Test
    void mediaTypeJpeg() {
        assertThat(Parts.mediaType("file.jpeg")).isEqualTo(MediaType.get("image/jpeg"));
    }

    @Test
    void mediaTypePng() {
        assertThat(Parts.mediaType("file.png")).isEqualTo(MediaType.get("image/png"));
    }

    @Test
    void mediaTypeTif() {
        assertThat(Parts.mediaType("file.tif")).isEqualTo(MediaType.get("image/tiff"));
    }

    @Test
    void mediaTypeTiff() {
        assertThat(Parts.mediaType("file.tiff")).isEqualTo(MediaType.get("image/tiff"));
    }

    @Test
    void mediaTypeGif() {
        assertThat(Parts.mediaType("file.gif")).isEqualTo(MediaType.get("image/gif"));
    }

    @Test
    void mediaTypePdf() {
        assertThat(Parts.mediaType("file.pdf")).isEqualTo(MediaType.get("application/pdf"));
    }

    @Test
    void mediaTypeDocx() {
        assertThat(Parts.mediaType("file.docx"))
                .isEqualTo(MediaType.get("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
    }

    @Test
    void mediaTypeDoc() {
        assertThat(Parts.mediaType("file.doc")).isEqualTo(MediaType.get("application/msword"));
    }

    @Test
    void mediaTypeXlsx() {
        assertThat(Parts.mediaType("file.xlsx"))
                .isEqualTo(MediaType.get("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    @Test
    void mediaTypeXls() {
        assertThat(Parts.mediaType("file.xls")).isEqualTo(MediaType.get("application/vnd.ms-excel"));
    }

    @Test
    void mediaTypeOdt() {
        assertThat(Parts.mediaType("file.odt")).isEqualTo(MediaType.get("application/vnd.oasis.opendocument.text"));
    }

    @Test
    void mediaTypeOds() {
        assertThat(Parts.mediaType("file.ods")).isEqualTo(MediaType.get("application/vnd.oasis.opendocument.spreadsheet"));
    }

    @Test
    void mediaTypeTxt() {
        assertThat(Parts.mediaType("file.txt")).isEqualTo(MediaType.get("text/plain"));
    }

    @Test
    void mediaTypeUnknown() {
        assertThat(Parts.mediaType("file.unknown")).isNull();
    }

    // ── fromFile() ──

    @Test
    void fromFileCreatesPartWithCorrectName() throws Exception {
        File tempFile = File.createTempFile("test", ".pdf");
        tempFile.deleteOnExit();
        MultipartBody.Part part = Parts.fromFile(tempFile);
        assertThat(part).isNotNull();
        String disposition = part.headers().get("Content-Disposition");
        assertThat(disposition).contains(tempFile.getName());
    }

    // ── fromBytes() ──

    @Test
    void fromBytesCreatesPartWithCorrectName() {
        byte[] data = new byte[] { 1, 2, 3 };
        MultipartBody.Part part = Parts.fromBytes("report.pdf", data);
        assertThat(part).isNotNull();
        String disposition = part.headers().get("Content-Disposition");
        assertThat(disposition).contains("report.pdf");
    }

    // ── fileName() — additional cases ──

    @Test
    void fileNameWithoutFilenameParam() {
        assertThat(Parts.fileName(Response.success(null, Headers.of("Content-Disposition", "attachment")))).isEmpty();
    }

    @Test
    void fileNameWithFilenameParam() {
        assertThat(Parts.fileName(Response.success(null, Headers.of("Content-Disposition", "attachment; filename=\"report.csv\""))))
                .hasValue("report.csv");
    }
}
