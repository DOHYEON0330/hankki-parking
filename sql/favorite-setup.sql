-- 시설 즐겨찾기: 회원-시설 조합마다 한 행을 보관합니다.
-- 실행은 팀 DB 담당자와 대상 DB를 확인한 뒤 한 번만 하세요.
CREATE TABLE tblMemberFavorite (
    member_id NUMBER(19) NOT NULL,
    facility_id NUMBER(19) NOT NULL,
    created_at DATE DEFAULT SYSDATE NOT NULL,
    CONSTRAINT pk_member_favorite PRIMARY KEY (member_id, facility_id),
    CONSTRAINT fk_mfavorite_member FOREIGN KEY (member_id) REFERENCES tblMember (member_id),
    CONSTRAINT fk_mfavorite_facility FOREIGN KEY (facility_id) REFERENCES tblFacility (facility_id)
);

CREATE INDEX ix_mfavorite_facility ON tblMemberFavorite (facility_id);
