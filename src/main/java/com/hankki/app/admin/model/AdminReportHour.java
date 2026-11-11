package com.hankki.app.admin.model;
import java.sql.Date;
import lombok.Data;

@Data
public class AdminReportHour {
    private Date eventDay;
    private int hourOfDay;
    private long total;
    private int level;
    private String dayLabel;
}
