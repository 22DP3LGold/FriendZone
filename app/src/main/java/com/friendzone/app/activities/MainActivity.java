package com.friendzone.app.activities;

import android.content.Intent;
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

        NavHostFragment host = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (host == null) return;

        navController = host.getNavController();
        NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

        // Hide bottom nav inside full-screen game fragments
        navController.addOnDestinationChangedListener((ctrl, dest, args) -> {
            int id = dest.getId();
            boolean hideNav = id == R.id.gameMemoryMatchFragment
                           || id == R.id.gameWordScrambleFragment
                           || id == R.id.gameReactionTapFragment
                           || id == R.id.gameTriviaBlitzFragment
                           || id == R.id.gameSnakeZoneFragment;
            binding.bottomNavigation.setVisibility(hideNav ? View.GONE : View.VISIBLE);
        });

        // Notification badge on Profile tab
        viewModel.unread.observe(this, count -> {
            BadgeDrawable badge = binding.bottomNavigation.getOrCreateBadge(R.id.profileFragment);
            if (count != null && count > 0) {
                badge.setVisible(true);
                badge.setNumber(count);
            } else {
                badge.setVisible(false);
            }
        });

        // Show admin FAB only for admins/moderators
        viewModel.isAdmin.observe(this, isAdmin -> {
            binding.fabAdmin.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
            binding.fabAdmin.setOnClickListener(v ->
                startActivity(new Intent(this, AdminActivity.class)));
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }
}
