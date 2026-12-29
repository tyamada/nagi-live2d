const fs=require('fs'), assert=require('assert')
const load=(v,file)=>fs.readFileSync('../hair-model-v'+v+'/'+file,'utf8').trim().split(/\r?\n/).slice(1).map(x=>x.split(','))
const same=p=>fs.readFileSync(p).equals(fs.readFileSync('../hair-model-v39/'+p))
const a=load(39,'locks.csv'),b=load(40,'locks.csv')
assert(b.length===192&&b.every((r,i)=>r.slice(0,5).join()===a[i].slice(0,5).join()))
assert(same('joints.csv'))
const q=load(40,'check.csv')
assert(q.length===40&&q.every(r=>+r[3]===0))
const rot=load(40,'audit-v40/rotation.csv')
assert(rot.length===24&&rot.every(r=>+r[7]===0))
const audit=load(40,'audit-v40/locks-audit.csv')
assert(audit.filter(r=>r[0]==='back'&&r[1][0]==='B'&& +r[13]>0).length===10)
const result=['version,view,rowsWithGaps,largestGap']
for(let ver of [39,40]){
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
fs.writeFileSync('audit-v40/back-gaps.csv',result.join('\n')+'\n')
console.log(result)
for(const r of q)if(same('art/'+r[0]+'/'+r[1]+'.png'))console.log('unchanged',r[0],r[1])

const prior=load(39,'audit-v39/locks-audit.csv')
const key=([view,id])=>view+'/'+id
const old=new Map(prior.map(row=>[key(row),row]))
assert(old.size===192&&new Set(audit.map(key)).size===192)
const out=['view,id,v39_length,v40_length,v39_peak_width,v40_peak_width,v39_visible_pct,v40_visible_pct,v39_tip_pixels,v40_tip_pixels,dx_tip,dy_tip,v39_cover,v40_cover']
for(const row of audit){
 const p=old.get(key(row))
 assert(p&&p[2]===row[2]&&p[3]===row[3]&&p[5]===row[5])
 assert(+row[7]>0&&+row[8]>0&&+row[9]>=+row[10]&&+row[10]>=+row[11])
 if((+p[11]>0)!==(+row[11]>0)||(+p[13]>0)!==(+row[13]>0))console.log('visibility',key(row),p.slice(11),row.slice(11))
 out.push([row[0],row[1],...[7,8,12,13].flatMap(i=>[p[i],row[i]]),+row[4]-p[4],+row[5]-p[5],p[14],row[14]].join(','))
}
fs.writeFileSync('audit-v40/changes.csv',out.join('\n')+'\n')
const pairs=['version,view,y,gap,overlap']
for(const ver of [39,40]){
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
fs.writeFileSync('audit-v40/rear-pair.csv',pairs.join('\n')+'\n')
// Direction of the last 30 px of each projected lock, positive to screen right.
const tail=['view,id,v39_deg,v40_deg,v39_width30,v40_width30,v39_visible30,v40_visible30']
function tips(ver){
 const lines={}
 for(const [v,i,y,l,r,w,s,f] of load(ver,'audit-v'+ver+'/profiles.csv')){
  ;(lines[v+'/'+i]??=[]).push([+y,(+l+ +r)/2,+w,+f])
 }
 return load(ver,'audit-v'+ver+'/locks-audit.csv').map(row=>{
  const x=+row[4],y=+row[5]
  const d=lines[key(row)].reduce((a,b)=>Math.abs(a[0]-y+30)<Math.abs(b[0]-y+30)?a:b)
  return [key(row),+(Math.atan2(x-d[1],y-d[0])*180/Math.PI).toFixed(2),d[2],d[3]]
 })
}
const before=tips(39),after=tips(40)
for(const [n,b] of after.entries()){
 const a=before[n]
 assert(a[0]===b[0])
 tail.push([b[0].replace('/',','),a[1],b[1],a[2],b[2],a[3],b[3]].join(','))
}
fs.writeFileSync('audit-v40/tails.csv',tail.join('\n')+'\n')

// Compare the three requested stations before and after compositing.
const sections=['view,id,height_pct,y,x_before,x_after,width_before,width_after,solo_before,solo_after,full_before,full_after']
function samples(ver){
 const profiles={}
 for(const [v,id,y,l,r,w,s,f] of load(ver,'audit-v'+ver+'/profiles.csv')){
  ;(profiles[v+'/'+id]??=[]).push([+y,(+l+ +r)/2,w,s,f])
 }
 const table={}
 for(const [v,id,x,y,tx,ty] of load(ver,'audit-v'+ver+'/locks-audit.csv')){
  const pct=({L2:98,L4:98,L1:95,L3:95,B2:98,B9:98})[id]
  if(!pct)continue
  const target=+y+(ty-y)*pct/100
  table[[v,id,pct].join(',')]=profiles[v+'/'+id].reduce((a,b)=>Math.abs(a[0]-target)<Math.abs(b[0]-target)?a:b)
 }
 return table
}
const prevSections=samples(39),newSections=samples(40)
for(const [k,b] of Object.entries(newSections)){
 const a=prevSections[k]
 assert(a[0]===b[0])
 sections.push([k,a[0],...[1,2,3,4].flatMap(i=>[a[i],b[i]])].join(','))
}
assert(sections.length===49)
fs.writeFileSync('audit-v40/sections.csv',sections.join('\n')+'\n')