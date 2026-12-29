const fs=require('fs')
const csv=name=>fs.readFileSync('audit-v55/'+name+'.csv','utf8').trim().split(/\r?\n/).slice(1).map(line=>line.split(','))
let rows=['version,aboveTip,refDx,mainDx,pairDx,mainError,pairError,mainWidth,fineWidth,gap']
for(const v of [54,55]){
 const main=[],fine=[],errors=[]
 for(const line of fs.readFileSync('../hair-model-v'+v+'/audit-v'+v+'/profiles.csv','utf8').trim().split(/\r?\n/)){
  const [view,id,y,x0,x1,width]=line.split(',')
  if(view==='right90'&&(id==='L1'||id==='L2'))(id==='L1'?main:fine)[y]=[+x0,+x1,+width]
 }
 for(const [t,r] of csv('curve')){
  const a=main[548-t],b=fine[548-t],m=a[1]-557,p=Math.max(a[1],b?.[1]??0)-557
  rows.push([v,t,r,m,p,m-r,p-r,a[2],b?.[2]??0,b?b[0]-a[1]-1:''].join(','))
  errors.push(Math.abs(p-r))
 }
 console.log(v,errors.reduce((a,b)=>a+b,0)/errors.length)
}
fs.writeFileSync('audit-v55/pair-fit.csv',rows.join('\n')+'\n')
