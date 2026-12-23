// Exercise phone-only instruments without GPS, network access or a vehicle.
const assert=require('node:assert/strict'),fs=require('node:fs'),vm=require('node:vm');
const source=fs.readFileSync(__dirname+'/../assets/my-car.js','utf8');
const storage=new Map();
const localStorage={getItem:k=>storage.get(k),setItem:(k,v)=>storage.set(k,v)};
function launch(){
 const elements={},document={createElementNS:()=>node(),addEventListener(){}};
 const node=(tag,style,label)=>({textContent:label,children:[],dataset:{},value:'',
  setAttribute(k,v){this[k]=v},getTotalLength:()=>604,querySelector(){return this},
  append(...nodes){this.children.push(...nodes)},replaceChildren(){this.children=[]},
  scrollIntoView(){},focus(){},blur(){},setCustomValidity(){}});
 const $=id=>elements[id]??=node();
 const gps={watchPosition(f,e){this.fix=f;this.fail=e;return 0},clearWatch(id){assert.equal(id,0);this.cleared=true}};
 const ctx={$,node,localStorage,document,window:{isSecureContext:true,addEventListener(){}},
  navigator:{geolocation:gps},setInterval(){return 10},clearInterval(){},performance,
  Records:{savedKm:()=>10000},confirm:()=>true};
 vm.runInNewContext(source+';MyCar.open()',ctx);
 return {$,gps};
}
const {$,gps}=launch();
assert($('circuit').hidden&&$('gauges').hidden);
$('toggleTrack').onclick();assert(!$('circuit').hidden&&$('gauges').hidden);
assert.equal(gps.fix,undefined);
$('gpsStart').onclick();
const at=Date.now()-4000;
for(let i=0;i<3;i++)gps.fix({timestamp:at+1000*i,coords:{latitude:37+.00018*i,longitude:127,accuracy:5,speed:20}});
assert.equal($('roadSpeed').textContent,72);
assert.equal($('roadKm').textContent,'0.04');
gps.fix({timestamp:at+3000,coords:{latitude:36,longitude:127,accuracy:75,speed:100}});
assert.equal($('roadSpeed').textContent,'—');
$('serviceView').onclick();assert(gps.cleared);
const submit={preventDefault(){}};
$('carKm').valueAsNumber=12000;$('odoForm').onsubmit(submit);
function reminder(km,date){
 $('addCare').onclick();$('partName').value='Test';
 $('partKm').value=String(km);$('partKm').valueAsNumber=km;
 $('partDate').value=date;$('careForm').onsubmit(submit);
}
reminder(70000,'2000-01-01');reminder(12499,'2099-05-01');reminder(18000,'2099-05-01');
const reloaded=launch();
assert.equal(reloaded.$('careBadge').textContent,2);
assert.equal(reloaded.$('circuit').hidden,false);
assert.equal(reloaded.$('carKm').value,12000);
assert(!JSON.stringify([...storage]).includes('latitude'));
$('gpsStart').onclick();gps.fail({code:1});assert.equal($('gpsStart').textContent,'이어서 측정');
console.log('OK: GPS lifetime, speed, distance, accuracy, display choices, date and odometer reminders');
