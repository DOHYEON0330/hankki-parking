package com.hankki.app.admin;

import com.hankki.app.chat.mapper.ChatMessageMapper;
import com.hankki.app.chat.model.ChatMessageDto;
import org.junit.jupiter.api.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

/** 그룹톡 보낸 사람 표시. 이 방 시설의 업체 담당자만 OWNER, 서비스 관리자는 ADMIN이고 나머지는 닉네임과 상관없이 MEMBER다. */
class ChatSenderRoleTest {
    AdminDatabaseIntegrationTest fixture;
    ChatMessageMapper mapper;

    @BeforeEach void setup() {
        fixture = new AdminDatabaseIntegrationTest();
        fixture.setup();
        mapper = fixture.context.getBean(ChatMessageMapper.class);
        fixture.jdbc.update("INSERT INTO tblFacility(facility_id,facility_type,facility_name) VALUES (2,'TEST_RESTAURANT','다른 식당')");
        fixture.jdbc.update("INSERT INTO tblChatRoom(room_id,facility_id,place_type) VALUES (1,1,'TEST')");
        fixture.jdbc.update("INSERT INTO tblChatRoom(room_id,facility_id,place_type) VALUES (2,2,'TEST')");
        member(10, "이 식당 사장", 2); manager(10, 10, 1, "Y");
        member(11, "다른 식당 사장", 2); manager(11, 11, 2, "Y");
        member(12, "운영팀", 4);
        member(13, "사장님", null);	// 닉네임만 사장님인 일반 회원
        member(14, "권한 회수된 사장", 2); manager(14, 14, 1, "N");
        member(15, "업체 권한 없는 담당 행", null); manager(15, 15, 1, "Y");
        member(16, "탈퇴한 사장", 2); manager(16, 16, 1, "Y");
        fixture.jdbc.update("UPDATE tblMember SET withdrawn_flag='Y' WHERE member_id=16");
        for (long id = 10; id <= 16; id++) message(id, id);
    }
    @AfterEach void close() { fixture.close(); }

    @Test void recentMessagesCarryRoleDecidedByDatabase() {
        Map<Long, String> roles = roles(mapper.findRecentMessages(1L));
        assertEquals("OWNER", roles.get(10L));
        assertEquals("MEMBER", roles.get(11L), "다른 시설의 업체 담당자는 이 방에서 일반 회원이다");
        assertEquals("ADMIN", roles.get(12L));
        assertEquals("MEMBER", roles.get(13L), "닉네임으로는 사장님 표시를 얻을 수 없다");
        assertEquals("MEMBER", roles.get(14L), "회수된 담당은 표시하지 않는다");
        assertEquals("MEMBER", roles.get(15L), "업체 권한이 없으면 표시하지 않는다");
        assertEquals("MEMBER", roles.get(16L), "탈퇴 회원은 표시하지 않는다");
    }

    @Test void sentMessageAndEarlierPageCarryTheSameRole() {
        assertEquals("OWNER", mapper.findMessageById(10L).getSenderRole());
        assertEquals("ADMIN", mapper.findMessageById(12L).getSenderRole());
        Map<Long, String> earlier = roles(mapper.findEarlierMessages(1L, 16L));
        assertEquals("OWNER", earlier.get(10L));
        assertEquals("ADMIN", earlier.get(12L));
    }

    private Map<Long, String> roles(List<ChatMessageDto> messages) {
        return messages.stream().collect(Collectors.toMap(ChatMessageDto::getMemberId, ChatMessageDto::getSenderRole));
    }

    private void member(long id, String nickname, Integer roleId) {
        fixture.jdbc.update("INSERT INTO tblMember(member_id,login_id,password_hash,nickname,member_name,email) VALUES (?,?,?,?,?,?)",
            id, "role" + id, "test-only-unused", nickname, "테스트", "role" + id + "@example.invalid");
        if (roleId != null) fixture.jdbc.update("INSERT INTO tblAuth(auth_id,member_id,role_id) VALUES (?,?,?)", 100 + id, id, roleId);
    }

    private void manager(long id, long memberId, long facilityId, String usable) {
        fixture.jdbc.update("INSERT INTO tblBusinessManager(business_manager_id,facility_id,member_id,usable_flag) VALUES (?,?,?,?)",
            100 + id, facilityId, memberId, usable);
    }

    private void message(long id, long memberId) {
        fixture.jdbc.update("INSERT INTO tblChatMessage(message_id,room_id,member_id,message_type,content,request_key,sent_at) VALUES (?,1,?,'CHAT','내용',?,SYSDATE-(?/1440.0))",
            id, memberId, "role-key" + id, 20 - id);
    }
}
