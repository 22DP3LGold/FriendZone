package com.friendzone.app.ui;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.snackbar.Snackbar;
import com.friendzone.app.R;
import com.friendzone.app.adapters.StickerAdapter;
import com.friendzone.app.db.AppDatabase;
import com.friendzone.app.db.SentStickerEntity;
import com.google.firebase.auth.FirebaseAuth;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.schedulers.Schedulers;

/** Uzlīmju izvēlētājs — apakšlapa, kurā var izvēlēties uzlīmi un nosūtīt to draugam. */
public class StickerPickerBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_RECIPIENT_UID  = "recipientUid";
    private static final String ARG_RECIPIENT_NAME = "recipientName";

    public static StickerPickerBottomSheet newInstance(String recipientUid, String recipientName) {
        StickerPickerBottomSheet f = new StickerPickerBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_RECIPIENT_UID,  recipientUid);
        args.putString(ARG_RECIPIENT_NAME, recipientName);
        f.setArguments(args);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sticker_picker, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String recipientUid  = getArguments() != null ? getArguments().getString(ARG_RECIPIENT_UID)  : null;
        String recipientName = getArguments() != null ? getArguments().getString(ARG_RECIPIENT_NAME) : "draugu";

        FirebaseAuth auth = FirebaseAuth.getInstance();
        AppDatabase  db   = AppDatabase.get(requireContext());

        String senderUid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        if (senderUid == null) { dismiss(); return; }

        RecyclerView rv = view.findViewById(R.id.rvStickers);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 4));

        // Ielādē noklusējuma uzlīmju komplektu (atbloķēts visiem lietotājiem)
        db.stickerDao().observeStickers("pack_default")
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .take(1)
            .subscribe(stickers -> {
                rv.setAdapter(new StickerAdapter(stickers, sticker -> {
                    SentStickerEntity sent = new SentStickerEntity();
                    sent.stickerId   = sticker.stickerId;
                    sent.senderUid   = senderUid;
                    sent.receiverUid = recipientUid;
                    sent.sentAt      = System.currentTimeMillis();
                    db.stickerDao().recordSent(sent)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(id -> {
                            Snackbar.make(requireActivity().findViewById(android.R.id.content),
                                sticker.name + " nosūtīts " + recipientName + "!",
                                Snackbar.LENGTH_SHORT).show();
                            dismiss();
                        }, e -> dismiss());
                }));
            }, e -> dismiss());
    }
}
