<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<div class="stats">
<a class="stat" href="<c:url value='/admin/reviews'/>">
<div class="label">리뷰</div>
<div class="value"><fmt:formatNumber value="${summary.total}"/><small>건</small>
</div>
</a>
<div class="stat">
<div class="label">게시글 · 댓글</div>
<div class="value"><fmt:formatNumber value="${summary.community}"/><small>건</small>
</div>
<div class="delta"><a class="link" href="<c:url value='/admin/community?kind=posts&status=ACTIVE'/>">게시글 <fmt:formatNumber value="${summary.posts}"/></a> · <a class="link" href="<c:url value='/admin/community?kind=comments&status=ACTIVE'/>">댓글 <fmt:formatNumber value="${summary.comments}"/></a></div>
</div>
<a class="stat alert" href="<c:url value='/admin/reviews/requests?status=PENDING'/>">
<div class="label">업체 리뷰 요청 대기</div>
<div class="value"><fmt:formatNumber value="${summary.pending}"/><small>건</small>
</div>
</a>
<div class="stat">
<div class="label">숨김</div>
<div class="value"><fmt:formatNumber value="${summary.hidden}"/><small>건</small>
</div>
<div class="delta"><a class="link" href="<c:url value='/admin/reviews?status=HIDDEN'/>">리뷰 <fmt:formatNumber value="${summary.hiddenReviews}"/></a> · <a class="link" href="<c:url value='/admin/community?kind=posts&status=HIDDEN'/>">게시글 <fmt:formatNumber value="${summary.hiddenPosts}"/></a> · <a class="link" href="<c:url value='/admin/community?kind=comments&status=HIDDEN'/>">댓글 <fmt:formatNumber value="${summary.hiddenComments}"/></a></div>
</div>
</div>
