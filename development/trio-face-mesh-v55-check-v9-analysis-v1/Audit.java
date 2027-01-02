import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Audit extends Review{
 static int mode;
 static String[] trace;
 static PrintWriter detail,stats;
 static String pose;
 static double snap(double a){return rint(a*256)/256;}

 static ArrayList<Part> parts=new ArrayList<>();
 static final int W=500,H=500;
 static double K=1.625,X=250.5,Y=330.5;
 static double sx(int x){return X+K*(x-259.5)-.5;}
 static double sy(int y){return Y+K*(y-230.5)-.5;}
 static class Tagged extends Canvas{
  float[] weight=new float[N];
  float[] alt=new float[N],brow=new float[N];int[] top=new int[N];
  void add(int p,int c,double op,boolean eye,boolean ear){
   double w=(1-a[p])*op;
   if((eye||ear)&&w>weight[p]){weight[p]=(float)w;top[p]=layer+1;}
   String id=parts.get(layer+1).id;
   if(id.equals("AltEyeSkin"))alt[p]+=w;
   if(id.contains("Brow"))brow[p]+=w;
   super.add(p,c,op,eye,ear);
  }
 }
 // Texture test. Interpolate premultiplied texels, keep source pose and order.
 static float[] raster(double k,double x0,double y0,int first){return raster(k,x0,y0,first,true);}
 static float[] raster(double k,double x0,double y0,int first,boolean filter){
  float[] out=new float[3*W*H],alpha=new float[W*H];int[] seen=new int[W*H];
  double[] peak=new double[2];
  if(filter)for(Part m:parts)if(m.id.endsWith("_IrisRim")){
   int side=m.id.startsWith("L_")?0:1;
   float[] z=m.pos,uv=m.uv;
   for(int i=0;i<m.tri.length;i+=3){
    int a=m.tri[i]*2,b=m.tri[i+1]*2,c=m.tri[i+2]*2;
    double dx=k*(z[b]-z[a]),dy=k*(z[b+1]-z[a+1]),ex=k*(z[c]-z[a]),ey=k*(z[c+1]-z[a+1]),det=dx*ey-dy*ex;
    if(abs(det)<1e-10)continue;
    double ux=((uv[b]-uv[a])*ey-(uv[c]-uv[a])*dy)/det;
    double vx=((uv[b+1]-uv[a+1])*ey-(uv[c+1]-uv[a+1])*dy)/det;
    peak[side]=max(peak[side],(hypot(ux,vx)-1)*.75);
   }
  }
  for(int L=first;L<parts.size();L++){
   Part m=parts.get(L);if(m.op<=0)continue;
   float[] z=m.pos,uv=m.uv;
   int scale=m.id.equals("LashContact")?5:m.id.equals("R_EarDetail")?4:1;
   for(int i=0;i<m.tri.length;i+=3){
    int a=m.tri[i]*2,b=m.tri[i+1]*2,c=m.tri[i+2]*2;
    double X=x0+k*(z[a]-260),Y=y0+k*(z[a+1]-231);
    double dx=k*(z[b]-z[a]),dy=k*(z[b+1]-z[a+1]),ex=k*(z[c]-z[a]),ey=k*(z[c+1]-z[a+1]),det=dx*ey-dy*ex;
    // Measure the texture footprint in screen pixels for each triangle.
    double du=uv[b]-uv[a],dv=uv[b+1]-uv[a+1],eu=uv[c]-uv[a],ev=uv[c+1]-uv[a+1];
    double ux=(du*ey-eu*dy)/det,vx=(dv*ey-ev*dy)/det;
    double spread=filter&&m.id.contains("Iris")?min(.5,max(0,hypot(ux,vx)-1)*.75):0;
    // In mild minification, share a vertical phase between both horizontal taps.
    // Fade out before the more strongly compressed poses handled by v5.
    double width=peak[m.id.startsWith("L_")?0:1];
    double phase=spread>0?max(0,min(1,min((width-.01)/.015,(.13-width)/.035))):0;
    // Retain full vertical precision on the left rim during mild minification.
    boolean leftRim=m.id.equals("L_IrisRim");
    // Transition between the near-unit and stronger compression filters.
    double blend=leftRim?max(0,min(1,min((width-.042)/.008,(.075-width)/.025))):0;
    spread*=1+(leftRim?.25*(1-blend):.125)*phase;
    for(int y=(int)floor(Y+min(0,min(dy,ey)));y<Y+max(0,max(dy,ey));y++)
    for(int x=(int)floor(X+min(0,min(dx,ex)));x<X+max(0,max(dx,ex));x++){
     int p=y*W+x;
     if(x<0||y<0||x>=W||y>=H||seen[p]==L+1||alpha[p]>=1)continue;
     double s=((x+.5-X)*ey-(y+.5-Y)*ex)/det,t=((y+.5-Y)*dx-(x+.5-X)*dy)/det;
     if(mode==0 && ((pose.equals("mouth-015")&&x==287&&y==268&&m.id.equals("Alt009_L_Lids"))||
     (pose.equals("turn-078")&&x==381&&y==260&&m.id.equals("L_LashTail"))||
     (pose.equals("turn-086")&&x==334&&y==255&&m.id.equals("L_UpperLash")))){
      double edge=min(min(s*abs(det)/hypot(ex,ey),t*abs(det)/hypot(dx,dy)),(1-s-t)*abs(det)/hypot(dx-ex,dy-ey));
      if(edge>-.1){
       int l=pose.equals("turn-078")?a:b, r=pose.equals("turn-078")?b:c,adj=0;
       for(int h=0;h<m.tri.length;h+=3){
        int n=0;for(int j=h;j<h+3;j++)if(m.tri[j]*2==l||m.tri[j]*2==r)n++;
        if(n==2)adj++;
       }
       System.out.printf("%s,%s,%d,%d,%d,%.9f,%.7f,%d%n",pose,m.id,i/3,x,y,edge,m.op,adj);
      }
     }
     if(mode==1){
      double ax=snap(X),ay=snap(Y),bx=snap(X+dx)-ax,by=snap(Y+dy)-ay,cx=snap(X+ex)-ax,cy=snap(Y+ey)-ay;
      double D=bx*cy-cx*by,S=((x+.5-ax)*cy-(y+.5-ay)*cx)/D,T=((y+.5-ay)*bx-(x+.5-ax)*by)/D;
      if(D==0||S<0||T<0||S+T>1)continue;
     }else if(s<0||t<0||s+t>1)continue;
     double u=scale*(uv[a]+s*(uv[b]-uv[a])+t*(uv[c]-uv[a])-m.x)-.5;
     double v=scale*(uv[a+1]+s*(uv[b+1]-uv[a+1])+t*(uv[c+1]-uv[a+1])-m.y)-.5;
     double r=0,g=0,h=0,A=0;
     boolean jaw=m.id.equals("L_JawLine"),ear=m.id.equals("R_EarDetail"),iris=m.id.equals("L_IrisRim");
     boolean area=(mode==2||mode==3)&&(jaw||ear||iris)||mode==11&&jaw||mode==12&&ear;
     int taps=area?16:spread>0?2:1;
     if(!leftRim)v+=phase*(rint(v*256)/256-v);
     // Stabilize the vertical sample near texel rows. Fade to zero halfway between rows.
     if(blend>0&&phase>0){
      double rowWeight=max(0,1-3*abs(v-rint(v)));
      v+=phase*blend*rowWeight*.375*(rint(v*512)/512-v);
     }
     double original=u,vbase=v;
     for(int tap=0;tap<taps;tap++){
     u=original+(tap==0?-spread:spread);
     if(blend>0)u+=phase*blend*(rint(u*128)/128-u);
     if(area){
      double du0=((tap%4)-1.5)/4, dv0=((tap/4)-1.5)/4;
      double factor=mode==3?.75:1;
      u=original+factor*scale*(du0*ux+dv0*(eu*dx-du*ex)/det);
      v=vbase+factor*scale*(du0*vx+dv0*(ev*dx-dv*ex)/det);
     }
     int U=(int)floor(u),V=(int)floor(v);
     for(int j=V;j<=V+1;j++)for(int l=U;l<=U+1;l++){
      if(j<0||l<0||j>=scale*m.h||l>=scale*m.w)continue;
      int col=atlas.getRGB(m.tx+l,m.ty+j);
      double w=(col>>>24)/255./taps*(1-abs(l-u))*(1-abs(j-v));
      r+=w*(col>>16&255);g+=w*(col>>8&255);h+=w*(col&255);A+=w;
     }
     }
     if(A==0)continue;
     seen[p]=L+1;double w=(1-alpha[p])*m.op;alpha[p]+=w*A;
     if(trace!=null&&w*A>.001)trace[p]=(trace[p]==null?"":trace[p]+" ")+String.format("%s:%.3f@%.2f/%.2f",m.id,w*A,scale*hypot(ux,vx),scale*hypot((eu*dx-du*ex)/det,(ev*dx-dv*ex)/det));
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
 static final String[] names={"face","eye","ear","earCore","altSkin","brow","still","R_EarLine","L_IrisRim","R_IrisRim"};
 static class Pose{
  int[] mask=new int[N];
  float[] raw,smooth,err=new float[3*N],before=new float[3*N],screen=new float[3*N];
  BufferedImage im;
  Map<String,float[]> pos=new HashMap<>();
  Pose(Tagged t,BufferedImage v,String name)throws Exception{
   im=v;raw=raster(K,X,Y,2);smooth=raw;

   for(Part m:parts)if(m.id.endsWith("_IrisRim"))pos.put(m.id,m.pos.clone());
   for(int p=0;p<N;p++){
    if(t.a[p]<.01)continue;
    int x=p%520,y=p/520;
    double u=sx(x),h=sy(y);
    if(u<0||h<0||u>=W-1||h>=H-1)throw new Error(name);
    mask[p]=1;
    if(t.alt[p]>.001&&t.eyes[p]<.1)mask[p]|=16;
    else if(t.brow[p]>.001)mask[p]|=32;
    else if(t.eyes[p]>=.1&&t.eyes[p]>t.ears[p])mask[p]|=2;
    else if(t.ears[p]>=.1){
     mask[p]|=4;
     if(t.ears[p]>.99&&x>0&&y>0&&(x<178||x>341))mask[p]|=8;
    }else if(y<135&&t.a[p]>.99)mask[p]|=64;
    for(int j=7;j<10;j++)if((j==7?t.ears[p]:t.eyes[p])>=.1&&parts.get(t.top[p]).id.equals(names[j]))mask[p]|=1<<j;
    for(int j=0;j<3;j++){
     int q=3*p+j;
     double c=sample(v,u,h,j);
     screen[q]=(float)c;
     err[q]=(float)(interp(smooth,u,h,j)-c);
     before[q]=(float)(interp(raw,u,h,j)-c);
    }
   }
  }
 }
 public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.ROOT);Path src=Path.of(args[0]);
  Files.createDirectories(Path.of("renders"));Files.createDirectories(Path.of("smooth"));
  atlas=ImageIO.read(src.resolve("atlas.png").toFile());
  try(var ears=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("ears.bin"))));
      var data=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("motion.bin"))))){
   bin=data;
   for(String r:Files.readAllLines(src.resolve("mesh.csv")))if(!r.startsWith("layer,"))parts.add(new Part(r));
   System.out.println("pose,layer,triangle,x,y,signedEdgePx,opacity,adjacent");
   detail=new PrintWriter("pixels.csv");stats=new PrintWriter("tests.csv");
   detail.println("target,pose,base,snap,screenX,screenY,viewerHex,custom,snapped,layers,snappedLayers");
   stats.println("target,pose,mode,n,mean,peak,over10,focus,point,prevPoint");
   float[][] prior=new float[13][];int[] previousMask=null;
   var geom=new PrintWriter("geometry.csv");
   geom.println("pose,layer,opacity,triangles,flips,flat,minAreaRatio,maxStep,meanDx,meanDy");
   Map<String,float[]> priorPos=new HashMap<>();int lastFrame=-10;
   Map<String,int[]> target=new LinkedHashMap<>();
   for(int[] e:new int[][]{{78,340,187},{71,332,256},{86,311,184},{72,168,220},{70,334,203},{15,282,192}})
    for(int q=e[0]-1;q<=e[0]+1;q++)target.put(String.format("%s-%03d",e[0]==15?"mouth":"turn",q),e);
   K=1.621125;X=251;Y=331;
   for(String line:Files.readAllLines(src.resolve("controls.csv")).subList(1,161)){
    String[] row=line.split(","),id=row[0].split("-");
    int f=n(id[1]);
    for(var p:parts)p.read(f==0);


    Tagged tag=new Tagged();
    for(int i=2;i<parts.size();i++){
     Part p=parts.get(i);
     if(p.id.contains("Ear")){
      p.op=ears.readFloat();
      for(float v:p.pos)if(ears.readFloat()!=v)throw new Error("ear vertex mismatch");
     }
     if(target.containsKey(row[0]))p.paint(tag);
    }
    if(!target.containsKey(row[0]))continue;
    var im=ImageIO.read(new File(args[1]+"/"+id[0]+f+".bmp"));
    pose=row[0];
    for(Part m:parts)if(Set.of("L_LashTail","L_UpperLash","L_JawLine","R_EarDetail","L_IrisRim","Alt009_L_Lids").contains(m.id)){
     float[] v=m.pos,u=m.uv,old=priorPos.put(m.id,v.clone());
     int flips=0,flat=0;double least=1e30,maxStep=0,sumX=0,sumY=0;
     for(int j=0;j<m.tri.length;j+=3){
      int a=m.tri[j]*2,b=m.tri[j+1]*2,c=m.tri[j+2]*2;
      double A=(v[b]-v[a])*(v[c+1]-v[a+1])-(v[c]-v[a])*(v[b+1]-v[a+1]);
      double B=(u[b]-u[a])*(u[c+1]-u[a+1])-(u[c]-u[a])*(u[b+1]-u[a+1]);
      if(A*B<0)flips++;if(abs(A)<1e-6||abs(B)<1e-6)flat++;
      if(B!=0)least=min(least,abs(A/B));
     }
     if(f==lastFrame+1)for(int j=0;j<v.length;j+=2){
      double dx=v[j]-old[j],dy=v[j+1]-old[j+1];sumX+=dx;sumY+=dy;maxStep=max(maxStep,hypot(dx,dy));
     }
     geom.printf("%s,%s,%.6f,%d,%d,%d,%.5f,",pose,m.id,m.op,m.tri.length/3,flips,flat,least);
     if(f==lastFrame+1)geom.printf("%.5f,%.5f,%.5f%n",maxStep,2*sumX/v.length,2*sumY/v.length);else geom.println(",,");
    }
    lastFrame=f;
    mode=0;trace=new String[W*H];var now=new Pose(tag,im,row[0]);var orig=trace;
    mode=1;trace=new String[W*H];var snapped=raster(K,X,Y,2);var quant=trace;trace=null;
    int[] e=target.get(row[0]);
    for(int[] pt:new int[][]{{78,340,187},{71,332,256},{86,311,184},{72,168,220},{70,334,203},{15,282,192}}){
     if(abs(f-pt[0])>1)continue;
     double u=sx(pt[1]),v=sy(pt[2]);
     int p=pt[2]*520+pt[1];
     double d=0,ds=0;int worst=0;double peak=-1;
     for(int j=0;j<3;j++){
      d+=abs(now.before[3*p+j])/3;
      ds+=abs(interp(snapped,u,v,j)-now.screen[3*p+j])/3;
     }
     for(int x=(int)u;x<=u+1;x++)for(int y=(int)v;y<=v+1;y++){
      double z=0;for(int j=0;j<3;j++)z+=abs(sample(im,x,y,j)-now.raw[3*(y*W+x)+j]);
      z*=(1-abs(x-u))*(1-abs(y-v));
      if(z>peak){peak=z;worst=y*W+x;}
     }
     int x=worst%W,y=worst/W;int q=3*worst;
     detail.printf("%d,%s,%.4f,%.4f,%d,%d,%06x,%.0f/%.0f/%.0f,%.0f/%.0f/%.0f,%s,%s%n",pt[0],row[0],d,ds,x,y,im.getRGB(x,y)&0xffffff,now.raw[q],now.raw[q+1],now.raw[q+2],snapped[q],snapped[q+1],snapped[q+2],orig[worst],quant[worst]);
    }
    for(mode=0;mode<13;mode++){
     if(mode>=4&&mode<=7&&f!=15&&f!=86&&f!=78)continue;
     if((mode==9||mode==10)&&f!=15)continue;
     if(mode==11&&f!=69&&f!=70&&f!=71||mode==12&&f!=72)continue;
     double offset=(mode==4?-.002:mode==5?.002:0);
     double oy=(mode==6?-.002:mode==7?.002:mode==9?-.005:mode==10?.005:0);
     float[] img=mode==0?now.raw:mode==1?snapped:raster(K,X+offset,Y+oy,2,mode!=8);
     float[] err=new float[N*3];
     for(int p=0;p<N;p++)if(now.mask[p]!=0)for(int j=0;j<3;j++)
      err[3*p+j]=(float)(interp(img,sx(p%520),sy(p/520),j)-now.screen[3*p+j]);
     for(int[] pt:new int[][]{{78,340,187},{71,332,256},{86,311,184},{72,168,220},{70,334,203},{15,282,192}}){
      if(f!=pt[0])continue;
      int mask=switch(f){case 78,71->1;case 72->4;case 70->256;default->2;};
      boolean step=f==71||f==70;double sum=0,mx=0,focus=0,cur=0,last=0;int count=0,n=0;
      for(int p=0;p<N;p++)if((now.mask[p]&mask)!=0&&(!step||(previousMask[p]&mask)!=0)){
       double d=0;
       for(int j=p*3;j<p*3+3;j++)d+=abs(err[j]-(step?prior[mode][j]:0))/3;
       sum+=d;mx=max(mx,d);count++;if(d>10)n++;
       if(p==pt[2]*520+pt[1]){
        focus=d;
        for(int j=p*3;j<p*3+3;j++){cur+=abs(err[j])/3;if(step)last+=abs(prior[mode][j])/3;}
       }
      }
      stats.printf("%d,%s,%d,%d,%.5f,%.4f,%d,%.4f,%.4f,%.4f%n",f,pose,mode,count,sum/count,mx,n,focus,cur,last);
     }
     prior[mode]=err;
    }
    previousMask=now.mask;

   }detail.close();stats.close();geom.close();
  }
 }
}
