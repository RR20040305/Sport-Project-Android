package ru.mirea.sport.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.FacilityResponse;
import ru.mirea.sport.android.net.ApiClient;
import ru.mirea.sport.android.ui.adapter.FacilityAdapter;

public class FacilitiesActivity extends AppCompatActivity {

    private FacilityAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_facilities);
        setTitle("Площадки");

        RecyclerView rv = findViewById(R.id.rvFacilities);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new FacilityAdapter(new FacilityAdapter.OnFacilityAction() {
            @Override
            public void onEdit(FacilityResponse facility) {
                Intent intent = new Intent(FacilitiesActivity.this, FacilityFormActivity.class);
                intent.putExtra("facility_id", facility.id);
                intent.putExtra("name", facility.name);
                intent.putExtra("desc", facility.description);
                intent.putExtra("price", facility.pricePerHour);
                intent.putExtra("active", facility.active);
                startActivity(intent);
            }

            @Override
            public void onToggle(FacilityResponse facility) {
                ApiClient.api.toggleFacility(facility.id).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        loadFacilities(); // Обновляем список
                    }
                    @Override public void onFailure(Call<Void> call, Throwable t) {}
                });
            }
        });
        rv.setAdapter(adapter);

        findViewById(R.id.fabAddFacility).setOnClickListener(v -> {
            startActivity(new Intent(this, FacilityFormActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFacilities();
    }

    private void loadFacilities() {
        ApiClient.api.getFacilities().enqueue(new Callback<List<FacilityResponse>>() {
            @Override
            public void onResponse(Call<List<FacilityResponse>> call, Response<List<FacilityResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setItems(response.body());
                }
            }
            @Override public void onFailure(Call<List<FacilityResponse>> call, Throwable t) {}
        });
    }
}