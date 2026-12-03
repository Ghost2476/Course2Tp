package com.example.course2tp.pdf;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import android.view.GestureDetector;
import android.view.MotionEvent;

import com.example.course2tp.R;
import com.example.course2tp.core.AppExecutors;
import com.example.course2tp.core.BaseActivity;
import com.example.course2tp.core.Extras;

import java.io.File;
import java.io.IOException;

public class PdfViewerActivity extends BaseActivity {

    private static final String STATE_PAGE = "page";

    private final Object lock = new Object();
    private PdfRenderer renderer;
    private ParcelFileDescriptor descriptor;
    private String path;
    private boolean bundled;
    private int index;
    private int pageCount;
    private int renderRequest;

    private ImageView image;
    private ScrollView scroll;
    private TextView info;
    private Button btnPrev;
    private Button btnNext;

    public static void start(Context context, String path, boolean bundled,
                             int page, String title) {
        Intent intent = new Intent(context, PdfViewerActivity.class);
        intent.putExtra(Extras.PDF_PATH, path);
        intent.putExtra(Extras.PDF_BUNDLED, bundled);
        intent.putExtra(Extras.PDF_PAGE, page);
        intent.putExtra(Extras.PDF_TITLE, title);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdf_viewer);
        padSystemBars(findViewById(R.id.bottomBar));

        path = getIntent().getStringExtra(Extras.PDF_PATH);
        bundled = getIntent().getBooleanExtra(Extras.PDF_BUNDLED, false);
        String title = getIntent().getStringExtra(Extras.PDF_TITLE);
        if (title != null) setTitle(title);

        image = findViewById(R.id.imagePage);
        scroll = findViewById(R.id.scrollPage);
        info = findViewById(R.id.textPageInfo);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);

        try {
            File file = PdfOpener.resolve(this, path, bundled);
            descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
            renderer = new PdfRenderer(descriptor);
            pageCount = renderer.getPageCount();
        } catch (IOException | SecurityException e) {
            Toast.makeText(this, R.string.pdf_missing, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        int requested = savedInstanceState != null
                ? savedInstanceState.getInt(STATE_PAGE)
                : getIntent().getIntExtra(Extras.PDF_PAGE, 1) - 1;
        btnPrev.setOnClickListener(v -> showPage(index - 1));
        btnNext.setOnClickListener(v -> showPage(index + 1));
        final float density = getResources().getDisplayMetrics().density;
        final float minDistance = 100 * density;
        final float minVelocity = 600 * density;
        GestureDetector swipeDetector = new GestureDetector(this,
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onFling(MotionEvent e1, MotionEvent e2,
                                           float velocityX, float velocityY) {
                        if (e1 == null || e2 == null) return false;
                        float dx = e2.getX() - e1.getX();
                        float dy = e2.getY() - e1.getY();
                        boolean horizontal = Math.abs(dx) > Math.abs(dy) * 1.5f;
                        if (horizontal && Math.abs(dx) > minDistance
                                && Math.abs(velocityX) > minVelocity) {
                            showPage(dx < 0 ? index + 1 : index - 1);
                            return true;
                        }
                        return false;
                    }
                });
        scroll.setOnTouchListener((v, event) -> {
            swipeDetector.onTouchEvent(event);
            return false;
        });
        showPage(requested);
    }

    private void showPage(int target) {
        if (renderer == null) return;
        index = Math.max(0, Math.min(target, pageCount - 1));
        info.setText(getString(R.string.page_info, index + 1, pageCount));
        btnPrev.setEnabled(index > 0);
        btnNext.setEnabled(index < pageCount - 1);

        final int request = ++renderRequest;
        final int pageIndex = index;
        final int width = Math.min(getResources().getDisplayMetrics().widthPixels, 1600);
        AppExecutors.run(() -> renderPage(pageIndex, width), bitmap -> {
            if (bitmap == null || request != renderRequest) return;
            image.setImageBitmap(bitmap);
            scroll.scrollTo(0, 0);
        });
    }

    private Bitmap renderPage(int pageIndex, int width) {
        synchronized (lock) {
            if (renderer == null) return null;
            try (PdfRenderer.Page page = renderer.openPage(pageIndex)) {
                int height = Math.round((float) width * page.getHeight() / page.getWidth());
                Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                bitmap.eraseColor(Color.WHITE);
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                return bitmap;
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_PAGE, index);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_pdf, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_open_external) {
            PdfOpener.openExternally(this, path, bundled);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        synchronized (lock) {
            try {
                if (renderer != null) renderer.close();
                if (descriptor != null) descriptor.close();
            } catch (Exception ignored) {
                // closing a damaged document is not worth crashing for
            }
            renderer = null;
            descriptor = null;
        }
    }
}