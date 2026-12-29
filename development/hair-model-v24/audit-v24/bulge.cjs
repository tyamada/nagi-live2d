const fs=require('fs');
const rows=['version,view,y,outerX,outwardFrom610']
for(const v of [23,24]){
const map={left90:[],right90:[]}
for(const line of fs.readFileSync('../hair-model-v'+v+'/audit-v'+v+'/profiles.csv','utf8').trim().split(/\r?\n/).slice(1)){
const [view,id,y,l,r]=line.split(',')
if(!map[view]||!id.startsWith('B')||y<610||y>670)continue
const d=view==='left90'?+r:-l
map[view][y]=Math.max(d,map[view][y]??-Infinity)
}
for(const [view,x] of Object.entries(map)){
const dif=x.slice(610).map(a=>a-x[610])
console.log(v,view,Math.max(...dif),dif[40])
for(let y=610;y<=670;y++)rows.push([v,view,y,Math.abs(x[y]),x[y]-x[610]].join(','))
}}
fs.writeFileSync('audit-v24/bulge.csv',rows.join('\n')+'\n')