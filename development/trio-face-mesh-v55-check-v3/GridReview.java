import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.*;
import static java.lang.Math.*;
class GridReview extends Review{
 static ArrayList<Part> parts=new ArrayList<>();
 static final int W=788,H=790;
 static final double K=1.08;
 static double sx(int x){return 496.25+K*(x-259.5)-.5;}
 static double sy(int y){return 400.5+K*(y-230.5)-.5;}
 static class Tagged extends Canvas{
  float[] weight=new float[N];
  int[] top=new int[N];
  void add(int p,int c,double op,boolean eye,boolean ear){
   double w=(1-a[p])*op;
   if((eye||ear)&&w>weight[p]){weight[p]=(float)w;top[p]=layer+1;}
   super.add(p,c,op,eye,ear);
  }
 }
 // Texture test. Interpolate premultiplied texels, keep source pose and order.
 static float[] raster(double k,double x0,double y0,int first){
  float[] out=new float[3*W*H],alpha=new float[W*H];int[] seen=new int[W*H];
  for(int L=first;L<parts.size();L++){
   Part m=parts.get(L);if(m.op<=0)continue;
   float[] z=m.pos,uv=m.uv;
   int scale=m.id.equals("LashContact")?5:m.id.equals("R_EarDetail")?4:1;
   for(int i=0;i<m.tri.length;i+=3){
    int a=m.tri[i]*2,b=m.tri[i+1]*2,c=m.tri[i+2]*2;
    double X=x0+k*(z[a]-260),Y=y0+k*(z[a+1]-231);
    double dx=k*(z[b]-z[a]),dy=k*(z[b+1]-z[a+1]),ex=k*(z[c]-z[a]),ey=k*(z[c+1]-z[a+1]),det=dx*ey-dy*ex;
    for(int y=(int)floor(Y+min(0,min(dy,ey)));y<Y+max(0,max(dy,ey));y++)
    for(int x=(int)floor(X+min(0,min(dx,ex)));x<X+max(0,max(dx,ex));x++){
     int p=y*W+x;
     if(x<0||y<0||x>=W||y>=H||seen[p]==L+1||alpha[p]>=1)continue;
     double s=((x+.5-X)*ey-(y+.5-Y)*ex)/det,t=((y+.5-Y)*dx-(x+.5-X)*dy)/det;
     if(s<0||t<0||s+t>1)continue;
     double u=scale*(uv[a]+s*(uv[b]-uv[a])+t*(uv[c]-uv[a])-m.x)-.5;
     double v=scale*(uv[a+1]+s*(uv[b+1]-uv[a+1])+t*(uv[c+1]-uv[a+1])-m.y)-.5;
     int U=(int)floor(u),V=(int)floor(v);
     double r=0,g=0,h=0,A=0;
     for(int j=V;j<=V+1;j++)for(int l=U;l<=U+1;l++){
      if(j<0||l<0||j>=scale*m.h||l>=scale*m.w)continue;
      int col=atlas.getRGB(m.tx+l,m.ty+j);
      double w=(col>>>24)/255.*(1-abs(l-u))*(1-abs(j-v));
      r+=w*(col>>16&255);g+=w*(col>>8&255);h+=w*(col&255);A+=w;
     }
     if(A==0)continue;
     seen[p]=L+1;double w=(1-alpha[p])*m.op;alpha[p]+=w*A;
     out[3*p]+=w*r*m.red;out[3*p+1]+=w*g*m.green;out[3*p+2]+=w*h*m.blue;
    }
   }
  }
  for(int i=0;i<3*W*H;i++)out[i]+=255*(1-alpha[i/3]);
  return out;
 }
 static double interp(float[] a,double x,double y,int j){
  int X=(int)x,Y=(int)y;double v=0;
  for(int r=Y;r<=Y+1;r++)for(int c=X;c<=X+1;c++)v+=a[3*(W*r+c)+j]*(1-abs(x-c))*(1-abs(y-r));
  return v;
 }
 static void save(float[] a,String name)throws Exception{
  BufferedImage im=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
  for(int p=0;p<W*H;p++){
   int c=0;
   for(int j=0;j<3;j++)c=(c<<8)|max(0,min(255,round(a[3*p+j])));
   im.setRGB(p%W,p/W,c);
  }
  ImageIO.write(im,"png",new File(name+".png"));
 }
 static void corner(Path src)throws Exception{
  var rows=Files.readAllLines(src.resolve("viewer-gap.csv"));
  try(var w=new PrintWriter("gap.csv")){
   w.println("scale,x,y,original,viewer,custom,viewerY,customY");
   for(int i=0;i<3;i++){
    var b=ImageIO.read(src.resolve("zoom"+(i+1)+".jpg").toFile());
    var r=rows.get(98*i+1).split(",");
    double s=Double.parseDouble(r[0]),u=Double.parseDouble(r[1]),v=Double.parseDouble(r[2]);
    // Reference crop (120,60) displayed at 2x with offset (46,94).
    double k=2*s;
    float[] a=raster(k,u+.5+37.75*k,v+.5+43.25*k,0);
    save(a,"zoom"+(i+1));
    for(int j=1;j<=98;j++){
     var q=rows.get(98*i+j).split(",");
     int x=n(q[3]),y=n(q[4]);
     double X=u+s*(x-250),Y=v+s*(y-349);
     double R=sample(b,X,Y,0),G=sample(b,X,Y,1),B=sample(b,X,Y,2);
     double cr=interp(a,X,Y,0),cg=interp(a,X,Y,1),cb=interp(a,X,Y,2);
     w.printf("%.3f,%d,%d,%s,%s,%s,%.4f,%.4f%n",s,x,y,q[11],skin(R,G,B),skin(cr,cg,cb),
       .2126*R+.7152*G+.0722*B,.2126*cr+.7152*cg+.0722*cb);
    }
   }
  }
 }
 static class Shot{
  Frame base;
  float[] err=new float[3*N];
  Tagged t;
  Shot(Tagged c,BufferedImage im,String id)throws Exception{
   if(im.getWidth()!=W||im.getHeight()!=H)throw new Error(id);
   t=c;base=new Frame(c,im,c.rgba());
   var a=raster(K,496.25,400.5,2);
   save(a,"renders/"+id);
   for(int p=0;p<N;p++)if(base.mask[p]!=0){
    double u=sx(p%520),v=sy(p/520);
    for(int j=0;j<3;j++)err[p*3+j]=(float)(interp(a,u,v,j)-sample(im,u,v,j));
   }
  }
 }
 static void log(PrintWriter out,String motion,int f,Shot a,Shot b){
  for(String key:new String[]{"face","eyes","ears","R_IrisRim","L_IrisRim","R_EarLine","L_EarLine"}){
   int bit=key.equals("face")?1:key.equals("eyes")||key.contains("Iris")?2:4;
   int count=0;double old=0,now=0,peak=-1;int where=0;
   for(int p=0;p<N;p++){
    if((a.base.mask[p]&bit)==0||b!=null&&(b.base.mask[p]&bit)==0)continue;
    if(key.contains("_")&&!parts.get(a.t.top[p]).id.equals(key))continue;
    double local=0;
    for(int j=3*p;j<3*p+3;j++){
     old+=abs(a.base.error[j]-(b==null?0:b.base.error[j]));
     local+=abs(a.err[j]-(b==null?0:b.err[j]));
    }
    now+=local;count++;
    if(local>peak){peak=local;where=p;}
   }
   if(count>0)out.printf("%s,%d,%s,%d,%.5f,%.5f,%.4f,%d,%d%n",motion,f,key,count,old/(3*count),now/(3*count),peak/3,where%520,where/520);
  }
 }
 public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.ROOT);
  Path src=Path.of(args[0]);
  Files.createDirectories(Path.of("renders"));
  atlas=ImageIO.read(src.resolve("atlas.png").toFile());
  try(var ears=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("ears.bin"))));
      var data=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("motion.bin"))));
      var frames=new PrintWriter("frames.csv");var steps=new PrintWriter("intervals.csv")){
   bin=data;
   for(String r:Files.readAllLines(src.resolve("mesh.csv")))if(!r.startsWith("layer,"))parts.add(new Part(r));
   for(var w:new PrintWriter[]{frames,steps})w.println("motion,endFrame,region,pixels,v2,v3,peak,x,y");
   Shot prev=null;
   for(String line:Files.readAllLines(src.resolve("controls.csv")).subList(1,161)){
    String[] row=line.split(","),id=row[0].split("-");
    int f=n(id[1]);
    if(Double.parseDouble(row[8])!=0)throw new Error(row[0]);
    for(var p:parts)p.read(f==0);
    if(row[0].equals("turn-072"))corner(src);
    Tagged c=new Tagged();
    for(int i=2;i<parts.size();i++){
     Part p=parts.get(i);
     if(p.id.contains("Ear")){
      p.op=ears.readFloat();
      for(float v:p.pos)if(ears.readFloat()!=v)throw new Error("ear vertex mismatch");
     }
     p.paint(c);
    }
    var now=new Shot(c,ImageIO.read(src.resolve(id[0]+f+".jpg").toFile()),row[0]);
    log(frames,id[0],f,now,null);
    if(f!=0)log(steps,id[0],f,now,prev);
    prev=now;
   }
   if(data.read()!=-1||ears.read()!=-1)throw new Error();
  }
 }
}
