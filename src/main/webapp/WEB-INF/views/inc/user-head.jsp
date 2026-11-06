<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%-- 부르는 화면에도 같은 선언이 있지만, STS가 이 파일만 따로 검사할 때 c:, fn:을 모른다고 표시하지 않도록 여기에도 둠 --%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="path" value="${pageContext.request.contextPath}" />
<%-- 개발 중: 요청마다 값이 바뀌어 브라우저가 예전 CSS/JS를 캐시에서 쓰지 않음 --%>
<jsp:useBean id="now" class="java.util.Date" />
<c:set var="ver" value="${now.time}" />

	<!-- user-head.jsp (사용자 화면 공통) -->
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>${fn:escapeXml(pageTitle)} | 한끼주차</title>
	<link rel="icon" href="${path}/resources/images/logo/logo-mark.svg">
	<link rel="stylesheet" href="https://cdn.jsdelivr.net/gh/orioncactus/pretendard@v1.3.9/dist/web/static/pretendard.min.css">
	<link rel="stylesheet" href="${path}/resources/css/common/layout.css?v=${ver}">
	<script src="${path}/resources/js/common/notice.js?v=${ver}"></script>
	
