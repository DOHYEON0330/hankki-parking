package com.hankki.app.admin;

import org.springframework.jdbc.core.JdbcTemplate;

/** Explicit H2-only contracts. Never copied to real DB or production configuration. */
final class PointFixtureData {
    static void seed(JdbcTemplate jdbc) {
        jdbc.update("INSERT INTO tblPointRewardType VALUES (1,'TEST_REVIEW')");
        jdbc.update("INSERT INTO tblPointRewardType VALUES (2,'TEST_REPORT')");
        jdbc.update("INSERT INTO tblPointPolicy(policy_id,reward_type_id,point_amount,limit_amount,limit_period,start_at,created_by) VALUES (1,1,50,300,'TEST_DAY',DATE '2000-01-01',2)");
        jdbc.update("INSERT INTO tblPointPolicy(policy_id,reward_type_id,point_amount,limit_amount,limit_period,created_by) VALUES (2,2,10,100,'TEST_PERIOD',2)");
        jdbc.update("UPDATE tblMember SET point_balance=150 WHERE member_id=2");
        jdbc.update("INSERT INTO tblPointTransaction(transaction_id,member_id,policy_id,transaction_type,point_amount,balance_after,source_type,reward_type,source_id,request_key,processed_at,created_by) VALUES (100,2,1,'TEST_REWARD',100,100,'TEST_REVIEW','TEST_REVIEW',1,'fixture-reward-1',TIMESTAMP '2026-11-02 00:00:00',2)");
        jdbc.update("INSERT INTO tblPointTransaction(transaction_id,member_id,policy_id,transaction_type,point_amount,balance_after,source_type,reward_type,source_id,request_key,processed_at,created_by) VALUES (101,2,2,'TEST_REWARD',50,150,'TEST_REPORT','TEST_REPORT',1,'fixture-reward-2',TIMESTAMP '2026-11-02 23:59:59',2)");
    }
}
