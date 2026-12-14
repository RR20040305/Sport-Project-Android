package ru.mirea.sport.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.ChangePasswordRequest;
import ru.mirea.sport.android.net.ApiClient;

public class ChangePasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        boolean isForced = getIntent().getBooleanExtra("is_forced", false);
        if (isForced) {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(false);
                getSupportActionBar().setTitle("Смените временный пароль");
            }
        } else {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Смена пароля");
            }
        }

        EditText etOld = findViewById(R.id.etOldPass);
        EditText etNew = findViewById(R.id.etNewPass);
        Button btnSave = findViewById(R.id.btnChangePass);

        btnSave.setOnClickListener(v -> {
            String oldPass = etOld.getText().toString();
            String newPass = etNew.getText().toString();

            if (newPass.length() < 8) {
                Toast.makeText(this, "Пароль должен быть не менее 8 символов", Toast.LENGTH_SHORT).show();
                return;
            }

            ChangePasswordRequest req = new ChangePasswordRequest(oldPass, newPass);
            ApiClient.api.changePassword(req).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(ChangePasswordActivity.this, "Пароль изменен", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(ChangePasswordActivity.this, MainActivity.class));
                        finishAffinity();
                    } else {
                        Toast.makeText(ChangePasswordActivity.this, "Ошибка: неверный старый пароль", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(ChangePasswordActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}