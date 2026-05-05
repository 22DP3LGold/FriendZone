package com.friendzone.app.ui;
import android.content.Intent; import android.os.Bundle; import android.view.*;
import androidx.annotation.*; import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import com.bumptech.glide.Glide;
import com.friendzone.app.activities.AuthActivity;
import com.friendzone.app.adapters.ProfileFrameAdapter;
import com.friendzone.app.databinding.FragmentProfileBinding;
import com.friendzone.app.vm.ProfileVM;
import dagger.hilt.android.AndroidEntryPoint;
import java.util.Locale;

@AndroidEntryPoint
public class ProfileFragment extends Fragment {
    private FragmentProfileBinding b; private ProfileVM vm;

    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentProfileBinding.inflate(i, c, false); return b.getRoot();
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        vm = new ViewModelProvider(this).get(ProfileVM.class);

        vm.user.observe(getViewLifecycleOwner(), u -> {
            if (u == null) return;
            b.tvDisplayName.setText(u.displayName);
            b.tvUsername.setText("@" + u.username);
            b.tvBio.setText(u.bio != null ? u.bio : "");
            b.tvPoints.setText(u.totalPoints + getString(com.friendzone.app.R.string.points_suffix));
            b.tvLevel.setText(getString(com.friendzone.app.R.string.level) + " " + u.level);
            if (u.photoUrl != null && !u.photoUrl.isEmpty())
                Glide.with(this).load(u.photoUrl).circleCrop().into(b.ivAvatar);
        });

        vm.streak.observe(getViewLifecycleOwner(), streak -> {
            if (streak != null)
                b.tvStreak.setText("🔥 " + streak.currentStreak + " " + getString(com.friendzone.app.R.string.day_streak));
        });

        vm.achCount.observe(getViewLifecycleOwner(), n ->
            b.tvAchievements.setText(n + " " + getString(com.friendzone.app.R.string.achievements_count)));

        // Distance section
        vm.distances.observe(getViewLifecycleOwner(), d -> {
            b.tvDistToday.setText(String.format(Locale.getDefault(), "%.1f km", d[0]));
            b.tvDistWeek.setText(String.format(Locale.getDefault(), "%.1f km", d[1]));
            b.tvDistMonth.setText(String.format(Locale.getDefault(), "%.1f km", d[2]));
        });

        ProfileFrameAdapter frameAdapter = new ProfileFrameAdapter(fid -> vm.setFrame(fid));
        b.rvFrames.setLayoutManager(new GridLayoutManager(requireContext(), 4));
        b.rvFrames.setAdapter(frameAdapter);
        vm.frames.observe(getViewLifecycleOwner(), frameAdapter::submitList);

        b.btnEditProfile.setOnClickListener(v2 -> { /* launch edit */ });
        b.btnSignOut.setOnClickListener(v2 -> {
            vm.signOut();
            startActivity(new Intent(requireActivity(), AuthActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
        });

        b.btnRefreshDist.setOnClickListener(v2 -> {
            if (vm.user.getValue() != null)
                vm.loadDistances(vm.user.getValue().firebaseUid);
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
