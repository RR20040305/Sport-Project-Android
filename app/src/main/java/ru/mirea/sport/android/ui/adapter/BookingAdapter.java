package ru.mirea.sport.android.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import ru.mirea.sport.android.R;
import ru.mirea.sport.android.model.BookingResponse;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.ViewHolder> {
    private final List<BookingResponse> bookings = new ArrayList<>();
    private final Set<String> selectedIds = new HashSet<>();
    private final OnBookingClickListener listener;

    public interface OnBookingClickListener {
        void onBookingClick(BookingResponse booking);
        void onSelectionChanged(int count);
    }

    public BookingAdapter(OnBookingClickListener listener) { this.listener = listener; }

    public void setBookings(List<BookingResponse> newBookings) {
        bookings.clear();
        bookings.addAll(newBookings);
        selectedIds.clear();
        listener.onSelectionChanged(0);
        notifyDataSetChanged();
    }

    public void addBookings(List<BookingResponse> moreBookings) {
        int start = bookings.size();
        bookings.addAll(moreBookings);
        notifyItemRangeInserted(start, moreBookings.size());
    }

    public List<String> getSelectedIds() {
        return new ArrayList<>(selectedIds);
    }

    public void clearSelection() {
        selectedIds.clear();
        listener.onSelectionChanged(0);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingResponse b = bookings.get(position);
        holder.tvCode.setText(b.bookingCode);
        holder.tvClient.setText(b.clientName + " (" + b.clientPhone + ")");
        holder.tvFacility.setText(b.facilityName);
        holder.tvTime.setText(b.startTime.substring(0, 16).replace("T", " "));
        holder.tvStatus.setText(b.status);
        holder.tvPrice.setText(b.totalPrice + " ₽");

        holder.cbSelect.setOnCheckedChangeListener(null);
        holder.cbSelect.setChecked(selectedIds.contains(b.id));
        holder.cbSelect.setOnCheckedChangeListener((v, isChecked) -> {
            if (isChecked) selectedIds.add(b.id);
            else selectedIds.remove(b.id);
            listener.onSelectionChanged(selectedIds.size());
        });

        holder.itemView.setOnClickListener(v -> listener.onBookingClick(b));
    }

    @Override
    public int getItemCount() { return bookings.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCode, tvClient, tvFacility, tvTime, tvStatus, tvPrice;
        CheckBox cbSelect;

        ViewHolder(View view) {
            super(view);
            tvCode = view.findViewById(R.id.tvBookingCode);
            tvClient = view.findViewById(R.id.tvClient);
            tvFacility = view.findViewById(R.id.tvFacility);
            tvTime = view.findViewById(R.id.tvTime);
            tvStatus = view.findViewById(R.id.tvStatus);
            tvPrice = view.findViewById(R.id.tvPrice);
            cbSelect = view.findViewById(R.id.cbSelect);
        }
    }
}