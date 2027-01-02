import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.*;
class Tip extends Film {
 static BufferedImage img(){return new BufferedImage(520,462,2);}
 static BufferedImage sheet=new BufferedImage(1080,8*182,1);
 static Graphics2D g=sheet.createGraphics();
 static void tile(BufferedImage im,int x,int y,String id){
  g.setColor(Color.GRAY);g.fillRect(x,y,270,182);g.drawImage(im,x,y,x+270,y+182,0,0,270,182,null);
  g.setColor(Color.YELLOW);g.drawString(id,x+3,y+14);
 }
 static int border(Regions a,int y,int side){
  for(int x=side<0?4:265;x>=4&&x<266;x-=side)if(a.type[y*270+x]==1)return x;
  return -1;
 }
 static double[] centroid(Regions a,int side){
  double x=0,y=0,n=0;
  for(int i=0;i<a.type.length;i++)if(a.type[i]==3&&i%270/135==side){x+=i%270;y+=i/270;n++;}
  return n==0?null:new double[]{x/n,y/n};
 }
 static int lum(int c){return (77*(c>>16&255)+150*(c>>8&255)+29*(c&255))>>8;}
 public static void main(String[] args)throws Exception{
  Path dev=Path.of(args[0]);atlas=ImageIO.read(new File("atlas.png"));
  bin=new DataInputStream(new BufferedInputStream(new FileInputStream("motion.bin")));
  var parts=new ArrayList<Part>();for(String r:Files.readAllLines(Path.of("mesh.csv")))if(!r.startsWith("layer,"))parts.add(new Part(r));
  Locale.setDefault(Locale.ROOT);
  for(var a:Files.readAllLines(Path.of("anchors.txt")))if(!a.startsWith("#")){
   var z=a.split("[|]");Regions.data.put(z[0],z);
  }
  var shift=new HashMap<String,int[]>();
  for(String line:Files.readAllLines(dev.resolve("trio-face-mesh-v32/frames.csv")).subList(1,161)){
   var z=line.split(",");
   if(z[2].equals("0"))shift.put(z[0],new int[]{n(z[3]),n(z[4])});
  }
  var detail=new PrintWriter("tip.csv");
  detail.println("pose,hairIoU,hairMismatch,earGradientMAE,earLumaMAE,earInteriorN,tipN,tipRGB");
  var measurements=new PrintWriter("tip-profile.csv");
  measurements.println("pose,cheekMAE,jawMAE,chinMAE,earLeftX,earLeftY,earRightX,earRightY");
  var models=new LinkedHashMap<String,Regions>();
  var originals=new HashMap<String,Regions>();var steps=new HashMap<String,Double>();
  var photos=new BufferedImage(1080,8*182,1);int j=0;
  for(String line:Files.readAllLines(Path.of("controls.csv")).subList(1,161)){
   String id=line.split(",")[0],m=id.split("-")[0];int f=n(id.split("-")[1]);
   step=0;for(var p:parts)p.read(f==0);
   var b=img();var ears=img();var hair=img();
   for(int i=parts.size()-1;i>=2;i--){var p=parts.get(i);p.paint(b);if(p.id.contains("Ear"))p.paint(ears);}
   parts.get(0).paint(hair);
   var model=new Regions(b,hair,ears);models.put(id,model);steps.put(id,step);
   var key=Arrays.stream(m.equals("turn")?turn:mouth).min(Comparator.comparingInt(k->Math.abs(k.frame()-f))).get();
   String name=m+"-"+String.format("%03d",key.frame());
   if(key.frame()==f){
    var raw=ImageIO.read(dev.resolve("trio-key-art-v6/full/"+name+"-front.png").toFile());
    var ref=img();var gr=ref.createGraphics();gr.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    gr.translate(260,194);gr.scale(key.scale(),key.scale());gr.translate(-key.x(),-key.y());gr.drawImage(raw,0,0,null);gr.dispose();
    int x=j/8*540,y=j%8*182;var reg=new Regions(id,ref,true);originals.put(id,new Regions(id,ref,false));var delta=shift.get(id);reg.alignTo(originals.get(id),delta[0],delta[1]);Regions.refs.put(id,reg);
    if(f==84)try(var edge=new PrintWriter("edge.csv")){
     edge.println("y,model,reference,rightModel,rightReference");
     for(int row=99;row<=120;row++)edge.println(row+","+border(model,row,-1)+","+border(reg,row,-1)+","+border(model,row,1)+","+border(reg,row,1));
    }
    int tc=0,td=0;int inter=0,union=0,grad=0,shade=0,np=0;
    for(int yy=40;yy<130;yy++)for(int xx=10;xx<120;xx++){
     int i=yy*270+xx;
     if(yy>=100&&yy<121&&xx>=70&&xx<110){
      if(model.type[i]==2||reg.type[i]==2)union++;
      if(model.type[i]==2&&reg.type[i]==2){inter++;tc++;td+=Film.diff(model.rgb[i],reg.rgb[i]);}
     }
     boolean inside=true;
     for(int off:new int[]{0,1,-1,270,-270})if(model.type[i+off]!=3||reg.type[i+off]!=3)inside=false;
     if(inside){
      np++;shade+=Math.abs(lum(model.rgb[i])-lum(reg.rgb[i]));
      for(int off:new int[]{1,270})grad+=Math.abs((lum(model.rgb[i+off])-lum(model.rgb[i-off]))-(lum(reg.rgb[i+off])-lum(reg.rgb[i-off])));
     }
    }
    detail.println(id+","+Regions.div(inter,union)+","+(union-inter)+","+Regions.div(grad,4*np)+","+Regions.div(shade,np)+","+np+","+tc+","+Regions.div(td,3*tc));
    detail.flush();
    measurements.print(id);
    for(int[] range:new int[][]{{99,121},{121,151},{151,171}}){
     double dist=0;int count=0;
     for(int yy=range[0];yy<range[1];yy++)for(int side:new int[]{-1,1}){
      int u=border(model,yy,side),v=border(reg,yy,side);
      if(u>=0&&v>=0){dist+=Math.abs(u-v);count++;}
     }
     measurements.print(","+Regions.div(dist,count));
    }
    for(int side=0;side<2;side++){
     var e=centroid(model,side);var r=centroid(reg,side);
     if(e==null||r==null)measurements.print(",,");
     else measurements.printf(",%.3f,%.3f",e[0]-r[0],e[1]-r[1]);
    }
    measurements.println();
    if(f==84){detail.close();return;}var save=g;g=photos.createGraphics();tile(reg.preview(),x,y,id);tile(model.preview(),x+270,y,"v52");g.dispose();g=save;
    tile(reg.mask(),x,y,id);tile(model.mask(),x+270,y,"model");j++;
   }
  }
  measurements.close();
  ImageIO.write(photos,"png",new File("aligned.png"));
  ImageIO.write(sheet,"png",new File("regions.png"));
  try(var out=new PrintWriter("frames.csv");var it=new PrintWriter("intervals.csv")){
   String earCols=",screenLeftN,refLeftN,leftIoU,screenRightN,refRightN,rightIoU";
   out.println("pose,ref,offset,dx,dy,faceN,faceMAE,eyeN,eyeMAE,noseN,noseMAE,mouthN,mouthMAE,earN,earMAE,faceIoU,fringeIoU,earIoU,extraCover,extraExposure,windowN,pairedN,before,after"+earCols);
   it.print("from,to,left,right,span,nearestMid,vertexStep");
   for(String k:new String[]{"face","fringe","ear"})for(String s:new String[]{"N","Change","RefRate","Residual","Flips","RefFlipsPerFrame","MidN","MidMAE"})it.print(","+k+s);
   it.println(earCols);
   String prev="";
   for(var id:models.keySet()){
    String m=id.split("-")[0];int f=n(id.split("-")[1]);
    String near=null,lo=null,hi=null;int offset=1000;
    for(var k:Regions.refs.keySet())if(k.startsWith(m)){
     int d=n(k.split("-")[1])-f;
     if(Math.abs(d)<Math.abs(offset)){near=k;offset=d;}
     if(d<0)lo=k;else if(hi==null)hi=k;
    }
    var r=Regions.refs.get(near);var model=models.get(id);
    out.println(id+","+near+","+offset+","+r.dx+","+r.dy+Regions.metrics(model,r)+Regions.paired(model,r,originals.get(near))+Regions.ears(model,model,r));
    if(f!=0){
     int dt=lo==null||hi==null?0:n(hi.split("-")[1])-n(lo.split("-")[1]);
     String closest=dt==0?near:(f*2-1<=n(lo.split("-")[1])+n(hi.split("-")[1])?lo:hi);
     it.println(prev+","+id+","+(lo==null?"":lo)+","+(hi==null?"":hi)+","+dt+","+closest+","+steps.get(id)+Regions.interval(models.get(prev),model,dt==0?r:Regions.refs.get(lo),dt==0?r:Regions.refs.get(hi),dt,Regions.refs.get(closest))+Regions.ears(models.get(prev),model,Regions.refs.get(closest)));
    }
    prev=id;
   }
  }
 }
}
