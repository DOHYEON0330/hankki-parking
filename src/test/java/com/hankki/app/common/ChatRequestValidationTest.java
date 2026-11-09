package com.hankki.app.common;

import com.hankki.app.chat.mapper.ChatMessageMapper;
import com.hankki.app.chat.mapper.ChatRoomMapper;
import com.hankki.app.chat.model.ChatMessageDto;
import com.hankki.app.chat.model.ChatMessageRequest;
import com.hankki.app.chat.model.ChatRoomDto;
import com.hankki.app.chat.service.ChatMessageService;
import com.hankki.app.member.mapper.MemberMapper;
import com.hankki.app.member.model.MemberDto;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChatRequestValidationTest {
    private ChatMessageService service(ChatMessageMapper messages) {
        ChatRoomDto room=new ChatRoomDto();room.setRoomId(101L);
        MemberDto member=new MemberDto();member.setMemberId(7L);member.setWithdrawnFlag("N");member.setBlockedFlag("N");
        ChatRoomMapper rooms=(ChatRoomMapper)Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{ChatRoomMapper.class},(self,method,args)->room);
        MemberMapper members=(MemberMapper)Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{MemberMapper.class},(self,method,args)->member);
        return new ChatMessageService(messages,rooms,members,null,null);
    }
    private ChatMessageRequest request(String key) {
        ChatMessageRequest request=new ChatMessageRequest();request.setMessageType("CHAT");
        request.setContent("내용");request.setRequestKey(key);return request;
    }
    @Test void invalidOrOverByteLimitRequestKeysAreRejectedBeforeSql() {
        ChatMessageService service=service(null);
        for(String key:new String[]{"가".repeat(40),"a".repeat(101),"bad\0key","\uD800"}) {
            assertThrows(IllegalArgumentException.class,()->service.sendMessage(101L,request(key),7L));
        }
    }
    @Test void validAsciiAndMultibyteKeysCanReuseAnExistingMessage() {
        ChatMessageDto existing=new ChatMessageDto();existing.setMessageId(55L);
        ChatMessageMapper messages=(ChatMessageMapper)Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{ChatMessageMapper.class},(self,method,args)->{
                    if(method.getName().equals("findExistingMessageId"))return 55L;
                    if(method.getName().equals("findMessageById"))return existing;
                    throw new UnsupportedOperationException(method.getName());
                });
        ChatMessageService service=service(messages);
        assertSame(existing,service.sendMessage(101L,request("a".repeat(100)),7L));
        assertSame(existing,service.sendMessage(101L,request("가".repeat(33)),7L));
    }
}
