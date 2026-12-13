package com.example.utilityhub;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import java.io.InputStream;

public class MainActivity extends ComponentActivity {
    private static final String PREFS = "app_prefs";
    private static final String KEY_CUSTOM_THEME = "is_custom_theme";
    private static final String KEY_BACKGROUND_URI = "bg_uri";

    private final ActivityResultLauncher<Intent> settingsLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> { });

    private LinearLayout home;
    private boolean appliedCustomTheme;

    @Override
    public void onCreate(Bundle state) {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        appliedCustomTheme = prefs.getBoolean(KEY_CUSTOM_THEME, false);
        setTheme(appliedCustomTheme
                ? R.style.Theme_UtilityHub_Custom : R.style.Theme_UtilityHub);
        super.onCreate(state);

        home = Ui.root(this, "Utility Hub");
        home.addView(Ui.text(this, "Інструменти для щоденних завдань", 15, false), Ui.matchWrap());
        Ui.space(home, this, 18);

        Button settings = Ui.button(this, "Налаштування вигляду");
        home.addView(settings, Ui.matchWrap());
        settings.setOnClickListener(v -> settingsLauncher.launch(new Intent(this, SettingsActivity.class)));
        Ui.space(home, this, 12);

        Button currency = Ui.button(this, "◈   Конвертер валют\n     Демонстраційний модуль");
        currency.setEnabled(false);
        home.addView(currency, Ui.matchWrap());
        Ui.space(home, this, 12);

        Button passwords = Ui.button(this, "▣   Паролі\n     Захищене локальне сховище");
        home.addView(passwords, Ui.matchWrap());
        passwords.setOnClickListener(v -> startActivity(new Intent(this, UnlockActivity.class)));
        Ui.space(home, this, 18);

        TextView foot = Ui.text(this, "Модуль №2 · Працює офлайн", 13, false);
        foot.setTextColor(Ui.MUTED);
        home.addView(foot, Ui.matchWrap());
        setContentView(home);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (home == null) return;
        boolean customTheme = getSharedPreferences(PREFS, MODE_PRIVATE)
                .getBoolean(KEY_CUSTOM_THEME, false);
        if (customTheme != appliedCustomTheme) {
            recreate();
            return;
        }
        String uriText = getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_BACKGROUND_URI, null);
        if (uriText == null) {
            getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(appliedCustomTheme ? 0xFFE8F5E9 : android.graphics.Color.WHITE));
            home.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            return;
        }
        try {
            Drawable background = loadScaledBackground(Uri.parse(uriText));
            getWindow().setBackgroundDrawable(background);
            home.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        } catch (Exception e) {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove(KEY_BACKGROUND_URI).apply();
            getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(appliedCustomTheme ? 0xFFE8F5E9 : android.graphics.Color.WHITE));
            home.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            Ui.toast(this, "Не вдалося відкрити зображення. Фон скинуто.");
        }
    }

    private Drawable loadScaledBackground(Uri uri) throws Exception {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            if (stream == null) throw new IllegalStateException("Image stream is unavailable");
            BitmapFactory.decodeStream(stream, null, bounds);
        }

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int screenHeight = getResources().getDisplayMetrics().heightPixels;
        int sample = 1;
        while (bounds.outWidth / sample > screenWidth * 2 || bounds.outHeight / sample > screenHeight * 2) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        Bitmap bitmap;
        try (InputStream stream = getContentResolver().openInputStream(uri)) {
            if (stream == null) throw new IllegalStateException("Image stream is unavailable");
            bitmap = BitmapFactory.decodeStream(stream, null, options);
        }
        if (bitmap == null) throw new IllegalStateException("Unsupported image");
        BitmapDrawable drawable = new BitmapDrawable(getResources(), bitmap);
        drawable.setGravity(Gravity.CENTER);
        return drawable;
    }
}

