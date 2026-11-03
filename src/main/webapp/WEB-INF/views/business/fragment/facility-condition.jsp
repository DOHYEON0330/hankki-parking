<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<section class="business-card">
	<div class="card-head">
		<h2>시설 조건</h2>
	</div>
	<div class="condition-list">
		<c:if test="${fdto.facilityType eq 'PARKING'}">
			<label class="condition-item"><input type="checkbox" name="conditions" value="condition1" checked>
				 전기차 구역
			</label> 
			<label class="condition-item"><input type="checkbox" name="conditions" value="condition2" checked>
			 	장애인 전용면
			 </label> 
			 <label class="condition-item"><input type="checkbox" name="conditions" value="condition3">
				 무료 주차
			</label> 
			<label class="condition-item"><input type="checkbox" name="conditions" value="condition4" checked>
				 대형차 가능
			</label>
		</c:if>
	</div>
	<p class="help">확인된 조건만 선택하세요. 체크하지 않은 조건은 이용자 필터에서 만족한 것으로 보지 않아요.</p>
</section>