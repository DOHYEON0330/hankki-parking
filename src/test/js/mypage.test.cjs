const test=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const vm=require('node:vm');
const path=require('node:path');
const source=fs.readFileSync(path.join(__dirname,'../../main/webapp/resources/js/member/mypage.js'),'utf8');
const helper=source.slice(source.indexOf('function sendForm(action, fields)'),source.indexOf('let toastTimer;'));
const guards=source.slice(source.indexOf('// 중복 저장을 막고'));
function harness() {
    let submissions=0;const listeners={},windows={};
    const context=vm.createContext({
        state:{},PATH:'/hankki',
        document:{
            createElement(){return {appendChild(){},submit(){submissions++;}};},
            body:{appendChild(){}},addEventListener(type,fn){listeners[type]=fn;}
        },
        window:{addEventListener(type,fn){windows[type]=fn;}}
    });
    vm.runInContext(helper+guards,context);
    return {evaluate:code=>vm.runInContext(code,context),listeners,windows,get submissions(){return submissions;}};
}
test('mypage native save is sent once until navigation completes',()=>{
    const h=harness();h.evaluate("sendForm('/member/mypage/review/edit',{reviewId:1});sendForm('/member/mypage/review/edit',{reviewId:1});");
    assert.equal(h.submissions,1);h.windows.pageshow();h.evaluate("sendForm('/member/mypage/review/edit',{reviewId:1});");
    assert.equal(h.submissions,2);
});
test('validated native forms share the pending submission guard',()=>{
    const h=harness();let prevented=0;
    h.listeners.submit({defaultPrevented:true,preventDefault(){prevented++;}});
    assert.equal(h.evaluate('state.submitting'),undefined);
    h.listeners.submit({defaultPrevented:false,preventDefault(){prevented++;}});
    h.listeners.submit({defaultPrevented:false,preventDefault(){prevented++;}});
    assert.equal(prevented,1);
});
test('point row shows the facility with the cancel reason',()=>{
    const context=vm.createContext({});
    const start=source.indexOf('const POINT_WHY');
    vm.runInContext(source.slice(start,source.indexOf('\n',start)),context);
    vm.runInContext(source.slice(source.indexOf('function pointOf'),source.indexOf('function loadPoints')),context);
    const row=fields=>vm.runInContext('pointOf('+JSON.stringify(Object.assign({transactionId:1,processedAt:'2026.11.09 12:00',pointAmount:10,balanceAfter:10,rewardType:'REVIEW'},fields))+')',context);
    assert.equal(row({targetName:'한끼 파스타'}).target,'한끼 파스타');
    assert.equal(row({targetName:'한끼 파스타',cancelReason:'중복 지급'}).target,'한끼 파스타 · 중복 지급');
    assert.equal(row({}).target,'');
});
