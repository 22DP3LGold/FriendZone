package com.friendzone.app.adapters;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.*;
import androidx.recyclerview.widget.*;
import com.friendzone.app.R;
import com.friendzone.app.db.StickerEntity;
import java.util.List;

/** Uzlīmju izvēlētāja adapteris — attēlo uzlīmes kā emoji režģī. */
public class StickerAdapter extends RecyclerView.Adapter<StickerAdapter.VH> {
    public interface OnPick { void pick(StickerEntity sticker); }

    private final List<StickerEntity> stickers;
    private final OnPick listener;

    public StickerAdapter(List<StickerEntity> stickers, OnPick listener) {
        this.stickers = stickers;
        this.listener = listener;
    }

    public static class VH extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvName;
        public VH(@NonNull View v) {
            super(v);
            tvEmoji = v.findViewById(R.id.tvEmoji);
            tvName  = v.findViewById(R.id.tvName);
        }
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sticker, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        StickerEntity s = stickers.get(pos);
        h.tvEmoji.setText(resNameToEmoji(s.resName));
        h.tvName.setText(s.name);
        h.itemView.setOnClickListener(v -> listener.pick(s));
    }

    @Override public int getItemCount() { return stickers.size(); }

    private static String resNameToEmoji(String resName) {
        if (resName == null) return "🎨";
        switch (resName) {
            // pack_default
            case "sticker_thumbs_up": return "👍";
            case "sticker_party":     return "🎉";
            case "sticker_laugh":     return "😂";
            case "sticker_heart":     return "❤️";
            case "sticker_wave":      return "👋";
            case "sticker_fire":      return "🔥";
            case "sticker_100":       return "💯";
            case "sticker_confetti":  return "🎊";
            // pack_brain
            case "sticker_brain":     return "🧠";
            case "sticker_bulb":      return "💡";
            case "sticker_book":      return "📖";
            case "sticker_star":      return "⭐";
            // pack_letters
            case "sticker_letter_a":  return "🔤";
            case "sticker_pen":       return "✏️";
            case "sticker_dict":      return "📖";
            case "sticker_trophy":    return "🏆";
            // pack_lightning
            case "sticker_lightning": return "⚡";
            case "sticker_rocket":    return "🚀";
            case "sticker_speed":     return "💨";
            case "sticker_bomb":      return "💣";
            // pack_friends
            case "sticker_hug":       return "🤗";
            case "sticker_highfive":  return "🙌";
            case "sticker_friends":   return "👥";
            case "sticker_party2":    return "🎊";
            // pack_fire
            case "sticker_flame":     return "🔥";
            case "sticker_hot":       return "🌡️";
            case "sticker_volcano":   return "🌋";
            case "sticker_torch":     return "🔦";
            // pack_map
            case "sticker_map":       return "🗺️";
            case "sticker_compass":   return "🧭";
            case "sticker_pin":       return "📍";
            case "sticker_adventure": return "🌄";
            // pack_premium_1
            case "sticker_diamond":   return "💎";
            case "sticker_crown":     return "👑";
            case "sticker_magic":     return "✨";
            case "sticker_vip":       return "🎖️";
            default:                  return "🎨";
        }
    }
}
