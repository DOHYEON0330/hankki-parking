-- 식당 매장 사진 목록 (F-26-03): 식당별 여러 장 · 설명 · 표시 순서
-- 초안이에요. 실행하기 전에 팀 DB 담당자와 표 이름 · 칸 · 번호 시작값을 확인하고, 공유 DB에서 한 번만 실행하세요.
-- 사진 내용은 tblUploadedImage에 있고, 여기에는 /uploads/restaurants/... 주소만 저장합니다 (tblReviewPhoto와 같은 방식).
CREATE TABLE tblRestaurantPhoto (
    photo_id NUMBER(19) NOT NULL PRIMARY KEY, /* 사진 번호 */
    restaurant_id NUMBER(19) NOT NULL, /* 식당 번호 */
    file_name VARCHAR2(255), /* 파일 이름 */
    file_path VARCHAR2(1000) NOT NULL, /* 파일 위치 (/uploads/restaurants/...) */
    caption VARCHAR2(300), /* 사진 설명 */
    sort_order NUMBER(6) DEFAULT 0 NOT NULL, /* 표시 순서 */
    created_at DATE DEFAULT SYSDATE NOT NULL, /* 등록일 */
    updated_at DATE, /* 수정일 */
    usable_flag CHAR(1) DEFAULT 'Y' NOT NULL, /* 사용 여부 (삭제하면 N, 상세에서 보이지 않음) */
    created_by NUMBER(19), /* 등록자 */
    updated_by NUMBER(19), /* 수정자 */

    CONSTRAINT fk_rphoto_restaurant_id FOREIGN KEY ( restaurant_id ) REFERENCES tblRestaurantDetail ( restaurant_id ),
    CONSTRAINT ck_rphoto_usable_flag CHECK (usable_flag IN ('Y', 'N'))
);

CREATE INDEX ix_rphoto_restaurant ON tblRestaurantPhoto (restaurant_id, usable_flag, sort_order);

CREATE SEQUENCE seq_restaurant_photo START WITH 100001 INCREMENT BY 1 NOCACHE;
