package com.friendzone.app.ui;

import android.Manifest;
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

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MapFragment extends Fragment implements OnMapReadyCallback {

    private FragmentMapBinding       binding;
    private MapVM                    viewModel;
    private GoogleMap                googleMap;
    private final Map<String,Marker> friendMarkers = new HashMap<>();

    private final ActivityResultLauncher<String[]> permLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), perms -> {
            boolean granted = Boolean.TRUE.equals(perms.get(Manifest.permission.ACCESS_FINE_LOCATION))
                           || Boolean.TRUE.equals(perms.get(Manifest.permission.ACCESS_COARSE_LOCATION));
            if (granted) enableMyLocation();
            else Snackbar.make(binding.getRoot(), "Location permission required", Snackbar.LENGTH_LONG).show();
        });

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
            if (checked) checkPermsAndStart(); else stopSharing();
        });
        binding.fabCenterMe.setOnClickListener(v -> viewModel.loadFriendLocs());

        viewModel.locs.observe(getViewLifecycleOwner(), this::updateMarkers);
        viewModel.sharing.observe(getViewLifecycleOwner(), on -> {
            binding.switchShareLocation.setChecked(on);
            binding.tvSharingStatus.setText(on ? "📍 Sharing with friends" : "Location sharing off");
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        map.getUiSettings().setZoomControlsEnabled(true);
        map.getUiSettings().setCompassEnabled(true);
        if (hasPerm()) enableMyLocation();
        viewModel.loadFriendLocs();
    }

    private void updateMarkers(List<FriendLocation> locations) {
        if (googleMap == null || locations == null) return;
        Set<String> current = new HashSet<>();
        for (FriendLocation loc : locations) {
            current.add(loc.uid);
            LatLng pos = new LatLng(loc.latitude, loc.longitude);
            Marker existing = friendMarkers.get(loc.uid);
            if (existing != null) {
                existing.setPosition(pos);
            } else {
                Marker m = googleMap.addMarker(new MarkerOptions()
                        .position(pos).title(loc.displayName).snippet("@" + loc.username)
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
                if (m != null) friendMarkers.put(loc.uid, m);
            }
        }
        Set<String> stale = new HashSet<>(friendMarkers.keySet());
        stale.removeAll(current);
        for (String uid : stale) {
            Marker m = friendMarkers.remove(uid);
            if (m != null) m.remove();
        }
        binding.tvFriendCount.setText(locations.size() + " friend" + (locations.size() != 1 ? "s" : "") + " visible");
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
