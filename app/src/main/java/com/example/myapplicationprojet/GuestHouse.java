package com.example.myapplicationprojet;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "guest_houses")
public class GuestHouse {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private String region;
    private String city;
    private double price;
    private float rating;
    private String phone;
    private String website;
    private String facebook;
    private String instagram;
    private String description;
    private String imageUrl;
    private double latitude;
    private double longitude;
    private boolean isFavorite;

    public GuestHouse(String name, String region, String city, double price, float rating, 
                      String phone, String website, String facebook, String instagram, 
                      String description, String imageUrl, double latitude, double longitude) {
        this.name = name;
        this.region = region;
        this.city = city;
        this.price = price;
        this.rating = rating;
        this.phone = phone;
        this.website = website;
        this.facebook = facebook;
        this.instagram = instagram;
        this.description = description;
        this.imageUrl = imageUrl;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isFavorite = false;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getFacebook() { return facebook; }
    public void setFacebook(String facebook) { this.facebook = facebook; }
    public String getInstagram() { return instagram; }
    public void setInstagram(String instagram) { this.instagram = instagram; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}
