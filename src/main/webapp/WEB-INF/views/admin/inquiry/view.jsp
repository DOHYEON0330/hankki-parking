<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=34122b787c01'/>">
</script>  <link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=984d78cab113'/>">
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a>
<%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main">
<%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main id="main-content" class="sa-main content" tabindex="-1">
<%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>
<section class="sa-page-head page-head">
<div>
<p class="sa-eyebrow">OFFICIAL REPLY</p>
<h1>건의 상세</h1>
<p>비공개 건의의 원문과 답변은 권한이 있는 관리자만 확인합니다.</p>
</div><a class="sa-button btn" href="<c:url value='/admin/suggestions'/>">목록으로</a>
</section>
<%@ include file="fragment/detail.jsp" %>
</main><%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
</div>
</body>
</html>
