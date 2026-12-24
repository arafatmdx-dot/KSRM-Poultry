package bd.farm.hisab;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import java.io.File;
import java.io.FileOutputStream;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
class Pdf {
    static final int BOT = 802;
    static final int H = 842;
    static final int M = 34;
    static final int W = 595;
    Canvas c;
    PdfDocument.Page page;
    float y;
    final PdfDocument doc = new PdfDocument();
    final TextPaint reg = new TextPaint(1);
    final TextPaint bold = new TextPaint(1);
    final Paint fill = new Paint();
    final Paint line = new Paint();
    int no = 0;
    String foot = "";

    Pdf() {
    }

    static void make(Context context, String str, File file) throws Exception {
        FileOutputStream fileOutputStream;
        Pdf pdf = new Pdf();
        pdf.reg.setTypeface(Typeface.createFromAsset(context.getAssets(), "bn-regular.ttf"));
        pdf.bold.setTypeface(Typeface.createFromAsset(context.getAssets(), "bn-bold.ttf"));
        try {
            pdf.draw(new JSONObject(str));
            fileOutputStream = new FileOutputStream(file);
        } catch (Throwable th) {
            th = th;
            fileOutputStream = null;
        }
        try {
            pdf.doc.writeTo(fileOutputStream);
            if (fileOutputStream != null) {
                fileOutputStream.close();
            }
            pdf.doc.close();
        } catch (Throwable th2) {
            th = th2;
            if (fileOutputStream != null) {
                fileOutputStream.close();
            }
            pdf.doc.close();
            throw th;
        }
    }

    static String bn(int i) {
        StringBuilder sb = new StringBuilder();
        String valueOf = String.valueOf(i);
        for (int i2 = 0; i2 < valueOf.length(); i2++) {
            sb.append((char) ((valueOf.charAt(i2) + 2534) - 48));
        }
        return sb.toString();
    }

    void open() {
        this.no++;
        this.page = this.doc.startPage(new PdfDocument.PageInfo.Builder(W, H, this.no).create());
        this.c = this.page.getCanvas();
        this.y = 34.0f;
    }

    void close() {
        this.reg.setTextSize(8.0f);
        this.reg.setColor(-10653332);
        this.c.drawText(this.foot, 34.0f, 822.0f, this.reg);
        String str = "পৃষ্ঠা " + bn(this.no);
        this.c.drawText(str, 561.0f - this.reg.measureText(str), 822.0f, this.reg);
        this.doc.finishPage(this.page);
    }

    StaticLayout lay(String str, TextPaint textPaint, float f, boolean z) {
        return new StaticLayout(str, textPaint, Math.max(10, (int) f), z ? Layout.Alignment.ALIGN_OPPOSITE : Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, false);
    }

    void put(StaticLayout staticLayout, float f, float f2) {
        this.c.save();
        this.c.translate(f, f2);
        staticLayout.draw(this.c);
        this.c.restore();
    }

    void draw(JSONObject jSONObject) throws JSONException {
        String string = jSONObject.getString("title");
        String string2 = jSONObject.getString("sub");
        this.foot = "KSRM Poultry, " + string + ", " + string2;
        open();
        this.bold.setTextSize(19.0f);
        this.bold.setColor(-15906240);
        put(lay("KSRM Poultry", this.bold, 527.0f, false), 34.0f, this.y);
        this.y = r2.getHeight() + this.y;
        this.bold.setTextSize(13.0f);
        this.bold.setColor(-15388629);
        put(lay(string, this.bold, 527.0f, false), 34.0f, this.y);
        this.y = r0.getHeight() + this.y;
        this.reg.setTextSize(10.5f);
        this.reg.setColor(-10653332);
        put(lay(string2, this.reg, 527.0f, false), 34.0f, this.y);
        this.y = r0.getHeight() + 10 + this.y;
        JSONArray jSONArray = jSONObject.getJSONArray("kpi");
        int i = 0;
        while (true) {
            int i2 = i;
            if (i2 >= jSONArray.length()) {
                break;
            }
            int i3 = i2;
            float f = 0.0f;
            while (i3 < i2 + 3 && i3 < jSONArray.length()) {
                JSONObject jSONObject2 = jSONArray.getJSONObject(i3);
                float f2 = 34.0f + ((i3 - i2) * 175.66667f);
                this.reg.setTextSize(9.0f);
                this.reg.setColor(-10653332);
                StaticLayout lay = lay(jSONObject2.getString("l"), this.reg, 175.66667f - 16.0f, false);
                this.bold.setTextSize(14.0f);
                this.bold.setColor(-15388629);
                StaticLayout lay2 = lay(jSONObject2.getString("v"), this.bold, 175.66667f - 16.0f, false);
                float height = lay.getHeight() + lay2.getHeight() + 12;
                this.line.setColor(-2760997);
                this.line.setStyle(Paint.Style.STROKE);
                this.line.setStrokeWidth(0.8f);
                this.c.drawRect(f2, this.y, f2 + 175.66667f, this.y + height, this.line);
                put(lay, 8.0f + f2, this.y + 5.0f);
                put(lay2, 8.0f + f2, this.y + 5.0f + lay.getHeight());
                i3++;
                f = Math.max(f, height);
            }
            this.y += f;
            i = i2 + 3;
        }
        this.y += 14.0f;
        if (!jSONObject.isNull("chart")) {
            chart(jSONObject.getJSONObject("chart"));
        }
        JSONArray jSONArray2 = jSONObject.getJSONArray("sections");
        for (int i4 = 0; i4 < jSONArray2.length(); i4++) {
            section(jSONArray2.getJSONObject(i4));
        }
        close();
    }

    void chart(JSONObject jSONObject) throws JSONException {
        JSONArray jSONArray = jSONObject.getJSONArray("rows");
        JSONArray jSONArray2 = jSONObject.getJSONArray("cols");
        JSONArray jSONArray3 = jSONObject.getJSONArray("names");
        float f = (float) jSONObject.getDouble("max");
        int length = jSONArray.length();
        if (length != 0 && f > 0.0f) {
            if (this.y + 92.0f + 60.0f > 802.0f) {
                close();
                open();
            }
            this.bold.setTextSize(12.0f);
            this.bold.setColor(-15906240);
            put(lay(jSONObject.getString("h"), this.bold, 527.0f * 0.5f, false), 34.0f, this.y);
            this.reg.setTextSize(9.0f);
            this.reg.setColor(-15388629);
            float f2 = 561.0f;
            if (jSONArray3.length() > 1) {
                for (int length2 = jSONArray3.length() - 1; length2 >= 0; length2--) {
                    String string = jSONArray3.getString(length2);
                    float measureText = f2 - this.reg.measureText(string);
                    this.c.drawText(string, measureText, this.y + 13.0f, this.reg);
                    float f3 = measureText - 12.0f;
                    this.fill.setColor(Color.parseColor(jSONArray2.getString(length2)));
                    this.c.drawRect(f3, this.y + 5.0f, 8.0f + f3, this.y + 13.0f, this.fill);
                    f2 = f3 - 12.0f;
                }
            }
            this.y += r16.getHeight() + 8;
            this.reg.setTextSize(8.0f);
            this.reg.setColor(-10653332);
            this.line.setColor(-2760997);
            this.line.setStrokeWidth(0.6f);
            this.c.drawLine(74.0f, this.y, 561.0f, this.y, this.line);
            this.c.drawLine(74.0f, this.y + 92.0f, 561.0f, this.y + 92.0f, this.line);
            this.c.drawText(jSONObject.getString("ml"), 34.0f, this.y + 3.0f, this.reg);
            this.c.drawText("০", 34.0f, this.y + 92.0f + 3.0f, this.reg);
            float f4 = (561.0f - 74.0f) / length;
            float min = Math.min(22.0f, 0.62f * f4);
            int i = (length + 15) / 16;
            for (int i2 = 0; i2 < length; i2++) {
                JSONObject jSONObject2 = jSONArray.getJSONObject(i2);
                JSONArray jSONArray4 = jSONObject2.getJSONArray("v");
                float f5 = ((f4 - min) / 2.0f) + (i2 * f4) + 74.0f;
                float f6 = this.y + 92.0f;
                int i3 = 0;
                while (true) {
                    int i4 = i3;
                    if (i4 >= jSONArray4.length()) {
                        break;
                    }
                    float f7 = (((float) jSONArray4.getDouble(i4)) / f) * 92.0f;
                    if (f7 > 0.0f) {
                        this.fill.setColor(Color.parseColor(jSONArray2.getString(i4)));
                        this.c.drawRect(f5, (f7 > 2.0f ? 0.8f : 0.0f) + (f6 - f7), f5 + min, f6, this.fill);
                        f6 -= f7;
                    }
                    i3 = i4 + 1;
                }
                if (((length - 1) - i2) % i == 0) {
                    String string2 = jSONObject2.getString("l");
                    this.c.drawText(string2, (f5 + (min / 2.0f)) - (this.reg.measureText(string2) / 2.0f), this.y + 92.0f + 11.0f, this.reg);
                }
            }
            this.y += 26.0f + 92.0f;
        }
    }

    String[] arr(JSONArray jSONArray) throws JSONException {
        String[] strArr = new String[jSONArray.length()];
        for (int i = 0; i < strArr.length; i++) {
            strArr[i] = jSONArray.getString(i);
        }
        return strArr;
    }

    void section(JSONObject jSONObject) throws JSONException {
        String[] arr = arr(jSONObject.getJSONArray("cols"));
        String[] arr2 = arr(jSONObject.getJSONArray("al"));
        JSONArray jSONArray = jSONObject.getJSONArray("w");
        JSONArray jSONArray2 = jSONObject.getJSONArray("rows");
        float f = 0.0f;
        float[] fArr = new float[arr.length];
        for (int i = 0; i < fArr.length; i++) {
            f += (float) jSONArray.getDouble(i);
        }
        float f2 = arr.length < 3 ? 0.62f * 527.0f : 527.0f;
        for (int i2 = 0; i2 < fArr.length; i2++) {
            fArr[i2] = (((float) jSONArray.getDouble(i2)) / f) * f2;
        }
        if (this.y + 78.0f > 802.0f) {
            close();
            open();
        }
        this.bold.setTextSize(12.0f);
        this.bold.setColor(-15906240);
        put(lay(jSONObject.getString("h"), this.bold, 527.0f, false), 34.0f, this.y);
        this.y = r0.getHeight() + 3 + this.y;
        row(arr, fArr, arr2, 1, null);
        for (int i3 = 0; i3 < jSONArray2.length(); i3++) {
            row(arr(jSONArray2.getJSONArray(i3)), fArr, arr2, 0, arr);
        }
        if (!jSONObject.isNull("foot")) {
            row(arr(jSONObject.getJSONArray("foot")), fArr, arr2, 2, arr);
        }
        String optString = jSONObject.optString("n", "");
        if (optString.length() > 0) {
            this.reg.setTextSize(8.5f);
            this.reg.setColor(-10653332);
            StaticLayout lay = lay(optString, this.reg, 527.0f, false);
            if (this.y + lay.getHeight() > 802.0f) {
                close();
                open();
            }
            put(lay, 34.0f, this.y + 2.0f);
            this.y = lay.getHeight() + 2 + this.y;
        }
        this.y += 13.0f;
    }

    void row(String[] strArr, float[] fArr, String[] strArr2, int i, String[] strArr3) {
        float f;
        TextPaint textPaint = i == 0 ? this.reg : this.bold;
        textPaint.setTextSize(i == 1 ? 8.5f : 9.5f);
        textPaint.setColor(i == 1 ? -1 : -15388629);
        StaticLayout[] staticLayoutArr = new StaticLayout[strArr.length];
        int i2 = 0;
        for (int i3 = 0; i3 < strArr.length; i3++) {
            staticLayoutArr[i3] = lay(strArr[i3], textPaint, fArr[i3] - 10.0f, "r".equals(strArr2[i3]));
            i2 = Math.max(i2, staticLayoutArr[i3].getHeight());
        }
        float f2 = i2 + 6;
        float f3 = 0.0f;
        int i4 = 0;
        while (true) {
            f = f3;
            if (i4 >= fArr.length) {
                break;
            }
            f3 = fArr[i4] + f;
            i4++;
        }
        if (this.y + f2 > 802.0f && strArr3 != null) {
            close();
            open();
            row(strArr3, fArr, strArr2, 1, null);
            textPaint.setTextSize(9.5f);
            textPaint.setColor(-15388629);
        }
        if (i > 0) {
            this.fill.setColor(i == 1 ? -15906240 : -1511187);
            this.c.drawRect(34.0f, this.y, 34.0f + f, this.y + f2, this.fill);
        }
        float f4 = 34.0f;
        for (int i5 = 0; i5 < strArr.length; i5++) {
            put(staticLayoutArr[i5], 5.0f + f4, this.y + 3.0f);
            f4 += fArr[i5];
        }
        this.line.setColor(-2760997);
        this.line.setStrokeWidth(0.6f);
        this.c.drawLine(34.0f, this.y + f2, 34.0f + f, this.y + f2, this.line);
        this.y += f2;
    }
}
