<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
  <link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
  <script defer src="<c:url value='/resources/js/admin/admin.js?v=ecbaee2447a3'/>"></script>
  <link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=99770a9133c4'/>">
</head>
<body class="sa-app admin">
  <a class="sa-skip" href="#main-content">본문 바로가기</a>
  <%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
  <div class="sa-workspace main">
    <%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
    <main id="main-content" class="sa-main content" tabindex="-1">
      <%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>
<%@ include file="fragment/notice-form.jsp" %>

    </main>
    <%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
  </div>
</body>
</html>
