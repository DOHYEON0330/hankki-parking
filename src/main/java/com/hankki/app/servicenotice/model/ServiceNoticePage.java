package com.hankki.app.servicenotice.model;

import java.util.List;
import lombok.Value;

@Value
public class ServiceNoticePage {
    List<ServiceNoticeDto> notices;
    long total;
    int page;
    int totalPages;
}
