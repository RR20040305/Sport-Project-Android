package ru.mirea.sport.android.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.FacilityResponse;

public class FacilityAdapter extends RecyclerView.Adapter<FacilityAdapter.ViewHolder> {
    private final List<FacilityResponse> items = new ArrayList<>();
    private final OnFacilityAction listener;

    public interface OnFacilityAction {
        void onEdit(FacilityResponse facility);
        void onToggle(FacilityResponse facility);
    }

    public FacilityAdapter(OnFacilityAction listener) { this.listener = listener; }

    public void setItems(List<FacilityResponse> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_facility, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        FacilityResponse f = items.get(position);
        h.tvName.setText(f.name);
        h.tvDesc.setText(f.description);
        h.tvPrice.setText(f.pricePerHour + " ₽/час");
        // Визуально показываем статус
        h.btnToggle.setText(f.active ? "Отключить" : "Включить");

        h.btnEdit.setOnClickListener(v -> listener.onEdit(f));
        h.btnToggle.setOnClickListener(v -> listener.onToggle(f));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDesc, tvPrice;
        Button btnEdit, btnToggle;
        ViewHolder(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvFacilityName);
            tvDesc = v.findViewById(R.id.tvFacilityDesc);
            tvPrice = v.findViewById(R.id.tvFacilityPrice);
            btnEdit = v.findViewById(R.id.btnEditFacility);
            btnToggle = v.findViewById(R.id.btnToggleFacility);
        }
    }
}