package com.friendzone.app.games;
import android.content.Context;import android.graphics.*;import android.os.*;import android.util.AttributeSet;import android.view.View;import java.util.*;
import androidx.annotation.NonNull;
/** Čūskas spēles skats — pašu rakstīts Canvas View; čūska pārvietojas ar 200–80 ms ātrumu. */
public class SnakeView extends View {
    public enum D{UP,DOWN,LEFT,RIGHT}
    /** Atzvans spēles beigām ar galarezultātu un ilgumu. */
    public interface CB{void done(int score,long dur);}
    private static final int C=40; // šūnas izmērs pikseļos
    private int cols(){return getWidth()/C;}private int rows(){return getHeight()/C;}
    private final Paint sp=new Paint(),hp=new Paint(),fp=new Paint(),bp=new Paint(),gp=new Paint();
    {sp.setColor(Color.parseColor("#4CAF50"));hp.setColor(Color.parseColor("#1B5E20"));fp.setColor(Color.parseColor("#F44336"));bp.setColor(Color.parseColor("#0D1B2A"));gp.setColor(Color.parseColor("#1A2B3C"));gp.setStrokeWidth(1f);}
    private final Deque<int[]> snake=new ArrayDeque<>();private int[]food={0,0};private D dir=D.RIGHT,nDir=D.RIGHT;private int score=0;private boolean run=false;private long st,speed=200;private CB cb;private final Handler H=new Handler(Looper.getMainLooper());private final Random RND=new Random();
    public SnakeView(Context ctx){super(ctx);}public SnakeView(Context ctx,AttributeSet a){super(ctx,a);}
    /** Sāk jaunu spēli — izveido čūsku vidū, novieto ēdienu un palaiž spēles cilpi. */
    public void startGame(CB c){cb=c;snake.clear();score=0;speed=200;dir=D.RIGHT;nDir=D.RIGHT;st=System.currentTimeMillis();post(()->{int mc=cols()/2,mr=rows()/2;snake.addFirst(new int[]{mc,mr});snake.addFirst(new int[]{mc+1,mr});snake.addFirst(new int[]{mc+2,mr});placeFood();run=true;H.postDelayed(loop,speed);});}
    /** Apstādina spēles cilpi un atceļ visus gaidošos notikumus. */
    public void stop(){run=false;H.removeCallbacksAndMessages(null);}
    /** Iestata nākamo virzienu, ignorējot pretējus (U↔D, L↔R). */
    public void dir(D d){boolean bad=(d==D.UP&&dir==D.DOWN)||(d==D.DOWN&&dir==D.UP)||(d==D.LEFT&&dir==D.RIGHT)||(d==D.RIGHT&&dir==D.LEFT);if(!bad)nDir=d;}
    private final Runnable loop=new Runnable(){@Override public void run(){if(!run)return;tick();if(run)H.postDelayed(this,speed);}};
    private void tick(){dir=nDir;int[]h=snake.peekFirst();if(h==null)return;int[]nh;switch(dir){case UP:nh=new int[]{h[0],h[1]-1};break;case DOWN:nh=new int[]{h[0],h[1]+1};break;case LEFT:nh=new int[]{h[0]-1,h[1]};break;default:nh=new int[]{h[0]+1,h[1]};break;}
        boolean wall=nh[0]<0||nh[0]>=cols()||nh[1]<0||nh[1]>=rows();boolean self=false;for(int[]s:snake)if(s[0]==nh[0]&&s[1]==nh[1]){self=true;break;}
        if(wall||self){run=false;long dur=System.currentTimeMillis()-st;post(()->{if(cb!=null)cb.done(score,dur);});return;}
        snake.addFirst(nh);if(nh[0]==food[0]&&nh[1]==food[1]){score++;placeFood();if(score%5==0)speed=Math.max(80,speed-15);}else snake.removeLast();invalidate();}
    private void placeFood(){List<int[]>em=new ArrayList<>();for(int c=0;c<cols();c++)for(int r=0;r<rows();r++){boolean ok=true;for(int[]s:snake)if(s[0]==c&&s[1]==r){ok=false;break;}if(ok)em.add(new int[]{c,r});}food=em.isEmpty()?new int[]{0,0}:em.get(RND.nextInt(em.size()));}
    @Override protected void onDraw(@NonNull Canvas cv){cv.drawRect(0,0,getWidth(),getHeight(),bp);for(int c=0;c<=cols();c++)cv.drawLine(c*C,0,c*C,getHeight(),gp);for(int r=0;r<=rows();r++)cv.drawLine(0,r*C,getWidth(),r*C,gp);int i=0;for(int[]s:snake){Paint p=i++==0?hp:sp;cv.drawRoundRect(s[0]*C+2f,s[1]*C+2f,(s[0]+1)*C-2f,(s[1]+1)*C-2f,8,8,p);}cv.drawCircle(food[0]*C+C/2f,food[1]*C+C/2f,C/2f-4f,fp);}
}
