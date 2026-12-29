const fs=require('fs'),cp=require('child_process'),os=require('os'),path=require('path')
const tmp=fs.mkdtempSync(path.join(os.tmpdir(),'nagiCheck-'))
let s=fs.readFileSync('Hair.java','utf8').replace(/\r/g,'').split(' public static void main')[0]
 .replace('class Hair','class Audit').replace('Color c=color(i);\n  var keep','if(probe(i,path))return;Color c=color(i);\n  var keep')
 .replace('p.closePath();var old','p.closePath();if(probe(i,p))return;var old')
// Use the parent lock ID for the two painted underlays in the ownership mask.
s=s.replace('Color c=color(view==1?14:23);','if(view==1||view==6){g.setColor(new Color(view==1?15:24));g.fill(path);g.setTransform(tr);return;} Color c=color(view==1?14:23);')
if(s.split('probe(').length!==3)throw Error('source')
const f=path.join(tmp,'Audit.java')
fs.writeFileSync(f,s+fs.readFileSync('audit-v60/check.inc','utf8'))
cp.execFileSync(process.argv[2]||'java',[f],{stdio:'inherit'})
fs.unlinkSync(f);fs.rmdirSync(tmp)
const dir='audit-v60/'
function csv(file){
 const [header,...rows]=fs.readFileSync(dir+file+'.csv','utf8').trim().split(/\r?\n/)
 return rows.map(row=>Object.fromEntries(header.split(',').map((k,i)=>[k,row.split(',')[i]])))
}
const records=csv('locks-audit'),profiles=csv('profiles')
const views=[...new Set(records.map(r=>r.view))],ids=[...new Set(records.map(r=>r.id))]
const refs=["../nagi-fullbody-new-art-v3/art/idle.png","../fullbody-rebuild-v1/artwork/N0278/v4/idle-left45.png","../fullbody-rebuild-v1/artwork/N0278/v5/idle-left90.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-left.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-right.png","../fullbody-rebuild-v1/artwork/N0278/v5/idle-right90.png","../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png"]
const store={},output=['id,minMid,maxMid,minPeakWidth,maxPeakWidth,hiddenViews,tipHiddenViews,frontBackTipMirrorError,fitDepth,fitRms,maxOppositeError']
if(records.length!==192||views.length!==8||ids.length!==24)throw Error("count")
for(const r of profiles)(store[r.view+r.id]??=[]).push(r)
for(const id of ids){
 const rows=records.filter(r=>r.id===id)
 const range=k=>[Math.min(...rows.map(r=>+r[k])),Math.max(...rows.map(r=>+r[k]))]
 const x=rows.map(r=>r.tipX-496),a=x.map((_,i)=>Math.PI*i/4)
 const xx=x.reduce((s,v,i)=>s+v*Math.cos(a[i]),0)/4,z=-x.reduce((s,v,i)=>s+v*Math.sin(a[i]),0)/4
 const rms=Math.sqrt(x.reduce((s,v,i)=>s+(v-xx*Math.cos(a[i])+z*Math.sin(a[i]))**2,0)/8)
 output.push([id,...range("midline"),...range("peakRowWidth"),rows.filter(r=>+r.fullArea===0).length,rows.filter(r=>+r.tipPixels6===0).length,Math.abs(x[0]+x[4]).toFixed(1),z.toFixed(1),rms.toFixed(1),Math.max(...x.slice(0,4).map((v,i)=>Math.abs(v+x[i+4]))).toFixed(1)].join(','))
 for(const r of rows){
  const p=store[r.view+id]
  const edge=(q,k)=>q.map(t=>t[k]+','+t.y).join(' ')
  r.path=p.map(t=>t.runs.replace(/(h1)+/g,s=>'h'+s.length/2)).join('')
  r.poly=edge(p,'left')+' '+edge([...p].reverse(),'right')
 }
}
fs.writeFileSync(dir+'rotation.csv',output.join('\n')+'\n')
fs.writeFileSync(dir+'measure.js','const atlas='+JSON.stringify({records,views,ids,refs})+'\n')
