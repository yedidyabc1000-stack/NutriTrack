package com.yedidyabc1000.tipuach;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends android.app.Activity {
    private AppDb db;
    private LinearLayout root;
    private LinearLayout body;
    private String screen = "home";
    private long selectedCategory = -1;
    private String historyDate = AppDb.day();
    private int blue = Color.rgb(47, 105, 151);
    private int green = Color.rgb(44, 151, 103);
    private int textColor = Color.rgb(37, 52, 67);
    private int muted = Color.rgb(105, 119, 132);
    private int bgColor() { return isDark()?Color.rgb(28,34,41):Color.rgb(242,246,249); }
    private int panelColor() { return isDark()?Color.rgb(43,51,60):Color.WHITE; }
    private int mainText() { return isDark()?Color.rgb(239,243,247):textColor; }
    private int secondaryText() { return isDark()?Color.rgb(183,194,204):muted; }
    private boolean isDark() { return db!=null && "1".equals(db.setting("dark_mode","0")); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if (Build.VERSION.SDK_INT>=21) {
            getWindow().setStatusBarColor(Color.rgb(34,77,111));
            getWindow().setNavigationBarColor(Color.rgb(34,77,111));
        }
        db = new AppDb(this);
        scheduleSavedReminders();
        showHome();
    }

    private int dp(float v) { return (int)(v*getResources().getDisplayMetrics().density+0.5f); }

    private void begin(String title,String subtitle) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(10),dp(7),dp(10),dp(6));
        root.setBackgroundColor(bgColor());
        setContentView(root);

        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextColor(mainText());
        heading.setTextSize(21);
        heading.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        heading.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        root.addView(heading,new LinearLayout.LayoutParams(-1,dp(34)));

        if(subtitle!=null && subtitle.length()>0) {
            TextView sub=new TextView(this); sub.setText(subtitle); sub.setTextSize(12);
            sub.setTextColor(secondaryText()); sub.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
            root.addView(sub,new LinearLayout.LayoutParams(-1,dp(22)));
        }
        View line=new View(this); line.setBackgroundColor(isDark()?Color.rgb(70,82,94):Color.rgb(218,226,233));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1)); lp.topMargin=dp(3); lp.bottomMargin=dp(5); root.addView(line,lp);

        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        body=new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
    }

    private TextView text(String value,int size,boolean bold) {
        TextView t=new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(mainText());
        t.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setPadding(dp(3),dp(5),dp(3),dp(5));
        return t;
    }

    private TextView button(String label,Runnable action) {
        final TextView b=new TextView(this);
        b.setText(label); b.setTextSize(16); b.setTextColor(mainText());
        b.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        b.setPadding(dp(12),dp(9),dp(12),dp(9));
        b.setMinHeight(dp(44)); b.setFocusable(true); b.setFocusableInTouchMode(false);
        b.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(222,230,236)));
        b.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View v,boolean focused) {
                v.setBackgroundDrawable(buttonBackground(focused?(isDark()?Color.rgb(57,91,119):Color.rgb(222,239,250)):panelColor(),
                    focused?blue:(isDark()?Color.rgb(70,83,96):Color.rgb(222,230,236))));
            }
        });
        b.setOnClickListener(v->{ if(action!=null) action.run(); });
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(6);
        body.addView(b,lp); return b;
    }

    private GradientDrawable buttonBackground(int color,int stroke) {
        GradientDrawable g=new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(9)); g.setStroke(dp(1),stroke); return g;
    }

    private void label(String value) {
        TextView t=text(value,15,true); t.setPadding(dp(2),dp(10),dp(2),dp(4));
        body.addView(t,new LinearLayout.LayoutParams(-1,-2));
    }

    private void smallNote(String value) {
        TextView t=text(value,12,false); t.setTextColor(secondaryText());
        body.addView(t,new LinearLayout.LayoutParams(-1,-2));
    }

    private void footer(String left,Runnable leftAction,String right,Runnable rightAction) {
        LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp=new LinearLayout.LayoutParams(-1,dp(44)); rlp.topMargin=dp(4); root.addView(row,rlp);
        TextView a=footerButton(left,leftAction); TextView b=footerButton(right,rightAction);
        row.addView(a,new LinearLayout.LayoutParams(0,-1,1)); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-1,1); bp.leftMargin=dp(5); row.addView(b,bp);
    }

    private TextView footerButton(String value,Runnable action) {
        TextView t=new TextView(this); t.setText(value); t.setTextSize(14); t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER); t.setFocusable(true); t.setBackgroundDrawable(buttonBackground(blue,blue));
        t.setOnClickListener(v->{if(action!=null)action.run();}); return t;
    }

    private void showHome() {
        screen="home";
        int[] s=db.summary(AppDb.day());
        int pct=s[1]==0?0:(s[0]*100/s[1]);
        begin("היום שלי","שגרת טיפוח, למידה והרגלים אישיים");
        TextView date=text(hebrewDate(Calendar.getInstance()),13,false); date.setTextColor(secondaryText());
        body.addView(date);
        TextView number=text(pct+"% הושלמו היום",25,true); number.setTextColor(pct>=80?green:blue);
        number.setGravity(Gravity.CENTER); number.setPadding(0,dp(12),0,dp(3)); body.addView(number,new LinearLayout.LayoutParams(-1,-2));
        TextView count=text(s[0]+" מתוך "+s[1]+" פעולות הושלמו",13,false); count.setTextColor(secondaryText()); count.setGravity(Gravity.CENTER);
        body.addView(count,new LinearLayout.LayoutParams(-1,-2));
        addProgress(pct);
        label("הפעולות שלך");
        button("דוח יומי  ·  סימון משימות",()->showToday(AppDb.day(),false));
        button("קטגוריות ומשימות",()->showCategories());
        button("תזכורות",()->showReminders());
        button("היסטוריה יומית",()->showHistory());
        button("סטטיסטיקות ויעדים",()->showStats());
        button("הגדרות וגיבוי",()->showSettings());
        smallNote("הנתונים נשמרים במכשיר בלבד.");
        footer("יציאה",()->finish(),"רענון",()->showHome());
        focusFirst();
    }

    private void addProgress(int percent) {
        LinearLayout track=new LinearLayout(this); track.setOrientation(LinearLayout.HORIZONTAL);
        track.setBackgroundDrawable(buttonBackground(isDark()?Color.rgb(62,72,82):Color.rgb(224,232,238),isDark()?Color.rgb(62,72,82):Color.rgb(224,232,238)));
        track.setPadding(dp(2),dp(2),dp(2),dp(2));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(10)); lp.topMargin=dp(8); lp.bottomMargin=dp(8); body.addView(track,lp);
        View fill=new View(this); fill.setBackgroundDrawable(buttonBackground(percent>=80?green:blue,percent>=80?green:blue));
        track.addView(fill,new LinearLayout.LayoutParams(0,-1,Math.max(0,Math.min(100,percent))));
        View remain=new View(this); track.addView(remain,new LinearLayout.LayoutParams(0,-1,Math.max(1,100-Math.max(0,Math.min(100,percent)))));
    }

    private void showToday(final String date,final boolean readOnly) {
        screen=readOnly?"historyDetail":"today"; historyDate=date;
        int[] s=db.summary(date); int pct=s[1]==0?0:s[0]*100/s[1];
        begin(readOnly?"דוח היסטורי":"הדוח היומי",date+"  ·  "+s[0]+"/"+s[1]+" הושלמו");
        TextView summary=text(pct+"% השלמה",20,true); summary.setTextColor(pct>=80?green:blue); body.addView(summary);
        addProgress(pct);
        ArrayList<AppDb.Category> categories=db.getCategories();
        for(AppDb.Category c:categories) {
            ArrayList<AppDb.Task> tasks=db.getTasks(c.id); boolean has=false;
            for(AppDb.Task t:tasks) if(db.isDue(t,date))has=true;
            if(!has)continue;
            label(c.name);
            for(AppDb.Task t:tasks) {
                if(!db.isDue(t,date))continue;
                int status=db.status(t.id,date);
                addTaskRow(t,status,readOnly,date);
            }
        }
        if(!readOnly) {
            button("סיום הדוח להיום",()->showHome());
            smallNote("אפשר לסמן 'לא להיום' לפעולה שאינה רלוונטית היום.");
        } else button("חזרה להיסטוריה",()->showHistory());
        footer("בית",()->showHome(),"חזרה",()->onBackPressed());
        focusFirst();
    }

    private void addTaskRow(AppDb.Task task,int status,boolean readOnly,String date) {
        LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(5),dp(3),dp(5),dp(3));
        row.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(62,74,86):Color.rgb(226,233,239)));
        LinearLayout.LayoutParams rlp=new LinearLayout.LayoutParams(-1,-2); rlp.bottomMargin=dp(5); body.addView(row,rlp);
        TextView name=text(task.title,14,false); name.setPadding(dp(5),dp(4),dp(5),dp(4));
        row.addView(name,new LinearLayout.LayoutParams(0,dp(42),1));
        String statusText=status==1?"✓ בוצע":(status==2?"לא להיום":"סמן בוצע");
        TextView done=compactButton(statusText,status==1?green:blue,()->{
            if(!readOnly){db.setStatus(task.id,date,status==1?0:1);showToday(date,false);}
        },readOnly);
        row.addView(done,new LinearLayout.LayoutParams(dp(85),dp(40)));
        if(!readOnly) {
            TextView na=compactButton(status==2?"בטל":"לא להיום",muted,()->{
                db.setStatus(task.id,date,status==2?0:2);showToday(date,false);
            },false);
            LinearLayout.LayoutParams nlp=new LinearLayout.LayoutParams(dp(74),dp(40)); nlp.leftMargin=dp(4); row.addView(na,nlp);
        }
    }

    private TextView compactButton(String value,int color,Runnable action,boolean disabled) {
        TextView t=new TextView(this); t.setText(value); t.setTextSize(12); t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER); t.setFocusable(!disabled); t.setBackgroundDrawable(buttonBackground(color,color));
        if(!disabled)t.setOnClickListener(v->action.run()); return t;
    }

    private void showCategories() {
        screen="categories"; begin("קטגוריות","בחר קטגוריה לצפייה ולניהול משימות");
        for(final AppDb.Category c:db.getCategories()) {
            int count=db.getTasks(c.id).size();
            button(c.name+"   ·   "+count+" משימות",()->showCategory(c.id));
        }
        label("ניהול");
        button("+ הוספת קטגוריה אישית",()->addCategoryDialog());
        smallNote("אפשר ליצור קטגוריות כגון קריאה, לימוד, כושר או כל תחום אישי.");
        footer("בית",()->showHome(),"הוספת קטגוריה",()->addCategoryDialog());
        focusFirst();
    }

    private void showCategory(long id) {
        screen="category"; selectedCategory=id;
        String name=db.categoryName(id);
        begin(name,"משימות בקטגוריה זו");
        ArrayList<AppDb.Task> tasks=db.getTasks(id);
        for(final AppDb.Task t:tasks) {
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
            TextView desc=text(t.title+"\n"+frequencyLabel(t),14,false);
            row.addView(desc,new LinearLayout.LayoutParams(0,dp(48),1));
            TextView del=compactButton("הסרה",muted,()->confirmDeleteTask(t.id,id),false);
            row.addView(del,new LinearLayout.LayoutParams(dp(67),dp(38)));
            row.setPadding(dp(5),dp(3),dp(5),dp(3)); row.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(62,74,86):Color.rgb(226,233,239)));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(5); body.addView(row,lp);
        }
        button("+ הוספת משימה לקטגוריה",()->addTaskDialog(id));
        if(db.isCustomCategory(id)) button("מחיקת קטגוריה אישית",()->confirmDeleteCategory(id));
        footer("קטגוריות",()->showCategories(),"בית",()->showHome());
        focusFirst();
    }

    private String frequencyLabel(AppDb.Task t) {
        if("DAILY".equals(t.frequency))return "כל יום";
        if("WEEKLY".equals(t.frequency))return "פעם בשבוע";
        if("MONTHLY".equals(t.frequency))return "פעם בחודש";
        return "כל "+t.intervalDays+" ימים";
    }

    private void addCategoryDialog() {
        final EditText input=new EditText(this); input.setSingleLine(true); input.setHint("שם הקטגוריה");
        new AlertDialog.Builder(this).setTitle("קטגוריה חדשה").setView(input)
            .setPositiveButton("שמירה",(d,w)->{
                String n=input.getText().toString().trim();
                if(n.length()==0){toast("יש להזין שם");return;}
                if(db.addCategory(n)<0){toast("הקטגוריה כבר קיימת או שהשם אינו תקין");return;}
                showCategories();
            }).setNegativeButton("ביטול",null).show();
    }

    private void addTaskDialog(final long catId) {
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(12),dp(4),dp(12),0);
        final EditText name=new EditText(this); name.setSingleLine(true); name.setHint("שם המשימה"); box.addView(name);
        final Spinner freq=new Spinner(this);
        String[] options={"כל יום","כל שבוע","כל חודש","כל יומיים","כל 3 ימים","כל 7 ימים","כל 14 ימים"};
        freq.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,options)); box.addView(freq);
        new AlertDialog.Builder(this).setTitle("משימה חדשה").setView(box)
            .setPositiveButton("שמירה",(d,w)->{
                String n=name.getText().toString().trim(); if(n.length()==0){toast("יש להזין שם למשימה");return;}
                int p=freq.getSelectedItemPosition(); String code="DAILY"; int interval=1;
                if(p==1){code="WEEKLY";interval=7;} else if(p==2){code="MONTHLY";interval=30;}
                else if(p==3){code="INTERVAL";interval=2;} else if(p==4){code="INTERVAL";interval=3;}
                else if(p==5){code="INTERVAL";interval=7;} else if(p==6){code="INTERVAL";interval=14;}
                db.addTask(catId,n,code,interval); showCategory(catId);
            }).setNegativeButton("ביטול",null).show();
    }

    private void confirmDeleteTask(final long taskId,final long catId) {
        new AlertDialog.Builder(this).setTitle("הסרת משימה").setMessage("להסיר את המשימה ואת רישומי ההיסטוריה שלה?")
            .setPositiveButton("הסרה",(d,w)->{cancelReminder(taskId);db.deleteTask(taskId);showCategory(catId);})
            .setNegativeButton("ביטול",null).show();
    }

    private void confirmDeleteCategory(final long id) {
        new AlertDialog.Builder(this).setTitle("מחיקת קטגוריה").setMessage("הקטגוריה והמשימות שבה יימחקו. פעולה זו אינה ניתנת לביטול.")
            .setPositiveButton("מחיקה",(d,w)->{for(AppDb.Task t:db.getTasks(id))cancelReminder(t.id);db.deleteCategory(id);showCategories();})
            .setNegativeButton("ביטול",null).show();
    }

    private void showReminders() {
        screen="reminders"; begin("תזכורות","בחר משימה והגדר שעה לקבלת תזכורת יומית");
        ArrayList<AppDb.Task> tasks=db.getAllTasks();
        for(final AppDb.Task t:tasks) {
            String time=t.reminder?String.format(Locale.US,"%02d:%02d",t.reminderHour,t.reminderMinute):"כבוי";
            button(t.title+"   ·   "+time,()->{
                if(t.reminder) {
                    new AlertDialog.Builder(this).setTitle(t.title).setItems(new String[]{"שינוי שעה","כיבוי תזכורת"},(d,w)->{
                        if(w==0)pickReminderTime(t); else {db.setReminder(t.id,false,t.reminderHour,t.reminderMinute);cancelReminder(t.id);showReminders();}
                    }).setNegativeButton("סגירה",null).show();
                } else pickReminderTime(t);
            });
        }
        smallNote("התזכורות נשמרות גם לאחר סגירת האפליקציה. אפשר להגדיר שעות שונות לכל משימה.");
        footer("בית",()->showHome(),"רענון",()->showReminders());
        focusFirst();
    }

    private void pickReminderTime(final AppDb.Task task) {
        TimePickerDialog picker=new TimePickerDialog(this,(view,hour,minute)->{
            db.setReminder(task.id,true,hour,minute); scheduleReminder(task.id,task.title,hour,minute); showReminders();
        },task.reminderHour,task.reminderMinute,true);
        picker.setTitle("שעת תזכורת"); picker.show();
    }

    private void scheduleSavedReminders() {
        for(AppDb.Task t:db.getReminderTasks()) scheduleReminder(t.id,t.title,t.reminderHour,t.reminderMinute);
    }

    private void scheduleReminder(long taskId,String title,int hour,int minute) {
        try {
            android.app.AlarmManager alarm=(android.app.AlarmManager)getSystemService(Context.ALARM_SERVICE);
            Intent intent=new Intent(this,ReminderReceiver.class); intent.putExtra("task_id",taskId); intent.putExtra("task_title",title);
            android.app.PendingIntent pi=android.app.PendingIntent.getBroadcast(this,(int)(10000+taskId),intent,android.app.PendingIntent.FLAG_UPDATE_CURRENT);
            Calendar c=Calendar.getInstance(); c.set(Calendar.HOUR_OF_DAY,hour); c.set(Calendar.MINUTE,minute); c.set(Calendar.SECOND,0); c.set(Calendar.MILLISECOND,0);
            if(c.getTimeInMillis()<=System.currentTimeMillis())c.add(Calendar.DAY_OF_YEAR,1);
            if(Build.VERSION.SDK_INT>=23)alarm.setExactAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),pi);
            else alarm.setExact(android.app.AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),pi);
        } catch(Exception e) { }
    }

    private void cancelReminder(long taskId) {
        try {
            Intent intent=new Intent(this,ReminderReceiver.class);
            android.app.PendingIntent pi=android.app.PendingIntent.getBroadcast(this,(int)(10000+taskId),intent,android.app.PendingIntent.FLAG_UPDATE_CURRENT);
            ((android.app.AlarmManager)getSystemService(Context.ALARM_SERVICE)).cancel(pi); pi.cancel();
        } catch(Exception e) { }
    }

    private void showHistory() {
        screen="history"; begin("היסטוריה","סיכומי 14 הימים האחרונים");
        Calendar c=Calendar.getInstance();
        for(int i=0;i<14;i++) {
            String date=AppDb.day(c); int[] s=db.summary(date); final String selected=date;
            String pct=s[1]==0?"—":(s[0]*100/s[1])+"%";
            button(hebrewDate(c)+"   ·   "+s[0]+"/"+s[1]+"   ·   "+pct,()->showToday(selected,true));
            c.add(Calendar.DAY_OF_YEAR,-1);
        }
        footer("בית",()->showHome(),"סטטיסטיקות",()->showStats());
        focusFirst();
    }

    private void showStats() {
        screen="stats"; begin("סטטיסטיקות","תמונת מצב של ההרגלים שלך");
        int percentGoal=parseInt(db.setting("goal_percent","80"),80);
        int daysGoal=parseInt(db.setting("goal_days","30"),30);
        int done=0,total=0,goodDays=0;
        Calendar c=Calendar.getInstance();
        for(int i=0;i<30;i++) {
            String date=AppDb.day(c); int[] s=db.summary(date);
            done+=s[0]; total+=s[1]; if(s[1]>0 && s[0]*100/s[1]>=percentGoal)goodDays++;
            c.add(Calendar.DAY_OF_YEAR,-1);
        }
        int average=total==0?0:done*100/total;
        label("30 הימים האחרונים");
        TextView avg=text(average+"% ממוצע השלמה",23,true); avg.setTextColor(average>=percentGoal?green:blue); avg.setGravity(Gravity.CENTER); body.addView(avg);
        addProgress(average);
        smallNote(done+" פעולות הושלמו מתוך "+total+" מועדים אפשריים.");
        label("היעד האישי");
        TextView goal=text(goodDays+" מתוך "+daysGoal+" ימים מוצלחים",18,true); goal.setGravity(Gravity.CENTER); body.addView(goal);
        smallNote("יום מוצלח הוא יום שבו הושגו לפחות "+percentGoal+"% מהפעולות המתוכננות.");
        addProgress(daysGoal==0?0:goodDays*100/daysGoal);
        label("הרגלים מובילים");
        AppDb.Task best=null; int bestCount=-1;
        for(AppDb.Task t:db.getAllTasks()) {
            int count=0; Calendar x=Calendar.getInstance();
            for(int i=0;i<30;i++){String d=AppDb.day(x);if(db.isDue(t,d)&&db.status(t.id,d)==1)count++;x.add(Calendar.DAY_OF_YEAR,-1);}
            if(count>bestCount){bestCount=count;best=t;}
        }
        if(best!=null)smallNote((best.title)+" · "+bestCount+" השלמות ב-30 יום");
        button("שינוי יעד אישי",()->goalDialog());
        footer("בית",()->showHome(),"היסטוריה",()->showHistory());
        focusFirst();
    }

    private void goalDialog() {
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(10),0,dp(10),0);
        final EditText percent=new EditText(this); percent.setSingleLine(true); percent.setInputType(2); percent.setHint("אחוז השלמה ליום מוצלח"); percent.setText(db.setting("goal_percent","80")); box.addView(percent);
        final EditText days=new EditText(this); days.setSingleLine(true); days.setInputType(2); days.setHint("מספר ימי יעד"); days.setText(db.setting("goal_days","30")); box.addView(days);
        new AlertDialog.Builder(this).setTitle("הגדרת יעד").setView(box).setPositiveButton("שמירה",(d,w)->{
            int p=Math.max(1,Math.min(100,parseInt(percent.getText().toString(),80)));
            int n=Math.max(1,Math.min(365,parseInt(days.getText().toString(),30)));
            db.setSetting("goal_percent",String.valueOf(p)); db.setSetting("goal_days",String.valueOf(n)); showStats();
        }).setNegativeButton("ביטול",null).show();
    }

    private void showSettings() {
        screen="settings"; begin("הגדרות","התאמת האפליקציה");
        button("ערכת נושא: "+(isDark()?"כהה":"בהירה"),()->{
            db.setSetting("dark_mode",isDark()?"0":"1"); showSettings();
        });
        button("יעד השלמה: "+db.setting("goal_percent","80")+"%",()->goalDialog());
        button("ייצוא גיבוי לקובץ CSV",()->exportBackup());
        button("מידע על האפליקציה",()->new AlertDialog.Builder(this).setTitle("טיפוח יומי").setMessage("גרסה 1.0.0\nנבנתה במיוחד למסך קטן ולניווט במקשים פיזיים. הנתונים נשמרים במכשיר.").setPositiveButton("סגירה",null).show());
        smallNote("מומלץ לייצא גיבוי מדי פעם ולשמור אותו במקום נוסף.");
        footer("בית",()->showHome(),"סטטיסטיקות",()->showStats());
        focusFirst();
    }

    private void exportBackup() {
        try {
            File dir=getExternalFilesDir("backups"); if(dir==null)dir=getFilesDir();
            if(!dir.exists())dir.mkdirs();
            File file=new File(dir,"tipuach-backup-"+new SimpleDateFormat("yyyyMMdd-HHmm",Locale.US).format(new Date())+".csv");
            OutputStreamWriter w=new OutputStreamWriter(new FileOutputStream(file),"UTF-8");
            w.write("\uFEFFתאריך,קטגוריה,משימה,מצב,תדירות,תזכורת\n");
            ArrayList<AppDb.Task> tasks=db.getAllTasks(); Calendar c=Calendar.getInstance();
            for(int day=0;day<180;day++) {
                String date=AppDb.day(c);
                for(AppDb.Task t:tasks) if(db.isDue(t,date)) {
                    int status=db.status(t.id,date); String st=status==1?"בוצע":(status==2?"לא רלוונטי":"לא בוצע");
                    String reminder=t.reminder?String.format(Locale.US,"%02d:%02d",t.reminderHour,t.reminderMinute):"כבוי";
                    w.write(csv(date)+","+csv(db.categoryName(t.categoryId))+","+csv(t.title)+","+csv(st)+","+csv(frequencyLabel(t))+","+csv(reminder)+"\n");
                }
                c.add(Calendar.DAY_OF_YEAR,-1);
            }
            w.flush(); w.close();
            toast("הגיבוי נשמר: "+file.getAbsolutePath());
        } catch(Exception e) { toast("לא ניתן ליצור גיבוי: "+e.getMessage()); }
    }

    private String csv(String s) { return "\"" + (s==null?"":s.replace("\"","\"\"")) + "\""; }

    private int parseInt(String s,int fallback) { try{return Integer.parseInt(s.trim());}catch(Exception e){return fallback;} }

    private String hebrewDate(Calendar c) {
        return new SimpleDateFormat("dd/MM/yyyy",Locale.US).format(c.getTime())+" · "+new SimpleDateFormat("EEEE",new Locale("he","IL")).format(c.getTime());
    }

    private void focusFirst() {
        if(body!=null && body.getChildCount()>0) {
            for(int i=0;i<body.getChildCount();i++) {
                View v=body.getChildAt(i); if(v.isFocusable() && v.getVisibility()==View.VISIBLE){v.requestFocus();return;}
                if(v instanceof LinearLayout) {
                    LinearLayout l=(LinearLayout)v;
                    for(int j=0;j<l.getChildCount();j++){View child=l.getChildAt(j);if(child.isFocusable()){child.requestFocus();return;}}
                }
            }
        }
    }

    private void toast(String value) { Toast.makeText(this,value,Toast.LENGTH_LONG).show(); }

    @Override public void onBackPressed() {
        if("category".equals(screen)){showCategories();return;}
        if("historyDetail".equals(screen)){showHistory();return;}
        if("today".equals(screen)||"categories".equals(screen)||"reminders".equals(screen)||"history".equals(screen)||"stats".equals(screen)||"settings".equals(screen)){showHome();return;}
        super.onBackPressed();
    }

    @Override public boolean onKeyDown(int keyCode,KeyEvent event) {
        if(keyCode==KeyEvent.KEYCODE_SOFT_LEFT) { showHome(); return true; }
        if(keyCode==KeyEvent.KEYCODE_SOFT_RIGHT) { onBackPressed(); return true; }
        return super.onKeyDown(keyCode,event);
    }
}
