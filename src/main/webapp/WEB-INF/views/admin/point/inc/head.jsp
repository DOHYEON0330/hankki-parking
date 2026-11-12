<%@ page pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<jsp:useBean id="pointLabels" class="java.util.HashMap" scope="request"/><c:set target="${pointLabels}" property="EARN" value="지급"/><c:set target="${pointLabels}" property="CANCEL" value="지급 취소"/><c:set target="${pointLabels}" property="USE" value="사용"/><c:set target="${pointLabels}" property="REVIEW" value="리뷰"/><c:set target="${pointLabels}" property="REPORT" value="제보"/><c:set target="${pointLabels}" property="REPORT_GPS" value="제보 (GPS 확인)"/><c:set target="${pointLabels}" property="ADMIN_CANCEL" value="관리자 취소"/><c:set target="${pointLabels}" property="DAILY" value="하루"/><c:set target="${pointLabels}" property="WEEKLY" value="일주일"/><c:set target="${pointLabels}" property="MONTHLY" value="한 달"/>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=776731dba626'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/point-management.css?v=37351062b892'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=6a1e0d6cd0c2'/>"></script>
