package ru.mirea.sport.android.security;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;

public class TokenManager {
    private static TokenManager instance;
    private String accessToken;
    private SharedPreferences securePrefs;

    private TokenManager(Context context) {
        try {
            String masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
            securePrefs = EncryptedSharedPreferences.create(
                    "secure_prefs",
                    masterKeyAlias,
                    context,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            e.printStackTrace();
            securePrefs = context.getSharedPreferences("fallback_prefs", Context.MODE_PRIVATE);
        }
    }

    public static synchronized TokenManager getInstance(Context context) {
        if (instance == null) {
            instance = new TokenManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveTokens(String access, String refresh) {
        this.accessToken = access;
        securePrefs.edit().putString("refresh_token", refresh).apply();
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return securePrefs.getString("refresh_token", null);
    }

    public void clear() {
        this.accessToken = null;
        securePrefs.edit().remove("refresh_token").apply();
    }
}