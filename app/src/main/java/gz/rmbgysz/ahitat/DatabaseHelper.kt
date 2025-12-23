package gz.rmbgysz.ahitat

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import java.io.FileOutputStream
import java.io.IOException
import androidx.core.database.sqlite.transaction

class DatabaseHelper private constructor(private val context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DATABASE_VERSION) {

    private var preservedFavorites: ArrayList<String>? = null

    companion object {
        private const val DB_NAME = "devotional2026a.sqlite"
        private const val AHITATOK_TABLE_NAME = "ahitatok"
        private const val AHITATOK_COLUMN_ID = "id"
        private const val AHITATOK_COLUMN_DATE = "datum"
        private const val AHITATOK_COLUMN_DE_CIM = "de_cim"
        private const val AHITATOK_COLUMN_DE_IGE = "de_ige"
        private const val AHITATOK_COLUMN_DE_SZOVEG = "de_szoveg"
        private const val AHITATOK_COLUMN_DE_SZERZO = "de_szerzo"
        private const val AHITATOK_COLUMN_DU_CIM = "du_cim"
        private const val AHITATOK_COLUMN_DU_IGE = "du_ige"
        private const val AHITATOK_COLUMN_DU_SZOVEG = "du_szoveg"
        private const val AHITATOK_COLUMN_DU_SZERZO = "du_szerzo"
        private const val AHITATOK_COLUMN_BIBLIAORA = "bibliaora"
        private const val AHITATOK_COLUMN_IMAORA = "imaora"
        private const val KEDVENCEK_TABLE_NAME = "kedvencek"
        private const val KEDVENCEK_COLUMN_DATE = "datum"

        private const val TAG = "AhitatokDatabaseHelper"
        private const val DATABASE_VERSION = 26

        @Volatile
        private var instance: DatabaseHelper? = null

        fun getInstance(context: Context): DatabaseHelper {
            return instance ?: synchronized(this) {
                instance ?: DatabaseHelper(context.applicationContext).also { instance = it }
            }
        }
    }

    init {
        try {
            checkAndForceUpgrade()
            createDataBase()
        } catch (e: IOException) {
            Log.e(TAG, "Error initializing database", e)
        }
    }

    private fun checkAndForceUpgrade() {
        val dbFile = context.getDatabasePath(DB_NAME)
        if (dbFile.exists()) {
            var version = -1
            try {
                val db = SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READONLY)
                version = db.version
                if (version < DATABASE_VERSION) {
                    try {
                        val cursor = db.query(KEDVENCEK_TABLE_NAME, arrayOf(KEDVENCEK_COLUMN_DATE), null, null, null, null, null)
                        preservedFavorites = ArrayList()
                        while (cursor.moveToNext()) {
                            preservedFavorites?.add(cursor.getString(0))
                        }
                        cursor.close()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error saving favorites before upgrade", e)
                    }
                }
                db.close()
            } catch (e: Exception) {
                Log.e(TAG, "Error checking database version", e)
            }

            if (version < DATABASE_VERSION) {
                val deleted = dbFile.delete()
                Log.d(TAG, "Old database version found ($version). Deleted to force update: $deleted")
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Database is pre-populated, so we don't need to create tables here
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (newVersion > oldVersion) {
            try {
                copyDataBase()
            } catch (e: IOException) {
                Log.e(TAG, "Error copying database", e)
            }
        }
    }

    @Throws(IOException::class)
    fun createDataBase() {
        if (checkDataBase()) {
            Log.d(TAG, "Database already exists.")
        } else {
            this.readableDatabase
            this.close() // Close the empty db helper created
            try {
                copyDataBase()
                restoreFavorites()
            } catch (e: IOException) {
                Log.e(TAG, "Error copying database", e)
            }
        }
    }

    private fun checkDataBase(): Boolean {
        val dbFile = context.getDatabasePath(DB_NAME)
        return dbFile.exists()
    }

    @Throws(IOException::class)
    private fun copyDataBase() {
        val myInput = context.assets.open(DB_NAME)
        val outFileName = context.getDatabasePath(DB_NAME).path
        val myOutput = FileOutputStream(outFileName)

        myInput.use { input ->
            myOutput.use { output ->
                input.copyTo(output)
            }
        }
    }

    private fun restoreFavorites() {
        preservedFavorites?.let {
            if (it.isNotEmpty()) {
                val db = this.writableDatabase
                db.transaction {
                    try {
                        val cv = ContentValues()
                        for (date in it) {
                            cv.put(KEDVENCEK_COLUMN_DATE, date)
                            insert(KEDVENCEK_TABLE_NAME, null, cv)
                        }
                        Log.d(TAG, "Restored " + it.size + " favorites.")
                    } catch (e: Exception) {
                        Log.e(TAG, "Error restoring favorites", e)
                    } finally {
                    }
                }
            }
            preservedFavorites = null
        }
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        db.disableWriteAheadLogging()
    }

    fun getDailyDevotionByDate(datum: String): DailyDevotion? {
        val db = this.readableDatabase
        var res: Cursor? = null
        var returnValue: DailyDevotion? = null

        try {
            res = db.query(
                AHITATOK_TABLE_NAME, arrayOf(
                    AHITATOK_COLUMN_ID, AHITATOK_COLUMN_DATE,
                    AHITATOK_COLUMN_DE_CIM,
                    AHITATOK_COLUMN_DE_IGE,
                    AHITATOK_COLUMN_DE_SZOVEG,
                    AHITATOK_COLUMN_DE_SZERZO,
                    AHITATOK_COLUMN_DU_CIM,
                    AHITATOK_COLUMN_DU_IGE,
                    AHITATOK_COLUMN_DU_SZOVEG,
                    AHITATOK_COLUMN_DU_SZERZO,
                    AHITATOK_COLUMN_BIBLIAORA,
                    AHITATOK_COLUMN_IMAORA
                ),
                "$AHITATOK_COLUMN_DATE=?",
                arrayOf(datum), null, null, null, null
            )

            if (res.moveToFirst()) {
                returnValue = DailyDevotion(
                    res.getInt(res.getColumnIndexOrThrow(AHITATOK_COLUMN_ID)),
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
                    res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_IMAORA))
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error querying daily devotion", e)
        } finally {
            res?.close()
        }
        return returnValue
    }

    fun getAllFavoritesWithTitles(): ArrayList<Favorite> {
        val arrayList = ArrayList<Favorite>()
        val db = this.readableDatabase
        var res: Cursor? = null
        try {
            val query = "select t.datum as datum, a.de_cim as de_cim, " +
                "a.du_cim as du_cim from kedvencek t, ahitatok a where a.datum=t.datum order by t.datum"

            res = db.rawQuery(query, null)

            if (res.moveToFirst()) {
                do {
                    val k = Favorite(
                        res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DATE)),
                        "d.e:    " + res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DE_CIM)),
                        "d.u.:   " + res.getString(res.getColumnIndexOrThrow(AHITATOK_COLUMN_DU_CIM))
                    )
                    arrayList.add(k)
                } while (res.moveToNext())
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error querying favorites", e)
        } finally {
            res?.close()
        }
        return arrayList
    }

    fun isFavorite(datum: String): Boolean {
        return try {
            val db = this.readableDatabase
            val count = DatabaseUtils.queryNumEntries(
                db, KEDVENCEK_TABLE_NAME,
                "$KEDVENCEK_COLUMN_DATE=?", arrayOf(datum)
            )
            count > 0
        } catch (e: Exception) {
            Log.e(TAG, "Error checking favorite", e)
            false
        }
    }

    fun deleteFavorite(datum: String) {
        try {
            val db = this.writableDatabase
            db.delete(KEDVENCEK_TABLE_NAME, "$KEDVENCEK_COLUMN_DATE=?", arrayOf(datum))
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting favorite", e)
        }
    }

    fun insertFavoriteIfNotExist(datum: String): Boolean {
        val db = this.writableDatabase
        var success = false

        db.transaction {
            try {
                val count = DatabaseUtils.queryNumEntries(
                    this, KEDVENCEK_TABLE_NAME,
                    "$KEDVENCEK_COLUMN_DATE=?", arrayOf(datum)
                )

                if (count == 0L) {
                    val contentValues = ContentValues()
                    contentValues.put(KEDVENCEK_COLUMN_DATE, datum)
                    insert(KEDVENCEK_TABLE_NAME, null, contentValues)
                    success = true
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error inserting favorite", e)
                success = false
            } finally {
            }
        }
        return success
    }

    fun deleteFavorites(dates: ArrayList<String>) {
        if (dates.isEmpty()) return

        val db = this.writableDatabase
        db.transaction {
            try {
                for (date in dates) {
                    delete(
                        KEDVENCEK_TABLE_NAME,
                        "$KEDVENCEK_COLUMN_DATE = ?",
                        arrayOf(date)
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting favorites", e)
            } finally {
            }
        }
    }
}