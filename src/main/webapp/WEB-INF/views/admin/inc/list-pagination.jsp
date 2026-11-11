<%@ page pageEncoding="UTF-8" %>
<%-- 지금 검색 조건을 그대로 두고 page만 바꾼다. 쓰기 전에 paginationUrl을 c:set으로 지정 --%>
<c:if test="${totalPages gt 1}">
<c:set var="pageStart" value="${search.page - 2 lt 1 ? 1 : search.page - 2}"/>
<c:set var="pageEnd" value="${pageStart + 4 gt totalPages ? totalPages : pageStart + 4}"/>
<nav class="pagination" aria-label="페이지 이동">
<c:forEach var="number" begin="${pageStart - 1}" end="${pageEnd + 1}">
<c:if test="${number ge 1 and number le totalPages}">
<c:url var="numberUrl" value="${paginationUrl}"><c:forEach items="${paramValues}" var="entry"><c:if test="${entry.key ne 'page'}"><c:forEach items="${entry.value}" var="value"><c:param name="${entry.key}" value="${value}"/></c:forEach></c:if></c:forEach><c:param name="page" value="${number}"/></c:url>
<a href="<c:out value='${numberUrl}'/>" class="${number eq search.page ? 'active' : ''}"><c:choose><c:when test="${number lt pageStart}">&lsaquo;</c:when><c:when test="${number gt pageEnd}">&rsaquo;</c:when><c:otherwise>${number}</c:otherwise></c:choose></a>
</c:if>
</c:forEach>
</nav>
</c:if>
