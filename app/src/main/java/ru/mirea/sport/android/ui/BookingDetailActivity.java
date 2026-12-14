package ru.mirea.sport.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.BookingResponse;
import ru.mirea.sport.android.model.NoteRequest;
import ru.mirea.sport.android.model.NoteResponse;
import ru.mirea.sport.android.net.ApiClient;
import ru.mirea.sport.android.ui.adapter.NoteAdapter;

public class BookingDetailActivity extends AppCompatActivity {

    private String bookingId;
    private BookingResponse currentBooking;

    private TextView tvCode, tvClient, tvPhone, tvFacility, tvTime, tvPrice, tvStatus;
    private Button btnEdit, btnArchive, btnRestore, btnAddNote;
    private EditText etNewNote;
    private NoteAdapter noteAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_detail);

        bookingId = getIntent().getStringExtra("booking_id");

        initViews();
        loadNotes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooking();
    }

    private void initViews() {
        tvCode = findViewById(R.id.tvDetailCode);
        tvClient = findViewById(R.id.tvDetailClient);
        tvPhone = findViewById(R.id.tvDetailPhone);
        tvFacility = findViewById(R.id.tvDetailFacility);
        tvTime = findViewById(R.id.tvDetailTime);
        tvPrice = findViewById(R.id.tvDetailPrice);
        tvStatus = findViewById(R.id.tvDetailStatus);

        btnEdit = findViewById(R.id.btnEdit);
        btnArchive = findViewById(R.id.btnArchive);
        btnRestore = findViewById(R.id.btnRestore);
        btnAddNote = findViewById(R.id.btnAddNote);
        etNewNote = findViewById(R.id.etNewNote);

        RecyclerView rvNotes = findViewById(R.id.rvNotes);
        rvNotes.setLayoutManager(new LinearLayoutManager(this));
        noteAdapter = new NoteAdapter();
        rvNotes.setAdapter(noteAdapter);

        btnAddNote.setOnClickListener(v -> addNote());
        btnArchive.setOnClickListener(v -> archiveBooking());
        btnRestore.setOnClickListener(v -> restoreBooking());

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingFormActivity.class);
            intent.putExtra("booking_id", bookingId);
            startActivity(intent);
        });
    }

    private void loadBooking() {
        ApiClient.api.getBookingById(bookingId).enqueue(new Callback<BookingResponse>() {
            @Override
            public void onResponse(Call<BookingResponse> call, Response<BookingResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentBooking = response.body();
                    displayBooking();
                }
            }
            @Override
            public void onFailure(Call<BookingResponse> call, Throwable t) {}
        });
    }

    private void displayBooking() {
        tvCode.setText(currentBooking.bookingCode);
        tvClient.setText("Клиент: " + currentBooking.clientName);
        tvPhone.setText("Телефон: " + currentBooking.clientPhone);
        tvFacility.setText("Площадка: " + currentBooking.facilityName);
        tvTime.setText("Время: " + currentBooking.startTime.substring(0, 16).replace("T", " ") + " - " + currentBooking.endTime.substring(11, 16));
        tvPrice.setText("Цена: " + currentBooking.totalPrice + " ₽");
        tvStatus.setText("Статус: " + currentBooking.status);

        // Логика отображения кнопок
        if (currentBooking.archived) {
            btnArchive.setVisibility(View.GONE);
            btnEdit.setVisibility(View.GONE);
            btnRestore.setVisibility(View.VISIBLE);
        } else {
            btnArchive.setVisibility(View.VISIBLE);
            btnEdit.setVisibility(View.VISIBLE);
            btnRestore.setVisibility(View.GONE);
        }
    }

    private void archiveBooking() {
        ApiClient.api.deleteBooking(bookingId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(BookingDetailActivity.this, "Перемещено в архив", Toast.LENGTH_SHORT).show();
                    loadBooking();
                }
            }
            @Override public void onFailure(Call<Void> call, Throwable t) {}
        });
    }

    private void restoreBooking() {
        ApiClient.api.restoreBooking(bookingId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(BookingDetailActivity.this, "Восстановлено", Toast.LENGTH_SHORT).show();
                    loadBooking();
                }
            }
            @Override public void onFailure(Call<Void> call, Throwable t) {}
        });
    }

    private void loadNotes() {
        ApiClient.api.getNotes(bookingId).enqueue(new Callback<List<NoteResponse>>() {
            @Override
            public void onResponse(Call<List<NoteResponse>> call, Response<List<NoteResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    noteAdapter.setNotes(response.body());
                }
            }
            @Override public void onFailure(Call<List<NoteResponse>> call, Throwable t) {}
        });
    }

    private void addNote() {
        String text = etNewNote.getText().toString().trim();
        if (text.isEmpty()) return;

        NoteRequest req = new NoteRequest(text, false);
        ApiClient.api.createNote(bookingId, req).enqueue(new Callback<NoteResponse>() {
            @Override
            public void onResponse(Call<NoteResponse> call, Response<NoteResponse> response) {
                if (response.isSuccessful()) {
                    etNewNote.setText("");
                    loadNotes();
                }
            }
            @Override public void onFailure(Call<NoteResponse> call, Throwable t) {}
        });
    }
}