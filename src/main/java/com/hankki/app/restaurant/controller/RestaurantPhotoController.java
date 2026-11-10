package com.hankki.app.restaurant.controller;

import javax.servlet.http.HttpSession;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantMenuService;
import com.hankki.app.restaurant.service.RestaurantOwnerService;
import com.hankki.app.restaurant.service.RestaurantPhotoService;

import java.util.concurrent.TimeUnit;

@Controller
public class RestaurantPhotoController extends RestaurantOwnerSupport {	// 내 식당 > 사진 관리 (F-26-03) · 이용자 화면의 식당 사진 주소

	private static final String PHOTOS = BASE + "/photos";

	private final RestaurantPhotoService photoService;
	private final RestaurantMenuService menuService;

	public RestaurantPhotoController(RestaurantOwnerService ownerService, RestaurantPhotoService photoService, RestaurantMenuService menuService) {
		super(ownerService);
		this.photoService = photoService;
		this.menuService = menuService;
	}

	@GetMapping(BASE + "/photos")
	public String photos(HttpSession session, Model model) {
		RestaurantOwnerDto owner = page(session, model, "photos");
		model.addAttribute("menuList", menuService.menus(owner));	// 메뉴 사진 현황
		return "business/restaurant/photos";
	}

	@PostMapping(BASE + "/photos/main")
	public String replaceMain(@RequestParam(required = false) MultipartFile photo, HttpSession session, RedirectAttributes redirect) {
		RestaurantOwnerDto owner = owner(session);
		try {
			photoService.replaceMain(owner, photo);
			redirect.addFlashAttribute("flash", "대표 사진을 저장했어요. 식당 상세에 바로 보여요.");
		} catch (IllegalArgumentException | IllegalStateException e) {
			redirect.addFlashAttribute("photoError", e.getMessage());	// 저장에 실패하면 예전 사진이 그대로다
		}
		return "redirect:" + PHOTOS;
	}

	@PostMapping(BASE + "/photos/main/delete")
	public String removeMain(HttpSession session, RedirectAttributes redirect) {
		RestaurantOwnerDto owner = owner(session);
		try {
			redirect.addFlashAttribute("flash", photoService.removeMain(owner) ? "대표 사진을 뺐어요." : "뺄 대표 사진이 없어요.");
		} catch (IllegalStateException e) {
			redirect.addFlashAttribute("photoError", e.getMessage());
		}
		return "redirect:" + PHOTOS;
	}

	/** 이용자 · 업체 화면 공통 사진 주소. 사용 중인 식당의 대표 사진이나 사용 중인 메뉴의 사진만 보여 준다 */
	@GetMapping("/uploads/restaurants/{fileName:.+}")
	public ResponseEntity<Resource> photo(@PathVariable String fileName) {
		Resource image = photoService.visible(fileName);
		if (image == null) return ResponseEntity.notFound().build();
		MediaType type = fileName.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
		return ResponseEntity.ok().contentType(type)
				.cacheControl(CacheControl.maxAge(10, TimeUnit.MINUTES).cachePublic())	// 주소마다 내용이 바뀌지 않는다. 뺀 사진은 길어야 10분 뒤 사라진다
				.body(image);
	}

}
