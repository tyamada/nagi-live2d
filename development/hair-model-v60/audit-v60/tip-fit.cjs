const fs=require('fs'),assert=require('assert')
const read=f=>fs.readFileSync(f,'utf8').trim().split(/\r?\n/).slice(1).map(s=>s.split(','))
const out=['view,id,x59,x60,y,fit59,fit60,error59,error60,tipPixels59,tipPixels60']
const prior=read('../hair-model-v59/audit-v59/locks-audit.csv'),now=read('audit-v60/locks-audit.csv')
const views=['front','left45','left90','left135','back','right135','right90','right45']
for(const [id,pct,x0,z0,r0,x1,z1,r1] of read('audit-v60/depth.csv')){
 if(+pct!==100)continue
 for(const [i,v] of views.entries()){
 const find=t=>t.find(a=>a[0]===v&&a[1]===id),p=find(prior),q=find(now)
 const t=i*Math.PI/4,fit=(x,z)=>496+x*Math.cos(t)-z*Math.sin(t),a=fit(x0,z0),b=fit(x1,z1)
 const dx=q[4]-p[4]
 assert((+p[13]>0)===(+q[13]>0)&&q[5]===p[5]&&(['S2','S4','F1','F6'].includes(id)?Math.abs(dx)<=8:dx===0))
 out.push([v,id,p[4],q[4],p[5],...[a,b,p[4]-a,q[4]-b].map(n=>n.toFixed(2)),p[13],q[13]].join(','))
 }}
assert(out.length===193)
fs.writeFileSync('audit-v60/tip-fit.csv',out.join('\n')+'\n')