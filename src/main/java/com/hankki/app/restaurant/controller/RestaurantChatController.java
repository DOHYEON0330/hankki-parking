package com.hankki.app.restaurant.controller;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.hankki.app.chat.model.ChatRoomDto;
import com.hankki.app.chat.service.ChatRoomService;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantOwnerService;

@Controller
@RequestMapping("/business/restaurant")
public class RestaurantChatController extends RestaurantOwnerSupport {	// 그룹톡 관리: 업체 화면 안에서 내 식당 방을 읽고 쓴다 (메시지 저장 · 실시간은 그룹톡 기능을 그대로 쓴다)

	private final ChatRoomService chatRoomService;

	public RestaurantChatController(RestaurantOwnerService ownerService, ChatRoomService chatRoomService) {
		super(ownerService);
		this.chatRoomService = chatRoomService;
	}

	@GetMapping("/chat/room")
	public String chat(HttpSession session, Model model) {
		RestaurantOwnerDto owner = page(session, model, "chat");
		ChatRoomDto room = chatRoomService.findRoomByFacility(owner.getFacilityId());	// 방이 없으면 지도와 같은 방법으로 하나 만든다
		model.addAttribute("room", room);
		return "business/restaurant/chat";
	}

}
