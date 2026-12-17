package com.example.campusfind;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusfind.adapter.CampusItemAdapter;
import com.example.campusfind.database.ItemDbHelper;
import com.example.campusfind.model.CampusItem;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Campus Feed screen with search bar, Material Filter Chips (All/Lost/Found/Claimed),
 * Dark Mode toggle, and RecyclerView of item cards.
 */
public class MainActivity extends AppCompatActivity {

    private static final String PREFS = "campus_find_prefs";
    private static final String KEY_DARK = "dark_mode";

    private ItemDbHelper dbHelper;
    private CampusItemAdapter adapter;
    private RecyclerView recyclerView;
    private TextView tvEmpty;

    private String currentFilter = "All";
    private String currentQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        boolean dark = prefs.getBoolean(KEY_DARK, false);
        AppCompatDelegate.setDefaultNightMode(
                dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new ItemDbHelper(this);

        recyclerView = findViewById(R.id.recyclerFeed);
        tvEmpty = findViewById(R.id.tvEmptyFeed);
        EditText etSearch = findViewById(R.id.etSearch);
        ChipGroup chipGroup = findViewById(R.id.chipGroupFilter);
        ImageButton btnMyPosts = findViewById(R.id.btnMyPosts);
        ImageButton btnDarkMode = findViewById(R.id.btnToggleDark);
        FloatingActionButton fabPost = findViewById(R.id.fabPostItem);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CampusItemAdapter(this, new ArrayList<>(), item -> {
            Intent intent = new Intent(MainActivity.this, ItemDetailActivity.class);
            intent.putExtra("item_id", item.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        // Filter Chips
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                currentFilter = "All";
            } else {
                int id = checkedIds.get(0);
                if (id == R.id.chipLost) {
                    currentFilter = "Lost";
                } else if (id == R.id.chipFound) {
                    currentFilter = "Found";
                } else if (id == R.id.chipClaimed) {
                    currentFilter = "Claimed";
                } else {
                    currentFilter = "All";
                }
            }
            loadFeed();
        });

        // Search box
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s.toString();
                loadFeed();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnMyPosts.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MyPostsActivity.class)));

        btnDarkMode.setOnClickListener(v -> {
            boolean next = !prefs.getBoolean(KEY_DARK, false);
            prefs.edit().putBoolean(KEY_DARK, next).apply();
            AppCompatDelegate.setDefaultNightMode(
                    next ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        fabPost.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, PostItemActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFeed();
    }

    private void loadFeed() {
        List<CampusItem> list = dbHelper.getItems(currentFilter, currentQuery);
        adapter.updateList(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
    }
}
