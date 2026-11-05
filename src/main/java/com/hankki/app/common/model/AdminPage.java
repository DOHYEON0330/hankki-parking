package com.hankki.app.common.model;

import java.util.List;
import lombok.Value;

@Value
public class AdminPage<T> {
    List<T> rows;
    long total;
    int page;
    int totalPages;
}
