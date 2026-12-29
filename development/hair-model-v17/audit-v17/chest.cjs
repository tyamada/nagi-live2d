const fs=require('fs'),out=['version,view,y,mainWidth,fineWidth,gap,overlap,fineVisible']
for(const v of [16,17]){
const rows={}
for(const l of fs.readFileSync('../hair-model-v'+v+'/audit-v'+v+'/profiles.csv','utf8').trim().split(/\r?\n/).slice(1)){
const [view,id,y,x,r,w,s,f]=l.split(',')
if(y<400||y>530||!(view==='left45'||view==='left90'?['L3','L4']:view==='right45'||view==='right90'?['L1','L2']:[]).includes(id))continue
;(rows[view+','+y]??=[]).push([+x,+r,+w,+f,id])
}
for(let [k,p] of Object.entries(rows)){
let [a,b]=p.sort((x,y)=>x[4].localeCompare(y[4]))
if(!b)continue
let g=Math.max(a[0],b[0])-Math.min(a[1],b[1])-1
out.push([v,k,a[2],b[2],Math.max(0,g),Math.max(0,-g),b[3]].join(','))
}}
fs.writeFileSync('audit-v17/chest.csv',out.join('\n')+'\n')