package jp.mabu.record.image;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

import jp.mabu.common.Ui;

// 📌 まぶ画像（リサイズ・回転・フィルター・圧縮して保存）
public class MainActivity extends Activity {
    private static final int ACCENT = Color.rgb(232, 121, 249);
    private static final int REQUEST_PICK = 1;
    private Bitmap current;
    private final Deque<Bitmap> history = new ArrayDeque<>();
    private ImageView preview;
    private TextView info;
    private int jpegQuality = 85;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = Ui.setup(this, ACCENT);
        Ui.title(root, "まぶ画像",
                "写真を選んで、回転・フィルター・縮小して保存します。", ACCENT);

        LinearLayout card = Ui.card(root);
        Button pick = Ui.button(card, "🖼️ 画像を選ぶ", ACCENT, true);
        pick.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(intent, REQUEST_PICK);
        });
        preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setBackground(Ui.rounded(Ui.SURFACE_2, 14, this));
        preview.setMinimumHeight(Ui.dp(this, 220));
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        previewParams.bottomMargin = Ui.dp(this, 12);
        card.addView(preview, previewParams);
        info = Ui.muted(card, "まだ画像が選ばれていません。");

        LinearLayout transformCard = Ui.card(root);
        Ui.label(transformCard, "🔄 変形");
        LinearLayout row1 = Ui.row(transformCard);
        Button rotate = Ui.rowButton(row1, "90°回転", ACCENT, false);
        rotate.setOnClickListener(v -> applyMatrix(matrix -> matrix.postRotate(90)));
        Button flip = Ui.rowButton(row1, "左右反転", ACCENT, false);
        flip.setOnClickListener(v -> applyMatrix(matrix -> matrix.postScale(-1, 1)));
        Button undo = Ui.rowButton(row1, "↩ 元に戻す", ACCENT, false);
        undo.setOnClickListener(v -> undo());

        Ui.label(transformCard, "🎨 フィルター");
        LinearLayout row2 = Ui.row(transformCard);
        Button gray = Ui.rowButton(row2, "モノクロ", ACCENT, false);
        gray.setOnClickListener(v -> {
            ColorMatrix matrix = new ColorMatrix();
            matrix.setSaturation(0);
            applyFilter(matrix);
        });
        Button sepia = Ui.rowButton(row2, "セピア", ACCENT, false);
        sepia.setOnClickListener(v -> applyFilter(new ColorMatrix(new float[] {
            0.393f, 0.769f, 0.189f, 0, 0,
            0.349f, 0.686f, 0.168f, 0, 0,
            0.272f, 0.534f, 0.131f, 0, 0,
            0, 0, 0, 1, 0
        })));
        Button invert = Ui.rowButton(row2, "色反転", ACCENT, false);
        invert.setOnClickListener(v -> applyFilter(new ColorMatrix(new float[] {
            -1, 0, 0, 0, 255,
            0, -1, 0, 0, 255,
            0, 0, -1, 0, 255,
            0, 0, 0, 1, 0
        })));
        LinearLayout row3 = Ui.row(transformCard);
        Button bright = Ui.rowButton(row3, "明るく", ACCENT, false);
        bright.setOnClickListener(v -> applyFilter(new ColorMatrix(new float[] {
            1.15f, 0, 0, 0, 12,
            0, 1.15f, 0, 0, 12,
            0, 0, 1.15f, 0, 12,
            0, 0, 0, 1, 0
        })));
        Button vivid = Ui.rowButton(row3, "鮮やかに", ACCENT, false);
        vivid.setOnClickListener(v -> {
            ColorMatrix matrix = new ColorMatrix();
            matrix.setSaturation(1.6f);
            applyFilter(matrix);
        });

        LinearLayout resizeCard = Ui.card(root);
        Ui.label(resizeCard, "📐 縮小（横幅）");
        LinearLayout row4 = Ui.row(resizeCard);
        for (int width : new int[] {1920, 1280, 800, 400}) {
            Button button = Ui.rowButton(row4, width + "px", ACCENT, false);
            button.setOnClickListener(v -> resizeToWidth(width));
        }
        Ui.muted(resizeCard, "JPEG品質");
        SeekBar quality = new SeekBar(this);
        quality.setMin(30);
        quality.setMax(100);
        quality.setProgress(jpegQuality);
        quality.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                jpegQuality = progress;
                renderInfo();
            }

            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        resizeCard.addView(quality);

        LinearLayout saveCard = Ui.card(root);
        Ui.label(saveCard, "💾 保存・共有");
        LinearLayout row5 = Ui.row(saveCard);
        Button saveJpeg = Ui.rowButton(row5, "JPEGで保存", ACCENT, true);
        saveJpeg.setOnClickListener(v -> saveToGallery(true, false));
        Button savePng = Ui.rowButton(row5, "PNGで保存", ACCENT, false);
        savePng.setOnClickListener(v -> saveToGallery(false, false));
        Button share = Ui.button(saveCard, "共有する（JPEG）", ACCENT, false);
        share.setOnClickListener(v -> saveToGallery(true, true));
        Ui.muted(saveCard, "保存先はギャラリーの Pictures/MabuImage です。");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_PICK || resultCode != RESULT_OK
                || data == null || data.getData() == null) {
            return;
        }
        try (InputStream stream = getContentResolver().openInputStream(data.getData())) {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(stream, null, bounds);
            int sample = 1;
            while (bounds.outWidth / sample > 4096 || bounds.outHeight / sample > 4096) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            try (InputStream again = getContentResolver().openInputStream(data.getData())) {
                Bitmap bitmap = BitmapFactory.decodeStream(again, null, options);
                if (bitmap == null) {
                    Ui.toast(this, "画像を読み込めませんでした");
                    return;
                }
                history.clear();
                current = bitmap;
                render();
            }
        } catch (Exception e) {
            Ui.toast(this, "画像を読み込めませんでした");
        }
    }

    private interface MatrixOp {
        void apply(Matrix matrix);
    }

    private boolean requireImage() {
        if (current == null) {
            Ui.toast(this, "先に画像を選んでください");
            return false;
        }
        return true;
    }

    private void pushHistory() {
        history.push(current);
        while (history.size() > 6) {
            history.removeLast();
        }
    }

    private void applyMatrix(MatrixOp op) {
        if (!requireImage()) {
            return;
        }
        Matrix matrix = new Matrix();
        op.apply(matrix);
        pushHistory();
        current = Bitmap.createBitmap(current, 0, 0,
                current.getWidth(), current.getHeight(), matrix, true);
        render();
    }

    private void applyFilter(ColorMatrix colorMatrix) {
        if (!requireImage()) {
            return;
        }
        pushHistory();
        Bitmap result = Bitmap.createBitmap(current.getWidth(), current.getHeight(),
                Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        Paint paint = new Paint();
        paint.setColorFilter(new ColorMatrixColorFilter(colorMatrix));
        canvas.drawBitmap(current, 0, 0, paint);
        current = result;
        render();
    }

    private void resizeToWidth(int targetWidth) {
        if (!requireImage()) {
            return;
        }
        if (current.getWidth() <= targetWidth) {
            Ui.toast(this, "すでに " + targetWidth + "px 以下です");
            return;
        }
        pushHistory();
        int targetHeight = Math.max(1,
                current.getHeight() * targetWidth / current.getWidth());
        current = Bitmap.createScaledBitmap(current, targetWidth, targetHeight, true);
        render();
    }

    private void undo() {
        if (history.isEmpty()) {
            Ui.toast(this, "戻せる操作がありません");
            return;
        }
        current = history.pop();
        render();
    }

    private void render() {
        preview.setImageBitmap(current);
        renderInfo();
    }

    private void renderInfo() {
        if (current == null) {
            info.setText("まだ画像が選ばれていません。");
            return;
        }
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        current.compress(Bitmap.CompressFormat.JPEG, jpegQuality, jpeg);
        info.setText(String.format(Locale.JAPAN,
                "%d × %d px　JPEG(品質%d)で約 %,.0f KB",
                current.getWidth(), current.getHeight(), jpegQuality,
                jpeg.size() / 1024.0));
    }

    // 💾 ギャラリーへ保存（Android 10以降のMediaStore方式）
    private void saveToGallery(boolean jpeg, boolean share) {
        if (!requireImage()) {
            return;
        }
        String name = "mabu-" + System.currentTimeMillis() + (jpeg ? ".jpg" : ".png");
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
        values.put(MediaStore.Images.Media.MIME_TYPE, jpeg ? "image/jpeg" : "image/png");
        if (Build.VERSION.SDK_INT >= 29) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MabuImage");
        } else if (checkSelfPermission(
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] {
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 2);
            Ui.toast(this, "保存の許可をしてから、もう一度押してください");
            return;
        }
        Uri uri = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (uri == null) {
            Ui.toast(this, "保存できませんでした");
            return;
        }
        try (OutputStream stream = getContentResolver().openOutputStream(uri)) {
            current.compress(jpeg ? Bitmap.CompressFormat.JPEG
                    : Bitmap.CompressFormat.PNG, jpegQuality, stream);
        } catch (Exception e) {
            Ui.toast(this, "保存できませんでした");
            return;
        }
        Ui.toast(this, "ギャラリーに保存しました");
        if (share) {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType(jpeg ? "image/jpeg" : "image/png");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "画像を共有"));
        }
    }
}
