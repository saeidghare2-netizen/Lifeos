package com.lifeos.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(9,13,11), PANEL = Color.rgb(20,27,23);
    private final int GREEN = Color.rgb(57,217,138), MUTED = Color.rgb(157,174,164), WHITE = Color.WHITE;
    private SharedPreferences prefs;
    private LinearLayout content;
    private String page = "home";

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        prefs = getSharedPreferences("lifeos", MODE_PRIVATE);
        showShell();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.RIGHT); t.setTypeface(null, bold ? Typeface.BOLD : Typeface.NORMAL);
        t.setPadding(0, 5, 0, 5); return t;
    }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); return l;
    }
    private void add(LinearLayout parent, View v, int h) {
        parent.addView(v, new LinearLayout.LayoutParams(-1, h));
    }
    private void gap(LinearLayout p, int h) { View v = new View(this); p.addView(v, new LinearLayout.LayoutParams(1,h)); }
    private TextView button(String label, Runnable action) {
        TextView b = text(label, 15, WHITE, true); b.setGravity(Gravity.CENTER); b.setPadding(14,14,14,14);
        b.setBackground(shape(Color.rgb(31,83,57), 22)); b.setOnClickListener(v -> action.run()); return b;
    }
    private void showShell() {
        LinearLayout shell = column(); shell.setBackgroundColor(BG);
        ScrollView scroll = new ScrollView(this); content = column(); content.setPadding(22,20,22,18);
        scroll.addView(content); shell.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav = new LinearLayout(this); nav.setBackgroundColor(PANEL); nav.setPadding(8,10,8,10);
        String[][] tabs = {{"خانه","home"},{"ژورنال","journal"},{"عادت‌ها","habits"},{"اهداف","goals"},{"گزارش","report"}};
        for (String[] tab : tabs) {
            TextView item = text(tab[0],12, tab[1].equals(page)?GREEN:MUTED,true); item.setGravity(Gravity.CENTER);
            nav.addView(item,new LinearLayout.LayoutParams(0,55,1)); item.setOnClickListener(v->{page=tab[1]; render();});
        }
        shell.addView(nav); setContentView(shell); render();
    }
    private void card(String title, String subtitle) {
        LinearLayout box = column(); box.setPadding(18,14,18,14); box.setBackground(shape(PANEL,24));
        add(box,text(title,17,WHITE,true),-2); add(box,text(subtitle,13,MUTED,false),-2);
        content.addView(box,new LinearLayout.LayoutParams(-1,-2)); gap(content,12);
    }
    private void title(String s) { add(content,text(s,25,WHITE,true),-2); }
    private EditText field(String hint, String key, int lines) {
        EditText e = new EditText(this); e.setTextColor(WHITE); e.setHintTextColor(MUTED); e.setHint(hint);
        e.setText(prefs.getString(key,"")); e.setTextSize(15); e.setGravity(Gravity.TOP|Gravity.RIGHT);
        e.setMinLines(lines); e.setPadding(14,12,14,12); e.setBackground(shape(PANEL,18));
        e.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); return e;
    }
    private void saveField(EditText e, String key) { prefs.edit().putString(key,e.getText().toString()).apply(); }
    private void render() {
        content.removeAllViews();
        if(page.equals("home")) home();
        else if(page.equals("journal")) journal();
        else if(page.equals("habits")) habits();
        else if(page.equals("goals")) goals();
        else report();
    }
    private void home() {
        String date = new SimpleDateFormat("EEEE، d MMMM", new Locale("fa")).format(new Date());
        add(content,text("LIFE OS",13,GREEN,true),-2); title("داشبورد زندگی"); add(content,text(date,13,MUTED,false),-2); gap(content,18);
        card("امروز، یک قدم بهتر","به جای کامل بودن، روی استمرار تمرکز کن.");
        int streak = prefs.getInt("journal_days",0);
        card("ثبت ژورنال","روزهای ثبت‌شده: "+streak+"  •  رضایت پایه: ۵ از ۱۰");
        add(content,button("شروع ژورنال امروز",()->{page="journal";render();}),-2); gap(content,10);
        add(content,button("ثبت حال و انرژی",()->{page="report";render();}),-2); gap(content,10);
        card("سه اولویت LIFE OS","۱. ژورنال صبح و شب\n۲. زمان بیداری نسبتاً ثابت\n۳. یک کار مهم در هر روز کاری");
    }
    private void journal() {
        title("ژورنال روزانه"); add(content,text("صبح | برنامه‌ریزی",16,GREEN,true),-2); gap(content,6);
        EditText morning = field("امروز چه احساسی دارم؟ مهم‌ترین اولویتم چیست؟ چه چیزی ممکن است مانعم شود؟","morning_"+today(),4);
        add(content,morning,-2); gap(content,12);
        add(content,text("شب | بازنگری",16,GREEN,true),-2); gap(content,6);
        EditText evening = field("امروز چه اتفاقی افتاد؟ چه چیزی یاد گرفتم؟ فردا چه چیزی را بهتر می‌کنم؟","evening_"+today(),5);
        add(content,evening,-2); gap(content,12);
        add(content,button("ذخیره ژورنال",()->{
            saveField(morning,"morning_"+today()); saveField(evening,"evening_"+today());
            prefs.edit().putInt("journal_days",prefs.getInt("journal_days",0)+1).apply();
            Toast.makeText(this,"ژورنال ذخیره شد",Toast.LENGTH_SHORT).show();
        }),-2);
    }
    private String today(){ return new SimpleDateFormat("yyyyMMdd",Locale.US).format(new Date()); }
    private void habits() {
        title("ردیاب عادت‌ها"); add(content,text("عادت‌های پیشنهادی ماه اول",14,MUTED,false),-2); gap(content,12);
        String[] names={"ژورنال صبح و شب","۲۰ دقیقه مطالعه یا یادگیری","۲۰ دقیقه تحرک","رعایت زمان خواب هدف","انجام اولویت اصلی روز"};
        for(String n:names){
            CheckBox c=new CheckBox(this); c.setText(n); c.setTextColor(WHITE); c.setButtonTintList(android.content.res.ColorStateList.valueOf(GREEN));
            c.setChecked(prefs.getBoolean("habit_"+today()+n,false));
            c.setOnCheckedChangeListener((b,v)->prefs.edit().putBoolean("habit_"+today()+n,v).apply());
            content.addView(c); gap(content,6);
        }
        card("یادآوری","روزهای سخت، نسخه حداقلی را انجام بده. زنجیره استمرار مهم‌تر از کمال است.");
    }
    private void goals() {
        title("اهداف من"); add(content,text("هدف سه‌ماهه",16,GREEN,true),-2); gap(content,8);
        EditText goal=field("چه نتیجه مشخصی می‌خواهم به دست بیاورم؟","goal_main",3); add(content,goal,-2); gap(content,10);
        EditText why=field("چرا این هدف برای من مهم است؟","goal_why",3); add(content,why,-2); gap(content,10);
        EditText next=field("قدم بعدی قابل انجام چیست؟","goal_next",2); add(content,next,-2); gap(content,12);
        add(content,button("ذخیره هدف",()->{saveField(goal,"goal_main");saveField(why,"goal_why");saveField(next,"goal_next");Toast.makeText(this,"هدف ذخیره شد",0).show();}),-2);
    }
    private void report() {
        title("حال و گزارش"); add(content,text("حال امروزت چطور است؟",15,GREEN,true),-2); gap(content,8);
        String[] moods={"عالی","خوب","معمولی","ضعیف","خیلی بد"};
        Spinner mood=new Spinner(this); mood.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,moods));
        String old=prefs.getString("mood_"+today(),"خوب"); int ix=0; for(int i=0;i<moods.length;i++)if(moods[i].equals(old))ix=i; mood.setSelection(ix); content.addView(mood);
        gap(content,12); add(content,text("انرژی از ۱۰",14,WHITE,true),-2);
        SeekBar energy=new SeekBar(this); energy.setMax(9); energy.setProgress(prefs.getInt("energy_"+today(),6)); energy.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN)); content.addView(energy);
        gap(content,12); add(content,text("استرس از ۱۰",14,WHITE,true),-2);
        SeekBar stress=new SeekBar(this); stress.setMax(9); stress.setProgress(prefs.getInt("stress_"+today(),2)); stress.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN)); content.addView(stress);
        gap(content,12); EditText note=field("چه چیزی بیشترین تأثیر را بر حال امروز من گذاشت؟","trigger_"+today(),3); add(content,note,-2); gap(content,12);
        add(content,button("ذخیره وضعیت امروز",()->{
            prefs.edit().putString("mood_"+today(),mood.getSelectedItem().toString()).putInt("energy_"+today(),energy.getProgress()+1).putInt("stress_"+today(),stress.getProgress()+1).putString("trigger_"+today(),note.getText().toString()).apply();
            Toast.makeText(this,"وضعیت امروز ذخیره شد",0).show();
        }),-2);
        gap(content,12); card("حریم خصوصی","اطلاعات این نسخه به صورت محلی در حافظه برنامه ذخیره می‌شود.");
    }
}
