package ua.rupert.messenger.network.http;


import lombok.Getter;
import lombok.Setter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

public class HTTPRequestMultipartBody {
    @Getter
    private byte[] bytes;

    @Setter
    @Getter
    private String boundary;

    private HTTPRequestMultipartBody(byte[] bytes, String boundary) {
        this.bytes = bytes;
        this.boundary = boundary;
    }

    public String getContentType() {
        return "multipart/form-data; boundary=" + this.getBoundary();
    }

    public static class Builder {
        private final String DEFAULT_MIME_TYPE = "text/plain";
        private List<MultiPartRecord> parts;

        public Builder() {
            this.parts = new ArrayList<>();
        }

        public Builder addPart(String fieldName, String fieldValue) {
            MultiPartRecord part = new MultiPartRecord();
            part.setFieldName(fieldName);
            part.setContent(fieldValue);
            part.setContentType(DEFAULT_MIME_TYPE);
            this.parts.add(part);
            return this;
        }

        public Builder addPart(String fieldName, String fieldValue, String ContentType) {
            MultiPartRecord part = new MultiPartRecord();
            part.setFieldName(fieldName);
            part.setContent(fieldValue);
            part.setContentType(ContentType);
            this.parts.add(part);
            return this;
        }

        public Builder addPart(String fieldName, Object fieldValue, String contentType, String fileName) {
            MultiPartRecord part = new MultiPartRecord();
            part.setFieldName(fieldName);
            part.setContent(fieldValue);
            part.setContentType(contentType);
            part.setFileName(fileName);
            this.parts.add(part);
            return this;
        }

        public HTTPRequestMultipartBody build() throws IOException {
            String boundary = new BigInteger(256, new SecureRandom()).toString();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            for (MultiPartRecord part : this.parts) {
                StringBuilder builder = new StringBuilder();
                builder.append("--").append(boundary).append("\r\n").append("Content-Disposition: form-data; name=\"").append(part.getFieldName());
                if (part.getFieldName() != null) {
                    builder.append("\";filename=\"").append(part.getFileName());
                }
                out.write(builder.toString().getBytes(StandardCharsets.UTF_8));
                out.write(("\"\r\n").getBytes(StandardCharsets.UTF_8));
                Object content = part.content;
                if (content instanceof String) {
                    out.write(("\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                    out.write(((String) content).getBytes(StandardCharsets.UTF_8));
                } else if (content instanceof MultiPartRecord) {
                    out.write(("Content-Type: " + ((MultiPartRecord) content).getContentType() + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                    out.write(((MultiPartRecord) content).getContentType().getBytes(StandardCharsets.UTF_8));
                } else if (content instanceof byte[]) {
                    out.write(("Content-Type: application/octet-stream\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                    out.write((byte[]) content);
                } else if (content instanceof File) {
                    out.write(("Content-Type: application/octet-stream\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                    Files.copy(((File) content).toPath(), out);
                } else {
                    out.write(("Content-Type: application/octet-stream\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                    ObjectOutputStream oos = new ObjectOutputStream(out);
                    oos.writeObject(content);
                    oos.flush();
                }
                out.write("\r\n".getBytes(StandardCharsets.UTF_8));
            }
            out.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

            return new HTTPRequestMultipartBody(out.toByteArray(), boundary);
        }

        @Getter
        @Setter
        private static class MultiPartRecord {
            private String fieldName;
            private String fileName;
            private String contentType;
            private Object content;

        }
    }
}
