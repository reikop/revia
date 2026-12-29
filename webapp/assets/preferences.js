var rvText = globalThis.rvText || (key => key);
const Preferences=(()=>{
 const options=$('options'),demoDates=[1,2,3,5].map(n=>String(Date.now()-86400000*n));
 let dates=[],page=0,busy=false;
 function button(parent,text,click){
  const b=document.createElement('button');b.textContent=text;b.onclick=click;parent.append(b);return b;
 }
 async function action(cmd){
  if(portable)return 'OFFLINE';
  if(preview){
   if(cmd==='list')return 'LIST '+demoDates.join(',');
   if(cmd==='backup'){demoDates.unshift(String(Date.now()));return 'SAVED'}
   return 'CONFIRM';
  }
  try{return await dashboardAction(cmd)}catch{return 'FAILED'}
 }
 function error(code){
  return ({OFFLINE:rvText('내비의 계기판 앱 연결을 확인하세요.'),WAIT:rvText('내비에서 계기판을 열고 다시 시도하세요.'),CAMERA:rvText('후방 화면을 닫고 다시 시도하세요.'),MOVING:rvText('내비에서 요청을 보류했어요.'),EXPIRED:rvText('접속 주소를 다시 열어 주세요.'),SLOW:rvText('잠시 후 다시 시도하세요.'),BUSY:rvText('내비에서 진행 중인 요청을 확인하세요.'),FULL:rvText('저장 공간이 부족합니다.')})[code]||rvText('완료 여부를 확인하지 못했습니다.');
 }
 function close(){
  options.hidden=true;document.body.classList.remove('options');
 }
 function open(){
  $('vault').hidden=false;
  document.body.classList.add('options');options.hidden=false;
  $('optTitle').textContent=rvText('계기판 설정');
  page=0;loadDates();
 }
 function drawDates(){
  const list=$('savedList'),n=innerHeight<540?1:3;
  page=Math.max(0,Math.min(page,Math.ceil(dates.length/n)-1));
  list.replaceChildren();
  dates.slice(n*page,n*page+n).forEach(id=>{
   const row=document.createElement('div'),date=new Date(+id);
   row.textContent=date.toLocaleDateString((globalThis.rvLocale||'ko-KR'))+'  '+date.toLocaleTimeString((globalThis.rvLocale||'ko-KR'),{hour12:false});list.append(row);
   button(row,rvText('복구 요청'),()=>change('restore '+id));
  });
  if(!dates.length)list.textContent=rvText('저장된 백업이 없습니다.');
  $('countBackup').textContent=dates.length+rvText('개 보관 · ')+(page+1)+' / '+Math.max(1,Math.ceil(dates.length/n));
  $('newer').disabled=!page;$('older').disabled=(page+1)*n>=dates.length;
 }
 async function loadDates(note){
  const result=await action('list');
  if(!/^LIST (?:[0-9]{13}(?:,[0-9]{13})*)?$/.test(result)){
   dates=[];drawDates();$('backupNote').textContent=error(result);return;
  }
  dates=result.slice(5).split(',').filter(Boolean);drawDates();
  $('backupNote').textContent=note||(preview?rvText('미리보기 · 예시 백업'):rvText('내비 앱에 보관 · 계기판에서 복구를 확인하세요.'));
 }
 async function change(cmd){
  if(busy)return;
  busy=true;$('backupNote').textContent=rvText('확인 중…');
  const result=await action(cmd);
  if(result==='SAVED'){page=0;await loadDates(preview?rvText('미리보기 · 백업 예시'):rvText('계기판에 백업을 저장했습니다.'))}
  else $('backupNote').textContent=result==='CONFIRM'?(preview?rvText('미리보기 · 복구 요청 예시'):rvText('내비에서 확인하세요. 복구 직전 현재 설정도 보관합니다.')):error(result);
  busy=false;
 }
 $('older').onclick=()=>{page++;drawDates()};$('newer').onclick=()=>{page--;drawDates()};
 $('newBackup').onclick=()=>change('backup');
 $('closeOptions').onclick=close;$('snapshots').onclick=open;
 window.addEventListener('resize',()=>{if(!options.hidden)drawDates()});
 return {close};
})();
