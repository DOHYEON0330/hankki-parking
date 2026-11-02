<%@ page pageEncoding="UTF-8" %>
<c:set var="writeEnabled" value="${not preview and dbConnected}"/>
      <c:if test="${preview}">
<div class="sa-preview-note" role="status">화면 미리보기 · 격리된 테스트 데이터 · 저장/상태 변경 비활성</div></c:if>
      <c:if test="${not preview and databaseUnavailable}">
        <div class="sa-alert sa-alert-warning" role="status"><strong>데이터 연결을 확인해 주세요.</strong><span>현재 화면의 실제 데이터 조회·변경은 연결되지 않았습니다.</span>
</div>
      </c:if>
      <c:if test="${not empty successMessage}">
<div class="sa-alert sa-alert-success" role="status"><c:out value="${successMessage}" />
</div></c:if>
      <c:if test="${not empty errorMessage}">
<div class="sa-alert sa-alert-danger" role="alert"><c:out value="${errorMessage}" />
</div></c:if>
