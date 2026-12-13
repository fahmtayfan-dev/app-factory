package com.zeyad.appfactory;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class MainActivity extends Activity {
    static final int BG = 0xFF0B0B0B, CARD = 0xFF1C1C1F, CARD2 = 0xFF26262A;
    static final int YEL = 0xFFFFC400, TXT = 0xFFFFFFFF, MUT = 0xFF9E9E9E, RED = 0xFFFF6B6B, GREEN = 0xFF4ADE80;
    static final String VERSION = "1.1.1 (32)";

    final ExecutorService pool = Executors.newSingleThreadExecutor();
    final Handler handler = new Handler(Looper.getMainLooper());
    Store store;
    LinearLayout root;
    TextView statusView;
    TextView statusDetail;
    ScrollView scroll;
    LinearLayout bottomBar;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(26), dp(16), dp(24));
        scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.setClipToPadding(false);
        scroll.setPadding(0, 0, 0, dp(96));
        scroll.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.VERTICAL);
        bottomBar.setBackgroundColor(BG);
        bottomBar.setPadding(dp(16), dp(10), dp(16), dp(18));
        bottomBar.setVisibility(View.GONE);
        android.widget.FrameLayout frame = new android.widget.FrameLayout(this);
        frame.setBackgroundColor(BG);
        frame.addView(scroll, new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        android.widget.FrameLayout.LayoutParams blp = new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.gravity = Gravity.BOTTOM;
        frame.addView(bottomBar, blp);
        setContentView(frame);
        if (Secrets.get(this, "gemini") == null) {
            showSettings();
            toast("حط مفتاح Gemini الأول عشان تقدر تولّد");
        } else {
            showHome();
        }
    }

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    GradientDrawable round(int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    TextView tv(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(null, bold ? Typeface.BOLD : Typeface.NORMAL);
        t.setLineSpacing(dp(3), 1f);
        return t;
    }

    Button btn(String s, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(0xFF111111);
        b.setBackground(round(YEL, 14));
        b.setPadding(dp(10), dp(12), dp(10), dp(12));
        b.setOnClickListener(l);
        return b;
    }

    Button ghost(String s, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTextColor(YEL);
        b.setBackground(round(CARD2, 14));
        b.setPadding(dp(10), dp(10), dp(10), dp(10));
        b.setOnClickListener(l);
        return b;
    }

    LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(round(CARD, 16));
        int p = dp(16);
        l.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(8), 0, 0);
        l.setLayoutParams(lp);
        return l;
    }

    EditText input(String hint, boolean password) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(TXT);
        e.setHintTextColor(MUT);
        e.setTextSize(15);
        e.setBackground(round(0xFF1F1F23, 12));
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
        if (password) e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        e.setLayoutParams(lp);
        return e;
    }

    Spinner spinner(String[] items) {
        Spinner s = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, items);
        s.setAdapter(ad);
        s.setBackground(round(0xFF1F1F23, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        s.setLayoutParams(lp);
        return s;
    }

    void clear() { root.removeAllViews(); if (bottomBar != null) { bottomBar.removeAllViews(); bottomBar.setVisibility(View.GONE); } }

    void addBottom(View v) { if (bottomBar != null) { bottomBar.addView(v); bottomBar.setVisibility(View.VISIBLE); } }
    void add(View v) { root.addView(v); }
    void gap(int h) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(h)));
        root.addView(v);
    }
    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
    void ui(Runnable r) { handler.post(r); }

    TextView title(String text) {
        TextView t = tv(text, 24, TXT, true);
        t.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(22));
        t.setLayoutParams(lp);
        return t;
    }

    Button pill(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTextColor(0xFF111111);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackground(round(YEL, 40));
        b.setOnClickListener(l);
        b.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));
        return b;
    }

    TextView chip(String text, int color) {
        TextView t = tv(text, 12, color, true);
        GradientDrawable d = new GradientDrawable();
        d.setColor(0x00000000);
        d.setStroke(2, color);
        d.setCornerRadius(dp(22));
        t.setBackground(d);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(16), dp(8), dp(16), dp(8));
        return t;
    }

    TextView label(String text) {
        TextView t = tv(text, 13, MUT, false);
        t.setGravity(Gravity.END);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(18), 0, dp(8));
        t.setLayoutParams(lp);
        return t;
    }

    EditText box(String hint, int minLines) {
        EditText e = input(hint, false);
        e.setMinLines(minLines);
        e.setGravity(Gravity.TOP | Gravity.END);
        e.setBackground(round(CARD, 16));
        e.setPadding(dp(16), dp(14), dp(16), dp(14));
        return e;
    }

    LinearLayout bigCard() {
        LinearLayout c = card();
        c.setBackground(round(CARD, 24));
        c.setPadding(dp(20), dp(22), dp(20), dp(22));
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) c.getLayoutParams();
        lp.setMargins(0, 0, 0, dp(22));
        return c;
    }

    LinearLayout rowLtr() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    void addRight(LinearLayout col, TextView t, int weight) {
        t.setGravity(Gravity.END);
        if (weight > 0) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(dp(14), 0, 0, 0);
            t.setLayoutParams(lp);
        }
        col.addView(t);
    }

    LinearLayout rightColumn(String title, String sub) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(14), 0, 0, 0);
        col.setLayoutParams(lp);
        TextView t1 = tv(title, 18, TXT, true);
        t1.setGravity(Gravity.END);
        col.addView(t1);
        if (sub != null && !sub.isEmpty()) {
            TextView t2 = tv(sub, 12, MUT, false);
            t2.setGravity(Gravity.END);
            col.addView(t2);
        }
        return col;
    }

    void showHome() {
        clear();
        add(title("مصنع التطبيقات"));
        List<Store.App> apps = store.apps();
        if (apps.isEmpty()) {
            LinearLayout empty = bigCard();
            TextView e1 = tv("مفيش تطبيقات لسه", 17, TXT, true);
            e1.setGravity(Gravity.END);
            empty.addView(e1);
            TextView e2 = tv("دوس «+ تطبيق جديد» واكتب فكرتك، والمصنع يبنيها.", 13, MUT, false);
            e2.setGravity(Gravity.END);
            empty.addView(e2);
            add(empty);
        }
        for (final Store.App a : apps) {
            LinearLayout c = bigCard();
            LinearLayout row = rowLtr();
            row.addView(chip(a.statusLabel(), a.statusColor()));
            row.addView(rightColumn(a.name.isEmpty() ? "تطبيق بدون اسم" : a.name,
                    "بيلد " + a.buildNo + " · " + dateOf(a)));
            c.addView(row);
            c.setOnClickListener(v -> showApp(a.id));
            add(c);
        }
        addBottom(pill("+ تطبيق جديد", v -> showNewApp()));
        gap(6);
        add(ghost("الإعدادات", v -> showSettings()));
    }

    String dateOf(Store.App a) {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyy/MM/dd", java.util.Locale.US);
        return f.format(new java.util.Date(a.createdAt == 0 ? System.currentTimeMillis() : a.createdAt));
    }



    void showNewApp() {
        clear();
        add(title("تطبيق جديد"));
        add(label("الفكرة"));
        final EditText idea = box("لعبة إكس أو", 2);
        add(idea);
        add(label("التفاصيل"));
        final EditText details = box("تفاصيل إضافية (اختياري)", 4);
        add(details);
        add(label("الشكل"));
        final EditText style = box("غامق وبسيط", 1);
        style.setText("غامق وبسيط");
        add(style);
        add(label("المنصة"));
        final Spinner platform = spinner(new String[]{"تطبيق أندرويد", "تطبيق ويب"});
        add(platform);
        add(label("لغة واجهة التطبيق"));
        final Spinner lang = spinner(new String[]{"English", "العربية"});
        add(lang);

        addBottom(pill("ولّد وابني", v -> {
            String i = idea.getText().toString().trim();
            if (i.length() < 3) { toast("اكتب فكرة أطول شوية"); return; }
            Store.App a = new Store.App();
            a.name = i.length() > 40 ? i.substring(0, 40) : i;
            a.idea = i;
            a.details = details.getText().toString().trim();
            a.style = style.getText().toString().trim().isEmpty() ? "dark minimal" : style.getText().toString().trim();
            a.platform = platform.getSelectedItemPosition() == 0 ? "android" : "web";
            a.lang = (String) lang.getSelectedItem();
            a.status = "generating";
            store.save(a);
            showGenerating(a.id);
        }));
    }


    void showGenerating(final String id) {
        clear();
        final Store.App a = store.app(id);
        if (a == null) { showHome(); return; }
        add(tv(a.name, 20, TXT, true));
        add(tv("بيولّد المشروع بمفتاح Gemini بتاعك...", 13, MUT, false));
        final TextView log = tv("", 12, MUT, false);
        log.setTextIsSelectable(true);
        add(log);
        final TextView status = tv("", 13, YEL, true);
        add(status);

        final String key = Secrets.get(this, "gemini");
        final String model = store.model();
        pool.submit(() -> {
            try {
                String prompt = buildPrompt(a);
                Gemini.Res res = Gemini.generate(key, model, prompt, soFar -> ui(() -> {
                    int n = Math.min(soFar.length(), 1200);
                    log.setText(soFar.substring(0, n) + (soFar.length() > n ? "..." : ""));
                    status.setText("بيستقبل " + soFar.length() + " حرف");
                }));
                if (res.cut) {
                    final String tail0 = res.text.substring(Math.max(0, res.text.length() - 300));
                    a.status = "failed";
                    a.error = "الرد اتقطع (MAX_TOKENS) عند " + res.text.length() + " حرف، فمش هحاول أقراه.\n"
                            + "آخر 300 حرف:\n" + tail0;
                    store.save(a);
                    ui(() -> {
                        status.setTextColor(RED);
                        status.setText("الرد اتقطع من الموديل (MAX_TOKENS)");
                        log.setText(tail0);
                        add(ghost("انسخ آخر الرد", v -> copy(tail0)));
                        add(ghost("رجوع", v -> showApp(id)));
                    });
                    return;
                }
                JSONObject o = null;
                Exception first = null;
                try {
                    o = parseJson(res.text);
                } catch (Exception e) {
                    first = e;
                }
                if (o == null) {
                    final String head = res.text.substring(0, Math.min(300, res.text.length()));
                    ui(() -> {
                        status.setTextColor(YEL);
                        status.setText("الرد مش JSON واضح، بحاول تاني...");
                        log.setText(head);
                    });
                    Gemini.Res res2 = Gemini.generate(key, model,
                            prompt + "\n\nIMPORTANT: reply with ONE JSON object only. No markdown, no code fences, no text before or after it.",
                            soFar -> ui(() -> status.setText("محاولة تانية: " + soFar.length() + " حرف")));
                    try {
                        o = parseJson(res2.text);
                        res = res2;
                    } catch (Exception e) {
                        throw new Exception(msg(first) + "\n\nأول 300 حرف من الرد:\n"
                                + res.text.substring(0, Math.min(300, res.text.length())));
                    }
                }
                a.spec = o.optString("spec", "");
                JSONArray files = o.optJSONArray("files");
                if (files == null || files.length() == 0) throw new Exception("الموديل رجّع ملفات فاضية");
                a.files = Templates.applyTo(files, "android".equals(a.platform)).toString();
                a.status = "generated";
                a.error = res.cut ? "الرد اتقطع (MAX_TOKENS). جرّب فكرة أقصر." : "";
                store.save(a);
                ui(() -> {
                    showApp(id);
                    if (Secrets.get(this, "github") != null) {
                        toast("المشروع اتولد. بيبدأ الرفع والبناء...");
                        pushAndBuild(id);
                    } else {
                        toast("المشروع اتولد. حط توكن GitHub في الإعدادات عشان يتبني.");
                    }
                });
            } catch (Exception e) {
                a.status = "failed";
                a.error = msg(e);
                store.save(a);
                final String tail = a.error.length() > 300 ? a.error.substring(a.error.length() - 300) : a.error;
                ui(() -> {
                    status.setTextColor(RED);
                    status.setText(hintFor(msg(e)));
                    log.setText(msg(e));
                    add(ghost("انسخ الخطأ", v -> copy(tail)));
                    add(ghost("رجوع", v -> showApp(id)));
                });
            }
        });
    }

    String buildPrompt(Store.App a) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an app factory. Return ONLY strict JSON, no markdown fences, no commentary, in exactly this shape:\n");
        sb.append("{\"spec\":\"short description of the app\",\"files\":[{\"path\":\"relative/path\",\"content\":\"full file text\"}]}\n\n");
        sb.append("Rules:\n- Every file must be complete and runnable. No placeholders, no TODOs, no ellipses.\n");
        sb.append("- Code, identifiers and comments in English. All user-facing strings of the generated app in ").append(a.lang).append(".\n");
        sb.append("- Include README.md with build and install steps.\n");
        if ("android".equals(a.platform)) {
            sb.append("- The project must be a complete Android Gradle project: settings.gradle.kts, build.gradle.kts, app/build.gradle.kts, gradle.properties, gradle/wrapper/gradle-wrapper.properties, app/src/main/AndroidManifest.xml, sources under app/src/main/java, and res files (text XML only, no binary assets).\n");
            sb.append("- Include .github/workflows/build.yml: on push to main (and workflow_dispatch); runs-on ubuntu-latest; steps: actions/checkout@v4, actions/setup-java@v4 with temurin 17, gradle/actions/setup-gradle@v4, run `gradle wrapper --gradle-version 8.9` then `./gradlew assembleDebug --no-daemon`, then actions/upload-artifact@v4 with name app-debug, path app/build/outputs/apk/debug/*.apk, if-no-files-found: error.\n");
            sb.append("- It must compile on a clean ubuntu-latest runner with JDK 17. No signing config, debug build only. Use AGP and Gradle versions that are compatible with JDK 17.\n");
        } else {
            sb.append("- The project must be a complete static web app: index.html, styles.css, app.js and README.md, no build step, no external dependencies except free CDNs.\n");
        }
        sb.append("\nApp idea:\n").append(a.idea).append("\n");
        if (!a.details.isEmpty()) sb.append("\nExtra details:\n").append(a.details).append("\n");
        sb.append("\nStyle: ").append(a.style).append("\n");
        return sb.toString();
    }

    JSONObject parseJson(String text) throws Exception {
        int s = text.indexOf('{');
        if (s < 0) throw new Exception("مفيش { في الرد. أول 200 حرف: " + text.substring(0, Math.min(200, text.length())));
        JSONTokener tk = new JSONTokener(text.substring(s));
        Object value = tk.nextValue();
        if (!(value instanceof JSONObject)) throw new Exception("الرد مش JSON object (طلع " + (value == null ? "null" : value.getClass().getSimpleName()) + ")");
        return (JSONObject) value;
    }

    void setStatus(String text, int color) {
        ui(() -> {
            if (statusView != null) {
                statusView.setTextColor(color);
                statusView.setText(text);
            }
        });
    }

    void setDetail(String text) {
        ui(() -> {
            if (statusDetail != null) statusDetail.setText(text);
        });
    }

    LinearLayout stepCard(int n, String title, String sub, boolean done, String buttonText, View.OnClickListener l) {
        LinearLayout c = card();
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        TextView num = tv(String.valueOf(n), 14, 0xFF111111, true);
        num.setGravity(Gravity.CENTER);
        num.setBackground(round(done ? GREEN : YEL, 13));
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(dp(26), dp(26));
        np.setMargins(0, 0, dp(10), 0);
        num.setLayoutParams(np);
        head.addView(num);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(tv(title, 16, TXT, true));
        texts.addView(tv(sub, 12, MUT, false));
        head.addView(texts);
        c.addView(head);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bp.setMargins(0, dp(10), 0, 0);
        Button b = btn(buttonText, l);
        b.setLayoutParams(bp);
        c.addView(b);
        c.addView(tv(done ? "خلص ✓" : "مستني", 12, done ? GREEN : MUT, true));
        return c;
    }

    void showApp(final String id) {
        clear();
        final Store.App a = store.app(id);
        if (a == null) { showHome(); return; }
        add(title(a.name));

        LinearLayout st = bigCard();
        GradientDrawable sd = new GradientDrawable();
        sd.setColor(0xFF121214);
        sd.setStroke(2, YEL);
        sd.setCornerRadius(dp(20));
        st.setBackground(sd);
        TextView st1 = tv("الحالة: " + stateText(a), 16, YEL, true);
        st1.setGravity(Gravity.END);
        st.addView(st1);
        TextView st2 = tv(stateSub(a), 12, MUT, false);
        st2.setGravity(Gravity.END);
        st.addView(st2);
        statusView = st1;
        statusDetail = st2;
        add(st);

        LinearLayout s1 = bigCard();
        LinearLayout r1 = rowLtr();
        r1.addView(chip(a.repo.isEmpty() ? "مستني" : "خلص ✓", a.repo.isEmpty() ? MUT : GREEN));
        r1.addView(rightColumn("1. الرفع والبناء", a.repo.isEmpty() ? "لسه مترفعش" : a.repo));
        s1.addView(r1);
        s1.addView(ghost("ارفع وابن", v -> pushAndBuild(id)));
        final EditText existing = box("ريبو موجود عندك (owner/name) - اختياري", 1);
        existing.setText(a.repoOverride);
        s1.addView(existing);
        s1.addView(ghost("استخدم الريبو ده", v -> {
            Store.App cur = store.app(id);
            cur.repoOverride = existing.getText().toString().trim();
            store.save(cur);
            toast(cur.repoOverride.isEmpty() ? "هيعمل ريبو جديد" : "هيرفع على " + cur.repoOverride);
        }));
        add(s1);

        LinearLayout s2 = bigCard();
        LinearLayout r2 = rowLtr();
        r2.addView(chip(a.apkPath.isEmpty() ? "مستني" : "خلص ✓", a.apkPath.isEmpty() ? MUT : GREEN));
        r2.addView(rightColumn("2. تنزيل الـAPK", a.apkPath.isEmpty() ? "app-debug.apk" : "app-debug.apk محفوظ"));
        s2.addView(r2);
        s2.addView(ghost("نزّل الـAPK", v -> downloadApk(id)));
        add(s2);

        LinearLayout s3 = bigCard();
        LinearLayout r3 = rowLtr();
        r3.addView(chip(a.runUrl.isEmpty() ? "مستني" : "خلص ✓", a.runUrl.isEmpty() ? MUT : GREEN));
        r3.addView(rightColumn("3. حفظ اللينك", a.runUrl.isEmpty() ? "رابط الريبو" : a.runUrl));
        s3.addView(r3);
        s3.addView(ghost("انسخ لينك البناء", v -> {
            if (a.runUrl.isEmpty()) { toast("مفيش لينك لسه"); return; }
            copy(a.runUrl);
        }));
        if (!a.runUrl.isEmpty()) s3.addView(ghost("افتح صفحة البناء", v -> openUrl(a.runUrl)));
        s3.addView(ghost("تحديث الحالة", v -> refreshRun(id)));
        add(s3);

        add(ghost("الكود", v -> showCode(id)));

        if (!a.error.isEmpty()) {
            LinearLayout e = bigCard();
            TextView eh = tv("آخر خطأ", 14, RED, true);
            eh.setGravity(Gravity.END);
            e.addView(eh);
            TextView et = tv(a.error, 12, MUT, false);
            et.setGravity(Gravity.END);
            et.setTextIsSelectable(true);
            e.addView(et);
            e.addView(ghost("انسخ الخطأ", v -> copy(a.error)));
            add(e);
        }

        if (!a.apkPath.isEmpty()) {
            addBottom(pill("ثبّت التطبيق", v -> installApk(a.apkPath)));
        } else {
            addBottom(pill("تحديث الحالة", v -> refreshRun(id)));
        }
    }

    String stateText(Store.App a) {
        switch (a.status) {
            case "ready": return "الـAPK جاهز";
            case "building": return "بيتبني على GitHub";
            case "pushing": return "بيرفع على GitHub";
            case "generating": return "بيولّد المشروع";
            case "failed": return "فشل";
            case "generated": return "المشروع جاهز للنشر";
            default: return "مسودة";
        }
    }

    String stateSub(Store.App a) {
        int files = 0;
        try { files = new JSONArray(a.files).length(); } catch (Exception ignored) { }
        StringBuilder sb = new StringBuilder();
        sb.append(files).append(" ملفات");
        if (a.runNumber > 0) sb.append(" · Actions #").append(a.runNumber);
        if (!a.repo.isEmpty()) sb.append(" · ").append(a.repo);
        return sb.toString();
    }



    void showCode(final String id) {
        clear();
        final Store.App a = store.app(id);
        if (a == null) { showHome(); return; }
        add(tv("كود " + a.name, 20, TXT, true));
        add(tv("انسخ الملفات وابعتها لميوز أو أي builder.", 12, MUT, false));
        JSONArray files;
        try { files = new JSONArray(a.files); } catch (Exception e) { files = new JSONArray(); }
        final StringBuilder all = new StringBuilder();
        for (int i = 0; i < files.length(); i++) {
            JSONObject f = files.optJSONObject(i);
            if (f == null) continue;
            String path = f.optString("path");
            String content = f.optString("content");
            all.append("// ").append(path).append("\n").append(content).append("\n\n");
            LinearLayout c = card();
            c.addView(tv(path, 13, YEL, true));
            final String cc = content;
            c.addView(ghost("انسخ الملف", v -> copy(cc)));
            TextView code = tv(content.length() > 4000 ? content.substring(0, 4000) + "\n..." : content, 11, MUT, false);
            code.setTextIsSelectable(true);
            c.addView(code);
            add(c);
        }
        gap(8);
        add(btn("انسخ الكل", v -> copy(all.toString())));
        add(ghost("رجوع", v -> showApp(id)));
    }

    void copy(String s) {
        android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(android.content.ClipData.newPlainText("text", s));
        toast("اتنسخ");
    }

    void openUrl(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception e) { toast("مش قادر أفتح اللينك"); }
    }

    void pushAndBuild(final String id) {
        final String token = Secrets.get(this, "github");
        if (token == null || token.isEmpty()) {
            setStatus("مفيش توكن GitHub محفوظ", RED);
            setDetail("روح الإعدادات وحط توكن كلاسيكي بـrepo + workflow.");
            return;
        }
        final Store.App a = store.app(id);
        if (a == null) return;
        setStatus("ببدأ...", YEL);
        setDetail("");
        pool.submit(() -> {
            try {
                String login = GitHub.login(token);
                setStatus("متصل بجيتهاب: " + login, YEL);
                setDetail("HTTP 200 من GET /user");

                String full;
                if (!a.repoOverride.isEmpty()) {
                    full = a.repoOverride.trim();
                    JSONObject r = GitHub.repo(token, full);
                    a.repo = full;
                    a.repoUrl = r.optString("html_url", "https://github.com/" + full);
                } else {
                    if (a.repoName.isEmpty()) a.repoName = uniqueRepoName(a.name);
                    String[] repo = null;
                    String lastErr = "";
                    String base = a.repoName;
                    for (int attempt = 0; attempt < 3 && repo == null; attempt++) {
                        String name = attempt == 0 ? base : base + "-" + (attempt + 1);
                        setStatus("بيعمل ريبو: " + name, YEL);
                        try {
                            repo = GitHub.createRepo(token, name, a.spec.isEmpty() ? "Generated by App Factory" : a.spec);
                            a.repoName = name;
                        } catch (Exception e) {
                            lastErr = msg(e);
                            if (lastErr.contains("403")) {
                                a.status = "failed";
                                a.error = lastErr;
                                store.save(a);
                                final String err403 = lastErr;
                                ui(() -> {
                                    setStatus("مش مسموح للتوكن ينشئ ريبو", RED);
                                    setDetail(err403 + "\n\nالحل: توكن كلاسيكي بـrepo + workflow، أو حط اسم ريبو موجود في الخانة فوق.");
                                    showApp(id);
                                });
                                return;
                            }
                            if (!lastErr.contains("422")) throw e;
                        }
                    }
                    if (repo == null) throw new Exception(lastErr);
                    full = repo[0];
                    a.repo = full;
                    a.repoUrl = repo[1];
                }
                a.buildNo = a.buildNo + 1;
                a.status = "pushing";
                a.error = "";
                store.save(a);
                setStatus("الريبو جاهز", YEL);
                setDetail(a.repoUrl + "\nبيرفع الملفات...");

                JSONArray files = new JSONArray(a.files);
                String workflowPath = ".github/workflows/build.yml";
                String lastSha = "";
                int total = files.length();
                int done = 0;
                for (int pass = 0; pass < 2; pass++) {
                    for (int i = 0; i < total; i++) {
                        JSONObject f = files.optJSONObject(i);
                        if (f == null) continue;
                        String path = f.optString("path");
                        boolean isWf = workflowPath.equals(path);
                        if (pass == 0 && isWf) continue;
                        if (pass == 1 && !isWf) continue;
                        done++;
                        final int n = done;
                        setStatus("بيرفع " + n + " من " + total, YEL);
                        setDetail(path);
                        String sha = GitHub.putFile(token, full, path, f.optString("content"));
                        if (isWf) lastSha = sha;
                        else if (lastSha.isEmpty()) lastSha = sha;
                    }
                }
                final String headSha = lastSha;
                a.status = "building";
                store.save(a);

                setStatus("اترفع. بتأكد إن الـworkflow وصل...", YEL);
                setDetail("commit " + (headSha.isEmpty() ? "؟" : headSha.substring(0, Math.min(7, headSha.length()))));
                JSONObject wf = GitHub.workflows(token, full);
                if (wf.optInt("total_count") == 0) {
                    a.status = "failed";
                    a.error = "ملف .github/workflows/build.yml مش موجود في الريبو، فمش هتشتغل أي build.\n"
                            + "السبب الغالب إن التوكن ناقصه صلاحية workflow.\n"
                            + "توكن كلاسيكي: فعّل scope اسمه workflow. توكن fine-grained: Workflows = read/write.";
                    store.save(a);
                    ui(() -> { setStatus("الـworkflow ما وصلش", RED); setDetail(a.error); showApp(id); });
                    return;
                }

                for (int i = 0; i < 90; i++) {
                    Thread.sleep(10000);
                    JSONObject run = GitHub.runForSha(token, full, headSha);
                    if (run == null) {
                        final int secs = (i + 1) * 10;
                        setStatus("مستني run للـcommit ده (" + secs + " ثانية)", YEL);
                        setDetail("الـworkflow موجود، فغالباً في الطابور. لو فضل كده: شوف صفحة Actions.");
                        continue;
                    }
                    final long rid = run.optLong("id");
                    final int num = run.optInt("run_number");
                    final String st = run.optString("status");
                    final String cc = run.optString("conclusion");
                    final String html = run.optString("html_url");
                    a.runId = rid;
                    a.runNumber = num;
                    a.runUrl = html;
                    store.save(a);
                    setStatus("Actions #" + num + " — " + st + (cc.isEmpty() ? "" : " / " + cc),
                            "completed".equals(st) ? (cc.equals("success") ? GREEN : RED) : YEL);
                    setDetail(html);
                    if ("completed".equals(st)) {
                        if ("success".equals(cc)) {
                            a.status = "ready";
                            a.error = "";
                            store.save(a);
                            ui(() -> { setStatus("البناء نجح", GREEN); setDetail("دوس «نزّل الـAPK»."); showApp(id); });
                        } else {
                            a.status = "failed";
                            String log = GitHub.jobLog(token, full, rid);
                            a.error = "البناء فشل (" + cc + ")\n" + log;
                            store.save(a);
                            ui(() -> { setStatus("البناء فشل", RED); setDetail(a.error); showApp(id); });
                        }
                        return;
                    }
                }
                a.status = "failed";
                a.error = "البناء خد أكتر من 15 دقيقة. افتح صفحة البناء وشوف.";
                store.save(a);
                ui(() -> { setStatus("وقت أطول من المتوقع", RED); setDetail(a.error); showApp(id); });
            } catch (Exception e) {
                a.status = "failed";
                a.error = msg(e);
                store.save(a);
                ui(() -> {
                    setStatus(hintFor(a.error), RED);
                    setDetail(a.error);
                    showApp(id);
                });
            }
        });
    }

    String uniqueRepoName(String name) {
        String base = slug(name);
        String rnd = Long.toHexString(System.currentTimeMillis() & 0xfffff);
        return (base + "-" + rnd).toLowerCase();
    }



    void refreshRun(final String id) {
        final Store.App a = store.app(id);
        if (a == null || a.repo.isEmpty()) { setStatus("ارفع المشروع الأول.", RED); return; }
        final String token = Secrets.get(this, "github");
        if (token == null) { setStatus("مفيش توكن.", RED); return; }
        setStatus("بحدث الحالة...", YEL);
        pool.submit(() -> {
            try {
                JSONObject run = a.runId > 0 ? GitHub.run(token, a.repo, a.runId) : GitHub.latestRun(token, a.repo);
                if (run == null) { setStatus("مفيش run لسه.", YEL); return; }
                a.runId = run.optLong("id");
                a.runNumber = run.optInt("run_number");
                a.runUrl = run.optString("html_url");
                String st = run.optString("status");
                String cc = run.optString("conclusion");
                if ("completed".equals(st) && "success".equals(cc)) a.status = "ready";
                else if ("completed".equals(st)) a.status = "failed";
                else a.status = "building";
                store.save(a);
                ui(() -> {
                    setStatus("Actions #" + a.runNumber + " — " + st + (cc.isEmpty() ? "" : " / " + cc), a.statusColor());
                    showApp(id);
                });
            } catch (Exception e) {
                setStatus(hintFor(msg(e)) + "\n" + msg(e), RED);
            }
        });
    }


    void downloadApk(final String id) {
        final Store.App a = store.app(id);
        final String token = Secrets.get(this, "github");
        if (a == null || a.repo.isEmpty()) { setStatus("ارفع المشروع الأول.", RED); return; }
        if (token == null) { setStatus("مفيش توكن.", RED); return; }
        if (a.runId == 0) { setStatus("لسه مفيش run. دوس «تحديث الحالة».", YEL); return; }
        setStatus("بينزّل الـAPK...", YEL);
        pool.submit(() -> {
            try {
                JSONObject art = GitHub.artifact(token, a.repo, a.runId);
                if (art == null) throw new Exception("مفيش artifact لسه. استنى البناء يخلص.");
                String url = art.optString("archive_download_url");
                File zip = new File(getCacheDir(), "artifact.zip");
                GitHub.downloadZip(token, url, zip);
                File dir = new File(getExternalFilesDir(null), "apk");
                if (!dir.exists()) dir.mkdirs();
                File apk = null;
                ZipInputStream zin = new ZipInputStream(new java.io.FileInputStream(zip));
                ZipEntry en;
                byte[] buf = new byte[8192];
                while ((en = zin.getNextEntry()) != null) {
                    if (en.getName().endsWith(".apk")) {
                        apk = new File(dir, "app-" + id + ".apk");
                        FileOutputStream fo = new FileOutputStream(apk);
                        int n;
                        while ((n = zin.read(buf)) > 0) fo.write(buf, 0, n);
                        fo.close();
                        break;
                    }
                }
                zin.close();
                if (apk == null) throw new Exception("الـzip مكنش فيه APK.");
                a.apkPath = apk.getAbsolutePath();
                a.status = "ready";
                store.save(a);
                final long size = apk.length();
                ui(() -> {
                    setStatus("الـAPK نزل (" + (size / 1024) + " كيلوبايت). دوس «تثبيت الـAPK».", GREEN);
                    showApp(id);
                });
            } catch (Exception e) {
                ui(() -> setStatus(hintFor(msg(e)) + "\n" + msg(e), RED));
            }
        });
    }


    void installApk(String path) {
        try {
            Uri uri = new Uri.Builder().scheme("content").authority(ApkProvider.AUTH)
                    .appendPath("apk").appendQueryParameter("p", path).build();
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri, "application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            toast("مش قادر أفتح المثبّت. اسمح «تثبيت تطبيقات غير معروفة» للتطبيق ده.");
        }
    }

    String installedVersion() {
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            return pi.versionName + " (" + pi.versionCode + ")";
        } catch (Exception e) {
            return VERSION;
        }
    }

    String signingLine() {
        try {
            android.content.pm.Signature[] sigs = getPackageManager()
                    .getPackageInfo(getPackageName(), android.content.pm.PackageManager.GET_SIGNATURES).signatures;
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(sigs[0].toByteArray());
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 6; i++) sb.append(String.format("%02x", d[i]));
            return "SHA-256 " + sb + "…";
        } catch (Exception e) {
            return "غير معروف";
        }
    }

    void showSettings() {
        clear();
        add(tv("الإعدادات", 24, TXT, true));
        add(tv("الإصدار " + installedVersion(), 12, MUT, false));
        add(tv("التوقيع: " + signingLine(), 11, MUT, false));

        LinearLayout g = card();
        g.addView(tv("مفتاح Gemini", 16, TXT, true));
        g.addView(tv("من Google AI Studio (مجاني). المفتاح بيتخزن على تليفونك بس، ومش بيتبعت لأي حد غير جوجل.", 12, MUT, false));
        final EditText gem = input("AIza...", true);
        String saved = Secrets.get(this, "gemini");
        if (saved != null) gem.setText(saved);
        g.addView(gem);
        add(g);

        LinearLayout m = card();
        m.addView(tv("الموديل", 16, TXT, true));
        final Spinner modelSpinner = spinner(new String[]{store.model()});
        m.addView(modelSpinner);
        m.addView(ghost("تحديث الموديلات", v -> loadModels(gem.getText().toString().trim(), modelSpinner)));
        add(m);

        LinearLayout gh = card();
        gh.addView(tv("GitHub", 16, TXT, true));
        gh.addView(tv("اربط GitHub بتوكن شخصي. عشان يعمل ريبو جديد محتاج Administration write + Contents write + Workflows write (أو توكن كلاسيكي بـrepo + workflow). لو التوكن مش مسموح له ينشئ ريبو، حط اسم ريبو موجود في شاشة التطبيق.", 12, MUT, false));
        final EditText tok = input("ghp_... أو github_pat_...", true);
        String st = Secrets.get(this, "github");
        if (st != null) tok.setText(st);
        gh.addView(tok);
        final TextView ghStatus = tv("", 12, MUT, false);
        gh.addView(ghStatus);
        gh.addView(ghost("اختبر الاتصال", v -> {
            final String t = tok.getText().toString().trim();
            ghStatus.setTextColor(MUT);
            ghStatus.setText("بختبر...");
            pool.submit(() -> {
                try {
                    String login = GitHub.login(t);
                    ui(() -> { ghStatus.setTextColor(GREEN); ghStatus.setText("متصل: " + login); });
                } catch (Exception e) {
                    ui(() -> { ghStatus.setTextColor(RED); ghStatus.setText(hintFor(msg(e)) + "\n" + msg(e)); });
                }
            });
        }));
        add(gh);

        gap(10);
        add(btn("حفظ", v -> {
            String k = gem.getText().toString().trim();
            String t = tok.getText().toString().trim();
            if (!k.isEmpty()) Secrets.put(this, "gemini", k);
            if (!t.isEmpty()) Secrets.put(this, "github", t);
            store.setModel((String) modelSpinner.getSelectedItem());
            toast("اتحفظ");
            showHome();
        }));
        gap(6);
        add(ghost("مسح المفاتيح", v -> {
            Secrets.clearAll(this);
            gem.setText("");
            tok.setText("");
            toast("اتمسحت من التليفون");
        }));
        gap(6);
        add(ghost("رجوع", v -> showHome()));
    }

    void loadModels(final String key, final Spinner sp) {
        if (key.isEmpty()) { toast("حط المفتاح الأول"); return; }
        toast("بجيب الموديلات...");
        pool.submit(() -> {
            try {
                final List<String> ms = Gemini.models(key);
                if (ms.isEmpty()) throw new Exception("مفيش موديلات متاحة للمفتاح ده");
                ui(() -> {
                    ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, ms);
                    sp.setAdapter(ad);
                    int idx = ms.indexOf(store.model());
                    if (idx >= 0) sp.setSelection(idx);
                    toast(ms.size() + " موديل متاح");
                });
            } catch (Exception e) {
                ui(() -> toast(hintFor(msg(e))));
            }
        });
    }

    String slug(String name) {
        String s = name.toLowerCase();
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) sb.append(c);
            else if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '-') sb.append('-');
        }
        String out = sb.toString();
        while (out.endsWith("-")) out = out.substring(0, out.length() - 1);
        if (out.length() > 40) out = out.substring(0, 40);
        if (out.isEmpty()) out = "app";
        return out;
    }

    String msg(Throwable e) {
        String m = e.getMessage();
        return m == null || m.isEmpty() ? e.toString() : m;
    }

    String hintFor(String err) {
        if (err == null) return "";
        if (err.contains("401")) return "التوكن أو المفتاح غلط.";
        if (err.contains("403")) return "التوكن مش مسموح له بالعملية دي. لو المشكلة في إنشاء ريبو: حط اسم ريبو موجود في الخانة فوق، أو اعمل توكن كلاسيكي بصلاحيات repo + workflow.";
        if (err.contains("404")) return "الموديل أو الريبو مش موجود. جرّب تحديث الموديلات.";
        if (err.contains("429")) return "خلصت الحصة المجانية. استنى شوية.";
        if (err.contains("422")) return "جيتهاب رفض العملية. لو الرسالة فيها workflow: التوكن ناقصه صلاحية workflow (كلاسيكي: فعّل workflow، fine-grained: Workflows read/write). لو فيها name already exists: الاسم مستخدم، حط اسم ريبو موجود في الخانة.";
        if (err.contains("409")) return "الملف اتغير في نفس اللحظة. جرّب تاني.";
        if (err.contains("404")) return "الريبو أو الملف مش موجود. لو التوكن fine-grained متأكد إنه عامل access على الريبو ده.";
        if (err.toLowerCase().contains("unable to resolve host") || err.toLowerCase().contains("failed to connect"))
            return "مشكلة في النت.";
        return "اقرا نص الخطأ فوق بالظبط.";
    }
}
