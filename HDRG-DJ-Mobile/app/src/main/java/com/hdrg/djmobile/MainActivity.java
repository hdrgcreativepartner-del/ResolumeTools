package com.hdrg.djmobile;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int BG=Color.rgb(9,13,18), PANEL=Color.rgb(19,26,34), GREEN=Color.rgb(35,214,165), MUTED=Color.rgb(145,158,170);
    private MediaPlayer[] decks = new MediaPlayer[2];
    private String[] trackNames = {"No track loaded", "No track loaded"};
    private float[] deckVol={1f,1f};
    private SoundPool soundPool;
    private int[] fxIds=new int[16];
    private String[] fxNames=new String[16];
    private TextView[] deckLabels=new TextView[2];
    private TextView[] fxButtons=new TextView[16];
    private float cross=0.5f, master=1f;
    private TextView status;
    private int pickDeck=0, pickPad=0;
    private final int REQ_TRACK=100, REQ_FX=200;

    @Override public void onCreate(Bundle b){ super.onCreate(b);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        soundPool=new SoundPool.Builder().setMaxStreams(24).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).build();
        for(int i=0;i<16;i++) fxNames[i]="FX "+String.format(Locale.US,"%02d",i+1);
        buildUI();
    }
    private TextView text(String s,int size,int color){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); return t; }
    private GradientDrawableLike shape(int color){ return new GradientDrawableLike(color); }
    private LinearLayout vertical(){ LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row(){ LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private TextView button(String s){ TextView t=text(s,14,Color.WHITE); t.setGravity(Gravity.CENTER); t.setPadding(8,14,8,14); t.setBackground(shape(Color.rgb(38,49,61)).drawable()); return t; }
    private void buildUI(){
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); LinearLayout root=vertical(); root.setPadding(16,16,16,24); root.setBackgroundColor(BG); scroll.addView(root); setContentView(scroll);
        LinearLayout head=row(); TextView brand=text("HDRG",24,GREEN); brand.setTypeface(null,Typeface.BOLD); head.addView(brand); TextView title=text("  DJ MOBILE",15,Color.WHITE); title.setTypeface(null,Typeface.BOLD); head.addView(title); TextView ver=text("   BETA 0.1",11,MUTED); head.addView(ver); root.addView(head);
        TextView sub=text("MOBILE MIXER  •  TWO DECKS + SOUND FX",10,MUTED); sub.setPadding(0,4,0,18); root.addView(sub);
        root.addView(sectionTitle("DECKS"));
        LinearLayout decksRow=row(); decksRow.setGravity(Gravity.TOP); root.addView(decksRow);
        decksRow.addView(deckCard(0),new LinearLayout.LayoutParams(0,-2,1)); decksRow.addView(new Space(this),new LinearLayout.LayoutParams(10,1)); decksRow.addView(deckCard(1),new LinearLayout.LayoutParams(0,-2,1));
        root.addView(sectionTitle("MIXER"));
        LinearLayout mix=vertical(); mix.setBackground(shape(PANEL).drawable()); mix.setPadding(14,12,14,12); root.addView(mix);
        mix.addView(label("CROSSFADE     A  ◀────────▶  B")); SeekBar cf=seek(50); mix.addView(cf); cf.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean u){cross=p/100f;applyVolumes();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
        mix.addView(label("MASTER VOLUME")); SeekBar mv=seek(100); mix.addView(mv); mv.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean u){master=p/100f;applyVolumes();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
        root.addView(sectionTitle("SOUND FX  •  16 PADS"));
        TextView hint=text("Tap a pad to play. Long-press to assign an audio file.",11,MUTED); hint.setPadding(2,0,0,10); root.addView(hint);
        for(int r=0;r<4;r++){ LinearLayout fxrow=row(); root.addView(fxrow); for(int c=0;c<4;c++){final int i=r*4+c; TextView p=button(fxNames[i]+"\n＋ LOAD"); p.setTextSize(12); p.setMinHeight(dp(76)); p.setBackground(shape(i%4==0?Color.rgb(25,67,63):Color.rgb(31,42,54)).drawable()); p.setOnClickListener(v->playFx(i)); p.setOnLongClickListener(v->{pickPad=i;pickAudio(REQ_FX);return true;}); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(76),1); lp.setMargins(3,3,3,3); fxrow.addView(p,lp); fxButtons[i]=p; }}
        status=text("Ready • Load tracks and assign your FX samples",11,MUTED); status.setPadding(2,16,2,6); root.addView(status);
        TextView foot=text("HDRG CREATIVE PARTNER  •  EST. MMXII",9,Color.rgb(85,99,112)); foot.setGravity(Gravity.CENTER); foot.setPadding(0,20,0,0); root.addView(foot);
    }
    private TextView sectionTitle(String s){TextView t=text(s,12,GREEN);t.setTypeface(null,Typeface.BOLD);t.setPadding(2,14,2,8);return t;}
    private TextView label(String s){TextView t=text(s,10,MUTED);t.setPadding(0,7,0,2);return t;}
    private SeekBar seek(int p){SeekBar s=new SeekBar(this);s.setMax(100);s.setProgress(p);return s;}
    private View deckCard(int n){LinearLayout card=vertical();card.setBackground(shape(PANEL).drawable());card.setPadding(11,11,11,11);
        TextView name=text(n==0?"DECK A":"DECK B",12,GREEN);name.setTypeface(null,Typeface.BOLD);card.addView(name);
        deckLabels[n]=text(trackNames[n],11,Color.WHITE);deckLabels[n].setMaxLines(2);deckLabels[n].setMinHeight(dp(44));deckLabels[n].setPadding(0,8,0,6);card.addView(deckLabels[n]);
        TextView load=button("＋ LOAD TRACK");load.setTextSize(11);card.addView(load);load.setOnClickListener(v->{pickDeck=n;pickAudio(REQ_TRACK);});
        LinearLayout controls=row(); controls.setPadding(0,8,0,0);card.addView(controls);
        TextView play=button("▶"), stop=button("■"); controls.addView(play,new LinearLayout.LayoutParams(0,dp(42),1)); controls.addView(stop,new LinearLayout.LayoutParams(0,dp(42),1));
        play.setOnClickListener(v->toggleDeck(n));stop.setOnClickListener(v->stopDeck(n));
        card.addView(label("CHANNEL LEVEL"));SeekBar vol=seek(100);card.addView(vol);vol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean u){deckVol[n]=p/100f;applyVolumes();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
        return card;
    }
    private void pickAudio(int req){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("audio/*");startActivityForResult(i,req);}
    @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;Uri uri=data.getData();getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if(req==REQ_TRACK){loadTrack(pickDeck,uri);}else if(req==REQ_FX){loadFx(pickPad,uri);}}
    private void loadTrack(int n,Uri uri){try{if(decks[n]!=null){decks[n].release();decks[n]=null;}MediaPlayer mp=new MediaPlayer();mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());mp.setDataSource(this,uri);mp.setOnPreparedListener(p->{p.setLooping(false);decks[n]=p;applyVolumes();p.start();});mp.setOnCompletionListener(p->status.setText("Track finished • Deck "+(n==0?"A":"B")));mp.setOnErrorListener((p,w,e)->{status.setText("Could not play this audio file");return true;});trackNames[n]=getName(uri);deckLabels[n].setText(trackNames[n]+"\nLoading…");mp.prepareAsync();status.setText("Loading Deck "+(n==0?"A":"B")+"…");}catch(Exception e){status.setText("Load error: "+e.getMessage());}}
    private String getName(Uri u){String p=u.getLastPathSegment();if(p==null)p="Audio file";int k=p.lastIndexOf('/');return k>=0?p.substring(k+1):p;}
    private void toggleDeck(int n){MediaPlayer p=decks[n];if(p==null){status.setText("Load a track on Deck "+(n==0?"A":"B")+" first");return;}if(p.isPlaying())p.pause();else p.start();status.setText((p.isPlaying()?"Playing":"Paused")+" • Deck "+(n==0?"A":"B"));}
    private void stopDeck(int n){if(decks[n]!=null){decks[n].pause();decks[n].seekTo(0);status.setText("Stopped • Deck "+(n==0?"A":"B"));}}
    private void applyVolumes(){float a=master*deckVol[0]*(cross<=0.5f?1f:2f*(1f-cross));float b=master*deckVol[1]*(cross>=0.5f?1f:2f*cross);if(decks[0]!=null)decks[0].setVolume(a,a);if(decks[1]!=null)decks[1].setVolume(b,b);}
    private void loadFx(int i,Uri uri){try{if(fxIds[i]!=0)soundPool.unload(fxIds[i]);try(AssetFileDescriptor afd=getContentResolver().openAssetFileDescriptor(uri,"r")){if(afd==null)throw new IllegalStateException("Cannot open audio file");fxIds[i]=soundPool.load(afd,1);}fxNames[i]=getName(uri);fxButtons[i].setText(fxNames[i]+"\nREADY");status.setText("FX assigned • Pad "+(i+1));}catch(Exception e){status.setText("Could not load FX sample");}}
    private void playFx(int i){if(fxIds[i]==0){status.setText("Hold FX pad "+(i+1)+" to assign a sound");return;}soundPool.play(fxIds[i],1f,1f,1,0,1f);status.setText("FX triggered • "+fxNames[i]);}
    private int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+0.5f);}
    @Override protected void onDestroy(){for(MediaPlayer p:decks)if(p!=null)p.release();if(soundPool!=null)soundPool.release();super.onDestroy();}
    private class GradientDrawableLike{int c;GradientDrawableLike(int color){c=color;}android.graphics.drawable.GradientDrawable drawable(){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(c);d.setCornerRadius(dp(12));return d;}}
}