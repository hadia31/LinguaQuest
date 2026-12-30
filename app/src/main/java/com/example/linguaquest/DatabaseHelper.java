package com.example.linguaquest;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "LinguaQuest.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (email TEXT PRIMARY KEY, password TEXT)");
        db.execSQL("INSERT INTO users VALUES ('student@ist.edu.pk', '123456')");

        db.execSQL("CREATE TABLE questions (id INTEGER PRIMARY KEY AUTOINCREMENT, word TEXT, opt1 TEXT, opt2 TEXT, opt3 TEXT, opt4 TEXT, correctIndex INTEGER, meaning TEXT, example TEXT, tip TEXT)");

        insertQ(db, "Ephemeral", "Permanent", "Lasting a very short time", "Loud", "Wealthy", 1, "Short-lived or temporary.", "Fashions are ephemeral.", "Think of a fleeting moment.");
        insertQ(db, "Ubiquitous", "Found everywhere", "Rare", "Hidden", "Ancient", 0, "Present, appearing, or found everywhere.", "Smartphones are ubiquitous today.", "Ubi = Everywhere.");
        insertQ(db, "Pragmatic", "Dreamy", "Angry", "Practical and realistic", "Lazy", 2, "Dealing with things sensibly and realistically.", "She took a pragmatic approach.", "Pragmatic = Practical.");
        insertQ(db, "Benevolent", "Cruel", "Kind and generous", "Fearful", "Silent", 1, "Well meaning and kindly.", "A benevolent donor funded the lab.", "Bene = Good (like benefit).");
        insertQ(db, "Candid", "Secretive", "Rude", "Confused", "Truthful and straightforward", 3, "Truthful and straightforward; frank.", "He gave a candid interview.", "Candid camera captures honest moments.");
        insertQ(db, "Diligent", "Hardworking and careful", "Careless", "Slow", "Arrogant", 0, "Having or showing care in one's work.", "Diligent students revise daily.", "Diligent = Dedicated.");
        insertQ(db, "Eloquent", "Speechless", "Fluent and persuasive", "Boring", "Quiet", 1, "Fluent or persuasive in speaking.", "She gave an eloquent speech.", "Eloquent = Elegant speaker.");
        insertQ(db, "Frugal", "Wasteful", "Rich", "Economical with money", "Greedy", 2, "Sparing or economical with money.", "He lived a frugal life.", "Frugal = Fuel-saving.");
        insertQ(db, "Gregarious", "Shy", "Sociable and outgoing", "Serious", "Sad", 1, "Fond of company; sociable.", "He is a gregarious host.", "Gregarious = Loves groups.");
        insertQ(db, "Haphazard", "Organized", "Fast", "Dangerous", "Lacking any obvious order", 3, "Lacking any principle of organization.", "Books were piled in a haphazard way.", "Haphazard = Messy.");
        insertQ(db, "Inevitable", "Certain to happen", "Avoidable", "Doubtful", "Rare", 0, "Certain to happen; unavoidable.", "Change is inevitable.", "Cannot exit or avoid.");
        insertQ(db, "Jubilant", "Miserable", "Feeling great happiness", "Tired", "Nervous", 1, "Feeling great happiness and triumph.", "The team was jubilant after winning.", "Jubilant = Jubilee celebration.");
        insertQ(db, "Lethargic", "Energetic", "Happy", "Sluggish and lacking energy", "Quick", 2, "Sluggish and apathetic.", "Hot weather makes me lethargic.", "Lethargic = Lazy energy.");
        insertQ(db, "Meticulous", "Sloppy", "Showing great attention to detail", "Rushed", "Forgetful", 1, "Very careful and precise.", "He kept meticulous records.", "Measured precisely.");
        insertQ(db, "Nostalgia", "Hatred", "Fear", "Excitement", "Sentimental longing for the past", 3, "Sentimental longing for the past.", "Old songs bring nostalgia.", "Notes from the past.");
        insertQ(db, "Obsolete", "No longer produced or used", "Modern", "Expensive", "Useful", 0, "Out of date.", "Floppy disks are obsolete.", "Out of service.");
        insertQ(db, "Pensive", "Thoughtless", "Engaged in deep thought", "Laughing", "Loud", 1, "Reflecting deep or serious thought.", "She looked pensive by the window.", "Paused in thought.");
        insertQ(db, "Resilient", "Fragile", "Weak", "Able to recover quickly", "Stubborn", 2, "Able to recover quickly from difficulty.", "Children are very resilient.", "Rebounds back.");
        insertQ(db, "Scrutinize", "Ignore", "Examine closely and thoroughly", "Guess", "Hide", 1, "Inspect closely and thoroughly.", "Inspectors scrutinize every detail.", "Scan closely.");
        insertQ(db, "Tentative", "Certain", "Bold", "Final", "Not certain or fixed; provisional", 3, "Not certain or fixed.", "We made tentative plans.", "Testing the waters.");
    }

    private void insertQ(SQLiteDatabase db, String w, String o1, String o2, String o3, String o4, int idx, String m, String ex, String tip) {
        ContentValues cv = new ContentValues();
        cv.put("word", w); cv.put("opt1", o1); cv.put("opt2", o2); cv.put("opt3", o3); cv.put("opt4", o4);
        cv.put("correctIndex", idx); cv.put("meaning", m); cv.put("example", ex); cv.put("tip", tip);
        db.insert("questions", null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS questions");
        onCreate(db);
    }

    public boolean loginOrRegisterUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery("SELECT password FROM users WHERE email=?", new String[]{email});
        if (c.moveToFirst()) {
            String savedPass = c.getString(0);
            c.close();
            return savedPass.equals(password);
        } else {
            c.close();
            ContentValues cv = new ContentValues();
            cv.put("email", email);
            cv.put("password", password);
            db.insert("users", null, cv);
            return true;
        }
    }

    public boolean resetPassword(String email, String newPass) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("password", newPass);
        return db.update("users", cv, "email=?", new String[]{email}) > 0;
    }

    public List<Question> getRandom10Questions() {
        List<Question> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM questions", null);
        while (c.moveToNext()) {
            List<String> opts = new ArrayList<>();
            opts.add(c.getString(2)); opts.add(c.getString(3)); opts.add(c.getString(4)); opts.add(c.getString(5));
            list.add(new Question(c.getString(1), opts, c.getInt(6), c.getString(7), c.getString(8), c.getString(9)));
        }
        c.close();
        Collections.shuffle(list);
        return list.subList(0, Math.min(10, list.size()));
    }
}
