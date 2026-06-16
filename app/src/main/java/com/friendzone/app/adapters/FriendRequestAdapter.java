package com.friendzone.app.adapters;
import android.view.*;import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.*;import androidx.recyclerview.widget.*;
import com.friendzone.app.R;import com.friendzone.app.db.FriendEntity;
import com.friendzone.app.db.UserEntity;
import com.friendzone.app.util.ViewUtils;

/** Draugu pieprasījumu adapteris — rāda gaidošos pieprasījumus ar pieņemšanas un noraidīšanas pogām. */
public class FriendRequestAdapter extends ListAdapter<UserEntity, FriendRequestAdapter.VH> {
    /** Atzvans pieprasījuma pieņemšanai. */
    public interface OnAccept  { void accept(UserEntity r); }
    /** Atzvans pieprasījuma noraidīšanai. */
    public interface OnDecline { void decline(UserEntity r); }
    private final OnAccept onAccept; private final OnDecline onDecline;

    public FriendRequestAdapter(OnAccept a, OnDecline d) {
        super(new DiffUtil.ItemCallback<UserEntity>() {
            @Override public boolean areItemsTheSame(@NonNull UserEntity a, @NonNull UserEntity b) { return a.firebaseUid.equals(b.firebaseUid); }
            @Override public boolean areContentsTheSame(@NonNull UserEntity a, @NonNull UserEntity b) { return a.displayName.equals(b.displayName); }
        });
        onAccept=a; onDecline=d;
    }

    public static class VH extends RecyclerView.ViewHolder {
        public TextView tvName; public View btnAccept, btnDecline;
        public ImageView ivFrame;
        public VH(@NonNull View v) { super(v); tvName=v.findViewById(R.id.tvRequesterUid); btnAccept=v.findViewById(R.id.btnAccept); btnDecline=v.findViewById(R.id.btnDecline); ivFrame=v.findViewById(R.id.ivFrame); }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_friend_request, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        UserEntity r = getItem(pos);
        h.tvName.setText(r.displayName != null ? r.displayName : r.username);
        ViewUtils.applyFrame(h.ivFrame, r.activeFrameId);
        h.btnAccept.setOnClickListener(v -> onAccept.accept(r));
        h.btnDecline.setOnClickListener(v -> onDecline.decline(r));
    }
}
