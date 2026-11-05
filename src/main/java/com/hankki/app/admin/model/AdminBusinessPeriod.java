package com.hankki.app.admin.model;
import java.sql.Date;
import lombok.Data;

@Data
public class AdminBusinessPeriod {
    private Date periodStart;
    private long approvals;
    private long revocations;
    private int approvalHeight;
    private int revocationHeight;
}
