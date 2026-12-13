package com.zeyad.appfactory;

import org.json.JSONArray;
import org.json.JSONObject;

/** Known-good files the app always injects, so a model's mistake cannot break the pipeline. */
public class Templates {

    public static final String WORKFLOW =
        "name: build\n" +
        "on:\n" +
        "  push:\n" +
        "    branches: [ main, master ]\n" +
        "  workflow_dispatch:\n" +
        "jobs:\n" +
        "  build:\n" +
        "    runs-on: ubuntu-latest\n" +
        "    steps:\n" +
        "      - uses: actions/checkout@v4\n" +
        "      - uses: actions/setup-java@v4\n" +
        "        with:\n" +
        "          distribution: temurin\n" +
        "          java-version: '17'\n" +
        "      - uses: gradle/actions/setup-gradle@v4\n" +
        "        with:\n" +
        "          gradle-version: '8.9'\n" +
        "      - run: gradle wrapper --gradle-version 8.9\n" +
        "      - run: ./gradlew assembleDebug --no-daemon\n" +
        "      - uses: actions/upload-artifact@v4\n" +
        "        with:\n" +
        "          name: app-debug\n" +
        "          path: app/build/outputs/apk/debug/*.apk\n" +
        "          if-no-files-found: error\n";

    public static final String WRAPPER =
        "distributionBase=GRADLE_USER_HOME\n" +
        "distributionPath=wrapper/dists\n" +
        "distributionUrl=https\\://services.gradle.org/distributions/gradle-8.9-bin.zip\n" +
        "zipStoreBase=GRADLE_USER_HOME\n" +
        "zipStorePath=wrapper/dists\n";

    /** Replace or add one file in the generated list. */
    public static JSONArray put(JSONArray files, String path, String content) {
        try {
            for (int i = 0; i < files.length(); i++) {
                JSONObject f = files.optJSONObject(i);
                if (f != null && path.equals(f.optString("path"))) {
                    f.put("content", content);
                    return files;
                }
            }
            JSONObject n = new JSONObject();
            n.put("path", path);
            n.put("content", content);
            files.put(n);
        } catch (Exception ignored) { }
        return files;
    }

    /** Inject the workflow and wrapper properties for Android projects. */
    public static JSONArray applyTo(JSONArray files, boolean android) {
        if (!android) return files;
        put(files, ".github/workflows/build.yml", WORKFLOW);
        put(files, "gradle/wrapper/gradle-wrapper.properties", WRAPPER);
        return files;
    }
}
