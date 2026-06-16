package com.friendzone.app.adapters;
import android.view.*;import android.widget.TextView;
import androidx.annotation.*;import androidx.recyclerview.widget.*;
import com.friendzone.app.R;import com.friendzone.app.models.MemoryCard;
import java.util.List;

/** Atmiņas kāršu adapteris — rāda kāršu priekšpusi/aizmuguri un apstrādā klikšķu notikumus. */
public class MemoryCardAdapter extends RecyclerView.Adapter<MemoryCardAdapter.VH> {
    /** Atzvans, ko izsauc, nospiežot uz neatbilstošas kārts. */
    public interface OnClick { void onClick(int position); }
    private final List<MemoryCard> cards; private final OnClick listener;

    public MemoryCardAdapter(List<MemoryCard> cards, OnClick listener) { this.cards=cards; this.listener=listener; }

    public static class VH extends RecyclerView.ViewHolder {
        public TextView tvFront; public View cardBack;
        public VH(@NonNull View v) { super(v); tvFront=v.findViewById(R.id.tvCardFront); cardBack=v.findViewById(R.id.cardBack); }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_memory_card, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        MemoryCard c = cards.get(pos);
        h.tvFront.setText(c.emoji);
        h.tvFront.setVisibility((c.isFlipped || c.isMatched) ? View.VISIBLE : View.INVISIBLE);
        h.cardBack.setVisibility((!c.isFlipped && !c.isMatched) ? View.VISIBLE : View.INVISIBLE);
        h.itemView.setAlpha(c.isMatched ? 0.4f : 1.0f);
        h.itemView.setOnClickListener(v -> { if (!c.isMatched) listener.onClick(pos); });
    }
    @Override public int getItemCount() { return cards.size(); }
}
