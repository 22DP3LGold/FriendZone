package com.friendzone.app.adapters;
import android.view.*;import android.widget.TextView;
import androidx.annotation.*;import androidx.recyclerview.widget.*;
import com.friendzone.app.R;import com.friendzone.app.db.GameScoreEntity;import com.friendzone.app.models.LeaderboardEntry;
import java.util.*;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.VH> {
    private List<LeaderboardEntry> entries = new ArrayList<>();
    private List<GameScoreEntity>  scores  = new ArrayList<>();

    public static class VH extends RecyclerView.ViewHolder {
        public TextView tvRank, tvName, tvScore, tvBadge;
        public VH(@NonNull View v) { super(v); tvRank=v.findViewById(R.id.tvRank); tvName=v.findViewById(R.id.tvPlayerName); tvScore=v.findViewById(R.id.tvScore); tvBadge=v.findViewById(R.id.tvRankBadge); }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_leaderboard_entry, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        if (!entries.isEmpty()) {
            LeaderboardEntry e = entries.get(pos);
            h.tvRank.setText("#" + e.rank);
            h.tvName.setText(e.displayName + (e.isCurrentUser ? " (You)" : ""));
            h.tvScore.setText(e.score + " pts");
            h.tvBadge.setText(e.rank==1?"🥇":e.rank==2?"🥈":e.rank==3?"🥉":"");
        } else if (!scores.isEmpty()) {
            GameScoreEntity s = scores.get(pos);
            h.tvRank.setText("#" + (pos + 1));
            h.tvName.setText(s.userUid);
            h.tvScore.setText(s.score + " pts");
            h.tvBadge.setText(pos==0?"🥇":pos==1?"🥈":pos==2?"🥉":"");
        }
    }
    @Override public int getItemCount() { return !entries.isEmpty() ? entries.size() : scores.size(); }
    public void setFriendData(List<LeaderboardEntry> l) { entries=l!=null?l:new ArrayList<>(); scores.clear(); notifyDataSetChanged(); }
    public void setScoreData(List<GameScoreEntity> l) { scores=l!=null?l:new ArrayList<>(); entries.clear(); notifyDataSetChanged(); }
}
