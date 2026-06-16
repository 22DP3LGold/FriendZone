package com.friendzone.app.adapters;
import android.view.*;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.*;import androidx.recyclerview.widget.*;
import com.friendzone.app.R;import com.friendzone.app.models.FrameItem;

/** Adapters profila rāmju režģim — rāda krāsainus gredzenus pēc retuma. */
public class ProfileFrameAdapter extends ListAdapter<FrameItem, ProfileFrameAdapter.VH> {

    /** Atzvans, ko izsauc, kad lietotājs noklikšķina uz atbloķēta rāmja. */
    public interface OnSelect { void select(String frameId); }
    private final OnSelect listener;

    public ProfileFrameAdapter(OnSelect l) {
        super(new DiffUtil.ItemCallback<FrameItem>() {
            // Salīdzina pēc ID — katram rāmim unikāls
            @Override public boolean areItemsTheSame(@NonNull FrameItem a, @NonNull FrameItem b) { return a.frame.frameId.equals(b.frame.frameId); }
            // Pārzīmē tikai tad, ja mainījās atbloķēšana vai aktīvais stāvoklis
            @Override public boolean areContentsTheSame(@NonNull FrameItem a, @NonNull FrameItem b) { return a.isUnlocked==b.isUnlocked && a.isActive==b.isActive; }
        });
        this.listener = l;
    }

    /** ViewHolder glabā atsauces uz visiem elementiem vienā rāmja šūnā. */
    public static class VH extends RecyclerView.ViewHolder {
        public ImageView ivFrame;        // krāsainais gredzens
        public TextView  tvRarity;       // retuma apzīmējums (COMMON / RARE / …)
        public View lockOverlay, activeIndicator, ivLockIcon;
        public VH(@NonNull View v) {
            super(v);
            ivFrame         = v.findViewById(R.id.ivFrame);
            tvRarity        = v.findViewById(R.id.tvRarity);
            lockOverlay     = v.findViewById(R.id.lockOverlay);
            ivLockIcon      = v.findViewById(R.id.ivLockIcon);
            activeIndicator = v.findViewById(R.id.activeIndicator);
        }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_profile_frame, p, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        FrameItem item = getItem(pos);

        // Izvēlās gredzena zīmējumu un apzīmējuma tekstu pēc rāmja retuma
        String rarity = item.frame.rarity != null ? item.frame.rarity : "common";
        switch (rarity) {
            case "legendary":
                // Leģendārs — zelta gredzens
                h.ivFrame.setImageResource(R.drawable.frame_ring_legendary);
                h.tvRarity.setText("✦ LEĢENDĀRS");
                h.tvRarity.setTextColor(0xFFFFD700);
                break;
            case "epic":
                // Episks — violets gredzens
                h.ivFrame.setImageResource(R.drawable.frame_ring_epic);
                h.tvRarity.setText("◆ EPISKS");
                h.tvRarity.setTextColor(0xFFCE93D8);
                break;
            case "rare":
                // Rets — zils gredzens
                h.ivFrame.setImageResource(R.drawable.frame_ring_rare);
                h.tvRarity.setText("▲ RETS");
                h.tvRarity.setTextColor(0xFF64B5F6);
                break;
            default:
                // Parasts — pelēks gredzens
                h.ivFrame.setImageResource(R.drawable.frame_ring_common);
                h.tvRarity.setText("PARASTS");
                h.tvRarity.setTextColor(0xFF888888);
                break;
        }

        // Bloķēts rāmis — daļēji caurspīdīgs ar slēdzenes ikonu
        h.lockOverlay.setVisibility(item.isUnlocked ? View.GONE : View.VISIBLE);
        h.ivLockIcon.setVisibility(item.isUnlocked ? View.GONE : View.VISIBLE);
        h.itemView.setAlpha(item.isUnlocked ? 1.0f : 0.4f);

        // Aktīvais rāmis — apmalē redzams zaļš/violets indikators
        h.activeIndicator.setVisibility(item.isActive ? View.VISIBLE : View.GONE);

        // Klikšķis iespējots tikai atbloķētiem rāmjiem
        if (item.isUnlocked) h.itemView.setOnClickListener(v -> listener.select(item.frame.frameId));
        else h.itemView.setOnClickListener(null);
    }
}
