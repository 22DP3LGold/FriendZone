package com.friendzone.app.ui;
import android.graphics.Color; import android.os.Bundle; import android.view.*;
import androidx.annotation.*; import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.friendzone.app.adapters.LeaderboardAdapter;
import com.friendzone.app.databinding.FragmentLeaderboardBinding;
import com.friendzone.app.db.GameScoreEntity;
import com.friendzone.app.models.LeaderboardEntry;
import com.friendzone.app.vm.GameVM;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.tabs.TabLayout;
import dagger.hilt.android.AndroidEntryPoint;
import java.util.ArrayList; import java.util.List;

/** Rezultātu tabulas ekrāns — spēļu cilnes un globāls/draugi tvēruma slēdzis ar joslu diagrammu. */
@AndroidEntryPoint
public class LeaderboardFragment extends Fragment {
    private FragmentLeaderboardBinding b; private GameVM vm;
    private final String[] KEYS   = {"MEMORY_MATCH","WORD_SCRAMBLE","REACTION_TAP","TRIVIA_BLITZ","SNAKE_ZONE"};
    private final String[] TITLES = {"Atmiņas Kārtis","Vārdu Mīkla","Reakcija","Viktorīna","Snake"};
    private String selKey = "MEMORY_MATCH"; // pašreiz atlasītā spēle
    private boolean friendsOnly = false;    // true = rāda tikai draugu rezultātus

    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentLeaderboardBinding.inflate(i, c, false); return b.getRoot();
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        vm = new ViewModelProvider(this).get(GameVM.class);

        for (String t : TITLES) b.tabGames.addTab(b.tabGames.newTab().setText(t));
        b.tabScope.addTab(b.tabScope.newTab().setText(getString(com.friendzone.app.R.string.global)));
        b.tabScope.addTab(b.tabScope.newTab().setText(getString(com.friendzone.app.R.string.friends)));

        b.tabGames.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) { selKey = KEYS[t.getPosition()]; load(); }
            @Override public void onTabUnselected(TabLayout.Tab t) {}
            @Override public void onTabReselected(TabLayout.Tab t) {}
        });
        b.tabScope.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) { friendsOnly = t.getPosition()==1; load(); }
            @Override public void onTabUnselected(TabLayout.Tab t) {}
            @Override public void onTabReselected(TabLayout.Tab t) {}
        });

        setupChart(b.barChart);
        load();
    }

    /** Konfigurē joslu diagrammu — slēpj leģendu, ass etiķetes baltā krāsā, bez tuvināšanas. */
    private void setupChart(BarChart chart) {
        chart.getDescription().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.getLegend().setEnabled(false);
        chart.getAxisLeft().setTextColor(Color.WHITE);
        chart.getAxisRight().setEnabled(false);
        chart.getXAxis().setTextColor(Color.WHITE);
        chart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chart.getXAxis().setGranularity(1f);
        chart.getXAxis().setDrawGridLines(false);
        chart.setBackgroundColor(Color.TRANSPARENT);
        chart.setPinchZoom(false); chart.setDoubleTapToZoomEnabled(false);
    }

    private void updateChart(List<LeaderboardEntry> list) {
        List<BarEntry> entries = new ArrayList<>();
        final String[] names = new String[3];
        int limit = Math.min(3, list.size());
        for (int i = 0; i < limit; i++) {
            entries.add(new BarEntry(i, list.get(i).score));
            names[i] = list.get(i).displayName != null ? list.get(i).displayName : "?";
        }
        BarDataSet ds = new BarDataSet(entries, "");
        ds.setColors(0xFF6C63FF, 0xFF43E97B, 0xFFFFA500);
        ds.setValueTextColor(Color.WHITE); ds.setValueTextSize(11f);
        BarData data = new BarData(ds);
        b.barChart.setData(data);
        b.barChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override public String getFormattedValue(float value) {
                int idx = (int) value;
                return (idx >= 0 && idx < names.length && names[idx] != null) ? names[idx] : "";
            }
        });
        b.barChart.animateY(600);
        b.barChart.invalidate();
    }

    private void load() {
        LeaderboardAdapter adapter = new LeaderboardAdapter();
        b.rvLeaderboard.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvLeaderboard.setAdapter(adapter);

        if (friendsOnly) {
            vm.loadFriendBoard(selKey);
            vm.friendBoard.observe(getViewLifecycleOwner(), list -> {
                b.tvEmpty.setVisibility(list==null||list.isEmpty() ? View.VISIBLE : View.GONE);
                adapter.setFriendData(list);
                if (list != null) updateChart(list);
            });
        } else {
            vm.leaderboard(selKey).observe(getViewLifecycleOwner(), list -> {
                b.tvEmpty.setVisibility(list==null||list.isEmpty() ? View.VISIBLE : View.GONE);
                adapter.setScoreData(list);
                if (list != null) updateChart(toLeaderboard(list));
            });
        }
    }

    private List<LeaderboardEntry> toLeaderboard(List<GameScoreEntity> scores) {
        List<LeaderboardEntry> list = new ArrayList<>();
        for (int i = 0; i < scores.size(); i++) {
            GameScoreEntity s = scores.get(i);
            LeaderboardEntry e = new LeaderboardEntry();
            e.rank = i + 1;
            e.score = s.score;
            e.userUid = s.userUid;
            e.displayName = "Spēlētājs " + (i + 1);
            list.add(e);
        }
        return list;
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
