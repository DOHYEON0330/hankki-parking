<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
  <link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
  <script defer src="<c:url value='/resources/js/admin/admin.js?v=26668e0d5637'/>"></script>
  <link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=99770a9133c4'/>">
</head>
<body class="sa-app admin">
  <a class="sa-skip" href="#main-content">본문 바로가기</a>
  <%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
  <div class="sa-workspace main">
    <%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
    <main id="main-content" class="sa-main content" tabindex="-1">
      <%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>
<section class="sa-card sa-error-page card"><span class="sa-empty-icon" aria-hidden="true">!</span><h1>요청을 완료할 수 없습니다.</h1><c:if test="${empty errorMessage}"><p>접근 권한과 데이터 연결 상태를 확인해 주세요.</p></c:if><p class="sa-muted text-sub">저장 완료 메시지가 표시되지 않았다면 변경이 반영되었다고 간주하지 마세요.</p><c:choose><c:when test="${activeMenu eq 'reviews'}"><a class="sa-button btn" href="<c:url value='/admin/reviews'/>">리뷰 목록으로</a></c:when><c:otherwise><a class="sa-button btn" href="<c:url value='/admin/notices'/>">공지사항 목록으로</a></c:otherwise></c:choose></section>

    </main>
    <%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
  </div>
</body>
</html>
