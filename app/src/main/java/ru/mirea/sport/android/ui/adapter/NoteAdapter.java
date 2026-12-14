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
import ru.mirea.sport.android.model.NoteResponse;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.ViewHolder> {
    private final List<NoteResponse> notes = new ArrayList<>();

    public void setNotes(List<NoteResponse> newNotes) {
        notes.clear();
        notes.addAll(newNotes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NoteResponse n = notes.get(position);
        holder.tvAuthor.setText(n.authorName);
        holder.tvContent.setText(n.content);
        holder.tvTime.setText(n.createdAt.substring(0, 16).replace("T", " "));
    }

    @Override
    public int getItemCount() { return notes.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAuthor, tvContent, tvTime;
        ViewHolder(View v) {
            super(v);
            tvAuthor = v.findViewById(R.id.tvNoteAuthor);
            tvContent = v.findViewById(R.id.tvNoteContent);
            tvTime = v.findViewById(R.id.tvNoteTime);
        }
    }
}