const fs=require('fs')
let out=['view,id,y,v31Left,v31Right,v32Left,v32Right,awayFromArm']
function get(v){
 const a=new Map()
 for(const row of fs.readFileSync('../hair-model-v'+v+'/audit-v'+v+'/profiles.csv','utf8').trim().split(/\r?\n/).slice(1)){
  let [view,id,y,l,r]=row.split(',')
  if(y>=508 && y<=548 && (view==='left135' && ['L3','L4'].includes(id)||view==='right135' && ['L1','L2'].includes(id)))a.set([view,id,y].join(','),[+l,+r])
 }
 return a
}
let a=get(31),b=get(32)
for(const [k,[l,r]] of a){
 const [x,y]=b.get(k)
 out.push([k,l,r,x,y,(x+y-l-r)*(k.startsWith('left')?-.5:.5)].join(','))
}
fs.writeFileSync('audit-v32/bend.csv',out.join('\n')+'\n')
