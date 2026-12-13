package com.zeyad.appfactory;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class Gemini {
    private static final String BASE = "https://generativelanguage.googleapis.com/v1beta/";

    public interface Stream { void onText(String soFar); }

    public static class Res {
        public String text = "";
        public boolean cut = false;
        public String finish = "";
    }

    static String readAll(InputStream in) throws Exception {
        if (in == null) return "";
        BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line).append('\n');
        return sb.toString();
    }

    static void fail(HttpURLConnection c, String body) throws Exception {
        throw new Exception("HTTP " + c.getResponseCode() + ": " + body.trim());
    }

    public static List<String> models(String key) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE + "models?pageSize=200").openConnection();
        c.setRequestProperty("x-goog-api-key", key);
        c.setConnectTimeout(30000); c.setReadTimeout(60000);
        int code = c.getResponseCode();
        String body = readAll(code >= 400 ? c.getErrorStream() : c.getInputStream());
        if (code >= 400) fail(c, body);
        List<String> out = new ArrayList<>();
        JSONObject o = new JSONObject(body);
        JSONArray arr = o.optJSONArray("models");
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject m = arr.getJSONObject(i);
            JSONArray methods = m.optJSONArray("supportedGenerationMethods");
            boolean gen = false;
            if (methods != null) for (int j = 0; j < methods.length(); j++)
                if ("generateContent".equals(methods.getString(j))) gen = true;
            if (!gen) continue;
            String name = m.optString("name", "");
            if (name.startsWith("models/")) name = name.substring(7);
            if (name.contains("embedding") || name.contains("image") || name.contains("tts") || name.contains("live")) continue;
            out.add(name);
        }
        return out;
    }

    public static Res generate(String key, String model, String prompt, Stream cb) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(
                BASE + "models/" + model + ":streamGenerateContent?alt=sse").openConnection();
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setRequestProperty("x-goog-api-key", key);
        c.setRequestProperty("Content-Type", "application/json");
        c.setConnectTimeout(30000); c.setReadTimeout(300000);

        JSONObject body = new JSONObject();
        JSONArray contents = new JSONArray();
        JSONObject turn = new JSONObject();
        turn.put("role", "user");
        JSONArray parts = new JSONArray();
        parts.put(new JSONObject().put("text", prompt));
        turn.put("parts", parts);
        contents.put(turn);
        body.put("contents", contents);
        JSONObject gen = new JSONObject();
        gen.put("temperature", 0.7);
        gen.put("maxOutputTokens", 65536);
        gen.put("responseMimeType", "application/json");
        body.put("generationConfig", gen);

        OutputStream os = c.getOutputStream();
        os.write(body.toString().getBytes("UTF-8"));
        os.close();

        int code = c.getResponseCode();
        if (code >= 400) fail(c, readAll(c.getErrorStream()));

        StringBuilder all = new StringBuilder();
        String finish = "";
        BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
        String line;
        boolean cut = false;
        while ((line = r.readLine()) != null) {
            if (!line.startsWith("data:")) continue;
            String payload = line.substring(5).trim();
            if (payload.isEmpty() || "[DONE]".equals(payload)) continue;
            try {
                JSONObject o = new JSONObject(payload);
                JSONArray cands = o.optJSONArray("candidates");
                if (cands == null || cands.length() == 0) continue;
                JSONObject cand = cands.getJSONObject(0);
                String fr = cand.optString("finishReason", "");
                if ("MAX_TOKENS".equals(fr)) cut = true;
                if (!fr.isEmpty()) finish = fr;
                JSONObject content = cand.optJSONObject("content");
                if (content == null) continue;
                JSONArray ps = content.optJSONArray("parts");
                if (ps == null) continue;
                for (int i = 0; i < ps.length(); i++) {
                    JSONObject part = ps.getJSONObject(i);
                    if (part.optBoolean("thought", false)) continue;
                    String t = part.optString("text", "");
                    if (!t.isEmpty()) { all.append(t); if (cb != null) cb.onText(all.toString()); }
                }
            } catch (Exception ignored) { }
        }
        Res out = new Res();
        out.text = all.toString();
        out.cut = cut;
        out.finish = finish;
        if (out.text.trim().isEmpty()) throw new Exception("رد فاضي من الموديل (" + model + ") finishReason=" + finish);
        return out;
    }
}
