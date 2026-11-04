<%@ page language="java" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<div class="write-fields">
    <div class="write-field">
        <label for="inquiry-type">건의 유형</label>
        <select id="inquiry-type" name="inquiryType" required>
            <option value="SERVICE" <c:if test="${inquiryForm.inquiryType eq 'SERVICE'}">selected</c:if>>서비스 건의</option>
            <option value="INFO" <c:if test="${inquiryForm.inquiryType eq 'INFO'}">selected</c:if>>정보 수정 요청</option>
            <option value="ERROR" <c:if test="${inquiryForm.inquiryType eq 'ERROR'}">selected</c:if>>오류 신고</option>
            <option value="OTHER" <c:if test="${inquiryForm.inquiryType eq 'OTHER'}">selected</c:if>>기타</option>
        </select>
    </div>
    <div class="write-field">
        <label for="inquiry-title">제목</label>
        <input id="inquiry-title" name="title" type="text" maxlength="200" required value="<c:out value='${inquiryForm.title}'/>" placeholder="건의 제목을 입력해 주세요">
    </div>
    <div class="write-field">
        <label for="inquiry-content">내용</label>
        <textarea id="inquiry-content" name="content" rows="12" maxlength="4000" required placeholder="건의 내용을 입력해 주세요"><c:out value="${inquiryForm.content}"/></textarea>
        <small>최대 4,000자까지 입력할 수 있습니다.</small>
    </div>
    <fieldset class="write-field visibility-field">
        <legend>공개 설정</legend>
        <label><input type="radio" name="publicFlag" value="Y" <c:if test="${inquiryForm.publicFlag eq 'Y'}">checked</c:if>> 공개</label>
        <label><input type="radio" name="publicFlag" value="N" <c:if test="${inquiryForm.publicFlag eq 'N'}">checked</c:if>> 비공개</label>
    </fieldset>
</div>
