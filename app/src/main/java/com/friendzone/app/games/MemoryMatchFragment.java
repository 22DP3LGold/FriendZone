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

@AndroidEntryPoint
public class MemoryMatchFragment extends Fragment {

    private FragmentGameMemoryMatchBinding b;
    private GameVM vm;
    private static final String KEY = "MEMORY_MATCH";
    private static final String[] EMO = {"🐶","🐱","🦊","🐸","🦁","🐯","🐨","🐼"};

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
        b.btnStartRestart.setOnClickListener(x -> startGame());
        b.btnDifficulty.setOnClickListener(x ->
            new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Difficulty")
                .setItems(new String[]{"Normal (4×4)", "Hard (4×5)"}, (d, w) -> {})
                .show());
        setupBoard();
        vm.result.observe(getViewLifecycleOwner(), r -> {
            if (r == null) return;
            StringBuilder sb = new StringBuilder("Points: +" + r.pointsEarned + "\n");
            if (r.isNewPersonalBest) sb.append("🏅 New Personal Best!\n");
            if (!r.newAchievements.isEmpty()) {
                sb.append("\n🏆 Achievements:\n");
                for (String a : r.newAchievements) sb.append("• ").append(a).append("\n");
            }
            if (!r.newFrames.isEmpty()) sb.append("\n🖼️ New Profile Frame!");
            new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Results").setMessage(sb)
                .setPositiveButton("OK", (d, w) -> vm.clearResult()).show();
        });
    }

    private void setupBoard() {
        List<String> p = new ArrayList<>();
        for (String e : EMO) { p.add(e); p.add(e); }
        Collections.shuffle(p);
        cards.clear();
        for (int i = 0; i < p.size(); i++) {
            MemoryCard c = new MemoryCard();
            c.id = i; c.emoji = p.get(i);
            cards.add(c);
        }
        adapter = new MemoryCardAdapter(cards, this::flip);
        b.rvCards.setLayoutManager(new GridLayoutManager(requireContext(), 4));
        b.rvCards.setAdapter(adapter);
        hud();
    }

    private void startGame() {
        setupBoard();
        first = -1; second = -1; pairs = 0; moves = 0; score = 0; checking = false;
        start = System.currentTimeMillis();
        b.btnStartRestart.setText("Restart");
        if (timer != null) timer.cancel();
        timer = new CountDownTimer(60_000, 1000) {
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
                if (pairs == EMO.length) {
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

    private void endGame(boolean timeout) {
        long dur = System.currentTimeMillis() - start;
        new MaterialAlertDialogBuilder(requireContext())
            .setTitle(timeout ? "Time's Up! ⏰" : "You Win! 🎉")
            .setMessage("Score: " + score + "\nPairs: " + pairs + "/" + EMO.length + "\nMoves: " + moves)
            .setPositiveButton("Submit", (d, w) -> vm.submit(KEY, score, dur))
            .setNegativeButton("Play Again", (d, w) -> startGame())
            .setCancelable(false).show();
    }

    private void hud() {
        b.tvScore.setText("Score: " + score);
        b.tvMoves.setText("Moves: " + moves);
        b.tvPairs.setText("Pairs: " + pairs + "/" + EMO.length);
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        if (timer != null) timer.cancel();
        b = null;
    }
}
