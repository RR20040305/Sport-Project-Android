package ru.mirea.sport.android.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.*;
import ru.mirea.sport.android.net.ApiClient;

public class BookingFormActivity extends AppCompatActivity {

    private Spinner spinnerFacility, spinnerStatus, spinnerPriority;
    private EditText etClientName, etClientPhone, etStartTime, etEndTime;
    private Button btnSave;

    private String bookingId = null;
    private Long currentVersion = null;

    private List<FacilityResponse> facilitiesList = new ArrayList<>();

    private final String[] statuses = {"CREATED", "CONFIRMED", "COMPLETED", "CANCELLED"};
    private final String[] priorities = {"LOW", "MEDIUM", "HIGH"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_form);

        initViews();
        setupSpinners();
        loadFacilities();

        bookingId = getIntent().getStringExtra("booking_id");
        if (bookingId != null) {
            setTitle("Редактирование брони");
            loadBookingForEdit();
        } else {
            setTitle("Новая бронь");
        }

        btnSave.setOnClickListener(v -> saveBooking());
    }

    private void initViews() {
        spinnerFacility = findViewById(R.id.spinnerFacility);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        etClientName = findViewById(R.id.etClientName);
        etClientPhone = findViewById(R.id.etClientPhone);
        etStartTime = findViewById(R.id.etStartTime);
        etEndTime = findViewById(R.id.etEndTime);
        btnSave = findViewById(R.id.btnSave);
    }

    private void setupSpinners() {
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, priorities);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);
    }

    private void loadFacilities() {
        ApiClient.api.getFacilities().enqueue(new Callback<List<FacilityResponse>>() {
            @Override
            public void onResponse(Call<List<FacilityResponse>> call, Response<List<FacilityResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    facilitiesList = response.body();
                    List<String> facilityNames = new ArrayList<>();
                    for (FacilityResponse f : facilitiesList) {
                        facilityNames.add(f.name);
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(BookingFormActivity.this, android.R.layout.simple_spinner_item, facilityNames);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerFacility.setAdapter(adapter);
                }
            }
            @Override
            public void onFailure(Call<List<FacilityResponse>> call, Throwable t) {}
        });
    }

    private void loadBookingForEdit() {
        ApiClient.api.getBookingById(bookingId).enqueue(new Callback<BookingResponse>() {
            @Override
            public void onResponse(Call<BookingResponse> call, Response<BookingResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BookingResponse b = response.body();
                    currentVersion = b.version;
                    etClientName.setText(b.clientName);
                    etClientPhone.setText(b.clientPhone);
                    etStartTime.setText(b.startTime);
                    etEndTime.setText(b.endTime);

                    for (int i = 0; i < statuses.length; i++) {
                        if (statuses[i].equals(b.status)) spinnerStatus.setSelection(i);
                    }
                    for (int i = 0; i < priorities.length; i++) {
                        if (priorities[i].equals(b.priorityLevel)) spinnerPriority.setSelection(i);
                    }

                    for (int i = 0; i < facilitiesList.size(); i++) {
                        if (facilitiesList.get(i).name.equals(b.facilityName)) {
                            spinnerFacility.setSelection(i);
                            break;
                        }
                    }
                }
            }
            @Override
            public void onFailure(Call<BookingResponse> call, Throwable t) {}
        });
    }

    private void saveBooking() {
        String name = etClientName.getText().toString().trim();
        String phone = etClientPhone.getText().toString().trim();
        String start = etStartTime.getText().toString().trim();
        String end = etEndTime.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || start.isEmpty() || end.isEmpty() || facilitiesList.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        String facilityId = facilitiesList.get(spinnerFacility.getSelectedItemPosition()).id;
        String status = statuses[spinnerStatus.getSelectedItemPosition()];
        String priority = priorities[spinnerPriority.getSelectedItemPosition()];

        if (start.length() == 16) start += ":00";
        if (end.length() == 16) end += ":00";

        BookingRequest request = new BookingRequest(facilityId, name, phone, start, end, status, false, priority, currentVersion);

        Call<BookingResponse> call;
        if (bookingId == null) {
            call = ApiClient.api.createBooking(request);
        } else {
            call = ApiClient.api.updateBooking(bookingId, request);
        }

        btnSave.setEnabled(false);
        call.enqueue(new Callback<BookingResponse>() {
            @Override
            public void onResponse(Call<BookingResponse> call, Response<BookingResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(BookingFormActivity.this, "Сохранено", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    btnSave.setEnabled(true);
                    Toast.makeText(BookingFormActivity.this, "Ошибка сервера (возможно, неверный формат даты)", Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(Call<BookingResponse> call, Throwable t) {
                btnSave.setEnabled(true);
                Toast.makeText(BookingFormActivity.this, "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}