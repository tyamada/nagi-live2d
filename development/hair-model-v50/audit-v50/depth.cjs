const fs=require('fs')
const read=(v,file)=>fs.readFileSync('../hair-model-v'+v+'/audit-v'+v+'/'+file+'.csv','utf8').trim().split(/\r?\n/).slice(1).map(r=>r.split(','))
const result=['id,percent,v49_X,v49_Z,v49_rms,v50_X,v50_Z,v50_rms,v50_minWidth,v50_maxWidth,v50_minVisibleWidth,v50_maxVisibleWidth']
function tracks(v){
 const locks=read(v,'locks-audit'),sections=read(v,'profiles'),map={}
 for(const [view,id,y,l,r,w,s,f] of sections)(map[view+id]??=[]).push([+y,(+l + +r)/2,+w,+f])
 const out={}
 for(const [view,id,x,y,u,t] of locks){
  const p=map[view+id]
  if(!p.length)throw Error(view+id)
  for(let n=0;n<=10;n++){
   const target=+y+(t-y)*n/10
   const sample=p.reduce((a,b)=>Math.abs(a[0]-target)<Math.abs(b[0]-target)?a:b)
   ;(out[id+'_'+n]??=[]).push([(n===0?+x:n===10?+u:sample[1])-496,sample[2],sample[3]])
  }
 }
 return out
}
function fit(p){
 if(p.length!==8)throw Error('views')
 const c=i=>Math.cos(i*Math.PI/4),s=i=>Math.sin(i*Math.PI/4)
 const x=p.reduce((a,b,i)=>a+b[0]*c(i),0)/4,z=-p.reduce((a,b,i)=>a+b[0]*s(i),0)/4
 return [x,z,Math.sqrt(p.reduce((a,b,i)=>a+(b[0]-x*c(i)+z*s(i))**2,0)/8)].map(n=>+n.toFixed(2))
}
const a=tracks(49),b=tracks(50),stats=[]
for(const k in b){
 const [id,n]=k.split('_'),u=fit(a[k]),v=fit(b[k])
 const range=i=>[Math.min(...b[k].map(x=>x[i])),Math.max(...b[k].map(x=>x[i]))]
 result.push([id,n*10,...u,...v,...range(1),...range(2)].join(','))
 stats.push([id[0],+n,u[2],v[2],id])
}
for(const group of ['F','S','L','B','']){
 for(const type of [0,1,10]){
 const p=stats.filter(r=>(!group||r[0]===group)&&(type===1?r[1]>0&&r[1]<10:r[1]===type))
 console.log(group,type,...[2,3].map(i=>(p.reduce((sum,r)=>sum+r[i],0)/p.length).toFixed(2)),p.sort((a,b)=>b[3]-a[3])[0].slice(1))
 }
}
fs.writeFileSync('audit-v50/depth.csv',result.join('\n')+'\n')
for(const dir of ['audit-v50/']){
 const doc={children:[],append(x){this.children.push(x)},getElementById(){return this},createElement(){return {}},querySelector(){return this},checked:true}
 new Function('document',fs.readFileSync(dir+'measure.js','utf8')+fs.readFileSync(dir+'index.html','utf8').split('<script>')[1].split('</script>')[0]+';for(let b of buttons.children){b.onclick();if(document.innerHTML.match(/<article>/g).length!==8)throw Error()}')(doc)
}
