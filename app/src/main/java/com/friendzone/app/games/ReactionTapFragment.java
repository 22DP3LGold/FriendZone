package com.friendzone.app.games;
import android.os.*;import android.view.*;import android.view.animation.AnimationUtils;import androidx.annotation.*;import androidx.fragment.app.Fragment;import androidx.lifecycle.ViewModelProvider;import com.friendzone.app.R;import com.friendzone.app.databinding.FragmentGameReactionTapBinding;import com.friendzone.app.vm.GameVM;import com.google.android.material.dialog.MaterialAlertDialogBuilder;import java.util.*;import dagger.hilt.android.AndroidEntryPoint;
/** Reakcijas pieskaršanās spēle — pieskaras parādītajam mērķim pēc iespējas ātrāk 30 sekundēs. */
@AndroidEntryPoint
public class ReactionTapFragment extends Fragment {
    private FragmentGameReactionTapBinding b;private GameVM vm;private static final String KEY="REACTION_TAP";private static final long DUR=30_000;
    private final Handler H=new Handler(Looper.getMainLooper());private final Random RND=new Random();
    private int score=0,misses=0;private boolean running=false,targetOn=false;private long showAt=0,gameStart=0;private final List<Long> times=new ArrayList<>();private CountDownTimer gt;private Runnable showR,hideR;
    @Override public View onCreateView(@NonNull LayoutInflater i,ViewGroup c,Bundle s){b=FragmentGameReactionTapBinding.inflate(i,c,false);return b.getRoot();}
    @Override public void onViewCreated(@NonNull View v,@Nullable Bundle s){super.onViewCreated(v,s);vm=new ViewModelProvider(this).get(GameVM.class);
        b.toolbar.setNavigationOnClickListener(x -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        b.btnStart.setOnClickListener(x->countdown());
        b.targetView.setOnClickListener(x->{if(!running||!targetOn)return;long ms=System.currentTimeMillis()-showAt;times.add(ms);int pts=Math.max(1,10-(int)(ms/100));score+=pts;b.tvLastReaction.setText(ms+"ms +"+pts+" pts");hide();hud();});
        b.gameArea.setOnClickListener(x->{if(!running||targetOn)return;misses++;b.tvLastReaction.setText("Pārāk agri! ❌");hud();});}
    private void countdown(){b.btnStart.setVisibility(View.GONE);b.tvCountdown.setVisibility(View.VISIBLE);int[]n={3};Runnable t=new Runnable(){@Override public void run(){if(!isAdded())return;if(n[0]>0){b.tvCountdown.setText(String.valueOf(n[0]--));H.postDelayed(this,1000);}else{b.tvCountdown.setText("SĀKT!");H.postDelayed(()->{if(!isAdded())return;b.tvCountdown.setVisibility(View.GONE);startGame();},500);}}};H.post(t);}
    private void startGame(){score=0;misses=0;running=true;times.clear();gameStart=System.currentTimeMillis();hud();gt=new CountDownTimer(DUR,100){@Override public void onTick(long ms){b.tvTimer.setText(String.format("%02d:%02d",ms/1000/60,ms/1000%60));b.progressTimer.setProgress((int)((ms/(float)DUR)*100));}@Override public void onFinish(){endGame();}}.start();schedule();}
    private void schedule(){if(!running)return;showR=()->{if(running)show();};H.postDelayed(showR,600+RND.nextInt(1600));}
    private void show(){if(!running)return;int w=b.gameArea.getWidth()-120,h=b.gameArea.getHeight()-120;if(w<=0||h<=0){schedule();return;}b.targetView.setX(RND.nextInt(w));b.targetView.setY(RND.nextInt(h));b.targetView.setVisibility(View.VISIBLE);b.targetView.startAnimation(AnimationUtils.loadAnimation(requireContext(),R.anim.pop_in));targetOn=true;showAt=System.currentTimeMillis();hideR=()->{if(targetOn&&running){misses++;b.tvLastReaction.setText("Pārāk lēni! ❌");hide();hud();}};H.postDelayed(hideR,900);}
    private void hide(){targetOn=false;b.targetView.setVisibility(View.INVISIBLE);if(hideR!=null)H.removeCallbacks(hideR);schedule();}
    private void endGame(){running=false;if(gt!=null)gt.cancel();if(showR!=null)H.removeCallbacks(showR);if(hideR!=null)H.removeCallbacks(hideR);b.targetView.setVisibility(View.INVISIBLE);long dur=System.currentTimeMillis()-gameStart,avg=times.isEmpty()?0:times.stream().mapToLong(Long::longValue).sum()/times.size();new MaterialAlertDialogBuilder(requireContext()).setTitle("Laiks beidzies! ⚡").setMessage("Rezultāts: "+score+"\nTrāpījumi: "+times.size()+"\nGarām: "+misses+(avg>0?"\nVid.: "+avg+"ms":"")).setPositiveButton("Iesniegt",(d,w)->vm.submit(KEY,score,dur)).setNegativeButton("Vēlreiz",(d,w)->countdown()).setCancelable(false).show();}
    private void hud(){b.tvScore.setText("Rezultāts: "+score);b.tvMisses.setText("Garām: "+misses);}
    @Override public void onDestroyView(){super.onDestroyView();running=false;if(gt!=null)gt.cancel();H.removeCallbacksAndMessages(null);b=null;}
}
