const fs=require('fs');
function verify(rig){
 const rows=['strand,frame,step2D,rootX,rootY,minWidth,minArea2'];
 for(const h of ['T1','T2']){
 let prev;
 for(let f=0;f<=96;f++){
 let mw=Infinity,ma=Infinity;
 for(let i=0;i<=(f==96?0:15);i++){
 let {edges:e,grid:g}=pose(rig,h,f+i/16);
 for(let [pts,w] of [[e,2],[g,4]]){
 for(let j=0;j<pts.length;j++){
  if(j%w==w-1)continue;
  if(w==2)mw=Math.min(mw,pts[j+1][0]-pts[j][0]);
  if(j+w>=pts.length)continue;
  for(let [a,b,c] of [[pts[j],pts[j+1],pts[j+w]],[pts[j+1],pts[j+w+1],pts[j+w]]]){
   const det=(b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0]);
   ma=Math.min(ma,det)
  }
 }
 }
 }
 let e=pose(rig,h,f).edges;
 let step=prev?Math.max(...e.map(([x,y],j)=>Math.hypot(x-prev[j][0],y-prev[j][1]))):0;
 rows.push([h,f,step,...e[0].map((x,j)=>(x+e[1][j])/2),mw,ma].join(','));
 prev=e;
 if(!(ma>0&&mw>0))throw Error([h,f,mw,ma])
 }
 }
 return rows.join('\n')
}
const pose=require('./rig.js');
fs.writeFileSync('audit.csv',verify(JSON.parse(fs.readFileSync('rig.json','utf8')))+'\n');
