package com.friendzone.app.ui;
import android.content.Intent; import android.os.Bundle; import android.view.*;
import androidx.annotation.*; import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import com.bumptech.glide.Glide;
import com.friendzone.app.activities.AdminActivity;
import com.friendzone.app.activities.AuthActivity;
import com.friendzone.app.adapters.ProfileFrameAdapter;
import com.friendzone.app.databinding.FragmentProfileBinding;
import com.friendzone.app.vm.ProfileVM;
import com.friendzone.app.util.ViewUtils;
import com.google.firebase.auth.FirebaseAuth;
import dagger.hilt.android.AndroidEntryPoint;
import java.util.Locale;
import javax.inject.Inject;

/** Profila ekrāns — rāda lietotāja datus, rāmjus un statistiku. */
@AndroidEntryPoint
public class ProfileFragment extends Fragment {
    private FragmentProfileBinding b; private ProfileVM vm;
    @Inject FirebaseAuth auth;

    @Override public View onCreateView(@NonNull LayoutInflater i, ViewGroup c, Bundle s) {
        b = FragmentProfileBinding.inflate(i, c, false); return b.getRoot();
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        super.onViewCreated(v, s);
        vm = new ViewModelProvider(this).get(ProfileVM.class);

        // Atjaunina lietotāja vārdu, punktus un līmeni, kad mainās dati
        vm.user.observe(getViewLifecycleOwner(), u -> {
            if (u == null) return;
            b.tvDisplayName.setText(u.displayName);
            b.tvUsername.setText("@" + u.username);
            b.tvPoints.setText(u.totalPoints + " pts");
            b.tvLevel.setText(String.valueOf(u.level));
            ViewUtils.applyFrame(b.ivFrame, u.activeFrameId);
            // Ielādē profila attēlu: vispirms no Room, rezerves variants — Firebase Auth (Google konts)
            String photo = u.photoUrl;
            if ((photo == null || photo.isEmpty()) && auth.getCurrentUser() != null
                    && auth.getCurrentUser().getPhotoUrl() != null)
                photo = auth.getCurrentUser().getPhotoUrl().toString();
            if (photo != null && !photo.isEmpty())
                Glide.with(this).load(photo).circleCrop().into(b.ivAvatar);
            // Rāda admina pogu tikai administratoriem
            b.btnAdmin.setVisibility("admin".equals(u.role) ? View.VISIBLE : View.GONE);
        });

        // Ikdienas pieslēgšanās sērija — uguns ikona ar dienu skaitu
        vm.streak.observe(getViewLifecycleOwner(), streak -> {
            if (streak != null)
                b.tvStreak.setText("🔥 " + streak.currentStreak);
        });

        // Sasniegumu skaits profila galvenē
        vm.achCount.observe(getViewLifecycleOwner(), n ->
            b.tvAchievements.setText(String.valueOf(n)));

        // Nobrauktais attālums: šodien
        vm.distances.observe(getViewLifecycleOwner(), d -> {
            b.tvDistToday.setText(String.format(Locale.getDefault(), "%.1f km", d[0]));
        });

        // Rāmju režģis — 4 kolonnas, klikšķis iestata aktīvo rāmi
        ProfileFrameAdapter frameAdapter = new ProfileFrameAdapter(fid -> vm.setFrame(fid));
        b.rvFrames.setLayoutManager(new GridLayoutManager(requireContext(), 4));
        b.rvFrames.setAdapter(frameAdapter);
        vm.frames.observe(getViewLifecycleOwner(), frameAdapter::submitList);

        b.btnAdmin.setOnClickListener(v2 ->
            startActivity(new Intent(requireActivity(), AdminActivity.class)));

        // Izrakstīšanās — notīra uzdevumu steku, atgriežas pie autentifikācijas
        b.btnSignOut.setOnClickListener(v2 -> {
            vm.signOut();
            startActivity(new Intent(requireActivity(), AuthActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
        });
    }

    @Override public void onDestroyView() { super.onDestroyView(); b = null; }
}
