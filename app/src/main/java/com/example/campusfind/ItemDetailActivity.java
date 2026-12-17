package com.example.campusfind;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.campusfind.database.ItemDbHelper;
import com.example.campusfind.model.CampusItem;

import java.io.File;
import java.util.Locale;

/**
 * Item Details screen showing full photo, GPS location, contact info,
 * Claim/Reopen toggle, Call, Share, Edit, and Delete actions.
 */
public class ItemDetailActivity extends AppCompatActivity {

    private ItemDbHelper dbHelper;
    private int itemId;
    private CampusItem current;

    private ImageView ivPhoto;
    private TextView tvStatus;
    private TextView tvTitle;
    private TextView tvCategoryDate;
    private TextView tvLocation;
    private TextView tvCoords;
    private TextView tvContact;
    private TextView tvDesc;
    private Button btnClaim;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        dbHelper = new ItemDbHelper(this);
        itemId = getIntent().getIntExtra("item_id", -1);

        ivPhoto = findViewById(R.id.ivDetailPhoto);
        tvStatus = findViewById(R.id.tvDetailStatus);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvCategoryDate = findViewById(R.id.tvDetailCategoryDate);
        tvLocation = findViewById(R.id.tvDetailLocation);
        tvCoords = findViewById(R.id.tvDetailCoords);
        tvContact = findViewById(R.id.tvDetailContact);
        tvDesc = findViewById(R.id.tvDetailDesc);
        btnClaim = findViewById(R.id.btnClaimToggle);

        ImageButton btnBack = findViewById(R.id.btnDetailBack);
        Button btnCall = findViewById(R.id.btnContactCall);
        Button btnShare = findViewById(R.id.btnShareItem);
        Button btnEdit = findViewById(R.id.btnEditItem);
        Button btnDelete = findViewById(R.id.btnDeleteItem);

        btnBack.setOnClickListener(v -> finish());

        btnClaim.setOnClickListener(v -> {
            if (current != null) {
                boolean next = !current.isClaimed();
                dbHelper.setClaimedStatus(itemId, next);
                Toast.makeText(this, next ? "Marked as Claimed!" : "Post reopened", Toast.LENGTH_SHORT).show();
                loadDetails();
            }
        });

        btnCall.setOnClickListener(v -> {
            if (current != null) {
                Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + current.getContact()));
                startActivity(dial);
            }
        });

        btnShare.setOnClickListener(v -> shareItem());

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(ItemDetailActivity.this, PostItemActivity.class);
            intent.putExtra("item_id", itemId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Delete Post")
                        .setMessage("Remove this item from the campus board?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            dbHelper.deleteItem(itemId);
                            Toast.makeText(this, "Post deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDetails();
    }

    private void loadDetails() {
        current = dbHelper.getItemById(itemId);
        if (current == null) {
            Toast.makeText(this, "Item not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvTitle.setText(current.getTitle());
        tvCategoryDate.setText(String.format(Locale.getDefault(), "%s  •  Posted %s",
                current.getCategory(), current.getDate()));
        tvLocation.setText(current.getLocation());
        tvContact.setText(current.getContact());
        tvDesc.setText(current.getDescription() == null || current.getDescription().isEmpty()
                ? "No description provided." : current.getDescription());

        if (current.getCoordinates() != null && !current.getCoordinates().isEmpty()) {
            tvCoords.setText("GPS: " + current.getCoordinates());
            tvCoords.setVisibility(View.VISIBLE);
        } else {
            tvCoords.setVisibility(View.GONE);
        }

        tvStatus.setText(current.getDisplayStatus());
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(20f);
        if (current.isClaimed()) {
            bg.setColor(Color.parseColor("#607D8B"));
        } else if ("Found".equalsIgnoreCase(current.getType())) {
            bg.setColor(Color.parseColor("#2E7D32"));
        } else {
            bg.setColor(Color.parseColor("#C62828"));
        }
        tvStatus.setBackground(bg);

        btnClaim.setText(current.isClaimed() ? "Reopen Post" : "Mark as Claimed");

        String photo = current.getPhotoPath();
        if (photo != null && !photo.isEmpty() && new File(photo).exists()) {
            Bitmap b = BitmapFactory.decodeFile(photo);
            if (b != null) {
                ivPhoto.setImageBitmap(b);
                ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                ivPhoto.setPadding(0, 0, 0, 0);
            }
        }
    }

    private void shareItem() {
        if (current == null) {
            return;
        }
        String text = String.format(Locale.getDefault(),
                "[%s] %s\nCategory: %s\nLocation: %s\nContact: %s\nDetails: %s",
                current.getDisplayStatus(),
                current.getTitle(),
                current.getCategory(),
                current.getLocation(),
                current.getContact(),
                current.getDescription());
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(share, "Share Campus Post"));
    }
}
