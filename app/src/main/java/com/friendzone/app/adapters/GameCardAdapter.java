package com.friendzone.app.adapters;
import android.view.*;import android.widget.TextView;
import androidx.annotation.*;import androidx.recyclerview.widget.*;
import com.friendzone.app.R;import com.friendzone.app.db.GameEntity;

/** Spēļu karšu adapteris — rāda spēles režģī ar statusu un bloķēšanas pārklājumu. */
public class GameCardAdapter extends ListAdapter<GameEntity, GameCardAdapter.VH> {
    /** Atzvans, ko izsauc, nospiežot uz spēles kartes. */
    public interface OnClick { void onClick(GameEntity game); }
    private final OnClick listener;

    public GameCardAdapter(OnClick listener) {
        super(new DiffUtil.ItemCallback<GameEntity>() {
            @Override public boolean areItemsTheSame(@NonNull GameEntity a, @NonNull GameEntity b) { return a.gameKey.equals(b.gameKey); }
            @Override public boolean areContentsTheSame(@NonNull GameEntity a, @NonNull GameEntity b) { return a.status.equals(b.status) && a.title.equals(b.title); }
        });
        this.listener = listener;
    }

    public static class VH extends RecyclerView.ViewHolder {
        public TextView tvTitle, tvStatus; public View lockOverlay;
        public VH(@NonNull View v) { super(v); tvTitle=v.findViewById(R.id.tvGameTitle); tvStatus=v.findViewById(R.id.tvGameStatus); lockOverlay=v.findViewById(R.id.lockOverlay); }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_game_card, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        GameEntity g = getItem(pos);
        h.tvTitle.setText(g.title);
        h.tvStatus.setText("available".equals(g.status) ? "Spied, lai spēlētu!" : "Drīzumā 🚧");
        h.lockOverlay.setVisibility("available".equals(g.status) ? View.GONE : View.VISIBLE);
        h.itemView.setOnClickListener(v -> listener.onClick(g));
    }
}
