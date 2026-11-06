package com.hankki.app.point.model;

import com.hankki.app.common.OracleVarchar;
import com.hankki.app.common.model.AdminPageQuery;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class PointQuery extends AdminPageQuery {
    private String tab="transactions", balance="ALL", sourceType="", from="", to="";
    private Long memberId;
    public void normalizePoints() {
        normalize(Set.of("ALL","INCREASE","DECREASE","CREDIT","DEBIT","CANCELLATION"));
        if (!Set.of("transactions","members").contains(tab == null ? "" : tab)
            || !Set.of("ALL","POSITIVE","ZERO","NEGATIVE").contains(balance == null ? "" : balance))
            throw new IllegalArgumentException("올바른 포인트 조회 조건을 선택해 주세요.");
        sourceType=sourceType == null ? "" : sourceType.strip();
        if (!OracleVarchar.fitsUtf8Bytes(getQ(),400) || !OracleVarchar.fitsUtf8Bytes(sourceType,30))
            throw new IllegalArgumentException("검색 조건의 길이와 문자를 확인해 주세요.");
        from=from == null ? "" : from; to=to == null ? "" : to;
        LocalDate first=parse(from), last=parse(to);
        if (first != null && last != null && first.isAfter(last)) throw new IllegalArgumentException("시작일은 종료일 이후일 수 없습니다.");
        if (last != null && last.plusDays(1).getYear()>9999) throw new IllegalArgumentException("조회 종료일의 범위를 확인해 주세요.");
        if (memberId != null && memberId<=0) throw new IllegalArgumentException("회원 번호를 확인해 주세요.");
    }
    private static LocalDate parse(String value) {
        if (value.isEmpty()) return null;
        try {
            if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw new DateTimeParseException("format",value,0);
            LocalDate date=LocalDate.parse(value);
            if (date.getYear()<1) throw new DateTimeParseException("range",value,0);
            return date;
        } catch (DateTimeParseException e) { throw new IllegalArgumentException("조회 기간은 올바른 날짜로 입력해 주세요."); }
    }
    public Date getFromDate() { LocalDate date=parse(from); return date == null ? null : Date.valueOf(date); }
    public Date getToExclusive() { LocalDate date=parse(to); return date == null ? null : Date.valueOf(date.plusDays(1)); }
}
