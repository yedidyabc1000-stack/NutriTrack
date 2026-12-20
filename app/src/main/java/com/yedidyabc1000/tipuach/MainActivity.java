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
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ViewGroup;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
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
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends android.app.Activity {
    private AppDb db;
    private LinearLayout root;
    private LinearLayout body;
    private ScrollView pageScroll;
    private String preferredFocusTag;
    private boolean mandatoryProfile;
    private String workoutDurationDraft="45";
    private int workoutIntensityDraft=0;
    private final ArrayList<DraftExercise> workoutDraft=new ArrayList<DraftExercise>();
    private ArrayList<AppDb.SavedMealItem> savedMealDraft=new ArrayList<AppDb.SavedMealItem>();
    private String savedMealDraftName="";
    private boolean foodPickerForMeal=false;
    private int pendingTodayScrollY=-1;
    private int pendingDomainScrollY=-1;
    private String pendingDomainFocusTag;
    private final Set<String> shownWindowTasks=new HashSet<String>();
    private boolean windowDialogShowing=false;
    private long reminderReturnCategoryId=-1;
    private int reminderReturnDomain=-1;
    private int activeTaskReminderDomain=-1;

    private static class DraftExercise {
        AppDb.Exercise exercise; double weight; int sets; int reps;
        DraftExercise(AppDb.Exercise e,double w,int s,int r){exercise=e;weight=w;sets=s;reps=r;}
    }
    private String screen = "home";
    private long selectedCategory = -1;
    private String historyDate = AppDb.day();
    private int blue = Color.rgb(40, 105, 199);
    private int green = Color.rgb(39, 166, 107);
    private int textColor = Color.rgb(38, 52, 71);
    private int muted = Color.rgb(111, 126, 143);
    private int bgColor() { return isDark()?Color.rgb(28,34,41):Color.rgb(244,247,251); }
    private int panelColor() { return isDark()?Color.rgb(43,51,60):Color.WHITE; }
    private int mainText() { return isDark()?Color.rgb(239,243,247):textColor; }
    private int secondaryText() { return isDark()?Color.rgb(183,194,204):muted; }
    private boolean isDark() { return db!=null && "1".equals(db.setting("dark_mode","0")); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if (Build.VERSION.SDK_INT>=21) {
            getWindow().setStatusBarColor(Color.rgb(35,82,151));
            getWindow().setNavigationBarColor(Color.rgb(35,82,151));
        }
        db = new AppDb(this);
        if(!db.hasProfile()) showProfileWizard(true);
        else if(!"1".equals(db.setting("name_setup_done","0"))) showNameSetup();
        else showDailyTipIfNeeded();
    }


    private void showDailyTipIfNeeded() {
        final String today=AppDb.day();
        if(today.equals(db.setting("daily_tip_date",""))) {
            showHome();
            return;
        }
        int last=parseInt(db.setting("daily_tip_index","-1"),-1);
        Calendar now=Calendar.getInstance();
        int initialSeed=now.get(Calendar.DAY_OF_YEAR)*37+now.get(Calendar.YEAR);
        int index=last<0
            ?initialSeed%NutritionTips.ITEMS.length
            :(last+1)%NutritionTips.ITEMS.length;
        final int selected=index;
        final String[] tip=NutritionTips.ITEMS[selected];
        screen="dailyTip";
        begin("","");
        LinearLayout header=new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER);
        header.setPadding(dp(4),dp(5),dp(4),dp(8));
        TextView brand=text("מאזן תזונה",20,true);
        brand.setGravity(Gravity.CENTER);
        brand.setTextColor(isDark()?mainText():Color.rgb(38,91,157));
        header.addView(brand,new LinearLayout.LayoutParams(-1,dp(29)));
        TextView date=text(hebrewDate(Calendar.getInstance()),11,false);
        date.setGravity(Gravity.CENTER);
        date.setTextColor(secondaryText());
        header.addView(date,new LinearLayout.LayoutParams(-1,dp(20)));
        body.addView(header,new LinearLayout.LayoutParams(-1,dp(54)));

        int accent="פעילות".equals(tip[0])?Color.rgb(205,132,43)
            :"התאוששות".equals(tip[0])?Color.rgb(133,99,190)
            :"הרגלים ומעקב".equals(tip[0])?Color.rgb(35,145,150)
            :"בחירה חכמה".equals(tip[0])?Color.rgb(43,119,204)
            :Color.rgb(42,151,103);
        int pale=isDark()?blendColor(panelColor(),accent,0.20):blendColor(Color.WHITE,accent,0.10);
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(dp(17),dp(15),dp(17),dp(15));
        panel.setBackgroundDrawable(buttonBackground(pale,isDark()?blendColor(panelColor(),accent,0.55):blendColor(Color.WHITE,accent,0.48)));
        LinearLayout.LayoutParams panelLp=new LinearLayout.LayoutParams(-1,-2);
        panelLp.topMargin=dp(3);
        panelLp.bottomMargin=dp(12);
        body.addView(panel,panelLp);

        TextView sparkle=text("✦",31,true);
        sparkle.setGravity(Gravity.CENTER);
        sparkle.setTextColor(accent);
        panel.addView(sparkle,new LinearLayout.LayoutParams(-1,dp(39)));
        TextView eyebrow=text("רעיון קטן ליום טוב יותר",12,true);
        eyebrow.setGravity(Gravity.CENTER);
        eyebrow.setTextColor(secondaryText());
        panel.addView(eyebrow,new LinearLayout.LayoutParams(-1,dp(24)));
        TextView topic=text("  "+tip[0]+"  ",13,true);
        topic.setGravity(Gravity.CENTER);
        topic.setTextColor(accent);
        topic.setBackgroundDrawable(buttonBackground(isDark()?blendColor(panelColor(),accent,0.25):blendColor(Color.WHITE,accent,0.18),isDark()?blendColor(panelColor(),accent,0.42):blendColor(Color.WHITE,accent,0.30)));
        LinearLayout.LayoutParams topicLp=new LinearLayout.LayoutParams(-2,dp(30));
        topicLp.gravity=Gravity.CENTER;
        topicLp.topMargin=dp(5);
        topicLp.bottomMargin=dp(9);
        panel.addView(topic,topicLp);
        TextView content=text(tip[1],18,true);
        content.setGravity(Gravity.CENTER);
        content.setTextColor(mainText());
        content.setPadding(dp(2),dp(5),dp(2),dp(7));
        content.setLineSpacing(dp(3),1.0f);
        panel.addView(content,new LinearLayout.LayoutParams(-1,-2));

        TextView note=text("לא צריך לשנות הכול בבת אחת — צעד קטן אחד מספיק להתחלה.",11,false);
        note.setGravity(Gravity.CENTER);
        note.setTextColor(secondaryText());
        note.setPadding(dp(3),dp(3),dp(3),dp(5));
        body.addView(note,new LinearLayout.LayoutParams(-1,-2));

        TextView enter=compactButton("כניסה לאפליקציה",Color.rgb(43,119,204),()->{
            db.setSetting("daily_tip_date",today);
            db.setSetting("daily_tip_index",String.valueOf(selected));
            showHome();
        },false);
        enter.setTextSize(16);
        enter.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        LinearLayout.LayoutParams enterLp=new LinearLayout.LayoutParams(-1,dp(46));
        enterLp.topMargin=dp(5);
        body.addView(enter,enterLp);
        focusFirst();
    }

    private int dp(float v) { return (int)(v*getResources().getDisplayMetrics().density+0.5f); }

    private void begin(String title,String subtitle) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12),dp(9),dp(12),dp(8));
        root.setBackgroundColor(bgColor());
        setContentView(root);

        boolean hasTitle=title!=null && title.trim().length()>0;
        if(hasTitle) {
            TextView heading = new TextView(this);
            heading.setText(title);
            heading.setTextColor(mainText());
            heading.setTextSize(21);
            heading.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
            heading.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
            root.addView(heading,new LinearLayout.LayoutParams(-1,dp(34)));
        }

        if(subtitle!=null && subtitle.length()>0) {
            TextView sub=new TextView(this); sub.setText(subtitle); sub.setTextSize(12);
            sub.setTextColor(secondaryText()); sub.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
            root.addView(sub,new LinearLayout.LayoutParams(-1,dp(22)));
        }
        if(hasTitle || (subtitle!=null && subtitle.length()>0)) {
            View line=new View(this); line.setBackgroundColor(isDark()?Color.rgb(70,82,94):Color.rgb(218,226,233));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));
            lp.topMargin=dp(3); lp.bottomMargin=dp(5); root.addView(line,lp);
        }

        pageScroll=new ScrollView(this);
        pageScroll.setFillViewport(true);
        pageScroll.setFocusable(false);
        root.addView(pageScroll,new LinearLayout.LayoutParams(-1,0,1));
        body=new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL);
        body.setFocusable(false);
        pageScroll.addView(body,new ScrollView.LayoutParams(-1,-2));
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
        b.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
        b.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View v,boolean focused) {
                b.setBackgroundDrawable(focused
                    ? focusBackground()
                    : buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
                b.setTextColor(focused?(isDark()?Color.WHITE:blue):mainText());
                ensureVisible(v);
            }
        });
        b.setOnClickListener(v->{ if(action!=null) action.run(); });
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(6);
        body.addView(b,lp); return b;
    }

    private GradientDrawable buttonBackground(int color,int stroke) {
        GradientDrawable g=new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(15)); g.setStroke(dp(1),stroke); return g;
    }

    private GradientDrawable focusBackground() {
        GradientDrawable g=new GradientDrawable();
        g.setColor(isDark()?Color.rgb(54,78,98):Color.rgb(225,241,252));
        g.setCornerRadius(dp(15));
        g.setStroke(dp(3),Color.rgb(40,105,199));
        return g;
    }

    private boolean isInsideScroll(View child) {
        android.view.ViewParent parent=child.getParent();
        while(parent!=null) {
            if(parent==pageScroll) return true;
            if(parent instanceof View) parent=((View)parent).getParent();
            else return false;
        }
        return false;
    }

    private void ensureVisible(final View view) {
        if(pageScroll==null || !isInsideScroll(view)) return;
        pageScroll.post(new Runnable() {
            @Override public void run() {
                if(!isInsideScroll(view) || pageScroll.getHeight()<=0) return;
                int[] viewport=new int[2];
                int[] child=new int[2];
                pageScroll.getLocationInWindow(viewport);
                view.getLocationInWindow(child);
                int current=pageScroll.getScrollY();
                int childTop=current+(child[1]-viewport[1]);
                int childBottom=childTop+view.getHeight();
                int target=current;
                if(childTop<current) target=childTop;
                else if(childBottom>current+pageScroll.getHeight())
                    target=childBottom-pageScroll.getHeight();
                if(target!=current) pageScroll.scrollTo(0,Math.max(0,target));
            }
        });
    }

    private void label(String value) {
        TextView t=text(value,15,true); t.setTextColor(isDark()?mainText():Color.rgb(57,79,103)); t.setPadding(dp(2),dp(12),dp(2),dp(5));
        body.addView(t,new LinearLayout.LayoutParams(-1,-2));
    }

    private void smallNote(String value) {
        TextView t=text(value,12,false); t.setTextColor(secondaryText());
        body.addView(t,new LinearLayout.LayoutParams(-1,-2));
    }

    private void footer(String left,Runnable leftAction,String right,Runnable rightAction) {
        // Navigation is handled by the device's physical Back key; no blue footer buttons.
    }

    private TextView footerButton(String value,Runnable action) {
        TextView t=new TextView(this); t.setText(value); t.setTextSize(14); t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER); t.setFocusable(true); t.setFocusableInTouchMode(false);
        t.setBackgroundDrawable(buttonBackground(blue,blue));
        t.setOnFocusChangeListener((v,focused)->{
            t.setBackgroundDrawable(focused?focusBackground():buttonBackground(blue,blue));
            t.setTextColor(focused?blue:Color.WHITE); ensureVisible(v);
        });
        t.setOnClickListener(v->{if(action!=null)action.run();}); return t;
    }

    private void showNameSetup() {
        screen="nameSetup";
        begin("נעים להכיר","איך תרצה שנפנה אליך בברכה היומית?");
        final EditText name=new EditText(this);
        name.setSingleLine(true); name.setTextSize(17); name.setTextColor(mainText());
        name.setHint("השם שלך"); name.setText(db.setting("user_name",""));
        name.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL); name.setPadding(dp(10),dp(4),dp(10),dp(4));
        name.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
        body.addView(name,new LinearLayout.LayoutParams(-1,dp(48)));
        name.setOnFocusChangeListener((v,focused)->{
            name.setBackgroundDrawable(focused?focusBackground():buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
            ensureVisible(v);
        });
        button("שמירת השם והמשך",()->{
            String value=name.getText().toString().trim();
            if(value.length()==0){toast("יש להזין שם או לבחור דילוג");return;}
            db.setSetting("user_name",value); db.setSetting("name_setup_done","1"); showDailyTipIfNeeded();
        });
        button("דלג בינתיים",()->{db.setSetting("name_setup_done","1");showDailyTipIfNeeded();});
        smallNote("אפשר לשנות את השם בכל עת דרך ההגדרות.");
        focusFirst();
    }

    private String homeGreeting() {
        int hour=Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting=hour<12?"בוקר טוב":(hour<17?"צהריים טובים":"ערב טוב");
        String name=db.setting("user_name","").trim();
        return name.length()>0?greeting+", "+name+"!":"המעקב התזונתי שלך";
    }

    private void editNameDialog() {
        final EditText input=new EditText(this);
        input.setSingleLine(true); input.setHint("השם שלך");
        input.setText(db.setting("user_name","")); input.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        new AlertDialog.Builder(this).setTitle("שם וברכה אישית").setView(input)
            .setPositiveButton("שמירה",(dialog,which)->{
                String value=input.getText().toString().trim();
                if(value.length()==0){toast("השם לא שונה");return;}
                db.setSetting("user_name",value); db.setSetting("name_setup_done","1"); showSettings();
            }).setNegativeButton("ביטול",null).show();
    }

    private void showHome() {
        showHealthHome();
    }


    private void addHomeProgressRibbon(int[] values) {
        LinearLayout ribbon=new LinearLayout(this);
        ribbon.setOrientation(LinearLayout.HORIZONTAL);
        ribbon.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ribbonLp=new LinearLayout.LayoutParams(-1,dp(6));
        ribbonLp.topMargin=dp(2);
        ribbonLp.bottomMargin=dp(4);
        body.addView(ribbon,ribbonLp);
        for(int i=0;i<4;i++) {
            int tint=domainColor(i);
            int soft=blendColor(bgColor(),tint,isDark()?0.28:0.18);
            LinearLayout track=new LinearLayout(this);
            track.setOrientation(LinearLayout.HORIZONTAL);
            GradientDrawable trackDrawable=new GradientDrawable();
            trackDrawable.setColor(soft);
            trackDrawable.setCornerRadius(dp(4));
            track.setBackgroundDrawable(trackDrawable);
            float fill=Math.max(0,Math.min(100,values[i]));
            View progress=new View(this);
            GradientDrawable progressDrawable=new GradientDrawable();
            progressDrawable.setColor(tint);
            progressDrawable.setCornerRadius(dp(4));
            progress.setBackgroundDrawable(progressDrawable);
            track.addView(progress,new LinearLayout.LayoutParams(0,-1,fill));
            View rest=new View(this);
            track.addView(rest,new LinearLayout.LayoutParams(0,-1,100f-fill));
            LinearLayout.LayoutParams cellLp=new LinearLayout.LayoutParams(0,-1,1);
            if(i>0) cellLp.leftMargin=dp(3);
            if(i<3) cellLp.rightMargin=dp(3);
            ribbon.addView(track,cellLp);
        }
    }

    private void addHomeDomainGrid(int[] values) {
        float density=getResources().getDisplayMetrics().density;
        int screenHeightDp=(int)(getResources().getDisplayMetrics().heightPixels/density);
        int gridHeightDp=Math.max(100,Math.min(250,screenHeightDp-172));
        int rowHeightDp=gridHeightDp/2;
        int ringSizeDp=Math.max(42,Math.min(72,rowHeightDp-12));
        LinearLayout grid=new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams gridLp=new LinearLayout.LayoutParams(-1,dp(gridHeightDp));
        gridLp.topMargin=dp(3);
        body.addView(grid,gridLp);
        for(int r=0;r<2;r++) {
            LinearLayout row=new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams rowLp=new LinearLayout.LayoutParams(-1,0,1);
            if(r>0) rowLp.topMargin=dp(6);
            grid.addView(row,rowLp);
            for(int c=0;c<2;c++) {
                final int domain=r*2+c;
                int tint=domainColor(domain);
                LinearLayout cell=new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER);
                cell.setPadding(dp(3),dp(3),dp(3),dp(3));
                cell.setFocusable(true);
                cell.setFocusableInTouchMode(false);
                cell.setClickable(true);
                cell.setBackgroundDrawable(null);
                CircleProgressView ring=new CircleProgressView(this,values[domain],domainName(domain),tint);
                cell.addView(ring,new LinearLayout.LayoutParams(dp(ringSizeDp),dp(ringSizeDp)));
                cell.setOnFocusChangeListener((v,focused)->{
                    cell.setBackgroundDrawable(null);
                    ring.setScaleX(focused?1.05f:1f);
                    ring.setScaleY(focused?1.05f:1f);
                    ensureVisible(v);
                });
                cell.setOnClickListener(v->{
                    if(domain==3) showHealthHome();
                    else if(domain==2) showFitnessHome();
                    else showDomainTasks(domain);
                });
                cell.setTag("domain-"+domain);
                LinearLayout.LayoutParams cellLp=new LinearLayout.LayoutParams(0,-1,1);
                cellLp.leftMargin=dp(4); cellLp.rightMargin=dp(4);
                row.addView(cell,cellLp);
            }
        }
    }

    private int domainForCategory(String category) {
        String value=category==null?"":category;
        if(value.contains("ספורט")||value.contains("כושר")||value.contains("אימון")) return 2;
        if(value.contains("לימוד")||value.contains("קריאה")||value.contains("אנגלית")||value.contains("התפתחות")) return 1;
        return 0;
    }

    private int domainColor(int domain) {
        if(domain==1) return Color.rgb(39,151,101);
        if(domain==2) return Color.rgb(213,138,39);
        if(domain==3) return Color.rgb(128,96,184);
        return Color.rgb(40,105,199);
    }

    private String domainName(int domain) {
        if(domain==1) return "לימוד";
        if(domain==2) return "כושר";
        if(domain==3) return "תזונה";
        return "היגיינה";
    }

    private int[] domainProgress(String date) {
        int[] done={0,0,0};
        int[] total={0,0,0};
        for(AppDb.Task task:db.dueTasks(date)) {
            int domain=domainForCategory(db.categoryName(task.categoryId));
            total[domain]++;
            if(db.status(task.id,date)==1) done[domain]++;
        }
        if(db.workoutCalories(date)>0){done[2]++;total[2]++;}
        int[] result=new int[4];
        for(int i=0;i<3;i++) result[i]=total[i]==0?0:done[i]*100/total[i];
        AppDb.Profile profile=db.getProfile();
        double[] food=db.foodTotals(date);
        if(profile!=null) {
            double kcal=calorieTarget(profile)<=0?0:Math.min(100,food[0]*100.0/calorieTarget(profile));
            double protein=proteinTarget(profile)<=0?0:Math.min(100,food[1]*100.0/proteinTarget(profile));
            result[3]=(int)Math.round((kcal+protein)/2.0);
        }
        return result;
    }

    private void addDomainProgressRings(int[] values) {
        LinearLayout row=new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        body.addView(row,new LinearLayout.LayoutParams(-1,dp(52)));
        for(int index=0;index<4;index++) {
            final int domain=index;
            LinearLayout cell=new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(dp(1),dp(1),dp(1),dp(1));
            cell.setFocusable(true);
            cell.setFocusableInTouchMode(false);
            cell.setClickable(true);
            cell.setBackgroundColor(Color.TRANSPARENT);
            CircleProgressView ring=new CircleProgressView(this,values[index],domainName(index),domainColor(index));
            cell.addView(ring,new LinearLayout.LayoutParams(dp(46),dp(46)));
            cell.setOnFocusChangeListener((v,focused)->{
                cell.setBackgroundDrawable(focused?focusBackground():null);
                ensureVisible(v);
            });
            cell.setOnClickListener(v->{
                if(domain==3) showHealthHome();
                else showDomainTasks(domain);
            });
            cell.setTag("domain-"+index);
            row.addView(cell,new LinearLayout.LayoutParams(0,dp(52),1));
        }
    }



    private void showDomainTasks(final int domain) {
        screen="domainTasks";
        begin(domainName(domain),"בחר משימה כדי להציג את הפעולות שלה");
        int done=0,total=0;
        ArrayList<AppDb.Category> categories=db.getCategories();
        for(AppDb.Category category:categories) {
            if(domainForCategory(category.name)!=domain) continue;
            ArrayList<AppDb.Task> tasks=db.getTasks(category.id);
            ArrayList<AppDb.Task> due=new ArrayList<AppDb.Task>();
            for(AppDb.Task task:tasks) if(db.isDue(task,AppDb.day())) due.add(task);
            label(category.name);
            if(due.size()==0) smallNote("אין משימות מתוכננות להיום.");
            for(AppDb.Task task:due) {
                int status=db.status(task.id,AppDb.day());
                if(status==1) done++;
                total++;
                addDomainTaskRow(task,status,domain,AppDb.day());
            }
            TextView add=compactButton("+ הוספת משימה",domainColor(domain),()->addTaskDialog(category.id),false);
            LinearLayout.LayoutParams addLp=new LinearLayout.LayoutParams(-1,dp(38));
            addLp.bottomMargin=dp(10);
            body.addView(add,addLp);
        }
        if(total==0) smallNote("עדיין אין משימות מתוכננות להיום בתחום הזה. אפשר להוסיף משימות לקטגוריות למטה.");
        TextView summary=text(done+" מתוך "+total+" משימות הושלמו",14,true);
        summary.setGravity(Gravity.CENTER); summary.setTextColor(domainColor(domain));
        body.addView(summary,new LinearLayout.LayoutParams(-1,dp(30)));
        final int restoreY=pendingDomainScrollY;
        final String restoreTag=pendingDomainFocusTag;
        pendingDomainScrollY=-1; pendingDomainFocusTag=null;
        if(restoreTag!=null) preferredFocusTag=restoreTag;
        focusFirst();
        if(restoreY>=0 && pageScroll!=null)
            pageScroll.postDelayed(()->pageScroll.scrollTo(0,restoreY),75);
    }

    private void rememberDomainPosition(long taskId) {
        pendingDomainScrollY=pageScroll==null?0:pageScroll.getScrollY();
        pendingDomainFocusTag="domain-task-"+taskId;
    }

    private String neighborDomainTaskTag(AppDb.Task current,int domain,String date) {
        ArrayList<AppDb.Task> ordered=new ArrayList<AppDb.Task>();
        for(AppDb.Category category:db.getCategories()) {
            if(domainForCategory(category.name)!=domain) continue;
            for(AppDb.Task task:db.getTasks(category.id))
                if(db.isDue(task,date)) ordered.add(task);
        }
        for(int i=0;i<ordered.size();i++) if(ordered.get(i).id==current.id) {
            if(i+1<ordered.size()) return "domain-task-"+ordered.get(i+1).id;
            if(i>0) return "domain-task-"+ordered.get(i-1).id;
        }
        return null;
    }

    private void confirmDeleteDomainTask(final AppDb.Task task,final int domain,final String date) {
        final int scrollY=pageScroll==null?0:pageScroll.getScrollY();
        final String nextTag=neighborDomainTaskTag(task,domain,date);
        new AlertDialog.Builder(this).setTitle("מחיקת משימה")
            .setMessage("למחוק את המשימה לצמיתות, כולל היסטוריית הביצוע והתזכורת שלה?")
            .setPositiveButton("מחיקה",(dialog,which)->{
                cancelReminder(task.id);
                db.deleteTask(task.id);
                pendingDomainScrollY=scrollY;
                pendingDomainFocusTag=nextTag;
                showDomainTasks(domain);
            }).setNegativeButton("ביטול",null).show();
    }

    private void openTaskReminder(final AppDb.Task task,final int domain) {
        rememberDomainPosition(task.id);
        if(task.reminder) {
            new AlertDialog.Builder(this).setTitle("תזכורת · "+task.title)
                .setItems(new String[]{"שינוי שעה ותדירות","כיבוי תזכורת"},(dialog,which)->{
                    if(which==0) {
                        activeTaskReminderDomain=domain;
                        pickReminderTime(task);
                    } else {
                        db.disableReminder(task.id);
                        cancelReminder(task.id);
                        showDomainTasks(domain);
                    }
                }).setNegativeButton("ביטול",null).show();
        } else {
            activeTaskReminderDomain=domain;
            pickReminderTime(task);
        }
    }

    private void showDomainTaskOptionsDialog(final AppDb.Task task,final int status,final int domain,final String date) {
        final String[] actions={"בוצע","תזכורת","טווח שעות","לא להיום","מחיקת משימה"};
        new AlertDialog.Builder(this).setTitle(task.title).setItems(actions,(dialog,which)->{
            if(which==0) {
                rememberDomainPosition(task.id);
                db.setStatus(task.id,date,status==1?0:1);
                showDomainTasks(domain);
            } else if(which==1) {
                openTaskReminder(task,domain);
            } else if(which==2) {
                editTaskWindowDialog(task);
            } else if(which==3) {
                rememberDomainPosition(task.id);
                db.setStatus(task.id,date,status==2?0:2);
                showDomainTasks(domain);
            } else if(which==4) {
                confirmDeleteDomainTask(task,domain,date);
            }
        }).setNegativeButton("סגירה",null).show();
    }

    private void addDomainTaskRow(final AppDb.Task task,int status,final int domain,final String date) {
        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(10),dp(5),dp(10),dp(5));
        int normal=panelColor();
        int border=isDark()?Color.rgb(62,74,86):Color.rgb(226,233,239);
        card.setBackgroundDrawable(buttonBackground(normal,border));

        View stripe=new View(this);
        int stripeColor=status==1?green:(status==2?muted:domainColor(domain));
        stripe.setBackgroundDrawable(buttonBackground(stripeColor,stripeColor));
        LinearLayout.LayoutParams stripeLp=new LinearLayout.LayoutParams(dp(4),dp(28));
        stripeLp.leftMargin=dp(2);
        stripeLp.rightMargin=dp(9);
        card.addView(stripe,stripeLp);

        TextView title=text(task.title,15,true);
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setPadding(0,0,0,0);
        title.setTextColor(status==1?green:mainText());
        card.addView(title,new LinearLayout.LayoutParams(0,dp(42),1));

        LinearLayout.LayoutParams cardLp=new LinearLayout.LayoutParams(-1,-2);
        cardLp.bottomMargin=dp(6);
        body.addView(card,cardLp);
        card.setFocusable(true);
        card.setFocusableInTouchMode(false);
        card.setClickable(true);
        card.setOnFocusChangeListener((v,focused)->{
            card.setBackgroundDrawable(focused?focusBackground():buttonBackground(normal,border));
            title.setTextColor(focused?(isDark()?Color.WHITE:blue):(status==1?green:mainText()));
            ensureVisible(v);
        });
        card.setOnClickListener(v->showDomainTaskOptionsDialog(task,status,domain,date));
        card.setTag("domain-task-"+task.id);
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

    private void addCircularProgress(int percent) {
        CircleProgressView ring=new CircleProgressView(this,Math.max(0,Math.min(100,percent)),"הושלמו");
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(96),dp(96));
        lp.gravity=Gravity.CENTER_HORIZONTAL;
        lp.topMargin=dp(1); lp.bottomMargin=dp(1);
        body.addView(ring,lp);
    }

    private int blendColor(int start,int end,double amount) {
        double t=Math.max(0,Math.min(1,amount));
        int r=(int)(Color.red(start)+(Color.red(end)-Color.red(start))*t);
        int g=(int)(Color.green(start)+(Color.green(end)-Color.green(start))*t);
        int b=(int)(Color.blue(start)+(Color.blue(end)-Color.blue(start))*t);
        return Color.rgb(r,g,b);
    }

    private int macroColor(double amount,double target) {
        double ratio=target<=0?0:amount/target;
        if(ratio<=1.0) return blendColor(Color.rgb(40,105,199),green,ratio);
        return blendColor(green,Color.rgb(225,82,82),Math.min(1.0,(ratio-1.0)/0.5));
    }

    private void addNutritionCards(double[] totals,int calorieTarget,double proteinTarget) {
        LinearLayout row=new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp=new LinearLayout.LayoutParams(-1,-2);
        rowLp.topMargin=dp(4); rowLp.bottomMargin=dp(5);
        body.addView(row,rowLp);
        View calories=macroCard("קלוריות",totals[0],calorieTarget,"קק״ל",Color.rgb(218,234,255));
        View protein=macroCard("חלבון",totals[1],proteinTarget,"ג׳",Color.rgb(213,247,226));
        row.addView(calories,new LinearLayout.LayoutParams(0,dp(116),1));
        LinearLayout.LayoutParams second=new LinearLayout.LayoutParams(0,dp(116),1);
        second.leftMargin=dp(7); row.addView(protein,second);
    }

    private int macroAccent(String title) {
        if(title.contains("קלוריות")) return Color.rgb(36,112,231);
        if(title.contains("חלבון")) return Color.rgb(18,158,91);
        if(title.contains("שומ")) return Color.rgb(232,125,24);
        return Color.rgb(132,82,213);
    }

    private View macroCard(String title,double value,double target,String unit,int tint) {
        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(4),dp(5),dp(4),dp(5));
        card.setGravity(Gravity.CENTER_VERTICAL);
        int accent=macroAccent(title);
        card.setBackgroundDrawable(buttonBackground(isDark()?panelColor():tint,accent));
        TextView heading=text(title,12,true);
        heading.setTextColor(accent);
        heading.setSingleLine(true);
        heading.setIncludeFontPadding(false);
        heading.setPadding(0,0,0,0);
        heading.setEllipsize(android.text.TextUtils.TruncateAt.END);
        card.addView(heading,new LinearLayout.LayoutParams(-1,dp(18)));
        TextView number=text(String.valueOf(Math.round(value)),22,true);
        number.setTextColor(accent);
        number.setSingleLine(true);
        number.setIncludeFontPadding(false);
        number.setPadding(0,0,0,0);
        number.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        card.addView(number,new LinearLayout.LayoutParams(-1,dp(28)));
        TextView targetText=text("יעד "+Math.round(target)+" "+unit,10,true);
        targetText.setTextColor(secondaryText());
        targetText.setSingleLine(true);
        targetText.setIncludeFontPadding(false);
        targetText.setPadding(0,0,0,0);
        targetText.setEllipsize(android.text.TextUtils.TruncateAt.END);
        targetText.setTextScaleX(0.92f);
        card.addView(targetText,new LinearLayout.LayoutParams(-1,dp(18)));
        LinearLayout track=new LinearLayout(this);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setBackgroundDrawable(buttonBackground(isDark()?Color.rgb(62,72,82):Color.rgb(207,218,232),isDark()?Color.rgb(62,72,82):Color.rgb(207,218,232)));
        LinearLayout.LayoutParams trackLp=new LinearLayout.LayoutParams(-1,dp(7));
        trackLp.topMargin=dp(4);
        card.addView(track,trackLp);
        double ratio=target<=0?0:value/target;
        float fill=(float)Math.max(0,Math.min(1,ratio));
        View filled=new View(this);
        int fillColor=macroColor(value,target);
        filled.setBackgroundDrawable(buttonBackground(fillColor,fillColor));
        track.addView(filled,new LinearLayout.LayoutParams(0,-1,fill));
        View rest=new View(this);
        track.addView(rest,new LinearLayout.LayoutParams(0,-1,1f-fill));
        return card;
    }

    private void addMacroSummaryRow(double fat,double fatTarget,double carbs,double carbsTarget) {
        LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.bottomMargin=dp(5); body.addView(row,lp);
        View fats=macroCard("שומנים",fat,fatTarget,"ג׳",Color.rgb(255,231,202));
        View carbohydrates=macroCard("פחמימות",carbs,carbsTarget,"ג׳",Color.rgb(235,222,255));
        row.addView(fats,new LinearLayout.LayoutParams(0,dp(116),1));
        LinearLayout.LayoutParams second=new LinearLayout.LayoutParams(0,dp(116),1);
        second.leftMargin=dp(7); row.addView(carbohydrates,second);
    }

    private String fitnessGoal() {
        return db.setting("fitness_goal","maintain");
    }

    private String fitnessGoalLabel() {
        String goal=fitnessGoal();
        if("muscle_gain".equals(goal)) return "עלייה במסת שריר";
        if("cut".equals(goal)) return "חיטוב";
        return "שמירה על המצב";
    }

    private int calorieTarget(AppDb.Profile profile) {
        int tdee=dailyEnergy(profile);
        if("muscle_gain".equals(fitnessGoal())) return tdee+200;
        if("cut".equals(fitnessGoal())) return (int)Math.max(restingEnergy(profile),tdee-300);
        return tdee;
    }

    private double proteinTarget(AppDb.Profile profile) {
        double factor="maintain".equals(fitnessGoal())?1.6:1.8;
        return profile.weightKg*factor;
    }

    private double fatTarget(AppDb.Profile profile) {
        return calorieTarget(profile)*0.25/9.0;
    }

    private double carbTarget(AppDb.Profile profile) {
        double remaining=calorieTarget(profile)-proteinTarget(profile)*4.0-fatTarget(profile)*9.0;
        return Math.max(0,remaining/4.0);
    }

    private void showProfileWizard(final boolean firstTime) {
        screen="profile";
        mandatoryProfile=firstTime;
        AppDb.Profile old=db.getProfile();
        begin(firstTime?"ברוך הבא – הגדרת פרופיל":"פרופיל אישי","מגדירים את הנתונים ואת המטרה האישית");
        label("איך לפנות אליך?");
        final EditText userName=new EditText(this);
        userName.setSingleLine(true); userName.setTextSize(16); userName.setTextColor(mainText());
        userName.setHint("השם שלך"); userName.setText(db.setting("user_name",""));
        userName.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL); userName.setPadding(dp(9),dp(4),dp(9),dp(4));
        userName.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
        LinearLayout.LayoutParams nameLp=new LinearLayout.LayoutParams(-1,dp(44)); nameLp.bottomMargin=dp(5); body.addView(userName,nameLp);
        userName.setOnFocusChangeListener((v,focused)->{userName.setBackgroundDrawable(focused?focusBackground():buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));ensureVisible(v);});
        label("נתונים לחישוב יעד התזונה");
        final Spinner sex=new Spinner(this);
        sex.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"גבר","אישה"}));
        if(old!=null && "female".equals(old.sex)) sex.setSelection(1);
        body.addView(text("מגדר לצורך נוסחת החישוב",13,false));
        body.addView(sex,new LinearLayout.LayoutParams(-1,dp(42)));
        final EditText age=numberField("גיל בשנים",old==null?"":String.valueOf(old.age),false);
        final EditText height=numberField("גובה בסנטימטרים",old==null?"":String.valueOf(old.heightCm),true);
        final EditText weight=numberField("משקל בקילוגרמים",old==null?"":String.valueOf(old.weightKg),true);

        label("המטרה שלך");
        final String[] goalCodes={"maintain","muscle_gain","cut"};
        final String[] goalNames={"שמירה על המצב הנוכחי","עלייה במסת שריר","חיטוב"};
        final Spinner goal=new Spinner(this);
        goal.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,goalNames));
        String savedGoal=fitnessGoal();
        int goalIndex=0;
        for(int i=0;i<goalCodes.length;i++) if(goalCodes[i].equals(savedGoal)) goalIndex=i;
        goal.setSelection(goalIndex);
        body.addView(goal,new LinearLayout.LayoutParams(-1,dp(44)));
        smallNote("היעדים הקלוריים והחלבון יחושבו לפי המטרה שתבחר. ניתן לשנות אותה בהמשך.");

        label("רמת פעילות יומיומית");
        final String[] activityNames={"מעט מאוד – רוב היום בישיבה","פעילות קלה – הליכות קצרות","פעילות בינונית – תנועה קבועה","פעילות גבוהה – יום פעיל","פעילות גבוהה מאוד"};
        final double[] factors={1.20,1.375,1.55,1.725,1.90};
        final Spinner activity=new Spinner(this);
        activity.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,activityNames));
        if(old!=null) {
            int selected=0; for(int i=0;i<factors.length;i++)if(Math.abs(old.activityFactor-factors[i])<0.02)selected=i;
            activity.setSelection(selected);
        }
        body.addView(activity,new LinearLayout.LayoutParams(-1,dp(44)));
        smallNote("ההוצאה הקלורית היא אומדן לפי גיל, גובה, משקל ורמת פעילות; אינה מדידה.");
        button(firstTime?"שמירת הפרופיל והמשך":"שמירת שינויים",()->{
            int a=parseInt(age.getText().toString(),0);
            double h=parseDouble(height.getText().toString(),0);
            double w=parseDouble(weight.getText().toString(),0);
            int idx=activity.getSelectedItemPosition();
            if(a<19 || a>100 || h<100 || h>230 || w<30 || w>300) {
                toast("בדוק את הגיל, הגובה והמשקל. החישוב מיועד למבוגרים מגיל 19.");
                return;
            }
            String enteredName=userName.getText().toString().trim();
            if(firstTime && enteredName.length()==0){toast("יש להזין שם כדי להמשיך");return;}
            if(enteredName.length()>0) db.setSetting("user_name",enteredName);
            db.setSetting("name_setup_done","1");
            db.saveProfile(sex.getSelectedItemPosition()==0?"male":"female",a,h,w,0,factors[idx],activityNames[idx]);
            db.setSetting("fitness_goal",goalCodes[goal.getSelectedItemPosition()]);
            mandatoryProfile=false;
            if(firstTime) showDailyTipIfNeeded(); else showHome();
        });
        if(!firstTime) button("ביטול",()->showHealthHome());
        focusFirst();
    }

    private EditText numberField(String hint,String value,boolean decimal) {
        EditText e=new EditText(this);
        e.setSingleLine(true); e.setTextSize(15); e.setTextColor(mainText());
        e.setHint(hint); e.setText(value);
        e.setInputType(decimal?android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL:android.text.InputType.TYPE_CLASS_NUMBER);
        e.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        e.setPadding(dp(8),dp(3),dp(8),dp(3));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(43)); lp.bottomMargin=dp(5);
        e.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
        e.setOnFocusChangeListener((v,focused)->{
            e.setBackgroundDrawable(focused?focusBackground():buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
            ensureVisible(v);
        });
        body.addView(e,lp);
        return e;
    }

    private double parseDouble(String value,double fallback) {
        try { return Double.parseDouble(value.trim().replace(',','.')); } catch(Exception e) { return fallback; }
    }

    private double restingEnergy(AppDb.Profile p) {
        double base=10.0*p.weightKg+6.25*p.heightCm-5.0*p.age;
        return base+("male".equals(p.sex)?5.0:-161.0);
    }

    private int dailyEnergy(AppDb.Profile p) {
        return (int)Math.round(restingEnergy(p)*p.activityFactor);
    }

    private void showHealthHome() {
        screen="nutritionDashboard";
        AppDb.Profile p=db.getProfile();
        if(p==null){showProfileWizard(true);return;}
        double[] totals=db.foodTotals(AppDb.day());
        begin("","");
        String name=db.setting("user_name","").trim();
        LinearLayout welcome=new LinearLayout(this);
        welcome.setOrientation(LinearLayout.VERTICAL);
        welcome.setGravity(Gravity.CENTER_VERTICAL);
        welcome.setPadding(dp(11),dp(4),dp(11),dp(4));
        welcome.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(217,229,241)));
        TextView greeting=text(name.length()==0?"שלום וברוך הבא":"שלום, "+name,18,true);
        greeting.setTextColor(isDark()?mainText():Color.rgb(38,91,157));
        greeting.setPadding(0,0,0,0);
        welcome.addView(greeting,new LinearLayout.LayoutParams(-1,dp(25)));
        TextView subtitle=text("המאזן התזונתי שלך · "+hebrewDate(Calendar.getInstance()),11,false);
        subtitle.setTextColor(secondaryText());
        subtitle.setPadding(0,0,0,0);
        welcome.addView(subtitle,new LinearLayout.LayoutParams(-1,dp(18)));
        LinearLayout.LayoutParams welcomeLp=new LinearLayout.LayoutParams(-1,dp(51));
        welcomeLp.bottomMargin=dp(6);
        body.addView(welcome,welcomeLp);

        addCaloriesHero(totals[0],calorieTarget(p));
        TextView macroHeading=text("התקדמות ביעדי התזונה",13,true);
        macroHeading.setTextColor(isDark()?mainText():Color.rgb(57,79,103));
        macroHeading.setPadding(dp(2),dp(2),dp(2),dp(3));
        body.addView(macroHeading,new LinearLayout.LayoutParams(-1,dp(23)));
        LinearLayout macroRow=new LinearLayout(this);
        macroRow.setOrientation(LinearLayout.HORIZONTAL);
        macroRow.setGravity(Gravity.CENTER);
        body.addView(macroRow,new LinearLayout.LayoutParams(-1,dp(63)));
        addDashboardMacroTile(macroRow,"חלבון",totals[1],proteinTarget(p),Color.rgb(36,153,100));
        addDashboardMacroTile(macroRow,"פחמימות",totals[3],carbTarget(p),Color.rgb(218,143,43));
        addDashboardMacroTile(macroRow,"שומנים",totals[2],fatTarget(p),Color.rgb(133,99,190));

        TextView addFood=compactButton("＋  הוספת מאכל",Color.rgb(43,119,204),()->showFoodPicker(),false);
        addFood.setTextSize(15);
        addFood.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        LinearLayout.LayoutParams addLp=new LinearLayout.LayoutParams(-1,dp(44));
        addLp.topMargin=dp(7);
        body.addView(addFood,addLp);
        LinearLayout shortcuts=new LinearLayout(this);
        shortcuts.setOrientation(LinearLayout.HORIZONTAL);
        shortcuts.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams shortcutsLp=new LinearLayout.LayoutParams(-1,dp(40));
        shortcutsLp.topMargin=dp(6);
        body.addView(shortcuts,shortcutsLp);
        int waterTarget=Math.max(250,parseInt(db.setting("water_target_ml","2000"),2000));
        int waterPercent=(int)Math.min(100,Math.round(db.waterTotal(AppDb.day())*100.0/waterTarget));
        TextView mealsShortcut=compactButton("ארוחות שמורות · "+db.getSavedMeals().size(),Color.rgb(39,151,101),()->showSavedMeals(),false);
        mealsShortcut.setTextSize(11);
        shortcuts.addView(mealsShortcut,new LinearLayout.LayoutParams(0,-1,1));
        TextView waterShortcut=compactButton("שתייה · "+waterPercent+"%",Color.rgb(35,145,150),()->showWaterTracker(),false);
        waterShortcut.setTextSize(11);
        LinearLayout.LayoutParams waterShortcutLp=new LinearLayout.LayoutParams(0,-1,1);
        waterShortcutLp.leftMargin=dp(5);
        shortcuts.addView(waterShortcut,waterShortcutLp);
        focusFirst();
    }

    private void addCaloriesHero(double consumed,int target) {
        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(10),dp(6),dp(10),dp(6));
        int accent=Color.rgb(43,119,204);
        GradientDrawable normalCardBackground=buttonBackground(isDark()?panelColor():Color.rgb(231,241,253),accent);
        card.setBackgroundDrawable(normalCardBackground);
        card.setFocusable(false);
        card.setFocusableInTouchMode(false);
        card.setClickable(false);
        TextView heading=text("קלוריות שנצרכו היום",14,true);
        heading.setTextColor(accent);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(0,0,0,0);
        card.addView(heading,new LinearLayout.LayoutParams(-1,dp(18)));
        TextView amount=text(String.format(Locale.US,"%,d",Math.round(consumed)),31,true);
        amount.setTextColor(accent);
        amount.setGravity(Gravity.CENTER);
        amount.setPadding(0,0,0,0);
        amount.setIncludeFontPadding(false);
        card.addView(amount,new LinearLayout.LayoutParams(-1,dp(34)));
        TextView targetText=text("מתוך יעד של "+String.format(Locale.US,"%,d",target)+" קלוריות",11,false);
        targetText.setTextColor(secondaryText());
        targetText.setGravity(Gravity.CENTER);
        targetText.setPadding(0,0,0,0);
        card.addView(targetText,new LinearLayout.LayoutParams(-1,dp(16)));
        LinearLayout track=new LinearLayout(this);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setBackgroundDrawable(buttonBackground(isDark()?Color.rgb(63,75,88):Color.rgb(205,222,242),isDark()?Color.rgb(63,75,88):Color.rgb(205,222,242)));
        LinearLayout.LayoutParams trackLp=new LinearLayout.LayoutParams(-1,dp(8));
        trackLp.topMargin=dp(3);
        trackLp.bottomMargin=dp(2);
        card.addView(track,trackLp);
        float fill=target<=0?0:(float)Math.max(0,Math.min(1,consumed/target));
        View filled=new View(this);
        int fillColor=macroColor(consumed,target);
        filled.setBackgroundDrawable(buttonBackground(fillColor,fillColor));
        track.addView(filled,new LinearLayout.LayoutParams(0,-1,fill));
        View rest=new View(this);
        track.addView(rest,new LinearLayout.LayoutParams(0,-1,1f-fill));
        long remaining=Math.round(target-consumed);
        TextView remainingText=text(remaining>=0?"נותרו "+String.format(Locale.US,"%,d",remaining)+" קלוריות":"חריגה של "+String.format(Locale.US,"%,d",-remaining)+" קלוריות",12,true);
        remainingText.setGravity(Gravity.CENTER);
        remainingText.setPadding(0,0,0,0);
        remainingText.setTextColor(remaining>=0?Color.rgb(38,133,91):Color.rgb(205,75,75));
        card.addView(remainingText,new LinearLayout.LayoutParams(-1,dp(16)));
        LinearLayout.LayoutParams cardLp=new LinearLayout.LayoutParams(-1,dp(108));
        cardLp.topMargin=dp(4);
        cardLp.bottomMargin=dp(7);
        body.addView(card,cardLp);
    }

    private void addDashboardMacroTile(LinearLayout parent,String title,double value,double target,int tint) {
        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(4),dp(5),dp(4),dp(4));
        int base=isDark()?panelColor():Color.WHITE;
        card.setBackgroundDrawable(buttonBackground(isDark()?blendColor(base,tint,0.15):blendColor(base,tint,0.09),isDark()?blendColor(base,tint,0.42):blendColor(base,tint,0.30)));
        TextView name=text(title,12,true);
        name.setGravity(Gravity.CENTER);
        name.setTextColor(tint);
        name.setPadding(0,0,0,0);
        card.addView(name,new LinearLayout.LayoutParams(-1,dp(17)));
        TextView amount=text(String.format(Locale.US,"%.0f / %.0f ג׳",value,target),10,true);
        amount.setGravity(Gravity.CENTER);
        amount.setTextColor(mainText());
        amount.setPadding(0,0,0,0);
        card.addView(amount,new LinearLayout.LayoutParams(-1,dp(16)));
        LinearLayout track=new LinearLayout(this);
        track.setOrientation(LinearLayout.HORIZONTAL);
        int trackColor=isDark()?Color.rgb(66,77,88):Color.rgb(225,231,237);
        track.setBackgroundDrawable(buttonBackground(trackColor,trackColor));
        LinearLayout.LayoutParams trackLp=new LinearLayout.LayoutParams(-1,dp(5));
        trackLp.topMargin=dp(4);
        card.addView(track,trackLp);
        float fill=target<=0?0:(float)Math.max(0,Math.min(1,value/target));
        View done=new View(this);
        done.setBackgroundDrawable(buttonBackground(macroColor(value,target),macroColor(value,target)));
        track.addView(done,new LinearLayout.LayoutParams(0,-1,fill));
        View rest=new View(this);
        track.addView(rest,new LinearLayout.LayoutParams(0,-1,1f-fill));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(60),1);
        lp.leftMargin=dp(3);
        lp.rightMargin=dp(3);
        parent.addView(card,lp);
    }

        private void showFitnessHome() {
        screen="fitnessHome";
        begin("כושר","מעקב אימונים אישי");
        int target=parseInt(db.setting("workout_weekly_goal","3"),3);
        smallNote("יעד שבועי: "+target+" אימונים · ימים: "+workoutDaysSummary());
        button("רישום אימון חדש",()->showWorkoutEditor());
        button("היסטוריית אימונים וגרף התקדמות",()->showWorkoutHistory());
        focusFirst();
    }

    private void showFoodPicker() {
        showFoodPicker(false);
    }

    private void showFoodPicker(final boolean mealMode) {
        screen="foodPicker";
        foodPickerForMeal=mealMode;
        begin(mealMode?"הוספת מרכיב לארוחה":"הוספת מאכל",
            mealMode?"חפש מאכל שיוכל להיכנס לארוחה השמורה":"הקלד שם או בחר קטגוריה, ואז לחץ על חיפוש");
        final EditText search=new EditText(this);
        search.setTag("food-search-input");
        search.setSingleLine(true);
        search.setHint("לדוגמה: לחם, שוקולד, חלב...");
        search.setTextSize(15);
        search.setTextColor(mainText());
        search.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        search.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        search.setPadding(dp(10),dp(4),dp(10),dp(4));
        search.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
        search.setOnFocusChangeListener((v,focused)->{
            search.setBackgroundDrawable(focused?focusBackground():buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
            ensureVisible(v);
        });
        body.addView(search,new LinearLayout.LayoutParams(-1,dp(44)));

        final Spinner category=new Spinner(this);
        final ArrayList<String> categories=db.getFoodCategories();
        category.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,categories));
        LinearLayout.LayoutParams categoryLp=new LinearLayout.LayoutParams(-1,dp(38));
        categoryLp.topMargin=dp(4);
        body.addView(category,categoryLp);

        final LinearLayout results=new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams resultsLp=new LinearLayout.LayoutParams(-1,-2);
        resultsLp.topMargin=dp(5);
        body.addView(results,resultsLp);

        final ArrayList<AppDb.Food> matches=new ArrayList<AppDb.Food>();
        final int[] visibleCount={8};
        final boolean[] hasSearched={false};
        final Runnable[] render={null};
        render[0]=()->{
            results.removeAllViews();
            if(!hasSearched[0]) {
                TextView prompt=text("החיפוש ממתין ללחיצה שלך. אפשר להקליד שם מאכל או לבחור קטגוריה.",13,false);
                prompt.setGravity(Gravity.CENTER);
                prompt.setTextColor(secondaryText());
                prompt.setPadding(dp(8),dp(13),dp(8),dp(13));
                results.addView(prompt,new LinearLayout.LayoutParams(-1,-2));
                return;
            }
            int count=Math.min(matches.size(),visibleCount[0]);
            if(count==0) {
                TextView empty=text("לא נמצאו התאמות. נסה כתיב אחר או בחר קטגוריה אחרת.",13,false);
                empty.setGravity(Gravity.CENTER);
                empty.setTextColor(secondaryText());
                empty.setPadding(dp(8),dp(12),dp(8),dp(12));
                results.addView(empty,new LinearLayout.LayoutParams(-1,-2));
            } else {
                for(int i=0;i<count;i++) {
                    final AppDb.Food food=matches.get(i);
                    String macroText="ל-100 גרם: "+Math.round(food.kcal100)+" קק״ל · חלבון "+String.format(Locale.US,"%.1f",food.protein100)+" ג׳";
                    if(food.fat100>=0 && food.carbs100>=0)
                        macroText+="\nשומן "+String.format(Locale.US,"%.1f",food.fat100)+" ג׳ · פחמימות "+String.format(Locale.US,"%.1f",food.carbs100)+" ג׳";
                    String portionText=food.servingGrams>0 && food.servingName!=null && food.servingName.length()>0
                        ?"\nמנה: 1 "+food.servingName+" ("+Math.round(food.servingGrams)+" גרם)":"";
                    addChoiceButton(results,food.name+"\n"+macroText+portionText,()->showFoodAmountDialog(food,mealMode));
                }
                if(matches.size()>count) {
                    final int remaining=matches.size()-count;
                    addChoiceButton(results,"הצג עוד 8 תוצאות · נותרו "+remaining,()->{
                        visibleCount[0]=Math.min(matches.size(),visibleCount[0]+8);
                        render[0].run();
                    });
                }
            }
        };

        final Runnable[] runSearch={null};
        runSearch[0]=()->{
            String selectedCategory=category.getSelectedItem()==null?"הכל":category.getSelectedItem().toString();
            String query=search.getText().toString().trim();
            if(query.length()==0 && "הכל".equals(selectedCategory)) {
                hasSearched[0]=false;
                matches.clear();
                render[0].run();
                toast("הקלד שם מאכל או בחר קטגוריה לפני החיפוש.");
                return;
            }
            hasSearched[0]=true;
            matches.clear();
            matches.addAll(db.getFoods(query,selectedCategory));
            visibleCount[0]=8;
            render[0].run();
        };

        search.setOnKeyListener((v,keyCode,event)->{
            if(event.getAction()==KeyEvent.ACTION_DOWN &&
                (keyCode==KeyEvent.KEYCODE_DPAD_CENTER || keyCode==KeyEvent.KEYCODE_ENTER || keyCode==KeyEvent.KEYCODE_5)) {
                runSearch[0].run();
                return true;
            }
            return false;
        });

        TextView searchButton=compactButton("חיפוש במאגר",Color.rgb(43,119,204),()->runSearch[0].run(),false);
        searchButton.setTextSize(15);
        searchButton.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        searchButton.setTag("food-search-action");
        LinearLayout.LayoutParams searchLp=new LinearLayout.LayoutParams(-1,dp(43));
        searchLp.topMargin=dp(5);
        body.addView(searchButton,searchLp);

        render[0].run();
        button("הוספת מאכל אישי למאגר",()->addCustomFoodDialog(mealMode));
        smallNote("החיפוש אינו פועל בזמן ההקלדה — רק לאחר אישור.");
        focusFirst();
    }

        private void addChoiceButton(LinearLayout parent,String title,Runnable action) {
        final TextView b=new TextView(this);
        b.setText(title); b.setTextSize(14); b.setTextColor(mainText()); b.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        b.setPadding(dp(10),dp(7),dp(10),dp(7)); b.setMinHeight(dp(43));
        b.setFocusable(true); b.setFocusableInTouchMode(false);
        b.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
        b.setOnFocusChangeListener((v,focused)->{
            b.setBackgroundDrawable(focused?focusBackground():buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
            b.setTextColor(focused?(isDark()?Color.WHITE:blue):mainText()); ensureVisible(v);
        });
        b.setOnClickListener(v->{if(action!=null)action.run();});
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(5);parent.addView(b,lp);
    }

    private void showFoodAmountDialog(final AppDb.Food food) {
        showFoodAmountDialog(food,false);
    }

    private void showFoodAmountDialog(final AppDb.Food food,final boolean mealMode) {
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(10),dp(3),dp(10),0);
        final String[] unitOptions=food.servingGrams>0 && food.servingName!=null && food.servingName.length()>0
            ?new String[]{"גרמים",food.servingName+" ("+Math.round(food.servingGrams)+" גרם)"}:new String[]{"גרמים"};
        final Spinner units=new Spinner(this);
        units.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,unitOptions));
        if(unitOptions.length>1) units.setSelection(1);
        box.addView(units);
        final EditText quantity=new EditText(this);
        quantity.setSingleLine(true);
        quantity.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        quantity.setText(unitOptions.length>1?"1":"100");
        quantity.setHint(unitOptions.length>1?"מספר מנות":"כמות בגרמים");
        quantity.setTextSize(17);
        quantity.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        box.addView(quantity,new LinearLayout.LayoutParams(-1,dp(43)));
        final Spinner meal=new Spinner(this);
        meal.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"ארוחת בוקר","ארוחת צהריים","ארוחת ערב","ביניים"}));
        if(!mealMode) box.addView(meal);
        units.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent,View view,int position,long id) {
                quantity.setText(position==1?"1":"100");
                quantity.setHint(position==1?"מספר מנות":"כמות בגרמים");
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        String detail=Math.round(food.kcal100)+" קק״ל ל-100 גרם · חלבון "+String.format(Locale.US,"%.1f",food.protein100)+" ג׳";
        if(food.fat100>=0 && food.carbs100>=0)
            detail+=" · שומן "+String.format(Locale.US,"%.1f",food.fat100)+" ג׳ · פחמימות "+String.format(Locale.US,"%.1f",food.carbs100)+" ג׳";
        new AlertDialog.Builder(this).setTitle(food.name).setMessage(detail)
            .setView(box).setPositiveButton(mealMode?"הוספה לארוחה":"הוספה",(d,w)->{
                double amount=parseDouble(quantity.getText().toString(),0);
                int unitIndex=units.getSelectedItemPosition();
                double grams=unitIndex==1?amount*food.servingGrams:amount;
                if(amount<=0 || amount>(unitIndex==1?30:3000) || grams<=0) {
                    toast("הזן כמות תקינה.");
                    return;
                }
                String unitLabel=unitIndex==1?food.servingName:"";
                double factor=grams/100.0;
                if(mealMode) {
                    if(savedMealDraft==null) savedMealDraft=new ArrayList<AppDb.SavedMealItem>();
                    AppDb.SavedMealItem item=new AppDb.SavedMealItem();
                    item.foodId=food.id;
                    item.foodName=food.name;
                    item.grams=grams;
                    item.kcal=food.kcal100*factor;
                    item.protein=food.protein100*factor;
                    item.fat=food.fat100<0?-1:food.fat100*factor;
                    item.carbs=food.carbs100<0?-1:food.carbs100*factor;
                    item.quantityLabel=unitLabel;
                    item.quantityCount=unitIndex==1?amount:0;
                    savedMealDraft.add(item);
                    showMealBuilder();
                } else {
                    db.addFoodLog(AppDb.day(),meal.getSelectedItem().toString(),food,grams,unitLabel,unitIndex==1?amount:0);
                    showHealthHome();
                }
            }).setNegativeButton("ביטול",null).show();
    }

        private void addCustomFoodDialog() {
        addCustomFoodDialog(false);
    }

    private void addCustomFoodDialog(final boolean returnToMealBuilder) {
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(10),0,dp(10),0);
        final EditText name=new EditText(this);name.setSingleLine(true);name.setHint("שם המאכל");box.addView(name);
        final EditText kcal=new EditText(this);kcal.setSingleLine(true);kcal.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);kcal.setHint("קלוריות ל-100 גרם");box.addView(kcal);
        final EditText protein=new EditText(this);protein.setSingleLine(true);protein.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);protein.setHint("חלבון בגרם ל-100 גרם");box.addView(protein);
        final EditText fat=new EditText(this);fat.setSingleLine(true);fat.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);fat.setHint("שומן בגרם ל-100 גרם");box.addView(fat);
        final EditText carbs=new EditText(this);carbs.setSingleLine(true);carbs.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);carbs.setHint("פחמימות בגרם ל-100 גרם");box.addView(carbs);
        final EditText servingName=new EditText(this);servingName.setSingleLine(true);servingName.setHint("יחידה ביתית (רשות, למשל: פרוסה)");box.addView(servingName);
        final EditText servingGrams=new EditText(this);servingGrams.setSingleLine(true);servingGrams.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);servingGrams.setHint("משקל היחידה בגרמים (רשות)");box.addView(servingGrams);
        android.widget.ScrollView scroll=new android.widget.ScrollView(this);scroll.addView(box);
        new AlertDialog.Builder(this).setTitle("מאכל אישי חדש").setMessage("הכנס ערכים לפי תווית המוצר או מקור אמין, ל-100 גרם.")
            .setView(scroll).setPositiveButton("שמירה",(d,w)->{
                String n=name.getText().toString().trim();double k=parseDouble(kcal.getText().toString(),-1);double pr=parseDouble(protein.getText().toString(),-1);
                double fa=parseDouble(fat.getText().toString(),-1);double ca=parseDouble(carbs.getText().toString(),-1);
                if(n.length()==0||k<0||k>1000||pr<0||pr>100||fa<0||fa>100||ca<0||ca>100||pr+fa+ca>100.5){toast("בדוק את שם המאכל ואת ערכי התזונה ל-100 גרם");return;}
                String portion=servingName.getText().toString().trim();
                double portionGrams=parseDouble(servingGrams.getText().toString(),0);
                if((portion.length()==0)!=(portionGrams<=0)){toast("כדי להגדיר יחידה ביתית יש למלא גם שם וגם משקל.");return;}
                db.addCustomFood(n,"מאכלים אישיים",k,pr,fa,ca,portion,portionGrams);
                showFoodPicker(returnToMealBuilder);
            }).setNegativeButton("ביטול",null).show();
    }

        private void showSavedMeals() {
        screen="savedMeals";
        begin("ארוחות שמורות","שמור ארוחות קבועות והוסף אותן ליומן בפעולה אחת");
        ArrayList<AppDb.SavedMeal> meals=db.getSavedMeals();
        if(meals.size()==0) smallNote("עדיין לא שמרת ארוחות. אפשר ליצור ארוחה שמורכבת מכמה מאכלים.");
        for(final AppDb.SavedMeal meal:meals) {
            String subtitle=meal.itemCount+" מרכיבים · "+Math.round(meal.kcal)+" קלוריות לכל הכמות השמורה";
            addChoiceButton(body,meal.name+"\n"+subtitle,()->showSavedMealOptions(meal));
        }
        button("＋ יצירת ארוחה שמורה",()->{
            savedMealDraft=new ArrayList<AppDb.SavedMealItem>();
            savedMealDraftName="";
            showMealBuilder();
        });
        focusFirst();
    }

    private void showSavedMealOptions(final AppDb.SavedMeal meal) {
        final String[] options={"הוספת הארוחה ליומן","הצגת מרכיבים וערכים","מחיקת ארוחה"};
        new AlertDialog.Builder(this).setTitle(meal.name)
            .setItems(options,(dialog,which)->{
                if(which==0) showSavedMealAddDialog(meal);
                else if(which==1) showSavedMealDetails(meal);
                else if(which==2) new AlertDialog.Builder(this).setTitle("מחיקת ארוחה")
                    .setMessage("למחוק את הארוחה השמורה ואת רשימת המרכיבים שלה?")
                    .setPositiveButton("מחיקה",(d,w)->{db.deleteSavedMeal(meal.id);showSavedMeals();})
                    .setNegativeButton("ביטול",null).show();
            }).setNegativeButton("סגירה",null).show();
    }

    private void showSavedMealDetails(AppDb.SavedMeal meal) {
        ArrayList<AppDb.SavedMealItem> items=db.getSavedMealItems(meal.id);
        StringBuilder details=new StringBuilder();
        double protein=0,fat=0,carbs=0;
        for(AppDb.SavedMealItem item:items) {
            details.append("• ").append(item.foodName).append(" · ").append(Math.round(item.grams)).append(" גרם · ")
                .append(Math.round(item.kcal)).append(" קק״ל\n");
            protein+=item.protein;
            if(item.fat>=0) fat+=item.fat;
            if(item.carbs>=0) carbs+=item.carbs;
        }
        details.append("\nסה״כ: ").append(Math.round(meal.kcal)).append(" קלוריות")
            .append("\nחלבון: ").append(Math.round(protein)).append(" גרם")
            .append("\nשומן: ").append(Math.round(fat)).append(" גרם")
            .append("\nפחמימות: ").append(Math.round(carbs)).append(" גרם");
        new AlertDialog.Builder(this).setTitle(meal.name).setMessage(details.toString())
            .setPositiveButton("סגירה",null).show();
    }

    private void showSavedMealAddDialog(final AppDb.SavedMeal meal) {
        final Spinner mealType=new Spinner(this);
        mealType.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,
            new String[]{"ארוחת בוקר","ארוחת צהריים","ארוחת ערב","ביניים"}));
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(10),dp(2),dp(10),0);
        TextView prompt=text("לאיזו ארוחה להוסיף את המרכיבים?",13,false);
        box.addView(prompt,new LinearLayout.LayoutParams(-1,dp(28)));
        box.addView(mealType,new LinearLayout.LayoutParams(-1,dp(42)));
        new AlertDialog.Builder(this).setTitle(meal.name).setView(box)
            .setPositiveButton("הוספה ליומן",(dialog,which)->{
                ArrayList<AppDb.SavedMealItem> items=db.getSavedMealItems(meal.id);
                String selectedMeal=mealType.getSelectedItem().toString();
                for(AppDb.SavedMealItem item:items) {
                    if(item.grams<=0) continue;
                    AppDb.Food food=new AppDb.Food();
                    food.id=item.foodId;
                    food.name=item.foodName;
                    food.kcal100=item.kcal*100.0/item.grams;
                    food.protein100=item.protein*100.0/item.grams;
                    food.fat100=item.fat<0?-1:item.fat*100.0/item.grams;
                    food.carbs100=item.carbs<0?-1:item.carbs*100.0/item.grams;
                    db.addFoodLog(AppDb.day(),selectedMeal,food,item.grams,item.quantityLabel,item.quantityCount);
                }
                toast("הארוחה נוספה ליומן התזונה.");
                showHealthHome();
            }).setNegativeButton("ביטול",null).show();
    }

    private void showMealBuilder() {
        screen="mealBuilder";
        foodPickerForMeal=false;
        if(savedMealDraft==null) savedMealDraft=new ArrayList<AppDb.SavedMealItem>();
        begin("יצירת ארוחה שמורה","הרכב ארוחה מכמה מאכלים ושמור אותה לשימוש חוזר");
        final EditText name=new EditText(this);
        name.setSingleLine(true);
        name.setTextSize(15);
        name.setTextColor(mainText());
        name.setHint("שם הארוחה, למשל: ארוחת בוקר");
        name.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        name.setPadding(dp(9),dp(4),dp(9),dp(4));
        name.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
        name.setText(savedMealDraftName);
        name.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence value,int start,int count,int after) {}
            @Override public void onTextChanged(CharSequence value,int start,int before,int count) { savedMealDraftName=value.toString(); }
            @Override public void afterTextChanged(Editable value) {}
        });
        body.addView(name,new LinearLayout.LayoutParams(-1,dp(43)));

        double kcal=0,protein=0,fat=0,carbs=0;
        for(int i=0;i<savedMealDraft.size();i++) {
            final int index=i;
            final AppDb.SavedMealItem item=savedMealDraft.get(i);
            kcal+=item.kcal; protein+=item.protein;
            if(item.fat>=0) fat+=item.fat;
            if(item.carbs>=0) carbs+=item.carbs;
            addChoiceButton(body,item.foodName+"\n"+Math.round(item.grams)+" גרם · "+Math.round(item.kcal)+" קק״ל · להסרה לחץ כאן",
                ()->{savedMealDraft.remove(index);showMealBuilder();});
        }
        if(savedMealDraft.size()==0) smallNote("אין עדיין מרכיבים. לחץ על הכפתור למטה כדי לבחור מאכלים.");
        else {
            TextView total=text("סה״כ: "+Math.round(kcal)+" קלוריות · חלבון "+Math.round(protein)+" ג׳ · שומן "+Math.round(fat)+" ג׳ · פחמימות "+Math.round(carbs)+" ג׳",12,true);
            total.setTextColor(Color.rgb(39,151,101));
            total.setPadding(dp(2),dp(7),dp(2),dp(8));
            body.addView(total,new LinearLayout.LayoutParams(-1,-2));
        }
        button("＋ הוספת מאכל למרכיבים",()->showFoodPicker(true));
        button("שמירת הארוחה",()->{
            String mealName=savedMealDraftName==null?"":savedMealDraftName.trim();
            if(mealName.length()==0) { toast("הזן שם לארוחה."); return; }
            if(savedMealDraft.size()==0) { toast("הוסף לפחות מאכל אחד לארוחה."); return; }
            long id=db.saveMeal(mealName,savedMealDraft);
            if(id>0) {
                savedMealDraft=new ArrayList<AppDb.SavedMealItem>();
                savedMealDraftName="";
                toast("הארוחה נשמרה בהצלחה.");
                showSavedMeals();
            } else toast("לא ניתן היה לשמור את הארוחה.");
        });
        focusFirst();
    }

    private void showWaterTracker() {
        screen="waterTracker";
        begin("מעקב שתייה","רישום פשוט של כמות המים במהלך היום");
        int target=Math.max(250,Math.min(10000,parseInt(db.setting("water_target_ml","2000"),2000)));
        int total=db.waterTotal(AppDb.day());
        int percent=(int)Math.min(100,Math.round(total*100.0/target));

        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(10),dp(8),dp(10),dp(8));
        card.setBackgroundDrawable(buttonBackground(isDark()?panelColor():Color.rgb(232,247,249),Color.rgb(35,145,150)));
        TextView title=text("נרשמו היום",13,true);
        title.setGravity(Gravity.CENTER);
        title.setTextColor(Color.rgb(35,145,150));
        title.setPadding(0,0,0,0);
        card.addView(title,new LinearLayout.LayoutParams(-1,dp(20)));
        TextView amount=text(String.format(Locale.US,"%,d",total)+" מ״ל",30,true);
        amount.setGravity(Gravity.CENTER);
        amount.setTextColor(isDark()?mainText():Color.rgb(30,112,120));
        amount.setPadding(0,0,0,0);
        card.addView(amount,new LinearLayout.LayoutParams(-1,dp(38)));
        TextView goal=text("מתוך יעד אישי של "+String.format(Locale.US,"%,d",target)+" מ״ל · "+percent+"%",12,false);
        goal.setGravity(Gravity.CENTER);
        goal.setTextColor(secondaryText());
        goal.setPadding(0,0,0,0);
        card.addView(goal,new LinearLayout.LayoutParams(-1,dp(22)));
        LinearLayout track=new LinearLayout(this);
        track.setOrientation(LinearLayout.HORIZONTAL);
        int trackColor=isDark()?Color.rgb(65,79,87):Color.rgb(205,232,233);
        track.setBackgroundDrawable(buttonBackground(trackColor,trackColor));
        LinearLayout.LayoutParams trackLp=new LinearLayout.LayoutParams(-1,dp(9));
        trackLp.topMargin=dp(5);
        card.addView(track,trackLp);
        View fill=new View(this);
        fill.setBackgroundDrawable(buttonBackground(Color.rgb(35,145,150),Color.rgb(35,145,150)));
        track.addView(fill,new LinearLayout.LayoutParams(0,-1,(float)percent));
        View rest=new View(this);
        track.addView(rest,new LinearLayout.LayoutParams(0,-1,(float)(100-percent)));
        LinearLayout.LayoutParams cardLp=new LinearLayout.LayoutParams(-1,dp(112));
        cardLp.bottomMargin=dp(9);
        body.addView(card,cardLp);

        label("הוספה מהירה");
        LinearLayout quick=new LinearLayout(this);
        quick.setOrientation(LinearLayout.HORIZONTAL);
        quick.setGravity(Gravity.CENTER);
        body.addView(quick,new LinearLayout.LayoutParams(-1,dp(42)));
        TextView add250=compactButton("+250",Color.rgb(35,145,150),()->addWaterAmount(250),false);
        TextView add500=compactButton("+500",Color.rgb(35,145,150),()->addWaterAmount(500),false);
        TextView add750=compactButton("+750",Color.rgb(35,145,150),()->addWaterAmount(750),false);
        quick.addView(add250,new LinearLayout.LayoutParams(0,-1,1));
        LinearLayout.LayoutParams q2=new LinearLayout.LayoutParams(0,-1,1);q2.leftMargin=dp(4);q2.rightMargin=dp(4);
        quick.addView(add500,q2);
        quick.addView(add750,new LinearLayout.LayoutParams(0,-1,1));

        button("הזנת כמות אחרת",()->showCustomWaterDialog());
        button("שינוי היעד היומי",()->showWaterGoalDialog());
        ArrayList<AppDb.WaterLog> logs=db.getWaterLogs(AppDb.day());
        if(logs.size()>0) {
            label("הרישומים של היום");
            for(int i=0;i<logs.size() && i<8;i++) {
                final AppDb.WaterLog log=logs.get(i);
                String time=new SimpleDateFormat("HH:mm",Locale.US).format(new Date(log.createdAt));
                addChoiceButton(body,log.amountMl+" מ״ל · "+time+" · לביטול לחץ כאן",()->{
                    new AlertDialog.Builder(this).setTitle("ביטול רישום שתייה")
                        .setMessage("להסיר את הרישום של "+log.amountMl+" מ״ל?")
                        .setPositiveButton("הסרה",(d,w)->{db.deleteWaterLog(log.id);showWaterTracker();})
                        .setNegativeButton("ביטול",null).show();
                });
            }
        } else smallNote("הרישומים שתוסיף יופיעו כאן ויישמרו לפי תאריך.");
        focusFirst();
    }

    private void addWaterAmount(int amountMl) {
        if(db.addWaterLog(AppDb.day(),amountMl)>0) {
            toast("נוספו "+amountMl+" מ״ל למעקב השתייה.");
            showWaterTracker();
        } else toast("לא ניתן להוסיף את הכמות הזאת.");
    }

    private void showCustomWaterDialog() {
        final EditText amount=new EditText(this);
        amount.setSingleLine(true);
        amount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        amount.setTextSize(18);
        amount.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        amount.setHint("כמות במ״ל");
        amount.setText("300");
        new AlertDialog.Builder(this).setTitle("הוספת שתייה")
            .setMessage("הזן את הכמות במיליליטרים.")
            .setView(amount).setPositiveButton("הוספה",(d,w)->{
                int ml=parseInt(amount.getText().toString(),0);
                if(ml<=0 || ml>5000) { toast("הזן כמות בין 1 ל-5,000 מ״ל."); return; }
                addWaterAmount(ml);
            }).setNegativeButton("ביטול",null).show();
    }

    private void showWaterGoalDialog() {
        final EditText goal=new EditText(this);
        goal.setSingleLine(true);
        goal.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        goal.setTextSize(18);
        goal.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        goal.setHint("יעד במ״ל");
        goal.setText(db.setting("water_target_ml","2000"));
        new AlertDialog.Builder(this).setTitle("הגדרת יעד שתייה אישי")
            .setMessage("אפשר לקבוע כאן יעד מעקב אישי במיליליטרים.")
            .setView(goal).setPositiveButton("שמירה",(d,w)->{
                int ml=parseInt(goal.getText().toString(),0);
                if(ml<250 || ml>10000) { toast("הזן יעד בין 250 ל-10,000 מ״ל."); return; }
                db.setSetting("water_target_ml",String.valueOf(ml));
                showWaterTracker();
            }).setNegativeButton("ביטול",null).show();
    }

    private void showWorkoutEditor() {
        screen="workoutEditor";
        begin("רישום אימון","הוסף תרגילים והזן משקל, סטים וחזרות");
        final EditText duration=numberField("משך האימון בדקות",workoutDurationDraft,false);
        label("אופי האימון");
        final Spinner intensity=new Spinner(this);
        intensity.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"אימון משקולות רגיל","אימון מחזורי / עצים"}));
        intensity.setSelection(workoutIntensityDraft);
        body.addView(intensity,new LinearLayout.LayoutParams(-1,dp(42)));
        label("התרגילים באימון");
        if(workoutDraft.size()==0) smallNote("עדיין לא נוספו תרגילים.");
        for(int i=0;i<workoutDraft.size();i++) {
            final int idx=i; DraftExercise item=workoutDraft.get(i);
            LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER_VERTICAL);
            TextView info=text(item.exercise.name+"\n"+item.weight+" ק״ג · "+item.sets+" סטים × "+item.reps+" חזרות",13,false);
            row.addView(info,new LinearLayout.LayoutParams(0,dp(48),1));
            row.addView(compactButton("הסר",muted,()->{workoutDraft.remove(idx);showWorkoutEditor();},false),new LinearLayout.LayoutParams(dp(62),dp(38)));
            row.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(62,74,86):Color.rgb(226,233,239)));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(5);body.addView(row,lp);
        }
        button("+ הוספת תרגיל",()->{
            workoutDurationDraft=duration.getText().toString();workoutIntensityDraft=intensity.getSelectedItemPosition();showExercisePicker();
        });
        button("שמירת האימון",()->{
            workoutDurationDraft=duration.getText().toString();workoutIntensityDraft=intensity.getSelectedItemPosition();
            saveWorkout();
        });
        smallNote("קלוריות האימון מחושבות בקירוב לפי משך, משקל הגוף ועצימות הפעילות. משקל העבודה, הסטים והחזרות משמשים לגרף ההתקדמות.");
        footer("כושר",()->showFitnessHome(),"ביטול",()->{workoutDraft.clear();showFitnessHome();});
        focusFirst();
    }

    private void showExercisePicker() {
        screen="exercisePicker";
        begin("בחירת תרגיל","בחר תרגיל מתוך המאגר");
        for(String category:db.getExerciseCategories()) {
            if("הכל".equals(category))continue;
            label(category);
            for(final AppDb.Exercise ex:db.getExercises(category)) {
                addChoiceButton(body,ex.name,()->showExerciseEntryDialog(ex));
            }
        }
        footer("חזרה",()->showWorkoutEditor(),"בית",()->showHome());
        focusFirst();
    }

    private TextView exerciseFieldLabel(String value) {
        TextView caption=text(value,13,true);
        caption.setTextColor(secondaryText());
        caption.setPadding(dp(2),dp(4),dp(2),dp(2));
        return caption;
    }

    private void styleExerciseField(EditText field) {
        field.setTextSize(16);
        field.setTextColor(mainText());
        field.setSingleLine(true);
        field.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        field.setPadding(dp(8),dp(3),dp(8),dp(3));
        field.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
        field.setOnFocusChangeListener((v,focused)->{
            field.setBackgroundDrawable(focused?focusBackground():buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
        });
    }

    private void showExerciseEntryDialog(final AppDb.Exercise exercise) {
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(10),dp(2),dp(10),dp(2));
        box.addView(exerciseFieldLabel("משקל (בקילוגרמים; 0 לתרגיל ללא משקל)"));
        final EditText weight=new EditText(this);
        weight.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        weight.setHint("למשל 20"); weight.setText("0");
        styleExerciseField(weight); box.addView(weight,new LinearLayout.LayoutParams(-1,dp(40)));
        box.addView(exerciseFieldLabel("מספר סטים"));
        final EditText sets=new EditText(this);
        sets.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        sets.setHint("למשל 3"); sets.setText("3");
        styleExerciseField(sets); box.addView(sets,new LinearLayout.LayoutParams(-1,dp(40)));
        box.addView(exerciseFieldLabel("חזרות בכל סט"));
        final EditText reps=new EditText(this);
        reps.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        reps.setHint("למשל 10"); reps.setText("10");
        styleExerciseField(reps); box.addView(reps,new LinearLayout.LayoutParams(-1,dp(40)));
        new AlertDialog.Builder(this).setTitle(exercise.name).setView(box).setPositiveButton("הוספה",(d,w)->{
            double kg=parseDouble(weight.getText().toString(),0);
            int s=parseInt(sets.getText().toString(),0),r=parseInt(reps.getText().toString(),0);
            if(kg<0||kg>600||s<1||s>30||r<1||r>200){toast("בדוק משקל, סטים וחזרות");return;}
            workoutDraft.add(new DraftExercise(exercise,kg,s,r));showWorkoutEditor();
        }).setNegativeButton("ביטול",(d,w)->showExercisePicker()).show();
    }

    private void saveWorkout() {
        AppDb.Profile profile=db.getProfile();
        int minutes=parseInt(workoutDurationDraft,0);
        if(profile==null){showProfileWizard(true);return;}
        if(minutes<1||minutes>600||workoutDraft.size()==0){toast("הזן משך אימון והוסף לפחות תרגיל אחד");return;}
        double averageMet=0;
        for(DraftExercise e:workoutDraft)averageMet+=e.exercise.met;
        averageMet/=workoutDraft.size();
        double met=workoutIntensityDraft==1?Math.max(5.8,averageMet):averageMet;
        double kcal=met*profile.weightKg*(minutes/60.0);
        long workout=db.addWorkout(AppDb.day(),minutes,met,kcal);
        if(workout<0){toast("לא ניתן לשמור את האימון");return;}
        for(DraftExercise e:workoutDraft)db.addWorkoutItem(workout,e.exercise,e.weight,e.sets,e.reps);
        workoutDraft.clear();workoutDurationDraft="45";workoutIntensityDraft=0;
        new AlertDialog.Builder(this).setTitle("האימון נשמר")
            .setMessage("משך: "+minutes+" דקות\nהוצאה משוערת: "+Math.round(kcal)+" קלוריות")
            .setPositiveButton("המשך",(d,w)->showFitnessHome()).show();
    }

    private void showWorkoutHistory() {
        screen="workoutHistory";
        begin("היסטוריית אימונים","אימונים שנרשמו במכשיר");
        ArrayList<AppDb.Workout> workouts=db.getWorkouts();
        if(workouts.size()==0) smallNote("עדיין לא נרשמו אימונים.");
        for(AppDb.Workout w:workouts) {
            button(w.day+" · "+w.durationMinutes+" דקות · "+Math.round(w.kcal)+" קק״ל (אומדן)",
                ()->toast("האימון נשמר עם פירוט התרגילים והעומסים."));
        }
        button("גרף התקדמות לפי תרגיל",()->showExerciseProgressPicker());
        footer("תזונה וכושר",()->showHealthHome(),"בית",()->showHome());
        focusFirst();
    }

    private void showExerciseProgressPicker() {
        screen="exerciseProgressPicker";
        begin("גרף התקדמות","בחר תרגיל להצגת שינוי במשקל העבודה");
        for(String category:db.getExerciseCategories()) {
            if("הכל".equals(category))continue;
            label(category);
            for(final AppDb.Exercise ex:db.getExercises(category)) {
                addChoiceButton(body,ex.name,()->showExerciseChart(ex));
            }
        }
        footer("היסטוריה",()->showWorkoutHistory(),"בית",()->showHome());
        focusFirst();
    }

    private void showExerciseChart(AppDb.Exercise exercise) {
        screen="exerciseChart";
        ArrayList<AppDb.ExercisePoint> points=db.getExerciseHistory(exercise.id);
        begin(exercise.name,"משקל עבודה מרבי בכל אימון (ק״ג)");
        ProgressChartView chart=new ProgressChartView(this,points);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(180));cp.bottomMargin=dp(8);
        body.addView(chart,cp);
        if(points.size()==0) smallNote("אין עדיין נתוני אימון לתרגיל זה.");
        else {
            AppDb.ExercisePoint first=points.get(0),last=points.get(points.size()-1);
            smallNote("אימון ראשון: "+first.maxWeight+" ק״ג · אימון אחרון: "+last.maxWeight+" ק״ג");
            smallNote("נפח אחרון (משקל × סטים × חזרות): "+Math.round(last.volume));
        }
        footer("בחירת תרגיל",()->showExerciseProgressPicker(),"היסטוריה",()->showWorkoutHistory());
        focusFirst();
    }

    private void showToday(final String date,final boolean readOnly) {
        screen=readOnly?"historyDetail":"today"; historyDate=date;
        int[] s=db.summary(date); int pct=s[1]==0?0:(s[0]*100/s[1]);
        begin(readOnly?"דוח היסטורי":"הדוח היומי",date+"  ·  "+s[0]+"/"+s[1]+" הושלמו");
        addCircularProgress(pct);
        TextView summary=text(pct+"% השלמה",16,true);
        summary.setTextColor(macroColor(pct,100)); summary.setGravity(Gravity.CENTER);
        body.addView(summary,new LinearLayout.LayoutParams(-1,dp(28)));
        ArrayList<AppDb.Category> categories=db.getCategories();
        for(AppDb.Category c:categories) {
            ArrayList<AppDb.Task> tasks=db.getTasks(c.id); boolean has=false;
            for(AppDb.Task t:tasks) if(db.isDue(t,date))has=true;
            if(!has)continue;
            label(c.name);
            for(AppDb.Task t:tasks) {
                if(!db.isDue(t,date))continue;
                addTaskRow(t,db.status(t.id,date),readOnly,date);
            }
        }
        if(!readOnly) {
            button("סיום הדוח להיום",()->showHome());
            smallNote("אפשר לסמן 'לא להיום' לפעולה שאינה רלוונטית היום.");
        } else button("חזרה להיסטוריה",()->showHistory());
        footer("בית",()->showHome(),"חזרה",()->onBackPressed());
        final int restoreY=pendingTodayScrollY; pendingTodayScrollY=-1;
        focusFirst();
        if(restoreY>=0 && pageScroll!=null) pageScroll.post(()->pageScroll.scrollTo(0,restoreY));
    }

    private void addTaskRow(AppDb.Task task,int status,boolean readOnly,String date) {
        LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(5),dp(3),dp(5),dp(3));
        row.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(62,74,86):Color.rgb(226,233,239)));
        LinearLayout.LayoutParams rlp=new LinearLayout.LayoutParams(-1,-2); rlp.bottomMargin=dp(5); body.addView(row,rlp);
        int domain=domainForCategory(db.categoryName(task.categoryId));
        View stripe=new View(this); stripe.setBackgroundDrawable(buttonBackground(domainColor(domain),domainColor(domain)));
        LinearLayout.LayoutParams stripeLp=new LinearLayout.LayoutParams(dp(4),dp(34));
        stripeLp.rightMargin=dp(5); row.addView(stripe,stripeLp);
        String extra=task.windowStart!=null && task.windowEnd!=null?"\n"+task.windowStart+"–"+task.windowEnd:"";
        TextView name=text(task.title+extra,14,false); name.setPadding(dp(5),dp(4),dp(5),dp(4));
        row.addView(name,new LinearLayout.LayoutParams(0,dp(46),1));
        String statusText=status==1?"✓ בוצע":(status==2?"לא להיום":"סמן בוצע");
        TextView done=compactButton(statusText,status==1?green:blue,()->{
            if(!readOnly) {
                pendingTodayScrollY=pageScroll==null?0:pageScroll.getScrollY();
                preferredFocusTag="done-"+task.id; db.setStatus(task.id,date,status==1?0:1); showToday(date,false);
            }
        },readOnly);
        done.setTag("done-"+task.id); row.addView(done,new LinearLayout.LayoutParams(dp(85),dp(40)));
        if(!readOnly) {
            TextView na=compactButton(status==2?"בטל":"לא להיום",muted,()->{
                pendingTodayScrollY=pageScroll==null?0:pageScroll.getScrollY();
                preferredFocusTag="na-"+task.id; db.setStatus(task.id,date,status==2?0:2); showToday(date,false);
            },false);
            na.setTag("na-"+task.id);
            LinearLayout.LayoutParams nlp=new LinearLayout.LayoutParams(dp(74),dp(40)); nlp.leftMargin=dp(4); row.addView(na,nlp);
        }
    }

    private TextView compactButton(String value,int color,Runnable action,boolean disabled) {
        TextView t=new TextView(this); t.setText(value); t.setTextSize(12); t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER); t.setFocusable(!disabled); t.setFocusableInTouchMode(false);
        t.setBackgroundDrawable(buttonBackground(color,color));
        if(!disabled) {
            t.setOnFocusChangeListener((v,focused)->{
                t.setBackgroundDrawable(focused?focusBackground():buttonBackground(color,color));
                t.setTextColor(focused?(isDark()?Color.WHITE:blue):Color.WHITE); ensureVisible(v);
            });
            t.setOnClickListener(v->{if(action!=null)action.run();});
        }
        return t;
    }

    private void showCategories() {
        screen="categories"; begin("קטגוריות","בחר קטגוריה באמצעות החצים ולחצן האישור");
        ArrayList<AppDb.Category> categories=db.getCategories();
        for(int i=0;i<categories.size();i+=2) {
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            AppDb.Category first=categories.get(i);
            row.addView(categoryTile(first),new LinearLayout.LayoutParams(0,dp(105),1));
            if(i+1<categories.size()) {
                LinearLayout.LayoutParams spacer=new LinearLayout.LayoutParams(dp(7),1);
                row.addView(new View(this),spacer);
                row.addView(categoryTile(categories.get(i+1)),new LinearLayout.LayoutParams(0,dp(105),1));
            } else row.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(7);
            body.addView(row,lp);
        }
        button("+ הוספת קטגוריה אישית",()->addCategoryDialog());
        smallNote("אפשר להוסיף קטגוריות ומשימות בכל תחום אישי.");
        footer("בית",()->showHome(),"הוספת קטגוריה",()->addCategoryDialog());
        focusFirst();
    }

    private View categoryTile(final AppDb.Category category) {
        final LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL); card.setGravity(Gravity.CENTER);
        card.setPadding(dp(5),dp(4),dp(5),dp(4));
        card.setFocusable(true); card.setFocusableInTouchMode(false); card.setClickable(true);
        card.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
        CategoryIconView icon=new CategoryIconView(this,category.name);
        LinearLayout.LayoutParams ilp=new LinearLayout.LayoutParams(dp(43),dp(43));
        card.addView(icon,ilp);
        final TextView name=text(category.name,13,true); name.setGravity(Gravity.CENTER);
        name.setPadding(dp(1),dp(2),dp(1),0);
        card.addView(name,new LinearLayout.LayoutParams(-1,dp(21)));
        TextView count=text(db.getTasks(category.id).size()+" משימות",10,false);
        count.setGravity(Gravity.CENTER); count.setTextColor(secondaryText());
        card.addView(count,new LinearLayout.LayoutParams(-1,dp(17)));
        card.setOnFocusChangeListener((v,focused)->{
            card.setBackgroundDrawable(focused?focusBackground():buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
            name.setTextColor(focused?(isDark()?Color.WHITE:blue):mainText());
            name.setText((focused?"› ":"")+category.name);
            ensureVisible(v);
        });
        card.setOnClickListener(v->{preferredFocusTag=null;showCategory(category.id);});
        card.setTag("category-"+category.id);
        return card;
    }

    private void showCategory(long id) {
        screen="category"; selectedCategory=id;
        String name=db.categoryName(id); begin(name,"משימות בקטגוריה זו");
        ArrayList<AppDb.Task> tasks=db.getTasks(id);
        for(final AppDb.Task t:tasks) {
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
            String times=t.windowStart!=null && t.windowEnd!=null?"\n"+t.windowStart+"–"+t.windowEnd:"";
            TextView desc=text(t.title+"\n"+frequencyLabel(t)+times,13,false);
            row.addView(desc,new LinearLayout.LayoutParams(0,dp(54),1));
            TextView window=compactButton("שעות",domainColor(0),()->editTaskWindowDialog(t),false);
            row.addView(window,new LinearLayout.LayoutParams(dp(58),dp(38)));
            TextView del=compactButton("הסרה",muted,()->confirmDeleteTask(t.id,id),false);
            LinearLayout.LayoutParams delLp=new LinearLayout.LayoutParams(dp(63),dp(38)); delLp.leftMargin=dp(4); row.addView(del,delLp);
            row.setPadding(dp(5),dp(3),dp(5),dp(3));
            row.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(62,74,86):Color.rgb(226,233,239)));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(5); body.addView(row,lp);
        }
        button("+ הוספת משימה לקטגוריה",()->addTaskDialog(id));
        if(db.isCustomCategory(id)) button("מחיקת קטגוריה אישית",()->confirmDeleteCategory(id));
        footer("קטגוריות",()->showCategories(),"בית",()->showHome()); focusFirst();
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

    private EditText addWindowTimeField(LinearLayout box,String title,String initial) {
        TextView caption=text(title+" · הזן HHMM",12,true);
        caption.setTextColor(secondaryText());
        box.addView(caption,new LinearLayout.LayoutParams(-1,dp(22)));
        EditText field=new EditText(this);
        field.setSingleLine(true);
        field.setTextSize(17);
        field.setTextColor(mainText());
        field.setHint("למשל 0830");
        field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(4)});
        field.setText(initial);
        field.setSelectAllOnFocus(true);
        field.setGravity(Gravity.CENTER);
        field.setPadding(dp(8),dp(3),dp(8),dp(3));
        field.setBackgroundDrawable(buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
        field.setOnFocusChangeListener((v,focused)->{
            field.setBackgroundDrawable(focused?focusBackground():buttonBackground(panelColor(),isDark()?Color.rgb(70,83,96):Color.rgb(210,222,232)));
            ensureVisible(v);
            if(focused) field.selectAll();
        });
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(43));
        lp.bottomMargin=dp(6); box.addView(field,lp);
        return field;
    }

    private String compactTime(String value,String fallback) {
        if(value==null || value.trim().length()==0) return fallback;
        return value.replace(":","").trim();
    }

    private String readWindowTime(EditText field) {
        String raw=field.getText().toString().trim().replaceAll("[^0-9]","");
        if(raw.length()==0 || raw.length()>4) return null;
        if(raw.length()==1 || raw.length()==2) raw=String.format(Locale.US,"%02d00",parseInt(raw,-1));
        else if(raw.length()==3) raw="0"+raw;
        if(raw.length()!=4) return null;
        int hour=parseInt(raw.substring(0,2),-1);
        int minute=parseInt(raw.substring(2,4),-1);
        if(hour<0 || hour>23 || minute<0 || minute>59) return null;
        return String.format(Locale.US,"%02d:%02d",hour,minute);
    }

    private String windowFieldValue(String value,String fallback) {
        String compact=compactTime(value,fallback);
        if(compact.length()==4) return compact;
        if(compact.length()==3) return "0"+compact;
        if(compact.length()==1) return "0"+compact+"00";
        if(compact.length()==2) return compact+"00";
        return fallback;
    }

    private void addWindowEnabledHint(LinearLayout box,CheckBox enabled) {
        enabled.setText("להציג חלונית בזמן מוגדר");
        enabled.setTextColor(mainText());
        box.addView(enabled);
        TextView hint=text("לדוגמה: 0830 פירושו 08:30. אפשר להזין גם שעה בלבד, למשל 8.",11,false);
        hint.setTextColor(secondaryText());
        box.addView(hint,new LinearLayout.LayoutParams(-1,-2));
    }

    private void addTaskDialog(final long catId) {
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12),dp(4),dp(12),0);
        final EditText name=new EditText(this);
        name.setSingleLine(true); name.setHint("שם המשימה"); box.addView(name);
        final Spinner freq=new Spinner(this);
        String[] options={"כל יום","כל שבוע","כל חודש","כל יומיים","כל 3 ימים","כל 7 ימים","כל 14 ימים"};
        freq.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,options));
        box.addView(freq);
        final CheckBox windowEnabled=new CheckBox(this);
        addWindowEnabledHint(box,windowEnabled);
        final EditText start=addWindowTimeField(box,"תחילת הטווח","0800");
        final EditText end=addWindowTimeField(box,"סיום הטווח","1000");
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("משימה חדשה").setView(box)
            .setPositiveButton("שמירה",null).setNegativeButton("ביטול",null).create();
        dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String n=name.getText().toString().trim();
            if(n.length()==0){toast("יש להזין שם למשימה");return;}
            String windowStart=null,windowEnd=null;
            if(windowEnabled.isChecked()) {
                windowStart=readWindowTime(start); windowEnd=readWindowTime(end);
                if(windowStart==null || windowEnd==null) {toast("הזמן אינו תקין. הזן שעה ודקות בפורמט HHMM.");return;}
                if(windowStart.equals(windowEnd)) {toast("שעת ההתחלה ושעת הסיום חייבות להיות שונות.");return;}
            }
            int p=freq.getSelectedItemPosition(); String code="DAILY"; int interval=1;
            if(p==1){code="WEEKLY";interval=7;} else if(p==2){code="MONTHLY";interval=30;}
            else if(p==3){code="INTERVAL";interval=2;} else if(p==4){code="INTERVAL";interval=3;}
            else if(p==5){code="INTERVAL";interval=7;} else if(p==6){code="INTERVAL";interval=14;}
            long id=db.addTask(catId,n,code,interval);
            if(id>0 && windowStart!=null) db.setTaskWindow(id,windowStart,windowEnd);
            dialog.dismiss();
            showDomainOrCategoryAfterEdit(catId);
        }));
        dialog.show();
    }

    private void showDomainOrCategoryAfterEdit(long categoryId) {
        if("domainTasks".equals(screen)) showDomainTasks(domainForCategory(db.categoryName(categoryId)));
        else showCategory(categoryId);
    }

    private void editTaskWindowDialog(final AppDb.Task task) {
        final boolean returnToDomain="domainTasks".equals(screen);
        final int returnDomain=domainForCategory(db.categoryName(task.categoryId));
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12),dp(4),dp(12),0);
        final CheckBox enabled=new CheckBox(this);
        addWindowEnabledHint(box,enabled);
        enabled.setChecked(task.windowStart!=null && task.windowEnd!=null);
        final EditText start=addWindowTimeField(box,"תחילת הטווח",windowFieldValue(task.windowStart,"0800"));
        final EditText end=addWindowTimeField(box,"סיום הטווח",windowFieldValue(task.windowEnd,"1000"));
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("טווח שעות · "+task.title)
            .setView(box).setPositiveButton("שמירה",null).setNegativeButton("ביטול",null).create();
        dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            if(enabled.isChecked()) {
                String windowStart=readWindowTime(start),windowEnd=readWindowTime(end);
                if(windowStart==null || windowEnd==null) {toast("הזמן אינו תקין. הזן שעה ודקות בפורמט HHMM.");return;}
                if(windowStart.equals(windowEnd)) {toast("שעת ההתחלה ושעת הסיום חייבות להיות שונות.");return;}
                db.setTaskWindow(task.id,windowStart,windowEnd);
            } else db.setTaskWindow(task.id,null,null);
            dialog.dismiss();
            if(returnToDomain) {
                pendingDomainScrollY=pageScroll==null?0:pageScroll.getScrollY();
                pendingDomainFocusTag="domain-task-"+task.id;
                showDomainTasks(returnDomain);
            } else showCategory(task.categoryId);
        }));
        dialog.show();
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

    private int[] parseTime(String value,int defaultHour,int defaultMinute) {
        try {
            String[] parts=value.split(":");
            int hour=Integer.parseInt(parts[0]);
            int minute=Integer.parseInt(parts[1]);
            if(hour<0 || hour>23 || minute<0 || minute>59) throw new NumberFormatException();
            return new int[]{hour,minute};
        } catch(Exception e) {
            return new int[]{defaultHour,defaultMinute};
        }
    }

    private boolean taskWindowActive(AppDb.Task task,int nowMinute) {
        if(task.windowStart==null || task.windowEnd==null) return false;
        int[] start=parseTime(task.windowStart,0,0), end=parseTime(task.windowEnd,0,0);
        int from=start[0]*60+start[1], to=end[0]*60+end[1];
        if(from==to) return nowMinute==from;
        if(from<to) return nowMinute>=from && nowMinute<=to;
        return nowMinute>=from || nowMinute<=to;
    }

    private void checkTaskWindows() {
        if(windowDialogShowing || isFinishing() || !"home".equals(screen)) return;
        String today=AppDb.day();
        Calendar now=Calendar.getInstance();
        int nowMinute=now.get(Calendar.HOUR_OF_DAY)*60+now.get(Calendar.MINUTE);
        for(AppDb.Task task:db.dueTasks(today)) {
            String key=task.id+"-"+today;
            if(db.status(task.id,today)!=0 || shownWindowTasks.contains(key) || !taskWindowActive(task,nowMinute)) continue;
            String snoozeKey="task_window_snooze_"+task.id+"_"+today;
            long snooze=0; try{snooze=Long.parseLong(db.setting(snoozeKey,"0"));}catch(Exception ignored){}
            if(System.currentTimeMillis()<snooze) continue;
            shownWindowTasks.add(key); showTaskWindowDialog(task,today,snoozeKey); return;
        }
    }

    private void showTaskWindowDialog(final AppDb.Task task,final String date,final String snoozeKey) {
        windowDialogShowing=true;
        AlertDialog dialog=new AlertDialog.Builder(this)
            .setTitle("הגיע הזמן: "+task.title)
            .setMessage("המשימה נמצאת בטווח השעות "+task.windowStart+"–"+task.windowEnd+".\nהאם כבר ביצעת אותה?")
            .setPositiveButton("בוצע",(d,w)->{db.setStatus(task.id,date,1);windowDialogShowing=false;showHome();})
            .setNeutralButton("דחה ב־15 דקות",(d,w)->{
                db.setSetting(snoozeKey,String.valueOf(System.currentTimeMillis()+15L*60L*1000L));
                windowDialogShowing=false; showHome();
            })
            .setNegativeButton("לא עכשיו",(d,w)->{
                windowDialogShowing=false;
                if(pageScroll!=null)pageScroll.postDelayed(()->checkTaskWindows(),180);
            }).create();
        dialog.setOnCancelListener(d->{
            windowDialogShowing=false;
            if(pageScroll!=null)pageScroll.postDelayed(()->checkTaskWindows(),180);
        });
        dialog.show();
    }

    @Override protected void onResume() {
        super.onResume();
        if(db!=null && pageScroll!=null && "home".equals(screen))
            pageScroll.postDelayed(()->checkTaskWindows(),350);
    }

    private void showCategoryReminders(final long categoryId,final int domain) {
        screen="categoryReminders";
        reminderReturnCategoryId=categoryId;
        reminderReturnDomain=domain;
        begin("תזכורות · "+db.categoryName(categoryId),"תזכורות למשימות בקטגוריה זו בלבד");
        ArrayList<AppDb.Task> tasks=db.getTasks(categoryId);
        if(tasks.size()==0) smallNote("אין עדיין משימות בקטגוריה זו.");
        for(final AppDb.Task task:tasks) {
            String details=task.reminder
                ? String.format(Locale.US,"%02d:%02d",task.reminderHour,task.reminderMinute)+" · "+reminderFrequencyLabel(task)
                : "כבוי · לחץ להגדרה";
            button(task.title+"\n"+details,()->{
                if(task.reminder) {
                    new AlertDialog.Builder(this).setTitle(task.title)
                        .setItems(new String[]{"שינוי שעה ותדירות","כיבוי תזכורת"},(d,w)->{
                            if(w==0) pickReminderTime(task);
                            else {
                                db.disableReminder(task.id);
                                cancelReminder(task.id);
                                showCategoryReminders(categoryId,domain);
                            }
                        }).setNegativeButton("סגירה",null).show();
                } else pickReminderTime(task);
            });
        }
        smallNote("התזכורות יופעלו בשעות שהוגדרו וישוחזרו גם לאחר הפעלה מחדש.");
        footer("חזרה למשימות",()->showDomainTasks(domain),"בית",()->showHome());
        focusFirst();
    }

    private void showReminders() {
        screen="reminders"; begin("תזכורות","מגדירים פעם אחת – והן חוזרות אוטומטית");
        ArrayList<AppDb.Task> tasks=db.getAllTasks();
        for(final AppDb.Task t:tasks) {
            String details=t.reminder
                ? String.format(Locale.US,"%02d:%02d",t.reminderHour,t.reminderMinute)+"  ·  "+reminderFrequencyLabel(t)
                : "כבוי";
            button(t.title+"\n"+details,()->{
                if(t.reminder) {
                    new AlertDialog.Builder(this).setTitle(t.title)
                        .setItems(new String[]{"שינוי שעה ותדירות","כיבוי תזכורת"},(d,w)->{
                            if(w==0) pickReminderTime(t);
                            else {db.disableReminder(t.id);cancelReminder(t.id);showReminders();}
                        }).setNegativeButton("סגירה",null).show();
                } else pickReminderTime(t);
            });
        }
        smallNote("התזכורת חוזרת אוטומטית גם אחרי הפעלה מחדש. במועד התזכורת המשימה תופיע גם בדוח היומי.");
        footer("בית",()->showHome(),"רענון",()->showReminders());
        focusFirst();
    }

    private void pickReminderTime(final AppDb.Task task) {
        TimePickerDialog picker=new TimePickerDialog(this,(view,hour,minute)->chooseReminderFrequency(task,hour,minute),
            task.reminderHour,task.reminderMinute,true);
        picker.setTitle("שעת התזכורת");
        picker.setOnCancelListener(dialog->{activeTaskReminderDomain=-1;});
        picker.show();
    }

    private void chooseReminderFrequency(final AppDb.Task task,final int hour,final int minute) {
        final String[] labels={"לפי תדירות המשימה","כל יום","פעם בשבוע","פעם בחודש","כל יומיים","כל 3 ימים","כל 7 ימים","כל 14 ימים"};
        final String[] codes={"TASK","DAILY","WEEKLY","MONTHLY","INTERVAL","INTERVAL","INTERVAL","INTERVAL"};
        final int[] intervals={1,1,7,30,2,3,7,14};
        final int[] selected={frequencyIndex(task)};
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("כל כמה זמן להזכיר?")
            .setSingleChoiceItems(labels,selected[0],(d,which)->selected[0]=which)
            .setPositiveButton("שמירה",(d,which)->{
                int choice=selected[0];
                db.setReminder(task.id,true,hour,minute,codes[choice],intervals[choice]);
                AppDb.Task updated=db.getTask(task.id);
                scheduleReminder(updated.id,updated.title,updated.reminderHour,updated.reminderMinute);
                if(activeTaskReminderDomain>=0) {
                    int domain=activeTaskReminderDomain;
                    activeTaskReminderDomain=-1;
                    showDomainTasks(domain);
                } else if(reminderReturnCategoryId>=0) showCategoryReminders(reminderReturnCategoryId,reminderReturnDomain);
                else showReminders();
            }).setNegativeButton("ביטול",(d,which)->{activeTaskReminderDomain=-1;}).create();
        dialog.setOnCancelListener(d->{activeTaskReminderDomain=-1;});
        dialog.show();
    }

    private int frequencyIndex(AppDb.Task task) {
        if(task.reminderFrequency==null || "TASK".equals(task.reminderFrequency))return 0;
        if("DAILY".equals(task.reminderFrequency))return 1;
        if("WEEKLY".equals(task.reminderFrequency))return 2;
        if("MONTHLY".equals(task.reminderFrequency))return 3;
        if(task.reminderInterval==2)return 4;
        if(task.reminderInterval==3)return 5;
        if(task.reminderInterval==7)return 6;
        if(task.reminderInterval==14)return 7;
        return 0;
    }

    private String reminderFrequencyLabel(AppDb.Task task) {
        if(task.reminderFrequency==null || "TASK".equals(task.reminderFrequency))
            return "לפי המשימה · "+frequencyLabel(task);
        if("DAILY".equals(task.reminderFrequency))return "כל יום";
        if("WEEKLY".equals(task.reminderFrequency))return "פעם בשבוע";
        if("MONTHLY".equals(task.reminderFrequency))return "פעם בחודש";
        return "כל "+task.reminderInterval+" ימים";
    }

    private void scheduleSavedReminders() {
        for(AppDb.Task t:db.getReminderTasks())
            ReminderReceiver.schedule(this,t.id,t.title,t.reminderHour,t.reminderMinute);
    }

    private void scheduleReminder(long taskId,String title,int hour,int minute) {
        ReminderReceiver.schedule(this,taskId,title,hour,minute);
    }

    private void cancelReminder(long taskId) {
        try {
            Intent intent=new Intent(this,ReminderReceiver.class);
            android.app.PendingIntent pi=android.app.PendingIntent.getBroadcast(this,(int)(10000+taskId),intent,android.app.PendingIntent.FLAG_UPDATE_CURRENT);
            ((android.app.AlarmManager)getSystemService(Context.ALARM_SERVICE)).cancel(pi); pi.cancel();
        } catch(Exception e) { }
    }

    private void showDailySummary() {
        screen="dailySummary";
        String today=AppDb.day(); int[] s=db.summary(today); int[] domains=domainProgress(today);
        int overall=(domains[0]+domains[1]+domains[2]+domains[3])/4;
        AppDb.Profile profile=db.getProfile(); double[] food=db.foodTotals(today);
        double workout=db.workoutCalories(today);
        begin("סיכום היום",hebrewDate(Calendar.getInstance()));
        addCircularProgress(overall);
        TextView totals=text(s[0]+" מתוך "+s[1]+" משימות הושלמו",16,true);
        totals.setGravity(Gravity.CENTER); totals.setTextColor(blue);
        body.addView(totals,new LinearLayout.LayoutParams(-1,dp(30)));
        label("התחומים שלך"); addDomainProgressRings(domains);
        label("תזונה");
        if(profile!=null) {
            addNutritionCards(food,calorieTarget(profile),proteinTarget(profile));
            addMacroSummaryRow(food[2],fatTarget(profile),food[3],carbTarget(profile));
        }
        smallNote("אימון היום: "+Math.round(workout)+" קלוריות משוערות.");
        button("פתיחת הדוח היומי",()->showToday(today,false));
        footer("בית",()->showHome(),"חזרה",()->showHome()); focusFirst();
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

    private String[] workoutDayNames() {
        return new String[]{"יום ראשון","יום שני","יום שלישי","יום רביעי","יום חמישי","יום שישי","שבת"};
    }

    private String workoutDaysSummary() {
        String saved=db.setting("workout_days","1,3,5");
        String[] shortNames={"א׳","ב׳","ג׳","ד׳","ה׳","ו׳","ש׳"};
        StringBuilder out=new StringBuilder();
        for(int i=0;i<7;i++) if(saved.contains(String.valueOf(i+1))) {
            if(out.length()>0) out.append(", ");
            out.append(shortNames[i]);
        }
        return out.length()==0?"לא נבחרו ימים":out.toString();
    }

    private void workoutGoalDialog() {
        LinearLayout content=new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(8),dp(3),dp(8),dp(3));
        TextView caption=text("כמה אימונים תרצה לבצע בכל שבוע?",13,true);
        content.addView(caption,new LinearLayout.LayoutParams(-1,dp(30)));
        final EditText count=new EditText(this);
        count.setSingleLine(true);
        count.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        count.setText(db.setting("workout_weekly_goal","3"));
        count.setHint("מספר אימונים בשבוע");
        content.addView(count,new LinearLayout.LayoutParams(-1,dp(42)));
        final CheckBox[] days=new CheckBox[7];
        String[] names=workoutDayNames();
        String saved=db.setting("workout_days","1,3,5");
        for(int i=0;i<7;i++) {
            days[i]=new CheckBox(this);
            days[i].setText(names[i]);
            days[i].setTextColor(mainText());
            days[i].setMinHeight(dp(32));
            days[i].setChecked(saved.contains(String.valueOf(i+1)));
            content.addView(days[i],new LinearLayout.LayoutParams(-1,dp(32)));
        }
        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(content);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("יעד אימונים שבועי")
            .setView(scroll).setPositiveButton("שמירה",null).setNegativeButton("ביטול",null).create();
        dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            int target=parseInt(count.getText().toString(),0);
            StringBuilder selected=new StringBuilder();
            int selectedCount=0;
            for(int i=0;i<7;i++) if(days[i].isChecked()) {
                if(selected.length()>0) selected.append(",");
                selected.append(i+1);
                selectedCount++;
            }
            if(target<1 || target>7 || selectedCount<target) {
                toast("בחר יעד של 1–7 אימונים וסמן לפחות אותו מספר ימים.");
                return;
            }
            db.setSetting("workout_weekly_goal",String.valueOf(target));
            db.setSetting("workout_days",selected.toString());
            dialog.dismiss();
            showSettings();
        }));
        dialog.show();
    }

    private void showSettings() {
        screen="settings"; begin("הגדרות","התאמת האפליקציה");
        button("שם וברכה אישית: "+(db.setting("user_name","").trim().length()==0?"לא הוגדר":db.setting("user_name","")),()->editNameDialog());
        button("ערכת נושא: "+(isDark()?"כהה":"בהירה"),()->{
            db.setSetting("dark_mode",isDark()?"0":"1"); showSettings();
        });
        button("יעד השלמה: "+db.setting("goal_percent","80")+"%",()->goalDialog());
        button("יעד אימונים: "+db.setting("workout_weekly_goal","3")+" בשבוע · "+workoutDaysSummary(),()->workoutGoalDialog());
        button("פרופיל תזונה ומטרה אישית",()->showProfileWizard(false));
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
        if(body==null) return;
        if(preferredFocusTag!=null) {
            View preferred=findByTag(body,preferredFocusTag);
            preferredFocusTag=null;
            if(preferred!=null) { preferred.requestFocus(); return; }
        }
        View first=findFirstFocusable(body);
        if(first!=null) first.requestFocus();
    }

    private View findByTag(View view,String tag) {
        if(tag.equals(view.getTag())) return view;
        if(view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group=(android.view.ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++) {
                View found=findByTag(group.getChildAt(i),tag);
                if(found!=null)return found;
            }
        }
        return null;
    }

    private View findFirstFocusable(View view) {
        if(view!=body && view.isFocusable() && view.getVisibility()==View.VISIBLE) return view;
        if(view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group=(android.view.ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++) {
                View found=findFirstFocusable(group.getChildAt(i));
                if(found!=null)return found;
            }
        }
        return null;
    }

    private void collectVerticalFocusables(View view,ArrayList<View> out) {
        if(view!=body && view.isFocusable() && view.isClickable() && view.getVisibility()==View.VISIBLE) {
            out.add(view);
            return;
        }
        if(view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group=(android.view.ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++) collectVerticalFocusables(group.getChildAt(i),out);
        }
    }

    private void moveFocus(int direction) {
        View current=getCurrentFocus();
        if(current==null) { focusFirst(); return; }
        if("domainTasks".equals(screen) && pageScroll!=null) {
            ArrayList<View> items=new ArrayList<View>();
            collectVerticalFocusables(body,items);
            int[] currentPos=new int[2]; current.getLocationInWindow(currentPos);
            View candidate=null; int best=Integer.MAX_VALUE;
            int sign=direction==View.FOCUS_DOWN?1:-1;
            for(View item:items) {
                if(item==current) continue;
                int[] pos=new int[2]; item.getLocationInWindow(pos);
                int delta=(pos[1]-currentPos[1])*sign;
                if(delta>0 && delta<best) {best=delta;candidate=item;}
            }
            if(candidate!=null) candidate.requestFocus();
            else pageScroll.scrollTo(0,Math.max(0,pageScroll.getScrollY()+sign*dp(84)));
            return;
        }
        View next=current.focusSearch(direction);
        if(next!=null && next.isFocusable()) next.requestFocus();
    }

    private void showNutritionMenu() {
        final String[] options={"הוספת מאכל","ארוחות שמורות","מעקב שתייה","הוספת מאכל אישי למאגר","עדכון פרופיל ויעדים"};
        new AlertDialog.Builder(this).setTitle("תפריט תזונה")
            .setItems(options,(dialog,which)->{
                if(which==0) showFoodPicker();
                else if(which==1) showSavedMeals();
                else if(which==2) showWaterTracker();
                else if(which==3) addCustomFoodDialog();
                else if(which==4) showProfileWizard(false);
            }).setNegativeButton("סגירה",null).show();
    }

    private void showQuickMenu() {
        final String[] options={"ארוחות שמורות","מעקב שתייה","סטטיסטיקות ויעדים","הגדרות וגיבוי"};
        new AlertDialog.Builder(this).setTitle("תפריט")
            .setItems(options,(dialog,which)->{
                if(which==0) showSavedMeals();
                else if(which==1) showWaterTracker();
                else if(which==2) showStats();
                else if(which==3) showSettings();
            }).setNegativeButton("סגירה",null).show();
    }

    private void toast(String value) { Toast.makeText(this,value,Toast.LENGTH_LONG).show(); }

    @Override public void onBackPressed() {
        if("dailyTip".equals(screen)) return;
        if(mandatoryProfile){toast("יש להשלים את הפרופיל כדי להמשיך.");return;}
        if("category".equals(screen)){showCategories();return;}
        if("domainTasks".equals(screen)){showHome();return;}
        if("fitnessHome".equals(screen)||"nutritionHome".equals(screen)){showHome();return;}
        if("categoryReminders".equals(screen)){showDomainTasks(reminderReturnDomain<0?0:reminderReturnDomain);return;}
        if("historyDetail".equals(screen)){showHistory();return;}
        if("foodPicker".equals(screen)){if(foodPickerForMeal)showMealBuilder();else showHealthHome();return;}
        if("mealBuilder".equals(screen)){savedMealDraft=new ArrayList<AppDb.SavedMealItem>();savedMealDraftName="";showSavedMeals();return;}
        if("savedMeals".equals(screen)||"waterTracker".equals(screen)){showHealthHome();return;}
        if("workoutHistory".equals(screen)){showFitnessHome();return;}
        if("healthHome".equals(screen)||"profile".equals(screen)){showHome();return;}
        if("workoutEditor".equals(screen)){workoutDraft.clear();showFitnessHome();return;}
        if("exercisePicker".equals(screen)){showWorkoutEditor();return;}
        if("exerciseProgressPicker".equals(screen)){showWorkoutHistory();return;}
        if("exerciseChart".equals(screen)){showExerciseProgressPicker();return;}
        if("today".equals(screen)||"dailySummary".equals(screen)||"categories".equals(screen)||"reminders".equals(screen)||"history".equals(screen)||"stats".equals(screen)||"settings".equals(screen)){showHome();return;}
        if("nameSetup".equals(screen)){toast("אפשר להזין שם או לבחור דילוג");return;}
        super.onBackPressed();
    }

    @Override public boolean onKeyDown(int keyCode,KeyEvent event) {
        if(keyCode==KeyEvent.KEYCODE_MENU || keyCode==KeyEvent.KEYCODE_SOFT_LEFT) {
            if(mandatoryProfile){toast("יש להשלים את הפרופיל.");return true;}
            if("foodPicker".equals(screen)) return true;
            if("mealBuilder".equals(screen)) showFoodPicker(true);
            else showFoodPicker();
            return true;
        }
        if(keyCode==KeyEvent.KEYCODE_BACK) {
            View current=getCurrentFocus();
            if(current instanceof EditText) return super.onKeyDown(keyCode,event);
            onBackPressed();
            return true;
        }
        if(keyCode==KeyEvent.KEYCODE_SOFT_RIGHT) { onBackPressed(); return true; }
        View focused=getCurrentFocus();
        if(focused instanceof EditText) return super.onKeyDown(keyCode,event);
        if(keyCode==KeyEvent.KEYCODE_2) { moveFocus(View.FOCUS_UP); return true; }
        if(keyCode==KeyEvent.KEYCODE_8) { moveFocus(View.FOCUS_DOWN); return true; }
        if(keyCode==KeyEvent.KEYCODE_5 || keyCode==KeyEvent.KEYCODE_DPAD_CENTER || keyCode==KeyEvent.KEYCODE_ENTER) {
            if(focused!=null && focused.isClickable()) focused.performClick();
            return true;
        }
        return super.onKeyDown(keyCode,event);
    }
}
