<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>한끼주차</title>
<link rel="icon" href="<c:url value='/resources/favicon.svg'/>">
<%@ include file="/WEB-INF/views/inc/user-head.jsp" %>
<link rel="stylesheet"
	href="<c:url value='/resources/css/business/business.css'/>">
<link rel="stylesheet" href="<c:url value='/resources/css/business/drawing-editor.css'/>">
</head>
<body>
	<%@ include file="/WEB-INF/views/inc/header.jsp"%>

	<div class="wrap">
		<%@ include file="/WEB-INF/views/business/inc/sidebar.jsp"%>

		<div class="business-main">
			<div class="business-head">
				<div>
					<h1>도면 편집</h1>
					<p>층과 줄을 만들고 배치를 다듬으세요. 점유 상태는 주차 현황에서 따로 관리해요. (F-22)</p>
				</div>
				<button type="button" class="btn primary" id="floorSave">도면
					저장</button>
			</div>

			<section class="business-card">
				<div class="card-head">
					<div class="fp-tabs" id="floorTabs">
						<c:forEach var="drawing" items="${drawingDtoList}" varStatus="status">
						    <button type="button"
						            class="${status.first ? 'on' : ''}"
						            data-drawing-id="${drawing.drawingId}">
						        <c:out value="${drawing.floorName}"/>
						    </button>
						</c:forEach>
						<c:if test="${empty drawingDtoList}">
						    <p id="floorEmptyMessage" class="help">
						        등록된 도면이 없습니다. 층을 추가해주세요.
						    </p>
						</c:if>
						<span class="help" style="align-self: center; margin-left: 4px;">층별 도면</span>
					</div>
					<div>
						<button type="button" class="btn line sm" id="floorAdd">+ 층 추가</button>
						<button type="button" class="btn line sm del" id="floorDelete">- 층 삭제</button>
					</div>
				</div>

				<div class="fp-tools">
					<label>줄별 면수 <input type="number" id="rowCount" value="1" min="1" max="10"></label>
					<button type="button" class="btn line sm" id="rowAdd">주차면 한 줄 생성</button>
					<span class="fp-sep"></span>
					<button type="button" class="btn line sm" data-add="entrance">입구</button>
					<button type="button" class="btn line sm" data-add="exit">출구</button>
					<button type="button" class="btn line sm" data-add="pillar">기둥</button>
					<button type="button" class="btn line sm" data-add="aisle">통로</button>
					<button type="button" class="btn line sm" data-add="arrow">화살표</button>
					<span class="fp-sep"></span>
					<span class="fp-type-key">
						<i class="normal">일반</i>
						<i class="dis">장애인</i>
						<i class="ev">전기차</i>
					</span>
				</div>

				<div class="fp-edit">
					<div class="fp-canvas-scroll">
						<div class="fp-canvas edit" id="floorEdit">
						    <c:forEach var="drawingDto" items="${drawingDtoList}" varStatus="status">
						        <div class="fp-floor"
						             data-drawing-id="${drawingDto.drawingId}"
						             data-width="${drawingDto.width}"
						             data-height="${drawingDto.height}"
						             <c:if test="${!status.first}">hidden</c:if>>
						        </div>
						    </c:forEach>
						</div>
					</div>
					<aside class="fp-panel" id="fpPanel">
						<h3>선택 요소</h3>
						<div id="fpPanelBody">
							도면에서 요소를 고르세요.
						</div>
					</aside>
				</div>

				<div class="business-card-foot">
					<span class="help">요소를 끌어서 옮기거나, 고른 뒤 오른쪽에서 편집하세요. 도면 저장은 현황
						유효시간(20분)을 늘리지 않아요.</span>
					<a href="<c:url value='/business/parking/status'/>" class="btn line sm">주차 현황 관리 →</a>
				</div>
			</section>
		</div>
	</div>
<template id="savedDrawingObjects">
    <c:forEach var="g" items="${groupDtoList}">
        <div class="saved-group" data-drawing="${g.drawingId}" data-id="${g.drawingGroupId}"
             data-name="<c:out value='${g.groupName}'/>" data-x="${g.posX}" data-y="${g.posY}"
             data-width="${g.width}" data-height="${g.height}" data-angle="${g.angle}"></div>
    </c:forEach>
    <c:forEach var="e" items="${elementDtoList}">
        <div class="saved-element" data-drawing="${e.drawingId}" data-id="${e.elementId}"
             data-group="${e.drawingGroupId}" data-type="${e.elementTypeId}" data-space="${e.spaceType}"
             data-number="<c:out value='${e.spaceNumber}'/>" data-name="<c:out value='${e.displayName}'/>"
             data-x="${e.posX}" data-y="${e.posY}" data-width="${e.width}" data-height="${e.height}"
             data-angle="${e.angle}"></div>
    </c:forEach>
</template>
</body>
<script src="https://code.jquery.com/jquery-4.0.0.js"></script>
<script type="text/javascript">

	// 드래그를 시작할 때 포인터의 화면 기준 좌표
	let startPointerX = null;
	let startPointerY = null;
	
	// 드래그를 시작할 때 요소의 캔버스 기준 좌표
	let startElementX = null;
	let startElementY = null;
	
	let isDragging = false;
	
	// 저장할 때 서버에 전달할 기존 도면 삭제 목록
	const deletedDrawingIds = [];
	
	
	
	//현재 선택된 요소
	let selected = null;
	
    const elementTypes = [
        <c:forEach var="elementType" items="${elementTypeDtoList}" varStatus="status">
            {
                elementTypeId: "${elementType.elementTypeId}",
                elementCode: "${elementType.elementCode}",
                baseWidth: Number("${elementType.baseWidth}"),
                baseHeight: Number("${elementType.baseHeight}")
            }<c:if test="${!status.last}">,</c:if>
        </c:forEach>
    ];

    const spaceType = elementTypes.find(elementType => elementType.elementCode === 'space');
    const entranceType = elementTypes.find(elementType => elementType.elementCode === 'entrance');
    const exitType = elementTypes.find(elementType => elementType.elementCode === 'exit');
    const pillarType = elementTypes.find(elementType => elementType.elementCode === 'pillar');
    const aisleType = elementTypes.find(elementType => elementType.elementCode === 'aisle');
    const arrowType = elementTypes.find(elementType => elementType.elementCode === 'arrow');
    
 	// 각 층에 DB에 저장된 도면 크기 적용
    $('#floorEdit > .fp-floor').each((index, floor) => {
        const $floor = $(floor);

        $floor.css({
            width: Number($floor.attr('data-width')),
            height: Number($floor.attr('data-height'))
        });
    });

    // 처음에는 첫 번째 층을 편집 대상으로 지정
    let $currentFloor = $('#floorEdit > .fp-floor').first();

    // 외부 캔버스도 현재 층의 크기에 맞춤
    if ($currentFloor.length) {
        $('#floorEdit').css({
            width: Number($currentFloor.attr('data-width')),
            height: Number($currentFloor.attr('data-height'))
        });
    }
    
    
	function renderDrawing() {
        const saved = document.getElementById('savedDrawingObjects').content;
        const floors = new Map();
        const groups = new Map();
        $('#floorEdit > .fp-floor').each((index, floor) => {
            floors.set(floor.dataset.drawingId, floor);
        });

        function applyGeometry($object, data) {
            $object.attr('data-angle', data.angle).css({
                position: 'absolute', boxSizing: 'border-box',
                left: Number(data.x), top: Number(data.y),
                width: Number(data.width), height: Number(data.height),
                transform: 'rotate(' + Number(data.angle) + 'deg)'
            });
        }

        for (const record of saved.querySelectorAll('.saved-group')) {
            const data = record.dataset;
            const $row = $('<div>', {
                class: 'fp-row fp-object',
                'data-group-name': data.name,
                'data-drawing-group-id': data.id
            }).appendTo(floors.get(data.drawing));
            applyGeometry($row, data);
            groups.set(data.id, $row[0]);
        }

        for (const record of saved.querySelectorAll('.saved-element')) {
            const data = record.dataset;
            const type = elementTypes.find(item => String(item.elementTypeId) === data.type);
            const parent = data.group ? groups.get(data.group) : floors.get(data.drawing);
            if (!parent) continue;

            const code = type ? type.elementCode : '';
            const $item = $('<div>', {
                class: 'fp-item',
                'data-element-id': data.id,
                'data-element-type-id': data.type,
                'data-display-name': data.name,
                'data-space-number': data.number
            }).appendTo(parent);
            if (!data.group) $item.addClass('fp-object');
            if (code === 'space' || data.space) {
                $item.addClass('spot ' + (data.space || 'NORMAL').toLowerCase());
                $('<span>', {class: 'fp-space-name', text: data.name}).appendTo($item);
            } else {
                const labels = {entrance: '입구', exit: '출구', pillar: '기둥', aisle: '통로', arrow: '→'};
                $item.addClass(code).text(data.name || labels[code] || code);
            }
            applyGeometry($item, data);
        }
        groups.forEach(row => updateSpaceNames(row));
    }
    renderDrawing();
	
	
	// 저장 전 새 도면을 구분할 임시 번호
	let nextTemporaryFloorNumber = 1;

	$('#floorAdd').on('click', () => {
	    const temporaryDrawingId = 'new-' + nextTemporaryFloorNumber++;

	    // 신규 도면 기본 크기
	    const drawingWidth = 800;
	    const drawingHeight = 600;

	    // 기존 층 이름과 겹치지 않는 기본 이름 생성
	    const existingFloorNames = $('#floorTabs > button')
	        .map((index, button) => $(button).text().trim())
	        .get();

	    let floorNumber = 1;

	    while (existingFloorNames.includes('B' + floorNumber)) {
	        floorNumber++;
	    }

	    const floorName = 'B' + floorNumber;

	    // 층 버튼 생성
	    const $button = $('<button>', {
	        type: 'button',
	        'data-drawing-id': temporaryDrawingId,
	        text: floorName
	    });

	    // 안내 문구가 있다면 그 앞에 버튼 추가
	    const $help = $('#floorTabs > .help').first();

	    if ($help.length) {
	        $button.insertBefore($help);
	    } else {
	        $button.appendTo('#floorTabs');
	    }

	    // 해당 층의 빈 도면 생성
	    const $floor = $('<div>', {
	        class: 'fp-floor',
	        'data-drawing-id': temporaryDrawingId,
	        'data-width': drawingWidth,
	        'data-height': drawingHeight
	    }).css({
	        width: drawingWidth,
	        height: drawingHeight
	    }).prop('hidden', true);

	    $floor.appendTo('#floorEdit');

	    // 생성한 층을 바로 선택
	    selectFloor($floor, $button);
	});
	
	
	//층 삭제
		$('#floorDelete').on('click', () => {
	    if (!$currentFloor.length) {
	        alert('삭제할 층이 없습니다.');
	        return;
	    }
	
	    const drawingId = $currentFloor.attr('data-drawing-id');
	
	    const $currentButton = $('#floorTabs > button')
	        .filter((index, button) => {
	            return $(button).attr('data-drawing-id') === drawingId;
	        });
	
	    const floorName = $currentButton.text().trim();
	
	    if (!confirm(floorName + ' 층과 배치된 모든 요소를 삭제할까요?')) {
	        return;
	    }
	
	    // 기존 DB 도면만 삭제 목록에 보관
	    // new-로 시작하는 도면은 아직 DB에 저장하지 않은 신규 도면
	    if (drawingId && !drawingId.startsWith('new-')) {
	        if (!deletedDrawingIds.includes(drawingId)) {
	            deletedDrawingIds.push(drawingId);
	        }
	    }
	
	    // 선택 요소와 드래그 상태 해제
	    isDragging = false;
	    selectElement(null);
	
	    // 해당 층의 도면과 버튼 제거
	    $currentFloor.remove();
	    $currentButton.remove();
	
	    // 현재 층을 빈 jQuery 객체로 초기화
	    $currentFloor = $();
	
	    // 남아 있는 첫 번째 층 선택
	    const $nextButton = $('#floorTabs > button').first();
	
	    if ($nextButton.length) {
	        const nextDrawingId = $nextButton.attr('data-drawing-id');
	
	        const $nextFloor = $('#floorEdit > .fp-floor')
	            .filter((index, floor) => {
	                return $(floor).attr('data-drawing-id') === nextDrawingId;
	            });
	
	        selectFloor($nextFloor, $nextButton);
	    } else {
	        // 모든 층을 삭제한 경우 빈 상태 표시
	        $('#floorEmptyMessage').remove();
	
	        $('<p>', {
	            id: 'floorEmptyMessage',
	            class: 'help',
	            text: '등록된 도면이 없습니다. 층을 추가해주세요.'
	        }).appendTo('#floorEdit');
	    }
	});
	
	
	//주차면 이름 갱신 함수
	function updateSpaceNames(row) {
	    const groupName = $(row).attr('data-group-name');

	    $(row).children('.spot').each((index, space) => {
	        const spaceNumber = $(space).attr('data-space-number');

	        $(space).children('.fp-space-name')
	            .text(groupName + '-' + spaceNumber);
	    });
	}
	
	
	let nextGroupNumber = 1;
	
	//주차면수 1줄 추가
	$('#rowAdd').on('click', () => {
		
		if (!$currentFloor.length) {
		    alert('먼저 도면을 선택하거나 생성해주세요.');
		    return;
		}
		//생설할 면수
	    const spaceCount = Number($('#rowCount').val());

		//예외처리
	    if (!Number.isInteger(spaceCount) || spaceCount < 1 || spaceCount > 10) {
	        return;
	    }
	
	 	// 현재 층 안에서만 그룹 이름 중복 확인
	    const existingNames = $currentFloor.children('.fp-row')
	        .map((index, row) => {
	            return $(row).attr('data-group-name');
	        }).get();
	
	    let groupName = 'Group' + nextGroupNumber++;
	
	    //중복 그룹이름 검사
	    while (existingNames.includes(groupName)) {
	        groupName = 'Group' + nextGroupNumber++;
	    }
	
	    const $row = $('<div>', {
	        class: 'fp-row fp-object',
	        'data-group-name': groupName
	    }).css({
	        left: 20,
	        top: 20
	    });
	
	    for (let index = 0; index < spaceCount; index++) {
	    	//기본 요소 번호 설정
	        const spaceNumber = String(index + 1).padStart(2, '0');
	
	        const $space = $('<div>', {
	            class: 'fp-item spot normal',
	            'data-element-type-id': spaceType.elementTypeId,
	            'data-space-number': spaceNumber,
	            width: Number(spaceType.baseWidth),
	            height: Number(spaceType.baseHeight)
	        });
	
	        $('<span>', {
	            class: 'fp-space-name'
	        }).appendTo($space);
	
	        $space.appendTo($row);
	    }
	
	    updateSpaceNames($row[0]);
	
	    $row.appendTo($currentFloor);
	    
	    selectElement($row[0]);
	});

	// 입구 추가
	$('.fp-tools button[data-add="entrance"]').on('click', () => {
	    
		if (!entranceType) {
	    	return;
	    }
		
	    if (!$currentFloor.length) {
	        alert('먼저 도면을 선택하거나 생성해주세요.');
	        return;
	    }
	    
	    const $entrance = $('<div>', {
	        class: 'fp-item entrance fp-object',
	        'data-element-type-id': entranceType.elementTypeId,
	        'data-angle': 0,
	        text: '입구'
	    }).css({
	        left: 20,
	        top: 20,
	        width: Number(entranceType.baseWidth),
	        height: Number(entranceType.baseHeight),
	        touchAction: 'none'
	    });

	    $entrance.appendTo($currentFloor);
	    selectElement($entrance[0]);
	});

	// 출구 추가
	$('.fp-tools button[data-add="exit"]').on('click', () => {
	    
		if (!exitType) {
	    	return;
	    }
	    
		if (!$currentFloor.length) {
	        alert('먼저 도면을 선택하거나 생성해주세요.');
	        return;
	    }
		
	    const $exit = $('<div>', {
	        class: 'fp-item exit fp-object',
	        'data-element-type-id': exitType.elementTypeId,
	        'data-angle': 0,
	        text: '출구'
	    }).css({
	        left: 20,
	        top: 20,
	        width: Number(exitType.baseWidth),
	        height: Number(exitType.baseHeight),
	        touchAction: 'none'
	    });

	    $exit.appendTo($currentFloor);
	    selectElement($exit[0]);
	});

	// 기둥 추가
	$('.fp-tools button[data-add="pillar"]').on('click', () => {
	    
		if (!pillarType) {
			return;
		}
	    
		if (!$currentFloor.length) {
	        alert('먼저 도면을 선택하거나 생성해주세요.');
	        return;
	    }
		
	    const $pillar = $('<div>', {
	        class: 'fp-item pillar fp-object',
	        'data-element-type-id': pillarType.elementTypeId,
	        'data-angle': 0,
	        text: '기둥'
	    }).css({
	        left: 20,
	        top: 20,
	        width: Number(pillarType.baseWidth),
	        height: Number(pillarType.baseHeight),
	        touchAction: 'none'
	    });

	    $pillar.appendTo($currentFloor);
	    selectElement($pillar[0]);
	});

	// 통로 추가
	$('.fp-tools button[data-add="aisle"]').on('click', () => {
	    
		if (!aisleType) {
			return;
		}
		
	    if (!$currentFloor.length) {
	        alert('먼저 도면을 선택하거나 생성해주세요.');
	        return;
	    }
	    
	    const $aisle = $('<div>', {
	        class: 'fp-item aisle fp-object',
	        'data-element-type-id': aisleType.elementTypeId,
	        'data-angle': 0,
	        text: '통로'
	    }).css({
	        left: 20,
	        top: 20,
	        width: Number(aisleType.baseWidth),
	        height: Number(aisleType.baseHeight),
	        touchAction: 'none'
	    });

	    $aisle.appendTo($currentFloor);
	    selectElement($aisle[0]);
	});

	// 화살표 추가
	$('.fp-tools button[data-add="arrow"]').on('click', () => {
	    
		if (!arrowType) {
			return;
		}
		
	    if (!$currentFloor.length) {
	        alert('먼저 도면을 선택하거나 생성해주세요.');
	        return;
	    }
	    
	    const $arrow = $('<div>', {
	        class: 'fp-item arrow fp-object',
	        'data-element-type-id': arrowType.elementTypeId,
	        'data-angle': 0,
	        text: '→'
	    }).css({
	        left: 20,
	        top: 20,
	        width: Number(arrowType.baseWidth),
	        height: Number(arrowType.baseHeight),
	        touchAction: 'none'
	    });

	    $arrow.appendTo($currentFloor);
	    selectElement($arrow[0]);
	});
	
	
	
	// 층 선택
	$('#floorTabs').on('click', '> button', (evt) => {
	    const $button = $(evt.currentTarget);
	    const drawingId = $button.attr('data-drawing-id');
	
	    if (!drawingId) return;
	
	    const $nextFloor = $('#floorEdit > .fp-floor')
	        .filter((index, floor) => {
	            return $(floor).attr('data-drawing-id') === drawingId;
	        });
	
	    selectFloor($nextFloor, $button);
	});
	
	function selectFloor($nextFloor, $button) {
	    if (!$nextFloor.length) return;

	    // 이미 선택한 층이면 종료
	    if ($currentFloor.length &&
	        $currentFloor[0] === $nextFloor[0]) {
	        return;
	    }

	    // 기존 요소 선택과 드래그 상태 해제
	    isDragging = false;
	    selectElement(null);

	    // 기존 층이 없어도 빈 jQuery 객체에서는 오류 없이 넘어감
	    $currentFloor.prop('hidden', true);

	    $currentFloor = $nextFloor;
	    $currentFloor.prop('hidden', false);

	    $('#floorTabs > button').removeClass('on');
	    $button.addClass('on');

	    $('#floorEdit').css({
	        width: Number($currentFloor.attr('data-width')),
	        height: Number($currentFloor.attr('data-height'))
	    });

	    $('#floorEmptyMessage').remove();
	}
	
	
	
	//복사
	//삭제
	
	
	
	
	
	
	
	
	const $spaceAdd = $('<button>', {
		id: 'addSelectedSpace',
		class: 'btn',
		type: 'button',
		text: '주차면 추가'
	});

	const $spaceDel = $('<button>', {
		id: 'deleteSelectedSpace',
		class: 'btn del',
		type: 'button',
		text: '주차면 삭제'
	});

	const $rotateL = $('<button>', {
		id: 'rotateLeft',
		class: 'btn',
		type: 'button',
		text: '↶ 회전'
	});

	const $rotateR = $('<button>', {
		id: 'rotateRight',
		class: 'btn',
		type: 'button',
		text: '↷회전'
	});

	const $copy = $('<button>', {
		class: 'btn',
		type: 'button',
		text: '복사'
	});

	const $delete = $('<button>', {
		id: 'deleteSelectedObject',
		class: 'btn del',
		type: 'button',
		text: '삭제'
	});
	
	
	$('#fpPanelBody').on('click', '#rotateRight', () => {
	    if (!selected) return;

	    const currentAngle = Number($(selected).attr('data-angle') ?? 0);
	    const nextAngle = (currentAngle + 15 + 360) % 360;

	    $(selected)
	        .attr('data-angle', nextAngle)
	        .css('transform', 'rotate(' + nextAngle + 'deg)');
	});
	
	$('#fpPanelBody').on('click', '#rotateLeft', () => {
	    if (!selected) return;

	    const currentAngle = Number($(selected).attr('data-angle') ?? 0);
	    const nextAngle = (currentAngle - 15 + 360) % 360;

	    $(selected)
	        .attr('data-angle', nextAngle)
	        .css('transform', 'rotate(' + nextAngle + 'deg)');
	});
	
	
	//요소 선택
	function selectElement (element) {
	    // 이전 요소의 선택 테두리 제거
	    if (selected) {
	        $(selected).removeClass('sel');
	    }

	    //선택 요소 표시 UI 초기화
	    $('#fpPanelBody').text('');

	    // 새 선택 저장
	    selected = element;

	    // 선택 해제
	    if (!selected) {
	        $('#fpPanelBody').text('도면에서 요소를 고르세요.');
	        return;
	    }

	    // 선택 테두리 표시
	    $(selected).addClass('sel');

	    if ($(selected).hasClass('fp-row')) {
	        const row = selected;
	        const $spaces = $(row).children('.spot');
	        const $panel = $('#fpPanelBody');

	        const $groupField = $('<div>', { class: 'f-row' }).appendTo($panel);

	        $('<label>', {
	            for: 'groupName',
	            text: '그룹 이름'
	        }).appendTo($groupField);

	        const $groupInput = $('<input>', {
	            type: 'text',
	            id: 'groupName'
	        }).val($(row).attr('data-group-name')).appendTo($groupField);

	        const $selectField = $('<div>', { class: 'f-row' }).appendTo($panel);

	        $('<label>', {
	            for: 'spaceSelect',
	            text: '주차면 선택'
	        }).appendTo($selectField);

	        const $spaceSelect = $('<select>', {
	            id: 'spaceSelect'
	        }).appendTo($selectField);

	        //주차면 추가/삭제 버튼
	        const $spaceButtonField = $('<div>', { class: 'btn-row' }).appendTo($panel);
	        
	        $spaceAdd.appendTo($spaceButtonField);
	        $spaceDel.appendTo($spaceButtonField);
	        
	        const $numberField = $('<div>', { class: 'f-row' }).appendTo($panel);

	        $('<label>', {
	            for: 'spaceNumber',
	            text: '주차면 번호'
	        }).appendTo($numberField);

	        const $numberInput = $('<input>', {
	            type: 'number',
	            id: 'spaceNumber',
	            min: 1,
	            step: 1
	        }).appendTo($numberField);

	        // 번호가 바뀌어도 같은 주차면을 가리키도록 목록 값에는 순번을 사용
	        $spaces.each((index, space) => {
	            $('<option>', {
	                value: index,
	                text: $(space).children('.fp-space-name').text()
	            }).appendTo($spaceSelect);
	        });

	        function updateSelectedSpaceInput() {
	            const space = $spaces.get(Number($spaceSelect.val()));

	            $numberInput.val($(space).attr('data-space-number'));
	        }

	        function refreshNames() {
	            updateSpaceNames(row);

	            $spaceSelect.children('option').each((index, option) => {
	                $(option).text(
	                    $spaces.eq(index).children('.fp-space-name').text()
	                );
	            });
	        }

	        $groupInput.on('change', () => {
	            const groupName = $groupInput.val().trim();

	            const duplicateExists = $('#floorEdit > .fp-row').get().some(otherRow => {
	                return otherRow !== row
	                    && $(otherRow).attr('data-group-name') === groupName;
	            });

	            if (!groupName || duplicateExists) {
	                alert('비어 있지 않은, 다른 그룹과 겹치지 않는 이름을 입력하세요.');
	                $groupInput.val($(row).attr('data-group-name'));
	                return;
	            }

	            $(row).attr('data-group-name', groupName);
	            refreshNames();
	        });

	        $spaceSelect.on('change', updateSelectedSpaceInput);

	        $numberInput.on('change', () => {
	            const space = $spaces.get(Number($spaceSelect.val()));
	            const number = Number($numberInput.val());
	            const spaceNumber = String(number).padStart(2, '0');

	            const duplicateExists = $spaces.get().some(otherSpace => {
	                return otherSpace !== space
	                    && $(otherSpace).attr('data-space-number') === spaceNumber;
	            });

/* 	            if (!Number.isSafeInteger(number) || number < 1 || duplicateExists) {
	                alert('같은 그룹 안에서 겹치지 않는 양의 정수를 입력하세요.');
	                updateSelectedSpaceInput();
	                return;
	            } */

	            $(space).attr('data-space-number', spaceNumber);
	            refreshNames();
	        });

	        const $kindField = $('<div>', { class: 'f-row' }).appendTo($panel);
	        $('<label>', { for: 'spaceKind', text: '주차면 종류' }).appendTo($kindField);
	        const $kindSelect = $('<select>', { id: 'spaceKind' }).appendTo($kindField);
	        [['NORMAL', '일반'], ['DIS', '장애인'], ['EV', '전기차']].forEach(([value, text]) => {
	            $('<option>', { value, text }).appendTo($kindSelect);
	        });
	        function selectedSpaceKind() {
	            const space = $($spaces.get(Number($spaceSelect.val())));
	            if (space.hasClass('dis')) return 'DIS';
	            if (space.hasClass('ev')) return 'EV';
	            return 'NORMAL';
	        }
	        function showSpaceKind() {
	            $kindSelect.val(selectedSpaceKind());
	        }
	        $spaceSelect.on('change', showSpaceKind);
	        $kindSelect.on('change', () => {
	            $($spaces.get(Number($spaceSelect.val())))
	                .removeClass('normal dis ev')
	                .addClass($kindSelect.val().toLowerCase());
	        });
	        showSpaceKind();


	        const $buttonField = $('<div>', { class: 'btn-row' }).appendTo($panel);
	        
	        $rotateL.appendTo($buttonField);
	        $rotateR.appendTo($buttonField);
	        $copy.appendTo($buttonField);
	        $delete.appendTo($buttonField);
	        
	        
	        
	        updateSelectedSpaceInput();
	        
	        
	        
	    } else {
	        // 입구·출구·기둥·통로 등은 그룹 이름과 번호 입력란을 만들지 않음
	        $('<p>', {
	            class: 'help',
	            text: '선택한 요소의 크기와 회전을 설정하세요.'
	        }).appendTo('#fpPanelBody');
	        
	        const $buttonField = $('<div>', { class: 'btn-row' }).appendTo('#fpPanelBody');
	        
	        $rotateL.appendTo($buttonField);
	        $rotateR.appendTo($buttonField);
	        $copy.appendTo($buttonField);
	        $delete.appendTo($buttonField);
	    }

	
	}
	

	$('#floorEdit').on('pointerdown', (evt) => {
	    // 줄이나 개별 요소를 누른 경우에는 선택 유지
	    if ($(evt.target).closest('.fp-object').length) {
	    	return;
	    }

	    selectElement(null);
	});
	
	
	$('#floorEdit').on('pointerdown', '.fp-object', (evt) => {

	    
	    startPointerX = evt.clientX;
	    startPointerY = evt.clientY;

	    const row = evt.currentTarget;
	    
	    startElementX = row.offsetLeft;
	    startElementY = row.offsetTop;

	    isDragging = true;
	    row.setPointerCapture(evt.pointerId);
	    
	    selectElement(row);
	    
	});
	
	$('#floorEdit').on('pointermove', '.fp-object', (evt) => {
	    
		if (!isDragging) {
	    	return;
	    }

	    const row = evt.currentTarget;
	    const canvas = $(row).closest('.fp-floor')[0];
	    
	    if (!canvas) {
	    	return;
	    }

	    // 포인터가 이동한 만큼 새 좌표 계산
	    const nextX = startElementX + (evt.clientX - startPointerX);
	    const nextY = startElementY + (evt.clientY - startPointerY);

	    // 줄 전체가 들어갈 수 있는 최대 좌표
	    const maxX = Math.max(0, canvas.clientWidth - row.offsetWidth);
	    const maxY = Math.max(0, canvas.clientHeight - row.offsetHeight);

	    // 최소 0, 최대 maxX/maxY 범위로 제한
	    $(row).css({
	        left: Math.max(0, Math.min(nextX, maxX)),
	        top: Math.max(0, Math.min(nextY, maxY))
	    });
		
		
	});
	
	$('#floorEdit').on('pointerup pointercancel lostpointercapture'
			, '.fp-object'
			, () => {

		isDragging = false;
		
	});
	
	// 이미 DB에 저장된 객체만 소속 층의 삭제 목록에 기록
	function rememberDeletedId($floor, listName, databaseId) {
	    if (!databaseId) {
	    	return;
	    }

	    let deletedIds = $floor.data(listName);

	    if (!deletedIds) {
	        deletedIds = new Set();
	        $floor.data(listName, deletedIds);
	    }

	    deletedIds.add(databaseId);
	}

	// 선택한 그룹 전체 또는 단독 요소 삭제
	$('#fpPanelBody').on('click', '#deleteSelectedObject', () => {
	    if (!selected) return;

	    const $object = $(selected);
	    const $floor = $object.closest('.fp-floor');
	    const isGroup = $object.hasClass('fp-row');

	    const message = isGroup
	        ? '이 그룹과 안에 있는 주차면을 모두 삭제할까요?'
	        : '선택한 요소를 삭제할까요?';

	    if (!confirm(message)) {
	    	return;
	    }

	    if (isGroup) {
	        rememberDeletedId(
	            $floor, 'deletedGroupIds', $object.attr('data-drawing-group-id')
	        );
	    } else {
	        rememberDeletedId(
	            $floor, 'deletedElementIds', $object.attr('data-element-id')
	        );
	    }

	    selectElement(null);
	    $object.remove();
	});

	// 줄 안 칸을 왼쪽부터 다시 붙이고, 그룹 크기를 그 칸에 맞춘다.
	function packRowSpaces($row) {
	    const spaces = $row.children('.spot').get();
	    if (!spaces.length) {
	        return;
	    }
	    const placed = spaces.some(space => space.style.left !== '');
	    if (!placed) {
	        $row.css({ width: '', height: '' });
	        return;
	    }

	    const gap = 4;
	    const anchored = spaces.filter(space => space.style.top !== '');
	    const top = anchored.length
	        ? Math.min(...anchored.map(space => parseFloat(space.style.top) || 0))
	        : 0;
	    let cursor = 0;
	    spaces.forEach(space => {
	        space.style.position = 'absolute';
	        space.style.boxSizing = 'border-box';
	        space.style.left = cursor + 'px';
	        space.style.top = top + 'px';
	        cursor += space.offsetWidth + gap;
	    });

	    const last = spaces[spaces.length - 1];
	    const style = getComputedStyle($row[0]);
	    const width = parseFloat(style.borderLeftWidth) + parseFloat(style.paddingLeft)
	        + (parseFloat(last.style.left) || 0) + last.offsetWidth
	        + parseFloat(style.paddingRight) + parseFloat(style.borderRightWidth);
	    const contentHeight = Math.max(...spaces.map(space => space.offsetHeight));
	    const height = parseFloat(style.borderTopWidth) + parseFloat(style.paddingTop)
	        + top + contentHeight
	        + parseFloat(style.paddingBottom) + parseFloat(style.borderBottomWidth);
	    $row.css({ width: width, height: height });
	}

	// 선택한 줄 끝에 주차면 한 칸을 붙인다. 번호는 그 줄에서 비어 있는 다음 번호다.
	$('#fpPanelBody').on('click', '#addSelectedSpace', () => {
	    const $row = $(selected);
	    if (!$row.hasClass('fp-row')) return;
	    if (!spaceType || !spaceType.elementTypeId) {
	        alert('주차면 종류를 찾을 수 없습니다.');
	        return;
	    }
	    const $spaces = $row.children('.spot');
	    if ($spaces.length >= 10) {
	        alert('한 줄에는 주차면을 10개까지 넣을 수 있습니다.');
	        return;
	    }
	    const used = new Set($spaces.get().map(space => $(space).attr('data-space-number')));
	    let number = 1;
	    let spaceNumber = '01';
	    while (used.has(spaceNumber) && number < 100) {
	        number += 1;
	        spaceNumber = String(number).padStart(2, '0');
	    }
	    const $space = $('<div>', {
	        class: 'fp-item spot normal',
	        'data-element-type-id': spaceType.elementTypeId,
	        'data-space-number': spaceNumber,
	        width: Number(spaceType.baseWidth),
	        height: Number(spaceType.baseHeight)
	    });
	    $('<span>', { class: 'fp-space-name' }).appendTo($space);
	    $space.appendTo($row);
	    packRowSpaces($row);
	    updateSpaceNames($row[0]);
	    selectElement($row[0]);
	});

	// 그룹 안에서 드롭다운으로 고른 주차면 한 개 삭제
	$('#fpPanelBody').on('click', '#deleteSelectedSpace', () => {
	    const $row = $(selected);
	    if (!$row.hasClass('fp-row')) {
	    	return;
	    }

	    const selectedIndex = $('#spaceSelect').val();
	    if (selectedIndex == null) {
	    	return;
	    }

	    const $spaces = $row.children('.spot');
	    const $space = $spaces.eq(Number(selectedIndex));
	    if (!$space.length) {
	    	return;
	    }

	    // 마지막 면을 지우려면 그룹 삭제 버튼을 사용하도록 함
	    if ($spaces.length === 1) {
	        alert('마지막 주차면입니다. 그룹 전체를 지우려면 삭제 버튼을 사용해주세요.');
	        return;
	    }

	    const spaceName = $space.children('.fp-space-name').text();
	    if (!confirm(spaceName + ' 주차면을 삭제할까요?')) {
	    	return;
	    }

	    rememberDeletedId(
	        $row.closest('.fp-floor'), 'deletedElementIds', $space.attr('data-element-id')
	    );

	    $space.remove();
	    packRowSpaces($row);
	    selectElement($row[0]); // 드롭다운과 번호 입력란을 남은 면 기준으로 갱신
	});
	
	// 요소 한 개의 저장 데이터 수집
	function collectElementData(element) {
	    const $element = $(element);
	    const isSpace = $element.hasClass('spot');

	    const elementTypeId = $element.attr('data-element-type-id');

	    if (!elementTypeId) {
	        throw new Error('종류 ID가 없는 요소가 있습니다.');
	    }

	    return {
	        // 기존 요소는 불러올 때 data-element-id에 DB 번호를 넣어야 함
	        // 새 요소에는 없으므로 null
	        elementId: $element.attr('data-element-id') || null,
	        elementTypeId: elementTypeId,

	        spaceType: isSpace
	            ? ($element.hasClass('dis') ? 'DIS'
	                : $element.hasClass('ev') ? 'EV' : 'NORMAL')
	            : null,

	        spaceNumber: $element.attr('data-space-number') || null,
	        displayName: $element.attr('data-display-name') || null,

	        // 그룹 안이면 그룹 기준, 단독이면 층 기준 좌표
	        posX: element.style.left ? parseFloat(element.style.left) : element.offsetLeft,
	        posY: element.style.top ? parseFloat(element.style.top) : element.offsetTop,

	        // 회전 전 border-box 크기
	        width: $element.outerWidth(),
	        height: $element.outerHeight(),

	        // 요소 자체의 회전각
	        angle: Number($element.attr('data-angle') || 0)
	    };
	}

	// 모든 층의 저장 데이터 수집
	function collectDrawingSaveData() {
	    const parkingId = '${pdto.parkingId}';

	    if (!parkingId) {
	        throw new Error('주차장 번호가 없습니다.');
	    }

	    const drawings = [];

	    // 현재 보이는 층뿐 아니라 숨겨진 층도 모두 수집
	    $('#floorEdit > .fp-floor').each((floorIndex, floor) => {
	        const $floor = $(floor);
	        const drawingKey = $floor.attr('data-drawing-id');

	        const $button = $('#floorTabs > button').filter((index, button) => {
	            return $(button).attr('data-drawing-id') === drawingKey;
	        });

	        // 숨겨진 층은 offset 좌표가 0이 될 수 있어
	        // 측정하는 동안만 표시하고 끝나면 원래 상태로 복원
	        const wasHidden = floor.hidden;
	        floor.hidden = false;

	        try {
	            const groups = [];
	            const elements = [];

	            // 그룹과 그룹 안의 주차면 수집
	            $floor.children('.fp-row').each((groupIndex, group) => {
	                const $group = $(group);
	                const groupElements = [];

	                $group.children('.fp-item').each((index, element) => {
	                    groupElements.push(collectElementData(element));
	                });

	                groups.push({
	                    drawingGroupId:
	                        $group.attr('data-drawing-group-id') || null,

	                    groupName: $group.attr('data-group-name'),
	                    posX: parseFloat(group.style.left),
	                    posY: parseFloat(group.style.top),
	                    width: $group.outerWidth(),
	                    height: $group.outerHeight(),
	                    angle: Number($group.attr('data-angle') || 0),

	                    // 이 그룹에 속한 주차면 목록
	                    elements: groupElements
	                });
	            });

	            // 층 바로 아래의 단독 요소만 수집
	            // 그룹 안 주차면은 위에서 수집했으므로 중복되지 않음
	            $floor.children('.fp-item').each((index, element) => {
	                elements.push(collectElementData(element));
	            });

	            drawings.push({
	                drawingId: drawingKey.startsWith('new-') ? null : drawingKey,
	                clientKey: drawingKey,
	                floorName: $button.text().trim(),
	                floorOrder: floorIndex + 1,

	                // 기존 도면 이름은 불러올 때 이 속성에 보관
	                drawingName: $floor.attr('data-drawing-name') || null,

	                width: Number($floor.attr('data-width')),
	                height: Number($floor.attr('data-height')),

	                deletedGroupIds: Array.from($floor.data('deletedGroupIds') || []),
	                deletedElementIds: Array.from($floor.data('deletedElementIds') || []),
	                groups: groups,
	                elements: elements
	            });
	        } finally {
	            // 오류가 발생하더라도 원래 표시 상태 복원
	            floor.hidden = wasHidden;
	        }
	    });

	    return {
	        parkingId: parkingId,
	        deletedDrawingIds: [...deletedDrawingIds],
	        drawings: drawings
	    };
	}
	
	$('#floorSave').on('click', () => {
	    try {
	        const saveData = collectDrawingSaveData();
            $('#floorSave').prop('disabled', true);
	        
	        $.ajax({
	            url: '<c:url value="/business/parking/drawing/save"/>',
	            method: 'POST',
	            contentType: 'application/json; charset=UTF-8',
	            data: JSON.stringify(saveData)
	        }).done(() => {
	        	alert('저장됐습니다.');
	            location.reload();
	        }).fail((xhr) => {
	            $('#floorSave').prop('disabled', false);
                alert('도면 저장에 실패했습니다.');
                console.error('도면 전송 실패', xhr.status, xhr.responseText);
	        });
	        
	        
	    } catch (error) {
	        alert(error.message);
	        console.error(error);
	    }
	});
	
	
	
</script>

</html>
