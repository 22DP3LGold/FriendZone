package com.friendzone.app.adapters;
import android.view.*;import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.*;import androidx.recyclerview.widget.*;
import com.bumptech.glide.Glide;
import com.friendzone.app.R;import com.friendzone.app.models.LeaderboardEntry;
import com.friendzone.app.util.ViewUtils;
import java.util.*;

/** Rezultātu tabulas adapteris — rāda rangu, vārdu, punktus un profila rāmi. */
public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.VH> {
    private List<LeaderboardEntry> entries = new ArrayList<>();

    public static class VH extends RecyclerView.ViewHolder {
        public TextView tvRank, tvName, tvScore, tvBadge;
        public ImageView ivAvatar, ivFrame;
        public VH(@NonNull View v) {
            super(v);
            tvRank=v.findViewById(R.id.tvRank);
            tvName=v.findViewById(R.id.tvPlayerName);
            tvScore=v.findViewById(R.id.tvScore);
            tvBadge=v.findViewById(R.id.tvRankBadge);
            ivAvatar=v.findViewById(R.id.ivAvatar);
            ivFrame=v.findViewById(R.id.ivFrame);
        }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_leaderboard_entry, p, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        LeaderboardEntry e = entries.get(pos);
        h.tvRank.setText("#" + e.rank);
        h.tvName.setText(e.displayName != null ? e.displayName + (e.isCurrentUser ? " (Tu)" : "") : e.userUid);
        h.tvScore.setText(e.score + " pts");
        h.tvBadge.setText(e.rank==1?"🥇":e.rank==2?"🥈":e.rank==3?"🥉":"");
        ViewUtils.applyFrame(h.ivFrame, e.activeFrameId);
        if (e.photoUrl != null && !e.photoUrl.isEmpty()) {
            Glide.with(h.ivAvatar.getContext())
                .load(e.photoUrl).circleCrop()
                .placeholder(R.drawable.ic_default_avatar)
                .error(R.drawable.ic_default_avatar)
                .into(h.ivAvatar);
        } else {
            h.ivAvatar.setImageResource(R.drawable.ic_default_avatar);
        }
    }

    @Override public int getItemCount() { return entries.size(); }

    public void setData(List<LeaderboardEntry> l) {
        entries = l != null ? l : new ArrayList<>();
        notifyDataSetChanged();
    }
}
