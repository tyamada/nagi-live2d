const fs=require('fs');
const rows=['version,view,y,outerX,outwardFrom610,stepOut']
for(const v of [28,29]){
const map={left90:[],right90:[]}
for(const line of fs.readFileSync('../hair-model-v'+v+'/audit-v'+v+'/profiles.csv','utf8').trim().split(/\r?\n/).slice(1)){
const [view,id,y,l,r]=line.split(',')
if(!map[view]||!id.startsWith('B')||y<610||y>670)continue
const d=view==='left90'?+r:-l
map[view][y]=Math.max(d,map[view][y]??-Infinity)
}
for(const [view,x] of Object.entries(map)){
const dif=x.slice(610).map(a=>a-x[610])
console.log(v,view,Math.max(...dif),dif[40],dif.filter((n,i)=>i&&n>dif[i-1]).length)
for(let y=610;y<=670;y++)rows.push([v,view,y,Math.abs(x[y]),x[y]-x[610],y===610?0:Math.max(0,x[y]-x[y-1])].join(','))
}}
fs.writeFileSync('audit-v29/bulge.csv',rows.join('\n')+'\n')