// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
(()=>{
 const translations=__DISPLAY_TEXT__;
 const storageKey='revia.ui.language';
 let choice='auto';
 try{choice=localStorage.getItem(storageKey)||choice}catch{}
 function resolve(value){
  if(value==='ko'||value==='en')return value;
  return /^ko(?:-|$)/i.test(navigator.language||'ko')?'ko':'en';
 }
 const language=resolve(choice);
 const text=key=>language==='en'&&Object.prototype.hasOwnProperty.call(translations,key)?translations[key]:key;
 globalThis.rvText=text;
 globalThis.rvLocale=language==='en'?'en-US':'ko-KR';
 document.documentElement.lang=language;
 // Only the initial template is translated. Later updates explicitly translate
 // their labels, never addresses, user notes, inputs, IDs or receipt contents.
 if(language==='en'){
  document.title=text(document.title);
  const walker=document.createTreeWalker(document.body,NodeFilter.SHOW_TEXT);
  while(walker.nextNode()){
   const node=walker.currentNode;
   if(node.parentElement.closest('script,style,textarea'))continue;
   const key=node.data.trim(),translated=text(key);
   if(translated!==key)node.data=node.data.replace(key,()=>translated);
  }
  for(const attr of ['aria-label','alt','title','placeholder']){
   for(const el of document.querySelectorAll('['+attr+']'))el.setAttribute(attr,text(el.getAttribute(attr)));
  }
 }
 const picker=document.getElementById('uiLanguage');
 if(!picker)return;
 picker.value=['ko','en'].includes(choice)?choice:'auto';
 picker.onchange=()=>{
  try{
   localStorage.setItem(storageKey,picker.value);
   if(language!==resolve(picker.value))location.reload();
  }catch{
   picker.value=choice;
   alert(text('저장 공간을 확인해 주세요.'));
  }
 };
})();
