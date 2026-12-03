package com.example.course2tp.pdf;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.example.course2tp.R;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public final class PdfOpener {
    private PdfOpener() { }

    public static File resolve(Context context, String path, boolean bundled)
            throws IOException {
        if (!bundled) {
            File file = new File(path);
            if (!file.exists()) throw new FileNotFoundException(path);
            return file;
        }
        File out = new File(context.getCacheDir(), "bundled_" + path.replace('/', '_'));
        if (!out.exists()) {
            try (InputStream in = context.getAssets().open(path);
                 OutputStream os = new FileOutputStream(out)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    os.write(buffer, 0, read);
                }
            }
        }
        return out;
    }

    public static void openExternally(Context context, String path, boolean bundled) {
        try {
            File file = resolve(context, path, bundled);
            Uri uri = FileProvider.getUriForFile(context,
                    context.getPackageName() + ".fileprovider", file);
            Intent view = new Intent(Intent.ACTION_VIEW);
            view.setDataAndType(uri, "application/pdf");
            view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(view);
        } catch (IOException e) {
            Toast.makeText(context, R.string.pdf_missing, Toast.LENGTH_SHORT).show();
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.pdf_no_viewer, Toast.LENGTH_SHORT).show();
        }
    }
}