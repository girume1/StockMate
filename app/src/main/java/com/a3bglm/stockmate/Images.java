package com.a3bglm.stockmate;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;

import java.io.*;

// Saves a chosen picture inside the app and displays it
public class Images {

    public static String copy(Context context, Uri uri) {
        File file = new File(context.getFilesDir(), "img_" + System.currentTimeMillis());
        try (InputStream in = context.getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(file)) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            return file.getAbsolutePath();
        } catch (IOException e) {
            return null;
        }
    }

    public static void show(ImageView view, String path) {
        view.setVisibility(path == null ? View.GONE : View.VISIBLE);
        if (path == null) return;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, options);
        options.inSampleSize = Math.max(1, Math.max(options.outWidth, options.outHeight) / 800);
        options.inJustDecodeBounds = false;
        view.setImageBitmap(BitmapFactory.decodeFile(path, options));
    }
}
