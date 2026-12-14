package ru.mirea.sport.android.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.AuditEventResponse;
import ru.mirea.sport.android.model.PageResponse;
import ru.mirea.sport.android.net.ApiClient;
import ru.mirea.sport.android.ui.adapter.AuditAdapter;

public class AuditActivity extends AppCompatActivity {
    private AuditAdapter adapter;
    private EditText etSearch;
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audit);
        setTitle("Журнал аудита");

        etSearch = findViewById(R.id.etAuditSearch);
        RecyclerView rv = findViewById(R.id.rvAudit);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AuditAdapter();
        rv.setAdapter(adapter);

        setupSearch();
        loadAudit("");
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                searchRunnable = () -> loadAudit(s.toString().trim());
                searchHandler.postDelayed(searchRunnable, 500);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadAudit(String search) {
        ApiClient.api.getAuditLog(search, 0).enqueue(new Callback<PageResponse<AuditEventResponse>>() {
            @Override
            public void onResponse(Call<PageResponse<AuditEventResponse>> call, Response<PageResponse<AuditEventResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setItems(response.body().content);
                }
            }
            @Override public void onFailure(Call<PageResponse<AuditEventResponse>> call, Throwable t) {}
        });
    }
}