// SPDX-License-Identifier: GPL-3.0-only
package org.port007.launcher;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.HashSet;
import android.system.Os;
import java.io.File;
public final class Game extends org.libsdl.app.SDLActivity {
 @Override protected String[] getLibraries(){return new String[]{"SDL3","port007"};}
 @Override protected String getMainFunction(){return "RunVangers";}
 @Override protected void onCreate(Bundle state){
  try{Os.setenv("PORT007_DATA",new File(getNoBackupFilesDir(),"data").getAbsolutePath(),true);}
  catch(android.system.ErrnoException e){throw new IllegalStateException(e);}
  super.onCreate(state);
  if(mLayout==null)return;
  mLayout.setMotionEventSplittingEnabled(true);
  key("↑",KeyEvent.KEYCODE_DPAD_UP,1,1,false);
  key("←",KeyEvent.KEYCODE_DPAD_LEFT,0,0,false);
  key("↓",KeyEvent.KEYCODE_DPAD_DOWN,1,0,false);
  key("→",KeyEvent.KEYCODE_DPAD_RIGHT,2,0,false);
  key("OK",KeyEvent.KEYCODE_ENTER,0,0,true);
  key("Esc",KeyEvent.KEYCODE_ESCAPE,0,1,true);
  key("Пробел",KeyEvent.KEYCODE_SPACE,1,0,true);
 }
 final HashSet<Integer> held=new HashSet<>();
 void release(int code){if(held.remove(code))onNativeKeyUp(code);}
 void clearKeys(){for(int code:new HashSet<>(held))release(code);}
 @Override protected void onPause(){clearKeys();super.onPause();}
 @Override public void onWindowFocusChanged(boolean focus){
  if(!focus)clearKeys();
  super.onWindowFocusChanged(focus);
 }
 void key(String label,int code,int col,int row,boolean right){
  float d=getResources().getDisplayMetrics().density;
  int size=(int)(54*d),gap=(int)(5*d),edge=(int)(22*d);
  Button b=new Button(this);
  b.setText(label);b.setTextSize(label.length()>3?10:17);b.setPadding(0,0,0,0);
  b.setAllCaps(false);b.setAlpha(.60f);b.setFocusable(false);
  RelativeLayout.LayoutParams lp=new RelativeLayout.LayoutParams(size,size);
  lp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
  lp.addRule(right?RelativeLayout.ALIGN_PARENT_RIGHT:RelativeLayout.ALIGN_PARENT_LEFT);
  lp.bottomMargin=edge+row*(size+gap);
  if(right)lp.rightMargin=edge+col*(size+gap);else lp.leftMargin=edge+col*(size+gap);
  b.setOnTouchListener((v,e)->{
   int a=e.getActionMasked();
   if(a==MotionEvent.ACTION_DOWN){
    if(held.add(code))onNativeKeyDown(code);
    v.setPressed(true);
   }else if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL){
    release(code);v.setPressed(false);
   }
   return true;
  });
  mLayout.addView(b,lp);
 }
}
