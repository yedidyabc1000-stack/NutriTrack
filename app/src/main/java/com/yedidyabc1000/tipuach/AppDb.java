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
import java.util.Collections;
import java.util.Comparator;

public class AppDb extends SQLiteOpenHelper {
    private static final String DB_NAME = "tipuach.db";
    private static final int DB_VERSION = 9;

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
        public String windowStart;
        public String windowEnd;
    }

    public static class Profile {
        public String sex;
        public int age;
        public double heightCm;
        public double weightKg;
        public double waistCm;
        public double activityFactor;
        public String activityName;
    }

    public static class Food {
        public long id;
        public String name;
        public String category;
        public double kcal100;
        public double protein100;
        public double fat100;
        public double carbs100;
        public String servingName;
        public double servingGrams;
        public String searchAliases;
        public boolean custom;
    }

    public static class FoodLog {
        public long id;
        public String name;
        public String meal;
        public double grams;
        public double kcal;
        public double protein;
        public double fat;
        public double carbs;
        public String quantityLabel;
        public double quantityCount;
    }


    public static class SavedMeal {
        public long id;
        public String name;
        public int itemCount;
        public double kcal;
    }

    public static class SavedMealItem {
        public long id;
        public long mealId;
        public long foodId;
        public String foodName;
        public double grams;
        public double kcal;
        public double protein;
        public double fat;
        public double carbs;
        public String quantityLabel;
        public double quantityCount;
    }

    public static class WaterLog {
        public long id;
        public String day;
        public int amountMl;
        public long createdAt;
    }

    public static class Exercise {
        public long id;
        public String name;
        public String category;
        public double met;
    }

    public static class Workout {
        public long id;
        public String day;
        public int durationMinutes;
        public double met;
        public double kcal;
    }

    public static class ExercisePoint {
        public String day;
        public double maxWeight;
        public double volume;
    }

    public AppDb(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE categories (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, sort_order INTEGER DEFAULT 0, custom INTEGER DEFAULT 0)");
        db.execSQL("CREATE TABLE tasks (_id INTEGER PRIMARY KEY AUTOINCREMENT, category_id INTEGER NOT NULL, title TEXT NOT NULL, frequency TEXT DEFAULT 'DAILY', interval_days INTEGER DEFAULT 1, enabled INTEGER DEFAULT 1, reminder INTEGER DEFAULT 0, reminder_hour INTEGER DEFAULT 8, reminder_minute INTEGER DEFAULT 0, reminder_frequency TEXT DEFAULT 'TASK', reminder_interval INTEGER DEFAULT 1, reminder_start TEXT, window_start TEXT, window_end TEXT, created_on TEXT NOT NULL)");
        db.execSQL("CREATE TABLE logs (task_id INTEGER NOT NULL, day TEXT NOT NULL, status INTEGER NOT NULL DEFAULT 0, updated_at INTEGER, PRIMARY KEY(task_id, day))");
        db.execSQL("CREATE TABLE settings (key TEXT PRIMARY KEY, value TEXT)");
        seed(db);
        createHealthTables(db);
        NutritionData.seed(db);
        createNutritionExtras(db);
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
        if (oldVersion < 4) {
            createHealthTables(db);
            NutritionData.seed(db);
            WorkoutData.seed(db);
        }
        if (oldVersion < 5 && oldVersion >= 4) {
            db.execSQL("ALTER TABLE foods ADD COLUMN fat_100 REAL NOT NULL DEFAULT -1");
            db.execSQL("ALTER TABLE foods ADD COLUMN carbs_100 REAL NOT NULL DEFAULT -1");
            db.execSQL("ALTER TABLE food_logs ADD COLUMN fat REAL NOT NULL DEFAULT -1");
            db.execSQL("ALTER TABLE food_logs ADD COLUMN carbs REAL NOT NULL DEFAULT -1");
            // NutritionData.seed runs after all version-7 columns have been added.
        }
        if (oldVersion < 6) {
            db.execSQL("ALTER TABLE tasks ADD COLUMN window_start TEXT");
            db.execSQL("ALTER TABLE tasks ADD COLUMN window_end TEXT");
        }
        if (oldVersion < 7) {
            if (oldVersion >= 4) {
                db.execSQL("ALTER TABLE foods ADD COLUMN serving_name TEXT NOT NULL DEFAULT ''");
                db.execSQL("ALTER TABLE foods ADD COLUMN serving_grams REAL NOT NULL DEFAULT 0");
                db.execSQL("ALTER TABLE foods ADD COLUMN search_aliases TEXT NOT NULL DEFAULT ''");
                db.execSQL("ALTER TABLE food_logs ADD COLUMN quantity_label TEXT NOT NULL DEFAULT ''");
                db.execSQL("ALTER TABLE food_logs ADD COLUMN quantity_count REAL NOT NULL DEFAULT 0");
            }
            db.delete("tasks",null,null);
            db.delete("logs",null,null);
            db.delete("categories",null,null);
            db.delete("workout_items",null,null);
            db.delete("workouts",null,null);
            db.delete("exercises",null,null);
            NutritionData.seed(db);
            if (oldVersion < 5 && oldVersion >= 4) {
                db.execSQL("UPDATE food_logs SET fat=COALESCE((SELECT CASE WHEN f.fat_100>=0 THEN f.fat_100*food_logs.grams/100.0 ELSE -1 END FROM foods f WHERE f._id=food_logs.food_id),-1), carbs=COALESCE((SELECT CASE WHEN f.carbs_100>=0 THEN f.carbs_100*food_logs.grams/100.0 ELSE -1 END FROM foods f WHERE f._id=food_logs.food_id),-1)");
            }
        }
        if (oldVersion < 8) {
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_food_category_name ON foods(category,name)");
            NutritionData.seed(db);
        }
        if (oldVersion < 9) {
            createNutritionExtras(db);
        }
    }

    private void createNutritionExtras(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS saved_meals (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS saved_meal_items (_id INTEGER PRIMARY KEY AUTOINCREMENT, meal_id INTEGER NOT NULL, food_id INTEGER, food_name TEXT NOT NULL, grams REAL NOT NULL, kcal REAL NOT NULL, protein REAL NOT NULL, fat REAL NOT NULL DEFAULT -1, carbs REAL NOT NULL DEFAULT -1, quantity_label TEXT NOT NULL DEFAULT '', quantity_count REAL NOT NULL DEFAULT 0)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_saved_meal_items_meal ON saved_meal_items(meal_id)");
        db.execSQL("CREATE TABLE IF NOT EXISTS water_logs (_id INTEGER PRIMARY KEY AUTOINCREMENT, day TEXT NOT NULL, amount_ml INTEGER NOT NULL, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_water_logs_day ON water_logs(day)");
    }

    private void createHealthTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS profile (_id INTEGER PRIMARY KEY CHECK(_id=1), sex TEXT NOT NULL, age INTEGER NOT NULL, height_cm REAL NOT NULL, weight_kg REAL NOT NULL, waist_cm REAL DEFAULT 0, activity_factor REAL NOT NULL, activity_name TEXT NOT NULL, updated_on TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS foods (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, category TEXT NOT NULL, kcal_100 REAL NOT NULL, protein_100 REAL NOT NULL, fat_100 REAL NOT NULL DEFAULT -1, carbs_100 REAL NOT NULL DEFAULT -1, serving_name TEXT NOT NULL DEFAULT '', serving_grams REAL NOT NULL DEFAULT 0, search_aliases TEXT NOT NULL DEFAULT '', custom INTEGER DEFAULT 0)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_food_name ON foods(name)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_food_category_name ON foods(category,name)");
        db.execSQL("CREATE TABLE IF NOT EXISTS food_logs (_id INTEGER PRIMARY KEY AUTOINCREMENT, day TEXT NOT NULL, meal TEXT NOT NULL, food_id INTEGER, food_name TEXT NOT NULL, grams REAL NOT NULL, kcal REAL NOT NULL, protein REAL NOT NULL, fat REAL NOT NULL DEFAULT -1, carbs REAL NOT NULL DEFAULT -1, quantity_label TEXT NOT NULL DEFAULT '', quantity_count REAL NOT NULL DEFAULT 0, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_food_logs_day ON food_logs(day)");
        db.execSQL("CREATE TABLE IF NOT EXISTS exercises (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, category TEXT NOT NULL, met REAL NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS workouts (_id INTEGER PRIMARY KEY AUTOINCREMENT, day TEXT NOT NULL, duration_minutes INTEGER NOT NULL, met REAL NOT NULL, kcal REAL NOT NULL, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_workouts_day ON workouts(day)");
        db.execSQL("CREATE TABLE IF NOT EXISTS workout_items (_id INTEGER PRIMARY KEY AUTOINCREMENT, workout_id INTEGER NOT NULL, exercise_id INTEGER, exercise_name TEXT NOT NULL, weight_kg REAL NOT NULL, sets INTEGER NOT NULL, reps INTEGER NOT NULL, volume REAL NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_workout_items_exercise ON workout_items(exercise_id)");
    }

    public boolean hasProfile() {
        Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM profile WHERE _id=1",null);
        try { return c.moveToFirst() && c.getInt(0)>0; } finally { c.close(); }
    }

    public Profile getProfile() {
        Cursor c=getReadableDatabase().query("profile",null,"_id=1",null,null,null,null);
        try {
            if(!c.moveToFirst()) return null;
            Profile p=new Profile();
            p.sex=c.getString(c.getColumnIndex("sex"));
            p.age=c.getInt(c.getColumnIndex("age"));
            p.heightCm=c.getDouble(c.getColumnIndex("height_cm"));
            p.weightKg=c.getDouble(c.getColumnIndex("weight_kg"));
            p.waistCm=c.getDouble(c.getColumnIndex("waist_cm"));
            p.activityFactor=c.getDouble(c.getColumnIndex("activity_factor"));
            p.activityName=c.getString(c.getColumnIndex("activity_name"));
            return p;
        } finally { c.close(); }
    }

    public void saveProfile(String sex,int age,double height,double weight,double waist,double activity,String activityName) {
        ContentValues v=new ContentValues();
        v.put("_id",1); v.put("sex",sex); v.put("age",age); v.put("height_cm",height); v.put("weight_kg",weight);
        v.put("waist_cm",waist); v.put("activity_factor",activity); v.put("activity_name",activityName); v.put("updated_on",day());
        getWritableDatabase().insertWithOnConflict("profile",null,v,SQLiteDatabase.CONFLICT_REPLACE);
    }

    public long addCustomFood(String name,String category,double kcal,double protein,double fat,double carbs) {
        return addCustomFood(name,category,kcal,protein,fat,carbs,"",0);
    }

    public long addCustomFood(String name,String category,double kcal,double protein,double fat,double carbs,String servingName,double servingGrams) {
        ContentValues v=new ContentValues(); v.put("name",name); v.put("category",category);
        v.put("kcal_100",kcal); v.put("protein_100",protein); v.put("fat_100",fat); v.put("carbs_100",carbs);
        v.put("serving_name",servingName==null?"":servingName); v.put("serving_grams",Math.max(0,servingGrams)); v.put("custom",1);
        return getWritableDatabase().insert("foods",null,v);
    }

    public ArrayList<Food> getFoods(String query,String category) {
        ArrayList<Food> out=new ArrayList<Food>();
        String normalized=normalizeFoodText(query);
        ArrayList<String> args=new ArrayList<String>();
        StringBuilder selection=new StringBuilder();
        if(category!=null && !"הכל".equals(category)) {
            selection.append("category=?");
            args.add(category);
        }
        if(normalized.length()>0) {
            String[] tokens=normalized.split(" ");
            for(String token:tokens) {
                if(token.length()==0) continue;
                if(selection.length()>0) selection.append(" AND ");
                selection.append("(name LIKE ? OR search_aliases LIKE ?)");
                String pattern="%"+token+"%";
                args.add(pattern);
                args.add(pattern);
            }
        }
        SQLiteDatabase database=getReadableDatabase();
        Cursor c=database.query("foods",null,selection.length()==0?null:selection.toString(),
            args.isEmpty()?null:args.toArray(new String[args.size()]),null,null,"name COLLATE NOCASE");
        try {
            while(c.moveToNext()) out.add(readFood(c));
        } finally { c.close(); }

        // Typo tolerance is used only when normal SQL matching found no results.
        if(out.isEmpty() && normalized.length()>=4) {
            String fallbackSelection=(category==null || "הכל".equals(category))?null:"category=?";
            String[] fallbackArgs=fallbackSelection==null?null:new String[]{category};
            Cursor fallback=database.query("foods",null,fallbackSelection,fallbackArgs,null,null,"name COLLATE NOCASE");
            try {
                while(fallback.moveToNext()) {
                    Food f=readFood(fallback);
                    if(scoreFood(f,normalized)>=30) out.add(f);
                }
            } finally { fallback.close(); }
        }

        if(normalized.length()>0) Collections.sort(out,new Comparator<Food>() {
            @Override public int compare(Food a,Food b) {
                int score=Integer.compare(scoreFood(a,normalized),scoreFood(b,normalized));
                return score!=0?score:a.name.compareToIgnoreCase(b.name);
            }
        });
        return out;
    }


    private Food readFood(Cursor c) {
        Food f=new Food();
        f.id=c.getLong(c.getColumnIndex("_id"));
        f.name=c.getString(c.getColumnIndex("name"));
        f.category=c.getString(c.getColumnIndex("category"));
        f.kcal100=c.getDouble(c.getColumnIndex("kcal_100"));
        f.protein100=c.getDouble(c.getColumnIndex("protein_100"));
        f.fat100=c.getDouble(c.getColumnIndex("fat_100"));
        f.carbs100=c.getDouble(c.getColumnIndex("carbs_100"));
        int servingName=c.getColumnIndex("serving_name");
        int servingGrams=c.getColumnIndex("serving_grams");
        int aliases=c.getColumnIndex("search_aliases");
        f.servingName=servingName<0?"":c.getString(servingName);
        f.servingGrams=servingGrams<0?0:c.getDouble(servingGrams);
        f.searchAliases=aliases<0?"":c.getString(aliases);
        f.custom=c.getInt(c.getColumnIndex("custom"))==1;
        return f;
    }

    private String normalizeFoodText(String value) {
        if(value==null) return "";
        return value.toLowerCase(Locale.ROOT).replace("אחוז"," ").replace("%"," ")
            .replaceAll("[^\\p{L}\\p{N}]+"," ").trim().replaceAll("\\s+"," ");
    }


    private int scoreFood(Food food,String query) {
        String q=normalizeFoodText(query);
        String name=normalizeFoodText(food.name);
        String aliases=normalizeFoodText(food.searchAliases);
        if(q.length()==0) return 0;
        if(name.equals(q)) return 0;
        if(aliases.equals(q)) return 1;
        if(name.startsWith(q)) return 10;
        if(aliases.startsWith(q)) return 12;
        if(name.contains(q)) return 20;
        if(aliases.contains(q)) return 22;
        String source=name+" "+aliases;
        String[] wanted=q.split(" ");
        String[] available=source.split(" ");
        int matched=0;
        for(String token:wanted) {
            boolean found=false;
            for(String word:available) {
                if(word.startsWith(token) || word.contains(token)) { found=true; break; }
                if(token.length()>=4 && word.length()>=4 && editDistanceAtMostOne(token,word)) { found=true; break; }
            }
            if(found) matched++;
        }
        if(matched==wanted.length) return 30+Math.max(0,available.length-wanted.length);
        return -1;
    }

    private boolean editDistanceAtMostOne(String a,String b) {
        if(Math.abs(a.length()-b.length())>1) return false;
        int i=0,j=0,diff=0;
        while(i<a.length() && j<b.length()) {
            if(a.charAt(i)==b.charAt(j)) {i++;j++;}
            else {
                if(++diff>1) return false;
                if(a.length()>b.length()) i++;
                else if(b.length()>a.length()) j++;
                else {i++;j++;}
            }
        }
        if(i<a.length() || j<b.length()) diff++;
        return diff<=1;
    }


    public ArrayList<String> getFoodCategories() {
        ArrayList<String> out=new ArrayList<String>(); out.add("הכל");
        Cursor c=getReadableDatabase().rawQuery("SELECT DISTINCT category FROM foods ORDER BY category",null);
        try { while(c.moveToNext()) out.add(c.getString(0)); } finally { c.close(); }
        return out;
    }

    public Food getFood(long id) {
        Cursor c=getReadableDatabase().query("foods",null,"_id=?",new String[]{String.valueOf(id)},null,null,null);
        try { return c.moveToFirst()?readFood(c):null; } finally { c.close(); }
    }

    public long addFoodLog(String day,String meal,Food food,double grams) {
        return addFoodLog(day,meal,food,grams,"",0);
    }

    public long addFoodLog(String day,String meal,Food food,double grams,String quantityLabel,double quantityCount) {
        double factor=grams/100.0;
        ContentValues v=new ContentValues(); v.put("day",day); v.put("meal",meal); v.put("food_id",food.id);
        v.put("food_name",food.name); v.put("grams",grams); v.put("kcal",food.kcal100*factor);
        v.put("protein",food.protein100*factor); v.put("fat",food.fat100<0?-1:food.fat100*factor);
        v.put("carbs",food.carbs100<0?-1:food.carbs100*factor);
        v.put("quantity_label",quantityLabel==null?"":quantityLabel); v.put("quantity_count",quantityCount);
        v.put("created_at",System.currentTimeMillis());
        return getWritableDatabase().insert("food_logs",null,v);
    }


    public ArrayList<FoodLog> getFoodLogs(String day) {
        ArrayList<FoodLog> out=new ArrayList<FoodLog>();
        Cursor c=getReadableDatabase().query("food_logs",null,"day=?",new String[]{day},null,null,"created_at DESC");
        try { while(c.moveToNext()) {
            FoodLog f=new FoodLog(); f.id=c.getLong(c.getColumnIndex("_id")); f.name=c.getString(c.getColumnIndex("food_name"));
            f.meal=c.getString(c.getColumnIndex("meal")); f.grams=c.getDouble(c.getColumnIndex("grams"));
            f.kcal=c.getDouble(c.getColumnIndex("kcal")); f.protein=c.getDouble(c.getColumnIndex("protein"));
            f.fat=c.getDouble(c.getColumnIndex("fat")); f.carbs=c.getDouble(c.getColumnIndex("carbs"));
            int label=c.getColumnIndex("quantity_label"),count=c.getColumnIndex("quantity_count");
            f.quantityLabel=label<0?"":c.getString(label); f.quantityCount=count<0?0:c.getDouble(count); out.add(f);
        }} finally { c.close(); } return out;
    }

    public double[] foodTotals(String day) {
        Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(kcal),0), COALESCE(SUM(protein),0), COALESCE(SUM(CASE WHEN fat>=0 THEN fat ELSE 0 END),0), COALESCE(SUM(CASE WHEN carbs>=0 THEN carbs ELSE 0 END),0), COALESCE(SUM(CASE WHEN fat<0 OR carbs<0 THEN 1 ELSE 0 END),0) FROM food_logs WHERE day=?",new String[]{day});
        try { return c.moveToFirst()?new double[]{c.getDouble(0),c.getDouble(1),c.getDouble(2),c.getDouble(3),c.getDouble(4)}:new double[]{0,0,0,0,0}; } finally { c.close(); }
    }

    public void deleteFoodLog(long id) { getWritableDatabase().delete("food_logs","_id=?",new String[]{String.valueOf(id)}); }


    public long saveMeal(String name,ArrayList<SavedMealItem> items) {
        if(name==null || name.trim().length()==0 || items==null || items.size()==0) return -1;
        SQLiteDatabase database=getWritableDatabase();
        long mealId=-1;
        database.beginTransaction();
        try {
            ContentValues header=new ContentValues();
            header.put("name",name.trim());
            header.put("created_at",System.currentTimeMillis());
            mealId=database.insert("saved_meals",null,header);
            if(mealId<=0) return -1;
            for(SavedMealItem item:items) {
                ContentValues values=new ContentValues();
                values.put("meal_id",mealId);
                values.put("food_id",item.foodId);
                values.put("food_name",item.foodName);
                values.put("grams",item.grams);
                values.put("kcal",item.kcal);
                values.put("protein",item.protein);
                values.put("fat",item.fat);
                values.put("carbs",item.carbs);
                values.put("quantity_label",item.quantityLabel==null?"":item.quantityLabel);
                values.put("quantity_count",item.quantityCount);
                database.insert("saved_meal_items",null,values);
            }
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
        return mealId;
    }

    public ArrayList<SavedMeal> getSavedMeals() {
        ArrayList<SavedMeal> out=new ArrayList<SavedMeal>();
        Cursor c=getReadableDatabase().rawQuery(
            "SELECT m._id,m.name,COUNT(i._id),COALESCE(SUM(i.kcal),0) FROM saved_meals m LEFT JOIN saved_meal_items i ON i.meal_id=m._id GROUP BY m._id,m.name ORDER BY m.name COLLATE NOCASE",null);
        try {
            while(c.moveToNext()) {
                SavedMeal meal=new SavedMeal();
                meal.id=c.getLong(0);
                meal.name=c.getString(1);
                meal.itemCount=c.getInt(2);
                meal.kcal=c.getDouble(3);
                out.add(meal);
            }
        } finally { c.close(); }
        return out;
    }

    public ArrayList<SavedMealItem> getSavedMealItems(long mealId) {
        ArrayList<SavedMealItem> out=new ArrayList<SavedMealItem>();
        Cursor c=getReadableDatabase().query("saved_meal_items",null,"meal_id=?",
            new String[]{String.valueOf(mealId)},null,null,"_id");
        try {
            while(c.moveToNext()) {
                SavedMealItem item=new SavedMealItem();
                item.id=c.getLong(c.getColumnIndex("_id"));
                item.mealId=c.getLong(c.getColumnIndex("meal_id"));
                item.foodId=c.getLong(c.getColumnIndex("food_id"));
                item.foodName=c.getString(c.getColumnIndex("food_name"));
                item.grams=c.getDouble(c.getColumnIndex("grams"));
                item.kcal=c.getDouble(c.getColumnIndex("kcal"));
                item.protein=c.getDouble(c.getColumnIndex("protein"));
                item.fat=c.getDouble(c.getColumnIndex("fat"));
                item.carbs=c.getDouble(c.getColumnIndex("carbs"));
                item.quantityLabel=c.getString(c.getColumnIndex("quantity_label"));
                item.quantityCount=c.getDouble(c.getColumnIndex("quantity_count"));
                out.add(item);
            }
        } finally { c.close(); }
        return out;
    }

    public void deleteSavedMeal(long mealId) {
        SQLiteDatabase database=getWritableDatabase();
        database.delete("saved_meal_items","meal_id=?",new String[]{String.valueOf(mealId)});
        database.delete("saved_meals","_id=?",new String[]{String.valueOf(mealId)});
    }

    public long addWaterLog(String day,int amountMl) {
        if(day==null || amountMl<=0 || amountMl>5000) return -1;
        ContentValues values=new ContentValues();
        values.put("day",day);
        values.put("amount_ml",amountMl);
        values.put("created_at",System.currentTimeMillis());
        return getWritableDatabase().insert("water_logs",null,values);
    }

    public int waterTotal(String day) {
        Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(amount_ml),0) FROM water_logs WHERE day=?",new String[]{day});
        try { return c.moveToFirst()?c.getInt(0):0; } finally { c.close(); }
    }

    public ArrayList<WaterLog> getWaterLogs(String day) {
        ArrayList<WaterLog> out=new ArrayList<WaterLog>();
        Cursor c=getReadableDatabase().query("water_logs",null,"day=?",new String[]{day},null,null,"created_at DESC,_id DESC");
        try {
            while(c.moveToNext()) {
                WaterLog log=new WaterLog();
                log.id=c.getLong(c.getColumnIndex("_id"));
                log.day=c.getString(c.getColumnIndex("day"));
                log.amountMl=c.getInt(c.getColumnIndex("amount_ml"));
                log.createdAt=c.getLong(c.getColumnIndex("created_at"));
                out.add(log);
            }
        } finally { c.close(); }
        return out;
    }

    public boolean deleteWaterLog(long id) {
        return getWritableDatabase().delete("water_logs","_id=?",new String[]{String.valueOf(id)})>0;
    }

    public ArrayList<Exercise> getExercises(String category) {
        ArrayList<Exercise> out=new ArrayList<Exercise>();
        String selection=category==null || "הכל".equals(category)?null:"category=?";
        Cursor c=getReadableDatabase().query("exercises",null,selection,selection==null?null:new String[]{category},null,null,"category,name");
        try { while(c.moveToNext()) {
            Exercise e=new Exercise(); e.id=c.getLong(c.getColumnIndex("_id")); e.name=c.getString(c.getColumnIndex("name"));
            e.category=c.getString(c.getColumnIndex("category")); e.met=c.getDouble(c.getColumnIndex("met")); out.add(e);
        }} finally { c.close(); } return out;
    }

    public ArrayList<String> getExerciseCategories() {
        ArrayList<String> out=new ArrayList<String>(); out.add("הכל");
        Cursor c=getReadableDatabase().rawQuery("SELECT DISTINCT category FROM exercises ORDER BY category",null);
        try { while(c.moveToNext()) out.add(c.getString(0)); } finally { c.close(); } return out;
    }

    public long addWorkout(String day,int duration,double met,double kcal) {
        ContentValues v=new ContentValues(); v.put("day",day); v.put("duration_minutes",duration);
        v.put("met",met); v.put("kcal",kcal); v.put("created_at",System.currentTimeMillis());
        return getWritableDatabase().insert("workouts",null,v);
    }

    public void addWorkoutItem(long workoutId,Exercise exercise,double weight,int sets,int reps) {
        ContentValues v=new ContentValues(); v.put("workout_id",workoutId); v.put("exercise_id",exercise.id);
        v.put("exercise_name",exercise.name); v.put("weight_kg",weight); v.put("sets",sets); v.put("reps",reps);
        v.put("volume",weight*sets*reps); getWritableDatabase().insert("workout_items",null,v);
    }

    public ArrayList<Workout> getWorkouts() {
        ArrayList<Workout> out=new ArrayList<Workout>();
        Cursor c=getReadableDatabase().query("workouts",null,null,null,null,null,"day DESC,created_at DESC");
        try { while(c.moveToNext()) {
            Workout w=new Workout(); w.id=c.getLong(c.getColumnIndex("_id")); w.day=c.getString(c.getColumnIndex("day"));
            w.durationMinutes=c.getInt(c.getColumnIndex("duration_minutes")); w.met=c.getDouble(c.getColumnIndex("met"));
            w.kcal=c.getDouble(c.getColumnIndex("kcal")); out.add(w);
        }} finally { c.close(); } return out;
    }

    public ArrayList<ExercisePoint> getExerciseHistory(long exerciseId) {
        ArrayList<ExercisePoint> out=new ArrayList<ExercisePoint>();
        Cursor c=getReadableDatabase().rawQuery(
            "SELECT w.day, MAX(i.weight_kg), SUM(i.volume) FROM workouts w JOIN workout_items i ON i.workout_id=w._id WHERE i.exercise_id=? GROUP BY w._id ORDER BY w.day DESC,w.created_at DESC LIMIT 12",
            new String[]{String.valueOf(exerciseId)});
        try { while(c.moveToNext()) {
            ExercisePoint p=new ExercisePoint(); p.day=c.getString(0); p.maxWeight=c.getDouble(1); p.volume=c.getDouble(2); out.add(p);
        }} finally { c.close(); }
        java.util.Collections.reverse(out); return out;
    }

    public double workoutCalories(String day) {
        Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(kcal),0) FROM workouts WHERE day=?",new String[]{day});
        try { return c.moveToFirst()?c.getDouble(0):0; } finally { c.close(); }
    }

    private void seed(SQLiteDatabase db) {
        putSetting(db,"goal_percent","80");
        putSetting(db,"goal_days","30");
        putSetting(db,"dark_mode","0");
        putSetting(db,"fitness_goal","maintain");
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
        t.windowStart=c.getString(c.getColumnIndex("window_start"));
        t.windowEnd=c.getString(c.getColumnIndex("window_end"));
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

    public void setTaskWindow(long task,String start,String end) {
        ContentValues v=new ContentValues(); v.put("window_start",start); v.put("window_end",end);
        getWritableDatabase().update("tasks",v,"_id=?",new String[]{String.valueOf(task)});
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
