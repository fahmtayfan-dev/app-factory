package com.zeyad.appfactory;

import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class GitHub {
    private static final String API = "https://api.github.com";

    static String readAll(InputStream in) throws Exception {
        if (in == null) return "";
        BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line).append('\n');
        return sb.toString();
    }

    static String call(String method, String url, String token, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestMethod(method);
        c.setRequestProperty("Authorization", "Bearer " + token);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setRequestProperty("User-Agent", "AppFactory");
        c.setConnectTimeout(30000);
        c.setReadTimeout(120000);
        if (body != null) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json");
            OutputStream os = c.getOutputStream();
            os.write(body.getBytes("UTF-8"));
            os.close();
        }
        int code = c.getResponseCode();
        String text = readAll(code >= 400 ? c.getErrorStream() : c.getInputStream());
        if (code >= 400) throw new Exception("GitHub HTTP " + code + ": " + text.trim());
        return text;
    }

    public static String login(String token) throws Exception {
        return new JSONObject(call("GET", API + "/user", token, null)).optString("login");
    }

    /** returns {full_name, html_url, default_branch} */
    public static String[] createRepo(String token, String name, String desc) throws Exception {
        JSONObject body = new JSONObject();
        body.put("name", name);
        body.put("private", true);
        body.put("description", desc);
        body.put("auto_init", false);
        JSONObject o = new JSONObject(call("POST", API + "/user/repos", token, body.toString()));
        return new String[]{o.optString("full_name"), o.optString("html_url"), o.optString("default_branch", "main")};
    }

    /** Uploads one file and returns the commit sha it produced. */
    public static String putFile(String token, String full, String path, String content) throws Exception {
        String url = API + "/repos/" + full + "/contents/" + path.replace(" ", "%20");
        String sha = null;
        try {
            JSONObject cur = new JSONObject(call("GET", url, token, null));
            sha = cur.optString("sha", null);
        } catch (Exception ignored) {
        }
        JSONObject body = new JSONObject();
        body.put("message", (sha == null ? "Add " : "Update ") + path);
        body.put("content", Base64.encodeToString(content.getBytes("UTF-8"), Base64.NO_WRAP));
        if (sha != null && !sha.isEmpty()) body.put("sha", sha);
        JSONObject res = new JSONObject(call("PUT", url, token, body.toString()));
        return res.optJSONObject("commit") == null ? "" : res.optJSONObject("commit").optString("sha", "");
    }

    public static JSONObject repo(String token, String full) throws Exception {
        return new JSONObject(call("GET", API + "/repos/" + full, token, null));
    }

    public static JSONObject workflows(String token, String full) throws Exception {
        return new JSONObject(call("GET", API + "/repos/" + full + "/actions/workflows", token, null));
    }

    public static JSONObject latestRun(String token, String full) throws Exception {
        JSONObject o = new JSONObject(call("GET", API + "/repos/" + full + "/actions/runs?per_page=1", token, null));
        JSONArray arr = o.optJSONArray("workflow_runs");
        if (arr == null || arr.length() == 0) return null;
        return arr.getJSONObject(0);
    }

    /** The workflow run for one commit, so we never follow somebody else's run. */
    public static JSONObject runForSha(String token, String full, String sha) throws Exception {
        if (sha == null || sha.isEmpty()) return null;
        JSONObject o = new JSONObject(call("GET",
                API + "/repos/" + full + "/actions/runs?head_sha=" + sha + "&per_page=1", token, null));
        JSONArray arr = o.optJSONArray("workflow_runs");
        if (arr == null || arr.length() == 0) return null;
        return arr.getJSONObject(0);
    }

    public static JSONObject run(String token, String full, long id) throws Exception {
        return new JSONObject(call("GET", API + "/repos/" + full + "/actions/runs/" + id, token, null));
    }

    public static JSONObject artifact(String token, String full, long runId) throws Exception {
        JSONObject o = new JSONObject(call("GET", API + "/repos/" + full + "/actions/runs/" + runId + "/artifacts", token, null));
        JSONArray arr = o.optJSONArray("artifacts");
        if (arr == null || arr.length() == 0) return null;
        return arr.getJSONObject(0);
    }

    public static File downloadZip(String token, String archiveUrl, File out) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(archiveUrl).openConnection();
        c.setInstanceFollowRedirects(false);
        c.setRequestProperty("Authorization", "Bearer " + token);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setRequestProperty("User-Agent", "AppFactory");
        c.setConnectTimeout(30000);
        c.setReadTimeout(300000);
        int code = c.getResponseCode();
        InputStream in;
        if (code >= 300 && code < 400) {
            String loc = c.getHeaderField("Location");
            HttpURLConnection d = (HttpURLConnection) new URL(loc).openConnection();
            d.setConnectTimeout(30000);
            d.setReadTimeout(300000);
            int c2 = d.getResponseCode();
            if (c2 >= 400) throw new Exception("تحميل الـAPK فشل: HTTP " + c2);
            in = d.getInputStream();
        } else if (code >= 400) {
            throw new Exception("تحميل الـAPK فشل: HTTP " + code + " " + readAll(c.getErrorStream()).trim());
        } else {
            in = c.getInputStream();
        }
        FileOutputStream fo = new FileOutputStream(out);
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) fo.write(buf, 0, n);
        fo.close();
        in.close();
        return out;
    }

    public static String jobLog(String token, String full, long runId) throws Exception {
        try {
            JSONObject o = new JSONObject(call("GET", API + "/repos/" + full + "/actions/runs/" + runId + "/jobs", token, null));
            JSONArray jobs = o.optJSONArray("jobs");
            if (jobs == null || jobs.length() == 0) return "";
            long jobId = jobs.getJSONObject(0).optLong("id");
            String url = API + "/repos/" + full + "/actions/jobs/" + jobId + "/logs";
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setInstanceFollowRedirects(false);
            c.setRequestProperty("Authorization", "Bearer " + token);
            c.setRequestProperty("User-Agent", "AppFactory");
            int code = c.getResponseCode();
            InputStream in = c.getInputStream();
            if (code >= 300 && code < 400) {
                String loc = c.getHeaderField("Location");
                HttpURLConnection d = (HttpURLConnection) new URL(loc).openConnection();
                in = d.getInputStream();
            }
            String all = readAll(in);
            String[] lines = all.split("\n");
            StringBuilder sb = new StringBuilder();
            int from = Math.max(0, lines.length - 40);
            for (int i = from; i < lines.length; i++) sb.append(lines[i]).append('\n');
            return sb.toString();
        } catch (Exception e) {
            return "(مش قادر أجيب اللوج: " + e.getMessage() + ")";
        }
    }
}
