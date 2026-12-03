package com.example.course2tp.pdf;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

public final class DocumentStore {
    private DocumentStore() { }

    public static String importPdf(Context context, Uri uri) throws IOException {
        File dir = new File(context.getFilesDir(), "docs");
        if (!dir.exists() && !dir.mkdirs()) throw new IOException("Cannot create " + dir);
        File out = new File(dir, UUID.randomUUID() + ".pdf");

        try (InputStream in = context.getContentResolver().openInputStream(uri);
             OutputStream os = new FileOutputStream(out)) {
            if (in == null) {
                out.delete();
                throw new IOException("Cannot open " + uri);
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                os.write(buffer, 0, read);
            }
        }
        if (!looksLikePdf(out)) {
            out.delete();
            throw new IOException("Not a PDF file");
        }
        return out.getAbsolutePath();
    }

    public static String displayName(Context context, Uri uri) {
        String name = "Document";
        try (Cursor c = context.getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int column = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (column >= 0 && c.getString(column) != null) name = c.getString(column);
            }
        }
        if (name.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            name = name.substring(0, name.length() - 4);
        }
        return name;
    }

    private static boolean looksLikePdf(File file) throws IOException {
        byte[] head = new byte[5];
        try (InputStream in = new FileInputStream(file)) {
            int n = in.read(head);
            return n == 5 && "%PDF-".equals(new String(head, StandardCharsets.US_ASCII));
        }
    }
}