package apx.apex;

import java.io.*;
import java.net.*;
import java.util.Map;

public final class Http {
    private static final int TIMEOUT = 20000;

    public static String post(String url, String json) throws IOException {
        HttpURLConnection c = open(url, "POST");
        c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        c.setDoOutput(true);
        try (OutputStream os = c.getOutputStream()) {
            os.write(json.getBytes("UTF-8"));
        }
        return read(c);
    }

    public static String get(String url) throws IOException {
        return read(open(url, "GET"));
    }

    public static String upload(String url, Map<String, String> fields, File file) throws IOException {
        String boundary = "----apex" + System.currentTimeMillis();
        HttpURLConnection c = open(url, "POST");
        c.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        c.setDoOutput(true);
        try (OutputStream os = c.getOutputStream()) {
            for (Map.Entry<String, String> e : fields.entrySet()) {
                os.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\""
                        + e.getKey() + "\"\r\n\r\n" + e.getValue() + "\r\n").getBytes("UTF-8"));
            }
            os.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\""
                    + file.getName() + "\"\r\nContent-Type: application/octet-stream\r\n\r\n").getBytes("UTF-8"));
            try (InputStream in = new FileInputStream(file)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
            }
            os.write(("\r\n--" + boundary + "--\r\n").getBytes("UTF-8"));
        }
        return read(c);
    }

    private static HttpURLConnection open(String url, String method) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(TIMEOUT);
        c.setReadTimeout(TIMEOUT);
        c.setRequestProperty("User-Agent", "okhttp/4.12.0");
        return c;
    }

    private static String read(HttpURLConnection c) throws IOException {
        int code = c.getResponseCode();
        InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
        if (in == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, "UTF-8"))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append('\n');
        }
        return sb.toString();
    }
}