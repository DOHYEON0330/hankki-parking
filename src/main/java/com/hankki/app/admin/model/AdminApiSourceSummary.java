package com.hankki.app.admin.model;
import java.sql.Timestamp;
import lombok.Data;

@Data
public class AdminApiSourceSummary {
    private String sourceType;
    private long facilities;
    private long todayFacilities;
    private Timestamp lastCreatedAt;
    public String getLabel() {return "RESTAURANT_API".equals(sourceType)?"식당 기본정보":"주차장 기본정보";}
}
