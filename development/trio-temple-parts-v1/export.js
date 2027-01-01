function exportRig(pose,rig){
 const a=['frame,strand,row,left,y1,right,y2'];
 for(let f=0;f<97;f++)for(const h of ['T1','T2']){
  const e=pose(rig,h,f).edges;
  for(let j=0;j<=16;j++)a.push([f,h,j,...e[2*j],...e[2*j+1]].join(','));
 }
 return a.join('\n')
}
const path=require('path'),fs=require('fs'),base=path.resolve(process.argv[2]||'../trio-temple-rig-v1');
fs.writeFileSync('edges.csv',exportRig(require(path.join(base,'rig.js')),require(path.join(base,'rig.json')))+'\n');
