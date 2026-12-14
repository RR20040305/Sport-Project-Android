package ru.mirea.sport.android.ui;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.AnalyticsResponse;
import ru.mirea.sport.android.model.GroupCountDto;
import ru.mirea.sport.android.net.ApiClient;

public class AnalyticsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);
        setTitle("Аналитика");

        ApiClient.api.getAnalytics().enqueue(new Callback<AnalyticsResponse>() {
            @Override
            public void onResponse(Call<AnalyticsResponse> call, Response<AnalyticsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    displayAnalytics(response.body());
                }
            }
            @Override
            public void onFailure(Call<AnalyticsResponse> call, Throwable t) {
                Toast.makeText(AnalyticsActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayAnalytics(AnalyticsResponse data) {
        ((TextView) findViewById(R.id.tvTotal)).setText("Всего записей: " + data.totalCount);
        ((TextView) findViewById(R.id.tvActive)).setText("Активных: " + data.activeCount);
        ((TextView) findViewById(R.id.tvArchived)).setText("В архиве: " + data.archivedCount);
        ((TextView) findViewById(R.id.tvPaid)).setText("Оплачено: " + data.paidCount);
        ((TextView) findViewById(R.id.tvAvgPrice)).setText("Средняя цена: " + data.averagePrice + " ₽");

        fillGroup(findViewById(R.id.layoutByStatus), data.byStatus);
        fillGroup(findViewById(R.id.layoutByFacility), data.byFacility);
    }

    private void fillGroup(LinearLayout container, java.util.List<GroupCountDto> list) {
        container.removeAllViews();
        if (list != null) {
            for (GroupCountDto item : list) {
                TextView tv = new TextView(this);
                tv.setText(item.name + ": " + item.count);
                tv.setPadding(0, 8, 0, 8);
                container.addView(tv);
            }
        }
    }
}