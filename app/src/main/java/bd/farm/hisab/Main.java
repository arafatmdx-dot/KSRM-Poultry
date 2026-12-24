package bd.farm.hisab;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.UriPermission;
import android.net.Uri;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class Main extends Activity {
    static final String BK = "KSRM-Poultry-backup.json";
    static final int DRIVE = 1;
    static final String MIME = "application/json";
    static final int RESTORE = 2;
    static final int SAVE = 3;
    static final ExecutorService bg = Executors.newSingleThreadExecutor();
    Store db;
    volatile String pending = "";
    SharedPreferences pf;
    File toSave;
    WebView web;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.db = Store.get(this);
        this.pf = getSharedPreferences("drive", 0);
        if (bundle != null && bundle.getString("save") != null) {
            this.toSave = new File(bundle.getString("save"));
        }
        this.web = new WebView(this);
        this.web.setBackgroundColor(-920080);
        WebSettings settings = this.web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowContentAccess(false);
        this.web.setWebViewClient(new WebViewClient() { // from class: bd.farm.hisab.Main.1
            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView webView, String str) {
                return true;
            }
        });
        this.web.setWebChromeClient(new WebChromeClient());
        this.web.addJavascriptInterface(new Api(), "Native");
        setContentView(this.web);
        this.web.loadUrl("file:///android_asset/index.html");
    }

    @Override // android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        if (this.toSave != null) {
            bundle.putString("save", this.toSave.getPath());
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        this.web.evaluateJavascript("window.onBack?onBack():false", new ValueCallback<String>() { // from class: bd.farm.hisab.Main.2
            @Override // android.webkit.ValueCallback
            public void onReceiveValue(String str) {
                if ("true".equals(str)) {
                    return;
                }
                Main.this.finish();
            }
        });
    }

    @Override // android.app.Activity
    protected void onStop() {
        super.onStop();
        if (!this.pf.getBoolean("dirty", false) || this.pf.getString("uri", null) == null) {
            return;
        }
        driveWrite(false);
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        this.web.destroy();
        super.onDestroy();
    }

    void js(final String str, final String str2) {
        runOnUiThread(new Runnable() { // from class: bd.farm.hisab.Main.3
            @Override // java.lang.Runnable
            public void run() {
                if (!Main.this.isDestroyed()) {
                    Main.this.web.evaluateJavascript("window.onNative&&onNative(" + JSONObject.quote(str) + "," + JSONObject.quote(str2) + ")", null);
                }
            }
        });
    }

    static void write(OutputStream outputStream, byte[] bArr) throws IOException {
        if (outputStream == null) {
            throw new IOException("no stream");
        }
        try {
            outputStream.write(bArr);
            outputStream.flush();
        } finally {
            outputStream.close();
        }
    }

    static byte[] read(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            throw new IOException("no stream");
        }
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[16384];
            do {
                int read = inputStream.read(bArr);
                if (read <= 0) {
                    return byteArrayOutputStream.toByteArray();
                }
                byteArrayOutputStream.write(bArr, 0, read);
            } while (byteArrayOutputStream.size() <= 60000000);
            throw new IOException("too big");
        } finally {
            inputStream.close();
        }
    }

    boolean granted(String str) {
        for (UriPermission uriPermission : getContentResolver().getPersistedUriPermissions()) {
            if (uriPermission.isWritePermission() && uriPermission.getUri().toString().equals(str)) {
                return true;
            }
        }
        return false;
    }

    void driveWrite(final boolean z) {
        bg.execute(new Runnable() { // from class: bd.farm.hisab.Main.4
            @Override // java.lang.Runnable
            public void run() {
                String string = Main.this.pf.getString("uri", null);
                if (string != null) {
                    Main.this.pf.edit().putBoolean("dirty", false).commit();
                    try {
                        Main.write(Main.this.getContentResolver().openOutputStream(Uri.parse(string), "wt"), Main.this.db.backup().getBytes("UTF-8"));
                        Main.this.pf.edit().putLong("time", System.currentTimeMillis()).putBoolean("err", false).commit();
                        if (z) {
                            Main.this.js("drive", "ব্যাকআপ হয়েছে");
                        }
                    } catch (Exception e) {
                        Main.this.pf.edit().putBoolean("dirty", true).putBoolean("err", true).commit();
                        if (z) {
                            Main.this.js("drive", "ব্যাকআপ হয়নি");
                        }
                    }
                }
            }
        });
    }

    void pick(final Intent intent, final int i) {
        runOnUiThread(new Runnable() { // from class: bd.farm.hisab.Main.5
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Main.this.startActivityForResult(intent, i);
                } catch (ActivityNotFoundException e) {
                    Main.this.js("msg", "ফাইল বাছার অ্যাপ পাওয়া যায়নি");
                }
            }
        });
    }

    void create(String str, String str2, int i) {
        pick(new Intent("android.intent.action.CREATE_DOCUMENT").addCategory("android.intent.category.OPENABLE").setType(str).putExtra("android.intent.extra.TITLE", str2), i);
    }

    void send(File file, String str) {
        Uri uri = Files.uri(file);
        Intent addFlags = new Intent("android.intent.action.SEND").setType(str).putExtra("android.intent.extra.STREAM", uri).addFlags(DRIVE);
        addFlags.setClipData(ClipData.newRawUri(file.getName(), uri));
        startActivity(Intent.createChooser(addFlags, "কোথায় পাঠাবেন"));
    }

    void print(final File file) {
        ((PrintManager) getSystemService("print")).print(file.getName(), new PrintDocumentAdapter() { // from class: bd.farm.hisab.Main.6
            @Override // android.print.PrintDocumentAdapter
            public void onLayout(PrintAttributes printAttributes, PrintAttributes printAttributes2, CancellationSignal cancellationSignal, PrintDocumentAdapter.LayoutResultCallback layoutResultCallback, Bundle bundle) {
                if (!cancellationSignal.isCanceled()) {
                    layoutResultCallback.onLayoutFinished(new PrintDocumentInfo.Builder(file.getName()).setContentType(0).build(), printAttributes2.equals(printAttributes) ? false : true);
                } else {
                    layoutResultCallback.onLayoutCancelled();
                }
            }

            @Override // android.print.PrintDocumentAdapter
            public void onWrite(PageRange[] pageRangeArr, ParcelFileDescriptor parcelFileDescriptor, CancellationSignal cancellationSignal, PrintDocumentAdapter.WriteResultCallback writeResultCallback) {
                try {
                    Main.write(new FileOutputStream(parcelFileDescriptor.getFileDescriptor()), Main.read(new FileInputStream(file)));
                    writeResultCallback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                } catch (IOException e) {
                    writeResultCallback.onWriteFailed("PDF লেখা যায়নি");
                }
            }
        }, new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build());
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i2 == -1 && intent != null && intent.getData() != null) {
            final Uri data = intent.getData();
            final ContentResolver contentResolver = getContentResolver();
            if (i == DRIVE) {
                try {
                    contentResolver.takePersistableUriPermission(data, SAVE);
                    this.pf.edit().putString("uri", data.toString()).putBoolean("err", false).remove("time").commit();
                    driveWrite(true);
                    return;
                } catch (SecurityException e) {
                    js("msg", "এই জায়গায় নিজে থেকে ব্যাকআপ রাখা যায় না। অন্য জায়গা বাছুন");
                    return;
                }
            }
            if (i != RESTORE) {
                if (i != SAVE || this.toSave == null) {
                    return;
                }
                final File file = this.toSave;
                bg.execute(new Runnable() { // from class: bd.farm.hisab.Main.8
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            Main.write(contentResolver.openOutputStream(data), Main.read(new FileInputStream(file)));
                            Main.this.js("msg", "PDF সেভ হয়েছে");
                        } catch (Exception e2) {
                            Main.this.js("msg", "PDF সেভ হয়নি");
                        }
                    }
                });
                return;
            }
            bg.execute(new Runnable() { // from class: bd.farm.hisab.Main.7
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Main.this.pending = new String(Main.read(contentResolver.openInputStream(data)), "UTF-8");
                        Main.this.js("restore", "");
                    } catch (Exception e2) {
                        Main.this.js("msg", "ফাইলটা পড়া যায়নি");
                    }
                }
            });
        }
    }

    class Api {
        Api() {
        }

        @JavascriptInterface
        public String all() {
            try {
                return Main.this.db.all();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @JavascriptInterface
        public String apply(String str) {
            try {
                Main.this.db.apply(str);
                Main.this.pf.edit().putBoolean("dirty", true).apply();
                return "ok";
            } catch (Exception e) {
                return String.valueOf(e);
            }
        }

        @JavascriptInterface
        public String replaceAll(String str) {
            try {
                Main.this.db.replaceAll(str);
                Main.this.pending = "";
                Main.this.pf.edit().putBoolean("dirty", true).apply();
                return "ok";
            } catch (Exception e) {
                return String.valueOf(e);
            }
        }

        @JavascriptInterface
        public String pending() {
            return Main.this.pending;
        }

        @JavascriptInterface
        public String driveInfo() {
            String string = Main.this.pf.getString("uri", null);
            JSONObject jSONObject = new JSONObject();
            try {
                jSONObject.put("on", string != null ? Main.DRIVE : false);
                if (string != null) {
                    jSONObject.put("drive", string.contains("com.google.android.apps.docs"));
                    jSONObject.put("err", (Main.this.pf.getBoolean("err", false) || !Main.this.granted(string)) ? Main.DRIVE : false);
                    jSONObject.put("time", Main.this.pf.getLong("time", 0L));
                }
            } catch (JSONException e) {
            }
            return jSONObject.toString();
        }

        @JavascriptInterface
        public void driveConnect() {
            Main.this.create(Main.MIME, Main.BK, Main.DRIVE);
        }

        @JavascriptInterface
        public void driveNow() {
            Main.this.driveWrite(true);
        }

        @JavascriptInterface
        public void driveOff() {
            String string = Main.this.pf.getString("uri", null);
            Main.this.pf.edit().remove("uri").remove("err").remove("time").commit();
            if (string != null) {
                try {
                    Main.this.getContentResolver().releasePersistableUriPermission(Uri.parse(string), Main.SAVE);
                } catch (SecurityException e) {
                }
            }
        }

        @JavascriptInterface
        public void restorePick() {
            Main.this.pick(new Intent("android.intent.action.OPEN_DOCUMENT").addCategory("android.intent.category.OPENABLE").setType("*/*"), Main.RESTORE);
        }

        @JavascriptInterface
        public void share() {
            Main.bg.execute(new Runnable() { // from class: bd.farm.hisab.Main.Api.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        final File file = new File(Files.dir(Main.this), Main.BK);
                        Main.write(new FileOutputStream(file), Main.this.db.backup().getBytes("UTF-8"));
                        Main.this.runOnUiThread(new Runnable() { // from class: bd.farm.hisab.Main.Api.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                Main.this.send(file, Main.MIME);
                            }
                        });
                    } catch (Exception e) {
                        Main.this.js("msg", "ব্যাকআপ ফাইল বানানো যায়নি");
                    }
                }
            });
        }

        @JavascriptInterface
        public void pdf(final String str, final String str2, final String str3) {
            Main.bg.execute(new Runnable() { // from class: bd.farm.hisab.Main.Api.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        final File file = new File(Files.dir(Main.this), str3.replaceAll("[^A-Za-z0-9._-]", ""));
                        Pdf.make(Main.this, str, file);
                        Main.this.runOnUiThread(new Runnable() { // from class: bd.farm.hisab.Main.Api.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (!Main.this.isDestroyed()) {
                                    if ("print".equals(str2)) {
                                        Main.this.print(file);
                                    } else {
                                        if ("save".equals(str2)) {
                                            Main.this.toSave = file;
                                            Main.this.create("application/pdf", file.getName(), Main.SAVE);
                                            return;
                                        }
                                        Main.this.send(file, "application/pdf");
                                    }
                                }
                            }
                        });
                    } catch (Exception e) {
                        Main.this.js("msg", "PDF বানানো যায়নি");
                    }
                }
            });
        }
    }
}
