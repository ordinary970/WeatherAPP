package com.wujiawei.weather.model;

/**
 * 城市条目：来自 Geocoding 接口，M3 起也作为 Room 的 city 表实体来源。
 * M4 修复版：补 GeoNames id / 区县 admin2 / 国家或地区代码 / 人口，
 * 用于双查询去重、同名消歧排序和领土规范标注。
 */
public class City {

    private final long geoId;         // GeoNames id，双查询合并去重的键
    private final String name;        // 城市名，如"长沙"或"长沙市"
    private final String admin1;      // 一级行政区，如"湖南"
    private final String admin2;       // 二级行政区（区/县/市），消歧的关键字段
    private final String country;      // 国家或地区名，GeoNames 对 HK/MO/TW 可能缺省
    private final String countryCode;  // "CN"/"HK"/"MO"/"TW"/...
    private final double latitude;
    private final double longitude;
    private final long population;    // 人口，候选排序依据（越大越靠前）

    public City(long geoId, String name, String admin1, String admin2,
                String country, String countryCode,
                double latitude, double longitude, long population) {
        this.geoId = geoId;
        this.name = name;
        this.admin1 = admin1 == null ? "" : admin1;
        this.admin2 = admin2 == null ? "" : admin2;
        this.country = country == null ? "" : country;
        this.countryCode = countryCode == null ? "" : countryCode;
        this.latitude = latitude;
        this.longitude = longitude;
        this.population = population;
    }

    public long getGeoId() { return geoId; }
    public String getName() { return name; }
    public String getAdmin1() { return admin1; }
    public String getAdmin2() { return admin2; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public long getPopulation() { return population; }

    /**
     * 国家或地区显示名：GeoNames 对 HK/MO/TW 条目常缺 country 字段，
     * 按 ISO 代码补齐规范中文表述。
     */
    public String getCountryDisplay() {
        if (!country.isEmpty()) {
            return country;
        }
        switch (countryCode) {
            case "HK": return "中国香港";
            case "MO": return "中国澳门";
            case "TW": return "中国台湾";
            default: return "";
        }
    }

    /** 列表页副标题："湖南 · 长沙市 · 中国"（区县与城市同名时省略，避免"长沙 · 长沙 ·"）。 */
    public String getSubtitle() {
        StringBuilder sb = new StringBuilder();
        if (!admin1.isEmpty()) {
            sb.append(admin1);
        }
        if (!admin2.isEmpty()) {
            if (sb.length() > 0) {
                sb.append(" · ");
            }
            sb.append(admin2);
        }
        String countryDisplay = getCountryDisplay();
        if (!countryDisplay.isEmpty()) {
            if (sb.length() > 0) {
                sb.append(" · ");
            }
            sb.append(countryDisplay);
        }
        return sb.toString();
    }
}
