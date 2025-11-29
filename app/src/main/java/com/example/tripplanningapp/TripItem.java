package com.example.tripplanningapp;

public class TripItem {

    private String title;
    private String destination;
    private String date;
    private float budget;
    private String travelMode; // "Car", "Bus", "Plane"
    private boolean needHotel;
    private boolean important;

    public TripItem(String title, String destination, String date,
                    float budget, String travelMode,
                    boolean needHotel, boolean important) {
        this.title = title;
        this.destination = destination;
        this.date = date;
        this.budget = budget;
        this.travelMode = travelMode;
        this.needHotel = needHotel;
        this.important = important;
    }

    // Getters
    public String getTitle() {
        return title;
    }

    public String getDestination() {
        return destination;
    }

    public String getDate() {
        return date;
    }

    public float getBudget() {
        return budget;
    }

    public String getTravelMode() {
        return travelMode;
    }

    public boolean isNeedHotel() {
        return needHotel;
    }

    public boolean isImportant() {
        return important;
    }


    public String toStorageString() {

        return title + ";;" + destination + ";;" + date + ";;"
                + budget + ";;" + travelMode + ";;"
                + needHotel + ";;" + important;
    }


    public static TripItem fromStorageString(String data) {
        if (data == null) return null;
        String[] parts = data.split(";;");
        if (parts.length != 7) return null;

        String title = parts[0];
        String destination = parts[1];
        String date = parts[2];
        float budget = Float.parseFloat(parts[3]);
        String travelMode = parts[4];
        boolean needHotel = Boolean.parseBoolean(parts[5]);
        boolean important = Boolean.parseBoolean(parts[6]);

        return new TripItem(title, destination, date, budget, travelMode, needHotel, important);
    }
}
