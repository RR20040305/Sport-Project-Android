package ru.mirea.sport.android.ui;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.PageResponse;
import ru.mirea.sport.android.model.TemporaryPasswordResponse;
import ru.mirea.sport.android.model.UserAdminResponse;
import ru.mirea.sport.android.net.ApiClient;
import ru.mirea.sport.android.ui.adapter.UserAdapter;

public class UsersActivity extends AppCompatActivity {
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users);
        setTitle("Пользователи");

        RecyclerView rv = findViewById(R.id.rvUsers);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new UserAdapter(user -> resetPassword(user));
        rv.setAdapter(adapter);
        loadUsers();
    }

    private void loadUsers() {
        ApiClient.api.getUsers(0).enqueue(new Callback<PageResponse<UserAdminResponse>>() {
            @Override
            public void onResponse(Call<PageResponse<UserAdminResponse>> call, Response<PageResponse<UserAdminResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setUsers(response.body().content);
                }
            }
            @Override public void onFailure(Call<PageResponse<UserAdminResponse>> call, Throwable t) {}
        });
    }

    private void resetPassword(UserAdminResponse user) {
        new AlertDialog.Builder(this)
                .setTitle("Сброс пароля")
                .setMessage("Сбросить пароль для " + user.email + "?")
                .setPositiveButton("Да", (dialog, which) -> {
                    ApiClient.api.resetPassword(user.id).enqueue(new Callback<TemporaryPasswordResponse>() {
                        @Override
                        public void onResponse(Call<TemporaryPasswordResponse> call, Response<TemporaryPasswordResponse> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                new AlertDialog.Builder(UsersActivity.this)
                                        .setTitle("Новый пароль")
                                        .setMessage("Пароль для " + response.body().email + ":\n\n" + response.body().temporaryPassword)
                                        .setPositiveButton("ОК", null)
                                        .show();
                            }
                        }
                        @Override public void onFailure(Call<TemporaryPasswordResponse> call, Throwable t) {}
                    });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}