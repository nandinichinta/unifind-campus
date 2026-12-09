document.querySelectorAll('input[type="date"]').forEach(input=>{if(!input.max)input.max=new Date().toISOString().slice(0,10)});
document.querySelectorAll('.searchbar input').forEach(input=>input.addEventListener('keydown',e=>{if(e.key==='Enter')input.form.requestSubmit()}));

const photoInput=document.querySelector('input[name="photo"]');
if(photoInput){const preview=document.createElement('img');preview.className='photo-preview';preview.alt='Selected item photo preview';preview.hidden=true;photoInput.insertAdjacentElement('afterend',preview);photoInput.addEventListener('change',()=>{const file=photoInput.files[0];if(!file){preview.hidden=true;return}if(file.size>5*1024*1024){photoInput.setCustomValidity('Photo must be 5 MB or smaller.');photoInput.reportValidity();photoInput.value='';preview.hidden=true;return}photoInput.setCustomValidity('');preview.src=URL.createObjectURL(file);preview.hidden=false})}
