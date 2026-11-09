package com.hankki.app.restaurant.service;

import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hankki.app.common.OracleVarchar;
import com.hankki.app.restaurant.mapper.RestaurantNewsMapper;
import com.hankki.app.restaurant.model.RestaurantNewsDto;
import com.hankki.app.restaurant.model.RestaurantNewsForm;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RestaurantNewsService {	// 내 식당 > 소식 관리 (F-27-01)

	static final int TITLE_BYTES = 200;		// tblRestaurantNews.title VARCHAR2(200)
	static final int CONTENT_CHARS = 1000;	// content는 CLOB이지만 화면 안내와 같게 1000자까지
	static final String NOT_READY = "소식 번호(seq_restaurant_news)가 아직 공유 DB에 없어 저장할 수 없어요. DB 담당자에게 sql/sequence.sql 실행을 요청해 주세요.";

	private final RestaurantNewsMapper mapper;

	public boolean ready() {
		return mapper.sequenceReady() > 0;
	}

	public List<RestaurantNewsDto> news(RestaurantOwnerDto owner) {
		if (owner.getRestaurantId() == null) return List.of();
		return mapper.findNews(owner.getRestaurantId());
	}

	public RestaurantNewsDto one(RestaurantOwnerDto owner, Long newsId) {
		if (owner.getRestaurantId() == null || newsId == null) return null;
		return mapper.findOne(owner.getRestaurantId(), newsId);
	}

	@Transactional
	public void create(RestaurantOwnerDto owner, RestaurantNewsForm form) {
		RestaurantNewsDto news = checked(owner, form);
		if (!ready()) throw new IllegalStateException(NOT_READY);
		try {
			changed(mapper.insertNews(news));
		} catch (DataAccessException e) {
			if (String.valueOf(e.getMessage()).contains("ORA-02289")) throw new IllegalStateException(NOT_READY);
			throw e;
		}
	}

	@Transactional
	public void update(RestaurantOwnerDto owner, Long newsId, RestaurantNewsForm form) {
		RestaurantNewsDto news = checked(owner, form);
		news.setNewsId(newsId);
		changed(mapper.updateNews(news));
	}

	@Transactional
	public void delete(RestaurantOwnerDto owner, Long newsId) {
		requireRestaurant(owner);
		changed(mapper.disableNews(owner.getRestaurantId(), newsId, owner.getMemberId()));
	}

	private RestaurantNewsDto checked(RestaurantOwnerDto owner, RestaurantNewsForm form) {
		requireRestaurant(owner);
		String title = form.getTitle() == null ? "" : form.getTitle().strip();
		if (title.isEmpty() || !OracleVarchar.fitsUtf8Bytes(title, TITLE_BYTES))
			throw new IllegalArgumentException("제목을 1~" + TITLE_BYTES + "바이트로 입력해 주세요. 한글은 글자당 3바이트예요.");
		String content = form.getContent() == null ? "" : form.getContent().strip();
		if (content.isEmpty() || content.length() > CONTENT_CHARS || !OracleVarchar.isValidText(content))
			throw new IllegalArgumentException("내용을 1~" + CONTENT_CHARS + "자로 입력해 주세요.");
		RestaurantNewsDto news = new RestaurantNewsDto();
		news.setRestaurantId(owner.getRestaurantId());
		news.setTitle(title);
		news.setContent(content);
		news.setMemberId(owner.getMemberId());
		return news;
	}

	private static void requireRestaurant(RestaurantOwnerDto owner) {
		if (owner == null || owner.getRestaurantId() == null)
			throw new IllegalStateException("식당 상세 정보가 아직 없어 소식을 저장할 수 없어요. 서비스 관리자에게 문의해 주세요.");
	}

	private static void changed(int rows) {
		if (rows != 1) throw new IllegalStateException("이미 삭제했거나 없는 소식이에요. 화면을 새로 열어 주세요.");
	}

}
