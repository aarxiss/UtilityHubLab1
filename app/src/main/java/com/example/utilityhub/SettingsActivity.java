package com.example.utilityhub;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class SettingsActivity extends ComponentActivity {
    private static final String PREFS = "app_prefs";
    private static final String KEY_CUSTOM_THEME = "is_custom_theme";
    private static final String KEY_BACKGROUND_URI = "bg_uri";

    private final ActivityResultLauncher<String[]> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::saveSelectedImage);

    @Override
    protected void onCreate(Bundle state) {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        setTheme(prefs.getBoolean(KEY_CUSTOM_THEME, false)
                ? R.style.Theme_UtilityHub_Custom : R.style.Theme_UtilityHub);
        super.onCreate(state);
        setContentView(R.layout.activity_settings);

        Button toggle = findViewById(R.id.btnToggleTheme);
        Button select = findViewById(R.id.btnSelectBackground);
        Button reset = findViewById(R.id.btnResetBackground);
        Button back = findViewById(R.id.btnBack);
        TextView themeState = findViewById(R.id.txtThemeState);
        TextView backgroundState = findViewById(R.id.txtBackgroundState);

        boolean isCustom = prefs.getBoolean(KEY_CUSTOM_THEME, false);
        themeState.setText("Поточна тема: " + (isCustom ? "альтернативна (зелена)" : "стандартна"));
        backgroundState.setText(prefs.contains(KEY_BACKGROUND_URI)
                ? "Фонове зображення вибрано" : "Фонове зображення не вибрано");

        toggle.setOnClickListener(v -> {
            boolean current = prefs.getBoolean(KEY_CUSTOM_THEME, false);
            prefs.edit().putBoolean(KEY_CUSTOM_THEME, !current).apply();
            themeState.setText("Поточна тема: " + (!current ? "альтернативна (зелена)" : "стандартна"));
            setTheme(!current ? R.style.Theme_UtilityHub_Custom : R.style.Theme_UtilityHub);
            recreate();
        });
        select.setOnClickListener(v -> imagePickerLauncher.launch(new String[]{"image/*"}));
        reset.setOnClickListener(v -> {
            String oldUri = prefs.getString(KEY_BACKGROUND_URI, null);
            if (oldUri != null) {
                try {
                    getContentResolver().releasePersistableUriPermission(
                            Uri.parse(oldUri), Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (SecurityException ignored) { }
            }
            prefs.edit().remove(KEY_BACKGROUND_URI).apply();
            backgroundState.setText("Фонове зображення не вибрано");
            Ui.toast(this, "Фон скинуто");
        });
        back.setOnClickListener(v -> finish());
    }

    private void saveSelectedImage(Uri uri) {
        if (uri == null) return;
        try {
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(KEY_BACKGROUND_URI, uri.toString()).apply();
            TextView backgroundState = findViewById(R.id.txtBackgroundState);
            backgroundState.setText("Фонове зображення вибрано");
            Ui.toast(this, "Фон успішно оновлено");
            setResult(RESULT_OK);
        } catch (SecurityException e) {
            Ui.toast(this, "Не вдалося зберегти доступ до файлу");
        }
    }
}
