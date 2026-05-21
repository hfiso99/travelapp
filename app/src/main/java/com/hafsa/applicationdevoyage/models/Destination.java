package com.hafsa.applicationdevoyage.models;

public class Destination {

    private int id;
    private String name;
    private String country;
    private String description;
    private String imageUrl;
    private double latitude;
    private double longitude;
    private String category;
    private double rating;
    private String bestSeason;
    private double distanceKm;

    public Destination() {}

    public Destination(int id, String name, String country, String description,
                       String imageUrl, double latitude, double longitude,
                       String category, double rating, String bestSeason) {
        this.id          = id;
        this.name        = name;
        this.country     = country;
        this.description = description;
        this.imageUrl    = imageUrl;
        this.latitude    = latitude;
        this.longitude   = longitude;
        this.category    = category;
        this.rating      = rating;
        this.bestSeason  = bestSeason;
    }

    public int    getId()          { return id; }
    public void   setId(int id)    { this.id = id; }
    
    public String getName()        { return name; }
    public void   setName(String n) { this.name = n; }

    public String getCountry()     { return country; }
    public void   setCountry(String c) { this.country = c; }

    public String getDescription() { return description; }
    public void   setDescription(String d) { this.description = d; }

    public String getImageUrl()    { return imageUrl; }
    public void   setImageUrl(String i) { this.imageUrl = i; }

    public double getLatitude()    { return latitude; }
    public void   setLatitude(double l) { this.latitude = l; }

    public double getLongitude()   { return longitude; }
    public void   setLongitude(double l) { this.longitude = l; }

    public String getCategory()    { return category; }
    public void   setCategory(String c) { this.category = c; }

    public double getRating()      { return rating; }
    public void   setRating(double r) { this.rating = r; }

    public String getBestSeason()  { return bestSeason; }
    public void   setBestSeason(String s) { this.bestSeason = s; }

    public double getDistanceKm()  { return distanceKm; }
    public void   setDistanceKm(double d) { this.distanceKm = d; }
}