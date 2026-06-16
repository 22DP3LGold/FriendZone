package com.friendzone.app.adapters;
import android.view.*;import android.widget.TextView;
import androidx.annotation.*;import androidx.recyclerview.widget.*;
import com.friendzone.app.R;import com.friendzone.app.db.AdminLogEntity;
import java.text.SimpleDateFormat;import java.util.*;

/** Administratora žurnāla adapteris — rāda darbību veidu, aprakstu un laiku. */
public class AdminLogAdapter extends ListAdapter<AdminLogEntity, AdminLogAdapter.VH> {
    public AdminLogAdapter() {
        super(new DiffUtil.ItemCallback<AdminLogEntity>() {
            @Override public boolean areItemsTheSame(@NonNull AdminLogEntity a, @NonNull AdminLogEntity b) { return a.id==b.id; }
            @Override public boolean areContentsTheSame(@NonNull AdminLogEntity a, @NonNull AdminLogEntity b) { return a.id==b.id; }
        });
    }

    public static class VH extends RecyclerView.ViewHolder {
        public TextView tvAction, tvDesc, tvTime;
        public VH(@NonNull View v) { super(v); tvAction=v.findViewById(R.id.tvAction); tvDesc=v.findViewById(R.id.tvDescription); tvTime=v.findViewById(R.id.tvTime); }
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_admin_log, p, false));
    }
    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        AdminLogEntity l = getItem(pos);
        h.tvAction.setText(l.actionType);
        h.tvDesc.setText(l.description);
        h.tvTime.setText(new SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(new Date(l.performedAt)));
    }
}
