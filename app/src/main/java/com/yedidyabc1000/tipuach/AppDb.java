package com.yedidyabc1000.tipuach;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AppDb extends SQLiteOpenHelper {
    private static final String DB_NAME = "tipuach.db";
    private static final int DB_VERSION = 3;

    public static class Category {
        public long id;
        public String name;
        public int sort;
        public boolean custom;
    }

    public static class Task {
        public long id;
        public long categoryId;
        public String title;
        public String frequency;
        public int intervalDays;
        public boolean enabled;
        public boolean reminder;
        public int reminderHour;
        public int reminderMinute;
        public String reminderFrequency;
        public int reminderInterval;
        public String reminderStart;
    }

    public AppDb(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE categories (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, sort_order INTEGER DEFAULT 0, custom INTEGER DEFAULT 0)");
        db.execSQL("CREATE TABLE tasks (_id INTEGER PRIMARY KEY AUTOINCREMENT, category_id INTEGER NOT NULL, title TEXT NOT NULL, frequency TEXT DEFAULT 'DAILY', interval_days INTEGER DEFAULT 1, enabled INTEGER DEFAULT 1, reminder INTEGER DEFAULT 0, reminder_hour INTEGER DEFAULT 8, reminder_minute INTEGER DEFAULT 0, reminder_frequency TEXT DEFAULT 'TASK', reminder_interval INTEGER DEFAULT 1, reminder_start TEXT, created_on TEXT NOT NULL)");
        db.execSQL("CREATE TABLE logs (task_id INTEGER NOT NULL, day TEXT NOT NULL, status INTEGER NOT NULL DEFAULT 0, updated_at INTEGER, PRIMARY KEY(task_id, day))");
        db.execSQL("CREATE TABLE settings (key TEXT PRIMARY KEY, value TEXT)");
        seed(db);
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            ContentValues category = new ContentValues();
            category.put("name", "ספורט"); category.put("sort_order", 8); category.put("custom", 0);
            long id = db.insert("categories", null, category);
            if (id > 0) addSeed(db, id, "אימון / פעילות גופנית", "INTERVAL", 2, day());
            if (id > 0) addSeed(db, id, "מתיחות", "DAILY", 1, day());
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE tasks ADD COLUMN reminder_frequency TEXT DEFAULT 'TASK'");
            db.execSQL("ALTER TABLE tasks ADD COLUMN reminder_interval INTEGER DEFAULT 1");
            db.execSQL("ALTER TABLE tasks ADD COLUMN reminder_start TEXT");
        }
    }

    private void seed(SQLiteDatabase db) {
        String today = day();
        String[] cats = {"היגיינת הפה","פנים ועור","שיער וזקן","היגיינה אישית","תחזוקה תקופתית","קריאה","לימוד אנגלית","לימוד והתפתחות","ספורט"};
        long[] ids = new long[cats.length];
        for (int i=0;i<cats.length;i++) {
            ContentValues v=new ContentValues(); v.put("name",cats[i]); v.put("sort_order",i); v.put("custom",0);
            ids[i]=db.insert("categories",null,v);
        }
        addSeed(db,ids[0],"צחצוח שיניים בבוקר","DAILY",1,today);
        addSeed(db,ids[0],"צחצוח שיניים בערב","DAILY",1,today);
        addSeed(db,ids[0],"שימוש בחוט דנטלי","DAILY",1,today);
        addSeed(db,ids[0],"שימוש במי פה","DAILY",1,today);
        addSeed(db,ids[0],"ניקוי הלשון","DAILY",1,today);
        addSeed(db,ids[1],"שטיפת פנים בבוקר","DAILY",1,today);
        addSeed(db,ids[1],"שטיפת פנים בערב","DAILY",1,today);
        addSeed(db,ids[1],"מריחת קרם לחות","DAILY",1,today);
        addSeed(db,ids[1],"קרם הגנה במהלך היום","DAILY",1,today);
        addSeed(db,ids[1],"טיפוח השפתיים","DAILY",1,today);
        addSeed(db,ids[2],"סידור וסירוק השיער","DAILY",1,today);
        addSeed(db,ids[2],"חפיפת שיער","INTERVAL",2,today);
        addSeed(db,ids[2],"גילוח / סידור הזקן","INTERVAL",3,today);
        addSeed(db,ids[2],"בדיקת צורך בתספורת","INTERVAL",28,today);
        addSeed(db,ids[3],"מקלחת","DAILY",1,today);
        addSeed(db,ids[3],"שימוש בדאודורנט","DAILY",1,today);
        addSeed(db,ids[3],"החלפת בגדים","DAILY",1,today);
        addSeed(db,ids[3],"החלפת גרביים","DAILY",1,today);
        addSeed(db,ids[3],"החלפת בגדים תחתונים","DAILY",1,today);
        addSeed(db,ids[3],"ניקוי חיצוני ועדין של האוזניים","INTERVAL",7,today);
        addSeed(db,ids[3],"ניקוי וייבוש כפות הרגליים","DAILY",1,today);
        addSeed(db,ids[4],"גזיזת ציפורניים בידיים","INTERVAL",10,today);
        addSeed(db,ids[4],"גזיזת ציפורניים ברגליים","INTERVAL",21,today);
        addSeed(db,ids[4],"החלפת מגבת","INTERVAL",3,today);
        addSeed(db,ids[4],"ניקוי כלי טיפוח","WEEKLY",7,today);
        addSeed(db,ids[5],"קריאה במשך 15 דקות","DAILY",1,today);
        addSeed(db,ids[5],"קריאה בספר","DAILY",1,today);
        addSeed(db,ids[6],"לימוד 5 מילים באנגלית","DAILY",1,today);
        addSeed(db,ids[6],"תרגול קריאה באנגלית","DAILY",1,today);
        addSeed(db,ids[6],"חזרה על מילים קודמות","DAILY",1,today);
        addSeed(db,ids[7],"לימוד יומי","DAILY",1,today);
        addSeed(db,ids[7],"חזרה על חומר שנלמד","DAILY",1,today);
        addSeed(db,ids[8],"אימון / פעילות גופנית","INTERVAL",2,today);
        addSeed(db,ids[8],"מתיחות","DAILY",1,today);
        putSetting(db,"goal_percent","80");
        putSetting(db,"goal_days","30");
        putSetting(db,"dark_mode","0");
    }

    private void addSeed(SQLiteDatabase db,long cat,String title,String frequency,int interval,String date) {
        ContentValues v=new ContentValues(); v.put("category_id",cat); v.put("title",title);
        v.put("frequency",frequency); v.put("interval_days",interval); v.put("enabled",1); v.put("created_on",date);
        db.insert("tasks",null,v);
    }

    private void putSetting(SQLiteDatabase db,String key,String value) {
        ContentValues v=new ContentValues(); v.put("key",key); v.put("value",value);
        db.insertWithOnConflict("settings",null,v,SQLiteDatabase.CONFLICT_REPLACE);
    }

    public static String day() { return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()); }
    public static String day(Calendar c) { return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(c.getTime()); }

    public ArrayList<Category> getCategories() {
        ArrayList<Category> out=new ArrayList<Category>();
        Cursor c=getReadableDatabase().query("categories",null,null,null,null,null,"sort_order,_id");
        try { while(c.moveToNext()) { Category x=new Category(); x.id=c.getLong(c.getColumnIndex("_id")); x.name=c.getString(c.getColumnIndex("name")); x.sort=c.getInt(c.getColumnIndex("sort_order")); x.custom=c.getInt(c.getColumnIndex("custom"))==1; out.add(x); } }
        finally { c.close(); } return out;
    }

    public ArrayList<Task> getTasks(long categoryId) {
        ArrayList<Task> out=new ArrayList<Task>();
        Cursor c=getReadableDatabase().query("tasks",null,"category_id=? AND enabled=1",new String[]{String.valueOf(categoryId)},null,null,"_id");
        try { while(c.moveToNext()) out.add(readTask(c)); } finally { c.close(); } return out;
    }

    public ArrayList<Task> getAllTasks() {
        ArrayList<Task> out=new ArrayList<Task>();
        Cursor c=getReadableDatabase().query("tasks",null,"enabled=1",null,null,null,"category_id,_id");
        try { while(c.moveToNext()) out.add(readTask(c)); } finally { c.close(); } return out;
    }

    public ArrayList<Task> getReminderTasks() {
        ArrayList<Task> out=new ArrayList<Task>();
        Cursor c=getReadableDatabase().query("tasks",null,"enabled=1 AND reminder=1",null,null,null,"reminder_hour,reminder_minute");
        try { while(c.moveToNext()) out.add(readTask(c)); } finally { c.close(); } return out;
    }

    public Task getTask(long id) {
        Cursor c=getReadableDatabase().query("tasks",null,"_id=?",new String[]{String.valueOf(id)},null,null,null);
        try { return c.moveToFirst()?readTask(c):null; } finally { c.close(); }
    }

    private Task readTask(Cursor c) {
        Task t=new Task(); t.id=c.getLong(c.getColumnIndex("_id")); t.categoryId=c.getLong(c.getColumnIndex("category_id"));
        t.title=c.getString(c.getColumnIndex("title")); t.frequency=c.getString(c.getColumnIndex("frequency"));
        t.intervalDays=c.getInt(c.getColumnIndex("interval_days")); t.enabled=c.getInt(c.getColumnIndex("enabled"))==1;
        t.reminder=c.getInt(c.getColumnIndex("reminder"))==1; t.reminderHour=c.getInt(c.getColumnIndex("reminder_hour"));
        t.reminderMinute=c.getInt(c.getColumnIndex("reminder_minute"));
        t.reminderFrequency=c.getString(c.getColumnIndex("reminder_frequency"));
        t.reminderInterval=c.getInt(c.getColumnIndex("reminder_interval"));
        t.reminderStart=c.getString(c.getColumnIndex("reminder_start"));
        return t;
    }

    public String categoryName(long id) {
        Cursor c=getReadableDatabase().query("categories",new String[]{"name"},"_id=?",new String[]{String.valueOf(id)},null,null,null);
        try { return c.moveToFirst()?c.getString(0):"כללי"; } finally { c.close(); }
    }

    public long addCategory(String name) {
        ContentValues v=new ContentValues(); v.put("name",name); v.put("sort_order",getCategories().size()); v.put("custom",1);
        return getWritableDatabase().insert("categories",null,v);
    }

    public long addTask(long cat,String title,String frequency,int interval) {
        ContentValues v=new ContentValues(); v.put("category_id",cat); v.put("title",title); v.put("frequency",frequency);
        v.put("interval_days",Math.max(1,interval)); v.put("enabled",1); v.put("created_on",day());
        return getWritableDatabase().insert("tasks",null,v);
    }

    public void deleteTask(long id) {
        SQLiteDatabase db=getWritableDatabase(); db.delete("tasks","_id=?",new String[]{String.valueOf(id)});
        db.delete("logs","task_id=?",new String[]{String.valueOf(id)});
    }

    public int status(long task,String date) {
        Cursor c=getReadableDatabase().query("logs",new String[]{"status"},"task_id=? AND day=?",new String[]{String.valueOf(task),date},null,null,null);
        try { return c.moveToFirst()?c.getInt(0):0; } finally { c.close(); }
    }

    public void setStatus(long task,String date,int status) {
        ContentValues v=new ContentValues(); v.put("task_id",task); v.put("day",date); v.put("status",status); v.put("updated_at",System.currentTimeMillis());
        getWritableDatabase().insertWithOnConflict("logs",null,v,SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void setReminder(long task,boolean enabled,int hour,int minute,String frequency,int interval) {
        ContentValues v=new ContentValues();
        v.put("reminder",enabled?1:0); v.put("reminder_hour",hour); v.put("reminder_minute",minute);
        if (frequency != null) {
            v.put("reminder_frequency",frequency);
            v.put("reminder_interval",Math.max(1,interval));
            v.put("reminder_start",day());
        }
        getWritableDatabase().update("tasks",v,"_id=?",new String[]{String.valueOf(task)});
    }

    public void disableReminder(long task) {
        ContentValues v=new ContentValues(); v.put("reminder",0);
        getWritableDatabase().update("tasks",v,"_id=?",new String[]{String.valueOf(task)});
    }

    public String setting(String key,String fallback) {
        Cursor c=getReadableDatabase().query("settings",new String[]{"value"},"key=?",new String[]{key},null,null,null);
        try { return c.moveToFirst()?c.getString(0):fallback; } finally { c.close(); }
    }

    public void setSetting(String key,String value) {
        ContentValues v=new ContentValues(); v.put("key",key); v.put("value",value);
        getWritableDatabase().insertWithOnConflict("settings",null,v,SQLiteDatabase.CONFLICT_REPLACE);
    }

    public int[] summary(String date) {
        int total=0,done=0,na=0; ArrayList<Task> tasks=getAllTasks();
        for(Task t:tasks) if(isDue(t,date)) { total++; int s=status(t.id,date); if(s==1)done++; if(s==2)na++; }
        return new int[]{done,total,na};
    }

    public boolean isDue(Task t,String date) {
        return isTaskScheduleDue(t,date) ||
            (t.reminder && t.reminderFrequency!=null && !"TASK".equals(t.reminderFrequency) && isReminderDue(t,date));
    }

    private boolean isTaskScheduleDue(Task t,String date) {
        if("DAILY".equals(t.frequency)) return true;
        try {
            SimpleDateFormat format=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
            Calendar target=Calendar.getInstance(); target.setTime(format.parse(date));
            Calendar created=Calendar.getInstance(); created.setTime(format.parse(getCreatedOn(t.id)));
            if(target.before(created)) return false;
            if("WEEKLY".equals(t.frequency)) return target.get(Calendar.DAY_OF_WEEK)==created.get(Calendar.DAY_OF_WEEK);
            if("MONTHLY".equals(t.frequency)) return target.get(Calendar.DAY_OF_MONTH)==Math.min(created.get(Calendar.DAY_OF_MONTH),target.getActualMaximum(Calendar.DAY_OF_MONTH));
            long days=(target.getTimeInMillis()-created.getTimeInMillis())/86400000L;
            return days%Math.max(1,t.intervalDays)==0;
        } catch(Exception e) { return true; }
    }

    public boolean isReminderDue(Task t,String date) {
        if(t.reminderFrequency==null || "TASK".equals(t.reminderFrequency)) return isTaskScheduleDue(t,date);
        try {
            SimpleDateFormat format=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
            String startValue=t.reminderStart==null?getCreatedOn(t.id):t.reminderStart;
            Calendar target=Calendar.getInstance(); target.setTime(format.parse(date));
            Calendar start=Calendar.getInstance(); start.setTime(format.parse(startValue));
            if(target.before(start)) return false;
            if("DAILY".equals(t.reminderFrequency)) return true;
            if("WEEKLY".equals(t.reminderFrequency)) return target.get(Calendar.DAY_OF_WEEK)==start.get(Calendar.DAY_OF_WEEK);
            if("MONTHLY".equals(t.reminderFrequency)) return target.get(Calendar.DAY_OF_MONTH)==Math.min(start.get(Calendar.DAY_OF_MONTH),target.getActualMaximum(Calendar.DAY_OF_MONTH));
            long days=(target.getTimeInMillis()-start.getTimeInMillis())/86400000L;
            return days%Math.max(1,t.reminderInterval)==0;
        } catch(Exception e) { return false; }
    }

    private String getCreatedOn(long id) {
        Cursor c=getReadableDatabase().query("tasks",new String[]{"created_on"},"_id=?",new String[]{String.valueOf(id)},null,null,null);
        try { return c.moveToFirst()?c.getString(0):day(); } finally { c.close(); }
    }

    public ArrayList<Task> dueTasks(String date) {
        ArrayList<Task> out=new ArrayList<Task>(); for(Task t:getAllTasks()) if(isDue(t,date))out.add(t); return out;
    }

    public boolean isCustomCategory(long id) {
        Cursor c=getReadableDatabase().query("categories",new String[]{"custom"},"_id=?",new String[]{String.valueOf(id)},null,null,null);
        try { return c.moveToFirst() && c.getInt(0)==1; } finally { c.close(); }
    }

    public void deleteCategory(long id) {
        SQLiteDatabase db=getWritableDatabase(); Cursor c=db.query("tasks",new String[]{"_id"},"category_id=?",new String[]{String.valueOf(id)},null,null,null);
        ArrayList<Long> ids=new ArrayList<Long>(); try { while(c.moveToNext()) ids.add(c.getLong(0)); } finally { c.close(); }
        for(Long task:ids) deleteTask(task);
        db.delete("categories","_id=? AND custom=1",new String[]{String.valueOf(id)});
    }
}
