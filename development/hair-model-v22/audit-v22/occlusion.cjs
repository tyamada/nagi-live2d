const fs=require('fs'),cp=require('child_process'),os=require('os'),path=require('path')
const tmp=fs.mkdtempSync(path.join(os.tmpdir(),'NagiVisibility-'))
const file=path.join(tmp,'Measure.java')
let rows='version,view,lock,pngMismatch,changedPixels,maxChannelDelta,minX,minY,maxX,maxY\n'
for(const v of [21,22]){
 const work='../hair-model-v'+v
 const src=fs.readFileSync(work+'/Hair.java','utf8').split(' public static void main')[0].replace('class Hair','class Measure').replaceAll('if(mode!=4','if(i==excluded)return;if(mode!=4')
 fs.writeFileSync(file,src+`
 static int excluded;
 static BufferedImage draw(BufferedImage p,int omit){
  excluded=omit;var img=new BufferedImage(W,H,2);
  g=img.createGraphics();quality(g);g.translate(496,0);g.scale(flip,1);
  angled(p);g.dispose();return img;
 }
 public static void main(String[]args)throws Exception{
  mode=4;locks=new PrintWriter(Writer.nullWriter());
  for(int pair:new int[]{211,210,405,612,613}){
   int i=pair/100;view=i;q=min(i,8-i);flip=i>4?-1:1;
   var plate=ImageIO.read(new File("../base-body-v1/idle-v1/"+names[i]+".png"));
   var ref=ImageIO.read(new File("art/"+names[i]+"/full.png"));
   int skip=pair%100;
   var all=draw(plate,-1);var hidden=draw(plate,skip);
   int m=0,n=0,d=0,l=W,h=0,b=0,t=H;
   for(int y=45;y<800;y++)for(int x=210;x<=782;x++){
    int a=all.getRGB(x,y),c=hidden.getRGB(x,y);
    if(a!=ref.getRGB(x,y))m++;
    if(a!=c){n++;l=min(l,x);h=max(h,x);b=max(b,y);t=min(t,y);
     for(int k=0;k<32;k+=8){int e=abs((a>>k&255)-(c>>k&255));if(e>d&&e>2)System.err.println(id(skip)+" "+x+" "+y+" "+e);d=max(d,e);}}
   }
   System.out.println(names[i]+","+id(skip)+","+m+","+n+","+d+","+(n>0?l+","+t+","+h+","+b:",,,"));
  }
 }
}`)
 rows+=cp.execFileSync(process.argv[2]||'java',[file],{cwd:work,encoding:'utf8'}).trim().split(/\r?\n/).map(l=>v+','+l+'\n').join('')
}
fs.unlinkSync(file);fs.rmdirSync(tmp)
fs.writeFileSync('audit-v22/occlusion.csv',rows)
console.log(rows)
