<%@ page pageEncoding="UTF-8" %>
<%-- 권한 회수 창. 쓰기 전에 revokeModalId와 revokeApplicationId를 지정 --%>
<div class="modal" id="${revokeModalId}" aria-hidden="true">
	<form class="dialog" method="post" action="<c:url value='/admin/business/application/revoke'/>">
		<input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
		<input type="hidden" name="applicationId" value="${revokeApplicationId}">
		<div class="dialog-head">
			<h3>업체 권한 회수</h3>
			<button type="button" class="close" data-close aria-label="닫기">&times;</button>
		</div>
		<div class="dialog-body">
			<div class="notice-box danger" style="margin-bottom:12px;">
				회수하면 계정은 일반 회원으로 돌아가고, 시설은 담당 업체가 없는 상태가 됩니다.
				이미 열어 둔 화면과 그룹톡에서도 다음 요청부터 업체 기능이 막힙니다.
			</div>
			<div class="form-row">
				<label for="${revokeModalId}-reason">회수 사유</label>
				<input type="text" class="input" id="${revokeModalId}-reason" name="revokedReason" maxlength="160" required placeholder="예) 폐업 확인">
			</div>
		</div>
		<div class="dialog-foot">
			<button type="button" class="btn" data-close>취소</button>
			<button type="submit" class="btn danger solid">권한 회수</button>
		</div>
	</form>
</div>
