package com.hankki.app.restaurant.controller;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.hankki.app.chat.model.ChatRoomDto;
import com.hankki.app.chat.service.ChatRoomService;
import com.hankki.app.restaurant.mapper.RestaurantChatMapper;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantOwnerService;

@Controller
@RequestMapping("/business/restaurant")
public class RestaurantChatController extends RestaurantOwnerSupport {	// 그룹톡 관리: 업체 화면 안에서 내 식당 방을 읽고 답한다
	// 대화 목록 · 보내기 · 실시간 · 제보 집계는 /chat/api 그룹톡 기능을 그대로 쓴다. 업체는 메시지를 숨기거나 지우지 못한다

	private final ChatRoomService chatRoomService;
	private final RestaurantChatMapper chatMapper;

	public RestaurantChatController(RestaurantOwnerService ownerService, ChatRoomService chatRoomService, RestaurantChatMapper chatMapper) {
		super(ownerService);
		this.chatRoomService = chatRoomService;
		this.chatMapper = chatMapper;
	}

	@GetMapping("/chat")
	public String chat(HttpSession session, Model model) {
		RestaurantOwnerDto owner = page(session, model, "chat");
		// 방은 요청 값이 아니라 세션의 담당 식당으로만 정한다. 방이 없으면 지도와 같은 방법으로 하나 만든다
		ChatRoomDto room = chatRoomService.findRoomByFacility(owner.getFacilityId());
		model.addAttribute("room", room);
		model.addAttribute("todayMessages", room == null ? 0 : chatMapper.countTodayMessages(room.getRoomId()));
		return "business/restaurant/chat";
	}

	@GetMapping("/chat/room")	// 예전 주소 (북마크 · 다른 화면의 링크)
	public String oldAddress() {
		return "redirect:/business/restaurant/chat";
	}

}
