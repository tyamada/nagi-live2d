const fs=require('fs'), assert=require('assert')
const load=(v,file)=>fs.readFileSync('../hair-model-v'+v+'/'+file,'utf8').trim().split(/\r?\n/).slice(1).map(x=>x.split(','))
const same=p=>fs.readFileSync(p).equals(fs.readFileSync('../hair-model-v8/'+p))
const a=load(8,'locks.csv'),b=load(9,'locks.csv')
assert(b.length===192&&b.every((r,i)=>r.slice(0,5).join()===a[i].slice(0,5).join()))
assert(same('joints.csv'))
const q=load(9,'check.csv')
assert(q.length===40&&q.every(r=>+r[3]===0))
const rot=load(9,'audit-v9/rotation.csv')
assert(rot.length===24&&rot.every(r=>+r[7]===0))
const audit=load(9,'audit-v9/locks-audit.csv')
assert(audit.filter(r=>r[0]==='back'&&r[1][0]==='B'&& +r[13]>0).length===10)
const result=['version,view,rowsWithGaps,largestGap']
for(let ver of [8,9]){
 const views={}
 for(const [v,id,y,l,r] of load(ver,'audit-v'+ver+'/profiles.csv')){
  if(id.startsWith('B')&&+y>=110&&+y<=430)((views[v]??={})[y]??=[]).push([+l,+r])
 }
 for(const [v,rows] of Object.entries(views)){
  let n=0,max=0
  for(const ranges of Object.values(rows)){
   let right=0,gap=0
   for(const [l,r] of ranges.sort((a,b)=>a[0]-b[0])){
    if(right)gap=Math.max(gap,l-right-1)
    right=Math.max(right,r)
   }
   if(gap)n++
   max=Math.max(max,gap)
  }
  result.push([ver,v,n,max].join(','))
 }
}
fs.writeFileSync('audit-v9/back-gaps.csv',result.join('\n')+'\n')
console.log(result)
for(const r of q)if(same('art/'+r[0]+'/'+r[1]+'.png'))console.log('unchanged',r[0],r[1])

const prior=load(8,'audit-v8/locks-audit.csv')
const key=([view,id])=>view+'/'+id
const old=new Map(prior.map(row=>[key(row),row]))
assert(old.size===192&&new Set(audit.map(key)).size===192)
const out=['view,id,v8_length,v9_length,v8_peak_width,v9_peak_width,v8_visible_pct,v9_visible_pct,v8_tip_pixels,v9_tip_pixels,dx_tip,dy_tip,v8_cover,v9_cover']
for(const row of audit){
 const p=old.get(key(row))
 assert(p&&p[2]===row[2]&&p[3]===row[3]&&p[5]===row[5])
 assert(+row[7]>0&&+row[8]>0&&+row[9]>=+row[10]&&+row[10]>=+row[11])
 if((+p[11]>0)!==(+row[11]>0)||(+p[13]>0)!==(+row[13]>0))console.log('visibility',key(row),p.slice(11),row.slice(11))
 out.push([row[0],row[1],...[7,8,12,13].flatMap(i=>[p[i],row[i]]),+row[4]-p[4],+row[5]-p[5],p[14],row[14]].join(','))
}
fs.writeFileSync('audit-v9/changes.csv',out.join('\n')+'\n')
const pairs=['version,view,y,gap,overlap']
for(const ver of [8,9]){
 const rows={}
 for(const [v,id,y,l,r] of load(ver,'audit-v'+ver+'/profiles.csv')){
  if(+y<270||+y>549||!(v==='left135'?['L3','L4']:v==='right135'?['L1','L2']:[]).includes(id))continue
  ;(rows[v+','+y]??=[]).push([+l,+r])
 }
 for(const [k,r] of Object.entries(rows)){
  if(r.length!==2)continue
  const delta=Math.max(r[0][0],r[1][0])-Math.min(r[0][1],r[1][1])-1
  pairs.push([ver,k,Math.max(0,delta),Math.max(0,-delta)].join(','))
 }
}
fs.writeFileSync('audit-v9/rear-pair.csv',pairs.join('\n')+'\n')