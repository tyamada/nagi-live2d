const fs=require('fs')
let out=['version,view,columns,largestStep,variation,excess,internalBlanks,stepsAtLeast3,secondDiffSum,peakSecondDiff,peakX']
for(const v of [50,51]){
const views={}
for(const line of fs.readFileSync('../hair-model-v'+v+'/audit-v'+v+'/profiles.csv','utf8').trim().split(/\r?\n/).slice(1)){
 const [view,id,y,l,r,w,s,f,runs]=line.split(',')
 if(id[0]!=='B'||y<610)continue
 const p=views[view]??={}
 for(const m of runs.matchAll(/M(\d+) \d+((?:h1)+)/g))for(let x=+m[1];x<+m[1]+m[2].length/2;x++)p[x]=Math.max(p[x]||0,+y)
}
for(const [view,p] of Object.entries(views)){
 const keys=Object.keys(p),ys=Object.values(p),d=ys.slice(1).map((a,i)=>keys[i+1]-keys[i]===1?Math.abs(a-ys[i]):0),tv=d.reduce((a,b)=>a+b,0)
 const turns=keys.map(x=>p[+x-1]&&p[+x+1]?Math.abs(p[+x+1]-2*p[x]+p[+x-1]):0)
 const peak=Math.max(...turns)
 out.push([v,view,ys.length,Math.max(...d),tv,keys.at(-1)-keys[0]+1===ys.length?tv-2*Math.max(...ys)+ys[0]+ys.at(-1):"",keys.at(-1)-keys[0]+1-ys.length,d.filter(n=>n>=3).length,turns.reduce((a,b)=>a+b,0),peak,keys.filter((x,i)=>turns[i]===peak).join('|')].join(','))
}}
fs.writeFileSync('audit-v51/lower-edge.csv',out.join('\n')+'\n')
console.log(out.join('\n'))