package com.example.project1_sd_2;

import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.json.JSONArray;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PhotoLibraryActivity extends AppCompatActivity {


    public static final String EXTRA_USER_ID = "extra_user_id";

    private static final int SPAN = 3;

    private static final int MAX_PHOTOS = 12;

    private int userId;

    private final List<PhotoObject> photos = new ArrayList<PhotoObject>();
    private PhotoGridAdapter adapter;

    private TextView title_view;

    private TextView status_view;

    private Button add_button;

    private boolean busy = false;

    //Image decoding and compression isn't allowed to run on the main thread
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private ActivityResultLauncher<PickVisualMediaRequest> pick_media;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_photo_library);

        userId = getIntent().getIntExtra(EXTRA_USER_ID, -1);
        if (userId == -1){
            finish();
            return;
        }

        title_view = findViewById(R.id.photo_lib_title);
        status_view = findViewById(R.id.photo_lib_status);
        add_button = findViewById(R.id.photo_lib_add_button);
        Button back_button = findViewById(R.id.photo_lib_back_button);
        RecyclerView grid = findViewById(R.id.photo_lib_grid);


        adapter = new PhotoGridAdapter(SPAN, new PhotoGridAdapter.OnPhotoClickListener() {
            @Override
            public void onPhotoClick(PhotoObject photo_object) {
                showViewer(photo_object);
            }
        });
        grid.setLayoutManager(new GridLayoutManager(this, SPAN));
        grid.setAdapter(adapter);

        //Google says this has to be registered "before the Activity starts"
        pick_media = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(),
                new ActivityResultCallback<Uri>() {
                    @Override
                    public void onActivityResult(Uri o) {
                        if (o != null){
                            handlePickedImage(o);
                    }
                }
        });

        back_button.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view){
                finish();
            }
        });

        add_button.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view){
                if (busy){
                    return;
                }
                if(photos.size() >= MAX_PHOTOS){
                   // Toast.makeText(this, "TOO MANY PHOTOS, YOU PHOTO-MANIAC. TOUCH SOME GRASS.", Toast.LENGTH_SHORT).show();
                    return;
                }
                pick_media.launch(new PickVisualMediaRequest.Builder().setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build());
            }
        });

        loadPhotos(); //similar to loadPins()!!!!!!!!!!

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


    }

    @Override
    protected void onDestroy(){
        super.onDestroy();
        executor.shutdownNow();
    }

    private void loadPhotos(){
        setBusy(true, "Cooking fresh photos from our computational server-oven...don't think too deep about the analogy please, it breaks down upon deep inspection");
        PhotoControls.list(getApplicationContext(), userId,
                new PhotoControls.Callback<JSONArray>(){
                    @Override
                    public void onSuccess(final JSONArray array){
                        executor.execute(new Runnable(){
                            @Override
                            public void run(){
                                final List<PhotoObject> parsed = PhotoControls.parse(array);
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (isFinishing() || isDestroyed()){
                                            return;
                                        }
                                        showPhotos(parsed);
                                    }
                                });
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        setBusy(false, message);
                    }
                });
    }

    private void showPhotos(List<PhotoObject> loaded){
        photos.clear();
        photos.addAll(loaded);
        adapter.setItems(photos);
        title_view.setText("PHOTO LIBRARY");
        setBusy(false, photos.isEmpty() ? "NO PHOTOS YET, ADD ONE ALREADY!" : null);
    }

    private void handlePickedImage(final Uri uri){
        setBusy(true, "SHRINKING");
        executor.execute((new Runnable(){
            @Override
            public void run(){
                try{
                    Bitmap bitmap = ImageUtilities.decodeFromUri(getContentResolver(), uri, ImageUtilities.MAX_SIDE);
                    final byte[] JPEG = ImageUtilities.toJPEG(bitmap);
                    bitmap.recycle();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!isFinishing()){
                                uploadNewPhoto(JPEG);
                            }
                        }
                    });
                }catch(IOException e){
                    failOnUi("couldn't read that one, sorry");
                } catch (OutOfMemoryError e){
                    failOnUi("ERROR: IMAGE IS TOO CHUNGUS");
                }
            }
        }));
    }

    private void uploadNewPhoto(byte[] JPEG){
        setBusy(true, "Uploading!");
        PhotoControls.upload(getApplicationContext(), userId, JPEG,
                new PhotoControls.Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        loadPhotos();
                    }

                    @Override
                    public void onError(String message) {
                      //  Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                        restoreStatus();
                    }
                });
    }

    private void showViewer(final PhotoObject photo_object){
        Bitmap big = ImageUtilities.decodeBytes(photo_object.data, ImageUtilities.MAX_SIDE);
        if (big == null){
            Toast.makeText(this, "couldn't open it, sorry", Toast.LENGTH_SHORT).show();
            return;
        }

        ImageView image_view = new ImageView(this);
        image_view.setAdjustViewBounds(true);
        image_view.setImageBitmap(big);

        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        FrameLayout box = new FrameLayout(this);
        box.setPadding(pad, pad, pad, 0);
        box.addView(image_view, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        new MaterialAlertDialogBuilder(this).setView(box).setPositiveButton("Close", null).setNegativeButton("Delete",
                new DialogInterface.OnClickListener(){
                    @Override
                    public void onClick(DialogInterface dialog, int which){
                        deletePhoto(photo_object);
                    }
                }).setNeutralButton("Black and White", new DialogInterface.OnClickListener(){
                    @Override
                    public void onClick(DialogInterface dialog, int which){
                        convertToBlackAndWhite(photo_object);
                    }
        }).show();

    }


    private void deletePhoto(PhotoObject photo_object){
        if (busy){
            return;
        }
        setBusy(true, "Deleting!");
        PhotoControls.delete(getApplicationContext(), photo_object.id,
                new PhotoControls.Callback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        loadPhotos();
                    }

                    @Override
                    public void onError(String message) {
                        restoreStatus();
                    }
                });

    }

    private void convertToBlackAndWhite(final PhotoObject photo){
        if (busy){
            return;
        }

        setBusy(true, "Converting to black and white!");
        executor.execute(new Runnable(){
            @Override
            public void run(){
                try{
                    Bitmap color = ImageUtilities.decodeBytes(photo.data, ImageUtilities.MAX_SIDE);
                    if (color == null){
                        failOnUi("Couldn't read that one, buck-o");
                        return;
                    }
                    Bitmap gray = ImageUtilities.toGRAYSCALE(color);
                    final byte[] JPEG = ImageUtilities.toJPEG(gray);
                    color.recycle();
                    gray.recycle();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!isFinishing()){
                                replacePhoto(photo, JPEG);
                            }
                        }
                    });
                }catch (OutOfMemoryError e){
                    failOnUi("NOT ENOUGH MEMORY");
                }
            }
        });
    }

    private void replacePhoto(final PhotoObject original, byte[] newJPEG) {
        setBusy(true, "Saving...");
        final android.content.Context appContext = getApplicationContext();

        PhotoControls.upload(appContext, userId, newJPEG, new PhotoControls.Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                PhotoControls.delete(appContext, original.id, new PhotoControls.Callback<Void>() {
                    @Override
                    public void onSuccess(Void deleted) {
                        loadPhotos();
                    }

                    @Override
                    public void onError(String message) {
                        //toast("Saved the new copy, but couldn't remove the original");
                        loadPhotos();
                    }
                });
            }

            @Override
            public void onError(String message) {
               // toast(message);
                restoreStatus();
            }
        });
    }

    // ALL THE HELPERS IM USING IN THIS FILE

    private void setBusy(boolean isBusy, String status){
        busy = isBusy;
        add_button.setEnabled(!isBusy);
        if (status == null){
            status_view.setVisibility(View.GONE);
        }else{
            status_view.setVisibility(View.VISIBLE);
            status_view.setText(status);
        }
    }

    private void restoreStatus(){
        if (photos.isEmpty()){
            setBusy(false, "No photos yet. Tap to add a photo!!!!!!!!");
        }else{
            setBusy(false, null);
        }
    }

    private void failOnUi(final String message){
        runOnUiThread(new Runnable(){
            @Override
            public void run(){
                if (isFinishing()){
                    return;
                }
               // Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                restoreStatus();
            }
        });
    }



}