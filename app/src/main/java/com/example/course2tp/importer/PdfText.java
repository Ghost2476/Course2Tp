package com.example.course2tp.importer;

import android.content.Context;

import com.example.course2tp.App;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class PdfText {
    private PdfText() { }

    public static List<String> pages(Context context, File pdf) throws IOException {
        if (!App.pdfBoxReady) throw new IOException("PDF engine not ready");
        List<String> out = new ArrayList<>();
        try (PDDocument doc = PDDocument.load(pdf)) {
            PDFTextStripper stripper = new PDFTextStripper();
            for (int i = 1; i <= doc.getNumberOfPages(); i++) {
                stripper.setStartPage(i);
                stripper.setEndPage(i);
                out.add(stripper.getText(doc));
            }
        }
        return out;
    }

    public static boolean hasText(List<String> pages) {
        int chars = 0;
        for (String page : pages) chars += page.replaceAll("\\s+", "").length();
        return chars >= 30;
    }
}