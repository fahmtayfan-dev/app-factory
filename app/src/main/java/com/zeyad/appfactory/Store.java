package com.zeyad.appfactory;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Store {
    private final SharedPreferences p;

    public Store(Context c) { p = c.getSharedPreferences("factory", Context.MODE_PRIVATE); }

    public String model() {
        String m = p.getString("model", "");
        return m.isEmpty() ? "gemini-4-hydrogen" : m;
    }
    public void setModel(String m) { p.edit().putString("model", m).apply(); }

    public static class App {
        public String id = UUID.randomUUID().toString().substring(0, 8);
        public long createdAt = System.currentTimeMillis();
        public String name = "";
        public String idea = "";
        public String details = "";
        public String platform = "android";
        public String style = "dark minimal";
        public String lang = "English";
        public String spec = "";
        public String files = "[]";
        public String repo = "";
        public String repoUrl = "";
        public int buildNo = 0;
        public String status = "draft";
        public long runId = 0;
        public int runNumber = 0;
        public String runUrl = "";
        public String apkPath = "";
        public String repoOverride = "";
        public String repoName = "";
        public String error = "";

        public String statusLabel() {
            switch (status) {
                case "generating": return "بيتولد";
                case "generated": return "جاهز للنشر";
                case "pushing": return "بيرفع";
                case "building": return "بيتبني";
                case "ready": return "جاهز";
                case "failed": return "فشل";
                default: return "مسودة";
            }
        }

        public int statusColor() {
            switch (status) {
                case "ready": return 0xFF00C853;
                case "failed": return 0xFFFF5252;
                case "building":
                case "pushing":
                case "generating": return 0xFFFFC400;
                default: return 0xFF9E9E9E;
            }
        }

        public JSONObject json() throws Exception {
            JSONObject o = new JSONObject();
            o.put("id", id); o.put("createdAt", createdAt); o.put("name", name); o.put("idea", idea); o.put("details", details);
            o.put("platform", platform); o.put("style", style); o.put("lang", lang);
            o.put("spec", spec); o.put("files", files); o.put("repo", repo); o.put("repoUrl", repoUrl);
            o.put("buildNo", buildNo); o.put("status", status); o.put("runId", runId);
            o.put("runNumber", runNumber); o.put("runUrl", runUrl); o.put("apkPath", apkPath); o.put("repoOverride", repoOverride); o.put("repoName", repoName);
            o.put("error", error);
            return o;
        }

        public static App from(JSONObject o) {
            App a = new App();
            a.id = o.optString("id", a.id); a.createdAt = o.optLong("createdAt"); a.name = o.optString("name"); a.idea = o.optString("idea");
            a.details = o.optString("details"); a.platform = o.optString("platform", "android");
            a.style = o.optString("style", "dark minimal"); a.lang = o.optString("lang", "English");
            a.spec = o.optString("spec"); a.files = o.optString("files", "[]");
            a.repo = o.optString("repo"); a.repoUrl = o.optString("repoUrl");
            a.buildNo = o.optInt("buildNo"); a.status = o.optString("status", "draft");
            a.runId = o.optLong("runId"); a.runNumber = o.optInt("runNumber");
            a.runUrl = o.optString("runUrl"); a.apkPath = o.optString("apkPath"); a.repoOverride = o.optString("repoOverride"); a.repoName = o.optString("repoName");
            a.error = o.optString("error");
            return a;
        }
    }

    public List<App> apps() {
        List<App> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(p.getString("apps", "[]"));
            for (int i = 0; i < arr.length(); i++) out.add(App.from(arr.getJSONObject(i)));
        } catch (Exception ignored) { }
        return out;
    }

    public App app(String id) {
        for (App a : apps()) if (a.id.equals(id)) return a;
        return null;
    }

    public void save(App a) {
        List<App> list = apps();
        boolean found = false;
        for (int i = 0; i < list.size(); i++) if (list.get(i).id.equals(a.id)) { list.set(i, a); found = true; }
        if (!found) list.add(0, a);
        JSONArray arr = new JSONArray();
        try { for (App x : list) arr.put(x.json()); } catch (Exception ignored) { }
        p.edit().putString("apps", arr.toString()).apply();
    }
}
