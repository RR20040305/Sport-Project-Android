package ru.mirea.sport.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.UserProfileResponse;
import ru.mirea.sport.android.net.ApiClient;
import ru.mirea.sport.android.security.TokenManager;

public class MainActivity extends AppCompatActivity {

    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tokenManager = TokenManager.getInstance(this);

        if (tokenManager.getAccessToken() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setupButtons();
        loadUserProfile();
    }

    private void setupButtons() {
        findViewById(R.id.btnBookings).setOnClickListener(v ->
                startActivity(new Intent(this, BookingsActivity.class)));

        findViewById(R.id.btnAnalytics).setOnClickListener(v ->
                startActivity(new Intent(this, AnalyticsActivity.class)));

        findViewById(R.id.btnFacilities).setOnClickListener(v ->
                startActivity(new Intent(this, FacilitiesActivity.class)));

        findViewById(R.id.btnUsers).setOnClickListener(v ->
                startActivity(new Intent(this, UsersActivity.class)));

        findViewById(R.id.btnAudit).setOnClickListener(v ->
                startActivity(new Intent(this, AuditActivity.class)));
        findViewById(R.id.btnChangePass).setOnClickListener(v ->
                startActivity(new Intent(this, ChangePasswordActivity.class)));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            tokenManager.clear();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void loadUserProfile() {
        ApiClient.api.getMe().enqueue(new Callback<UserProfileResponse>() {
            @Override
            public void onResponse(Call<UserProfileResponse> call, Response<UserProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserProfileResponse user = response.body();

                    ((TextView) findViewById(R.id.tvWelcome)).setText("Добро пожаловать, " + user.fullName);

                    if (user.roles != null && user.roles.contains("ROLE_ADMIN")) {
                        findViewById(R.id.btnUsers).setVisibility(View.VISIBLE);
                        findViewById(R.id.btnAudit).setVisibility(View.VISIBLE);
                    }
                } else if (response.code() == 401) {
                    tokenManager.clear();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                }
            }

            @Override
            public void onFailure(Call<UserProfileResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}