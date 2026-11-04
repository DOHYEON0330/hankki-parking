<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<section class="inquiry-reply" aria-label="관리자 답변">
    <strong>관리자 답변<c:if test="${not empty inquiry.officialReply.createdAt}"> · <c:out value="${inquiry.officialReply.createdAt}"/></c:if></strong>
    <p><c:out value="${inquiry.officialReply.content}"/></p>
</section>
