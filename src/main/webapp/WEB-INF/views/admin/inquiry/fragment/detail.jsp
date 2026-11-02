<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<div class="card">
<div class="card-head">
<h2>건의 #<c:out value="${inquiry.inquiryId}"/>
</h2><span class="badge ${empty replies ? 'warning' : 'success'}">${empty replies ? '미답변' : '답변 완료'}</span>
</div><div class="card-body post-view"><div class="title"><c:out value="${inquiry.title}"/></div><div class="meta"><c:out value="${inquiry.author}"/> · <fmt:formatDate value="${inquiry.createdAt}" pattern="yyyy-MM-dd HH:mm"/> · ${inquiry.publicFlag eq 'Y' ? '공개' : '비공개'}</div><div class="body"><c:out value="${inquiry.content}"/></div>
<c:forEach var="reply" items="${replies}">
<section>
<h3>공식 답변</h3>
<p class="meta">관리자 #<c:out value="${reply.adminMemberId}"/> · <fmt:formatDate value="${reply.createdAt}" pattern="yyyy-MM-dd HH:mm"/>
</p><div class="body"><c:out value="${reply.content}"/></div></section></c:forEach>
<c:if test="${empty replies and inquiry.usableFlag eq 'Y' and replyPolicyConfigured}">
<form method="post" action="<c:url value='/admin/suggestions/${inquiry.inquiryId}/reply'/>" data-submit-lock data-confirm="공식 답변을 등록하시겠습니까?"><input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>"><input type="hidden" name="revision" value="<c:out value='${inquiry.revision}'/>">
<div class="form-row"><label for="content">답변</label><textarea class="textarea" style="min-height:150px;height:150px" id="content" name="content" maxlength="5000" required placeholder="답변 내용을 입력하세요. 건의와 같은 공개 범위로 표시됩니다."></textarea></div>
<div class="form-actions"><button class="btn primary" type="submit" <c:if test="${preview}">disabled</c:if>>답변 등록</button>
</div>
</form></c:if>
<c:if test="${empty replies and not replyPolicyConfigured}">
<p class="notice-box">공식 답변 등록 정책을 팀과 연결한 후 답변을 작성할 수 있습니다.</p></c:if><c:if test="${inquiry.usableFlag ne 'Y'}">
<p class="notice-box warning">사용 중지 건의입니다. 답변은 읽기만 가능합니다.</p></c:if>
</div>
</div>
