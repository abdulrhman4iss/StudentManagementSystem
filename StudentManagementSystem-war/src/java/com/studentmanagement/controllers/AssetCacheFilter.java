package com.studentmanagement.controllers;
// ‏شرح الملف | File explanation: AssetCacheFilter - جزء من طبقات المشروع (Entity/Service/Servlet) | Part of the project layers (Entity/Service/Servlet).

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.WriteListener;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.zip.GZIPOutputStream;

/**
 * Speed for static assets (the versioned style.css is ~136 KB):
 * 1) Long cache: the CSS URL carries ?v=..., so browsers may keep
 *    it for a year; a new version number fetches the new file.
 * 2) Gzip: compresses the CSS to roughly a sixth of its size
 *    when the browser accepts gzip.
 */
@WebFilter("/assets/*")
public class AssetCacheFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        if (req.getQueryString() != null
                && req.getQueryString().contains("v=")) {
            res.setHeader("Cache-Control",
                    "public, max-age=31536000, immutable");
        } else {
            res.setHeader("Cache-Control",
                    "public, max-age=86400");
        }

        String accept = req.getHeader("Accept-Encoding");
        if (accept == null || !accept.contains("gzip")) {
            chain.doFilter(request, response);
            return;
        }

        GzipResponseWrapper wrapper = new GzipResponseWrapper(res);
        chain.doFilter(request, wrapper);
        wrapper.finish();
    }

    private static class GzipResponseWrapper
            extends HttpServletResponseWrapper {

        private final ByteArrayOutputStream buffer =
                new ByteArrayOutputStream();
        private ServletOutputStream stream;
        private PrintWriter writer;

        GzipResponseWrapper(HttpServletResponse response) {
            super(response);
        }

        @Override
        public ServletOutputStream getOutputStream() {
            if (stream == null) {
                stream = new ServletOutputStream() {
                    @Override
                    public void write(int b) {
                        buffer.write(b);
                    }

                    @Override
                    public boolean isReady() {
                        return true;
                    }

                    @Override
                    public void setWriteListener(
                            WriteListener listener) {
                    }
                };
            }
            return stream;
        }

        @Override
        public PrintWriter getWriter() throws IOException {
            if (writer == null) {
                writer = new PrintWriter(new OutputStreamWriter(
                        buffer, getCharacterEncoding()));
            }
            return writer;
        }

        @Override
        public void setContentLength(int length) {
            // Replaced by the compressed length in finish().
        }

        @Override
        public void setContentLengthLong(long length) {
        }

        void finish() throws IOException {
            if (writer != null) {
                writer.flush();
            }
            byte[] raw = buffer.toByteArray();
            HttpServletResponse res =
                    (HttpServletResponse) getResponse();
            if (raw.length < 1024) {
                res.setContentLength(raw.length);
                res.getOutputStream().write(raw);
                return;
            }
            ByteArrayOutputStream gz = new ByteArrayOutputStream();
            try (GZIPOutputStream out = new GZIPOutputStream(gz)) {
                out.write(raw);
            }
            res.setHeader("Content-Encoding", "gzip");
            res.setHeader("Vary", "Accept-Encoding");
            res.setContentLength(gz.size());
            res.getOutputStream().write(gz.toByteArray());
        }
    }
}
