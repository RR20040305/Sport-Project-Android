package ru.mirea.sport.android.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.FacilityRequest;
import ru.mirea.sport.android.model.FacilityResponse;
import ru.mirea.sport.android.net.ApiClient;

public class FacilityFormActivity extends AppCompatActivity {

    private EditText etName, etDesc, etPrice;
    private CheckBox cbActive;
    private Button btnSave;

    private String facilityId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_facility_form);

        etName = findViewById(R.id.etFacilityName);
        etDesc = findViewById(R.id.etFacilityDesc);
        etPrice = findViewById(R.id.etFacilityPrice);
        cbActive = findViewById(R.id.cbFacilityActive);
        btnSave = findViewById(R.id.btnSaveFacility);

        facilityId = getIntent().getStringExtra("facility_id");
        if (facilityId != null) {
            setTitle("Редактирование площадки");
            etName.setText(getIntent().getStringExtra("name"));
            etDesc.setText(getIntent().getStringExtra("desc"));
            etPrice.setText(String.valueOf(getIntent().getDoubleExtra("price", 0.0)));
            cbActive.setChecked(getIntent().getBooleanExtra("active", true));
        } else {
            setTitle("Новая площадка");
        }

        btnSave.setOnClickListener(v -> saveFacility());
    }

    private void saveFacility() {
        String name = etName.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Заполните название и цену", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Неверный формат цены", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean active = cbActive.isChecked();
        FacilityRequest request = new FacilityRequest(name, desc, active, price);

        btnSave.setEnabled(false);

        Call<FacilityResponse> call;
        if (facilityId == null) {
            call = ApiClient.api.createFacility(request);
        } else {
            call = ApiClient.api.updateFacility(facilityId, request);
        }

        call.enqueue(new Callback<FacilityResponse>() {
            @Override
            public void onResponse(Call<FacilityResponse> call, Response<FacilityResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(FacilityFormActivity.this, "Сохранено", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    btnSave.setEnabled(true);
                    Toast.makeText(FacilityFormActivity.this, "Ошибка сервера", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<FacilityResponse> call, Throwable t) {
                btnSave.setEnabled(true);
                Toast.makeText(FacilityFormActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }
}