package com.example.campusfind.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.campusfind.model.CampusItem;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite database helper managing Lost & Found campus posts.
 */
public class ItemDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "campus_find.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_ITEMS = "campus_items";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_TYPE = "type";
    public static final String COL_CATEGORY = "category";
    public static final String COL_LOCATION = "location";
    public static final String COL_COORDS = "coordinates";
    public static final String COL_DATE = "date";
    public static final String COL_CONTACT = "contact";
    public static final String COL_DESC = "description";
    public static final String COL_PHOTO = "photo_path";
    public static final String COL_CLAIMED = "claimed";
    public static final String COL_MY_POST = "my_post";

    public ItemDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_ITEMS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_TYPE + " TEXT NOT NULL, "
                + COL_CATEGORY + " TEXT NOT NULL, "
                + COL_LOCATION + " TEXT NOT NULL, "
                + COL_COORDS + " TEXT, "
                + COL_DATE + " TEXT NOT NULL, "
                + COL_CONTACT + " TEXT NOT NULL, "
                + COL_DESC + " TEXT, "
                + COL_PHOTO + " TEXT, "
                + COL_CLAIMED + " INTEGER NOT NULL DEFAULT 0, "
                + COL_MY_POST + " INTEGER NOT NULL DEFAULT 1)";
        db.execSQL(sql);

        // Starter sample posts so the RecyclerView feed is populated on first launch
        insertSample(db, "Blue Student ID Card", "Found", "ID Card", "Main Library Desk",
                "33.5973, 73.3890", "2026-12-17", "0300-1234567",
                "Found near the second-floor reading tables. Handed over to librarian.", 0, 0);
        insertSample(db, "White Type-C Charger", "Lost", "Electronics", "CS Block Lab 2",
                "", "2026-12-17", "0301-7654321",
                "65W fast charger left under seat row 3 after Mobile App Lab.", 0, 1);
        insertSample(db, "Honda Bike Keychain", "Found", "Keys", "Parking Lot B",
                "33.5968, 73.3901", "2026-12-16", "0333-9876543",
                "Black leather strap keychain with two silver keys.", 0, 0);
        insertSample(db, "Black Scientific Calculator", "Lost", "Books & Study", "Cafeteria Hall",
                "", "2026-12-15", "0312-4567890",
                "Casio fx-991EX with my initials on the back cover.", 1, 1);
    }

    private void insertSample(SQLiteDatabase db, String title, String type, String category,
                              String location, String coords, String date, String contact,
                              String desc, int claimed, int myPost) {
        ContentValues v = new ContentValues();
        v.put(COL_TITLE, title);
        v.put(COL_TYPE, type);
        v.put(COL_CATEGORY, category);
        v.put(COL_LOCATION, location);
        v.put(COL_COORDS, coords);
        v.put(COL_DATE, date);
        v.put(COL_CONTACT, contact);
        v.put(COL_DESC, desc);
        v.put(COL_PHOTO, "");
        v.put(COL_CLAIMED, claimed);
        v.put(COL_MY_POST, myPost);
        db.insert(TABLE_ITEMS, null, v);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        onCreate(db);
    }

    public long addItem(CampusItem item) {
        return getWritableDatabase().insert(TABLE_ITEMS, null, toValues(item));
    }

    public int updateItem(CampusItem item) {
        return getWritableDatabase().update(TABLE_ITEMS, toValues(item),
                COL_ID + " = ?", new String[]{String.valueOf(item.getId())});
    }

    public int setClaimedStatus(int id, boolean claimed) {
        ContentValues v = new ContentValues();
        v.put(COL_CLAIMED, claimed ? 1 : 0);
        return getWritableDatabase().update(TABLE_ITEMS, v,
                COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int deleteItem(int id) {
        return getWritableDatabase().delete(TABLE_ITEMS,
                COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int deleteClaimedItems() {
        return getWritableDatabase().delete(TABLE_ITEMS,
                COL_CLAIMED + " = ?", new String[]{"1"});
    }

    public CampusItem getItemById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_ITEMS, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        CampusItem item = null;
        if (c != null) {
            if (c.moveToFirst()) {
                item = fromCursor(c);
            }
            c.close();
        }
        return item;
    }

    public List<CampusItem> getItems(String filter, String query) {
        List<CampusItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        List<String> whereParts = new ArrayList<>();
        List<String> args = new ArrayList<>();

        if ("Lost".equalsIgnoreCase(filter)) {
            whereParts.add(COL_TYPE + " = ? AND " + COL_CLAIMED + " = 0");
            args.add("Lost");
        } else if ("Found".equalsIgnoreCase(filter)) {
            whereParts.add(COL_TYPE + " = ? AND " + COL_CLAIMED + " = 0");
            args.add("Found");
        } else if ("Claimed".equalsIgnoreCase(filter)) {
            whereParts.add(COL_CLAIMED + " = 1");
        }

        if (query != null && !query.trim().isEmpty()) {
            whereParts.add("(" + COL_TITLE + " LIKE ? OR " + COL_LOCATION + " LIKE ? OR " + COL_CATEGORY + " LIKE ?)");
            String like = "%" + query.trim() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }

        String selection = whereParts.isEmpty() ? null : android.text.TextUtils.join(" AND ", whereParts);
        String[] selectionArgs = args.isEmpty() ? null : args.toArray(new String[0]);

        Cursor c = db.query(TABLE_ITEMS, null, selection, selectionArgs,
                null, null, COL_ID + " DESC");
        if (c != null) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
            c.close();
        }
        return list;
    }

    public List<CampusItem> getMyPosts() {
        List<CampusItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_ITEMS, null, COL_MY_POST + " = 1",
                null, null, null, COL_ID + " DESC");
        if (c != null) {
            while (c.moveToNext()) {
                list.add(fromCursor(c));
            }
            c.close();
        }
        return list;
    }

    private ContentValues toValues(CampusItem item) {
        ContentValues v = new ContentValues();
        v.put(COL_TITLE, item.getTitle());
        v.put(COL_TYPE, item.getType());
        v.put(COL_CATEGORY, item.getCategory());
        v.put(COL_LOCATION, item.getLocation());
        v.put(COL_COORDS, item.getCoordinates());
        v.put(COL_DATE, item.getDate());
        v.put(COL_CONTACT, item.getContact());
        v.put(COL_DESC, item.getDescription());
        v.put(COL_PHOTO, item.getPhotoPath());
        v.put(COL_CLAIMED, item.isClaimed() ? 1 : 0);
        v.put(COL_MY_POST, item.isMyPost() ? 1 : 0);
        return v;
    }

    private CampusItem fromCursor(Cursor c) {
        return new CampusItem(
                c.getInt(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_TITLE)),
                c.getString(c.getColumnIndexOrThrow(COL_TYPE)),
                c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                c.getString(c.getColumnIndexOrThrow(COL_LOCATION)),
                c.getString(c.getColumnIndexOrThrow(COL_COORDS)),
                c.getString(c.getColumnIndexOrThrow(COL_DATE)),
                c.getString(c.getColumnIndexOrThrow(COL_CONTACT)),
                c.getString(c.getColumnIndexOrThrow(COL_DESC)),
                c.getString(c.getColumnIndexOrThrow(COL_PHOTO)),
                c.getInt(c.getColumnIndexOrThrow(COL_CLAIMED)) == 1,
                c.getInt(c.getColumnIndexOrThrow(COL_MY_POST)) == 1
        );
    }
}
