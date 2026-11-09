-- 프로필 사진과 리뷰 사진의 파일 내용을 DB에 저장합니다. 어느 PC의 서버로 올려도 모든 PC에서 같은 사진을 봅니다.
-- 실행은 팀 DB 담당자와 대상 DB를 확인한 뒤 한 번만 하세요.
CREATE TABLE tblUploadedImage (
    file_path VARCHAR2(200) NOT NULL PRIMARY KEY, /* 화면에서 부르는 사진 주소 */
    content_type VARCHAR2(30) NOT NULL, /* 파일 형식 */
    file_size NUMBER(10) NOT NULL, /* 파일 크기 */
    image_data BLOB NOT NULL, /* 사진 내용 */
    created_at DATE DEFAULT SYSDATE NOT NULL /* 등록일 */
);
