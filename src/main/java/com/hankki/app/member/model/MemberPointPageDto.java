package com.hankki.app.member.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MemberPointPageDto {
    private final List<MemberPointTransactionDto> transactions;
    private final boolean hasMore;
    private final Long nextBeforeId;
}
