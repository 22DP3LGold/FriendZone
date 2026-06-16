package com.friendzone.app.ui;
import android.os.Bundle;import android.view.*;
import androidx.annotation.*;import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;import androidx.recyclerview.widget.LinearLayoutManager;
import com.friendzone.app.adapters.AchievementAdapter;
import com.friendzone.app.databinding.FragmentAchievementsBinding;
import com.friendzone.app.vm.AchVM;
import dagger.hilt.android.AndroidEntryPoint;

/** Sasniegumu ekrāns — rāda progresu ar joslas diagrammu un atbloķēto sasniegumu sarakstu. */
@AndroidEntryPoint
public class AchievementsFragment extends Fragment {
    private FragmentAchievementsBinding b; private AchVM vm;

    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentAchievementsBinding.inflate(i, c, false); return b.getRoot();
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        vm = new ViewModelProvider(this).get(AchVM.class);
        AchievementAdapter adapter = new AchievementAdapter(item -> {
            vm.claimReward(item.achievement.achievementKey);
            // Uzlīmju paketei rāda animētu atklāšanas dialogu
            if ("sticker_pack".equals(item.achievement.rewardType)
                    && item.achievement.rewardId != null) {
                StickerPackRevealDialog.show(
                    getChildFragmentManager(),
                    item.achievement.rewardId,
                    item.achievement.title);
            }
        });
        b.rvAchievements.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvAchievements.setAdapter(adapter);
        vm.items.observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            // Aprēķina atbloķēto sasniegumu skaitu progresa rādīšanai
            long unlocked = 0; for (com.friendzone.app.models.AchievementItem it : list) if (it.isUnlocked) unlocked++;
            b.tvProgress.setText(unlocked + " / " + list.size() + " Atbloķēts");
            b.progressBar.setProgress(list.isEmpty() ? 0 : (int)(unlocked * 100 / list.size()));
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
