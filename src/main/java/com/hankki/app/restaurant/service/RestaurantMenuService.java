package com.hankki.app.restaurant.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.common.OracleVarchar;
import com.hankki.app.restaurant.mapper.RestaurantMenuMapper;
import com.hankki.app.restaurant.model.RestaurantMenuDto;
import com.hankki.app.restaurant.model.RestaurantMenuForm;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RestaurantMenuService {	// 음식점 업체의 메뉴 등록 · 수정 · 삭제 · 순서 (F-27-02)

	static final int NAME_BYTES = 100;			// tblRestaurantMenu.menu_name VARCHAR2(100)
	static final int DESCRIPTION_BYTES = 500;	// tblRestaurantMenu.description VARCHAR2(500)
	static final long MAX_PRICE = 999_999_999_999L;	// price NUMBER(12)

	private final RestaurantMenuMapper mapper;
	private final RestaurantPhotoService photos;	// 메뉴 사진도 메뉴 저장과 같은 트랜잭션에서 저장한다 (실패하면 메뉴도 저장되지 않음)

	public List<RestaurantMenuDto> menus(RestaurantOwnerDto owner) {
		if (owner.getRestaurantId() == null) return List.of();
		return mapper.findMenus(owner.getRestaurantId());
	}

	public RestaurantMenuDto menu(RestaurantOwnerDto owner, Long menuId) {	// 다른 식당 메뉴 번호면 null
		if (owner.getRestaurantId() == null || menuId == null) return null;
		return mapper.findMenu(owner.getRestaurantId(), menuId);
	}

	@Transactional
	public void create(RestaurantOwnerDto owner, RestaurantMenuForm form) {
		RestaurantMenuDto menu = checked(owner, form);
		mapper.lockRestaurant(owner.getRestaurantId());	// 동시에 두 메뉴를 넣어도 순서 번호가 겹치지 않게 한다
		changed(mapper.insertMenu(menu));
		photos.applyMenuPhoto(owner, menu.getMenuId(), form.getPhoto(), false);
	}

	@Transactional
	public void update(RestaurantOwnerDto owner, Long menuId, RestaurantMenuForm form) {
		RestaurantMenuDto menu = checked(owner, form);
		menu.setMenuId(menuId);
		changed(mapper.updateMenu(menu));
		photos.applyMenuPhoto(owner, menuId, form.getPhoto(), form.isRemovePhoto());
	}

	@Transactional
	public void delete(RestaurantOwnerDto owner, Long menuId) {
		requireRestaurant(owner);
		changed(mapper.disableMenu(owner.getRestaurantId(), menuId, owner.getMemberId()));
	}

	@Transactional
	public boolean move(RestaurantOwnerDto owner, Long menuId, String direction) {	// 위 · 아래로 한 칸. 끝에서 더 못 가면 false
		requireRestaurant(owner);
		if (!"up".equals(direction) && !"down".equals(direction)) throw new IllegalArgumentException("순서를 바꿀 방향이 올바르지 않아요.");
		mapper.lockRestaurant(owner.getRestaurantId());
		List<RestaurantMenuDto> menus = new ArrayList<>(mapper.findMenus(owner.getRestaurantId()));
		int from = -1;
		for (int i = 0; i < menus.size(); i++) {
			if (menus.get(i).getMenuId().equals(menuId)) from = i;
		}
		if (from < 0) throw new IllegalStateException("이미 삭제했거나 없는 메뉴예요. 화면을 새로 열어 주세요.");
		int to = "up".equals(direction) ? from - 1 : from + 1;
		if (to < 0 || to >= menus.size()) return false;
		menus.add(to, menus.remove(from));
		for (int i = 0; i < menus.size(); i++) {	// 예전 데이터의 겹친 순서도 1부터 다시 매긴다
			RestaurantMenuDto row = menus.get(i);
			if (row.getSortOrder() == null || row.getSortOrder() != i + 1) {
				changed(mapper.updateSortOrder(owner.getRestaurantId(), row.getMenuId(), i + 1, owner.getMemberId()));
			}
		}
		return true;
	}

	private RestaurantMenuDto checked(RestaurantOwnerDto owner, RestaurantMenuForm form) {	// 화면을 거치지 않은 요청도 서버에서 다시 확인한다
		requireRestaurant(owner);
		String name = form.getMenuName() == null ? "" : form.getMenuName().strip();
		if (name.isEmpty() || !OracleVarchar.fitsUtf8Bytes(name, NAME_BYTES))
			throw new IllegalArgumentException("메뉴명을 1~" + NAME_BYTES + "바이트로 입력해 주세요. 한글은 글자당 3바이트예요.");
		String description = form.getDescription() == null ? "" : form.getDescription().strip();
		if (!description.isEmpty() && !OracleVarchar.fitsUtf8Bytes(description, DESCRIPTION_BYTES))
			throw new IllegalArgumentException("설명은 " + DESCRIPTION_BYTES + "바이트까지 쓸 수 있어요. 한글은 글자당 3바이트예요.");

		RestaurantMenuDto menu = new RestaurantMenuDto();
		menu.setRestaurantId(owner.getRestaurantId());
		menu.setMenuName(name);
		menu.setPrice(price(form.getPrice()));
		menu.setDescription(description.isEmpty() ? null : description);
		menu.setMemberId(owner.getMemberId());
		return menu;
	}

	static Long price(String value) {	// 빈칸은 가격 모름(null). 9,500처럼 쉼표를 넣어도 받는다
		String text = value == null ? "" : value.replace(",", "").strip();
		if (text.isEmpty()) return null;
		if (!text.matches("\\d{1,12}")) throw new IllegalArgumentException("가격은 0 이상의 숫자로 입력하거나 비워 두세요.");
		long price = Long.parseLong(text);
		if (price > MAX_PRICE) throw new IllegalArgumentException("가격이 너무 커요.");
		return price;
	}

	private static void requireRestaurant(RestaurantOwnerDto owner) {
		if (owner == null || owner.getRestaurantId() == null)
			throw new IllegalStateException("식당 상세 정보가 아직 없어 메뉴를 저장할 수 없어요. 서비스 관리자에게 문의해 주세요.");
	}

	private static void changed(int rows) {
		if (rows != 1) throw new IllegalStateException("이미 삭제했거나 없는 메뉴예요. 화면을 새로 열어 주세요.");
	}

}
