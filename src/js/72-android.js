/* ================= Android app (com.serena.twelverounds, android/) ================= */
// The Android app shows the PWA build in a WebView and adds window.TRApp. Everything here is skipped in a browser.
// - Move a career in: a save code (TR1:...) put in the app's import file is imported once into the first free slot.
// - Copy and keep-awake go through Android, because the WebView's own clipboard and wake lock APIs aren't reliable.
// - The back button closes an open dialog first.
(function(){
  const A=window.TRApp;if(!A)return;
  if(A.copy){try{Object.defineProperty(navigator,'clipboard',{configurable:true,value:{writeText:t=>{A.copy(String(t));return Promise.resolve()}}})}catch(e){}}
  if(A.keepAwake){try{Object.defineProperty(navigator,'wakeLock',{configurable:true,value:{request:()=>{A.keepAwake(true);return Promise.resolve({release(){A.keepAwake(false);return Promise.resolve()}})}}})}catch(e){}}
  window.TRAppBack=()=>{const ms=$$('.modal');const m=ms[ms.length-1];const c=m&&m.querySelector('[data-close]');if(c){c.click();return true}return false};
  try{
    const code=(A.takeImport&&A.takeImport()||'').trim();
    if(!code)return;
    const slot=[1,2,3].find(n=>!Save.peek(n));
    if(!slot){toast('A career is waiting to be imported. Free a slot, then reopen the app.');return}
    const g=Save.importCode(code,slot);
    A.importDone();
    if(!g){toast('The waiting save code wasn\'t valid, so nothing was imported.');return}
    loadCareer(g);Save.write();toast(`Career imported into slot ${slot}`);UI.go('home');
  }catch(e){}
})();
