package com.boxmovie.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final int PICK_VIDEO=101, PICK_POSTER=102;
    private final int BG=Color.rgb(9,10,13), PANEL=Color.rgb(22,24,30), GOLD=Color.rgb(214,168,75), MUTED=Color.rgb(155,160,170);
    private LinearLayout root, list; private EditText search; private JSONArray movies=new JSONArray();
    private Uri pendingVideo=null, pendingPoster=null; private EditText titleInput, yearInput, genreInput, ratingInput, storyInput;

    @Override public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG); load(); buildHome();}
    private void load(){try{movies=new JSONArray(getSharedPreferences("boxmovie",0).getString("movies","[]"));}catch(Exception e){movies=new JSONArray();}}
    private void save(){getSharedPreferences("boxmovie",0).edit().putString("movies",movies.toString()).apply();}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private void buildHome(){
        root=column();root.setBackgroundColor(BG);root.setPadding(dp(18),dp(18),dp(18),dp(12));setContentView(root);
        LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand=text("BOX MOVIE",24,Color.WHITE,true);top.addView(brand,new LinearLayout.LayoutParams(0,dp(42),1));
        TextView plus=text("＋ إضافة فيلم",14,BG,true);plus.setGravity(Gravity.CENTER);plus.setPadding(dp(14),dp(10),dp(14),dp(10));plus.setBackground(bg(GOLD,22));plus.setOnClickListener(v->addMovie());top.addView(plus);root.addView(top);
        TextView sub=text("مكتبتك السينمائية الخاصة",13,MUTED,false);sub.setPadding(0,dp(3),0,dp(16));root.addView(sub);
        search=new EditText(this);search.setSingleLine(true);search.setTextColor(Color.WHITE);search.setHintTextColor(MUTED);search.setHint("ابحث عن فيلم...");search.setTextSize(14);search.setPadding(dp(14),0,dp(14),0);search.setBackground(bg(PANEL,12));root.addView(search,new LinearLayout.LayoutParams(-1,dp(46)));
        TextView heading=text("أفلامي",19,Color.WHITE,true);heading.setPadding(0,dp(20),0,dp(12));root.addView(heading);
        ScrollView scroll=new ScrollView(this);list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){render(s.toString());}public void afterTextChanged(android.text.Editable e){}});
        render("");
    }
    private void render(String query){list.removeAllViews();int shown=0;
        for(int i=movies.length()-1;i>=0;i--){JSONObject m=movies.optJSONObject(i);if(m==null)continue;String name=m.optString("title","بدون عنوان");if(!name.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))continue;shown++;
            LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.HORIZONTAL);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(10),dp(10),dp(10),dp(10));card.setBackground(bg(PANEL,14));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(142));cp.bottomMargin=dp(10);list.addView(card,cp);
            ImageView poster=new ImageView(this);poster.setScaleType(ImageView.ScaleType.CENTER_CROP);poster.setBackground(bg(Color.rgb(39,40,45),8));String p=m.optString("poster","");if(!p.isEmpty())try{poster.setImageURI(Uri.parse(p));}catch(Exception ignored){}card.addView(poster,new LinearLayout.LayoutParams(dp(82),dp(122)));
            LinearLayout info=column();info.setPadding(dp(12),0,0,0);card.addView(info,new LinearLayout.LayoutParams(0,-2,1));info.addView(text(name,16,Color.WHITE,true));String meta=m.optString("year","")+"  •  "+m.optString("genre","");TextView mt=text(meta,12,MUTED,false);mt.setPadding(0,dp(5),0,dp(5));info.addView(mt);info.addView(text("★ "+m.optString("rating","—"),12,GOLD,true));TextView play=text("▶  مشاهدة الفيلم",13,GOLD,true);play.setPadding(0,dp(10),0,0);info.addView(play);
            View.OnClickListener open=v->details(m);card.setOnClickListener(open);play.setOnClickListener(open);poster.setOnClickListener(open);
        }
        if(shown==0){TextView empty=text(movies.length()==0?"مكتبتك فارغة حالياً\nاضغط «إضافة فيلم» لبدء إنشاء مجموعتك.":"لا توجد نتائج مطابقة.",14,MUTED,false);empty.setGravity(Gravity.CENTER);empty.setPadding(dp(20),dp(55),dp(20),dp(55));list.addView(empty);}
    }
    private EditText field(LinearLayout box,String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setTextColor(Color.WHITE);e.setHintTextColor(MUTED);e.setHint(hint);e.setTextSize(14);e.setPadding(dp(12),0,dp(12),0);e.setBackground(bg(PANEL,9));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(46));p.bottomMargin=dp(9);box.addView(e,p);return e;}
    private void addMovie(){
        pendingVideo=null;pendingPoster=null;LinearLayout form=column();form.setPadding(dp(4),dp(4),dp(4),0);
        titleInput=field(form,"اسم الفيلم *");yearInput=field(form,"سنة الإصدار");genreInput=field(form,"التصنيف (أكشن، كوميديا...)");ratingInput=field(form,"التقييم (مثلاً 8.5)");storyInput=new EditText(this);storyInput.setTextColor(Color.WHITE);storyInput.setHintTextColor(MUTED);storyInput.setHint("قصة الفيلم (اختياري)");storyInput.setGravity(Gravity.TOP);storyInput.setMinLines(3);storyInput.setPadding(dp(12),dp(10),dp(12),dp(10));storyInput.setBackground(bg(PANEL,9));form.addView(storyInput,new LinearLayout.LayoutParams(-1,dp(90)));
        Button video=button("اختيار ملف الفيديو");Button poster=button("اختيار ملصق من الصور (اختياري)");TextView status=text("لم يتم اختيار فيديو بعد",12,MUTED,false);form.addView(video);form.addView(poster);form.addView(status);
        video.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("video/*");startActivityForResult(i,PICK_VIDEO);});
        poster.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/*");startActivityForResult(i,PICK_POSTER);});
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("إضافة فيلم جديد").setView(form).setNegativeButton("إلغاء",null).setPositiveButton("حفظ الفيلم",null).create();
        dialog.setOnShowListener(x->{dialog.getButton(-1).setTextColor(GOLD);dialog.getButton(-2).setTextColor(MUTED);dialog.getButton(-1).setOnClickListener(v->{String n=titleInput.getText().toString().trim();if(n.isEmpty()||pendingVideo==null){new AlertDialog.Builder(this).setMessage("أدخل اسم الفيلم واختر ملف الفيديو أولاً.").setPositiveButton("حسناً",null).show();return;}try{JSONObject m=new JSONObject();m.put("title",n);m.put("year",yearInput.getText().toString());m.put("genre",genreInput.getText().toString());m.put("rating",ratingInput.getText().toString());m.put("story",storyInput.getText().toString());m.put("video",pendingVideo.toString());m.put("poster",pendingPoster==null?"":pendingPoster.toString());movies.put(m);save();dialog.dismiss();render(search==null?"":search.getText().toString());}catch(Exception ignored){}});});dialog.show();
    }
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(GOLD);b.setAllCaps(false);b.setBackgroundTintList(ColorStateList.valueOf(PANEL));return b;}
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(res!=RESULT_OK||data==null||data.getData()==null)return;Uri u=data.getData();try{getContentResolver().takePersistableUriPermission(u,data.getFlags()&(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION));}catch(Exception ignored){}if(req==PICK_VIDEO){pendingVideo=u;Toast.makeText(this,"تم اختيار ملف الفيديو",Toast.LENGTH_SHORT).show();}else if(req==PICK_POSTER){pendingPoster=u;Toast.makeText(this,"تم اختيار الملصق",Toast.LENGTH_SHORT).show();}}
    private void details(JSONObject m){
        LinearLayout box=column();box.setPadding(dp(18),dp(12),dp(18),dp(8));String p=m.optString("poster","");if(!p.isEmpty()){ImageView img=new ImageView(this);img.setScaleType(ImageView.ScaleType.CENTER_CROP);try{img.setImageURI(Uri.parse(p));}catch(Exception ignored){}LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(132),dp(190));ip.gravity=Gravity.CENTER;ip.bottomMargin=dp(12);box.addView(img,ip);}
        TextView title=text(m.optString("title"),21,Color.WHITE,true);title.setGravity(Gravity.CENTER);box.addView(title);TextView meta=text(m.optString("year")+"  •  "+m.optString("genre")+"  •  ★ "+m.optString("rating"),13,GOLD,true);meta.setGravity(Gravity.CENTER);meta.setPadding(0,dp(8),0,dp(12));box.addView(meta);TextView story=text(m.optString("story","لا توجد قصة مضافة."),14,MUTED,false);story.setGravity(Gravity.CENTER);box.addView(story);
        new AlertDialog.Builder(this).setView(box).setPositiveButton("▶ مشاهدة",(d,w)->play(m)).setNeutralButton("تعديل / حذف",(d,w)->editOrDelete(m)).setNegativeButton("إغلاق",null).show();
    }
    private void play(JSONObject m){try{Uri u=Uri.parse(m.getString("video"));Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(u,"video/*");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(i);}catch(Exception e){new AlertDialog.Builder(this).setMessage("تعذر فتح الفيديو. ربما نُقل الملف أو حُذفت صلاحية الوصول إليه.").setPositiveButton("حسناً",null).show();}}
    private void editOrDelete(JSONObject m){new AlertDialog.Builder(this).setTitle("إدارة الفيلم").setItems(new String[]{"حذف من المكتبة"},(d,w)->{JSONArray next=new JSONArray();for(int i=0;i<movies.length();i++){JSONObject x=movies.optJSONObject(i);if(x!=m && !x.toString().equals(m.toString()))next.put(x);}movies=next;save();render(search==null?"":search.getText().toString());}).show();}
}
