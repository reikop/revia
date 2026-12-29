'use strict';
var rvText = globalThis.rvText || (key => key);

// Location fixes live only for the current, visible measurement. Never send them to the car.
const MyCar=(()=>{
 const read=k=>{try{return localStorage.getItem('revia.'+k)}catch{return null}};
 const write=(k,v)=>{try{localStorage.setItem('revia.'+k,v);return true}catch{return false}};
 for(const [button,tab] of [['toggleTrack','circuit'],['toggleCluster','gauges']]){
  const key='display.'+tab,control=$(button);
  function set(on){
   $(tab).hidden=!on;
   control.setAttribute('aria-pressed',String(on));
   control.querySelector('span').textContent=on?rvText('켜짐'):rvText('꺼짐');
  }
  set(read(key)==='1');
  control.onclick=()=>{set($(tab).hidden);write(key,$(tab).hidden?'0':'1')};
 }
 const ns='http://www.w3.org/2000/svg';
 for(let i=0;i<=60;i++){
  const angle=(140+i*260/60)*Math.PI/180,major=i%10===0;
  const point=r=>[170+Math.cos(angle)*r,160+Math.sin(angle)*r];
  const tick=document.createElementNS(ns,'path');
  tick.setAttribute('d','M'+point(129)+'L'+point(major?116:123));
  tick.setAttribute('stroke',major?'#c9dcef':'#4b6783');
  tick.setAttribute('stroke-width',major?'2':'1');
  $('dialTicks').append(tick);
  if(major){
   const label=document.createElementNS(ns,'text'),[x,y]=point(101);
   label.setAttribute('x',x);label.setAttribute('y',y+4);
   label.textContent=i*4;$('dialTicks').append(label);
  }
 }
 const arc=$('dialBase').getTotalLength();
 let last=null,watch=null,clock=null,started=0,elapsed=0,metres=0,run=0;
 const pad=n=>String(n).padStart(2,'0');
 function display(kmh,quality){
  $('roadSpeed').textContent=kmh==null?'—':Math.round(kmh);
  $('roadArc').setAttribute('stroke-dasharray',(arc*Math.min(1,(kmh||0)/240))+' 700');
  $('roadFix').textContent=quality;
 }
 function stats(){
  const seconds=Math.floor((elapsed+(clock===null?0:performance.now()-started))/1000);
  $('roadTime').textContent=(seconds>=3600?Math.floor(seconds/3600)+':':'')+pad(Math.floor(seconds/60)%60)+':'+pad(seconds%60);
  $('roadKm').textContent=(metres/1000).toFixed(2);
  $('roadMean').textContent=seconds&&metres?(metres*3.6/seconds).toFixed(1):'—';
  if(clock!==null&&last&&Date.now()-last.at>8000){last=null;display(null,rvText('GPS 신호 대기'))}
 }
 function fix({coords:c,timestamp:at}){
  if(!Number.isFinite(at)||Math.abs(Date.now()-at)>8000||
     !Number.isFinite(c.latitude)||!Number.isFinite(c.longitude)||Math.abs(c.latitude)>90||Math.abs(c.longitude)>180||
     !Number.isFinite(c.accuracy)||c.accuracy<0||c.accuracy>50){
   last=null;display(null,rvText('GPS 신호 약함'));return;
  }
  const now={lat:c.latitude,lon:c.longitude,at};
  let speed=Number.isFinite(c.speed)&&c.speed>=0?c.speed:null;
  if(last){
   const dt=(at-last.at)/1000;
   if(dt<=0)return;
   if(dt<=8){
    const rad=Math.PI/180;
    const distance=6371000*rad*Math.hypot(now.lat-last.lat,(now.lon-last.lon)*Math.cos(now.lat*rad));
    if(distance/dt>95){last=null;display(null,rvText('GPS 신호 대기'));return}
    if(speed===null)speed=distance<Math.max(1,c.accuracy*.35)?0:distance/dt;
    if(speed>=.7&&speed<=95)metres+=distance;
   }
  }
  last=now;
  display(speed===null||speed>95?null:speed*3.6,rvText('정확도 ±')+Math.round(c.accuracy)+' m');
  $('gpsNote').textContent=rvText('GPS 추정값입니다. 경로와 좌표는 저장하지 않습니다.');
  stats();
 }
 function pause(note){
  if(clock===null)return;
  ++run;
  if(watch!==null)navigator.geolocation.clearWatch(watch);
  clearInterval(clock);clock=null;watch=null;last=null;
  elapsed+=performance.now()-started;
  display(null,rvText('일시 정지'));stats();
  $('gpsStart').textContent=rvText('이어서 측정');
  $('gpsNote').textContent=note||rvText('측정을 멈췄습니다. 다시 시작하면 거리와 시간이 이어집니다.');
 }
 $('gpsStart').onclick=()=>{
  if(clock!==null){pause();return}
  if(!window.isSecureContext||!navigator.geolocation){
   $('gpsNote').textContent=rvText('휴대폰에서 HTTPS 웹앱을 열고 위치 권한을 허용하세요.');return;
  }
  const id=++run;
  started=performance.now();clock=setInterval(stats,1000);
  $('gpsStart').textContent=rvText('일시 정지');$('gpsReset').disabled=false;
  $('gpsNote').textContent=rvText('이 화면에서만 측정합니다. 휴대폰의 위치 권한을 허용하세요.');
  display(null,rvText('GPS 연결 중'));
  try{
   watch=navigator.geolocation.watchPosition(p=>{if(run===id)fix(p)},e=>{
    if(run!==id)return;
    if(e.code===1)pause(rvText('위치 권한이 꺼져 있습니다. 브라우저 설정에서 허용하세요.'));
    else{last=null;display(null,rvText('GPS 신호 대기'));$('gpsNote').textContent=rvText('위치를 확인할 수 없어 신호를 기다립니다.')}
   },{enableHighAccuracy:true,maximumAge:0,timeout:12000});
  }catch{pause(rvText('휴대폰의 위치 권한을 확인하세요.'))}
 };
 $('gpsReset').onclick=()=>{
  pause();elapsed=metres=0;stats();display(null,rvText('측정 대기'));
  $('gpsStart').textContent=rvText('측정 시작');$('gpsReset').disabled=true;
  $('gpsNote').textContent=rvText('측정 기록을 초기화했습니다.');
 };
 document.addEventListener('visibilitychange',()=>{
  if(document.hidden)pause(rvText('화면이 꺼져 측정을 일시 정지했습니다.'));
  else if(!$('myCar').hidden)refresh();
 });
 window.addEventListener('pagehide',()=>pause());

 // Service reminders use local calendar days and cumulative odometer readings.
 const key='care.v1',day=86400000;
 let care={km:null,items:[]},editing=-1;
 try{
  const saved=JSON.parse(read(key));
  if(saved&&Array.isArray(saved.items))care=saved;
 }catch{}
 function current(){
  const recorded=Records.savedKm();
  return recorded==null?care.km:Math.max(recorded,care.km||0);
 }
 function save(next){
  if(!write(key,JSON.stringify(next))){
   $('careSummary').textContent=rvText('브라우저 저장 공간을 확인하세요.');return false;
  }
  care=next;return true;
 }
 function refresh(){
  const km=current(),date=new Date(),today=Date.UTC(date.getFullYear(),date.getMonth(),date.getDate());
  if(document.activeElement!==$('carKm'))$('carKm').value=km??'';
  const list=$('careList');list.replaceChildren();
  const items=care.items.map((item,index)=>{
   const days=item.date?(Date.parse(item.date)-today)/day:Infinity;
   const left=item.km!=null&&km!=null?item.km-km:Infinity;
   return {item,index,days,left,level:days<=0||left<=0?2:days<=30||left<=500?1:0};
  }).sort((a,b)=>b.level-a.level||a.days-b.days||a.left-b.left);
  let due=0;
  for(const {item,index,days,left,level} of items){
   if(level)due++;
   const row=node('article','careItem'),info=node('div','');
   row.dataset.due=String(level);
   info.append(node('strong','',item.name),node('span','',level===2?rvText('교체 시기'):level?rvText('교체 임박'):rvText('예정')));
   const detail=[];
   if(item.km!=null)detail.push(item.km.toLocaleString()+' km'+(km==null?'':left<=0?rvText(' 도달'):' · '+left.toLocaleString()+rvText(' km 남음')));
   if(item.date)detail.push(item.date+(days<=0?rvText(' 도래'):' · '+days+rvText('일 남음')));
   const edit=node('button','',rvText('수정')),remove=node('button','',rvText('삭제'));
   edit.onclick=()=>editItem(index);
   remove.onclick=()=>{
    if(!confirm(item.name+rvText(' 일정을 삭제할까요?')))return;
    if(save({...care,items:care.items.filter((_,i)=>i!==index)}))closeForm();
   };
   row.append(info,node('p','',detail.join(' / ')),edit,remove);list.append(row);
  }
  $('careBadge').hidden=!due;$('careBadge').textContent=due;
  $('careSummary').textContent=!items.length?rvText('교체할 소모품과 예정일 또는 거리를 등록하세요.'):
   due?rvText('교체 시기가 다가온 항목이 ')+due+(due===1&&globalThis.rvLocale==='en-US'?' item':rvText('개 있습니다.')):km==null?rvText('거리 알림을 받으려면 현재 누적 거리를 입력하세요.'):rvText('등록한 교체 일정 ')+items.length+(items.length===1&&globalThis.rvLocale==='en-US'?' item':rvText('개'));
 }
 $('odoForm').onsubmit=e=>{
  e.preventDefault();
  const km=$('carKm').valueAsNumber;
  if(km<(Records.savedKm()??0)){$('careSummary').textContent=rvText('차계부의 누적 거리보다 작습니다.');return}
  if(save({...care,km})){refresh();$('carKm').blur()}
 };
 function editItem(index){
  editing=index;
  $('partName').setCustomValidity('');$('partKm').setCustomValidity('');
  const item=care.items[index]||{};
  $('partName').value=item.name||'';$('partKm').value=item.km??'';$('partDate').value=item.date||'';
  $('careForm').hidden=false;$('addCare').hidden=true;
  $('partName').focus();$('careForm').scrollIntoView({block:'nearest'});
 }
 function closeForm(){
  editing=-1;$('careForm').hidden=true;$('addCare').hidden=false;refresh();
 }
 $('addCare').onclick=()=>editItem(-1);
 $('cancelCare').onclick=closeForm;
 $('careForm').onsubmit=e=>{
  e.preventDefault();
  const name=$('partName').value.trim(),date=$('partDate').value,km=$('partKm').value===''?null:$('partKm').valueAsNumber;
  if(!name||(!date&&km==null)){
   const field=$(name?'partKm':'partName');
   field.setCustomValidity(name?rvText('거리 또는 날짜를 입력하세요.'):rvText('소모품명을 입력하세요.'));
   field.reportValidity();return;
  }
  const items=care.items.slice();items[editing<0?items.length:editing]={name,km,date};
  if(save({...care,items}))closeForm();
 };
 $('careForm').oninput=()=>{for(const id of ['partName','partKm'])$(id).setCustomValidity('')};
 function view(maintenance){
  if(maintenance)pause();
  $('gpsPanel').hidden=maintenance;$('carePanel').hidden=!maintenance;
  $('driveView').setAttribute('aria-pressed',String(!maintenance));
  $('serviceView').setAttribute('aria-pressed',String(maintenance));
  $('myCar').scrollTop=0;refresh();
 }
 $('driveView').onclick=()=>view(false);
 $('serviceView').onclick=()=>view(true);
 return {open:refresh,pause};
})();
