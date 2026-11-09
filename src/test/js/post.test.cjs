const test=require('node:test');
const assert=require('node:assert/strict');
const vm=require('node:vm');
const fs=require('node:fs');
const path=require('node:path');
const source=fs.readFileSync(path.join(__dirname,'../../main/webapp/resources/js/post/post.js'),'utf8');
function harness(confirm) {
    const listeners={},windows={},confirmers=[];
    let submissions=0;
    const form={dataset:confirm ? {confirm:'삭제할까요?'} : {}};
    function submit() {
        const event={target:form,defaultPrevented:false,preventDefault(){this.defaultPrevented=true;}};
        listeners.submit(event);
        if(!event.defaultPrevented)submissions++;
        return event;
    }
    form.requestSubmit=submit;
    const context=vm.createContext({
        document:{
            addEventListener(type,handler){listeners[type]=handler;},
            getElementById(){return null;},
            querySelectorAll(){return [form];}
        },
        window:{addEventListener(type,handler){windows[type]=handler;}},
        askConfirm(message,handler){confirmers.push(handler);}
    });
    vm.runInContext(source,context);
    return {submit,confirmers,windows,get submissions(){return submissions;}};
}
test('a second native form submission is blocked before navigation',()=>{
    const h=harness(false);h.submit();h.submit();assert.equal(h.submissions,1);
});
test('queued confirmations still submit a deletion only once',()=>{
    const h=harness(true);h.submit();h.submit();assert.equal(h.submissions,0);
    h.confirmers.forEach(accept=>accept());assert.equal(h.submissions,1);
});
test('returning through browser history allows another valid submission',()=>{
    const h=harness(false);h.submit();h.windows.pageshow();h.submit();assert.equal(h.submissions,2);
});
