const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const source = fs.readFileSync(path.join(__dirname, '../../main/webapp/resources/js/map/map.js'), 'utf8');
const top = source.slice(0, source.indexOf('/* ---------- 지도 ---------- */'));
const chat = source.slice(source.indexOf('/* ---------- 그룹톡 ---------- */'), source.indexOf('/* ---------- 동작 ---------- */'));
const clicks = source.slice(source.indexOf("document.addEventListener('click'"), source.indexOf('function renderStars()'));
const flush = () => new Promise(resolve => setImmediate(resolve));

class Classes {
    constructor() { this.values = new Set(); }
    add(value) { this.values.add(value); }
    remove(value) { this.values.delete(value); }
    contains(value) { return this.values.has(value); }
    toggle(value, force) {
        const enabled = force === undefined ? !this.contains(value) : force;
        if (enabled) this.add(value); else this.remove(value);
        return enabled;
    }
}
class Element {
    constructor(id, elements) {
        this.id = id; this.elements = elements; this.classList = new Classes();
        this.dataset = {}; this.children = []; this.parent = null; this._html = ''; this.value = ''; this.textContent = '';
    }
    set innerHTML(html) {
        this.children.forEach(child => { child.parent = null; });
        this.children = []; this._html = html;
        if (html.startsWith('<div class="msg ')) {
            const message = new Element('message',this.elements);
            message.markup = html; message.parent = this; this.children.push(message);
        }
        if (this.id === 'chatReport') {
            const wait = /id="rpWait"[^>]*value="([^"]*)"/.exec(html);
            if (wait) {
                const input = new Element('rpWait',this.elements); input.value=wait[1];
                this.elements.set('#rpWait',input);
            } else this.elements.delete('#rpWait');
        }
    }
    get innerHTML() { return this._html + this.children.map(child => child.markup || '').join(''); }
    get firstChild() { return this.children[0]; }
    get scrollHeight() { return this.children.length * 60; }
    insertBefore(child, before) {
        child.remove(); child.parent=this;
        const index=this.children.indexOf(before);
        if (index<0) this.children.push(child); else this.children.splice(index,0,child);
    }
    appendChild(child) { child.remove(); child.parent=this; this.children.push(child); }
    remove() {
        if (!this.parent) return;
        const index=this.parent.children.indexOf(this);
        if (index>=0) this.parent.children.splice(index,1);
        this.parent=null;
    }
    replaceWith(child) {
        if (!this.parent) return;
        const parent=this.parent, index=parent.children.indexOf(this);
        child.remove(); parent.children[index]=child; child.parent=parent; this.parent=null;
    }
}
function harness() {
    const elements=new Map(), listeners={}, requests=[], sockets=[], locations=[], notices=[];
    const timers=new Map(); let nextTimer=1, nextKey=1;
    function element(selector) {
        if (selector==='#rpWait') return elements.get(selector) || null;
        if (selector==='#chatTabs button.on') return tabs.find(tab=>tab.classList.contains('on'));
        if (selector==='#chatTalk .empty') {
            const talk=element('#chatTalk');
            return talk._html.includes('class="empty"') ? {remove(){talk._html='';}} : null;
        }
        if (!elements.has(selector)) elements.set(selector,new Element(selector.replace(/^#/,''),elements));
        return elements.get(selector);
    }
    const tabs=['talk','report'].map(value=>{
        const tab=new Element(value,elements);tab.dataset.ctab=value;return tab;
    });
    tabs[0].classList.add('on');
    const document={
        body:{dataset:{path:'/hankki',login:'true',blocked:'false',nick:'회원',memberId:'7'}},
        querySelector:element,
        querySelectorAll(selector){ return selector==='#chatTabs button' ? tabs : []; },
        createElement(){return new Element('wrapper',elements);},
        addEventListener(type,handler){(listeners[type] ||= []).push(handler);}
    };
    const crypto={randomUUID(){return 'request-'+nextKey++;}};
    class Socket {
        constructor(url){this.url=url;this.closed=false;sockets.push(this);}
        close(){this.closed=true;}
    }
    const context=vm.createContext({
        document,window:{crypto},crypto,WebSocket:Socket,
        location:{protocol:'http:',host:'localhost:8080'},
        navigator:{geolocation:{getCurrentPosition(success,failure){locations.push({success,failure});}}},
        setInterval(fn,delay){const id=nextTimer++;timers.set(id,{fn,delay});return id;},
        clearInterval(id){timers.delete(id);},
        showNotice(text){notices.push(text);},
        relayoutMap(){},closeRouteMenus(){},reloadPlaces(){return Promise.resolve(true);},
        crowdFailed:false,crowdReadAt:'',
        fetch(url,options){return new Promise((resolve,reject)=>requests.push({url,options,resolve,reject,done:false}));}
    });
    vm.runInContext(top,context);
    vm.runInContext(chat,context);
    vm.runInContext(clicks,context);
    context.fixture=[
        {facilityId:1,facilityType:'RESTAURANT',facilityName:'A & B',operationStatus:'OPEN'},
        {facilityId:2,facilityType:'RESTAURANT',facilityName:'두 번째 식당',operationStatus:'OPEN'}
    ];
    vm.runInContext('FOODS=fixture.map(toPlace);',context);
    const evaluate=code=>vm.runInContext(code,context);
    const reply=(request,data,status=200)=>{
        assert.ok(request,'expected pending request');request.done=true;
        request.resolve({ok:status>=200 && status<300,status,json:()=>Promise.resolve(data)});
    };
    const pending=url=>requests.findLast(request=>!request.done && request.url===url);
    const posts=()=>requests.filter(request=>request.options && request.options.method==='POST');
    const click=(selector,dataset={})=>{
        const button={dataset};
        const event={target:{closest:s=>s===selector ? button : null,classList:new Classes()},preventDefault(){}};
        return listeners.click[0](event);
    };
    async function open(id,roomId,messages=[]) {
        const result=evaluate('openChat('+JSON.stringify(id)+')');
        reply(pending('/hankki/chat/api/rooms?facilityId='+id.slice(2)),{roomId});
        await flush();
        reply(pending('/hankki/chat/api/rooms/'+roomId+'/messages'),messages);
        await result;await flush();
    }
    return {context,element,evaluate,requests,sockets,locations,notices,timers,reply,pending,posts,click,open};
}
function message(id,roomId,text='내용',requestKey) {
    return {messageId:id,roomId,content:text,requestKey,memberId:7,nickname:'회원',
        sentTime:'2026-11-06T12:00:00',messageType:'CHAT'};
}

test('rapidly opening the same room keeps one request and one socket',async()=>{
    const h=harness();
    const first=h.evaluate("openChat('R-1')");
    h.evaluate("openChat('R-1')");
    assert.equal(h.requests.length,1);
    h.reply(h.pending('/hankki/chat/api/rooms?facilityId=1'),{roomId:101});await flush();
    h.reply(h.pending('/hankki/chat/api/rooms/101/messages'),[message(1,101),message(2,101)]);
    await first;
    h.evaluate("openChat('R-1')");
    assert.equal(h.sockets.length,1);
    assert.equal(h.element('#chatTalk').children.length,2);
});

test('closing a room while it loads does not reopen it',async()=>{
    const h=harness();const opening=h.evaluate("openChat('R-1')");
    h.click('#chatClose');
    h.reply(h.pending('/hankki/chat/api/rooms?facilityId=1'),{roomId:101});await opening;
    assert.equal(h.sockets.length,0);
    assert.equal(h.requests.length,1);
    assert.equal(h.evaluate('state.chatFor'),null);
});

test('a previous opening cannot replace a newer opening of the same room',async()=>{
    const h=harness();const old=h.evaluate("openChat('R-1')");
    h.reply(h.pending('/hankki/chat/api/rooms?facilityId=1'),{roomId:101});await flush();
    const oldList=h.pending('/hankki/chat/api/rooms/101/messages');
    h.evaluate("openChat('R-2')");
    await h.open('R-1',101,[message(2,101,'새 응답')]);
    h.reply(oldList,[message(1,101,'오래된 응답')]);await old;
    assert.equal(h.sockets.length,1);
    assert.equal(h.element('#chatTalk').children.length,1);
    assert.ok(h.element('#chatTalk').innerHTML.includes('새 응답'));
    assert.ok(!h.element('#chatTalk').innerHTML.includes('오래된 응답'));
});

test('an old send response is not drawn in a different room',async()=>{
    const h=harness();await h.open('R-1',101);
    const sending=h.evaluate("sendMine('첫 방 메시지',null)");const request=h.posts()[0];
    await h.open('R-2',102,[message(2,102,'두 번째 방')]);
    h.reply(request,message(1,101,'첫 방 메시지',JSON.parse(request.options.body).requestKey));await sending;
    assert.equal(h.element('#chatTalk').children.length,1);
    assert.ok(!h.element('#chatTalk').innerHTML.includes('첫 방 메시지'));
});

test('late polling is ignored even after returning to the same room',async()=>{
    const h=harness();await h.open('R-1',101);
    h.evaluate('fetchChatMessages()');const old=h.pending('/hankki/chat/api/rooms/101/messages');
    h.click('#chatClose');await h.open('R-1',101,[message(2,101,'현재 목록')]);
    h.reply(old,[message(1,101,'이전 목록')]);await flush();
    assert.equal(h.element('#chatTalk').children.length,1);
    assert.ok(!h.element('#chatTalk').innerHTML.includes('이전 목록'));
});

test('switching rooms during GPS lookup cancels the old report',async()=>{
    const h=harness();await h.open('R-1',101);
    h.evaluate("state.report={crowd:'여유'};submitReport();submitReport();");
    assert.equal(h.locations.length,1);
    await h.open('R-2',102);
    h.locations[0].success({coords:{latitude:37.5,longitude:127},timestamp:1});await flush();
    assert.equal(h.posts().length,0);
    assert.equal(h.evaluate('state.chatFor'),'R-2');
});

test('repeated GPS callbacks and clicks produce one report request',async()=>{
    const h=harness();await h.open('R-1',101);
    h.element('#rpWait').value='15';
    h.evaluate("state.report.crowd='혼잡';submitReport();submitReport();");
    h.locations[0].success({coords:{latitude:37.5,longitude:127},timestamp:1});
    h.locations[0].failure();await flush();
    assert.equal(h.posts().length,1);
    const request=h.posts()[0],body=JSON.parse(request.options.body);
    assert.equal(body.waitMinutes,15);assert.equal(body.crowdLevel,'HIGH');
    assert.equal(request.url,'/hankki/chat/api/rooms/101/messages');
    h.reply(request,{...message(1,101,body.content,body.requestKey),messageType:'REPORT'});
    await flush();assert.equal(h.evaluate('reportSending'),false);
});

test('selecting crowd level preserves an entered waiting time',async()=>{
    const h=harness();await h.open('R-1',101);
    h.element('#rpWait').value='17';
    h.click('[data-rp]',{rp:'crowd',val:'혼잡'});
    assert.equal(h.element('#rpWait').value,'17');
    assert.equal(h.evaluate('state.report.wait'),'17');
});

test('retry preserves the original request key and report payload',async()=>{
    const h=harness();await h.open('R-1',101);
    const sending=h.evaluate("sendMine('제보 내용',{crowdLevel:'LOW',waitMinutes:12,latitude:37.5,longitude:127,gpsTimestamp:1})");
    const first=h.posts()[0];first.done=true;first.reject(new Error('response lost'));await sending;
    const body=JSON.parse(first.options.body);
    const retry=h.click('[data-resend]',{resend:body.requestKey});
    h.click('[data-resend]',{resend:body.requestKey});
    assert.equal(h.posts().length,2);
    const second=h.posts()[1];assert.equal(second.options.body,first.options.body);
    h.reply(second,{...message(1,101,body.content,body.requestKey),messageType:'REPORT'});await retry;
    assert.equal(h.element('#chatTalk').children.length,1);
    assert.ok(!h.element('#chatTalk').innerHTML.includes('전송 실패'));
});

test('a websocket acknowledgement survives a lost HTTP response',async()=>{
    const h=harness();await h.open('R-1',101);
    const sending=h.evaluate("sendMine('확인된 메시지',null)"),request=h.posts()[0];
    const body=JSON.parse(request.options.body);
    h.sockets[0].onmessage({data:JSON.stringify(message(1,101,body.content,body.requestKey))});
    request.done=true;request.reject(new Error('response lost'));
    assert.equal(await sending,true);
    assert.equal(h.element('#chatTalk').children.length,1);
    assert.ok(!h.element('#chatTalk').innerHTML.includes('전송 실패'));
    assert.equal(h.notices.length,0);
});

test('facility names stay raw in text and are escaped in HTML',async()=>{
    const h=harness();
    h.context.fixture[0].facilityName='A & B <img src=x onerror=alert(1)>';
    h.evaluate('FOODS=fixture.map(toPlace);renderList();');
    assert.ok(h.element('#placeList').innerHTML.includes('A &amp; B &lt;img'));
    assert.ok(!h.element('#placeList').innerHTML.includes('<img src=x'));
    assert.ok(!h.element('#placeList').innerHTML.includes('&amp;amp;'));
    await h.open('R-1',101);
    assert.equal(h.element('#chatTitle').textContent,h.context.fixture[0].facilityName+' 그룹톡');
});

test('invalid waiting minutes do not start location lookup',async()=>{
    const h=harness();await h.open('R-1',101);
    h.element('#rpWait').value='-1';
    h.evaluate("state.report.crowd='여유';submitReport()");
    assert.equal(h.locations.length,0);assert.equal(h.posts().length,0);
});


test('expired parking status hides counts and keeps its update age',()=>{
    const h=harness();
    h.context.parking={facilityId:3,facilityType:'PARKING',parkingFreeSpaces:7,parkingSpaceAvailable:'Y',
        parkingCrowdLevel:'LOW',parkingUpdatedMinutes:25,parkingStatusExpired:true};
    const place=h.evaluate('toPlace(parking)');
    assert.equal(place.mode,'expired');assert.equal(place.free,null);assert.equal(place.has,false);assert.equal(place.crowd,null);
    assert.ok(h.evaluate('availHtml(toPlace(parking))').includes('25분 전'));
});
test('old parking status shows hours or days instead of thousands of minutes',()=>{
    const h=harness();
    assert.equal(h.evaluate('agoText(59)'),'59분 전');assert.equal(h.evaluate('agoText(60)'),'1시간 전');
    assert.equal(h.evaluate('agoText(1439)'),'23시간 전');assert.equal(h.evaluate('agoText(8291)'),'5일 전');
    h.context.parking={facilityId:3,facilityType:'PARKING',parkingUpdatedMinutes:8291,parkingStatusExpired:true};
    const html=h.evaluate('availHtml(toPlace(parking))');
    assert.ok(html.includes('5일 전'));assert.ok(!html.includes('8291'));
});
test('parking expires on screen while the next network refresh is pending',()=>{
    const h=harness();let renders=0;h.context.renderList=()=>renders++;h.context.renderMap=()=>{};
    h.context.renderDetail=()=>{throw new Error('unrelated restaurant form must stay intact');};h.evaluate("state.selected='R-1'");
    h.context.parking={facilityId:3,facilityType:'PARKING',parkingFreeSpaces:7,parkingCrowdLevel:'LOW',
        parkingUpdatedAt:Date.now()-20*60000,parkingUpdatedMinutes:19,parkingExpiresAt:Date.now()+60000};
    h.evaluate('PARKS=[toPlace(parking)];PARKS[0].expiresAt=Date.now()-1;');
    h.evaluate(source.slice(source.indexOf('function expireParkingPlaces()'),source.indexOf('function refreshKept()')));
    h.evaluate('expireParkingPlaces()');
    assert.equal(h.evaluate('PARKS[0].mode'),'expired');assert.equal(h.evaluate('PARKS[0].crowd'),null);assert.equal(renders,1);
    h.evaluate('expireParkingPlaces()');assert.equal(renders,1);
});
test('older chat pages prepend in order, preserve scroll and block repeated loads',async()=>{
    const h=harness();await h.open('R-1',101,Array.from({length:100},(_,i)=>message(101+i,101,'new-'+(101+i))));
    const talk=h.element('#chatTalk');talk.scrollTop=40;
    const loading=h.evaluate('loadEarlierMessages()');h.evaluate('loadEarlierMessages()');
    const url='/hankki/chat/api/rooms/101/messages?before=101';
    assert.equal(h.requests.filter(r=>r.url===url).length,1);
    h.reply(h.pending(url),Array.from({length:100},(_,i)=>message(1+i,101,'old-'+(1+i))));
    await loading;
    assert.equal(talk.children.length,200);assert.equal(talk.scrollTop,6040);
    assert.ok(talk.children[0].markup.includes('old-1'));assert.ok(talk.children[99].markup.includes('old-100'));
    assert.ok(talk.children[100].markup.includes('new-101'));
    const end=h.evaluate('loadEarlierMessages()');
    h.reply(h.pending('/hankki/chat/api/rooms/101/messages?before=1'),[]);await end;
    assert.equal(h.element('#chatHistory').classList.contains('hide'),true);
});
test('older chat failure is retryable with the same cursor',async()=>{
    const h=harness();await h.open('R-1',101,Array.from({length:100},(_,i)=>message(101+i,101)));
    let loading=h.evaluate('loadEarlierMessages()');
    const url='/hankki/chat/api/rooms/101/messages?before=101';
    h.reply(h.pending(url),{},500);await loading;
    assert.ok(h.element('#chatOlder').textContent.includes('다시'));
    loading=h.evaluate('loadEarlierMessages()');
    h.reply(h.pending(url),[message(100,101,'이전 대화')]);await loading;
    assert.equal(h.element('#chatTalk').children.length,101);
    assert.equal(h.element('#chatHistory').classList.contains('hide'),true);
});
test('older history from a previous opening cannot enter a reopened room',async()=>{
    const h=harness();await h.open('R-1',101,Array.from({length:100},(_,i)=>message(101+i,101)));
    const loading=h.evaluate('loadEarlierMessages()');
    const old=h.pending('/hankki/chat/api/rooms/101/messages?before=101');
    h.click('#chatClose');await h.open('R-1',101,[message(300,101,'현재 대화')]);
    h.reply(old,[message(100,101,'오래된 응답')]);await loading;
    assert.equal(h.element('#chatTalk').children.length,1);
    assert.ok(!h.element('#chatTalk').innerHTML.includes('오래된 응답'));
});
test('drawing zoom stays on screen when the map is out of view',()=>{
    const context=vm.createContext({document:{documentElement:{clientWidth:1024}},window:{innerHeight:768}});
    vm.runInContext(source.slice(source.indexOf('function parkingZoomBounds'),source.indexOf('function openParkingDrawingZoom')),context);
    context.below={left:0,top:776,right:1009,bottom:1296,width:1009,height:520};
    context.shown={left:512,top:60,right:1024,bottom:768,width:512,height:708};
    assert.equal(vm.runInContext('parkingZoomBounds(below).top',context),0);
    assert.equal(vm.runInContext('parkingZoomBounds(below).height',context),768);
    assert.equal(vm.runInContext('parkingZoomBounds(shown).left',context),512);
});
test('open status comes from the server and unknown stays unknown',()=>{
    const context=vm.createContext({});
    vm.runInContext(source.slice(source.indexOf('const CROWD ='),source.indexOf('/* ---------- 주차 현황 표시')),context);
    const label=value=>vm.runInContext(`openText(toPlace({facilityId:1,facilityType:'RESTAURANT',operationStatus:'OPEN',openNow:${JSON.stringify(value)}}))`,context);
    assert.equal(label('Y'),'영업 중');
    assert.equal(label('N'),'영업 전');
    assert.equal(label(null),'영업 정보 없음');
});
test('company crowd box shows the server rate and the update time',()=>{
    const context=vm.createContext({});
    vm.runInContext(source.slice(source.indexOf('function agoText'),source.indexOf('// 전체 면수')),context);
    vm.runInContext('function crowdBadge(level){return "["+level+"]";}',context);
    vm.runInContext(source.slice(source.indexOf('function companyCrowdBox'),source.indexOf('function reportBox')),context);
    const box=code=>vm.runInContext('companyCrowdBox('+code+')',context);
    assert.equal(box('{crowd:null}'),'');
    const html=box("{crowd:{level:'보통',rate:61.4},updated:4}");
    assert.match(html,/점유율 61%/);
    assert.match(html,/4분 전 갱신/);
    assert.match(html,/\[보통\]/);
    assert.doesNotMatch(box("{crowd:{level:'보통',rate:null},updated:4}"),/점유율 \d/);
});
async function extras(response,selected) {
    let primary=0,secondary=0;
    const context=vm.createContext(Object.assign({AUTH:{path:'/hankki'},state:{},renderDetail(){primary++;},renderSecondaryDetail(){secondary++;},fetch(){return response;}},selected));
    vm.runInContext(source.slice(source.indexOf('function fetchRestaurantExtras'),source.indexOf('/* ---------- 리뷰 (F-25-01)')),context);
    context.place={id:'R-1',facilityId:1,menu:[],news:[]};
    vm.runInContext('fetchRestaurantExtras(place)',context);
    await flush();await flush();await flush();
    return {place:context.place,primary:()=>primary,secondary:()=>secondary};
}
test('restaurant extras redraw the panel that shows them',async()=>{
    const ok=Promise.resolve({ok:true,json:()=>Promise.resolve({menus:[{name:'국밥',price:9000,description:null}],news:[{title:'휴무',date:'11-09',content:'안내'}]})});
    const left=await extras(ok,{state:{selected:'R-1',tab:2,secondarySelected:null,secondaryTab:0}});
    assert.equal(left.place.menu[0][0],'국밥');
    assert.equal(left.place.news[0][1],'11-09');
    assert.equal(left.place.extrasFailed,false);
    assert.equal(left.primary(),1);
    assert.equal(left.secondary(),0);
    const right=await extras(ok,{state:{selected:'P-9',tab:0,secondarySelected:'R-1',secondaryTab:4}});
    assert.equal(right.primary(),0);
    assert.equal(right.secondary(),1);
    const moved=await extras(ok,{state:{selected:'R-1',tab:0,secondarySelected:null,secondaryTab:0}});
    assert.equal(moved.primary(),0);
});
test('restaurant extras failure is kept apart from an empty list',async()=>{
    const failed=await extras(Promise.resolve({ok:false,status:500,json:()=>Promise.resolve({})}),{state:{selected:'R-1',tab:2,secondarySelected:null,secondaryTab:0}});
    assert.equal(failed.place.extrasFailed,true);
    assert.equal(failed.place.extrasLoaded,true);
    assert.equal(failed.primary(),1);
});

test('chat marks owner and admin only from the server role, not the nickname',async()=>{
    const h=harness();
    const owner={...message(1,101,'오늘 재료 소진'),memberId:8,nickname:'단골',senderRole:'OWNER'};
    const admin={...message(2,101,'운영 안내'),memberId:9,nickname:'한끼',senderRole:'ADMIN'};
    const fake={...message(3,101,'저 사장인데요'),memberId:10,nickname:'사장님',senderRole:'MEMBER'};
    await h.open('R-1',101,[owner,admin,fake]);
    const html=h.element('#chatTalk').children.map(child=>child.markup);
    assert.equal(html.length,3);
    assert.ok(html[0].includes('class="msg owner') && html[0].includes('<span class="tag owner">사장님</span>'));
    assert.ok(html[1].includes('class="msg admin') && html[1].includes('<span class="tag admin">운영자</span>'));
    assert.ok(!html[2].includes('tag owner') && !html[2].includes('tag admin'));
});
const chatPolls=h=>[...h.timers.values()].filter(timer=>timer.delay===4000);
test('an open room keeps reading messages that reached another server',async()=>{
    const h=harness();await h.open('R-1',101,[message(1,101,'처음')]);
    assert.equal(chatPolls(h).length,1,'polling runs while the socket is open');
    chatPolls(h)[0].fn();
    h.reply(h.pending('/hankki/chat/api/rooms/101/messages'),[message(1,101,'처음'),message(2,101,'다른 서버 메시지')]);await flush();
    assert.equal(h.element('#chatTalk').children.length,2,'known messages are not repeated');
    assert.ok(h.element('#chatTalk').innerHTML.includes('다른 서버 메시지'));
    h.click('#chatClose');
    assert.equal(chatPolls(h).length,0,'closing the room stops polling');
});
test('a dropped socket reads at once and keeps a single timer',async()=>{
    const h=harness();await h.open('R-1',101);
    h.sockets[0].onclose();
    assert.ok(h.pending('/hankki/chat/api/rooms/101/messages'));
    assert.equal(chatPolls(h).length,1);
});
test('switching rooms leaves one polling timer',async()=>{
    const h=harness();await h.open('R-1',101);await h.open('R-2',102);
    assert.equal(chatPolls(h).length,1);
});
test('restaurant values saved by the owner reach the place',()=>{
    const context=vm.createContext({});
    vm.runInContext(source.slice(source.indexOf('const CROWD ='),source.indexOf('/* ---------- 주차 현황 표시')),context);
    const place=fields=>vm.runInContext('toPlace('+JSON.stringify(Object.assign({facilityId:1,facilityType:'RESTAURANT'},fields))+')',context);
    assert.equal(place({foodType:'한식'}).cat,'한식');
    assert.equal(place({}).cat,'식당');
    assert.equal(place({introText:'소개'}).intro,'소개');
    assert.equal(place({parkingText:'뒤편'}).parkingNote,'뒤편');
});
test('restaurant detail prints owner values safely and hides empty rows',()=>{
    const context=vm.createContext({state:{tab:0,secondaryTab:0,near:null,secondaryNear:null}});
    const line=source.indexOf('const esc =');
    vm.runInContext(source.slice(line,source.indexOf('\n',line)),context);
    vm.runInContext('function reportBox(){return "";}function favoriteButton(){return "";}function openText(){return "";}function noPinNote(){return "";}function routeAction(){return "";}function tabs(){return "";}function won(v){return v;}function nearList(){return "";}function canWrite(){return false;}function lockHtml(){return "";}',context);
    const pic=source.indexOf('const foodPic =');
    vm.runInContext(source.slice(pic,source.indexOf('\n',pic)),context);
    const rest=source.slice(source.indexOf('function foodDetail'));
    vm.runInContext(rest.slice(0,rest.search(/\r?\n}\r?\n/))+'\n}',context);
    context.base={id:'R-1',facilityId:1,name:'식당',hours:'정보 없음',emoji:'x',rate:null,review:0,menu:[],news:[]};
    const html=vm.runInContext("foodDetail(Object.assign({},base,{cat:'<b>한식</b>',intro:'<i>소개</i>',parkingNote:'<u>뒤편</u>'}))",context);
    assert.ok(html.includes('&lt;b&gt;한식'));
    assert.ok(!html.includes('<b>한식'));
    assert.ok(html.includes('&lt;i&gt;소개'));
    assert.ok(html.includes('<th>주차 안내</th>'));
    assert.ok(!html.includes('<u>뒤편'));
    const empty=vm.runInContext("foodDetail(Object.assign({},base,{cat:'식당',intro:null,parkingNote:null}))",context);
    assert.ok(!empty.includes('<th>소개</th>'));
    assert.ok(!empty.includes('<th>주차 안내</th>'));
});
test('restaurant main photo shows only public restaurant photos and is escaped',()=>{
    const context=vm.createContext({AUTH:{path:'/hankki'}});
    const line=source.indexOf('const esc =');
    vm.runInContext(source.slice(line,source.indexOf('\n',line)),context);
    for (const name of ['const photoOf =','const foodPic =']) {
        const at=source.indexOf(name);
        vm.runInContext(source.slice(at,source.indexOf('\n',at)),context);
    }
    assert.equal(vm.runInContext("photoOf('/uploads/restaurants/a.jpg')",context),'/uploads/restaurants/a.jpg');
    assert.equal(vm.runInContext("photoOf('/business/parking/photo/a.png')",context),null);
    assert.equal(vm.runInContext("photoOf(null)",context),null);
    assert.equal(vm.runInContext("foodPic({emoji:'x',photo:null})",context),'x');
    const img=vm.runInContext("foodPic({emoji:'x',photo:'/uploads/restaurants/\"a.jpg'})",context);
    assert.ok(img.startsWith('<img src="/hankki/uploads/restaurants/&quot;a.jpg"'));
});
test('a photo that fails to load turns back into the icon or the empty menu box',()=>{
    const context=vm.createContext({});
    const at=source.indexOf('function restoreBrokenPhoto');
    vm.runInContext(source.slice(at,source.indexOf('\n}',at)+2),context);
    const make=(fallback,boxClass)=>{
        const classes=new Set(boxClass?[boxClass]:[]);
        const img={dataset:{fallback},replaced:null,parentElement:{classList:{contains:c=>classes.has(c),add:c=>classes.add(c)}}};
        img.replaceWith=v=>{img.replaced=v;};
        return {img,classes};
    };
    const thumb=make('🍽','thumb');
    context.thumb=thumb.img;vm.runInContext('restoreBrokenPhoto(thumb)',context);
    assert.equal(thumb.img.replaced,'🍽');
    assert.ok(!thumb.classes.has('empty'));
    const menu=make('사진 없음','pic');
    context.menu=menu.img;vm.runInContext('restoreBrokenPhoto(menu)',context);
    assert.equal(menu.img.replaced,'사진 없음');
    assert.ok(menu.classes.has('empty'));
    assert.ok(source.includes("document.addEventListener('error'"));
});
