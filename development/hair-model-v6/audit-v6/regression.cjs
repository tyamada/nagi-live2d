const fs=require('fs'), assert=require('assert')
const load=(v,file)=>fs.readFileSync('../hair-model-v'+v+'/'+file,'utf8').trim().split(/\r?\n/).slice(1).map(x=>x.split(','))
const same=p=>fs.readFileSync(p).equals(fs.readFileSync('../hair-model-v5/'+p))
const a=load(5,'locks.csv'),b=load(6,'locks.csv')
assert(b.length===192&&b.every((r,i)=>r.slice(0,5).join()===a[i].slice(0,5).join()))
assert(same('joints.csv'))
const q=load(6,'check.csv')
assert(q.length===40&&q.every(r=>+r[3]===0))
const rot=load(6,'audit-v6/rotation.csv')
assert(rot.length===24&&rot.every(r=>+r[7]===0))
const audit=load(6,'audit-v6/locks-audit.csv')
assert(audit.filter(r=>r[0]==='back'&&r[1][0]==='B'&& +r[13]>0).length===10)
const result=['version,view,rowsWithGaps,largestGap']
for(let ver of [5,6]){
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
fs.writeFileSync('audit-v6/back-gaps.csv',result.join('\n')+'\n')
console.log(result)
for(const r of q)if(same('art/'+r[0]+'/'+r[1]+'.png'))console.log('unchanged',r[0],r[1])
