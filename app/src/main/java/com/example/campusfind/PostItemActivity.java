package com.example.campusfind;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.campusfind.database.ItemDbHelper;
import com.example.campusfind.model.CampusItem;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Form screen to post or edit a Lost/Found item with Camera photo capture,
 * Gallery fallback, and GPS Location tagging.
 */
public class PostItemActivity extends AppCompatActivity {

    private ItemDbHelper dbHelper;

    private TextView tvHeader;
    private RadioGroup rgType;
    private TextInputEditText etTitle;
    private TextInputEditText etLocation;
    private TextInputEditText etContact;
    private TextInputEditText etDesc;
    private Spinner spinnerCategory;
    private TextView tvGpsStatus;
    private ImageView ivPreview;

    private String savedPhotoPath = "";
    private String gpsCoordinates = "";
    private int editingId = -1;
    private boolean currentClaimed = false;

    // Camera capture launcher (returns thumbnail Bitmap)
    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null
                        && result.getData().getExtras() != null) {
                    Bitmap bitmap = (Bitmap) result.getData().getExtras().get("data");
                    if (bitmap != null) {
                        saveBitmapToInternal(bitmap);
                        ivPreview.setImageBitmap(bitmap);
                        ivPreview.setVisibility(View.VISIBLE);
                    }
                }
            });

    // Gallery image picker fallback
    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    saveUriToInternal(uri);
                }
            });

    private final ActivityResultLauncher<String> cameraPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    openCamera();
                } else {
                    Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<String[]> locationPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), res -> {
                boolean fine = Boolean.TRUE.equals(res.get(Manifest.permission.ACCESS_FINE_LOCATION));
                boolean coarse = Boolean.TRUE.equals(res.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                if (fine || coarse) {
                    fetchGpsLocation();
                } else {
                    Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_item);

        dbHelper = new ItemDbHelper(this);

        tvHeader = findViewById(R.id.tvPostHeader);
        rgType = findViewById(R.id.rgPostType);
        etTitle = findViewById(R.id.etItemTitle);
        etLocation = findViewById(R.id.etItemLocation);
        etContact = findViewById(R.id.etContact);
        etDesc = findViewById(R.id.etDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        tvGpsStatus = findViewById(R.id.tvGpsStatus);
        ivPreview = findViewById(R.id.ivPhotoPreview);

        ImageButton btnBack = findViewById(R.id.btnPostBack);
        Button btnCamera = findViewById(R.id.btnTakePhoto);
        Button btnGallery = findViewById(R.id.btnPickGallery);
        Button btnGps = findViewById(R.id.btnGetGps);
        Button btnSubmit = findViewById(R.id.btnSubmitPost);

        ArrayAdapter<CharSequence> catAdapter = ArrayAdapter.createFromResource(
                this, R.array.item_categories, android.R.layout.simple_spinner_item);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(catAdapter);

        editingId = getIntent().getIntExtra("item_id", -1);
        if (editingId != -1) {
            loadForEdit(editingId, catAdapter, btnSubmit);
        }

        btnBack.setOnClickListener(v -> finish());

        btnCamera.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                cameraPermLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        btnGallery.setOnClickListener(v -> galleryLauncher.launch("image/*"));

        btnGps.setOnClickListener(v -> {
            boolean fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
            boolean coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
            if (fine || coarse) {
                fetchGpsLocation();
            } else {
                locationPermLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                });
            }
        });

        btnSubmit.setOnClickListener(v -> submitPost());
    }

    private void loadForEdit(int id, ArrayAdapter<CharSequence> catAdapter, Button btnSubmit) {
        CampusItem item = dbHelper.getItemById(id);
        if (item == null) {
            return;
        }
        tvHeader.setText(R.string.edit_post);
        btnSubmit.setText(R.string.update_post);

        etTitle.setText(item.getTitle());
        etLocation.setText(item.getLocation());
        etContact.setText(item.getContact());
        etDesc.setText(item.getDescription());
        currentClaimed = item.isClaimed();
        gpsCoordinates = item.getCoordinates() == null ? "" : item.getCoordinates();
        savedPhotoPath = item.getPhotoPath() == null ? "" : item.getPhotoPath();

        if ("Found".equalsIgnoreCase(item.getType())) {
            rgType.check(R.id.rbFound);
        } else {
            rgType.check(R.id.rbLost);
        }

        int pos = catAdapter.getPosition(item.getCategory());
        if (pos >= 0) {
            spinnerCategory.setSelection(pos);
        }

        if (!gpsCoordinates.isEmpty()) {
            tvGpsStatus.setText("GPS Attached: " + gpsCoordinates);
            tvGpsStatus.setVisibility(View.VISIBLE);
        }

        if (!savedPhotoPath.isEmpty()) {
            File f = new File(savedPhotoPath);
            if (f.exists()) {
                Bitmap b = BitmapFactory.decodeFile(f.getAbsolutePath());
                if (b != null) {
                    ivPreview.setImageBitmap(b);
                    ivPreview.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            cameraLauncher.launch(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No camera app available. Try Gallery.", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveBitmapToInternal(Bitmap bitmap) {
        try {
            File file = new File(getFilesDir(), "item_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos);
            fos.flush();
            fos.close();
            savedPhotoPath = file.getAbsolutePath();
        } catch (Exception e) {
            Toast.makeText(this, "Could not save photo", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveUriToInternal(Uri uri) {
        try {
            InputStream in = getContentResolver().openInputStream(uri);
            if (in == null) {
                return;
            }
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            in.close();
            if (bitmap != null) {
                saveBitmapToInternal(bitmap);
                ivPreview.setImageBitmap(bitmap);
                ivPreview.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Could not load selected image", Toast.LENGTH_SHORT).show();
        }
    }

    @SuppressLint("MissingPermission")
    private void fetchGpsLocation() {
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (lm == null) {
            return;
        }
        Location best = null;
        try {
            Location gps = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            Location net = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (gps != null) {
                best = gps;
            } else if (net != null) {
                best = net;
            }
        } catch (Exception ignored) {
        }

        if (best != null) {
            gpsCoordinates = String.format(Locale.getDefault(), "%.4f, %.4f",
                    best.getLatitude(), best.getLongitude());
            tvGpsStatus.setText("GPS Attached: " + gpsCoordinates);
            tvGpsStatus.setVisibility(View.VISIBLE);
            Toast.makeText(this, "GPS coordinates attached!", Toast.LENGTH_SHORT).show();
        } else {
            tvGpsStatus.setText("GPS unavailable (enter location manually)");
            tvGpsStatus.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Turn on GPS or type campus location manually.", Toast.LENGTH_SHORT).show();
        }
    }

    private void submitPost() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String location = etLocation.getText() != null ? etLocation.getText().toString().trim() : "";
        String contact = etContact.getText() != null ? etContact.getText().toString().trim() : "";
        String desc = etDesc.getText() != null ? etDesc.getText().toString().trim() : "";
        String category = spinnerCategory.getSelectedItem().toString();
        String type = rgType.getCheckedRadioButtonId() == R.id.rbFound ? "Found" : "Lost";

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Enter item name");
            etTitle.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(location)) {
            etLocation.setError("Enter where it was lost/found");
            etLocation.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(contact)) {
            etContact.setError("Enter contact phone or email");
            etContact.requestFocus();
            return;
        }

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        if (editingId == -1) {
            CampusItem item = new CampusItem(title, type, category, location, gpsCoordinates,
                    today, contact, desc, savedPhotoPath, false, true);
            dbHelper.addItem(item);
            Toast.makeText(this, "Posted to Campus Board!", Toast.LENGTH_SHORT).show();
        } else {
            CampusItem item = new CampusItem(editingId, title, type, category, location, gpsCoordinates,
                    today, contact, desc, savedPhotoPath, currentClaimed, true);
            dbHelper.updateItem(item);
            Toast.makeText(this, "Post updated!", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
