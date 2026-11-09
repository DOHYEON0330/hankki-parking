const test=require('node:test'),assert=require('node:assert/strict'),fs=require('node:fs'),path=require('node:path'),vm=require('node:vm');
const source=fs.readFileSync(path.join(__dirname,'../../main/webapp/resources/js/member/mypage.js'),'utf8');
const top=source.slice(0,source.indexOf('/* ---------- 메뉴 ---------- */'));
const points=source.slice(source.indexOf('function renderPoint()'),source.indexOf('/* ---------- 업체 신청 ---------- */'));
const apply=source.slice(source.indexOf('function applyMyPage(data)'),source.indexOf("fetch(PATH + '/member/mypage/data')"));
function harness(){
    const elements=new Map(),requests=[];
    const element=s=>{if(!elements.has(s))elements.set(s,{classList:{toggle(){}},textContent:'',innerHTML:'',disabled:false});return elements.get(s);};
    const context=vm.createContext({URLSearchParams,document:{body:{dataset:{path:'/hankki'}},querySelector:element,querySelectorAll:()=>[]},
        fetch(url){return new Promise(resolve=>requests.push({url,resolve}));},renderActivity(){},renderApply(){},renderFavorites(){}});	// 즐겨찾기 화면은 이 시험 범위 밖이다
    vm.runInContext(top+points+apply,context);
    return {evaluate:c=>vm.runInContext(c,context),element,requests,reply(i,transactions,hasMore=false,nextBeforeId=null,status=200){
        requests[i].resolve({ok:status===200,status,json:()=>Promise.resolve({transactions,hasMore,nextBeforeId})});}};
}
const row=id=>({transactionId:id,processedAt:'2026.10.01 09:00',pointAmount:10,balanceAfter:100,transactionType:'EARN',rewardType:'REVIEW'});
test('point pages append without duplicates and repeated clicks send one request',async()=>{
    const h=harness();let loading=h.evaluate('loadPoints(true)');
    h.reply(0,[row(10),row(9)],true,9);await loading;
    loading=h.evaluate('loadPoints(false)');h.evaluate('loadPoints(false)');
    assert.equal(h.requests.length,2);assert.ok(h.requests[1].url.includes('before=9'));
    h.reply(1,[row(9),row(8)]);await loading;
    assert.equal(h.evaluate('POINTS.map(p=>p.id).join()'),'10,9,8');
    assert.equal(h.evaluate('pointHasMore'),false);
});
test('switching periods ignores an earlier response',async()=>{
    const h=harness();const old=h.evaluate('loadPoints(true)');
    const current=h.evaluate("state.period='0';loadPoints(true)");
    assert.ok(h.requests[1].url.includes('months=0'));
    h.reply(1,[row(50)]);await current;h.reply(0,[row(10)],true,10);await old;
    assert.equal(h.evaluate('POINTS.map(p=>p.id).join()'),'50');assert.equal(h.evaluate('pointHasMore'),false);
});
test('failed next point page retains loaded rows and retries the same cursor',async()=>{
    const h=harness();let loading=h.evaluate('loadPoints(true)');
    h.reply(0,[row(10)],true,10);await loading;
    loading=h.evaluate('loadPoints(false)');h.reply(1,[],false,null,500);await loading;
    assert.equal(h.evaluate('POINTS.length'),1);assert.equal(h.evaluate('pointBefore'),10);
    assert.equal(h.element('#pointMore').textContent,'다시 시도');
    loading=h.evaluate('loadPoints(false)');assert.equal(h.requests[2].url,h.requests[1].url);
    h.reply(2,[row(9)]);await loading;assert.equal(h.evaluate('POINTS.length'),2);
});
test('late general mypage data does not replace the selected point page',async()=>{
    const h=harness();const loading=h.evaluate('loadPoints(true)');
    h.reply(0,[row(10)]);await loading;
    assert.equal(h.element('#pointIn').textContent,'—');
    h.evaluate("applyMyPage({activity:{},reviews:[],posts:[],comments:[],inquiries:[],applications:[],pointSummary:{monthEarned:50},pointTransactions:[]})");
    assert.equal(h.evaluate('POINTS.length'),1);
    assert.equal(h.element('#pointIn').textContent,'+50P');
});
