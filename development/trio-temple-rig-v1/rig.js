function pose(rig,h,t,detail=true,origin=rig.origin,roll=0){
 const f=Math.floor(t), k=rig.parts[h].keys, a=k[f], b=k[Math.min(96,f+1)], u=t-f;
 const mix=(a,b,t)=>a.map((x,i)=>x+(b[i]-x)*t);
 const rotate=(p,r)=>[Math.cos(r)*p[0]-Math.sin(r)*p[1],Math.sin(r)*p[0]+Math.cos(r)*p[1]];
 const add=(p,q)=>[p[0]+q[0],p[1]+q[1]];
 const anchor=mix(a[0],b[0],u), root=add(anchor,mix(a[1],b[1],u));
 const angle=a[2]+(b[2]-a[2])*u;
 const grid=a[3].map((p,i)=>mix(p,b[3][i],u));
 const world=p=>add(origin,rotate(add(root,rotate(p,angle)),roll));
 const edges=[];
 for(let j=0;j<=16;j++)for(let d=0;d<2;d++){
  let i=Math.floor(j/4)*4+d*3,n=2*j+d;
  let p=mix(grid[i],grid[Math.min(i+4,16+3)],(j%4)/4);
  if(detail)p=add(p,mix(a[4][n],b[4][n],u));
  if(h==='T2' && j===0 && t>=18 && t<=30){
   let s=(t-18)*16,l=Math.floor(s),q=mix(rig.turn[l],rig.turn[Math.min(l+1,192)],s-l);
   let base=mix(rig.turn[(f-18)*16],rig.turn[Math.min((f-17)*16,192)],u);
   let shift=q.map((x,i)=>x-base[i]);
   p=add(p,rotate(shift,-angle));
  }
  edges.push(world(p));
 }
 return {edges,grid:grid.map(world),angle,anchor:add(origin,rotate(anchor,roll))};
}
if(typeof module!=='undefined')module.exports=pose;
