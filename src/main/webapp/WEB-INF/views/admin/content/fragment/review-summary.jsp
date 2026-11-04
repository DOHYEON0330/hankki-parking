<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<div class="stats">
<div class="stat">
<div class="label">리뷰</div>
<div class="value"><fmt:formatNumber value="${summary.total}"/><small>건</small>
</div>
</div>
<div class="stat">
<div class="label">게시글 · 댓글</div>
<div class="value"><fmt:formatNumber value="${summary.community}"/><small>건</small>
</div>
</div>
<div class="stat alert">
<div class="label">업체 리뷰 요청 대기</div>
<div class="value"><fmt:formatNumber value="${summary.pending}"/><small>건</small>
</div>
</div>
<div class="stat">
<div class="label">숨김</div>
<div class="value"><fmt:formatNumber value="${summary.hidden}"/><small>건</small>
</div>
</div>
</div>
