package com.friendzone.app.adapters;
import android.view.*;
import androidx.annotation.*;import androidx.recyclerview.widget.*;
import com.friendzone.app.R;import com.friendzone.app.models.FrameItem;

public class ProfileFrameAdapter extends ListAdapter<FrameItem, ProfileFrameAdapter.VH> {
    public interface OnSelect { void select(String frameId); }
    private final OnSelect listener;

    public ProfileFrameAdapter(OnSelect l) {
        super(new DiffUtil.ItemCallback<FrameItem>() {
            @Override public boolean areItemsTheSame(@NonNull FrameItem a, @NonNull FrameItem b) { return a.frame.frameId.equals(b.frame.frameId); }
            @Override public boolean areContentsTheSame(@NonNull FrameItem a, @NonNull FrameItem b) { return a.isUnlocked==b.isUnlocked && a.isActive==b.isActive; }
        });
        this.listener = l;
    }

    public static class VH extends RecyclerView.ViewHolder {
        public View lockOverlay, activeIndicator;
        public VH(@NonNull View v) { super(v); lockOverlay=v.findViewById(R.id.lockOverlay); activeIndicator=v.findViewById(R.id.activeIndicator); }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_profile_frame, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        FrameItem item = getItem(pos);
        h.lockOverlay.setVisibility(item.isUnlocked ? View.GONE : View.VISIBLE);
        h.activeIndicator.setVisibility(item.isActive ? View.VISIBLE : View.GONE);
        h.itemView.setAlpha(item.isUnlocked ? 1.0f : 0.4f);
        if (item.isUnlocked) h.itemView.setOnClickListener(v -> listener.select(item.frame.frameId));
    }
}
