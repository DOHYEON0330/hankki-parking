<%@ page language="java" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<div class="write-fields">
    <div class="write-field">
        <label for="post-type">게시글 종류</label>
        <select id="post-type" name="postType" required>
            <option value="QUESTION" <c:if test="${postForm.postType eq 'QUESTION'}">selected</c:if>>질문</option>
            <option value="SHARE" <c:if test="${postForm.postType eq 'SHARE'}">selected</c:if>>정보 공유</option>
        </select>
    </div>
    <div class="write-field">
        <label for="post-title">제목</label>
        <input id="post-title" name="title" type="text" maxlength="200" required value="<c:out value='${postForm.title}'/>" placeholder="제목을 입력해 주세요">
    </div>
    <div class="write-field">
        <label for="post-content">내용</label>
        <textarea id="post-content" name="content" rows="12" maxlength="4000" required placeholder="내용을 입력해 주세요"><c:out value="${postForm.content}"/></textarea>
        <small>최대 4,000자까지 입력할 수 있습니다.</small>
    </div>
</div>
