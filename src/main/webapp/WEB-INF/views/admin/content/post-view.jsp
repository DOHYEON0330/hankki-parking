<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head><%@ include file="/WEB-INF/views/admin/inc/head.jsp" %>
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin.css?v=5811686d46d7'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/admin/admin-reference.css?v=984d78cab113'/>">
<script defer src="<c:url value='/resources/js/admin/admin.js?v=ff0fcf157c06'/>">
</script>
</head>
<body class="sa-app admin"><a class="sa-skip" href="#main-content">본문 바로가기</a><%@ include file="/WEB-INF/views/admin/inc/sidebar.jsp" %>
<div class="sa-workspace main"><%@ include file="/WEB-INF/views/admin/inc/header.jsp" %>
<main class="sa-main content" id="main-content" tabindex="-1"><%@ include file="/WEB-INF/views/admin/inc/messages.jsp" %>
<div class="page-head">
<div>
<h1>콘텐츠 상세</h1>
<p>원문을 확인하고 숨기거나 숨김을 해제합니다. 관리자 화면에도 원문 수정 기능은 없습니다.</p>
</div>
<div class="actions"><a class="btn" href="<c:url value='/admin/community'><c:param name='kind' value='${kind}'/></c:url>">목록으로</a>
</div>
</div>
<div class="grid side">
<div class="card">
<div class="card-head">
<h2>${kind eq 'posts' ? '게시글' : '댓글'}</h2><span class="badge ${row.state eq 'VISIBLE' ? 'success' : ''}"><c:out value="${row.stateLabel}"/></span>
</div><div class="card-body post-view"><c:choose><c:when test="${kind eq 'posts'}"><div class="title"><c:out value="${row.title}"/></div><div class="meta"><c:out value="${row.postType}"/> 게시판 · <c:out value="${row.author}" default="작성자 미확인"/> · <fmt:formatDate value="${row.createdAt}" pattern="yyyy-MM-dd HH:mm"/> · 댓글 <c:out value="${commentsTotal}"/>
</div></c:when><c:otherwise>
<div class="meta"><c:if test="${not empty row.postId}">원글 · <a class="link" href="<c:url value='/admin/community/posts/${row.postId}'/>">게시글 #<c:out value="${row.postId}"/></a></c:if> · 등록자 #<c:out value="${row.createdBy}" default="미확인"/> · <fmt:formatDate value="${row.createdAt}" pattern="yyyy-MM-dd HH:mm"/>
</div></c:otherwise></c:choose><div class="body sa-original"><c:out value="${row.content}"/></div><c:if test="${row.hiddenFlag eq 'Y'}">
<p class="notice-box warning">숨김 시각 <fmt:formatDate value="${row.hiddenAt}" pattern="yyyy-MM-dd HH:mm"/><c:if test="${not empty row.hiddenReason}"><br>사유: <c:out value="${row.hiddenReason}"/></c:if>
</p></c:if>
</div>
</div>
<div class="card">
<div class="card-head">
<h2>숨김 처리</h2>
</div><div class="card-body"><table class="info" style="margin-bottom:16px"><tr><th>${kind eq 'posts' ? '작성자' : '등록자 번호'}</th><td><c:choose><c:when test="${kind eq 'posts'}"><c:out value="${row.author}" default="작성자 미확인"/></c:when><c:otherwise><c:out value="${row.createdBy}" default="미확인"/></c:otherwise></c:choose></td></tr><tr><th>상태</th><td><c:out value="${row.stateLabel}"/></td></tr></table><p class="help" style="margin-bottom:16px">숨기면 일반 화면의 목록 · 상세에서 보이지 않습니다. 원문과 댓글 연결은 보존됩니다.</p>
<c:choose><c:when test="${row.usableFlag ne 'Y'}"><p class="notice-box warning">사용 중지 콘텐츠는 공개 상태를 변경할 수 없습니다.</p></c:when><c:when test="${kind eq 'posts' and row.hiddenFlag ne 'Y'}"><div class="form-actions"><button class="btn danger" type="button" data-modal="content-hide-modal">숨김</button></div></c:when><c:otherwise>
<form method="post" action="<c:url value='/admin/community/${kind}/${row.id}/visibility'/>" data-submit-lock data-confirm="콘텐츠 공개 상태를 변경하시겠습니까? 원문은 보존됩니다."><input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>"><input type="hidden" name="revision" value="<c:out value='${row.revision}'/>"><input type="hidden" name="hidden" value="${row.hiddenFlag eq 'Y' ? 'N' : 'Y'}">
<div class="form-actions"><button class="btn ${row.hiddenFlag eq 'Y' ? '' : 'danger'}" type="submit" <c:if test="${preview}">disabled</c:if>>${row.hiddenFlag eq 'Y' ? '숨김 해제' : '숨김'}</button>
</div>
</form></c:otherwise></c:choose>
</div>
</div>
</div>
<c:if test="${kind eq 'posts'}">
<div class="card" style="margin-top:20px">
<div class="card-head">
<h2>댓글 · 대댓글 <c:out value="${commentsTotal}"/>건</h2><a class="btn sm" href="<c:url value='/admin/community'><c:param name='kind' value='comments'/><c:param name='postId' value='${row.postId}'/></c:url>">전체 댓글</a>
</div>
<div class="table-wrap">
<table class="tbl">
<thead>
<tr>
<th>작성일</th>
<th>댓글</th>
<th>등록자</th>
<th>상태</th>
<th class="center">상세</th>
</tr>
</thead>
<tbody><c:forEach var="comment" items="${comments}">
<tr>
<td><fmt:formatDate value="${comment.createdAt}" pattern="MM-dd HH:mm"/>
</td>
<td><span class="ellipsis"><c:if test="${not empty comment.parentCommentId}">└ </c:if><c:out value="${comment.content}"/></span>
</td>
<td>#<c:out value="${comment.createdBy}" default="미확인"/>
</td>
<td><span class="badge ${comment.state eq 'VISIBLE' ? 'success' : ''}"><c:out value="${comment.stateLabel}"/></span>
</td>
<td class="center"><a class="btn sm" href="<c:url value='/admin/community/comments/${comment.commentId}'/>">상세</a>
</td>
</tr></c:forEach><c:if test="${empty comments}">
<tr>
<td colspan="5">
<div class="empty">연결된 댓글이 없습니다.</div>
</td>
</tr></c:if>
</tbody>
</table>
</div>
</div></c:if>
<c:if test="${kind eq 'posts' and row.usableFlag eq 'Y' and row.hiddenFlag ne 'Y'}">
<div class="modal" id="content-hide-modal" role="dialog" aria-modal="true" aria-hidden="true" aria-labelledby="content-hide-title">
<div class="dialog">
<div class="dialog-head">
<h3 id="content-hide-title">콘텐츠 숨김</h3><button class="close" type="button" data-close aria-label="닫기">×</button>
</div>
<form method="post" action="<c:url value='/admin/community/posts/${row.id}/visibility'/>" data-submit-lock><input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>"><input type="hidden" name="revision" value="<c:out value='${row.revision}'/>"><input type="hidden" name="hidden" value="Y"><div class="dialog-body"><p class="help">게시글 원문을 보존하고 일반 화면에서 숨깁니다.</p><div class="form-row"><label for="reason">숨김 사유</label><textarea class="textarea" name="reason" id="reason" required maxlength="500" aria-describedby="reason-help" placeholder="숨김 사유를 500바이트 이내로 입력하세요."></textarea><p class="help" id="reason-help">최대 500바이트 · 한글은 글자당 3바이트</p></div></div>
<div class="dialog-foot"><button class="btn" type="button" data-close>취소</button><button class="btn danger solid" type="submit" <c:if test="${preview}">disabled</c:if>>숨김 확인</button>
</div>
</form>
</div>
</div></c:if>
</main>
</div>
</body>
</html>
