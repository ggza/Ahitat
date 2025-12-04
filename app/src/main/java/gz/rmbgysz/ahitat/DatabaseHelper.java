package gz.rmbgysz.ahitat;

/*
http://stackoverflow.com/questions/513084/ship-an-application-with-a-database
https://blog.reigndesign.com/blog/using-your-own-sqlite-database-in-android-applications/
* */

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

/**
 * Created by gz on 2017.02.09..
 * Optimized database handling.
 */

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "devotional2026a.sqlite";
    private static final String AHITATOK_TABLE_NAME = "ahitatok";
    private static final String AHITATOK_COLUMN_ID = "id";
    private static final String AHITATOK_COLUMN_DATE = "datum";
    private static final String AHITATOK_COLUMN_DE_CIM = "de_cim";
    private static final String AHITATOK_COLUMN_DE_IGE = "de_ige";
    private static final String AHITATOK_COLUMN_DE_SZOVEG = "de_szoveg";
    private static final String AHITATOK_COLUMN_DE_SZERZO = "de_szerzo";
    private static final String AHITATOK_COLUMN_DU_CIM = "du_cim";
    private static final String AHITATOK_COLUMN_DU_IGE = "du_ige";
    private static final String AHITATOK_COLUMN_DU_SZOVEG = "du_szoveg";
    private static final String AHITATOK_COLUMN_DU_SZERZO = "du_szerzo";
    private static final String AHITATOK_COLUMN_BIBLIAORA = "bibliaora";
    private static final String AHITATOK_COLUMN_IMAORA = "imaora";
    private static final String KEDVENCEK_TABLE_NAME = "kedvencek";
    private static final String KEDVENCEK_COLUMN_DATE = "datum";

    private static final String TAG = "AhitatokDatabaseHelper";
    private static final int DATABASE_VERSION = 25;

    private final Context myContext;
    private ArrayList<String> preservedFavorites = null;

    //for singleton instance
    @SuppressLint("StaticFieldLeak")
    private static volatile DatabaseHelper instance = null;

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DATABASE_VERSION);
        this.myContext = context;
    }

    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (DatabaseHelper.class) {
                if (instance == null) {
                    instance = new DatabaseHelper(context.getApplicationContext());
                    try {
                        instance.checkAndForceUpgrade();
                        instance.createDataBase();
                    } catch (IOException e) {
                        Log.e(TAG, "Error initializing database", e);
                        // Removed throw Error to prevent crash.
                    }
                }
            }
        }
        return instance;
    }

    /**
     * Checks if the database file exists and if its version is older than the current DATABASE_VERSION.
     * If so, it deletes the file to force a fresh copy from assets in createDataBase().
     * This avoids issues with onUpgrade failing to copy over an open database connection.
     */
    private void checkAndForceUpgrade() {
        File dbFile = myContext.getDatabasePath(DB_NAME);
        if (dbFile.exists()) {
            int version = -1;
            try (SQLiteDatabase db = SQLiteDatabase.openDatabase(dbFile.getPath(), null, SQLiteDatabase.OPEN_READONLY)) {
                version = db.getVersion();
                if (version < DATABASE_VERSION) {
                    try {
                        Cursor cursor = db.query(KEDVENCEK_TABLE_NAME, new String[]{KEDVENCEK_COLUMN_DATE}, null, null, null, null, null);
                        preservedFavorites = new ArrayList<>();
                        while (cursor.moveToNext()) {
                            preservedFavorites.add(cursor.getString(0));
                        }
                        cursor.close();
                    } catch (Exception e) {
                        Log.e(TAG, "Error saving favorites before upgrade", e);
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error checking database version", e);
                // If we can't open it, it might be corrupted.
            }

            if (version < DATABASE_VERSION) {
                boolean deleted = dbFile.delete();
                Log.d(TAG, "Old database version found (" + version + "). Deleted to force update: " + deleted);
            }
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Database is pre-populated, so we don't need to create tables here
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
         if (newVersion > oldVersion) {
            try {
                copyDataBase();
            } catch (IOException e) {
                Log.e(TAG, "Error copying database", e);
            }
        }
    }

    /**
     * Creates a empty database on the system and rewrites it with your own database.
     * */
    public void createDataBase() throws IOException {
        boolean dbExist = checkDataBase();

        if (dbExist) {
            // do nothing - database already exist
            Log.d(TAG, "Database already exists.");
        } else {
            // By calling this method and empty database will be created into the default system path
            // of your application so we are gonna be able to overwrite that database with our database.
            this.getReadableDatabase();
            this.close(); // Close the empty db helper created
            try {
                copyDataBase();
                restoreFavorites();
            } catch (IOException e) {
                 Log.e(TAG, "Error copying database", e);
            }
        }
    }

    /**
     * Check if the database already exist to avoid re-copying the file each time you open the application.
     * @return true if it exists, false if it doesn't
     */
    private boolean checkDataBase(){
        File dbFile = myContext.getDatabasePath(DB_NAME);
        return dbFile.exists();
    }

    /**
     * Copies your database from your local assets-folder to the just created empty database in the
     * system folder, from where it can be accessed and handled.
     * This is done by transfering bytestream.
     * */
    private void copyDataBase() throws IOException{
        //Open your local db as the input stream
        InputStream myInput = myContext.getAssets().open(DB_NAME);

        // Path to the just created empty db
        String outFileName = myContext.getDatabasePath(DB_NAME).getPath();

        //Open the empty db as the output stream
        OutputStream myOutput = new FileOutputStream(outFileName);

        //transfer bytes from the inputfile to the outputfile
        byte[] buffer = new byte[1024];
        int length;
        while ((length = myInput.read(buffer))>0){
            myOutput.write(buffer, 0, length);
        }

        //Close the streams
        myOutput.flush();
        myOutput.close();
        myInput.close();
    }

    private void restoreFavorites() {
        if (preservedFavorites != null && !preservedFavorites.isEmpty()) {
            SQLiteDatabase db = this.getWritableDatabase();
            db.beginTransaction();
            try {
                ContentValues cv = new ContentValues();
                for (String date : preservedFavorites) {
                    cv.put(KEDVENCEK_COLUMN_DATE, date);
                    db.insert(KEDVENCEK_TABLE_NAME, null, cv);
                }
                db.setTransactionSuccessful();
                Log.d(TAG, "Restored " + preservedFavorites.size() + " favorites.");
            } catch (Exception e) {
                Log.e(TAG, "Error restoring favorites", e);
            } finally {
                db.endTransaction();
            }
            preservedFavorites = null;
        }
    }

    //https://stackoverflow.com/questions/50476782/android-p-sqlite-no-such-table-error-after-copying-database-from-assets
    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        db.disableWriteAheadLogging();
    }

    public DailyDevotion getDailyDevotionByDate(String datum) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor res = null;
        DailyDevotion returnValue = null;
        
        try {
            res = db.query(AHITATOK_TABLE_NAME, new String[]
                {AHITATOK_COLUMN_ID, AHITATOK_COLUMN_DATE,
                    AHITATOK_COLUMN_DE_CIM,
                    AHITATOK_COLUMN_DE_IGE,
                    AHITATOK_COLUMN_DE_SZOVEG,
                    AHITATOK_COLUMN_DE_SZERZO,
                    AHITATOK_COLUMN_DU_CIM,
                    AHITATOK_COLUMN_DU_IGE,
                    AHITATOK_COLUMN_DU_SZOVEG,
                    AHITATOK_COLUMN_DU_SZERZO,
                    AHITATOK_COLUMN_BIBLIAORA,
                    AHITATOK_COLUMN_IMAORA}, AHITATOK_COLUMN_DATE + "=?",
            new String[]{datum}, null, null, null, null);

            if (res.moveToFirst()) {
                 returnValue = new DailyDevotion(res.getInt(res.getColumnIndexOrThrow(AHITATOK_COLUMN_ID)),
                    res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DATE)),
                    res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DE_CIM)),
                    res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DE_IGE)),
                    res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DE_SZOVEG)),
                    res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DE_SZERZO)),
                    res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DU_CIM)),
                    res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DU_IGE)),
                    res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DU_SZOVEG)),
                    res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DU_SZERZO)),
                    res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_BIBLIAORA)),
                    res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_IMAORA)));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error querying daily devotion", e);
        } finally {
            if (res != null) {
                res.close();
            }
        }
        return returnValue;
    }
    
    public ArrayList<Favorite> getAllFavoritesWithTitles() {
        ArrayList<Favorite> array_list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor res = null;
        try {
            String query = "select t.datum as datum, a.de_cim as de_cim, " +
                "a.du_cim as du_cim from kedvencek t, ahitatok a where a.datum=t.datum order by t.datum";
            
            res = db.rawQuery(query, null);
            
            if (res.moveToFirst()) {
                do {
                     Favorite k = new Favorite(res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DATE)),
                        "d.e:    " + res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DE_CIM)),
                        "d.u.:   " + res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DU_CIM)));
                    array_list.add(k);
                } while (res.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error querying favorites", e);
        } finally {
             if (res != null) {
                res.close();
            }
        }
        return array_list;
    }

    public boolean isFavorite(String datum) {
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            long count = DatabaseUtils.queryNumEntries(db, KEDVENCEK_TABLE_NAME,
                    KEDVENCEK_COLUMN_DATE + "=? ", new String[]{datum});
            return count > 0;
        } catch (Exception e) {
            Log.e(TAG, "Error checking favorite", e);
            return false;
        }
    }

    public void deleteFavorite(String datum) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            db.delete(KEDVENCEK_TABLE_NAME, KEDVENCEK_COLUMN_DATE + "=? ", new String[]{datum});
        } catch (Exception e) {
            Log.e(TAG, "Error deleting favorite", e);
        }
    }

    public boolean insertFavoriteIfNotExist (String datum){
        SQLiteDatabase db = this.getWritableDatabase();
        boolean success = false;
        
        db.beginTransaction();
        try {
            long count = DatabaseUtils.queryNumEntries(db, KEDVENCEK_TABLE_NAME,
                    KEDVENCEK_COLUMN_DATE+"=? ", new String[] {datum});

            if (count == 0) {
                ContentValues contentValues = new ContentValues();
                contentValues.put(KEDVENCEK_COLUMN_DATE, datum);
                db.insert(KEDVENCEK_TABLE_NAME, null, contentValues);
                success = true;
            }
            db.setTransactionSuccessful();
        } catch (Exception e) {
            Log.e(TAG, "Error inserting favorite", e);
            success = false;
        } finally {
            db.endTransaction();
        }
        return success;
    }

    /**
     * Deletes multiple favorites in a single transaction.
     * @param dates List of dates to remove from favorites
     */
    public void deleteFavorites(ArrayList<String> dates) {
        if (dates == null || dates.isEmpty()) return;

        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            for (String date : dates) {
                db.delete(KEDVENCEK_TABLE_NAME,
                        KEDVENCEK_COLUMN_DATE + "= ? ",
                        new String[]{date});
            }
            db.setTransactionSuccessful();
        } catch (Exception e) {
            Log.e(TAG, "Error deleting favorites", e);
        } finally {
            db.endTransaction();
        }
    }

    public void closeDB() {
    }

    public void init() {

    }

    public String getAudioUrlForDateAM(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        String audioUrlAM = "";
        try (Cursor cursor = db.query(AHITATOK_TABLE_NAME, new String[]{"hangde"}, AHITATOK_COLUMN_DATE + "=?",
                new String[]{date}, null, null, null, "1")) {

            if (cursor.moveToFirst()) {
                // Using getColumnIndex is safer in case column order changes
                int hangdeColumnIndex = cursor.getColumnIndex("hangde");
                if (hangdeColumnIndex != -1) {
                    audioUrlAM = cursor.getString(hangdeColumnIndex);
                }
            }
        } catch (Exception e) {
            // Log the error properly instead of just printing the stack trace
            Log.e(TAG, "Error getting audio URL for date: " + date, e);
        }
        // It's good practice not to close the db here, as the helper manages its lifecycle.
        return audioUrlAM;
    }

}
