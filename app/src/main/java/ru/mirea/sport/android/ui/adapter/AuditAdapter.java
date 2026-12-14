package ru.mirea.sport.android.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.AuditEventResponse;

public class AuditAdapter extends RecyclerView.Adapter<AuditAdapter.ViewHolder> {
    private final List<AuditEventResponse> items = new ArrayList<>();

    public void setItems(List<AuditEventResponse> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_audit, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        AuditEventResponse a = items.get(position);
        h.tvEvent.setText(a.eventType);
        h.tvDesc.setText(a.description);
        h.tvUser.setText("Пользователь: " + (a.userName != null ? a.userName : "Система"));
        if (a.createdAt != null) {
            h.tvTime.setText(a.createdAt.substring(0, 16).replace("T", " "));
        }
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEvent, tvDesc, tvUser, tvTime;
        ViewHolder(View v) {
            super(v);
            tvEvent = v.findViewById(R.id.tvAuditEvent);
            tvDesc = v.findViewById(R.id.tvAuditDesc);
            tvUser = v.findViewById(R.id.tvAuditUser);
            tvTime = v.findViewById(R.id.tvAuditTime);
        }
    }
}