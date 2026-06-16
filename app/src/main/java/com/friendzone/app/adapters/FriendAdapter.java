package com.friendzone.app.adapters;
import android.view.*;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.CompoundButton;
import androidx.appcompat.widget.SwitchCompat;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.friendzone.app.R;
import com.friendzone.app.db.UserEntity;
import com.friendzone.app.util.ViewUtils;

/** Draugu saraksta adapteris — rāda tiešsaistes statusu, uzlīmju sūtīšanu un atrašanās vietas slēdzi. */
public class FriendAdapter extends ListAdapter<UserEntity, FriendAdapter.VH> {
    /** Atzvans uzlīmju sūtīšanas pogai. */
    public interface OnStickerClick   { void click(UserEntity u); }
    /** Atzvans atrašanās vietas koplietošanas slēdzim. */
    public interface OnLocationToggle { void toggle(UserEntity u, boolean on); }
    /** Atzvans drauga noņemšanas pogai. */
    public interface OnRemove         { void remove(UserEntity u); }

    private final OnStickerClick   onSticker;
    private final OnLocationToggle onLocation;
    private final OnRemove         onRemove;

    public FriendAdapter(OnStickerClick s, OnLocationToggle l, OnRemove r) {
        super(new DiffUtil.ItemCallback<UserEntity>() {
            @Override public boolean areItemsTheSame(@NonNull UserEntity a, @NonNull UserEntity b) { return a.firebaseUid.equals(b.firebaseUid); }
            @Override public boolean areContentsTheSame(@NonNull UserEntity a, @NonNull UserEntity b) {
                return a.isOnline == b.isOnline
                    && a.displayName.equals(b.displayName)
                    && (a.activeFrameId == null ? "" : a.activeFrameId).equals(b.activeFrameId == null ? "" : b.activeFrameId)
                    && (a.photoUrl == null ? "" : a.photoUrl).equals(b.photoUrl == null ? "" : b.photoUrl);
            }
        });
        onSticker=s; onLocation=l; onRemove=r;
    }

    public static class VH extends RecyclerView.ViewHolder {
        public TextView tvName, tvUsername;
        public View onlineIndicator, btnSticker, btnRemove;
        public SwitchCompat switchLocation;
        public ImageView ivAvatar, ivFrame;
        public VH(@NonNull View v) {
            super(v);
            tvName          = v.findViewById(R.id.tvDisplayName);
            tvUsername      = v.findViewById(R.id.tvUsername);
            onlineIndicator = v.findViewById(R.id.onlineIndicator);
            btnSticker      = v.findViewById(R.id.btnSendSticker);
            switchLocation  = v.findViewById(R.id.switchShareLocation);
            btnRemove       = v.findViewById(R.id.btnRemove);
            ivAvatar        = v.findViewById(R.id.ivAvatar);
            ivFrame         = v.findViewById(R.id.ivFrame);
        }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_friend, p, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        UserEntity f = getItem(pos);
        h.tvName.setText(f.displayName);
        h.tvUsername.setText("@" + f.username);
        h.onlineIndicator.setVisibility(f.isOnline ? View.VISIBLE : View.INVISIBLE);
        ViewUtils.applyFrame(h.ivFrame, f.activeFrameId);

        // Profila attēls
        if (f.photoUrl != null && !f.photoUrl.isEmpty()) {
            Glide.with(h.ivAvatar.getContext())
                .load(f.photoUrl)
                .circleCrop()
                .placeholder(R.drawable.ic_default_avatar)
                .error(R.drawable.ic_default_avatar)
                .into(h.ivAvatar);
        } else {
            h.ivAvatar.setImageResource(R.drawable.ic_default_avatar);
        }

        h.btnSticker.setOnClickListener(v -> onSticker.click(f));
        h.switchLocation.setOnCheckedChangeListener(null);
        h.switchLocation.setChecked(f.locationSharingEnabled);
        h.switchLocation.setOnCheckedChangeListener((btn, on) -> onLocation.toggle(f, on));
        h.btnRemove.setOnClickListener(v -> onRemove.remove(f));
    }
}
