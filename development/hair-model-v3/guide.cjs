const fs=require('fs')
const views=['front','left45','left90','left135','back','right135','right90','right45']
const titles=['正面','左前45°','左側面','左後ろ45°','背面','右後ろ45°','右側面','右前45°']
// Fresh observations in 248 x 396.5 illustration space. The far side is estimated.
const axial=[
 [124,124,124,124,124,124,124,124,104,144],
 [123,108,126,126,122,122,122,122,106,140],
 [124,103,129,126,117,119,123,125,128,129],
 [125,111,123,125,124,123,122,123,111,144],
 [124,124,124,124,124,124,124,124,104,144],
 [124,137,122,122,122,122,122,122,102,136],
 [120,139,117,118,124,122,121,120,114,112],
 [122,137,119,119,122,123,123,123,108,142]]
// shoulder, elbow, wrist, fingertips, hip, knee, ankle, forefoot
const limbs=[
 [[96,105,91,151,78,202,74,232,109,185,109,261,110,355,109,379],[152,105,157,151,170,202,174,232,139,185,139,261,138,355,140,379]],
 [[103,104,100,151,84,201,78,231,110,185,109,261,111,354,96,378],[146,105,153,151,161,203,162,234,136,186,134,262,133,355,120,380]],
 [[124,104,125,151,119,203,118,233,124,185,121,261,126,355,104,379],[130,104,128,151,121,203,120,234,126,186,122,262,128,355,106,379]],
 [[146,104,154,151,161,201,165,229,135,185,134,260,140,354,126,375],[101,104,92,152,82,202,78,232,110,185,111,261,114,355,100,377]],
 [[152,105,158,151,172,201,174,232,141,185,140,261,139,354,140,378],[96,105,90,151,77,201,73,232,107,185,108,261,109,354,108,378]],
 [[103,104,95,151,85,202,81,232,108,185,108,261,104,354,118,377],[141,103,146,151,158,201,162,229,134,185,133,261,129,354,142,375]],
 [[116,104,116,151,120,203,122,234,119,185,118,261,115,355,138,379],[122,104,120,151,124,202,126,232,123,185,121,261,118,354,140,378]],
 [[98,105,88,151,84,202,84,234,110,185,110,262,108,354,125,379],[145,104,150,151,160,201,164,231,136,185,135,261,133,354,150,376]]]
const csv=['view,id,parent,x,y,radius,visibility'],atlas={}
fs.mkdirSync('guides',{recursive:true})
for(let v=0;v<8;v++){
 const nodes=[],a=axial[v],d=[0,-1,-1,-1,0,1,1,1][v],rear=v>=3&&v<=5
 function add(id,parent,x,y,r,hidden=false){
  const row={id,parent,x:Math.round(x*4),y:Math.round(y*4),r:Math.round(r*4),hidden}
  if((parent&&!nodes.some(z=>z.id===parent))||nodes.some(z=>z.id===id)||row.x<0||row.x>=992||row.y<0||row.y>=1586)throw Error(id)
  csv.push([views[v],id,parent,row.x,row.y,row.r,hidden?'estimated':'projected'].join(','))
  nodes.push(row)
 }
 add('Pelvis','',a[7],183,10)
 add('Waist','Pelvis',a[6],165,7)
 add('Spine','Waist',a[5],142,6)
 add('Chest','Spine',a[4],116,8)
 add('Collar','Chest',a[3],94,5)
 add('Neck','Collar',a[2],82,5)
 add('Head','Neck',a[0],54,8)
 add('Crown','Head',a[0],21,2)
 add('Chin','Head',a[1],v===4?74:77,2,rear)
 for(let b=0;b<2;b++){
  const s=b?'L':'R',m=limbs[v][b],far=d===-1?!b:d===1?!!b:false,h=far&&(v===2||v===6)
  let n=(id,p,x,y,r,hidden=h)=>add(s+id,p==='Head'||p==='Collar'||p==='Pelvis'?p:s+p,x,y,r,hidden)
  n('Ear','Head',a[rear?9-b:8+b],60,3,far||v===4)
  n('Clavicle','Collar',(a[3]+m[0])/2,98,3)
  n('Shoulder','Clavicle',m[0],m[1],8)
  n('Elbow','Shoulder',m[2],m[3],6)
  n('Wrist','Elbow',m[4],m[5],4)
  n('Palm','Wrist',m[4]*.62+m[6]*.38,m[5]+11,4)
  const sign=(b?-1:1)*(rear?-1:1)
  for(let finger=0;finger<5;finger++){
   let prev='Palm',prefix=['Thumb','Index','Middle','Ring','Little'][finger]
   for(let k=0;k<4;k++){
    let t=(finger===0?[.29,.43,.57,.70]:[.48,.71,.86,1])[k]
    t*=[1,.967,1,.949,.858][finger]
    let x=m[4]+(m[6]-m[4])*t+sign*[4.9,2.6,.9,-1.1,-3][finger]
    if(finger===0)x+=sign*(k<2?0:-1.6*(k-1))
    const id=prefix+['Base','Mid','End','Tip'][k]
    n(id,prev,x,m[5]+(m[7]-m[5])*t,k===3?.54:.74,true);prev=id
   }
  }
  n('Hip','Pelvis',m[8],m[9],8)
  n('Knee','Hip',m[10],m[11],8)
  n('Ankle','Knee',m[12],m[13],5)
  n('Heel','Ankle',m[12]-d*2,373,3)
  n('Ball','Ankle',m[14]-d*4,m[15]-3,4)
  n('Toe','Ball',m[14]+d*3,m[15],2,true)
 }
 if(nodes.length!==73)throw Error(nodes.length)
 const find=id=>nodes.find(n=>n.id===id)
 let links='',dots='',rings=''
 for(const n of nodes){
  const {x,y,r,id,hidden}=n,p=find(n.parent),col=id.startsWith('R')?'#1464cc':id.startsWith('L')?'#e34824':'#05756c',w=r<6?1.5:3
  if(p)links+='<path d="M'+p.x+' '+p.y+'L'+x+' '+y+'" stroke="'+col+'" stroke-width="'+w+'" '+(hidden?'stroke-dasharray="5 3"':'')+'/>'
  const center=Math.max(1.6,Math.min(r*.39,7))
  rings+='<circle cx="'+x+'" cy="'+y+'" r="'+r+'" fill="'+col+'" fill-opacity=".13" stroke="'+col+'" stroke-width="1.8"/>'
  dots+='<circle cx="'+x+'" cy="'+y+'" r="'+center+'" fill="'+col+'" stroke="white" stroke-width="'+(r<6?1:2.4)+'"><title>'+id+'</title></circle>'
 }
 fs.writeFileSync('guides/'+views[v]+'.svg','<svg xmlns="http://www.w3.org/2000/svg" width="992" height="1586" viewBox="0 0 992 1586"><g id="axes">'+links+'</g><g id="zones">'+rings+'</g><g id="centres">'+dots+'</g></svg>')
 atlas[views[v]]=nodes
}
fs.writeFileSync('joints.csv',csv.join('\n')+'\n')

const refs=["../nagi-fullbody-new-art-v3/art/idle.png","../fullbody-rebuild-v1/artwork/N0278/v4/idle-left45.png","../fullbody-rebuild-v1/artwork/N0278/v5/idle-left90.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-left.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-right.png","../fullbody-rebuild-v1/artwork/N0278/v5/idle-right90.png","../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png"]
const palette={}
const rows=fs.readFileSync("locks.csv","utf8").trim().split(/\r?\n/).slice(1).map(r=>r.split(","))
for(const view of views){
 const list=rows.filter(r=>r[0]===view)
 if(list.length!==24||new Set(list.map(r=>r[1])).size!==24)throw Error(view)
 for(const [,id,c] of list){
  if(palette[id]&&palette[id]!==c)throw Error(id)
  palette[id]=c
 }
}
if(new Set(Object.values(palette)).size!==24||Object.keys(palette).length!==24)throw Error("palette")
const svg=views.map(v=>fs.readFileSync('guides/'+v+'.svg','utf8').replace('width="992" height="1586"','width="100%" height="100%"'))
fs.writeFileSync('data.js','const data='+JSON.stringify({titles,views,refs,palette,svg},null,1)+'\n')
new Function(fs.readFileSync('gallery.html','utf8').split('<script>')[1].split('</script>')[0])
