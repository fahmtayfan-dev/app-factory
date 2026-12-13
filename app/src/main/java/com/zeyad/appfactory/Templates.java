package com.zeyad.appfactory;

import org.json.JSONArray;
import org.json.JSONObject;

/** Known-good files the app always injects, so a model's mistake cannot break the pipeline. */
public class Templates {

    public static final String WORKFLOW =
        "name: build\n" +
        "on:\n" +
        "  push:\n" +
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
        "      - name: Fixed debug keystore\n" +
        "        run: |\n" +
        "          mkdir -p $HOME/.android\n" +
        "          echo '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' | base64 -d > $HOME/.android/debug.keystore\n" +
        "          chmod 600 $HOME/.android/debug.keystore\n" +
        "      - run: gradle wrapper --gradle-version 8.9\n" +
        "      - run: cp $HOME/.android/debug.keystore ci-debug.keystore\n" +
        "      - run: ./gradlew assembleDebug --no-daemon -Pandroid.injected.signing.store.file=$PWD/ci-debug.keystore -Pandroid.injected.signing.store.password=android -Pandroid.injected.signing.key.alias=androiddebugkey -Pandroid.injected.signing.key.password=android\n" +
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
