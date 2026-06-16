package com.friendzone.app.ui;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.friendzone.app.databinding.FragmentMapBinding;
import com.friendzone.app.models.FriendLocation;
import com.friendzone.app.services.LocationService;
import com.friendzone.app.util.MarkerIconHelper;
import com.friendzone.app.vm.MapVM;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.snackbar.Snackbar;
import com.google.maps.android.clustering.Cluster;
import com.google.maps.android.clustering.ClusterItem;
import com.google.maps.android.clustering.ClusterManager;
import com.google.maps.android.clustering.view.DefaultClusterRenderer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dagger.hilt.android.AndroidEntryPoint;

/** Kartes ekrāns — rāda draugu atrašanās vietas ar klasterēšanu un profila ikonām. */
@AndroidEntryPoint
public class MapFragment extends Fragment implements OnMapReadyCallback {

    private FragmentMapBinding         binding;
    private MapVM                      viewModel;
    private GoogleMap                  googleMap;
    private ClusterManager<FriendItem> clusterManager;

    // Aktīvo klasteru elementu karte: draugaUID → FriendItem
    private final Map<String, FriendItem> friendItems = new HashMap<>();

    private boolean updatingSwitch = false;

    private final ActivityResultLauncher<String[]> permLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), perms -> {
            boolean granted = Boolean.TRUE.equals(perms.get(Manifest.permission.ACCESS_FINE_LOCATION))
                           || Boolean.TRUE.equals(perms.get(Manifest.permission.ACCESS_COARSE_LOCATION));
            if (granted) enableMyLocation();
            else Snackbar.make(binding.getRoot(),
                    getString(com.friendzone.app.R.string.location_permission_required),
                    Snackbar.LENGTH_LONG).show();
        });

    // ── Klasterēšanas datu klase ─────────────────────────────────────────────

    /** Drauga atrašanās vietas elements klasterēšanas pārvaldniekam. */
    private static class FriendItem implements ClusterItem {
        final FriendLocation loc;
        FriendItem(FriendLocation loc) { this.loc = loc; }
        @NonNull  @Override public LatLng getPosition() { return new LatLng(loc.latitude, loc.longitude); }
        @Nullable @Override public String getTitle()    { return loc.displayName; }
        @Nullable @Override public String getSnippet()  { return "@" + loc.username; }
        @Nullable @Override public Float  getZIndex()   { return null; }
    }

    // ── Klasterēšanas renderētājs ar profila ikonām ──────────────────────────

    private class FriendRenderer extends DefaultClusterRenderer<FriendItem> {
        private final Context ctx;

        FriendRenderer(Context ctx) {
            super(ctx, googleMap, clusterManager);
            this.ctx = ctx;
        }

        @Override
        protected void onBeforeClusterItemRendered(@NonNull FriendItem item, @NonNull MarkerOptions opt) {
            // Pagaidu ikona; aizstāj pēc Glide ielādes
            opt.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
               .title(item.loc.displayName)
               .snippet("@" + item.loc.username);

            // Uzsāk asinhrono ielādi; kad Glide atgriežas uz galveno pavedienu, marķieris jau pastāvēs
            MarkerIconHelper.load(ctx, item.loc.photoUrl, item.loc.frameId, item.loc.displayName, icon -> {
                if (!isAdded()) return;
                Marker m = getMarker(item);
                if (m != null) m.setIcon(icon);
            });
        }

        @Override
        protected void onClusterItemUpdated(@NonNull FriendItem item, @NonNull Marker marker) {
            // Izsauc, kad elements pāriet no klastera uz individuālo stāvokli
            MarkerIconHelper.load(ctx, item.loc.photoUrl, item.loc.frameId, item.loc.displayName,
                                  marker::setIcon);
        }

        @Override
        protected boolean shouldRenderAsCluster(@NonNull Cluster<FriendItem> cluster) {
            return cluster.getSize() > 1;
        }
    }

    // ── Fragments ────────────────────────────────────────────────────────────

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMapBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MapVM.class);

        SupportMapFragment mapFrag = (SupportMapFragment)
                getChildFragmentManager().findFragmentById(com.friendzone.app.R.id.map);
        if (mapFrag != null) mapFrag.getMapAsync(this);

        binding.switchShareLocation.setOnCheckedChangeListener((btn, checked) -> {
            if (updatingSwitch) return;
            if (checked) checkPermsAndStart(); else stopSharing();
        });

        viewModel.locs.observe(getViewLifecycleOwner(), this::updateMarkers);

        viewModel.sharing.observe(getViewLifecycleOwner(), on -> {
            updatingSwitch = true;
            binding.switchShareLocation.setChecked(on);
            updatingSwitch = false;
            binding.tvSharingStatus.setText(on
                    ? getString(com.friendzone.app.R.string.location_sharing_on)
                    : getString(com.friendzone.app.R.string.location_sharing_off));
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        map.getUiSettings().setZoomControlsEnabled(true);
        map.getUiSettings().setCompassEnabled(true);

        // Klasterēšanas pārvaldnieks
        clusterManager = new ClusterManager<>(requireContext(), map);
        clusterManager.setRenderer(new FriendRenderer(requireContext()));
        map.setOnCameraIdleListener(clusterManager);
        map.setOnMarkerClickListener(clusterManager);
        map.setOnInfoWindowClickListener(clusterManager);

        if (hasPerm()) enableMyLocation();
        viewModel.loadFriendLocs();
    }

    /**
     * Sinhronizē klasteru elementus ar jaunāko draugu sarakstu.
     * Jauni elementi tiek pievienoti, novecojušie — dzēsti, pēc tam klasterēts.
     */
    private void updateMarkers(List<FriendLocation> locations) {
        if (googleMap == null || locations == null || clusterManager == null) return;

        Set<String> current = new HashSet<>();
        boolean changed = false;

        for (FriendLocation loc : locations) {
            current.add(loc.uid);
            if (!friendItems.containsKey(loc.uid)) {
                FriendItem item = new FriendItem(loc);
                clusterManager.addItem(item);
                friendItems.put(loc.uid, item);
                changed = true;
            }
        }

        Set<String> stale = new HashSet<>(friendItems.keySet());
        stale.removeAll(current);
        for (String uid : stale) {
            FriendItem item = friendItems.remove(uid);
            if (item != null) { clusterManager.removeItem(item); changed = true; }
        }

        if (changed) clusterManager.cluster();

        binding.tvFriendCount.setText(String.format(
                getString(com.friendzone.app.R.string.friends_visible_format), locations.size()));
    }

    private void checkPermsAndStart() {
        if (hasPerm()) startSharing();
        else permLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION});
    }

    private void startSharing() {
        viewModel.setSharing(true);
        Intent i = new Intent(requireContext(), LocationService.class);
        i.setAction(LocationService.ACTION_START);
        requireContext().startForegroundService(i);
    }

    private void stopSharing() {
        viewModel.setSharing(false);
        Intent i = new Intent(requireContext(), LocationService.class);
        i.setAction(LocationService.ACTION_STOP);
        requireContext().startService(i);
    }

    @SuppressWarnings("MissingPermission")
    private void enableMyLocation() {
        if (googleMap != null && hasPerm()) googleMap.setMyLocationEnabled(true);
    }

    private boolean hasPerm() {
        return ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
