package com.example.campusfind;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusfind.adapter.CampusItemAdapter;
import com.example.campusfind.database.ItemDbHelper;
import com.example.campusfind.model.CampusItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * My Posts screen showing summary stats and RecyclerView of posts created by the user.
 */
public class MyPostsActivity extends AppCompatActivity {

    private ItemDbHelper dbHelper;
    private CampusItemAdapter adapter;
    private TextView tvStats;
    private TextView tvEmpty;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_posts);

        dbHelper = new ItemDbHelper(this);

        ImageButton btnBack = findViewById(R.id.btnMyPostsBack);
        tvStats = findViewById(R.id.tvMyPostsStats);
        tvEmpty = findViewById(R.id.tvEmptyMyPosts);
        recyclerView = findViewById(R.id.recyclerMyPosts);
        Button btnClearClaimed = findViewById(R.id.btnClearClaimed);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CampusItemAdapter(this, new ArrayList<>(), item -> {
            Intent intent = new Intent(MyPostsActivity.this, ItemDetailActivity.class);
            intent.putExtra("item_id", item.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        btnClearClaimed.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Remove Claimed Items")
                        .setMessage("Delete all claimed posts from the board?")
                        .setPositiveButton("Clear", (dialog, which) -> {
                            int count = dbHelper.deleteClaimedItems();
                            Toast.makeText(this, "Removed " + count + " claimed item(s)", Toast.LENGTH_SHORT).show();
                            loadMyPosts();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyPosts();
    }

    private void loadMyPosts() {
        List<CampusItem> myPosts = dbHelper.getMyPosts();
        adapter.updateList(myPosts);

        int active = 0;
        int claimed = 0;
        for (CampusItem item : myPosts) {
            if (item.isClaimed()) {
                claimed++;
            } else {
                active++;
            }
        }
        tvStats.setText(String.format(Locale.getDefault(),
                "My Posts: %d  •  Active: %d  •  Claimed: %d",
                myPosts.size(), active, claimed));

        tvEmpty.setVisibility(myPosts.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(myPosts.isEmpty() ? View.GONE : View.VISIBLE);
    }
}
