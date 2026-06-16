package com.friendzone.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.friendzone.app.R;
import com.friendzone.app.db.UserEntity;
import com.friendzone.app.util.ViewUtils;
import com.google.android.material.button.MaterialButton;

public class UserSearchAdapter extends ListAdapter<UserEntity, UserSearchAdapter.VH> {
    public interface OnSendRequest { void send(UserEntity u); }
    private final OnSendRequest onSend;

    public UserSearchAdapter(OnSendRequest onSend) {
        super(new DiffUtil.ItemCallback<UserEntity>() {
            @Override public boolean areItemsTheSame(@NonNull UserEntity a, @NonNull UserEntity b) { return a.firebaseUid.equals(b.firebaseUid); }
            @Override public boolean areContentsTheSame(@NonNull UserEntity a, @NonNull UserEntity b) { return a.username.equals(b.username) && a.displayName.equals(b.displayName) && (a.activeFrameId == null ? "" : a.activeFrameId).equals(b.activeFrameId == null ? "" : b.activeFrameId); }
        });
        this.onSend = onSend;
    }

    public static class VH extends RecyclerView.ViewHolder {
        public TextView tvName, tvUsername;
        public ImageView ivFrame;
        public MaterialButton btnSend;
        public VH(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tvDisplayName);
            tvUsername = v.findViewById(R.id.tvUsername);
            ivFrame = v.findViewById(R.id.ivFrame);
            btnSend = v.findViewById(R.id.btnSendRequest);
        }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_user_search, p, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        UserEntity u = getItem(pos);
        h.tvName.setText(u.displayName);
        h.tvUsername.setText("@" + u.username);
        ViewUtils.applyFrame(h.ivFrame, u.activeFrameId);
        h.btnSend.setOnClickListener(v -> onSend.send(u));
    }
}
