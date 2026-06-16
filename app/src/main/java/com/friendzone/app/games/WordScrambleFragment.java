package com.friendzone.app.games;
import android.os.*;import android.view.*;import androidx.annotation.*;import androidx.fragment.app.Fragment;import androidx.lifecycle.ViewModelProvider;import com.friendzone.app.databinding.FragmentGameWordScrambleBinding;import com.friendzone.app.vm.GameVM;import com.google.android.material.dialog.MaterialAlertDialogBuilder;import java.util.*;import dagger.hilt.android.AndroidEntryPoint;
/** Sajauk vārdus spēle — atpazīst sajauktu angļu vārdu, katram vārdam ir 15 sekundes. */
@AndroidEntryPoint
public class WordScrambleFragment extends Fragment {
    private FragmentGameWordScrambleBinding b;private GameVM vm;private static final String KEY="WORD_SCRAMBLE";
    private static final String[]WORDS={"android","kotlin","friend","planet","jungle","bridge","castle","dragon","forest","galactic","horizon","imagine","journey","kitchen","leopard","magical","notable","orchard","package","quarter","rainbow","silence","thunder","unicorn","village","welcome","blossom","crystal","diamond","empire"};
    private List<String> shuffled=new ArrayList<>();private int idx=0,score=0,lives=3;private String cur="";private long start=0;private CountDownTimer rt;private static final long RT=15_000;
    @Override public View onCreateView(@NonNull LayoutInflater i,ViewGroup c,Bundle s){b=FragmentGameWordScrambleBinding.inflate(i,c,false);return b.getRoot();}
    @Override public void onViewCreated(@NonNull View v,@Nullable Bundle s){super.onViewCreated(v,s);vm=new ViewModelProvider(this).get(GameVM.class);
        b.toolbar.setNavigationOnClickListener(x -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        b.btnStart.setOnClickListener(x->startGame());b.btnSubmit.setOnClickListener(x->check());b.btnSkip.setOnClickListener(x->skip());b.etAnswer.setOnEditorActionListener((tv,id,ev)->{check();return true;});}
    private void startGame(){score=0;idx=0;lives=3;shuffled=new ArrayList<>(Arrays.asList(WORDS));Collections.shuffle(shuffled);start=System.currentTimeMillis();b.btnStart.setVisibility(View.GONE);next();hud();}
    private void next(){if(idx>=shuffled.size()||lives<=0){end();return;}cur=shuffled.get(idx++);b.tvScrambled.setText(scramble(cur).toUpperCase());b.etAnswer.setText("");b.tvFeedback.setText("");startRT();}
    private String scramble(String w){List<Character> cs=new ArrayList<>();for(char c:w.toCharArray())cs.add(c);String sc;do{Collections.shuffle(cs);StringBuilder sb=new StringBuilder();for(char c:cs)sb.append(c);sc=sb.toString();}while(sc.equals(w)&&w.length()>1);return sc;}
    private void startRT(){if(rt!=null)rt.cancel();rt=new CountDownTimer(RT,100){@Override public void onTick(long ms){b.progressTimer.setProgress((int)((ms/(float)RT)*100));}@Override public void onFinish(){lives--;hud();if(lives<=0)end();else next();}}.start();}
    private void check(){String ans=b.etAnswer.getText().toString().trim().toLowerCase();if(ans.isEmpty())return;if(rt!=null)rt.cancel();if(ans.equals(cur)){int tb=b.progressTimer.getProgress()/10;int pts=cur.length()*2+tb;score+=pts;b.tvFeedback.setText("✅ +"+pts+" pts");b.tvFeedback.setTextColor(requireContext().getColor(android.R.color.holo_green_dark));}else{lives--;b.tvFeedback.setText("❌ "+cur);b.tvFeedback.setTextColor(requireContext().getColor(android.R.color.holo_red_dark));}hud();if(lives<=0){end();return;}b.getRoot().postDelayed(this::next,900);}
    private void skip(){if(rt!=null)rt.cancel();lives--;hud();if(lives<=0)end();else next();}
    private void end(){if(rt!=null)rt.cancel();long dur=System.currentTimeMillis()-start;new MaterialAlertDialogBuilder(requireContext()).setTitle("Spēle beigusies!").setMessage("Rezultāts: "+score+"\nVārdi: "+(idx-1)).setPositiveButton("Iesniegt",(d,w)->vm.submit(KEY,score,dur)).setNegativeButton("Vēlreiz",(d,w)->startGame()).setCancelable(false).show();}
    private void hud(){b.tvScore.setText("Rezultāts: "+score);b.tvWord.setText("Vārds #"+idx);StringBuilder h=new StringBuilder();for(int i=0;i<Math.max(0,lives);i++)h.append("❤️");b.tvLives.setText(h);}
    @Override public void onDestroyView(){super.onDestroyView();if(rt!=null)rt.cancel();b=null;}
}
