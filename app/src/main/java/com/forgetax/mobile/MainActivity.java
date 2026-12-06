package com.forgetax.mobile;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(new GameView());
    }

    final class GameView extends View {
        final Paint p = new Paint(3);
        final SharedPreferences save = getSharedPreferences("forge_save", MODE_PRIVATE);
        final Random rng = new Random();
        final List<String> gallery = new ArrayList<>();
        int tab = 0, grade, gold, playerHp, dragonHp, strikes;
        String message = "Tap the anvil to forge your first sword.";
        float sx, sy;

        GameView() {
            super(MainActivity.this);
            grade = save.getInt("grade", 0);
            gold = save.getInt("gold", 0);
            playerHp = save.getInt("playerHp", 1000);
            dragonHp = save.getInt("dragonHp", 4000);
            strikes = save.getInt("strikes", 0);
            for (int i=0; i<save.getInt("galleryCount",0); i++)
                gallery.add(save.getString("sword"+i, "Forged Sword"));
        }

        void text(Canvas c, String s, float x, float y, int size, int color) {
            p.setColor(color); p.setTextSize(size); p.setFakeBoldText(true);
            c.drawText(s, x, y, p); p.setFakeBoldText(false);
        }
        void panel(Canvas c, float l,float t,float r,float b,int color) {
            p.setColor(color); c.drawRoundRect(new RectF(l,t,r,b),22,22,p);
        }
        int col(String hex) { return android.graphics.Color.parseColor(hex); }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            c.drawColor(col("#101725"));
            text(c,"FORGETAX MOBILE",w*.04f,h*.10f,30,col("#F3D58A"));
            text(c,"Prototype • Forge / Gallery / Dragon",w*.04f,h*.16f,15,col("#AAB8CC"));
            String[] tabs={"FORGE","GALLERY","DRAGON"};
            for(int i=0;i<3;i++){
                float l=w*.04f+i*w*.19f;
                panel(c,l,h*.21f,l+w*.17f,h*.32f,tab==i?col("#365D83"):col("#243449"));
                text(c,tabs[i],l+18,h*.275f,17,col("#FFFFFF"));
            }
            panel(c,w*.04f,h*.38f,w*.96f,h*.90f,col("#1A293B"));
            if(tab==0){
                text(c,"THE FORGE",w*.08f,h*.48f,25,col("#F3D58A"));
                text(c,"Sword enhancement: +"+grade+" / +299",w*.08f,h*.57f,21,col("#FFFFFF"));
                text(c,"Gold: "+gold+"     Strikes: "+strikes,w*.08f,h*.64f,17,col("#B9C9DB"));
                panel(c,w*.08f,h*.70f,w*.42f,h*.82f,col("#8B542E"));
                text(c,"STRIKE ANVIL",w*.13f,h*.77f,20,col("#FFFFFF"));
                panel(c,w*.55f,h*.70f,w*.88f,h*.82f,col("#365D83"));
                text(c,"DISPLAY SWORD",w*.59f,h*.77f,18,col("#FFFFFF"));
            } else if(tab==1){
                text(c,"CITADEL DISPLAY ROOM",w*.08f,h*.48f,24,col("#F3D58A"));
                text(c,"Stored swords: "+gallery.size(),w*.08f,h*.56f,18,col("#FFFFFF"));
                for(int i=0;i<Math.min(5,gallery.size());i++)
                    text(c,(i+1)+". "+gallery.get(i),w*.10f,h*(.64f+i*.045f),16,col("#D8E3F0"));
                if(gallery.isEmpty()) text(c,"Forge a sword, then display it here.",w*.08f,h*.65f,17,col("#B9C9DB"));
            } else {
                text(c,"DRAGON ARENA",w*.08f,h*.48f,25,col("#F3D58A"));
                text(c,"Your HP: "+playerHp+" / 1000",w*.08f,h*.57f,18,col("#FFFFFF"));
                text(c,"Dragon HP: "+dragonHp+" / 4000",w*.08f,h*.64f,18,col("#FFB0A0"));
                panel(c,w*.08f,h*.70f,w*.42f,h*.82f,col("#9B3F36"));
                text(c,"ATTACK",w*.19f,h*.77f,20,col("#FFFFFF"));
                panel(c,w*.55f,h*.70f,w*.88f,h*.82f,col("#365D83"));
                text(c,"BLOCK",w*.65f,h*.77f,20,col("#FFFFFF"));
            }
            text(c,message,w*.05f,h*.96f,14,col("#C8D4E3"));
        }

        void persist(){
            SharedPreferences.Editor e=save.edit().putInt("grade",grade).putInt("gold",gold)
                .putInt("playerHp",playerHp).putInt("dragonHp",dragonHp)
                .putInt("strikes",strikes).putInt("galleryCount",gallery.size());
            for(int i=0;i<gallery.size();i++) e.putString("sword"+i,gallery.get(i));
            e.apply();
        }
        @Override public boolean onTouchEvent(MotionEvent ev) {
            if(ev.getAction()!=MotionEvent.ACTION_UP) return true;
            float x=ev.getX(), y=ev.getY(), w=getWidth(), h=getHeight();
            if(y>h*.21f && y<h*.33f){
                if(x<w*.23f) tab=0; else if(x<w*.42f) tab=1; else if(x<w*.61f) tab=2;
            } else if(tab==0 && y>h*.68f && y<h*.85f){
                if(x<w*.48f){
                    strikes++;
                    if(grade<299 && rng.nextInt(100)<78){ grade++; gold+=10; message="Success! Sword reached +"+grade+"."; }
                    else { gold+=3; message="The strike failed. Try again."; }
                } else {
                    if(grade>0 && gallery.size()<30){
                        gallery.add("Sword +"+grade); message="Sword +"+grade+" placed in the Citadel.";
                    } else message="Forge a sword first.";
                }
            } else if(tab==2 && y>h*.68f && y<h*.85f){
                if(x<w*.48f && dragonHp>0 && playerHp>0){
                    int damage=20+grade*3; dragonHp=Math.max(0,dragonHp-damage);
                    int counter=rng.nextInt(3)==0?90:45; playerHp=Math.max(0,playerHp-counter);
                    message="You dealt "+damage+" damage. Dragon counterattacked for "+counter+".";
                    if(dragonHp==0) message="Dragon defeated! Victory!";
                    if(playerHp==0) message="You were defeated. Start a new challenge after recovery.";
                } else if(x>=w*.48f){
                    int counter=20; playerHp=Math.max(0,playerHp-counter);
                    message="You blocked part of the dragon's attack. HP -"+counter+".";
                }
            }
            persist(); invalidate(); return true;
        }
    }
}
