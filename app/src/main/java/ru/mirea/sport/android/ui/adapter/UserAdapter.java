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
import ru.mirea.sport.android.model.UserAdminResponse;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
    private final List<UserAdminResponse> users = new ArrayList<>();
    private final OnUserAction listener;

    public interface OnUserAction { void onResetPassword(UserAdminResponse user); }
    public UserAdapter(OnUserAction listener) { this.listener = listener; }

    public void setUsers(List<UserAdminResponse> newUsers) {
        users.clear();
        users.addAll(newUsers);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        UserAdminResponse u = users.get(position);
        h.tvEmail.setText(u.email);
        h.tvName.setText(u.fullName);
        h.tvRoles.setText(String.join(", ", u.roles));
        h.btnReset.setOnClickListener(v -> listener.onResetPassword(u));
    }

    @Override
    public int getItemCount() { return users.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmail, tvName, tvRoles;
        Button btnReset;
        ViewHolder(View v) {
            super(v);
            tvEmail = v.findViewById(R.id.tvUserEmail);
            tvName = v.findViewById(R.id.tvUserName);
            tvRoles = v.findViewById(R.id.tvUserRoles);
            btnReset = v.findViewById(R.id.btnResetPassword);
        }
    }
}