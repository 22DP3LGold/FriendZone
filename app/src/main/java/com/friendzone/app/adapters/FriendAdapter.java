package com.friendzone.app.adapters;
import android.view.*;
import android.widget.TextView;
import android.widget.CompoundButton;
import androidx.appcompat.widget.SwitchCompat;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.friendzone.app.R;import com.friendzone.app.db.UserEntity;

public class FriendAdapter extends ListAdapter<UserEntity, FriendAdapter.VH> {
    public interface OnStickerClick   { void click(UserEntity u); }
    public interface OnLocationToggle { void toggle(UserEntity u, boolean on); }
    public interface OnRemove         { void remove(UserEntity u); }

    private final OnStickerClick   onSticker;
    private final OnLocationToggle onLocation;
    private final OnRemove         onRemove;

    public FriendAdapter(OnStickerClick s, OnLocationToggle l, OnRemove r) {
        super(new DiffUtil.ItemCallback<UserEntity>() {
            @Override public boolean areItemsTheSame(@NonNull UserEntity a, @NonNull UserEntity b) { return a.firebaseUid.equals(b.firebaseUid); }
            @Override public boolean areContentsTheSame(@NonNull UserEntity a, @NonNull UserEntity b) { return a.isOnline==b.isOnline && a.displayName.equals(b.displayName); }
        });
        onSticker=s; onLocation=l; onRemove=r;
    }

    public static class VH extends RecyclerView.ViewHolder {
        public TextView tvName, tvUsername; public View onlineIndicator, btnSticker, btnRemove; public SwitchCompat switchLocation;
        public VH(@NonNull View v) { super(v); tvName=v.findViewById(R.id.tvDisplayName); tvUsername=v.findViewById(R.id.tvUsername); onlineIndicator=v.findViewById(R.id.onlineIndicator); btnSticker=v.findViewById(R.id.btnSendSticker); switchLocation=v.findViewById(R.id.switchShareLocation); btnRemove=v.findViewById(R.id.btnRemove); }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_friend, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        UserEntity f = getItem(pos);
        h.tvName.setText(f.displayName);
        h.tvUsername.setText("@" + f.username);
        h.onlineIndicator.setVisibility(f.isOnline ? View.VISIBLE : View.INVISIBLE);
        h.btnSticker.setOnClickListener(v -> onSticker.click(f));
        h.switchLocation.setOnCheckedChangeListener((btn, on) -> onLocation.toggle(f, on));
        h.btnRemove.setOnClickListener(v -> onRemove.remove(f));
    }
}
