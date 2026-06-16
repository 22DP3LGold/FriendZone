package com.friendzone.app.adapters;
import android.view.*;import android.widget.TextView;
import androidx.annotation.*;import androidx.recyclerview.widget.*;
import com.friendzone.app.R;import com.friendzone.app.db.UserEntity;

/** Administratora lietotāju adapteris — rāda katru lietotāju ar moderācijas darbībām. */
public class AdminUserAdapter extends ListAdapter<UserEntity, AdminUserAdapter.VH> {
    /** Vispārīgs atzvans lietotāja darbībām (bloķēt, atbloķēt, piešķirt u.c.). */
    public interface OnUser { void act(UserEntity u); }
    private final OnUser onBan, onUnban, onAch, onFrame, onPts, onMod;

    public AdminUserAdapter(OnUser ban, OnUser unban, OnUser ach, OnUser frame, OnUser pts, OnUser mod) {
        super(new DiffUtil.ItemCallback<UserEntity>() {
            @Override public boolean areItemsTheSame(@NonNull UserEntity a, @NonNull UserEntity b) { return a.firebaseUid.equals(b.firebaseUid); }
            @Override public boolean areContentsTheSame(@NonNull UserEntity a, @NonNull UserEntity b) { return a.isBanned==b.isBanned && a.totalPoints==b.totalPoints; }
        });
        this.onBan=ban; this.onUnban=unban; this.onAch=ach; this.onFrame=frame; this.onPts=pts; this.onMod=mod;
    }

    public static class VH extends RecyclerView.ViewHolder {
        public TextView tvName, tvRole, tvPoints, tvBanStatus;
        public View btnBan, btnUnban, btnAch, btnFrame, btnPts, btnMod;
        public VH(@NonNull View v) { super(v); tvName=v.findViewById(R.id.tvDisplayName); tvRole=v.findViewById(R.id.tvRole); tvPoints=v.findViewById(R.id.tvPoints); tvBanStatus=v.findViewById(R.id.tvBanStatus); btnBan=v.findViewById(R.id.btnBan); btnUnban=v.findViewById(R.id.btnUnban); btnAch=v.findViewById(R.id.btnGrantAchievement); btnFrame=v.findViewById(R.id.btnGrantFrame); btnPts=v.findViewById(R.id.btnAdjustPoints); btnMod=v.findViewById(R.id.btnPromote); }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_admin_user, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        UserEntity u = getItem(pos);
        h.tvName.setText(u.displayName); h.tvRole.setText(u.role); h.tvPoints.setText(u.totalPoints + " pts");
        h.tvBanStatus.setVisibility(u.isBanned ? View.VISIBLE : View.GONE);
        h.btnBan.setVisibility(u.isBanned ? View.GONE : View.VISIBLE);
        h.btnUnban.setVisibility(u.isBanned ? View.VISIBLE : View.GONE);
        h.btnBan.setOnClickListener(v -> onBan.act(u)); h.btnUnban.setOnClickListener(v -> onUnban.act(u));
        h.btnAch.setOnClickListener(v -> onAch.act(u)); h.btnFrame.setOnClickListener(v -> onFrame.act(u));
        h.btnPts.setOnClickListener(v -> onPts.act(u)); h.btnMod.setOnClickListener(v -> onMod.act(u));
    }
}
