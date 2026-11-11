package com.hankki.app.favorite.model;

import lombok.Data;

@Data
public class FacilityFavoriteDto {
	private Long facilityId;
	private String facilityType;
	private String facilityName;
	private String address;
}
