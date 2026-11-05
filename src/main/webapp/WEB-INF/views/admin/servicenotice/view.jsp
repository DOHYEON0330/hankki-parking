<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
  <link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
  <script defer src="<c:url value='/resources/js/admin/admin.js?v=6a1e0d6cd0c2'/>"></script>
  <link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=984d78cab113'/>">
</head>
<body class="sa-app admin">
  <a class="sa-skip" href="#main-content">본문 바로가기</a>
  <%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
  <div class="sa-workspace main">
    <%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
    <main id="main-content" class="sa-main content" tabindex="-1">
      <%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>
<section class="sa-page-head page-head"><div><p class="sa-eyebrow">SERVICE NOTICE</p><h1>공지사항 상세</h1><p>공지 내용과 현재 사용 상태를 확인합니다.</p></div><a class="sa-button btn" href="<c:url value='/admin/notices'/>">← 목록으로</a></section>
<c:choose><c:when test="${not empty notice}">
<article class="sa-card sa-article card">
  <div class="sa-article-heading"><span class="sa-badge ${notice.usableFlag eq 'Y' ? 'sa-badge-success' : 'sa-badge-neutral'} badge"><c:choose><c:when test="${notice.usableFlag eq 'Y'}">사용</c:when><c:otherwise>숨김</c:otherwise></c:choose></span><span class="sa-muted text-sub">서비스 전체 공지</span><h2><c:out value="${notice.title}"/></h2></div>
  <dl class="sa-meta-grid"><div><dt>공지 번호</dt><dd><c:out value="${notice.noticeId}"/></dd></div><div><dt>작성 관리자 ID</dt><dd><c:out value="${notice.adminMemberId}" default="미확인"/></dd></div><div><dt>등록일</dt><dd><c:out value="${notice.createdAt}" default="—"/></dd></div><div><dt>수정일</dt><dd><c:out value="${notice.updatedAt}" default="—"/></dd></div></dl>
  <div class="sa-content"><c:out value="${notice.content}"/></div>
  <div class="sa-card-actions"><a class="sa-button btn" href="<c:url value='/admin/notices'/>">목록</a><div class="sa-inline-actions btn-group"><a class="sa-button btn" href="<c:url value='/admin/notices/${notice.noticeId}/edit'/>">수정</a>
    <form method="post" action="<c:url value='/admin/notices/${notice.noticeId}/visibility'/>" data-confirm="${notice.usableFlag eq 'Y' ? '이 공지사항을 숨김 처리할까요? 원문은 보존됩니다.' : '이 공지사항을 사용 상태로 변경할까요?'}" data-submit-lock>
      <input class="input" type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>"><input class="input" type="hidden" name="revision" value="<c:out value='${revision}'/>"><input class="input" type="hidden" name="usableFlag" value="${notice.usableFlag eq 'Y' ? 'N' : 'Y'}">
      <button type="submit" class="sa-button ${notice.usableFlag eq 'Y' ? 'sa-button-danger' : 'sa-button-primary'} btn" <c:if test="${not writeEnabled}">disabled</c:if>><c:choose><c:when test="${notice.usableFlag eq 'Y'}">숨김 처리</c:when><c:otherwise>사용으로 변경</c:otherwise></c:choose></button>
    </form>
  </div></div>
</article><p class="sa-page-note">숨김은 공지 사용을 중단하는 처리입니다. 제목과 내용은 삭제하지 않습니다.</p>
</c:when><c:otherwise><section class="sa-card sa-empty card empty"><span class="sa-empty-icon" aria-hidden="true">▤</span><h2>공지사항을 표시할 수 없습니다.</h2><p>목록으로 돌아가 다시 선택해 주세요.</p><a class="sa-button btn" href="<c:url value='/admin/notices'/>">목록으로</a></section></c:otherwise></c:choose>

    </main>
    <%@ include file="/WEB-INF/views/admin/inc/footer.jsp" %>
  </div>
</body>
</html>
