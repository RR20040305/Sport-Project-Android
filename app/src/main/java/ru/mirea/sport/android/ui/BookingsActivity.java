package ru.mirea.sport.android.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.BookingResponse;
import ru.mirea.sport.android.model.BulkRequest;
import ru.mirea.sport.android.model.BulkResult;
import ru.mirea.sport.android.model.CsvPreviewResponse;
import ru.mirea.sport.android.model.PageResponse;
import ru.mirea.sport.android.net.ApiClient;
import ru.mirea.sport.android.ui.adapter.BookingAdapter;

public class BookingsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BookingAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private EditText etSearch;
    private FloatingActionButton fabAdd;

    private LinearLayout bulkPanel;
    private TextView tvSelectedCount;

    private int currentPage = 0;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private String currentSearch = "";

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    private ActivityResultLauncher<Intent> exportLauncher;
    private ActivityResultLauncher<Intent> importLauncher;

    private final ExecutorService fileExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookings);

        initViews();
        setupFileLaunchers();
        setupRecyclerView();
        setupSearch();
        setupBulkPanel();
        setupFileButtons();

        swipeRefresh.setOnRefreshListener(() -> loadBookings(true));

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingFormActivity.class);
            startActivity(intent);
        });

        loadBookings(true);
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        etSearch = findViewById(R.id.etSearch);
        fabAdd = findViewById(R.id.fabAdd);
        bulkPanel = findViewById(R.id.bulkPanel);
        tvSelectedCount = findViewById(R.id.tvSelectedCount);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings(true);
    }

    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        adapter = new BookingAdapter(new BookingAdapter.OnBookingClickListener() {
            @Override
            public void onBookingClick(BookingResponse booking) {
                Intent intent = new Intent(BookingsActivity.this, BookingDetailActivity.class);
                intent.putExtra("booking_id", booking.id);
                startActivity(intent);
            }

            @Override
            public void onSelectionChanged(int count) {
                if (count > 0) {
                    bulkPanel.setVisibility(View.VISIBLE);
                    tvSelectedCount.setText("Выбрано: " + count);
                    fabAdd.setVisibility(View.GONE);
                } else {
                    bulkPanel.setVisibility(View.GONE);
                    fabAdd.setVisibility(View.VISIBLE);
                }
            }
        });
        recyclerView.setAdapter(adapter);

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView rv, int dx, int dy) {
                if (dy > 0 && !isLoading && !isLastPage) {
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int pastVisibleItems = layoutManager.findFirstVisibleItemPosition();

                    if ((visibleItemCount + pastVisibleItems) >= totalItemCount - 2) {
                        loadBookings(false);
                    }
                }
            }
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                searchRunnable = () -> {
                    currentSearch = s.toString().trim();
                    loadBookings(true);
                };
                searchHandler.postDelayed(searchRunnable, 500);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupBulkPanel() {
        findViewById(R.id.btnBulkClear).setOnClickListener(v -> adapter.clearSelection());

        findViewById(R.id.btnBulkArchive).setOnClickListener(v ->
                sendBulkRequest("ARCHIVE", null));

        findViewById(R.id.btnBulkRestore).setOnClickListener(v ->
                sendBulkRequest("RESTORE", null));

        findViewById(R.id.btnBulkStatus).setOnClickListener(v -> {
            String[] statuses = {"CREATED", "CONFIRMED", "COMPLETED", "CANCELLED"};
            new AlertDialog.Builder(this)
                    .setTitle("Выберите новый статус")
                    .setItems(statuses, (dialog, which) -> sendBulkRequest("CHANGE_STATUS", statuses[which]))
                    .show();
        });
    }

    private void sendBulkRequest(String action, String statusValue) {
        List<String> ids = adapter.getSelectedIds();
        if (ids.isEmpty()) return;

        BulkRequest req = new BulkRequest(ids, action, statusValue, null);

        ApiClient.api.processBulk(req).enqueue(new Callback<BulkResult>() {
            @Override
            public void onResponse(Call<BulkResult> call, Response<BulkResult> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(BookingsActivity.this,
                            "Успешно: " + response.body().successCount + ", Ошибок: " + response.body().errorCount,
                            Toast.LENGTH_LONG).show();
                    adapter.clearSelection();
                    loadBookings(true);
                }
            }
            @Override
            public void onFailure(Call<BulkResult> call, Throwable t) {
                Toast.makeText(BookingsActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupFileLaunchers() {
        exportLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Uri uri = result.getData().getData();
                if (uri != null) downloadCsv(uri);
            }
        });

        importLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Uri uri = result.getData().getData();
                if (uri != null) uploadCsv(uri);
            }
        });
    }

    private void setupFileButtons() {
        Button btnExport = findViewById(R.id.btnExport);
        Button btnImport = findViewById(R.id.btnImport);

        btnExport.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("text/csv");
            intent.putExtra(Intent.EXTRA_TITLE, "bookings.csv");
            exportLauncher.launch(intent);
        });

        btnImport.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*"); // Разрешаем выбрать любой файл (некоторые файловые менеджеры не дают выбрать csv напрямую)
            importLauncher.launch(intent);
        });
    }

    private void downloadCsv(Uri targetUri) {
        Toast.makeText(this, "Скачивание...", Toast.LENGTH_SHORT).show();
        ApiClient.api.exportBookings().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    fileExecutor.execute(() -> {
                        try (InputStream is = response.body().byteStream();
                             OutputStream os = getContentResolver().openOutputStream(targetUri)) {
                            byte[] buffer = new byte[4096];
                            int read;
                            while ((read = is.read(buffer)) != -1) {
                                os.write(buffer, 0, read);
                            }
                            runOnUiThread(() -> Toast.makeText(BookingsActivity.this, "Файл сохранен", Toast.LENGTH_SHORT).show());
                        } catch (Exception e) {
                            runOnUiThread(() -> Toast.makeText(BookingsActivity.this, "Ошибка записи", Toast.LENGTH_SHORT).show());
                        }
                    });
                }
            }
            @Override public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(BookingsActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void uploadCsv(Uri fileUri) {
        Toast.makeText(this, "Проверка файла...", Toast.LENGTH_SHORT).show();
        fileExecutor.execute(() -> {
            try {
                InputStream is = getContentResolver().openInputStream(fileUri);
                java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
                int nRead;
                byte[] data = new byte[16384];
                while ((nRead = is.read(data, 0, data.length)) != -1) {
                    buffer.write(data, 0, nRead);
                }
                byte[] bytes = buffer.toByteArray();

                RequestBody requestFile = RequestBody.create(MediaType.parse("text/csv"), bytes);
                MultipartBody.Part body = MultipartBody.Part.createFormData("file", "upload.csv", requestFile);

                ApiClient.api.previewImport(body).enqueue(new Callback<CsvPreviewResponse>() {
                    @Override
                    public void onResponse(Call<CsvPreviewResponse> call, Response<CsvPreviewResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            runOnUiThread(() -> showImportDialog(response.body(), body));
                        }
                    }
                    @Override public void onFailure(Call<CsvPreviewResponse> call, Throwable t) {
                        runOnUiThread(() -> Toast.makeText(BookingsActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show());
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(BookingsActivity.this, "Ошибка чтения файла", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void showImportDialog(CsvPreviewResponse preview, MultipartBody.Part body) {
        new AlertDialog.Builder(this)
                .setTitle("Импорт CSV")
                .setMessage("Валидных строк: " + preview.validCount + "\nОшибок: " + preview.errorCount + "\n\nПрименить импорт?")
                .setPositiveButton("Да", (d, w) -> applyImport(body))
                .setNegativeButton("Нет", null)
                .show();
    }

    private void applyImport(MultipartBody.Part body) {
        RequestBody mode = RequestBody.create(MediaType.parse("text/plain"), "ONLY_NEW");

        ApiClient.api.applyImport(body, mode).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(BookingsActivity.this, "Импорт завершен", Toast.LENGTH_SHORT).show();
                    loadBookings(true);
                } else {
                    Toast.makeText(BookingsActivity.this, "Ошибка импорта", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(BookingsActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadBookings(boolean reset) {
        if (isLoading) return;
        isLoading = true;

        if (reset) {
            currentPage = 0;
            isLastPage = false;
            if (!swipeRefresh.isRefreshing()) swipeRefresh.setRefreshing(true);
        }

        ApiClient.api.getBookings(currentSearch, currentPage).enqueue(new Callback<PageResponse<BookingResponse>>() {
            @Override
            public void onResponse(Call<PageResponse<BookingResponse>> call, Response<PageResponse<BookingResponse>> response) {
                isLoading = false;
                swipeRefresh.setRefreshing(false);

                if (response.isSuccessful() && response.body() != null) {
                    List<BookingResponse> items = response.body().content;

                    if (reset) {
                        adapter.setBookings(items);
                    } else {
                        adapter.addBookings(items);
                    }

                    if (items.isEmpty() || response.body().totalPages == currentPage + 1) {
                        isLastPage = true;
                    } else {
                        currentPage++;
                    }
                } else {
                    Toast.makeText(BookingsActivity.this, "Ошибка загрузки", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PageResponse<BookingResponse>> call, Throwable t) {
                isLoading = false;
                swipeRefresh.setRefreshing(false);
                Toast.makeText(BookingsActivity.this, "Сеть: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}