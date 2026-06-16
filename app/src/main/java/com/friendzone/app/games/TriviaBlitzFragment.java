package com.friendzone.app.games;
import android.os.*;import android.view.*;import androidx.annotation.*;import androidx.fragment.app.Fragment;import androidx.lifecycle.ViewModelProvider;import com.friendzone.app.databinding.FragmentGameTriviaBlitzBinding;import com.friendzone.app.vm.GameVM;import com.google.android.material.dialog.MaterialAlertDialogBuilder;import dagger.hilt.android.AndroidEntryPoint;
/**
 * Viktorīnas spēle — atbild uz jautājumiem ar 4 atbilžu variantiem, 15 sekundes katram.
 * TODO: Ielādēt pilnu jautājumu banku no res/raw/questions.json (100+ jautājumu)
 */
@AndroidEntryPoint
public class TriviaBlitzFragment extends Fragment {
    private FragmentGameTriviaBlitzBinding b;private GameVM vm;private static final String KEY="TRIVIA_BLITZ";
    private static final String[][]QS={{"Capital of France?","Paris","London","Berlin","Rome","0"},{"Hexagon sides?","5","6","7","8","1"},{"Closest planet to Sun?","Venus","Earth","Mercury","Mars","2"},{"Who wrote Romeo & Juliet?","Dickens","Shakespeare","Austen","Hemingway","1"},{"H2O is?","Salt","Water","Oxygen","Hydrogen","1"}};
    private int idx=0,score=0,correct=0;private long start=0;private CountDownTimer rt;private static final long QT=15_000;
    @Override public View onCreateView(@NonNull LayoutInflater i,ViewGroup c,Bundle s){b=FragmentGameTriviaBlitzBinding.inflate(i,c,false);return b.getRoot();}
    @Override public void onViewCreated(@NonNull View v,@Nullable Bundle s){super.onViewCreated(v,s);vm=new ViewModelProvider(this).get(GameVM.class);
        b.toolbar.setNavigationOnClickListener(x -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        View[]btns={b.btnA,b.btnB,b.btnC,b.btnD};for(int i2=0;i2<4;i2++){final int fi=i2;btns[fi].setOnClickListener(x->answer(fi));}b.btnStart.setOnClickListener(x->startGame());}
    private void startGame(){idx=0;score=0;correct=0;start=System.currentTimeMillis();b.btnStart.setVisibility(View.GONE);show();}
    private void show(){if(idx>=QS.length){end();return;}String[]q=QS[idx];b.tvQuestion.setText(q[0]);b.tvProgress.setText((idx+1)+"/"+QS.length);b.btnA.setText(q[1]);b.btnB.setText(q[2]);b.btnC.setText(q[3]);b.btnD.setText(q[4]);for(View btn:new View[]{b.btnA,b.btnB,b.btnC,b.btnD}){btn.setEnabled(true);btn.setBackground(null);}b.tvScore.setText("Rezultāts: "+score);timer();}
    private void timer(){if(rt!=null)rt.cancel();rt=new CountDownTimer(QT,100){@Override public void onTick(long ms){b.progressTimer.setProgress((int)((ms/(float)QT)*100));}@Override public void onFinish(){highlight();next(1200);}}.start();}
    private void answer(int sel){if(rt!=null)rt.cancel();int ans=Integer.parseInt(QS[idx][5]);View[]btns={b.btnA,b.btnB,b.btnC,b.btnD};for(View btn:btns)btn.setEnabled(false);if(sel==ans){correct++;score+=10+b.progressTimer.getProgress()/10;btns[sel].setBackgroundColor(requireContext().getColor(android.R.color.holo_green_light));}else{btns[sel].setBackgroundColor(requireContext().getColor(android.R.color.holo_red_light));highlight();}b.tvScore.setText("Rezultāts: "+score);next(1000);}
    private void highlight(){int ans=Integer.parseInt(QS[idx][5]);new View[]{b.btnA,b.btnB,b.btnC,b.btnD}[ans].setBackgroundColor(requireContext().getColor(android.R.color.holo_green_dark));}
    private void next(long ms){b.getRoot().postDelayed(()->{if(!isAdded())return;idx++;show();},ms);}
    private void end(){if(rt!=null)rt.cancel();long dur=System.currentTimeMillis()-start;new MaterialAlertDialogBuilder(requireContext()).setTitle("Viktorīna pabeigta! 🧠").setMessage("Rezultāts: "+score+"\nPareizi: "+correct+"/"+QS.length).setPositiveButton("Iesniegt",(d,w)->vm.submit(KEY,score,dur)).setNegativeButton("Vēlreiz",(d,w)->startGame()).setCancelable(false).show();}
    @Override public void onDestroyView(){super.onDestroyView();if(rt!=null)rt.cancel();b=null;}
}
