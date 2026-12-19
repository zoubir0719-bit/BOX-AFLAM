
package com.boxmovie.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.text.*;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {

    private static final int PICK_VIDEO=101, PICK_POSTER=102;

    private final int BG=Color.rgb(8,8,10);
    private final int PANEL=Color.rgb(25,23,26);
    private final int RED=Color.rgb(220,35,55);
    private final int MUTED=Color.rgb(160,160,170);

    private LinearLayout root,list;
    private EditText search;
    private Spinner genreFilter,sortFilter;
    private JSONArray movies=new JSONArray();

    private Uri pendingVideo=null,pendingPoster=null;
    private JSONObject editingMovie=null;

    private EditText titleInput,yearInput,genreInput,
            ratingInput,storyInput;

    private String selectedGenre="الكل";
    private int sortMode=0;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        load();
        buildHome();
    }

    private void load() {
        try {
            movies=new JSONArray(getSharedPreferences(
                    "boxmovie",0).getString("movies","[]"));
        } catch(Exception e) {
            movies=new JSONArray();
        }
    }

    private void save() {
        getSharedPreferences("boxmovie",0).edit()
                .putString("movies",movies.toString()).apply();
    }

    private int dp(float v) {
        return (int)(v*getResources().getDisplayMetrics().density+.5f);
    }

    private TextView text(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return t;
    }

    private GradientDrawable bg(int color,int radius) {
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private LinearLayout column() {
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private void buildHome() {

        root=column();
        root.setBackgroundColor(BG);
        root.setPadding(dp(16),dp(16),dp(16),dp(12));
        setContentView(root);

        LinearLayout top=new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView brand=text("BOX MOVIE",24,Color.WHITE,true);
        top.addView(brand,new LinearLayout.LayoutParams(0,dp(45),1));

        TextView rotate=text("↔",23,RED,true);
        rotate.setGravity(Gravity.CENTER);
        rotate.setOnClickListener(v->toggleOrientation());
        top.addView(rotate,new LinearLayout.LayoutParams(dp(45),dp(45)));

        TextView plus=text("＋ إضافة فيلم",14,Color.WHITE,true);
        plus.setGravity(Gravity.CENTER);
        plus.setPadding(dp(13),dp(10),dp(13),dp(10));
        plus.setBackground(bg(RED,20));
        plus.setOnClickListener(v->addMovie());
        top.addView(plus);

        root.addView(top);

        TextView sub=text("مكتبتك السينمائية الخاصة",13,MUTED,false);
        sub.setPadding(0,dp(3),0,dp(15));
        root.addView(sub);

        search=new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(MUTED);
        search.setHint("ابحث عن فيلم...");
        search.setTextSize(14);
        search.setPadding(dp(14),0,dp(14),0);
        search.setBackground(bg(PANEL,12));
        root.addView(search,new LinearLayout.LayoutParams(-1,dp(46)));

        TextView heading=text("أفلامي",19,Color.WHITE,true);
        heading.setPadding(0,dp(17),0,dp(8));
        root.addView(heading);

        LinearLayout filters=new LinearLayout(this);
        filters.setGravity(Gravity.CENTER_VERTICAL);

        genreFilter=new Spinner(this);
        sortFilter=new Spinner(this);

        filters.addView(genreFilter,
                new LinearLayout.LayoutParams(0,dp(45),1));
        filters.addView(sortFilter,
                new LinearLayout.LayoutParams(0,dp(45),1));

        root.addView(filters);

        ScrollView scroll=new ScrollView(this);
        list=column();
        scroll.addView(list);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        String[] sorts={
                "ترتيب: الإضافة",
                "السنة: الأحدث",
                "السنة: الأقدم",
                "التقييم: الأعلى",
                "التقييم: الأقل"
        };

        ArrayAdapter<String> sortAdapter=new ArrayAdapter<>(
                this,android.R.layout.simple_spinner_item,sorts);
        sortAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        sortFilter.setAdapter(sortAdapter);

        sortFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){
                sortMode=pos;
                render();
            }
            public void onNothingSelected(android.widget.AdapterView<?> p){}
        });

        genreFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){
                selectedGenre=p.getItemAtPosition(pos).toString();
                render();
            }
            public void onNothingSelected(android.widget.AdapterView<?> p){}
        });

        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){
                render();
            }
            public void afterTextChanged(Editable e){}
        });

        updateGenres();
    }

    private void toggleOrientation() {
        int current=getResources().getConfiguration().orientation;

        if(current==android.content.res.Configuration.ORIENTATION_LANDSCAPE) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            getSharedPreferences("boxmovie",0).edit()
                    .putBoolean("landscape",false).apply();
        } else {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            getSharedPreferences("boxmovie",0).edit()
                    .putBoolean("landscape",true).apply();
        }
    }

    private void updateGenres() {
        if(genreFilter==null)return;

        LinkedHashSet<String> genres=new LinkedHashSet<>();
        genres.add("الكل");

        for(int i=0;i<movies.length();i++) {
            JSONObject m=movies.optJSONObject(i);
            if(m!=null) {
                String g=m.optString("genre","").trim();
                if(!g.isEmpty())genres.add(g);
            }
        }

        ArrayList<String> values=new ArrayList<>(genres);
        ArrayAdapter<String> adapter=new ArrayAdapter<>(
                this,android.R.layout.simple_spinner_item,values);
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        genreFilter.setAdapter(adapter);

        int index=values.indexOf(selectedGenre);
        genreFilter.setSelection(Math.max(0,index));
    }

    private void render() {
        if(list==null)return;

        list.removeAllViews();

        ArrayList<JSONObject> items=new ArrayList<>();

        String query=search==null?"":search.getText().toString()
                .toLowerCase(Locale.ROOT);

        for(int i=0;i<movies.length();i++) {
            JSONObject m=movies.optJSONObject(i);
            if(m==null)continue;

            String name=m.optString("title","");
            String genre=m.optString("genre","");

            if(!name.toLowerCase(Locale.ROOT).contains(query))continue;

            if(!selectedGenre.equals("الكل") &&
                    !genre.equals(selectedGenre))continue;

            items.add(m);
        }

        Collections.sort(items,(a,b)->{
            switch(sortMode) {
                case 1:
                    return Integer.compare(
                            b.optInt("year",0),a.optInt("year",0));
                case 2:
                    return Integer.compare(
                            a.optInt("year",0),b.optInt("year",0));
                case 3:
                    return Double.compare(
                            getRating(b),getRating(a));
                case 4:
                    return Double.compare(
                            getRating(a),getRating(b));
                default:
                    return Integer.compare(
                            movies.toList().indexOf(b.toMap()),
                            movies.toList().indexOf(a.toMap()));
            }
        });

        for(JSONObject m:items) {
            addMovieCard(m);
        }

        if(items.isEmpty()) {
            TextView empty=text("لا توجد أفلام مطابقة.",14,MUTED,false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0,dp(50),0,dp(50));
            list.addView(empty);
        }
    }

    private double getRating(JSONObject m) {
        try {
            return Double.parseDouble(m.optString("rating","0"));
        } catch(Exception e) {
            return 0;
        }
    }

    private void addMovieCard(JSONObject m) {

        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(10),dp(10),dp(10),dp(10));
        card.setBackground(bg(PANEL,14));

        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(
                -1,dp(142));
        cp.bottomMargin=dp(10);
        list.addView(card,cp);

        ImageView poster=new ImageView(this);
        poster.setScaleType(ImageView.ScaleType.CENTER_CROP);
        poster.setBackground(bg(Color.rgb(40,35,38),8));

        String p=m.optString("poster","");
        if(!p.isEmpty()) {
            try {
                poster.setImageURI(Uri.parse(p));
            } catch(Exception ignored){}
        }

        card.addView(poster,new LinearLayout.LayoutParams(dp(82),dp(122)));

        LinearLayout info=column();
        info.setPadding(dp(12),0,0,0);
        card.addView(info,new LinearLayout.LayoutParams(0,-2,1));

        info.addView(text(m.optString("title"),16,Color.WHITE,true));

        TextView meta=text(
                m.optString("year")+" • "+m.optString("genre"),
                12,MUTED,false);
        meta.setPadding(0,dp(5),0,dp(5));
        info.addView(meta);

        info.addView(text(
                "★ "+m.optString("rating","—"),
                12,RED,true));

        TextView play=text("▶ مشاهدة الفيلم",13,RED,true);
        play.setPadding(0,dp(10),0,0);
        info.addView(play);

        View.OnClickListener open=v->details(m);
        card.setOnClickListener(open);
        poster.setOnClickListener(open);
        play.setOnClickListener(open);
    }

    private EditText field(LinearLayout box,String hint,String value) {
        EditText e=new EditText(this);
        e.setSingleLine(true);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(MUTED);
        e.setHint(hint);
        e.setText(value);
        e.setTextSize(14);
        e.setPadding(dp(12),0,dp(12),0);
        e.setBackground(bg(PANEL,9));

        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(
                -1,dp(46));
        p.bottomMargin=dp(9);
        box.addView(e,p);
        return e;
    }

    private void addMovie() {
        showMovieForm(null);
    }

    private void editMovie(JSONObject m) {
        showMovieForm(m);
    }

    private void showMovieForm(JSONObject old) {

        editingMovie=old;
        pendingVideo=old==null?null:
                Uri.parse(old.optString("video",""));
        pendingPoster=old==null?null:
                (old.optString("poster","").isEmpty()?null:
                Uri.parse(old.optString("poster")));

        LinearLayout form=column();
        form.setPadding(dp(4),dp(4),dp(4),0);

        titleInput=field(form,"اسم الفيلم *",
                old==null?"":old.optString("title",""));

        yearInput=field(form,"سنة الإصدار",
                old==null?"":old.optString("year",""));

        genreInput=field(form,"التصنيف",
                old==null?"":old.optString("genre",""));

        ratingInput=field(form,"التقييم",
                old==null?"":old.optString("rating",""));

        storyInput=new EditText(this);
        storyInput.setTextColor(Color.WHITE);
        storyInput.setHintTextColor(MUTED);
        storyInput.setHint("قصة الفيلم");
        storyInput.setText(old==null?"":old.optString("story",""));
        storyInput.setGravity(Gravity.TOP);
        storyInput.setMinLines(3);
        storyInput.setPadding(dp(12),dp(10),dp(12),dp(10));
        storyInput.setBackground(bg(PANEL,9));
        form.addView(storyInput,new LinearLayout.LayoutParams(-1,dp(90)));

        Button video=button("اختيار / تغيير الفيديو");
        Button poster=button("اختيار / تغيير الملصق");

        form.addView(video);
        form.addView(poster);

        TextView status=text(
                old==null?"اختر ملف الفيديو":
                "يمكنك الاحتفاظ بالملفات الحالية أو تغييرها",
                12,MUTED,false);
        form.addView(status);

        video.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("video/*");
            startActivityForResult(i,PICK_VIDEO);
        });

        poster.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i,PICK_POSTER);
        });

        AlertDialog dialog=new AlertDialog.Builder(this)
                .setTitle(old==null?"إضافة فيلم جديد":"تعديل معلومات الفيلم")
                .setView(form)
                .setNegativeButton("إلغاء",null)
                .setPositiveButton("حفظ",null)
                .create();

        dialog.setOnShowListener(x->{
            dialog.getButton(-1).setTextColor(RED);
            dialog.getButton(-2).setTextColor(MUTED);

            dialog.getButton(-1).setOnClickListener(v->{

                String n=titleInput.getText().toString().trim();

                if(n.isEmpty() || pendingVideo==null) {
                    new AlertDialog.Builder(this)
                            .setMessage("أدخل اسم الفيلم واختر الفيديو.")
                            .setPositiveButton("حسناً",null).show();
                    return;
                }

                try {
                    JSONObject m=old==null?new JSONObject():old;

                    m.put("title",n);
                    m.put("year",yearInput.getText().toString().trim());
                    m.put("genre",genreInput.getText().toString().trim());
                    m.put("rating",ratingInput.getText().toString().trim());
                    m.put("story",storyInput.getText().toString());
                    m.put("video",pendingVideo.toString());
                    m.put("poster",pendingPoster==null?"":pendingPoster.toString());

                    if(old==null)movies.put(m);

                    save();
                    selectedGenre="الكل";
                    updateGenres();
                    render();
                    dialog.dismiss();

                } catch(Exception ignored){}
            });
        });

        dialog.show();
    }

    private Button button(String s) {
        Button b=new Button(this);
        b.setText(s);
        b.setTextColor(RED);
        b.setAllCaps(false);
        b.setBackgroundTintList(ColorStateList.valueOf(PANEL));
        return b;
    }

    @Override
    protected void onActivityResult(int req,int res,Intent data) {
        super.onActivityResult(req,res,data);

        if(res!=RESULT_OK || data==null || data.getData()==null)return;

        Uri u=data.getData();

        try {
            getContentResolver().takePersistableUriPermission(
                    u,data.getFlags() &
                    (Intent.FLAG_GRANT_READ_URI_PERMISSION |
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION));
        } catch(Exception ignored){}

        if(req==PICK_VIDEO) {
            pendingVideo=u;
            Toast.makeText(this,"تم اختيار الفيديو",Toast.LENGTH_SHORT).show();
        } else if(req==PICK_POSTER) {
            pendingPoster=u;
            Toast.makeText(this,"تم اختيار الملصق",Toast.LENGTH_SHORT).show();
        }
    }

    private void details(JSONObject m) {

        LinearLayout box=column();
        box.setPadding(dp(18),dp(12),dp(18),dp(8));

        String p=m.optString("poster","");

        if(!p.isEmpty()) {
            ImageView img=new ImageView(this);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            try {
                img.setImageURI(Uri.parse(p));
            } catch(Exception ignored){}

            LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(
                    dp(132),dp(190));
            ip.gravity=Gravity.CENTER;
            ip.bottomMargin=dp(12);
            box.addView(img,ip);
        }

        TextView title=text(m.optString("title"),21,Color.WHITE,true);
        title.setGravity(Gravity.CENTER);
        box.addView(title);

        TextView meta=text(
                m.optString("year")+" • "+
                m.optString("genre")+" • ★ "+
                m.optString("rating"),13,RED,true);
        meta.setGravity(Gravity.CENTER);
        meta.setPadding(0,dp(8),0,dp(12));
        box.addView(meta);

        TextView story=text(
                m.optString("story","لا توجد قصة مضافة."),
                14,MUTED,false);
        story.setGravity(Gravity.CENTER);
        box.addView(story);

        new AlertDialog.Builder(this)
                .setView(box)
                .setPositiveButton("▶ مشاهدة",(d,w)->play(m))
                .setNeutralButton("تعديل",(d,w)->editMovie(m))
                .setNegativeButton("حذف",(d,w)->deleteMovie(m))
                .show();
    }

    private void play(JSONObject m) {
        try {
            Uri u=Uri.parse(m.getString("video"));
            Intent i=new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(u,"video/*");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(i);
        } catch(Exception e) {
            new AlertDialog.Builder(this)
                    .setMessage("تعذر فتح الفيديو.")
                    .setPositiveButton("حسناً",null).show();
        }
    }

    private void deleteMovie(JSONObject m) {
        new AlertDialog.Builder(this)
                .setTitle("حذف الفيلم")
                .setMessage("هل تريد حذف الفيلم من مكتبتك؟")
                .setNegativeButton("إلغاء",null)
                .setPositiveButton("حذف",(d,w)->{

                    JSONArray next=new JSONArray();

                    for(int i=0;i<movies.length();i++) {
                        JSONObject x=movies.optJSONObject(i);
                        if(x!=null && x!=m)next.put(x);
                    }

                    movies=next;
                    save();
                    updateGenres();
                    render();
                }).show();
    }
}
