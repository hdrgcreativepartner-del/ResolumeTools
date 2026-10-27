const {test}=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const vm=require('node:vm');
// Exercise the actual import gate without a browser dependency.
const source=fs.readFileSync(require('node:path').join(__dirname,'../app.js'),'utf8');
const validate=vm.runInNewContext('('+source.slice(source.indexOf('function valid(d)'),source.indexOf("$('file').onchange"))+')');
const fixture=()=>({format:'hdrg-vector',version:1,width:960,height:540,objects:[{id:'one',name:'Box',type:'rect',fill:'#47ddba',x:0,y:0,w:100,h:50}]});
test('valid project survives JSON save/open round trip',()=>assert.equal(validate(JSON.parse(JSON.stringify(fixture()))),true));
test('rejects unsupported versions and malformed CDR-like inputs',()=>{assert.equal(validate({...fixture(),version:2}),false);assert.equal(validate({format:'CDR'}),false);});
test('rejects duplicate IDs',()=>{const d=fixture();d.objects.push({...d.objects[0]});assert.equal(validate(d),false);});
test('rejects script elements and unsafe color values',()=>{const d=fixture();d.objects[0].type='script';assert.equal(validate(d),false);d.objects[0].type='rect';d.objects[0].fill='url(https://example.com/x)';assert.equal(validate(d),false);});
test('rejects invalid dimensions and non-finite coordinates',()=>{const d=fixture();d.width=90000;assert.equal(validate(d),false);d.width=960;d.objects[0].x=NaN;assert.equal(validate(d),false);});
test('accepts text as data and rejects invalid font size',()=>{const d=fixture();d.objects=[{id:'t',name:'Title',type:'text',text:'<script>not markup</script>',fill:'#000000',x:0,y:50,size:48}];assert.equal(validate(d),true);d.objects[0].size=-1;assert.equal(validate(d),false);});
