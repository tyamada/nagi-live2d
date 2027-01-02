import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Review{
 static BufferedImage atlas;
 static DataInputStream bin;
 static int n(String a){return Integer.parseInt(a);}
 static class Part{
  int[] tri;float[] uv,pos,last;float op,red,green,blue;int tx,ty,x,y,w,h;String id;
  Part(String r)throws Exception{
   var a=r.split(",");id=a[0];uv=new float[2*n(a[1])];tri=new int[3*n(a[2])];x=n(a[3]);y=n(a[4]);w=n(a[5]);h=n(a[6]);tx=n(a[7]);ty=n(a[8]);
   for(int i=0;i<uv.length;i++)uv[i]=bin.readFloat();
   for(int i=0;i<tri.length;i++)tri[i]=bin.readInt();
  }
  void read(boolean start)throws Exception{
   op=bin.readFloat();red=bin.readFloat();green=bin.readFloat();blue=bin.readFloat();last=pos;pos=new float[uv.length];
   for(int i=0;i<pos.length;i+=2){
    pos[i]=bin.readFloat();pos[i+1]=bin.readFloat();
    if(!start)step=max(step,hypot(pos[i]-last[i],pos[i+1]-last[i+1]));
   }
  }
  void paint(Canvas b){
   boolean ear=id.contains("Ear");
   boolean eye=!id.equals("FillLidSkin")&&!id.equals("AltEyeSkin")&&
     id.matches(".*(Lash|Lid|Iris|Pupil|Sclera|Catchlight|WhiteShadow|UnderEye).*");
   int tag=++b.layer;
   for(int i=0;i<tri.length;i+=3){
    int a=tri[i]*2,d=tri[i+1]*2,e=tri[i+2]*2;
    double X=pos[a],Y=pos[a+1],dx=pos[d]-X,dy=pos[d+1]-Y,ex=pos[e]-X,ey=pos[e+1]-Y,det=dx*ey-ex*dy;
    if(!(det>0))throw new Error(id);
    if(op<=0)continue;
    for(int j=(int)floor(Y+min(0,min(dy,ey)));j<ceil(Y+max(0,max(dy,ey)));j++)
    for(int k=(int)floor(X+min(0,min(dx,ex)));k<ceil(X+max(0,max(dx,ex)));k++){
     double s=((k+.5-X)*ey-(j+.5-Y)*ex)/det,t=((j+.5-Y)*dx-(k+.5-X)*dy)/det;
     if(s<0||t<0||s+t>1)continue;
     int u=(int)floor(uv[a]+s*(uv[d]-uv[a])+t*(uv[e]-uv[a]))-x,v=(int)floor(uv[a+1]+s*(uv[d+1]-uv[a+1])+t*(uv[e+1]-uv[a+1]))-y;
     if(u<0||u>=w||v<0||v>=h)continue;
     int stride=id.equals("LashContact")?5:1;int c=atlas.getRGB(tx+stride*u+stride/2,ty+stride*v+stride/2);if(id.equals("R_EarDetail")){
      int rx=(int)floor(4*(uv[a]+s*(uv[d]-uv[a])+t*(uv[e]-uv[a])-x));
      int ry=(int)floor(4*(uv[a+1]+s*(uv[d+1]-uv[a+1])+t*(uv[e+1]-uv[a+1])-y));
      c=atlas.getRGB(tx+rx,ty+ry);
     }
     double alpha=(c>>>24)*op/255.;
     if(alpha<=0)continue;
     if(red!=1||green!=1||blue!=1)c=(c&0xff000000)|(round((c>>16&255)*red)<<16)|(round((c>>8&255)*green)<<8)|round((c&255)*blue);
     int p=j*520+k;
     if(b.stamp[p]==tag)continue;
     b.stamp[p]=tag;
     b.add(p,c,min(1,alpha),eye,ear);
    }
   }
  }
 }
 static double step;
 static final int N=520*462;
 // Layers arrive nearest first. Only unoccluded alpha contributes.
 static class Canvas{
  int layer;
  int[] stamp=new int[N];
  float[] a=new float[N],rgb=new float[3*N],eyes=new float[N],ears=new float[N];
  void add(int p,int c,double opacity,boolean eye,boolean ear){
   double w=(1-a[p])*opacity;
   a[p]+=w;
   for(int j=0;j<3;j++)rgb[p*3+j]+=w*(c>>(16-8*j)&255);
   if(eye)eyes[p]+=w;
   if(ear)ears[p]+=w;
  }
  BufferedImage rgba(){
   var buf=new BufferedImage(520,462,BufferedImage.TYPE_INT_ARGB);
   for(int p=0;p<N;p++)if(a[p]>0){
    int c=round(255*a[p]);
    for(int j=0;j<3;j++)c=(c<<8)|min(255,round(rgb[p*3+j]/a[p]));
    buf.setRGB(p%520,p/520,c);
   }
   return buf;
  }
 }
 static double sample(BufferedImage im,double x,double y,int j){
  int X=(int)floor(x),Y=(int)floor(y),shift=16-8*j;
  double s=0;
  for(int v=Y;v<=Y+1;v++)for(int u=X;u<=X+1;u++)
   s+=(im.getRGB(u,v)>>shift&255)*(1-abs(u-x))*(1-abs(v-y));
  return s;
 }
 static String[] labels={"face","eyes","ears","band"};
 static class Frame{
  float[] error=new float[3*N];
  byte[] mask=new byte[N];
  double oldBand,newBand;
  int common;
  Frame(Canvas c,BufferedImage view,BufferedImage old){

   for(int y=0;y<462;y++)for(int x=0;x<520;x++){
    int p=y*520+x;
    if(c.a[p]<.01)continue;
    mask[p]=1;
    if(c.eyes[p]>=.1&&c.eyes[p]>c.ears[p])mask[p]|=2;
    else if(c.ears[p]>=.1)mask[p]|=4;
    if(x>=145&&x<375&&y>=181&&y<211&&c.a[p]>=250./255)mask[p]|=8;
    for(int j=0;j<3;j++){
     double v=sample(view,496.25+1.08*(x-259.5)-.5,400.5+1.08*(y-230.5)-.5,j);
     error[3*p+j]=(float)(c.rgb[3*p+j]+255*(1-c.a[p])-v);
     if((mask[p]&8)!=0&&(old.getRGB(x,y)>>>24)>=250){
      oldBand+=abs((old.getRGB(x,y)>>(16-8*j)&255)-v);
      newBand+=abs(error[3*p+j]);
      if(j==0)common++;
     }
    }
   }
  }
  void log(PrintWriter out,String name,int f,Frame prev){
   out.print(name+","+f);
   for(int bit=1;bit<=8;bit*=2){
    double sum=0;int count=0;
    for(int p=0;p<N;p++){
     if((mask[p]&bit)==0||prev!=null&&(prev.mask[p]&bit)==0)continue;
     for(int j=p*3;j<p*3+3;j++)sum+=abs(error[j]-(prev==null?0:prev.error[j]));
     count++;
    }
    if(count==0)throw new IllegalStateException(name+f+" mask "+bit);
    out.printf(",%d,%.5f",count,sum/(count*3));
   }
   if(prev==null)out.printf(",%d,%.5f,%.5f",common,oldBand/(3*common),newBand/(3*common));
   out.println();
  }
 }
 static boolean skin(double r,double g,double b){
  return .2126*r+.7152*g+.0722*b>180&&r-b>8;
 }
 static boolean skin(int c){return skin(c>>16&255,c>>8&255,c&255);}
 static void gap(Canvas hair,Path source)throws Exception{
  var crop=new BufferedImage(560,500,BufferedImage.TYPE_INT_RGB);
  var g=crop.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.drawImage(hair.rgba(),0,0,560,500,120,60,400,310,null);g.dispose();
  var lines=Files.readAllLines(source.resolve("viewer-gap.csv"));
  try(var out=new PrintWriter("gap.csv")){
   out.println("scale,x,y,original,render,nearest,viewerBilinear");
   for(int i=0;i<3;i++){
    var view=ImageIO.read(source.resolve("zoom"+(i+1)+".jpg").toFile());
    for(int n=1;n<=98;n++){
     var row=lines.get(98*i+n).split(",");
     double k=Double.parseDouble(row[0]);
     int x=n(row[3]),y=n(row[4]);
     double u=Double.parseDouble(row[1])+k*(x-250),v=Double.parseDouble(row[2])+k*(y-349);
     int near=view.getRGB((int)round(u),(int)round(v));
     if((near&0xffffff)!=(n(row[7])<<16|n(row[8])<<8|n(row[9])))throw new Error("record");
     boolean measured=skin(sample(view,u,v,0),sample(view,u,v,1),sample(view,u,v,2));
     out.println(k+","+x+","+y+","+row[11]+","+skin(crop.getRGB(x-46,y-94))+","+skin(near)+","+measured);
    }
   }
  }
 }
 public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.ROOT);
  Path src=Path.of(args[0]);
  atlas=ImageIO.read(src.resolve("atlas.png").toFile());
  Files.createDirectories(Path.of("renders"));
  try(var ears=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("ears.bin"))));
      var data=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("motion.bin"))));
      var frames=new PrintWriter("frames.csv");var steps=new PrintWriter("intervals.csv")){
   bin=data;
   var parts=new ArrayList<Part>();
   for(String r:Files.readAllLines(src.resolve("mesh.csv")))if(!r.startsWith("layer,"))parts.add(new Part(r));
   if(!parts.get(0).id.equals("FrontLocks")||!parts.get(1).id.equals("FringeCast"))throw new Error();
   for(var w:new PrintWriter[]{frames,steps}){
    w.print(w==frames?"motion,frame":"motion,endFrame");
    for(String label:labels)w.print(","+label+"Pixels,"+label+"MAE");
    if(w==frames)w.print(",commonBandPixels,previousBilinearMAE,currentBilinearMAE");
    w.println();
   }
   Frame prev=null;
   for(String line:Files.readAllLines(src.resolve("controls.csv")).subList(1,161)){
    String[] row=line.split(","),id=row[0].split("-");
    int f=n(id[1]);
    if(Double.parseDouble(row[8])!=0)throw new Error("expected bare pose");
    for(var p:parts)p.read(f==0);
    if(id[0].equals("turn")&&f==72){
     Canvas hair=new Canvas();
     for(var p:parts)p.paint(hair);
     ImageIO.write(hair.rgba(),"png",new File("corner72.png"));
     gap(hair,src);
    }
    Canvas c=new Canvas();
    for(int i=2;i<parts.size();i++){
     Part p=parts.get(i);
     if(p.id.contains("Ear")){
      p.op=ears.readFloat();
      for(float v:p.pos)if(ears.readFloat()!=v)throw new Error("ear vertex mismatch");
     }
     p.paint(c);
    }
    ImageIO.write(c.rgba(),"png",new File("renders/"+row[0]+".png"));
    var now=new Frame(c,ImageIO.read(src.resolve(id[0]+f+".jpg").toFile()),
     ImageIO.read(src.resolve("refs/"+row[0]+".png").toFile()));
    now.log(frames,id[0],f,null);
    if(f!=0)now.log(steps,id[0],f,prev);
    prev=now;
   }
   if(data.read()!=-1||ears.read()!=-1)throw new Error("unexpected data");
  }
 }
}
