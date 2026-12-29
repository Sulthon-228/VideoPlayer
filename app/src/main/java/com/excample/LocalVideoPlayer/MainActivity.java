package com.example.localvideoplayer;

import android.Manifest;
import android.app.Activity;
import android.content.ContentUris;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class MainActivity extends Activity {
  static class Video { String name; Uri uri; Video(String n, Uri u){name=n;uri=u;} }
  final ArrayList<Video> videos = new ArrayList<>();
  LinearLayout root, list; VideoView player; TextView heading; int current=-1;
  int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  TextView label(String text,int size){TextView t=new TextView(this);t.setText(text);t.setTextColor(Color.WHITE);t.setTextSize(size);t.setPadding(dp(16),dp(12),dp(16),dp(12));return t;}
  @Override public void onCreate(Bundle b){super.onCreate(b);showHome(); if(hasAccess())load();else requestPermissions(new String[]{Build.VERSION.SDK_INT>=33?Manifest.permission.READ_MEDIA_VIDEO:Manifest.permission.READ_EXTERNAL_STORAGE},10);}
  boolean hasAccess(){return checkSelfPermission(Build.VERSION.SDK_INT>=33?Manifest.permission.READ_MEDIA_VIDEO:Manifest.permission.READ_EXTERNAL_STORAGE)==PackageManager.PERMISSION_GRANTED;}
  @Override public void onRequestPermissionsResult(int code,String[] permissions,int[] grants){super.onRequestPermissionsResult(code,permissions,grants);if(code==10){if(hasAccess())load();else {heading.setText("Izin video diperlukan. Ketuk untuk mencoba lagi.");heading.setOnClickListener(v->requestPermissions(new String[]{Build.VERSION.SDK_INT>=33?Manifest.permission.READ_MEDIA_VIDEO:Manifest.permission.READ_EXTERNAL_STORAGE},10));}}}
  void showHome(){root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.rgb(15,19,28));setContentView(root);heading=label("Video di perangkat",22);root.addView(heading);ScrollView sc=new ScrollView(this);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);sc.addView(list);}
  void load(){videos.clear();Uri collection=MediaStore.Video.Media.EXTERNAL_CONTENT_URI;String[] columns={MediaStore.Video.Media._ID,MediaStore.Video.Media.DISPLAY_NAME};try(Cursor c=getContentResolver().query(collection,columns,null,null,null)){if(c!=null){int id=c.getColumnIndexOrThrow(MediaStore.Video.Media._ID),name=c.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME);while(c.moveToNext())videos.add(new Video(c.getString(name),ContentUris.withAppendedId(collection,c.getLong(id))));}}catch(Exception e){heading.setText("Gagal membaca video: "+e.getMessage());return;}Collections.sort(videos,Comparator.comparing(v->v.name.toLowerCase()));renderList();}
  void renderList(){list.removeAllViews();heading.setText("Video di perangkat ("+videos.size()+")");if(videos.isEmpty()){list.addView(label("Tidak ada video yang dapat diakses.",16));return;}for(int i=0;i<videos.size();i++){final int idx=i;TextView row=label("▶  "+videos.get(i).name,16);row.setBackgroundColor(i%2==0?0xff222b3c:0xff192231);list.addView(row,new LinearLayout.LayoutParams(-1,-2));row.setOnClickListener(v->play(idx));}}
  void play(int index){if(index<0||index>=videos.size())return;current=index;root.removeAllViews();TextView title=label(videos.get(index).name,17);root.addView(title);player=new VideoView(this);root.addView(player,new LinearLayout.LayoutParams(-1,dp(245)));MediaController controls=new MediaController(this);controls.setAnchorView(player);player.setMediaController(controls);player.setOnCompletionListener(mp->{if(current+1<videos.size())play(current+1);});player.setOnErrorListener((mp,what,extra)->{Toast.makeText(this,"Video tidak dapat diputar",Toast.LENGTH_LONG).show();return true;});player.setVideoURI(videos.get(index).uri);player.start();TextView next=label("Antrean berikutnya",20);root.addView(next);ScrollView scroll=new ScrollView(this);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));LinearLayout queue=new LinearLayout(this);queue.setOrientation(LinearLayout.VERTICAL);scroll.addView(queue);for(int i=index+1;i<videos.size();i++){final int pos=i;TextView item=label("▶  "+videos.get(i).name,15);queue.addView(item);item.setOnClickListener(v->play(pos));}if(index==videos.size()-1)queue.addView(label("Akhir antrean",15));TextView back=label("‹  Semua video",16);back.setGravity(Gravity.CENTER);root.addView(back);back.setOnClickListener(v->{player.stopPlayback();current=-1;showHome();renderList();});}
  @Override public void onBackPressed(){if(current>=0){player.stopPlayback();current=-1;showHome();renderList();}else super.onBackPressed();}
  @Override protected void onPause(){super.onPause();if(player!=null&&current>=0)player.pause();}
}
