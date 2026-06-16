package com.friendzone.app.activities;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.friendzone.app.R;
import com.friendzone.app.databinding.ActivityMainBinding;
import com.friendzone.app.vm.MainVM;
import com.google.android.material.badge.BadgeDrawable;

import dagger.hilt.android.AndroidEntryPoint;

/** Galvenā aktivitāte — satur apakšējo navigāciju un navigācijas grafiku. */
@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController       navController;
    private MainVM              viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding   = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(MainVM.class);

        // Iegūst navigācijas kontrolieri no NavHostFragment
        NavHostFragment host = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (host == null) return;

        navController = host.getNavController();
        NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

        // Klausās navigācijas izmaiņas: slēpj apakšējo joslu spēļu ekrānos
        // un atjaunina administratora pogas redzamību
        navController.addOnDestinationChangedListener((ctrl, dest, args) -> {
            int id = dest.getId();
            // Pilnekrāna spēļu laikā apakšējā navigācijas josla nav vajadzīga
            boolean hideNav = id == R.id.gameMemoryMatchFragment
                           || id == R.id.gameWordScrambleFragment
                           || id == R.id.gameReactionTapFragment
                           || id == R.id.gameTriviaBlitzFragment
                           || id == R.id.gameSnakeZoneFragment;
            binding.bottomNavigation.setVisibility(hideNav ? View.GONE : View.VISIBLE);
        });

        // Rāda neizlasīto paziņojumu skaitu uz profila cilnes
        viewModel.unread.observe(this, count -> {
            BadgeDrawable badge = binding.bottomNavigation.getOrCreateBadge(R.id.profileFragment);
            if (count != null && count > 0) {
                badge.setVisible(true);
                badge.setNumber(count);
            } else {
                badge.setVisible(false);
            }
        });

    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }
}
