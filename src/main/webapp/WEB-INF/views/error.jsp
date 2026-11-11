<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="code" value="${not empty errorStatus ? errorStatus : requestScope['javax.servlet.error.status_code']}" />
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>요청 처리 안내 — 한끼주차</title>
<style>
body { margin: 0; padding: 24px; background: #f7f9fc; color: #243044; font-family: sans-serif; }
main { max-width: 480px; margin: 12vh auto; padding: 28px; background: white; border-radius: 16px; }
h1 { font-size: 22px; } p { line-height: 1.7; } a { color: #2f6fed; }
</style>
</head>
<body>
<main>
<c:choose>
	<c:when test="${code == 404}">
		<h1>페이지를 찾을 수 없어요</h1>
		<p>주소가 바뀌었거나 없는 페이지예요.</p>
	</c:when>
	<c:when test="${code == 400 || code == 405}">
		<h1>요청을 확인해 주세요</h1>
		<p>주소나 입력값이 올바르지 않아요.</p>
	</c:when>
	<c:otherwise>
		<h1>요청을 처리하지 못했어요</h1>
		<p>잠시 후 다시 시도해 주세요. 문제가 계속되면 관리자에게 알려 주세요.</p>
	</c:otherwise>
</c:choose>
<a href="${pageContext.request.contextPath}/map">지도로 돌아가기</a>
</main>
</body>
</html>
