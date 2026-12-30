// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
'use strict';
const assert=require('node:assert/strict'),fs=require('node:fs'),vm=require('node:vm');
const read=name=>fs.readFileSync(__dirname+'/../assets/'+name,'utf8');
const language=read('language.js').replace('__DISPLAY_TEXT__',()=>read('en-index.json'));
const entry={kind:'주유',date:'2026-12-26',km:18500,liters:40,won:60000,full:true,memo:'내 기록'};
for(const [system,choice,expected] of [['ko-KR',null,'ko'],['fr-FR',null,'en'],['ko-KR','en','en'],['en-US','ko','ko']]){
 const picker={},store=new Map([['revia.ui.language',choice]]);
 let reloads=0;
 const doc={documentElement:{},title:'REVIA',getElementById:()=>picker,querySelectorAll:()=>[],
  createTreeWalker:()=>({nextNode:()=>false})};
 const context=vm.createContext({document:doc,navigator:{language:system},NodeFilter:{SHOW_TEXT:4},
  localStorage:{getItem:k=>store.get(k),setItem:(k,v)=>store.set(k,v)},location:{reload:()=>reloads++}});
 vm.runInContext(language,context);
 assert.equal(doc.documentElement.lang,expected);
 assert.equal(context.rvLocale,expected==='en'?'en-US':'ko-KR');
 assert.equal(context.rvText('내 차'),expected==='en'?'My car':'내 차');
 assert.equal(context.rvText('내 기록'),'내 기록');
 const {Expenses,RecordCsv}=vm.runInContext(read('expenses.js')+'\n'+read('record-csv.js')+'\n;({Expenses,RecordCsv})',context);
 const stored=Expenses.record(entry);
 assert.equal(stored.kind,'주유');
 const csv=RecordCsv.encode(RecordCsv.choices({entries:[stored],places:[]})[1]);
 assert.ok(csv.includes(expected==='en'?'Fuel':'주유'));
 assert.ok(csv.includes('내 기록'));
 picker.value=expected==='en'?'ko':'en';
 picker.onchange();
 assert.equal(store.get('revia.ui.language'),picker.value);
 assert.equal(reloads,1);
}
console.log('PASS: language selection, fallback, speech locale, logbook storage and CSV');

// Run the standalone reader's inline setup without any of the car page globals.
async function checkOfflineReader(){
 const page=read('../ocr/offline.html');
 const [setup,controls]=[...page.matchAll(/<script>([\s\S]*?)<\/script>/g)].map(match=>match[1]);
 const tools=read('receipt-tools.js').replace('__RECEIPT_PACK__','{"size":3}').replace('__PRECISION_FILES__','{}');
 const english=JSON.parse(read('en-offline.json'));
 for(const lang of ['en','ko']){
  const fields={'n-receipt-data':{textContent:''}};
  const context=vm.createContext({
   document:{getElementById:id=>fields[id]??={}},
   rvText:key=>lang==='en'?english[key]:key
  });
  vm.runInContext(setup,context);
  const reader=vm.runInContext(tools+'\nReceiptTools',context);
  vm.runInContext(controls,context);
  assert.equal(fields.status.textContent,lang==='en'?'Fit all four corners in the frame.':'영수증 네 모서리가 화면에 들어오게 맞춰 주세요.');
  await assert.rejects(reader.engine(),error=>{
   assert.equal(reader.message(error,'fallback'),lang==='en'?'Choose the Korean OCR file for this version.':'이 버전의 한국어 인식 파일을 선택하세요.');
   return true;
  });
  assert.equal(reader.message(Error('raw error'),'fallback'),'fallback');
 }
 console.log('PASS: standalone reader setup and translated errors');
}
checkOfflineReader().catch(error=>{console.error(error);process.exitCode=1});
