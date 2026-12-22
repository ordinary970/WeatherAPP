package com.wujiawei.weather.model;

/** 城市条目：来自 Geocoding 接口，M3 起也会作为 Room 的 city 表实体。 */
public class City {

    private final String name;      // 城市名，如"长沙"
    private final String admin1;    // 一级行政区，如"湖南省"，用于同名消歧
    private final String country;   // 国家或地区，如"中国"
    private final double latitude;
    private final double longitude;

    public City(String name, String admin1, String country, double latitude, double longitude) {
        this.name = name;
        this.admin1 = admin1;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() { return name; }
    public String getAdmin1() { return admin1; }
    public String getCountry() { return country; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    /** 列表页副标题："湖南省 · 中国"。 */
    public String getSubtitle() {
        return admin1 + " · " + country;
    }
}
