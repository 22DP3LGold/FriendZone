package com.friendzone.app.games;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.friendzone.app.R;
import com.friendzone.app.adapters.MemoryCardAdapter;
import com.friendzone.app.databinding.FragmentGameMemoryMatchBinding;
import com.friendzone.app.models.MemoryCard;
import com.friendzone.app.vm.GameVM;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

/** Atmiņas kāršu spēle — 4×4 emocijzīmju kārtis; saskaņo pārus laikā; iesniedz rezultātu VM. */
@AndroidEntryPoint
public class MemoryMatchFragment extends Fragment {

    private FragmentGameMemoryMatchBinding b;
    private GameVM vm;
    private static final String KEY = "MEMORY_MATCH";
    private static final String[] EMO_NORMAL = {"🐶","🐱","🦊","🐸","🦁","🐯","🐨","🐼"};       // 4×4
    private static final String[] EMO_HARD   = {"🐶","🐱","🦊","🐸","🦁","🐯","🐨","🐼","🐮","🦄"}; // 4×5

    private boolean hardMode = false;
    private String[] currentEmo = EMO_NORMAL;

    private List<MemoryCard> cards = new ArrayList<>();
    private MemoryCardAdapter adapter;
    private CountDownTimer timer;
    private int first = -1, second = -1, pairs = 0, moves = 0, score = 0;
    private boolean checking = false;
    private long start = 0, remaining = 60_000;

    @Override
    public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentGameMemoryMatchBinding.inflate(i, c, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        vm = new ViewModelProvider(this).get(GameVM.class);
        
        b.toolbar.setNavigationOnClickListener(x -> requireActivity().getOnBackPressedDispatcher().onBackPressed());

        b.btnStartRestart.setOnClickListener(x -> startGame());
        b.btnDifficulty.setOnClickListener(x ->
            new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Grūtības pakāpe")
                .setItems(new String[]{"Normal (4×4)", "Hard (4×5)"}, (d, w) -> {
                    hardMode   = (w == 1);
                    currentEmo = hardMode ? EMO_HARD : EMO_NORMAL;
                    remaining  = hardMode ? 90_000 : 60_000;
                    b.btnDifficulty.setText(hardMode ? "Hard (4×5)" : "Normal (4×4)");
                    startGame();
                })
                .show());
        setupBoard();
        vm.result.observe(getViewLifecycleOwner(), r -> {
            if (r == null) return;
            StringBuilder sb = new StringBuilder("Punkti: +" + r.pointsEarned + "\n");
            if (r.isNewPersonalBest) sb.append("🏅 Jauns personīgo rekords!\n");
            if (!r.newAchievements.isEmpty()) {
                sb.append("\n🏆 Sasniegumi:\n");
                for (String a : r.newAchievements) sb.append("• ").append(a).append("\n");
            }
            if (!r.newFrames.isEmpty()) sb.append("\n🖼️ Jauns profila rāmis!");
            new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Rezultāti").setMessage(sb)
                .setPositiveButton("Labi", (d, w) -> vm.clearResult()).show();
        });
    }

    /** Izveido kāršu kopu pēc pašreizējās grūtības pakāpes un saista ar adapteri. */
    private void setupBoard() {
        List<String> p = new ArrayList<>();
        for (String e : currentEmo) { p.add(e); p.add(e); }
        Collections.shuffle(p);
        cards.clear();
        for (int i = 0; i < p.size(); i++) {
            MemoryCard c = new MemoryCard();
            c.id = i; c.emoji = p.get(i);
            cards.add(c);
        }
        adapter = new MemoryCardAdapter(cards, this::flip);
        // Hard: 4 kolonnas × 5 rindas (20 kārtis); Normal: 4×4 (16 kārtis)
        b.rvCards.setLayoutManager(new GridLayoutManager(requireContext(), 4));
        b.rvCards.setAdapter(adapter);
        hud();
    }

    /** Sāk jaunu spēli — atjauno tāfeli, atiestatītas skaitītājus, palaiž taimeris. */
    private void startGame() {
        setupBoard();
        first = -1; second = -1; pairs = 0; moves = 0; score = 0; checking = false;
        start = System.currentTimeMillis();
        b.btnStartRestart.setText("Restartēt");
        if (timer != null) timer.cancel();
        remaining = hardMode ? 90_000 : 60_000;
        timer = new CountDownTimer(remaining, 1000) {
            @Override public void onTick(long ms) {
                remaining = ms;
                long sc = ms / 1000;
                b.tvTimer.setText(String.format("%02d:%02d", sc / 60, sc % 60));
                if (ms < 10_000) b.tvTimer.setTextColor(requireContext().getColor(R.color.color_error));
            }
            @Override public void onFinish() { b.tvTimer.setText("00:00"); endGame(true); }
        }.start();
        hud();
    }

    private void flip(int pos) {
        if (checking) return;
        MemoryCard c = cards.get(pos);
        if (c.isFlipped || c.isMatched) return;
        c.isFlipped = true;
        adapter.notifyItemChanged(pos);
        RecyclerView.ViewHolder vh = b.rvCards.findViewHolderForAdapterPosition(pos);
        if (vh != null)
            vh.itemView.startAnimation(AnimationUtils.loadAnimation(requireContext(), R.anim.flip_in));
        moves++;
        if (first == -1) { first = pos; }
        else { second = pos; checking = true; check(); }
        hud();
    }

    private void check() {
        b.rvCards.postDelayed(() -> {
            if (!isAdded()) return;
            MemoryCard a = cards.get(first), bb = cards.get(second);
            if (a.emoji.equals(bb.emoji)) {
                a.isMatched = true; bb.isMatched = true; pairs++;
                score += Math.max(10, 20 - moves);
                if (pairs == currentEmo.length) {
                    score += (int)(remaining / 1000) * 2;
                    if (timer != null) timer.cancel();
                    b.rvCards.postDelayed(() -> endGame(false), 400);
                }
            } else {
                a.isFlipped = false; bb.isFlipped = false;
                score = Math.max(0, score - 1);
            }
            adapter.notifyItemChanged(first);
            adapter.notifyItemChanged(second);
            first = -1; second = -1; checking = false;
            hud();
        }, 600);
    }

    /** Beidz spēli — rāda rezultātu dialogu ar iesniegšanas un atkārtošanas pogām. */
    private void endGame(boolean timeout) {
        long dur = System.currentTimeMillis() - start;
        new MaterialAlertDialogBuilder(requireContext())
            .setTitle(timeout ? "Laiks beidzies! ⏰" : "Tu uzvarēji! 🎉")
            .setMessage("Rezultāts: " + score + "\nPāri: " + pairs + "/" + currentEmo.length + "\nGājieni: " + moves)
            .setPositiveButton("Iesniegt", (d, w) -> vm.submit(KEY, score, dur))
            .setNegativeButton("Spēlēt vēlreiz", (d, w) -> startGame())
            .setCancelable(false).show();
    }

    private void hud() {
        b.tvScore.setText("Rezultāts: " + score);
        b.tvMoves.setText("Gājieni: " + moves);
        b.tvPairs.setText("Pāri: " + pairs + "/" + currentEmo.length);
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) timer.cancel();
        b = null;
    }
}
