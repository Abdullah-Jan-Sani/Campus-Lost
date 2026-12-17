package com.example.campusfind.model;

/**
 * Model class representing a Lost or Found campus item stored in SQLite.
 */
public class CampusItem {
    private int id;
    private String title;
    private String type;        // "Lost" or "Found"
    private String category;
    private String location;
    private String coordinates; // Optional GPS lat, lon string
    private String date;
    private String contact;
    private String description;
    private String photoPath;   // Local file path saved in app internal storage
    private boolean claimed;
    private boolean myPost;

    public CampusItem() {
    }

    public CampusItem(int id, String title, String type, String category,
                      String location, String coordinates, String date,
                      String contact, String description, String photoPath,
                      boolean claimed, boolean myPost) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.category = category;
        this.location = location;
        this.coordinates = coordinates;
        this.date = date;
        this.contact = contact;
        this.description = description;
        this.photoPath = photoPath;
        this.claimed = claimed;
        this.myPost = myPost;
    }

    public CampusItem(String title, String type, String category,
                      String location, String coordinates, String date,
                      String contact, String description, String photoPath,
                      boolean claimed, boolean myPost) {
        this.title = title;
        this.type = type;
        this.category = category;
        this.location = location;
        this.coordinates = coordinates;
        this.date = date;
        this.contact = contact;
        this.description = description;
        this.photoPath = photoPath;
        this.claimed = claimed;
        this.myPost = myPost;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCoordinates() { return coordinates; }
    public void setCoordinates(String coordinates) { this.coordinates = coordinates; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }

    public boolean isClaimed() { return claimed; }
    public void setClaimed(boolean claimed) { this.claimed = claimed; }

    public boolean isMyPost() { return myPost; }
    public void setMyPost(boolean myPost) { this.myPost = myPost; }

    public String getDisplayStatus() {
        return claimed ? "CLAIMED" : type.toUpperCase(java.util.Locale.getDefault());
    }
}
