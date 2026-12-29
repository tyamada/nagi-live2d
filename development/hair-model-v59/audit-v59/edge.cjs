const fs=require('fs'),cp=require('child_process'),os=require('os'),path=require('path')
const rows=['version,view,id,row,left,right,width']
for(const v of [58,59]){
 let src=fs.readFileSync('../hair-model-v'+v+'/Hair.java','utf8').split(' public static void main')[0]
 src=src.replace('p.closePath();var old','p.closePath();if(scan(i,p))return;var old')
 const tmp=fs.mkdtempSync(path.join(os.tmpdir(),'nagiArc-')),file=path.join(tmp,'Hair.java')
 fs.writeFileSync(file,src+`
 static boolean scan(int i,Shape s){
  var shape=g.getTransform().createTransformedShape(s);
  for(int y=500;y<548;y++){
   int l=65000,r=0;
   for(int x=33000;x<65000;x+=5)if(shape.contains(x/100.,y+.5)){l=Math.min(x,l);r=x;}
   if(r>0)System.out.println("${v},"+names[view]+","+id(i)+","+y+","+l/100.+","+r/100.+","+(r-l)/100.);
  }
  return true;
 }
 public static void main(String[] args){
  mode=2;q=2;
  for(view=2;view<=6;view+=4){flip=view==2?1:-1;g=new BufferedImage(1,1,1).createGraphics();g.translate(496,0);g.scale(flip,1);sideLong(12,-10,4,-62,-61);g.dispose();}
 }
}`)
 rows.push(cp.execFileSync(process.argv[2]||'java',[file],{encoding:'utf8'}).trim().replace(/\r/g,''))
 fs.unlinkSync(file);fs.rmdirSync(tmp)
}
fs.writeFileSync('audit-v59/edge.csv',rows.join('\n')+'\n')
