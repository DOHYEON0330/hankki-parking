<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<div class="card">
<div class="card-head">
<h2>리뷰</h2><span class="badge ${review.state eq 'VISIBLE' ? 'success' : ''}"><c:out value="${review.stateLabel}"/></span>
</div><div class="card-body post-view"><div class="title"><span class="stars" aria-label="${review.score}점"><c:out value="${review.stars}"/><span class="off"><c:out value="${review.offStars}"/></span></span> <c:out value="${review.facilityName}"/></div><div class="meta"><c:out value="${review.author}"/> · <fmt:formatDate value="${review.createdAt}" pattern="yyyy-MM-dd HH:mm"/> · 리뷰 #<c:out value="${review.id}"/>
</div><div class="body rv-original-text"><c:out value="${review.content}"/></div><c:if test="${review.state eq 'HIDDEN'}">
<div class="notice-box warning"><strong>숨김 사유</strong>
<p><c:out value="${review.hiddenReason}"/>
</p><fmt:formatDate value="${review.hiddenAt}" pattern="yyyy-MM-dd HH:mm"/>
</div></c:if><c:if test="${review.state eq 'INACTIVE'}">
<p class="notice-box">사용 중지 자료입니다. 관리자 화면에서 복구하지 않습니다.</p></c:if>
<p class="help">사진 조회는 연동되지 않았습니다.</p>
</div>
</div>