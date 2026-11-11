package com.hankki.app.business.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class FacilityViewPathCountDto {
    private long map;
    private long nearby;
    private long search;
    private long etc;
}
