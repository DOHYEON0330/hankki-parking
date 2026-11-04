package com.hankki.app.point.mapper;

import com.hankki.app.point.model.*;
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface PointMapper {
    long nextTransactionId();
    List<PointPolicy> policies();
    PointPolicy lockPolicy(@Param("id") long id);
    int updatePolicy(@Param("id") long id, @Param("form") PointPolicyForm form, @Param("actor") long actor);
    PointSummary summary();
    List<String> sourceTypes();
    long countMembers(@Param("query") PointQuery query);
    List<PointMember> members(@Param("query") PointQuery query);
    PointMember member(@Param("id") long id);
    long countTransactions(@Param("query") PointQuery query);
    List<PointTransaction> transactions(@Param("query") PointQuery query);
    PointTransaction lockTransaction(@Param("id") long id);
    PointTransaction cancellation(@Param("id") long originalId);
    PointMember lockMember(@Param("id") long id);
    BigDecimal transactionSum(@Param("id") long memberId);
    int insertCancellation(@Param("row") PointTransaction row);
    int reverseGrantBalance(@Param("id") long memberId, @Param("amount") BigDecimal amount,
        @Param("expectedBalance") BigDecimal balance, @Param("actor") long actor);
}
