package com.example.project1_sd_2;

import static java.nio.channels.FileChannel.open;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.media.ExifInterface;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ImageUtilities {


    public static final int MAX_SIDE = 800;
    public static final int JPEG_QUALITY = 75;


    private ImageUtilities(){}

    //Read a picked image, fix its rotation and shrinks it so the longest side is at most maxSide. Call off the main thread

    public static Bitmap decodeFromUri(ContentResolver resolver, Uri uri, int maxSide) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        InputStream first = open(resolver, uri);
        try{
            BitmapFactory.decodeStream(first, null, bounds);
        } finally {
            first.close();
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, maxSide);
        Bitmap decoded;
        InputStream second = open(resolver, uri);
        try{
            decoded = BitmapFactory.decodeStream(second, null, options);
        } finally {
            second.close();
        }

        if(decoded == null){
            throw new IOException("Not an image");
        }

        return scaleAndRotate(decoded, maxSide, readRotation(resolver, uri));

    }

    public static Bitmap decodeBytes(byte[] data, int targetSide){
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, bounds);

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, targetSide);
        return BitmapFactory.decodeByteArray(data, 0, data.length, options);

    }

    public static byte[] toJPEG(Bitmap bitmap){
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out);
        return out.toByteArray();
    }

    public static Bitmap toGRAYSCALE(Bitmap source){
        Bitmap result = Bitmap.createBitmap(source.getWidth(), source.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        Paint paint = new Paint();
        ColorMatrix matrix = new ColorMatrix();
        matrix.setSaturation(0f);
        paint.setColorFilter(new ColorMatrixColorFilter(matrix));
        canvas.drawBitmap(source, 0,0, paint);
        return result;
    }

    //SOME HELPER METHODS TO MAKE THIS GO SMOOTHER
    private static InputStream open(ContentResolver resolver, Uri uri) throws IOException {
        InputStream stream = resolver.openInputStream(uri);
        if (stream == null){
            throw new IOException("can't open image");
        }
        return stream;
    }


    private static int sampleSizeFor(int width, int height, int targetSide){
        int longest = Math.max(width, height);
        int sample = 1;
        while (longest / (sample * 2) >= targetSide){
            sample *= 2;
        }
        return sample;
    }

    private static int readRotation(ContentResolver resolver, Uri uri){
        InputStream stream = null;
        try{
            stream = open(resolver, uri);
            ExifInterface exif = new ExifInterface(stream);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90){
                return 90;
            }else if (orientation == ExifInterface.ORIENTATION_ROTATE_180){
                return 180;
            }else if (orientation == ExifInterface.ORIENTATION_ROTATE_270){
                return 270;
            }
            return 0;
        }catch (IOException e){
            return 0;
        } finally {
            if (stream != null){
                try {
                    stream.close();
                } catch (IOException ignored){

                }
            }
        }
    }

    private static Bitmap scaleAndRotate(Bitmap source, int maxSide, int rotationDegrees){
        int longest = Math.max(source.getWidth(), source.getHeight());
        float scale = 1f;

        if (longest > maxSide){
            scale = (float) maxSide / longest;
        }

        if (scale == 1f && rotationDegrees == 0){
            return source;
        }

        Matrix matrix = new Matrix();
        matrix.postScale(scale, scale);
        matrix.postRotate(rotationDegrees);
        Bitmap result = Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
        if (result != source){
            source.recycle();
        }
        return result;

    }






}
