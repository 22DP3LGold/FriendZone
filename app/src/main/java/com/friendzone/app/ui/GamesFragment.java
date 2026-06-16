package com.friendzone.app.ui;
import android.os.Bundle;import android.view.*;
import androidx.annotation.*;import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import com.friendzone.app.R;
import com.friendzone.app.adapters.GameCardAdapter;
import com.friendzone.app.databinding.FragmentGamesBinding;
import com.friendzone.app.db.GameEntity;
import com.friendzone.app.vm.GameVM;
import com.google.android.material.snackbar.Snackbar;
import dagger.hilt.android.AndroidEntryPoint;

/** Spēļu ekrāns — rāda pieejamās spēles 2 kolonnu režģī un ļauj iet uz rezultātu tabulu. */
@AndroidEntryPoint
public class GamesFragment extends Fragment {
    private FragmentGamesBinding b; private GameVM vm;

    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentGamesBinding.inflate(i, c, false); return b.getRoot();
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        vm = new ViewModelProvider(this).get(GameVM.class);
        GameCardAdapter adapter = new GameCardAdapter(this::go);
        b.rvGames.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        b.rvGames.setAdapter(adapter);
        vm.games.observe(getViewLifecycleOwner(), adapter::submitList);

        b.tvLeaderboardLink.setOnClickListener(view ->
                Navigation.findNavController(view).navigate(R.id.leaderboardFragment));
    }

    /** Navigē uz spēles fragmentu pēc gameKey; rāda paziņojumu, ja spēle nav pieejama. */
    private void go(GameEntity g) {
        if (!"available".equals(g.status)) {
            Snackbar.make(b.getRoot(), "🚧 Drīzumā!", Snackbar.LENGTH_SHORT).show(); return;
        }
        int dest;
        switch (g.gameKey) {
            case "MEMORY_MATCH":  dest = R.id.gameMemoryMatchFragment;  break;
            case "WORD_SCRAMBLE": dest = R.id.gameWordScrambleFragment; break;
            case "REACTION_TAP":  dest = R.id.gameReactionTapFragment;  break;
            case "TRIVIA_BLITZ":  dest = R.id.gameTriviaBlitzFragment;  break;
            case "SNAKE_ZONE":    dest = R.id.gameSnakeZoneFragment;    break;
            default: return;
        }
        Navigation.findNavController(b.getRoot()).navigate(dest);
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
