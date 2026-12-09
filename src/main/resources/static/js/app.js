document.querySelectorAll('input[type="date"]').forEach(input=>{if(!input.max)input.max=new Date().toISOString().slice(0,10)});
document.querySelectorAll('.searchbar input').forEach(input=>input.addEventListener('keydown',e=>{if(e.key==='Enter')input.form.requestSubmit()}));
