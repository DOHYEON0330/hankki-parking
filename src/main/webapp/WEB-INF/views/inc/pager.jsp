<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%-- user-head.jsp와 같은 이유로 여기에도 선언 --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 페이지 이동. 쓰는 곳에서 pager(PageResult)와 pagerUrl(쪽 번호 앞까지의 주소)을 준비한다 --%>
<nav class="pager" aria-label="페이지 이동">
	<c:if test="${pager.firstNav > 1}"><a href="${pagerUrl}${pager.firstNav - 1}" aria-label="이전 쪽들">‹</a></c:if>
	<c:forEach begin="${pager.firstNav}" end="${pager.lastNav}" var="n">
		<c:choose>
			<c:when test="${n eq pager.page}"><span class="on" aria-current="page">${n}</span></c:when>
			<c:otherwise><a href="${pagerUrl}${n}">${n}</a></c:otherwise>
		</c:choose>
	</c:forEach>
	<c:if test="${pager.lastNav < pager.totalPages}"><a href="${pagerUrl}${pager.lastNav + 1}" aria-label="다음 쪽들">›</a></c:if>
</nav>
