package com.example.course2tp.ai;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class AiCoach {
    public static final String WEBHOOK_URL = "N8N WEBHOOK ***************";
    public static final String APP_KEY = "************";

    public static final class Reply {
        public String text = "";
        public String diagram = "";
        public String skeleton = "";
        public final List<String> questions = new ArrayList<>();

        public boolean hasPlan() {
            return !diagram.isEmpty() || !skeleton.isEmpty();
        }
    }

    public interface Callback {
        void onSuccess(Reply reply);
        void onError();
    }

    private static final ExecutorService POOL = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private AiCoach() { }

    public static void ask(String mode, String statement, String excerpt, String hint,
                           String reference, String answer, String language,
                           Callback callback) {
        POOL.execute(() -> {
            HttpURLConnection c = null;
            try {
                JSONObject body = new JSONObject();
                body.put("mode", nz(mode));
                body.put("statement", nz(statement));
                body.put("excerpt", nz(excerpt));
                body.put("hint", nz(hint));
                body.put("definition", "");
                body.put("reference", nz(reference));
                body.put("answer", nz(answer));
                body.put("language", nz(language));

                c = (HttpURLConnection) new URL(WEBHOOK_URL).openConnection();
                c.setRequestMethod("POST");
                c.setConnectTimeout(5000);
                c.setReadTimeout(120000);
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                c.setRequestProperty("X-App-Key", APP_KEY);
                try (OutputStream os = c.getOutputStream()) {
                    os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }
                int code = c.getResponseCode();
                if (code != 200) throw new IOException("HTTP " + code);

                JSONObject json = new JSONObject(readAll(c.getInputStream()));
                Reply reply = new Reply();
                reply.text = json.optString("text", "").trim();
                reply.diagram = json.optString("diagram", "").trim();
                reply.skeleton = json.optString("skeleton", "").trim();
                JSONArray qs = json.optJSONArray("questions");
                if (qs != null) {
                    for (int i = 0; i < qs.length(); i++) {
                        String q = qs.optString(i, "").trim();
                        if (!q.isEmpty()) reply.questions.add(q);
                    }
                }
                if (reply.text.isEmpty() && !reply.hasPlan()) throw new IOException("empty");
                MAIN.post(() -> callback.onSuccess(reply));
            } catch (Exception ex) {
                Log.e("AiCoach", "AI call failed", ex);
                MAIN.post(callback::onError);
            } finally {
                if (c != null) c.disconnect();
            }
        });
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private static String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int n;
        while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
        return out.toString("UTF-8");
    }
}