package com.friendzone.app.adapters;
import android.view.*;import android.widget.TextView;
import androidx.annotation.*;import androidx.recyclerview.widget.*;
import com.friendzone.app.R;import com.friendzone.app.models.AchievementItem;

/** Sasniegumu saraksta adapteris — rāda atbloķēšanas stāvokli un atlīdzības prasīšanas pogu. */
public class AchievementAdapter extends ListAdapter<AchievementItem, AchievementAdapter.VH> {
    /** Atzvans atlīdzības prasīšanai, kad lietotājs nospiež "Prasīt". */
    public interface OnClaim { void claim(AchievementItem item); }
    private final OnClaim listener;

    public AchievementAdapter(OnClaim listener) {
        super(new DiffUtil.ItemCallback<AchievementItem>() {
            @Override public boolean areItemsTheSame(@NonNull AchievementItem a, @NonNull AchievementItem b) { return a.achievement.achievementKey.equals(b.achievement.achievementKey); }
            @Override public boolean areContentsTheSame(@NonNull AchievementItem a, @NonNull AchievementItem b) { return a.isUnlocked==b.isUnlocked && a.rewardClaimed==b.rewardClaimed; }
        });
        this.listener = listener;
    }

    public static class VH extends RecyclerView.ViewHolder {
        public TextView tvTitle, tvDesc, tvReward; public View lockOverlay, btnClaim;
        public VH(@NonNull View v) { super(v); tvTitle=v.findViewById(R.id.tvTitle); tvDesc=v.findViewById(R.id.tvDescription); tvReward=v.findViewById(R.id.tvRewardType); lockOverlay=v.findViewById(R.id.lockOverlay); btnClaim=v.findViewById(R.id.btnClaim); }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_achievement, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        AchievementItem item = getItem(pos);
        h.tvTitle.setText(item.achievement.title);
        h.tvDesc.setText(item.achievement.description);
        h.lockOverlay.setVisibility(item.isUnlocked ? View.GONE : View.VISIBLE);
        h.itemView.setAlpha(item.isUnlocked ? 1.0f : 0.5f);
        String rw = "sticker_pack".equals(item.achievement.rewardType) ? "🎨 Uzlīmju pakete"
                  : "profile_frame".equals(item.achievement.rewardType) ? "🖼️ Rāmis"
                  : "points_bonus".equals(item.achievement.rewardType) ? "⭐ +"+item.achievement.rewardPoints+" pkt"
                  : "badge".equals(item.achievement.rewardType) ? "🏅 Žetons" : "";
        h.tvReward.setText(rw);
        h.tvReward.setVisibility(rw.isEmpty() ? View.GONE : View.VISIBLE);
        boolean show = item.isUnlocked && !item.rewardClaimed && !"none".equals(item.achievement.rewardType) && !"badge".equals(item.achievement.rewardType);
        h.btnClaim.setVisibility(show ? View.VISIBLE : View.GONE);
        h.btnClaim.setOnClickListener(v -> listener.claim(item));
    }
}
