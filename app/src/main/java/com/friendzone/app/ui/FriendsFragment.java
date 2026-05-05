package com.friendzone.app.ui;
import android.os.Bundle;import android.view.*;
import androidx.annotation.*;import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.friendzone.app.adapters.FriendAdapter;
import com.friendzone.app.adapters.FriendRequestAdapter;
import com.friendzone.app.databinding.FragmentFriendsBinding;
import com.friendzone.app.vm.FriendVM;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class FriendsFragment extends Fragment {
    private FragmentFriendsBinding b; private FriendVM vm;

    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentFriendsBinding.inflate(i, c, false); return b.getRoot();
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        vm = new ViewModelProvider(this).get(FriendVM.class);
        b.tabLayout.addTab(b.tabLayout.newTab().setText("Friends"));
        b.tabLayout.addTab(b.tabLayout.newTab().setText("Requests"));
        b.tabLayout.addTab(b.tabLayout.newTab().setText("Find People"));
        b.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) {
                if (t.getPosition()==0) showFriends();
                else if (t.getPosition()==1) showRequests();
                else b.searchView.setVisibility(View.VISIBLE);
            }
            @Override public void onTabUnselected(TabLayout.Tab t) {}
            @Override public void onTabReselected(TabLayout.Tab t) {}
        });
        b.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) { vm.search(q); return true; }
            @Override public boolean onQueryTextChange(String q) { if (q.length()>=2) vm.search(q); return true; }
        });
        vm.msg.observe(getViewLifecycleOwner(), m -> {
            if (m != null) { Snackbar.make(b.getRoot(), m, Snackbar.LENGTH_SHORT).show(); vm.clearMsg(); }
        });
        showFriends();
    }

    private void showFriends() {
        b.searchView.setVisibility(View.GONE);
        FriendAdapter adapter = new FriendAdapter(
            f -> { /* TODO: open sticker picker */ },
            (f, on) -> vm.toggleLocation(f.firebaseUid, on),
            f -> vm.remove(f.firebaseUid)
        );
        b.rvMain.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvMain.setAdapter(adapter);
        vm.friends.observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            b.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void showRequests() {
        b.searchView.setVisibility(View.GONE);
        FriendRequestAdapter adapter = new FriendRequestAdapter(
            r -> vm.accept(r.requesterUid),
            r -> vm.decline(r.requesterUid)
        );
        b.rvMain.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvMain.setAdapter(adapter);
        vm.requests.observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            b.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
