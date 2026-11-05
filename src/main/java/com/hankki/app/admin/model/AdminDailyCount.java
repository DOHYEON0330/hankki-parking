package com.hankki.app.admin.model;

import java.sql.Date;
import lombok.Data;

@Data
public class AdminDailyCount {
    private Date dayDate;
    private long total;
    private int height;
}
