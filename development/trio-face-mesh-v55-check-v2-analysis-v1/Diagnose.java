import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Diagnose extends Review{
 static ArrayList<Part> parts=new ArrayList<>();
 static final int W=520;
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
 static float[] raster(double k,double x0,double y0,boolean linear){
  float[] out=new float[3*N],alpha=new float[N];int[] seen=new int[N];
  for(int L=2;L<parts.size();L++){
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
     if(seen[p]==L||alpha[p]>=1)continue;
     double s=((x+.5-X)*ey-(y+.5-Y)*ex)/det,t=((y+.5-Y)*dx-(x+.5-X)*dy)/det;
     if(s<0||t<0||s+t>1)continue;
     double u=scale*(uv[a]+s*(uv[b]-uv[a])+t*(uv[c]-uv[a])-m.x)-.5;
     double v=scale*(uv[a+1]+s*(uv[b+1]-uv[a+1])+t*(uv[c+1]-uv[a+1])-m.y)-.5;
     int U=(int)floor(u+(linear?0:.5)),V=(int)floor(v+(linear?0:.5));
     double r=0,g=0,h=0,A=0;
     for(int j=V;j<=V+(linear?1:0);j++)for(int l=U;l<=U+(linear?1:0);l++){
      if(j<0||l<0||j>=scale*m.h||l>=scale*m.w)continue;
      int col=atlas.getRGB(m.tx+l,m.ty+j);
      double w=(col>>>24)/255.*(linear?(1-abs(l-u))*(1-abs(j-v)):1);
      r+=w*(col>>16&255);g+=w*(col>>8&255);h+=w*(col&255);A+=w;
     }
     if(A==0)continue;
     seen[p]=L;double w=(1-alpha[p])*m.op;alpha[p]+=w*A;
     out[3*p]+=w*r*m.red;out[3*p+1]+=w*g*m.green;out[3*p+2]+=w*h*m.blue;
    }
   }
  }
  for(int i=0;i<3*N;i++)out[i]+=255*(1-alpha[i/3]);
  return out;
 }
 static double interp(float[] a,double x,double y,int j){
  int X=(int)x,Y=(int)y;double v=0;
  for(int r=Y;r<=Y+1;r++)for(int c=X;c<=X+1;c++)v+=a[3*(W*r+c)+j]*(1-abs(x-c))*(1-abs(y-r));
  return v;
 }
 static double cx=496.25,cy=400.5,k=K;
 static void fit(BufferedImage im){
  // Use F0 only. Compare integer display pixels against the linear texture trial.
  float[] a=raster(1,260,231,true);
  double best=1e10;
  for(int i=-10;i<=10;i++)for(int j=-10;j<=10;j++)for(int q=-6;q<=6;q++){
   double u=496.25+i*.1,v=400.5+j*.1,z=K+q*.001,sum=0;
   for(int y=220;y<483;y+=2)for(int x=380;x<610;x+=2){
    sum+=abs(interp(a,259.5+(x+.5-u)/z,230.5+(y+.5-v)/z,1)-(im.getRGB(x,y)>>8&255));
   }
   if(sum<best){best=sum;cx=u;cy=v;k=z;}
  }
  System.out.println(cx+" "+cy+" "+k);
 }
 static class Shot{
  Tagged t=new Tagged();Frame f;
  float[][] diff=new float[6][];
  float[] view=new float[3*N],ref=new float[3*N];
  Shot(BufferedImage im){
   for(int l=2;l<parts.size();l++)parts.get(l).paint(t);
   f=new Frame(t,im,t.rgba());
   diff[0]=f.error;
   for(int p=0;p<N;p++)if((f.mask[p]&6)!=0)for(int j=0;j<3;j++){
    int i=3*p+j;ref[i]=t.rgb[i]+255*(1-t.a[p]);view[i]=ref[i]-f.error[i];
   }
   for(int mode=1;mode<=5;mode++){
    float[] a=switch(mode){
     case 1->raster(1,260,231,true);
     case 2->raster(K,496.25-236,400.5-169,true);
     case 3->raster(k,cx-236,cy-169,false);
     case 5->raster(K,496.25-236,400.5-169,false);
     default->raster(k,cx-236,cy-169,true);
    };
    diff[mode]=new float[3*N];
    for(int p=0;p<N;p++)if((f.mask[p]&6)!=0)for(int j=0;j<3;j++){
     int i=3*p+j;
     diff[mode][i]=(float)((mode==1?a[i]:interp(a,sx(p%W)-236,sy(p/W)-169,j))-view[i]);
    }
   }
  }
 }
 static class Stat{
  double[] sum=new double[6];int count;double own,screen;
  void inc(Shot a,Shot b,int p){
   count++;
   for(int i=3*p;i<3*p+3;i++){
    for(int m=0;m<6;m++)sum[m]+=abs(a.diff[m][i]-(b==null?0:b.diff[m][i]));
    if(b!=null){own+=abs(a.ref[i]-b.ref[i]);screen+=abs(a.view[i]-b.view[i]);}
   }
  }
 }
 static void log(PrintWriter w,Shot a,Shot b,int frame,int bit){
  var map=new TreeMap<String,Stat>();
  for(int p=0;p<N;p++){
   if((a.f.mask[p]&bit)==0||b!=null&&(b.f.mask[p]&bit)==0)continue;
   int index=a.t.top[p];String id=parts.get(index).id;
   double edge=0;
   for(int q:new int[]{p-1,p+1,p-W,p+W})for(int j=0;j<3;j++){
    edge=max(edge,abs(a.t.rgb[3*p+j]-a.t.rgb[3*q+j]+255*(a.t.a[q]-a.t.a[p])));
    if(b!=null)edge=max(edge,abs(b.t.rgb[3*p+j]-b.t.rgb[3*q+j]+255*(b.t.a[q]-b.t.a[p])));
   }
   for(String key:new String[]{"all",id,edge>=50?"edge":"flat",id.startsWith("R_")||id.contains("_R_")||id.equals("LashContact")?"charR":"charL"})
    map.computeIfAbsent(key,x->new Stat()).inc(a,b,p);
  }
  for(var e:map.entrySet()){
   Stat s=e.getValue();double n=3.*s.count;
   w.printf("%d,%s,%s,%s,%d",frame,b==null?"pose":"step",bit==2?"eyes":"ears",e.getKey(),s.count);
   for(double d:s.sum)w.printf(",%.5f",d/n);
   if(b==null)w.println(",,");else w.printf(",%.5f,%.5f%n",s.own/n,s.screen/n);
  }
 }
 public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.ROOT);Path src=Path.of(args[0]);
  atlas=ImageIO.read(src.resolve("atlas.png").toFile());
  try(var ears=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("ears.bin"))));
      var data=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("motion.bin"))));
      var w=new PrintWriter("tests.csv");var moves=new PrintWriter("layers.csv")){
   w.println("end,type,area,group,pixels,v2,linearUV,screenGrid,fitNearest,fitLinear,gridNearest,customChange,viewerChange");
   moves.println("frame,layer,opacity,dx,dy,maxStep");
   bin=data;
   for(String r:Files.readAllLines(src.resolve("mesh.csv")))if(!r.startsWith("layer,"))parts.add(new Part(r));
   Shot prev=null;
   for(int f=0;f<97;f++){
    for(Part p:parts){
     p.read(f==0);
     if(p.id.contains("Ear")){
      p.op=ears.readFloat();
      for(float x:p.pos)if(ears.readFloat()!=x)throw new Error();
     }
     if(f!=0&&p.id.matches(".*(Ear|Lash|Lid|Pupil|Iris|Sclera).*")){
      double dx=0,dy=0,m=0;
      for(int i=0;i<p.pos.length;i+=2){
       double x=p.pos[i]-p.last[i],y=p.pos[i+1]-p.last[i+1];
       dx+=x;dy+=y;m=max(m,hypot(x,y));
      }
      moves.printf("%d,%s,%.5f,%.4f,%.4f,%.4f%n",f,p.id,p.op,dx*2/p.pos.length,dy*2/p.pos.length,m);
     }
    }
    var im=ImageIO.read(src.resolve("turn"+f+".jpg").toFile());
    if(f==0)fit(im);
    Shot now=new Shot(im);
    for(int bit:new int[]{2,4}){
     log(w,now,null,f,bit);
     if(prev!=null)log(w,now,prev,f,bit);
    }
    prev=now;
   }
  }
 }
}
