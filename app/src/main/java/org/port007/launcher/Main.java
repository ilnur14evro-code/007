// SPDX-License-Identifier: GPL-3.0-only
package org.port007.launcher;
import android.app.*;
import java.io.*;
import java.nio.file.Files;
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
  box.addView(pick);
  Button install=new Button(this); install.setText("Импортировать data в приложение");
  install.setOnClickListener(v->{
   String src=getPreferences(0).getString("tree",null);
   if(src==null){show("Сначала выберите папку data");return;}
   install.setEnabled(false);pick.setEnabled(false);
   worker.execute(()->{
    try{installData(Uri.parse(src));}catch(Exception e){show("Ошибка импорта: "+e.getMessage());}
    finally{runOnUiThread(()->{install.setEnabled(true);pick.setEnabled(true);});}
   });
  });
  box.addView(install);
  Button play=new Button(this);play.setText("Запустить игру");
  play.setOnClickListener(v->{
   if(!new File(getNoBackupFilesDir(),"data/thechain/fostral").isDirectory()){show("Сначала импортируйте папку data");return;}
   startActivity(new Intent(this,Game.class));
  });
  box.addView(play); status=new TextView(this); status.setTextSize(18);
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
 int count;
 long bytes;
 final byte[] buf=new byte[131072];
 synchronized static void erase(File path)throws IOException{
  if(path.isDirectory()&&!Files.isSymbolicLink(path.toPath())){
   File[] items=path.listFiles();
   if(items==null)throw new IOException("Не удалось прочитать каталог");
   for(File item:items)erase(item);
  }
  Files.deleteIfExists(path.toPath());
 }
 void installData(Uri tree)throws IOException{
  synchronized(Main.class){
   File root=getNoBackupFilesDir(), temp=new File(root,"incoming"), live=new File(root,"data");
   if(live.exists())throw new IOException("data уже установлена. Перезапись отключена.");
   erase(temp);
   Files.createDirectory(temp.toPath());
   count=0;bytes=0;show("Копирование игровых ресурсов…");
   try{
    copyTree(tree,DocumentsContract.getTreeDocumentId(tree),temp,0);
    File world=new File(temp,"thechain/fostral");
    try(java.util.stream.Stream<java.nio.file.Path> paths=Files.walk(world.toPath())){
     if(!paths.anyMatch(x->x.toFile().isFile()&&x.toFile().length()>0))throw new IOException("Фострал пуст");
    }
    Files.move(temp.toPath(),live.toPath(),java.nio.file.StandardCopyOption.ATOMIC_MOVE);
    show("Импорт завершён: "+count+" файлов, "+bytes/1048576+" МиБ. Полнота ресурсов не проверена.");
   }finally{erase(temp);}
  }
 }
 void copyTree(Uri tree,String id,File dir,int depth)throws IOException{
  if(depth>32)throw new IOException("Слишком глубокая вложенность");
  Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,id);
  try(Cursor c=getContentResolver().query(children,new String[]{"_display_name","document_id","mime_type","_size"},null,null,null)){
   if(c==null||c.getExtras().getBoolean(DocumentsContract.EXTRA_LOADING))throw new IOException("Дождитесь загрузки каталога");
   while(c.moveToNext()){
    String name=c.getString(0);
    if(name==null||name.isEmpty()||name.equals(".")||name.equals("..")||name.contains("/")||name.indexOf(92)>=0)throw new IOException("Недопустимое имя файла");
    if(depth==0&&name.equalsIgnoreCase("thechain")||depth==1&&name.equalsIgnoreCase("fostral"))name=name.toLowerCase(Locale.ROOT);
    File target=new File(dir,name);
    if(DocumentsContract.Document.MIME_TYPE_DIR.equals(c.getString(2))){
     Files.createDirectory(target.toPath());copyTree(tree,c.getString(1),target,depth+1);continue;
    }
    Uri file=DocumentsContract.buildDocumentUriUsingTree(tree,c.getString(1));
    try(InputStream in=getContentResolver().openInputStream(file);OutputStream out=Files.newOutputStream(target.toPath(),java.nio.file.StandardOpenOption.CREATE_NEW)){
     if(in==null)throw new IOException(name);
     for(int n;(n=in.read(buf))!=-1;){
      if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();
      if(dir.getUsableSpace()<67108864L+n)throw new IOException("Недостаточно места");
      out.write(buf,0,n);bytes+=n;
     }
    }
    if(!c.isNull(3)&&c.getLong(3)>=0&&target.length()!=c.getLong(3))throw new IOException("Неполный файл: "+name);
    if(++count%50==0)show("Скопировано файлов: "+count+", "+bytes/1048576+" МиБ");
   }
  }
 }
 void show(String s){runOnUiThread(()->status.setText(s));}
 protected void onDestroy(){worker.shutdownNow();super.onDestroy();}
}