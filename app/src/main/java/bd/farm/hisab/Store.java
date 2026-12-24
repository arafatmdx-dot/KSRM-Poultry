package bd.farm.hisab;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
class Store extends SQLiteOpenHelper {
    private static Store me;

    static synchronized Store get(Context context) {
        Store store;
        synchronized (Store.class) {
            if (me == null) {
                me = new Store(context.getApplicationContext());
            }
            store = me;
        }
        return store;
    }

    private Store(Context context) {
        super(context, "farm.db", (SQLiteDatabase.CursorFactory) null, 1);
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("CREATE TABLE rec(id TEXT PRIMARY KEY, v TEXT NOT NULL)");
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
    }

    synchronized String all() throws JSONException {
        String sb;
        boolean z = true;
        synchronized (this) {
            StringBuilder sb2 = new StringBuilder("{");
            Cursor rawQuery = getReadableDatabase().rawQuery("SELECT id,v FROM rec", null);
            while (rawQuery.moveToNext()) {
                try {
                    if (!z) {
                        sb2.append(',');
                    }
                    sb2.append(JSONObject.quote(rawQuery.getString(0))).append(':').append(rawQuery.getString(1));
                    z = false;
                } catch (Throwable th) {
                    rawQuery.close();
                    throw th;
                }
            }
            rawQuery.close();
            sb = sb2.append('}').toString();
        }
        return sb;
    }

    synchronized void apply(String str) throws JSONException {
        synchronized (this) {
            JSONArray jSONArray = new JSONArray(str);
            SQLiteDatabase writableDatabase = getWritableDatabase();
            writableDatabase.beginTransaction();
            for (int i = 0; i < jSONArray.length(); i++) {
                try {
                    JSONObject jSONObject = jSONArray.getJSONObject(i);
                    if (jSONObject.isNull("v")) {
                        writableDatabase.delete("rec", "id=?", new String[]{jSONObject.getString("id")});
                    } else {
                        put(writableDatabase, jSONObject.getString("id"), jSONObject.getJSONObject("v").toString());
                    }
                } finally {
                    writableDatabase.endTransaction();
                }
            }
            writableDatabase.setTransactionSuccessful();
        }
    }

    synchronized void replaceAll(String str) throws JSONException {
        JSONObject jSONObject = new JSONObject(str).getJSONObject("rows");
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.beginTransaction();
        try {
            writableDatabase.delete("rec", null, null);
            Iterator<String> keys = jSONObject.keys();
            while (keys.hasNext()) {
                String next = keys.next();
                put(writableDatabase, next, jSONObject.getJSONObject(next).toString());
            }
            writableDatabase.setTransactionSuccessful();
        } finally {
            writableDatabase.endTransaction();
        }
    }

    private static void put(SQLiteDatabase sQLiteDatabase, String str, String str2) {
        ContentValues contentValues = new ContentValues();
        contentValues.put("id", str);
        contentValues.put("v", str2);
        if (sQLiteDatabase.insertWithOnConflict("rec", null, contentValues, 5) < 0) {
            throw new IllegalStateException("insert");
        }
    }

    String backup() throws JSONException {
        return "{\"app\":\"KSRM Poultry\",\"v\":1,\"at\":" + System.currentTimeMillis() + ",\"rows\":" + all() + "}";
    }
}
