package ru.khvastunova.bookdepository;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.util.Log;

public class PictureUtils {

    private static final String TAG = "PictureUtils";

    /**
     * Масштабирует изображение до указанных размеров
     */
    public static Bitmap getScaledBitmap(String path, int destWidth, int destHeight) {
        // Чтение размеров исходного изображения без декодирования
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, options);

        // Проверка на успешное чтение размеров
        if (options.outWidth <= 0 || options.outHeight <= 0) {
            Log.e(TAG, "Не удалось прочитать размеры изображения: " + path);
            return null;
        }

        float srcWidth = options.outWidth;
        float srcHeight = options.outHeight;

        // Вычисление коэффициента масштабирования
        int inSampleSize = 1;
        if (srcHeight > destHeight || srcWidth > destWidth) {
            if (srcWidth > srcHeight) {
                inSampleSize = Math.round(srcHeight / destHeight);
            } else {
                inSampleSize = Math.round(srcWidth / destWidth);
            }
        }

        // Декодирование с масштабированием
        options = new BitmapFactory.Options();
        options.inSampleSize = inSampleSize;
        options.inPreferredConfig = Bitmap.Config.RGB_565; // Экономия памяти

        Bitmap bitmap = BitmapFactory.decodeFile(path, options);

        if (bitmap == null) {
            Log.e(TAG, "Не удалось декодировать изображение: " + path);
        }

        return bitmap;
    }

    /**
     * Масштабирует изображение под размер экрана активности
     */
    public static Bitmap getScaledBitmap(String path, Activity activity) {
        Point size = new Point();
        activity.getWindowManager()
                .getDefaultDisplay()
                .getSize(size);

        // Масштабируем под половину экрана для экономии памяти
        return getScaledBitmap(path, size.x / 2, size.y / 2);
    }
}