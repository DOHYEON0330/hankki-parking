package com.hankki.app.restaurant.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.restaurant.mapper.RestaurantMenuMapper;
import com.hankki.app.restaurant.mapper.RestaurantNewsMapper;
import com.hankki.app.restaurant.mapper.RestaurantPhotoMapper;
import com.hankki.app.restaurant.mapper.RestaurantPublicMapper;
import com.hankki.app.restaurant.model.RestaurantMenuDto;
import com.hankki.app.restaurant.model.RestaurantNewsDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RestaurantPublicService {	// 이용자 지도 식당 상세의 메뉴 · 소식 탭 (업체가 등록한 내용)

	static final int NEWS_LIMIT = 5;

	private final RestaurantPublicMapper publicMapper;
	private final RestaurantMenuMapper menuMapper;
	private final RestaurantNewsMapper newsMapper;
	private final RestaurantPhotoMapper photoMapper;

	/** {menus: [{name, price, description, photo}], news: [{title, content, date}], photos: [{url, caption}]}. 식당이 아니면 빈 목록 */
	public Map<String, Object> extras(Long facilityId) {
		List<Map<String, Object>> menus = new ArrayList<>();
		List<Map<String, Object>> news = new ArrayList<>();
		List<Map<String, Object>> photos = new ArrayList<>();
		Long restaurantId = facilityId == null ? null : publicMapper.findRestaurantId(facilityId);
		if (restaurantId != null) {
			String main = uploaded(photoMapper.findMainPhoto(facilityId));
			if (main != null) photos.add(photo(main, "대표 사진"));
			for (RestaurantMenuDto m : menuMapper.findMenus(restaurantId)) {
				Map<String, Object> row = new LinkedHashMap<>();
				row.put("name", m.getMenuName());
				row.put("price", m.getPrice());
				row.put("description", m.getDescription());
				String menuPhoto = uploaded(m.getFilePath());
				row.put("photo", menuPhoto);
				menus.add(row);
				if (menuPhoto != null) photos.add(photo(menuPhoto, m.getMenuName()));
			}
			for (RestaurantNewsDto n : newsMapper.findNews(restaurantId)) {
				if (news.size() >= NEWS_LIMIT) break;
				Map<String, Object> row = new LinkedHashMap<>();
				row.put("title", n.getTitle());
				row.put("content", n.getContent());
				row.put("date", n.getCreatedAt() == null ? null : new java.text.SimpleDateFormat("MM-dd").format(n.getCreatedAt()));
				news.add(row);
			}
		}
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("menus", menus);
		result.put("news", news);
		result.put("photos", photos);
		return result;
	}

	/** 업체가 올린 사진(/uploads/restaurants/...)만 내보낸다. 예전 자료의 다른 형식 주소는 화면에서 깨질 수 있어 뺀다 */
	private static String uploaded(String path) {
		return path != null && path.startsWith(RestaurantPhotoStorageService.PREFIX) ? path : null;
	}

	private static Map<String, Object> photo(String url, String caption) {
		Map<String, Object> row = new LinkedHashMap<>();
		row.put("url", url);
		row.put("caption", caption);
		return row;
	}

}
