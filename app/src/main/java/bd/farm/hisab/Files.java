package bd.farm.hisab;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;

/* loaded from: classes.dex */
public class Files extends ContentProvider {
    static final String AUTH = "bd.farm.hisab.files";

    static File dir(Context context) {
        File file = new File(context.getCacheDir(), "share");
        file.mkdirs();
        return file;
    }

    static Uri uri(File file) {
        return new Uri.Builder().scheme("content").authority(AUTH).appendPath(file.getName()).build();
    }

    private File file(Uri uri) throws FileNotFoundException {
        String lastPathSegment = uri.getLastPathSegment();
        if (lastPathSegment == null || lastPathSegment.contains("/") || lastPathSegment.contains("..")) {
            throw new FileNotFoundException();
        }
        File file = new File(dir(getContext()), lastPathSegment);
        if (file.isFile()) {
            return file;
        }
        throw new FileNotFoundException();
    }

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        return true;
    }

    @Override // android.content.ContentProvider
    public ParcelFileDescriptor openFile(Uri uri, String str) throws FileNotFoundException {
        return ParcelFileDescriptor.open(file(uri), 268435456);
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        return String.valueOf(uri.getLastPathSegment()).endsWith(".pdf") ? "application/pdf" : "application/json";
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        if (strArr == null) {
            strArr = new String[]{"_display_name", "_size"};
        }
        MatrixCursor matrixCursor = new MatrixCursor(strArr);
        try {
            File file = file(uri);
            Object[] objArr = new Object[strArr.length];
            for (int i = 0; i < strArr.length; i++) {
                objArr[i] = "_display_name".equals(strArr[i]) ? file.getName() : "_size".equals(strArr[i]) ? Long.valueOf(file.length()) : null;
            }
            matrixCursor.addRow(objArr);
        } catch (FileNotFoundException e) {
        }
        return matrixCursor;
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues contentValues) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String str, String[] strArr) {
        throw new UnsupportedOperationException();
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues contentValues, String str, String[] strArr) {
        throw new UnsupportedOperationException();
    }
}
