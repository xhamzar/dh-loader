package id.dhloader;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import android.net.Uri;

public final class MainActivity extends Activity {
    private static final String MINECRAFT_PACKAGE = "com.mojang.minecraftpe";
    private static final int INK = Color.rgb(34, 43, 37);
    private static final int MUTED = Color.rgb(105, 116, 108);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(244, 246, 243));
        getWindow().setNavigationBarColor(Color.rgb(244, 246, 243));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        createInstanceFolders();
        showHome();
    }

    private void createInstanceFolders() {
        File root = new File(getFilesDir(), "instance");
        new File(root, "config").mkdirs();
        new File(root, "logs").mkdirs();
        new File(root, "mods").mkdirs();
    }

    private void showHome() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(24), dp(26), dp(24), dp(24));
        page.setBackgroundColor(Color.rgb(244, 246, 243));

        TextView eyebrow = label("MINECRAFT BEDROCK • ANDROID", 12, MUTED, true);
        page.addView(eyebrow);
        TextView title = label("DH Loader", 32, INK, true);
        title.setPadding(0, dp(10), 0, dp(5));
        page.addView(title);
        TextView subtitle = label("DH Horizon: resource pack levels 48 + native .so mandiri", 15, MUTED, false);
        page.addView(subtitle);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(17), dp(18), dp(17));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.WHITE); cardBg.setCornerRadius(dp(16));
        card.setBackground(cardBg);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.topMargin = dp(28);
        page.addView(card, cardLp);
        card.addView(label("STATUS MINECRAFT", 11, MUTED, true));
        card.addView(minecraftStatus());

        Button launch = new Button(this);
        launch.setText("Launch Minecraft");
        launch.setTextSize(16);
        launch.setTextColor(Color.WHITE);
        launch.setAllCaps(false);
        GradientDrawable buttonBg = new GradientDrawable();
        buttonBg.setColor(Color.rgb(49, 102, 72)); buttonBg.setCornerRadius(dp(12));
        launch.setBackground(buttonBg);
        launch.setPadding(dp(12), dp(5), dp(12), dp(5));
        LinearLayout.LayoutParams launchLp = new LinearLayout.LayoutParams(-1, dp(54));
        launchLp.topMargin = dp(18);
        page.addView(launch, launchLp);
        launch.setOnClickListener(v -> launchAll());

        Button pack = secondaryButton("Pasang ulang resource pack");
        page.addView(pack, buttonLp());
        pack.setOnClickListener(v -> openAsset("DH-RenderDistance48.mcpack"));

        Button so = secondaryButton("Ekspor native .so");
        page.addView(so, buttonLp());
        so.setOnClickListener(v -> openAsset("libdhhorizon-standalone.so"));

        LinearLayout instance = new LinearLayout(this);
        instance.setOrientation(LinearLayout.VERTICAL);
        instance.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable instanceBg = new GradientDrawable();
        instanceBg.setColor(Color.rgb(231, 237, 231)); instanceBg.setCornerRadius(dp(14));
        instance.setBackground(instanceBg);
        LinearLayout.LayoutParams instanceLp = new LinearLayout.LayoutParams(-1, -2);
        instanceLp.topMargin = dp(16);
        page.addView(instance, instanceLp);
        instance.addView(label("INSTANCE TERPISAH", 11, Color.rgb(53, 91, 67), true));
        TextView instanceText = label("Paket DH Horizon ada di dalam APK ini: resource pack levels [8,12,16,24,48] dan .so native mandiri probe+patch berpengaman anchor hamzar.", 13, INK, false);
        instanceText.setPadding(0, dp(7), 0, 0);
        instance.addView(instanceText);

        TextView note = label("Pencet Launch saja. Pertama kali pack dipasang ke Minecraft (aktifkan sekali di Global Resources + Vibrant Visuals), berikutnya Launch langsung masuk game.", 12, MUTED, false);
        note.setPadding(0, dp(18), 0, 0);
        page.addView(note);
        setContentView(page);
    }

    private View minecraftStatus() {
        TextView status = label("", 17, INK, true);
        status.setPadding(0, dp(8), 0, 0);
        try {
            PackageInfo info = getPackageManager().getPackageInfo(MINECRAFT_PACKAGE, 0);
            status.setText("Terpasang · versi " + info.versionName);
        } catch (PackageManager.NameNotFoundException e) {
            status.setText("Belum terpasang");
        }
        return status;
    }

    private void launchAll() {
        android.content.SharedPreferences prefs = getSharedPreferences("dh", MODE_PRIVATE);
        if (!prefs.getBoolean("packSent", false)) {
            prefs.edit().putBoolean("packSent", true).apply();
            Toast.makeText(this, "Memasang resource pack ke Minecraft. Aktifkan sekali di Global Resources, lalu kembali dan pencet Launch lagi.", Toast.LENGTH_LONG).show();
            openAsset("DH-RenderDistance48.mcpack");
            return;
        }
        launchMinecraft();
    }

    private void launchMinecraft() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(MINECRAFT_PACKAGE);
        if (launch == null) {
            Toast.makeText(this, "Minecraft tidak ditemukan atau tidak punya launcher intent.", Toast.LENGTH_LONG).show();
            return;
        }
        try { startActivity(launch); }
        catch (Exception e) { Toast.makeText(this, "Minecraft gagal dibuka: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
    }

    private LinearLayout.LayoutParams buttonLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(50));
        lp.topMargin = dp(10);
        return lp;
    }

    private Button secondaryButton(String text) {
        Button b = new Button(this);
        b.setText(text); b.setTextSize(15); b.setTextColor(INK); b.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE); bg.setCornerRadius(dp(12));
        b.setBackground(bg);
        return b;
    }

    private void openAsset(String name) {
        try {
            File dir = new File(getCacheDir(), "shared");
            dir.mkdirs();
            File out = new File(dir, name);
            try (InputStream in = getAssets().open(name); FileOutputStream os = new FileOutputStream(out)) {
                byte[] buf = new byte[8192]; int n;
                while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
            }
            Uri uri = Uri.parse("content://id.dhloader.files/" + name);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/octet-stream");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, name));
        } catch (Exception e) {
            Toast.makeText(this, "Gagal membuka " + name + ": " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private TextView label(String text, int sp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text); view.setTextSize(sp); view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
}
