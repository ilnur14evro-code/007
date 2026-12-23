// SPDX-License-Identifier: GPL-3.0-only
package org.port007.launcher;
import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
public final class Main extends Activity {
 static native boolean checkDeps();
 static native boolean checkEncoding();
 static native boolean checkZlib();
 final ExecutorService worker=Executors.newSingleThreadExecutor();
 TextView status;
 public void onCreate(Bundle b){
  super.onCreate(b);
  LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setPadding(36,48,36,36);
  Button pick=new Button(this); pick.setText("Выбрать папку data");
  pick.setOnClickListener(v->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION),1));
  box.addView(pick); status=new TextView(this); status.setTextSize(18);
  status.setText("Проверка каталогов игры. Файлы не изменяются.");
  try { System.loadLibrary("port007"); status.append(checkDeps()?"\nSDL3 / NET / TOML: OK":"\nОшибка SDL"); status.append(checkEncoding()?"\nCP866: OK":"\nОшибка CP866"); status.append(checkZlib()?"\nARM64: zlib OK":"\nОшибка zlib"); }
  catch(UnsatisfiedLinkError e){ status.append("\nОшибка JNI: "+e.getMessage()); }
  box.addView(status); ScrollView scroll=new ScrollView(this); scroll.addView(box); setContentView(scroll);
  String saved=getPreferences(0).getString("tree",null);
  if(saved!=null) scan(Uri.parse(saved));
 }
 protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(result==RESULT_OK && data!=null && data.getData()!=null) scan(data.getData());
 }
 Map<String,String> folders(Uri tree,String id){
  Map<String,String> out=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
  Uri u=DocumentsContract.buildChildDocumentsUriUsingTree(tree,id);
  try(Cursor c=getContentResolver().query(u,new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME,"document_id","mime_type"},null,null,null)){
   if(c==null) throw new IllegalStateException("Нет ответа от хранилища");
   while(c.moveToNext()) if(DocumentsContract.Document.MIME_TYPE_DIR.equals(c.getString(2))) out.put(c.getString(0),c.getString(1));
  }
  return out;
 }
 void scan(Uri tree){
  worker.execute(()->{
   try{
    String chain=folders(tree,DocumentsContract.getTreeDocumentId(tree)).get("thechain");
    if(chain==null) throw new IllegalArgumentException("Не найден thechain. Выберите папку data.");
    Map<String,String> worlds=folders(tree,chain);
    if(!worlds.containsKey("fostral")) throw new IllegalArgumentException("Нет каталога fostral");
    getContentResolver().takePersistableUriPermission(tree,Intent.FLAG_GRANT_READ_URI_PERMISSION);
    getPreferences(0).edit().putString("tree",tree.toString()).apply();
    show("Найдены каталоги: "+String.join(", ",worlds.keySet())+"\nСодержимое карт не проверено.");
   }catch(Exception e){show("Проверка не пройдена: "+e.getMessage());}
  });
 }
 void show(String s){runOnUiThread(()->status.setText(s));}
 protected void onDestroy(){worker.shutdownNow();super.onDestroy();}
}