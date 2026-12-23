// SPDX-License-Identifier: GPL-3.0-only
package org.port007.launcher;
import android.os.Bundle;
import android.system.Os;
import java.io.File;
public final class Game extends org.libsdl.app.SDLActivity {
 @Override protected String[] getLibraries(){return new String[]{"SDL3","port007"};}
 @Override protected String getMainFunction(){return "RunVangers";}
 @Override protected void onCreate(Bundle state){
  try{Os.setenv("PORT007_DATA",new File(getNoBackupFilesDir(),"data").getAbsolutePath(),true);}
  catch(android.system.ErrnoException e){throw new IllegalStateException(e);}
  super.onCreate(state);
 }
}
