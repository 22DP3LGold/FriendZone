package com.friendzone.app.ui;
import android.os.Bundle;import android.view.*;
import androidx.annotation.*;import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.friendzone.app.adapters.FriendAdapter;
import com.friendzone.app.adapters.FriendRequestAdapter;
import com.friendzone.app.adapters.UserSearchAdapter;
import com.friendzone.app.databinding.FragmentFriendsBinding;
import com.friendzone.app.db.UserEntity;
import com.friendzone.app.vm.FriendVM;
import java.util.List;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import dagger.hilt.android.AndroidEntryPoint;

/** Draugu ekrāns — 3 cilnes: draugi, pieprasījumi, cilvēku meklēšana. */
@AndroidEntryPoint
public class FriendsFragment extends Fragment {
    private FragmentFriendsBinding b; private FriendVM vm;
    // Adapteri kā lauki — izveido vienu reizi, tāpēc observer netiek reģistrēts atkārtoti
    private FriendAdapter        friendAdapter;
    private FriendRequestAdapter requestAdapter;
    private UserSearchAdapter    searchAdapter;

    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentFriendsBinding.inflate(i, c, false); return b.getRoot();
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        vm = new ViewModelProvider(this).get(FriendVM.class);

        friendAdapter  = new FriendAdapter(
            f -> StickerPickerBottomSheet.newInstance(f.firebaseUid, f.displayName)
                     .show(getChildFragmentManager(), "sticker_picker"),
            (f, on) -> vm.toggleLocation(f.firebaseUid, on),
            f -> vm.remove(f.firebaseUid));
        requestAdapter = new FriendRequestAdapter(
            r -> vm.accept(r.firebaseUid),
            r -> vm.decline(r.firebaseUid));
        searchAdapter  = new UserSearchAdapter(u -> vm.sendRequest(u.firebaseUid));

        b.rvMain.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Katrs LiveData tiek novērots tikai vienu reizi — tab pārslēgšana nemaina adapter instanci
        vm.friends.observe(getViewLifecycleOwner(), list -> {
            if (b.rvMain.getAdapter() == friendAdapter) {
                friendAdapter.submitList(list);
                b.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
        vm.incomingUsers.observe(getViewLifecycleOwner(), list -> {
            if (b.rvMain.getAdapter() == requestAdapter) {
                requestAdapter.submitList(list);
                b.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
        vm.search.observe(getViewLifecycleOwner(), list -> {
            if (b.rvMain.getAdapter() == searchAdapter) {
                searchAdapter.submitList(list);
                b.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
        vm.msg.observe(getViewLifecycleOwner(), m -> {
            if (m != null) { Snackbar.make(b.getRoot(), m, Snackbar.LENGTH_SHORT).show(); vm.clearMsg(); }
        });

        b.tabLayout.addTab(b.tabLayout.newTab().setText("Draugi"));
        b.tabLayout.addTab(b.tabLayout.newTab().setText("Pieprasījumi"));
        b.tabLayout.addTab(b.tabLayout.newTab().setText("Meklēt cilvēkus"));
        b.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab t) {
                if (t.getPosition()==0) showTab(0);
                else if (t.getPosition()==1) showTab(1);
                else showTab(2);
            }
            @Override public void onTabUnselected(TabLayout.Tab t) {}
            @Override public void onTabReselected(TabLayout.Tab t) {}
        });
        b.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) { vm.search(q); return true; }
            @Override public boolean onQueryTextChange(String q) { if (q.length()>=2) vm.search(q); return true; }
        });
        showTab(0);
    }

    private void showTab(int tab) {
        b.searchView.setVisibility(tab == 2 ? View.VISIBLE : View.GONE);
        if (tab == 0) {
            b.rvMain.setAdapter(friendAdapter);
            List<?> list = vm.friends.getValue();
            b.tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
            if (list != null) friendAdapter.submitList((List<UserEntity>) list);
        } else if (tab == 1) {
            b.rvMain.setAdapter(requestAdapter);
            List<?> list = vm.incomingUsers.getValue();
            b.tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
            if (list != null) requestAdapter.submitList((List<UserEntity>) list);
        } else {
            b.rvMain.setAdapter(searchAdapter);
            List<?> list = vm.search.getValue();
            b.tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
            if (list != null) searchAdapter.submitList((List<UserEntity>) list);
        }
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
