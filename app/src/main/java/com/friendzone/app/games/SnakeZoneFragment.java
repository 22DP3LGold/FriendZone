package com.friendzone.app.games;
import android.os.Bundle;import android.view.*;import androidx.annotation.*;import androidx.fragment.app.Fragment;import androidx.lifecycle.ViewModelProvider;import com.friendzone.app.databinding.FragmentGameSnakeZoneBinding;import com.friendzone.app.vm.GameVM;import com.google.android.material.dialog.MaterialAlertDialogBuilder;import dagger.hilt.android.AndroidEntryPoint;
/**
 * Čūskas spēles fragments — mitina SnakeView un pārvalda pogas/žestus.
 * TODO: Labot robežas sadursmes aprēķinu; pievienot papildu spējas
 */
@AndroidEntryPoint
public class SnakeZoneFragment extends Fragment {
    private FragmentGameSnakeZoneBinding b;private GameVM vm;private static final String KEY="SNAKE_ZONE";
    @Override public View onCreateView(@NonNull LayoutInflater i,ViewGroup c,Bundle s){b=FragmentGameSnakeZoneBinding.inflate(i,c,false);return b.getRoot();}
    @Override public void onViewCreated(@NonNull View v,@Nullable Bundle s){super.onViewCreated(v,s);vm=new ViewModelProvider(this).get(GameVM.class);
        b.toolbar.setNavigationOnClickListener(x -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        b.btnStart.setOnClickListener(x->{b.btnStart.setVisibility(View.GONE);b.snakeView.startGame((sc,dur)->{if(!isAdded())return;b.btnStart.setVisibility(View.VISIBLE);b.btnStart.setText("Spēlēt vēlreiz");new MaterialAlertDialogBuilder(requireContext()).setTitle("Spēle beigusies 🐍").setMessage("Rezultāts: "+sc).setPositiveButton("Iesniegt",(d,w)->vm.submit(KEY,sc,dur)).setNegativeButton("Vēlreiz",(d,w)->b.btnStart.performClick()).show();});});
        b.btnUp.setOnClickListener(x->b.snakeView.dir(SnakeView.D.UP));b.btnDown.setOnClickListener(x->b.snakeView.dir(SnakeView.D.DOWN));b.btnLeft.setOnClickListener(x->b.snakeView.dir(SnakeView.D.LEFT));b.btnRight.setOnClickListener(x->b.snakeView.dir(SnakeView.D.RIGHT));
        GestureDetector gd=new GestureDetector(requireContext(),new GestureDetector.SimpleOnGestureListener(){@Override public boolean onFling(MotionEvent e1,@NonNull MotionEvent e2,float vx,float vy){float dx=e2.getX()-(e1!=null?e1.getX():0),dy=e2.getY()-(e1!=null?e1.getY():0);if(Math.abs(dx)>Math.abs(dy)&&Math.abs(dx)>80)b.snakeView.dir(dx>0?SnakeView.D.RIGHT:SnakeView.D.LEFT);else if(Math.abs(dy)>80)b.snakeView.dir(dy>0?SnakeView.D.DOWN:SnakeView.D.UP);return true;}});
        b.snakeView.setOnTouchListener((vv,e)->{gd.onTouchEvent(e);vv.performClick();return true;});}
    @Override public void onDestroyView(){super.onDestroyView();b.snakeView.stop();b=null;}
}
