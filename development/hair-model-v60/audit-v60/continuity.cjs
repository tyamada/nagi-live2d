const fs=require('fs')
const out=['version,view,id,firstRow,lastRow,internalMissingRows,rows']
for(const v of [59,60]){
 const sets=new Map()
 for(const s of fs.readFileSync('../hair-model-v'+v+'/audit-v'+v+'/profiles.csv','utf8').trim().split(/\r?\n/).slice(1)){
  const [view,id,y]=s.split(','),k=view+','+id
  if(!sets.has(k))sets.set(k,new Set())
  sets.get(k).add(+y)
 }
 if(sets.size!==192)throw Error('records')
 for(const [k,ys] of sets){
  const a=Math.min(...ys),b=Math.max(...ys),holes=[]
  for(let i=a;i<=b;i++)if(!ys.has(i))holes.push(i)
  out.push([v,k,a,b,holes.length,holes.join(' ')].join(','))
 }
}
fs.writeFileSync('audit-v60/continuity.csv',out.join('\n')+'\n')
