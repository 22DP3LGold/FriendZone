package com.friendzone.app.adapters;
import android.view.*;import android.widget.TextView;
import androidx.annotation.*;import androidx.recyclerview.widget.*;
import com.friendzone.app.R;import com.friendzone.app.db.FriendEntity;

public class FriendRequestAdapter extends ListAdapter<FriendEntity, FriendRequestAdapter.VH> {
    public interface OnAccept  { void accept(FriendEntity r); }
    public interface OnDecline { void decline(FriendEntity r); }
    private final OnAccept onAccept; private final OnDecline onDecline;

    public FriendRequestAdapter(OnAccept a, OnDecline d) {
        super(new DiffUtil.ItemCallback<FriendEntity>() {
            @Override public boolean areItemsTheSame(@NonNull FriendEntity a, @NonNull FriendEntity b) { return a.requesterUid.equals(b.requesterUid); }
            @Override public boolean areContentsTheSame(@NonNull FriendEntity a, @NonNull FriendEntity b) { return a.status.equals(b.status); }
        });
        onAccept=a; onDecline=d;
    }

    public static class VH extends RecyclerView.ViewHolder {
        public TextView tvRequesterUid; public View btnAccept, btnDecline;
        public VH(@NonNull View v) { super(v); tvRequesterUid=v.findViewById(R.id.tvRequesterUid); btnAccept=v.findViewById(R.id.btnAccept); btnDecline=v.findViewById(R.id.btnDecline); }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_friend_request, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        FriendEntity r = getItem(pos);
        h.tvRequesterUid.setText(r.requesterUid);
        h.btnAccept.setOnClickListener(v -> onAccept.accept(r));
        h.btnDecline.setOnClickListener(v -> onDecline.decline(r));
    }
}
