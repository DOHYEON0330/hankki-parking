param([string]$FixtureUrl='http://127.0.0.1:8096/admin-fixture',[string]$ApplicationUrl='http://127.0.0.1:8095/hankki')
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Net.Http
$client=New-Object System.Net.Http.HttpClient
$client.Timeout=[TimeSpan]::FromSeconds(10)
$results=New-Object System.Collections.Generic.List[object]
$script:logoutHeaderChecks=0
function Check-Page([string]$base,[string]$path,[int]$expected,[string]$contains='',[string]$method='GET') {
    $message=New-Object System.Net.Http.HttpRequestMessage([System.Net.Http.HttpMethod]::new($method),($base+$path))
    $response=$null
    try {
        try { $response=$client.SendAsync($message).GetAwaiter().GetResult() }
        catch {
            $results.Add([PSCustomObject]@{method=$method;path=$path;expected=$expected;actual=$null;result='FAIL';error='Request failed or exceeded the 10-second limit'})
            throw "HTTP request failed: $method $path. Ensure Tomcat and Oracle are ready before verification."
        }
        $body=$response.Content.ReadAsStringAsync().GetAwaiter().GetResult()
        $actual=[int]$response.StatusCode
        $pass=($actual -eq $expected) -and (-not $contains -or $body.Contains($contains))
        if($body.Contains('<header class="sa-header topbar">')) {
            $logout=[regex]::Match($body,'(?s)<button\b(?=[^>]*\bid="admin-logout")(?<attributes>[^>]*)>(?<label>.*?)</button>')
            $attributes=$logout.Groups['attributes'].Value
            # The fixture has no real session, so only the application may submit the shared logout.
            if($base -eq $FixtureUrl) {
                $safeLogout=$logout.Success -and $attributes.Contains('type="button"') -and
                    [regex]::IsMatch($attributes,'(?:^|\s)disabled(?:\s|=|$)') -and
                    $attributes.Contains('aria-describedby="admin-logout-status"') -and
                    -not [regex]::IsMatch($attributes,'(?i)\b(?:href|form|formaction|onclick)\s*=') -and
                    $logout.Groups['label'].Value.Contains('로그아웃') -and
                    $logout.Groups['label'].Value.Contains('미리보기')
            } else {
                $safeLogout=$logout.Success -and $attributes.Contains('type="submit"') -and
                    -not [regex]::IsMatch($attributes,'(?:^|\s)disabled(?:\s|=|$)') -and
                    [regex]::IsMatch($body,'<form method="post" action="[^"]*/auth/logout">') -and
                    $logout.Groups['label'].Value.Contains('로그아웃')
            }
            $pass=$pass -and $safeLogout
            $pass=$pass -and [regex]::IsMatch($body,'(?s)<button\b(?=[^>]*id="admin-account-toggle")(?=[^>]*aria-expanded="false")(?=[^>]*aria-controls="admin-account-panel")[^>]*>') -and
                [regex]::IsMatch($body,'(?s)<div\b(?=[^>]*id="admin-account-panel")(?=[^>]*\shidden(?:\s|>|=))[^>]*>')
            # The administrator account panel has one action: the shared logout.
            # Member actions must not be reintroduced by another JSP or stale deployment.
            $pass=$pass -and ([regex]::Matches($body,'<button\b[^>]*class="sa-account-item(?:\s[^"]*)?"').Count -eq 1)
            $script:logoutHeaderChecks++
        }
        $results.Add([PSCustomObject]@{method=$method;path=$path;expected=$expected;actual=$actual;result=$(if($pass){'PASS'}else{'FAIL'})})
        if(-not $pass){throw "HTTP check failed: $method $path expected=$expected actual=$actual"}
        return $body
    } finally {
        if($response){$response.Dispose()}
        $message.Dispose()
    }
}
try {
    foreach($path in @('/admin/dashboard','/admin/community','/admin/community?page=2','/admin/community?kind=comments','/admin/community/posts/1','/admin/community/comments/1','/admin/suggestions','/admin/suggestions/1','/admin/notices','/admin/notices/new','/admin/reviews','/admin/reviews?page=2','/admin/reviews/1','/admin/reviews/requests','/admin/reviews/requests/1')) {
        $body=Check-Page $FixtureUrl $path 200 '화면 미리보기'
        if ($path -eq '/admin/notices') { $noticeList=$body }
    }
    $noticeLink=[regex]::Match($noticeList,'href="[^"]*/admin/notices/([0-9]+)"')
    if (-not $noticeLink.Success) { throw 'The isolated fixture notice is missing from the list.' }
    $noticeId=$noticeLink.Groups[1].Value
    $null=Check-Page $FixtureUrl "/admin/notices/$noticeId" 200 '화면 검증용 공지'
    $null=Check-Page $FixtureUrl "/admin/notices/$noticeId/edit" 200 '수정 저장'
    $null=Check-Page $FixtureUrl '/admin/community?q=__missing__' 200 '검색 조건에 맞는 콘텐츠가 없습니다.'
    $null=Check-Page $FixtureUrl '/admin/community?kind=tblMember' 400
    $null=Check-Page $FixtureUrl '/admin/reviews/999999' 404
    $null=Check-Page $FixtureUrl '/admin/community/posts/1/visibility' 405 '' 'POST'
    $null=Check-Page $FixtureUrl '/admin/suggestions/1/reply' 405 '' 'POST'
    $null=Check-Page $FixtureUrl '/admin/notices' 405 '' 'POST'
    foreach($path in @('/resources/css/admin/admin.css','/resources/css/admin/admin-reference.css','/resources/images/admin/logo-mark.svg','/resources/js/admin/admin.js')) {$null=Check-Page $FixtureUrl $path 200}
    foreach($path in @('/admin/dashboard','/admin/notices','/admin/community','/admin/reviews/1','/admin/suggestions/1')) {$null=Check-Page $ApplicationUrl $path 503 '로그인 세션 연동 계약이 설정되지 않았습니다.'}
    $null=Check-Page $ApplicationUrl '/WEB-INF/classes/com/hankki/app/map/MapController.class' 404
    $null=Check-Page $ApplicationUrl '/index' 200
    $null=Check-Page $ApplicationUrl '/' 200 'class="gnb"'
    foreach($path in @('/resources/css/common/layout.css','/resources/images/logo.png','/resources/favicon.svg')) {$null=Check-Page $ApplicationUrl $path 200}
    foreach($path in @('/admin/points/settings','/admin/points/settings?policyId=1','/admin/points','/admin/points?tab=members','/admin/points/members/2','/admin/points?status=CREDIT&from=2026-11-02&to=2026-11-02')) {$null=Check-Page $FixtureUrl $path 200 '화면 미리보기'}
    $null=Check-Page $FixtureUrl '/admin/points?tab=members&q=__missing__' 200 '검색 조건에 맞는 회원이 없습니다.'
    $null=Check-Page $FixtureUrl '/admin/points?q=__missing__' 200 '검색 조건에 맞는 포인트 거래가 없습니다.'
    $null=Check-Page $FixtureUrl '/admin/points?from=2026-02-30' 400
    $null=Check-Page $FixtureUrl '/admin/points?tab=tblMember' 400
    $null=Check-Page $FixtureUrl '/admin/points/members/999999' 404
    foreach($path in @('/admin/points/settings/1','/admin/points/transactions/100/cancel','/admin/points/adjustments')) {$null=Check-Page $FixtureUrl $path 405 '' 'POST'}
    foreach($path in @('/admin/points/settings','/admin/points','/admin/points/members/2')) {$null=Check-Page $ApplicationUrl $path 503 '로그인 세션 연동 계약이 설정되지 않았습니다.'}
    $null=Check-Page $FixtureUrl '/resources/css/admin/point-management.css' 200
    $null=Check-Page $FixtureUrl '/admin/reviews/1' 200 '공개 평균 별점'
    $null=Check-Page $FixtureUrl '/admin/reviews/requests/1' 200 '반려 검토'
    foreach($path in @('/admin/reviews/1/visibility','/admin/reviews/requests/1/decision')) {
        $null=Check-Page $FixtureUrl $path 405 '' 'POST'
        $null=Check-Page $ApplicationUrl $path 503 '로그인 세션 연동 계약이 설정되지 않았습니다.' 'POST'
    }
    $null=Check-Page $FixtureUrl '/admin/dashboard?businessPeriod=MONTH' 200 '승인 시각 기록'
    $null=Check-Page $FixtureUrl '/admin/dashboard?businessPeriod=WEEK' 200 '월요일 시작'
    $null=Check-Page $FixtureUrl '/admin/dashboard?businessPeriod=DAY' 400
    $null=Check-Page $FixtureUrl '/admin/dashboard' 200 '오늘 양수 변동 합계'
    $null=Check-Page $FixtureUrl '/resources/css/admin/dashboard-metrics.css' 200
    $null=Check-Page $ApplicationUrl '/admin/dashboard?businessPeriod=WEEK' 503 '로그인 세션 연동 계약이 설정되지 않았습니다.'
    # Rendered error recovery must stay in the originating menu, including binding/authentication failures.
    foreach($case in @(
        @('/admin/dashboard?businessPeriod=INVALID','서비스 관리자 홈으로'),
        @('/admin/community?status=INVALID','콘텐츠 목록으로'),
        @('/admin/reviews?status=INVALID','리뷰 목록으로'),
        @('/admin/reviews/requests?status=INVALID','업체 요청 목록으로'),
        @('/admin/suggestions?status=INVALID','건의 목록으로'),
        @('/admin/notices?status=INVALID','공지사항 목록으로'),
        @('/admin/points/settings?policyId=invalid','포인트 설정으로'),
        @('/admin/points?from=2026-02-30','포인트 관리로')
    )) {$null=Check-Page $FixtureUrl $case[0] 400 $case[1]}
    $null=Check-Page $ApplicationUrl '/admin/reviews/requests' 503 '업체 요청 목록으로'
    foreach($path in @('/admin/notices','/admin/notices/1','/admin/notices/1/visibility',
        '/admin/community/posts/1/visibility','/admin/community/comments/1/visibility','/admin/suggestions/1/reply',
        '/admin/points/settings/1','/admin/points/transactions/100/cancel','/admin/points/adjustments')) {
        $null=Check-Page $ApplicationUrl $path 503 '로그인 세션 연동 계약이 설정되지 않았습니다.' 'POST'
    }
    # A private flag restricts ordinary readers, not the authorized service administrator.
    $privateSuggestionPath='/admin/suggestions?selectedId=1&q=&status=ALL&publicFlag=ALL&page=1'
    $null=Check-Page $FixtureUrl $privateSuggestionPath 200 '비공개 원문'
    $null=Check-Page $ApplicationUrl $privateSuggestionPath 503 '로그인 세션 연동 계약이 설정되지 않았습니다.'
    foreach($path in @('/admin/member/list','/admin/member/view?memberId=2','/admin/business/application/list','/admin/business/application/view?applicationId=1','/admin/business/manager/list','/admin/facility/list','/admin/facility/view?facilityId=1','/admin/data/list','/admin/business/manager/view?businessManagerId=1','/admin/facility/list?facilityType=PARKING')) {
        $null=Check-Page $FixtureUrl $path 200 'sa-sidebar'
        $null=Check-Page $ApplicationUrl $path 503
    }
    $null=Check-Page $FixtureUrl '/resources/css/admin/admin-account.css' 200
    $results | Format-Table -AutoSize
    Write-Output "Shared-logout header checks: $script:logoutHeaderChecks"
} finally {
    $output=Join-Path (Split-Path -Parent $PSScriptRoot) 'target-admin\http-results.json'
    $results | ConvertTo-Json | Set-Content -LiteralPath $output -Encoding utf8
    $client.Dispose()
}
