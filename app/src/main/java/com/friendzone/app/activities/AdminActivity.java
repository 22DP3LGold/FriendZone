package com.friendzone.app.activities;
import android.content.*; import android.graphics.Color; import android.net.Uri;
import android.os.*; import android.provider.MediaStore; import android.view.*;
import android.widget.*; import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.friendzone.app.adapters.AdminLogAdapter; import com.friendzone.app.adapters.AdminUserAdapter;
import com.friendzone.app.db.UserEntity;
import com.friendzone.app.databinding.ActivityAdminBinding; import com.friendzone.app.vm.AdminVM;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import java.io.*; import java.text.SimpleDateFormat; import java.util.*;
import dagger.hilt.android.AndroidEntryPoint;

/** Administratora paneļa aktivitāte — 5 cilnes: statistika, lietotāji, spēles, žurnāls, apraides ziņa. */
@AndroidEntryPoint
public class AdminActivity extends AppCompatActivity {
    private ActivityAdminBinding b; private AdminVM vm;

    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        b = ActivityAdminBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        setSupportActionBar(b.toolbar);
        if (getSupportActionBar()!=null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        vm = new ViewModelProvider(this).get(AdminVM.class);
        // Pārbauda admina tiesības — ja nav, aizvēr aktivitāti
        vm.isAdmin.observe(this, ok -> { if (!ok) { toast("Piekļuve liegta - Jums nav admina tiesību"); finish(); } else setup(); });
    }

    private void setup() {
        // Pievieno 5 cilnes navigācijas joslas augšdaļā
        String[] tabs = {
            getString(com.friendzone.app.R.string.stats_tab),
            getString(com.friendzone.app.R.string.users_tab),
            getString(com.friendzone.app.R.string.games_tab),
            getString(com.friendzone.app.R.string.logs_tab),
            getString(com.friendzone.app.R.string.broadcast_tab)
        };
        for (String t : tabs) b.tabLayout.addTab(b.tabLayout.newTab().setText(t));
        b.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) { showTab(t.getPosition()); }
            @Override public void onTabUnselected(TabLayout.Tab t) {}
            @Override public void onTabReselected(TabLayout.Tab t) {}
        });

        // CSV eksporta pogas — saglabā failu Lejupielādes mapē
        b.btnExportUsers.setOnClickListener(v -> vm.exportUsersCsv());
        b.btnExportScores.setOnClickListener(v -> vm.exportScoresCsv());

        vm.csvExportData.observe(this, csv -> {
            if (csv != null && !csv.isEmpty()) saveCsvToDownloads(csv);
        });

        vm.stats.observe(this, s -> b.tvStats.setText(s));

        // Chart data observer
        vm.chartData.observe(this, data -> {
            updateAdminChart(data[0], data[1], data[2]);
            b.tvOnline.setText(getString(com.friendzone.app.R.string.online_users) + ": " + data[1]);
            b.tvTotalUsers.setText(getString(com.friendzone.app.R.string.total_users) + ": " + data[0]);
            b.tvBanned.setText(getString(com.friendzone.app.R.string.banned_users) + ": " + data[2]);
        });

        b.btnBroadcast.setOnClickListener(v -> {
            String title = b.etBroadcastTitle.getText().toString().trim();
            String body  = b.etBroadcastBody.getText().toString().trim();
            if (title.isEmpty()||body.isEmpty()) { toast("Aizpildi virsrakstu un ziņu"); return; }
            new MaterialAlertDialogBuilder(this)
                .setTitle("Sūtīt paziņojumu?")
                .setMessage("Sūtīt visiem lietotājiem?")
                .setPositiveButton("Sūtīt", (d, w) -> {
                    vm.broadcast(title, body, new ArrayList<>());
                    toast("Nosūtīts!");
                    b.etBroadcastTitle.setText(""); b.etBroadcastBody.setText("");
                }).setNegativeButton("Atcelt", null).show();
        });
        showTab(0);
    }

    /** Atjaunina joslu diagrammu ar kopējo, tiešsaistes un bloķēto lietotāju skaitu. */
    private void updateAdminChart(int total, int online, int banned) {
        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, total));
        entries.add(new BarEntry(1, online));
        entries.add(new BarEntry(2, banned));
        BarDataSet ds = new BarDataSet(entries, "");
        ds.setColors(0xFF6C63FF, 0xFF43E97B, 0xFFFF4444);
        ds.setValueTextColor(Color.WHITE); ds.setValueTextSize(11f);
        b.adminChart.setData(new BarData(ds));
        b.adminChart.getDescription().setEnabled(false);
        b.adminChart.getLegend().setEnabled(false);
        b.adminChart.getAxisRight().setEnabled(false);
        b.adminChart.getAxisLeft().setTextColor(Color.WHITE);
        b.adminChart.getAxisLeft().setAxisMinimum(0f);
        b.adminChart.getXAxis().setTextColor(Color.WHITE);
        b.adminChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        b.adminChart.getXAxis().setGranularity(1f);
        b.adminChart.getXAxis().setDrawGridLines(false);
        b.adminChart.getXAxis().setValueFormatter(new ValueFormatter() {
            final String[] lbs = {"Kopā","Tiešsaistē","Bloķēti"};
            @Override public String getFormattedValue(float v) {
                int i = (int)v; return (i>=0&&i<lbs.length)?lbs[i]:"";
            }
        });
        b.adminChart.setBackgroundColor(Color.TRANSPARENT);
        b.adminChart.setPinchZoom(false); b.adminChart.setDoubleTapToZoomEnabled(false);
        b.adminChart.animateY(500); b.adminChart.invalidate();
    }

    /** Parāda atlasītās cilnes saturu, slēpjot pārējos izkārtojumus. */
    private void showTab(int i) {
        b.layoutStats.setVisibility(i==0?View.VISIBLE:View.GONE);
        b.layoutUsers.setVisibility(i==1?View.VISIBLE:View.GONE);
        b.layoutGames.setVisibility(i==2?View.VISIBLE:View.GONE);
        b.layoutLogs.setVisibility(i==3?View.VISIBLE:View.GONE);
        b.layoutBroadcast.setVisibility(i==4?View.VISIBLE:View.GONE);
        if (i==1) loadUsers();
        else if (i==2) loadGames();
        else if (i==3) loadLogs();
    }

    private void loadUsers() {
        AdminUserAdapter a = new AdminUserAdapter(
            u -> vm.ban(u.firebaseUid, "Pārkāpums", 24),
            u -> vm.unban(u.firebaseUid),
            this::showAchDialog,
            this::showFrameDialog,
            this::showPointsDialog,
            u -> vm.promote(u.firebaseUid)
        );
        b.rvUsers.setLayoutManager(new LinearLayoutManager(this));
        b.rvUsers.setAdapter(a);
        vm.users.observe(this, a::submitList);
    }

    private void showAchDialog(UserEntity u) {
        List<String> keys = vm.achKeys.getValue();
        if (keys == null || keys.isEmpty()) { toast("Nav sasniegumu"); return; }
        String[] arr = keys.toArray(new String[0]);
        new MaterialAlertDialogBuilder(this).setTitle("Piešķirt sasniegumu")
            .setItems(arr, (d, i) -> vm.grantAch(u.firebaseUid, arr[i]))
            .show();
    }

    private void showFrameDialog(UserEntity u) {
        List<String> ids = vm.frameIds.getValue();
        if (ids == null || ids.isEmpty()) { toast("Nav rāmju"); return; }
        String[] arr = ids.toArray(new String[0]);
        new MaterialAlertDialogBuilder(this).setTitle("Piešķirt rāmi")
            .setItems(arr, (d, i) -> vm.grantFrame(u.firebaseUid, arr[i]))
            .show();
    }

    private void showPointsDialog(UserEntity u) {
        EditText et = new EditText(this);
        et.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        et.setHint("Daudzums (piem. 100 vai -50)");
        new MaterialAlertDialogBuilder(this).setTitle("Pielāgot punktus").setView(et)
            .setPositiveButton("Labi", (d, w) -> {
                try {
                    int delta = Integer.parseInt(et.getText().toString());
                    vm.adjustPoints(u.firebaseUid, delta);
                } catch (Exception e) { toast("Nederīgs skaitlis"); }
            }).show();
    }

    private void loadGames() {
        b.layoutGames.removeAllViews();
        vm.games.observe(this, games -> {
            if (games==null) return;
            b.layoutGames.removeAllViews();
            for (var g : games) {
                Button btn = new Button(this);
                btn.setText(g.title + " [" + g.status + "]");
                btn.setOnClickListener(v -> {
                    String next = "available".equals(g.status) ? "disabled" : "available";
                    vm.setGameStatus(g.gameKey, next);
                    toast(g.title + " → " + next);
                });
                b.layoutGames.addView(btn);
            }
        });
    }

    private void loadLogs() {
        AdminLogAdapter a = new AdminLogAdapter();
        b.rvLogs.setLayoutManager(new LinearLayoutManager(this));
        b.rvLogs.setAdapter(a);
        vm.logs.observe(this, a::submitList);
    }

    /** Saglabā CSV virkni Lejupielādes mapē; izmanto MediaStore API Android 10+. */
    private void saveCsvToDownloads(String csv) {
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String filename = "friendzone_export_" + ts + ".csv";
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, filename);
                cv.put(MediaStore.Downloads.MIME_TYPE, "text/csv");
                cv.put(MediaStore.Downloads.IS_PENDING, 1);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri != null) {
                    try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                        if (os!=null) os.write(csv.getBytes());
                    }
                    cv.clear(); cv.put(MediaStore.Downloads.IS_PENDING, 0);
                    getContentResolver().update(uri, cv, null, null);
                    toast("Saglabāts: " + filename);
                }
            } else {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File f = new File(dir, filename);
                try (FileWriter fw = new FileWriter(f)) { fw.write(csv); }
                toast("Saglabāts: " + f.getAbsolutePath());
            }
        } catch (Exception e) { toast("Kļūda: " + e.getMessage()); }
    }

    private void toast(String msg) { Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId()==android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
