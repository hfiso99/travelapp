package com.hafsa.applicationdevoyage.activities;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.hafsa.applicationdevoyage.R;
import com.hafsa.applicationdevoyage.models.Destination;
import com.hafsa.applicationdevoyage.models.DestinationRepository;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DestinationDetailActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int PERMISSION_REQUEST_CODE = 200;

    private String currentPhotoPath;
    private int destinationId;
    private ImageView ivSouvenir;
    private View cardSouvenir, tvSouvenirLabel;
    private Destination currentDest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_destination_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        destinationId = getIntent().getIntExtra("destination_id", -1);
        currentDest = DestinationRepository.getInstance(this).getById(destinationId);

        if (currentDest == null) {
            finish();
            return;
        }

        initViews();
        loadData();
        loadSavedSouvenir();
    }

    private void initViews() {
        ivSouvenir = findViewById(R.id.iv_souvenir);
        cardSouvenir = findViewById(R.id.card_souvenir);
        tvSouvenirLabel = findViewById(R.id.tv_souvenir_label);

        findViewById(R.id.btn_detail_map).setOnClickListener(v -> {
            Intent intent = new Intent(this, MapActivity.class);
            intent.putExtra("destination_id", currentDest.getId());
            startActivity(intent);
        });

        findViewById(R.id.btn_detail_chat).setOnClickListener(v -> {
            Intent intent = new Intent(this, ChatBotActivity.class);
            intent.putExtra("destination_name", currentDest.getName());
            startActivity(intent);
        });

        findViewById(R.id.btn_take_photo).setOnClickListener(v -> checkPermissionAndTakePhoto());
        cardSouvenir.setOnClickListener(v -> shareSouvenir());
    }

    private void loadData() {
        TextView tvName     = findViewById(R.id.tv_detail_name);
        TextView tvCountry  = findViewById(R.id.tv_detail_country);
        TextView tvCategory = findViewById(R.id.tv_detail_category);
        TextView tvRating   = findViewById(R.id.tv_detail_rating);
        TextView tvSeason   = findViewById(R.id.tv_detail_season);
        TextView tvDesc     = findViewById(R.id.tv_detail_description);
        ImageView ivImage   = findViewById(R.id.iv_detail_image);

        tvName.setText(currentDest.getName());
        tvCountry.setText(currentDest.getCountry());
        tvCategory.setText(currentDest.getCategory());
        
        // Utilisation des chaînes formatées pour un look "Pro"
        tvRating.setText(String.format(Locale.getDefault(), "%.1f", currentDest.getRating()));
        tvSeason.setText(currentDest.getBestSeason());
        tvDesc.setText(currentDest.getDescription());

        if (currentDest.getImageUrl() != null && !currentDest.getImageUrl().isEmpty()) {
            Glide.with(this)
                .load(currentDest.getImageUrl())
                .placeholder(R.drawable.bg_travel_gradient)
                .centerCrop()
                .into(ivImage);
        }
    }

    private void shareSouvenir() {
        SharedPreferences prefs = getSharedPreferences("Souvenirs", MODE_PRIVATE);
        String path = prefs.getString("souvenir_" + destinationId, null);
        if (path == null) return;

        File photoFile = new File(path);
        Uri contentUri = FileProvider.getUriForFile(this, "com.hafsa.applicationdevoyage.fileprovider", photoFile);

        Intent shareIntent = new Intent();
        shareIntent.setAction(Intent.ACTION_SEND);
        shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
        shareIntent.setType("image/jpeg");
        shareIntent.putExtra(Intent.EXTRA_TEXT, String.format(getString(R.string.msg_share_title), currentDest.getName()));
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.btn_share_souvenir)));
    }

    private void checkPermissionAndTakePhoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CODE);
        } else {
            dispatchTakePictureIntent();
        }
    }

    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try { photoFile = createImageFile(); } catch (IOException ex) { }
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this, "com.hafsa.applicationdevoyage.fileprovider", photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            }
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        File image = File.createTempFile("SOUVENIR_" + destinationId + "_" + timeStamp + "_", ".jpg", getExternalFilesDir(Environment.DIRECTORY_PICTURES));
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            saveSouvenirPath(currentPhotoPath);
            displaySouvenir(currentPhotoPath);
            Toast.makeText(this, getString(R.string.msg_photo_saved), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveSouvenirPath(String path) {
        getSharedPreferences("Souvenirs", MODE_PRIVATE).edit().putString("souvenir_" + destinationId, path).apply();
    }

    private void loadSavedSouvenir() {
        String savedPath = getSharedPreferences("Souvenirs", MODE_PRIVATE).getString("souvenir_" + destinationId, null);
        if (savedPath != null && new File(savedPath).exists()) { displaySouvenir(savedPath); }
    }

    private void displaySouvenir(String path) {
        tvSouvenirLabel.setVisibility(View.VISIBLE);
        cardSouvenir.setVisibility(View.VISIBLE);
        Glide.with(this).load(new File(path)).into(ivSouvenir);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            dispatchTakePictureIntent();
        }
    }
}
