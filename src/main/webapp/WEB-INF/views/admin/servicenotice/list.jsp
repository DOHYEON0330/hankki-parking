<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <%@ include file="/WEB-INF/views/inc/head.jsp" %>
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
<section class="sa-page-head page-head">
  <div><p class="sa-eyebrow">SERVICE NOTICE</p><h1>공지사항 관리</h1><p>서비스 전체에 안내할 공지사항을 작성하고 사용 상태를 관리합니다.</p></div>
  <a class="sa-button sa-button-primary btn primary" href="<c:url value='/admin/notices/new'/>"><span aria-hidden="true">＋</span> 공지사항 등록</a>
</section>
<c:if test="${preview}"><div class="sa-inline-actions btn-group"><span class="sa-muted text-sub">저장되지 않은 화면 확인용 예시:</span><a class="sa-button btn" href="<c:url value='/admin/notices/1'/>">상세 예시 보기</a><a class="sa-button btn" href="<c:url value='/admin/notices/1/edit'/>">수정 예시 보기</a></div><p class="sa-page-note">아래 목록은 실제 데이터 연결 전이며, 예시 공지가 등록되어 있는 것은 아닙니다.</p></c:if>
<section class="sa-card card" aria-labelledby="notice-list-title">
  <div class="sa-card-head card-head"><h2 id="notice-list-title">서비스 공지사항 <c:if test="${dbConnected and not preview}"><span class="sa-count"><c:out value="${total}" />건</span></c:if></h2><span class="sa-muted text-sub">최근 등록 순</span></div>
  <form class="sa-filters toolbar" method="get" action="<c:url value='/admin/notices'/>">
    <div class="sa-field sa-field-grow field grow"><label for="notice-search">검색어</label><input class="input" type="search" id="notice-search" name="q" value="<c:out value='${query.q}'/>" maxlength="100" placeholder="제목 또는 내용 검색"></div>
    <div class="sa-field field"><label for="notice-status">사용 상태</label><select class="select" id="notice-status" name="status"><option value="ALL" <c:if test="${empty query.status or query.status eq 'ALL'}">selected</c:if>>전체</option><option value="Y" <c:if test="${query.status eq 'Y'}">selected</c:if>>사용</option><option value="N" <c:if test="${query.status eq 'N'}">selected</c:if>>숨김</option></select></div>
    <div class="sa-filter-actions"><button class="sa-button sa-button-dark btn primary" type="submit">검색</button><a class="sa-button btn" href="<c:url value='/admin/notices'/>">초기화</a></div>
  </form>
  <div class="sa-table-scroll table-wrap" tabindex="0" role="region" aria-label="공지사항 목록, 좁은 화면에서는 좌우로 이동">
    <table class="sa-table tbl"><caption class="sa-visually-hidden">공지사항 번호, 제목, 사용 상태, 등록일, 수정일</caption><thead><tr><th scope="col" class="sa-col-id">번호</th><th scope="col">제목</th><th scope="col">상태</th><th scope="col">등록일</th><th scope="col">수정일</th></tr></thead><tbody>
      <c:forEach var="item" items="${notices}"><c:url var="noticeUrl" value="/admin/notices/${item.noticeId}"/><tr><td class="sa-monospace"><c:out value="${item.noticeId}" /></td><td class="sa-table-title"><a href="<c:out value='${noticeUrl}'/>"><c:out value="${item.title}" /></a></td><td><span class="sa-badge ${item.usableFlag eq 'Y' ? 'sa-badge-success' : 'sa-badge-neutral'} badge"><c:choose><c:when test="${item.usableFlag eq 'Y'}">사용</c:when><c:otherwise>숨김</c:otherwise></c:choose></span></td><td class="sa-nowrap"><c:out value="${item.createdAt}" default="—" /></td><td class="sa-nowrap"><c:out value="${item.updatedAt}" default="—" /></td></tr></c:forEach>
      <c:if test="${empty notices}"><tr><td colspan="5" class="sa-empty-cell"><div class="sa-empty empty"><span class="sa-empty-icon" aria-hidden="true">▤</span><c:choose><c:when test="${preview or not dbConnected}"><strong>공지사항 데이터 연결 전입니다.</strong><p>연결 후 실제 공지사항 목록을 확인할 수 있습니다.</p></c:when><c:when test="${not empty query.q or (not empty query.status and query.status ne 'ALL')}"><strong>검색 조건에 맞는 공지사항이 없습니다.</strong><p>검색어나 사용 상태를 바꿔 보세요.</p></c:when><c:otherwise><strong>등록된 공지사항이 없습니다.</strong><p>첫 공지사항을 작성해 서비스 소식을 안내해 주세요.</p><a class="sa-button btn" href="<c:url value='/admin/notices/new'/>">공지사항 등록</a></c:otherwise></c:choose></div></td></tr></c:if>
    </tbody></table>
  </div>
  <c:if test="${dbConnected and not preview and totalPages gt 1}"><nav class="sa-pagination pagination" aria-label="공지사항 페이지">
    <c:if test="${page gt 1}"><c:url var="prevUrl" value="/admin/notices"><c:param name="q" value="${query.q}"/><c:param name="status" value="${query.status}"/><c:param name="page" value="${page - 1}"/></c:url><a href="<c:out value='${prevUrl}'/>" aria-label="이전 페이지">‹ 이전</a></c:if>
    <c:forEach var="pageNumber" begin="${pageStart}" end="${pageEnd}"><c:url var="pageUrl" value="/admin/notices"><c:param name="q" value="${query.q}"/><c:param name="status" value="${query.status}"/><c:param name="page" value="${pageNumber}"/></c:url><c:choose><c:when test="${pageNumber eq page}"><span class="is-current" aria-current="page"><c:out value="${pageNumber}"/></span></c:when><c:otherwise><a href="<c:out value='${pageUrl}'/>" aria-label="<c:out value='${pageNumber}'/> 페이지"><c:out value="${pageNumber}"/></a></c:otherwise></c:choose></c:forEach>
    <c:if test="${page lt totalPages}"><c:url var="nextUrl" value="/admin/notices"><c:param name="q" value="${query.q}"/><c:param name="status" value="${query.status}"/><c:param name="page" value="${page + 1}"/></c:url><a href="<c:out value='${nextUrl}'/>" aria-label="다음 페이지">다음 ›</a></c:if>
  </nav></c:if>
</section>
<p class="sa-page-note">식당별 소식과 구분되는 서비스 전체 공지입니다. 숨김 처리한 공지의 원문은 보존됩니다.</p>

    </main>
    <%@ include file="/WEB-INF/views/inc/footer.jsp" %>
  </div>
</body>
</html>
