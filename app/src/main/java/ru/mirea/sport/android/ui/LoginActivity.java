package ru.mirea.sport.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.AuthResponse;
import ru.mirea.sport.android.model.LoginRequest;
import ru.mirea.sport.android.model.RefreshRequest;
import ru.mirea.sport.android.net.ApiClient;
import ru.mirea.sport.android.security.TokenManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private ProgressBar progressBar;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ApiClient.init(this);
        tokenManager = TokenManager.getInstance(this);

        // Проверяем наличие Refresh-токена для автовхода
        if (tokenManager.getRefreshToken() != null) {
            attemptAutoLogin();
        } else {
            showLoginUI();
        }
    }

    private void attemptAutoLogin() {
        // Пока проверяем токен, показываем пустой экран с загрузкой
        setContentView(R.layout.activity_login);
        progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.VISIBLE);

        RefreshRequest req = new RefreshRequest(tokenManager.getRefreshToken());
        ApiClient.api.refresh(req).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Успешно обновили токен — идем в приложение
                    tokenManager.saveTokens(response.body().accessToken, response.body().refreshToken);
                    goToMain();
                } else {
                    // Refresh-токен протух или неверный
                    tokenManager.clear();
                    showLoginUI();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                // Нет интернета или сервер выключен
                Toast.makeText(LoginActivity.this, "Нет сети для автовхода", Toast.LENGTH_SHORT).show();
                showLoginUI();
            }
        });
    }

    private void showLoginUI() {
        setContentView(R.layout.activity_login);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);

        btnLogin.setOnClickListener(v -> doLogin());
    }

    private void doLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        LoginRequest request = new LoginRequest(email, password);

        ApiClient.api.login(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    tokenManager.saveTokens(response.body().accessToken, response.body().refreshToken);

                    if (response.body().passwordChangeRequired) {
                        Intent intent = new Intent(LoginActivity.this, ChangePasswordActivity.class);
                        intent.putExtra("is_forced", true);
                        startActivity(intent);
                        finish();
                    } else {
                        goToMain();
                    }
                } else {
                    btnLogin.setEnabled(true);
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(LoginActivity.this, "Неверный логин или пароль", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                btnLogin.setEnabled(true);
                progressBar.setVisibility(View.GONE);
                Toast.makeText(LoginActivity.this, "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void goToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}