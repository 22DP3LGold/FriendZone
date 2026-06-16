package com.friendzone.app.ui;

import android.os.Bundle;
import android.view.*;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.*;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.friendzone.app.R;
import com.friendzone.app.db.AppDatabase;
import com.friendzone.app.db.StickerEntity;

import java.util.List;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

/** Animēts dialogs, kas atklāj tikko atbloķētas uzlīmju paketes saturu. */
public class StickerPackRevealDialog extends DialogFragment {

    private static final String ARG_PACK_ID  = "packId";
    private static final String ARG_ACH_TITLE = "achTitle";

    private final CompositeDisposable bag = new CompositeDisposable();

    public static void show(FragmentManager fm, String packId, String achTitle) {
        StickerPackRevealDialog d = new StickerPackRevealDialog();
        Bundle args = new Bundle();
        args.putString(ARG_PACK_ID,   packId);
        args.putString(ARG_ACH_TITLE, achTitle);
        d.setArguments(args);
        d.show(fm, "sticker_reveal");
    }

    @Override public void onCreate(@Nullable Bundle s) {
        super.onCreate(s);
        setStyle(STYLE_NO_TITLE, com.google.android.material.R.style.ThemeOverlay_Material3_Dialog_Alert);
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_sticker_pack_reveal, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String packId   = requireArguments().getString(ARG_PACK_ID,   "");
        String achTitle = requireArguments().getString(ARG_ACH_TITLE, "");

        TextView tvPackTitle = view.findViewById(R.id.tvPackTitle);
        TextView tvAchTitle  = view.findViewById(R.id.tvAchTitle);
        RecyclerView rv      = view.findViewById(R.id.rvStickers);
        Button btnClose      = view.findViewById(R.id.btnClose);

        tvAchTitle.setText(achTitle);
        btnClose.setAlpha(0f);
        btnClose.setOnClickListener(v -> dismiss());

        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        AppDatabase db = AppDatabase.get(requireContext());

        // Ielādē paketes nosaukumu un uzlīmes paralēli
        bag.add(db.stickerDao().getPackById(packId)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(pack -> tvPackTitle.setText(pack.title),
                       err  -> tvPackTitle.setText(packId)));

        bag.add(db.stickerDao().getPackStickers(packId)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(stickers -> {
                rv.setAdapter(new StickerRevealAdapter(stickers));
                // Īsa aizkave, lai RecyclerView paspēj izkārtot bērnus
                rv.post(() -> animateIn(rv, btnClose));
            }, err -> btnClose.animate().alpha(1f).setDuration(200).start()));
    }

    /** Katru uzlīmju karti ievada ar palielināšanās animāciju pa vienu. */
    private void animateIn(RecyclerView rv, Button btnClose) {
        int count = rv.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = rv.getChildAt(i);
            if (child == null) continue;
            child.setScaleX(0f);
            child.setScaleY(0f);
            child.setAlpha(0f);
            boolean isLast = (i == count - 1);
            child.animate()
                 .scaleX(1f).scaleY(1f).alpha(1f)
                 .setDuration(380)
                 .setStartDelay(i * 110L)
                 .setInterpolator(new OvershootInterpolator(1.4f))
                 .withEndAction(isLast
                     ? () -> btnClose.animate().alpha(1f).setDuration(250).start()
                     : null)
                 .start();
        }
        if (count == 0) btnClose.animate().alpha(1f).setDuration(200).start();
    }

    @Override public void onDestroyView() { super.onDestroyView(); bag.dispose(); }

    // ── Iekšējais adapteris ───────────────────────────────────────────────────

    private static class StickerRevealAdapter
            extends RecyclerView.Adapter<StickerRevealAdapter.VH> {

        private final List<StickerEntity> items;
        StickerRevealAdapter(List<StickerEntity> items) { this.items = items; }

        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            View v = LayoutInflater.from(p.getContext())
                         .inflate(R.layout.item_sticker_reveal, p, false);
            return new VH(v);
        }

        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            StickerEntity s = items.get(pos);
            h.tvEmoji.setText(emojiFor(s.resName));
            h.tvName.setText(s.name);
        }

        @Override public int getItemCount() { return items.size(); }

        private static String emojiFor(String res) {
            if (res == null) return "🎨";
            if (res.contains("fire") || res.contains("flame")) return "🔥";
            if (res.contains("lightning") || res.contains("bolt") || res.contains("speed")) return "⚡";
            if (res.contains("brain"))    return "🧠";
            if (res.contains("bulb"))     return "💡";
            if (res.contains("book") || res.contains("dict")) return "📖";
            if (res.contains("trophy") || res.contains("champion")) return "🏆";
            if (res.contains("pen"))      return "✏️";
            if (res.contains("letter"))   return "🔤";
            if (res.contains("star"))     return "⭐";
            if (res.contains("rocket"))   return "🚀";
            if (res.contains("bomb"))     return "💣";
            if (res.contains("hot"))      return "🌡️";
            if (res.contains("volcano"))  return "🌋";
            if (res.contains("torch"))    return "🔦";
            if (res.contains("hug"))      return "🤗";
            if (res.contains("highfive")) return "🙌";
            if (res.contains("friends"))  return "👥";
            if (res.contains("party"))    return "🎉";
            if (res.contains("map"))      return "🗺️";
            if (res.contains("compass"))  return "🧭";
            if (res.contains("pin"))      return "📍";
            if (res.contains("adventure"))return "🌄";
            if (res.contains("diamond"))  return "💎";
            if (res.contains("crown"))    return "👑";
            if (res.contains("magic"))    return "✨";
            if (res.contains("vip"))      return "🎖️";
            if (res.contains("thumbs"))   return "👍";
            if (res.contains("laugh"))    return "😂";
            if (res.contains("heart"))    return "❤️";
            if (res.contains("wave"))     return "👋";
            if (res.contains("100"))      return "💯";
            if (res.contains("confetti")) return "🎊";
            return "🎨";
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvEmoji, tvName;
            VH(@NonNull View v) {
                super(v);
                tvEmoji = v.findViewById(R.id.tvEmoji);
                tvName  = v.findViewById(R.id.tvName);
            }
        }
    }
}
