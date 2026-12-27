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
        TextView subtitle = label("Launcher dasar untuk eksperimen Distant Horizons", 15, MUTED, false);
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
        launch.setOnClickListener(v -> launchMinecraft());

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
        TextView instanceText = label("Data DH Loader disimpan sendiri di penyimpanan privat aplikasi: files/instance/ (config, logs, mods). Belum mengubah data Minecraft.", 13, INK, false);
        instanceText.setPadding(0, dp(7), 0, 0);
        instance.addView(instanceText);

        TextView note = label("Tahap 1 hanya membuka Minecraft melalui intent launcher biasa. Belum ada injeksi atau pemuatan mod.", 12, MUTED, false);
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

    private void launchMinecraft() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(MINECRAFT_PACKAGE);
        if (launch == null) {
            Toast.makeText(this, "Minecraft tidak ditemukan atau tidak punya launcher intent.", Toast.LENGTH_LONG).show();
            return;
        }
        try { startActivity(launch); }
        catch (Exception e) { Toast.makeText(this, "Minecraft gagal dibuka: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
    }

    private TextView label(String text, int sp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text); view.setTextSize(sp); view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
}
