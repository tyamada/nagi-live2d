import java.io.*;
import java.nio.file.*;
import java.awt.image.*;
import javax.imageio.*;
import java.util.*;
import static java.lang.Math.*;
class Audit extends GridReview{
 static PrintWriter coverage;
 static void trace(int f,double u0,double v0,double dx0){
  double k=K,x0=496.25+dx0,y0=400.5;int first=2;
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
     double fraction=(1-abs(x-u0))*(1-abs(y-v0));
     if(abs(x-u0)>=1||abs(y-v0)>=1)continue;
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
     coverage.printf("%d,%.2f,%d,%d,%.5f,%s,%d,%.5f,%.5f,%.5f%n",f,dx0,x,y,fraction,m.id,i/3,u,v,w*A*fraction);
     out[3*p]+=w*r*m.red;out[3*p+1]+=w*g*m.green;out[3*p+2]+=w*h*m.blue;
    }
   }
  }
 }
 static double X=496.25,Y=400.5,Z=K;
 static PrintWriter fit,report,mouth,peak;
 static void calibrate(BufferedImage v){
  // Fit on neutral only. Minimise green MAE on the face, excluding both ear edges.
  for(double step:new double[]{.2,.05,.01}){
   for(int j:new int[]{1,0,2,1,0}){
    double best=1e30,winner=0;
    for(int i=-4;i<=4;i++){
     double d=i*step/(j==2?80:1);
     double x=X+(j==0?d:0),y=Y+(j==1?d:0),z=Z+(j==2?d:0);
     var a=raster(z,x,y,2);double sum=0;
     for(int r=300;r<470;r++)for(int c=415;c<576;c++)
      sum+=abs(a[3*(r*W+c)+1]-(v.getRGB(c,r)>>8&255));
     if(sum<best){best=sum;winner=d;}
    }
    if(j==0)X+=winner;if(j==1)Y+=winner;if(j==2)Z+=winner;
    fit.printf("%.6f,%.6f,%.7f,%.5f%n",X,Y,Z,best/(170*161));
   }
  }
  System.out.println(X+" "+Y+" "+Z);
 }
 static class State{
  float[] original,aligned,off,aa;Tagged t; BufferedImage im;
  State(Tagged tag,BufferedImage v,String layer){
   im=v;t=tag;original=raster(K,496.25,400.5,2);
   aligned=raster(Z,X,Y,2);
   var m=parts.stream().filter(p->p.id.equals(layer)).findFirst().orElseThrow();
   float op=m.op;m.op=0;off=raster(K,496.25,400.5,2);m.op=op;
   aa=new float[original.length];
   for(double dx:new double[]{-.25,.25})for(double dy:new double[]{-.25,.25}){
    var a=raster(Z,X+dx,Y+dy,2);
    for(int i=0;i<a.length;i++)aa[i]+=.25f*a[i];
   }
  }
  double get(int p,int j,int mode){
   double x=sx(p%520),y=sy(p/520);
   if(mode==4)return sample(im,x,y,j);
   return interp(switch(mode){case 0->original;case 1->aligned;case 2->aa;default->off;},x,y,j);
  }
 }
 static void log(int f,String layer,State a,State b){
  int count=0,swap=0,at=0;double[] s=new double[6];double worst=-1;
  boolean ear=layer.contains("Ear");
  for(int p=0;p<N;p++){
   if(!parts.get(a.t.top[p]).id.equals(layer))continue;
   if((ear?a.t.ears:a.t.eyes)[p]<.1||b!=null&&(ear?b.t.ears:b.t.eyes)[p]<.1)continue;
   if(b!=null&&a.t.top[p]!=b.t.top[p])swap++;
   count++;double local=0;
   for(int j=0;j<3;j++){
    double view=a.get(p,j,4)-(b==null?0:b.get(p,j,4));
    s[5]+=abs(view);
    for(int mode=0;mode<4;mode++){
     double val=a.get(p,j,mode)-(b==null?0:b.get(p,j,mode));
     s[mode]+=abs(val-view);
     if(mode==0){local+=abs(val-view);s[4]+=abs(val);}
    }
   }
   if(local>worst){worst=local;at=p;}
  }
  report.printf("%s,%d,%s,%d,%d",layer,f,b==null?"pose":"step",count,swap);
  for(double v:s)report.printf(",%.5f",v/(3*count));
  report.printf(",%d,%d,%.5f",at%520,at/520,worst/3);
  for(int mode=1;mode<=3;mode++){
   double sum=0;
   for(int j=0;j<3;j++)sum+=abs(a.get(at,j,mode)-a.get(at,j,4)-(b==null?0:b.get(at,j,mode)-b.get(at,j,4)));
   report.printf(",%.5f",sum/3);
  }
  report.println();
  for(State st:new State[]{a,b})if(st!=null){
   peak.printf("%d,%s,%s,%d,%d",f,b==null?"pose":"step",st==a?"end":"start",at%520,at/520);
   for(int m:new int[]{4,0,1,3})for(int j=0;j<3;j++)peak.printf(",%.2f",st.get(at,j,m));
   peak.println();
  }
 }
 static float[] prev,prevBare;
 static BufferedImage prevJ;
 static PrintWriter extra,phase;
 static BufferedImage jpeg(float[] a)throws Exception{
  var im=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
  for(int p=0;p<W*H;p++){
   int c=0;for(int j=0;j<3;j++)c=c*256+min(255,round(a[p*3+j]));
   im.setRGB(p%W,p/W,c);
  }
  var writer=ImageIO.getImageWritersByFormatName("jpeg").next();
  var bytes=new ByteArrayOutputStream();
  try(var stream=ImageIO.createImageOutputStream(bytes)){
   writer.setOutput(stream);
   var param=writer.getDefaultWriteParam();
   param.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);param.setCompressionQuality(.8f);
   writer.write(null,new IIOImage(im,null,null),param);
  }finally{writer.dispose();}
  return ImageIO.read(new ByteArrayInputStream(bytes.toByteArray()));
 }
 static void edgeProbe(int f,BufferedImage im){
  int px=f==94?157:f==76?335:333,py=f==94?203:f==76?195:198;
  double u=sx(px),v=sy(py);
  for(double dx:new double[]{-.5,-.25,0,.25,.5}){
   trace(f,u,v,dx);
   float[] a=raster(K,496.25+dx,400.5,2);
   for(int i=-2;i<=2;i++){
    double err=0,b=0,c=0;
    for(int j=0;j<3;j++){
     double m=interp(a,u+i,v,j),n=sample(im,u+i,v,j);err+=abs(m-n);b+=m;c+=n;
    }
    phase.printf("%d,%.2f,%.3f,%.3f,%d,%.3f,%.3f,%.3f%n",f,dx,u,v,i,b/3,c/3,err/3);
   }
  }
 }
static BufferedImage last;
 static Map<String,float[]> fixed=new HashMap<>();
 static void testMouth(int f,Tagged t,BufferedImage im,String[] row)throws Exception{
  float[] a=raster(K,496.25,400.5,2);int changed=0;StringJoiner active=new StringJoiner("|");
  for(int l=2;l<parts.size();l++){
   var p=parts.get(l);float[] values=Arrays.copyOf(p.pos,p.pos.length+4);
   int i=p.pos.length;values[i]=p.op;values[i+1]=p.red;values[i+2]=p.green;values[i+3]=p.blue;
   if(f==0)fixed.put(p.id,values);
   else if(!Arrays.equals(fixed.get(p.id),values)){
    if(p.id.contains("Ear"))changed++;
    if(p.op>0)active.add(p.id);
   }
  }
  var skin=parts.stream().filter(p->p.id.equals("AltEyeSkin")).findFirst().orElseThrow();
  float opacity=skin.op;skin.op=0;var bare=raster(K,496.25,400.5,2);skin.op=opacity;
  var jpg=jpeg(a);
  if(f>0){
   double deltaBare=0,deltaJPEG=0,forehead=0,viewerForehead=0;int countForehead=0;

   double own=0,view=0,res=0,atBrow=0,total=0,far=0;int n=0,affected=0,shared=0;
   boolean[] block=new boolean[W*H];
   for(int q=0;q<W*H;q++)for(int j=0;j<3;j++)if(abs(a[3*q+j]-prev[3*q+j])>.00001)
    block[(q/W/16)*W+(q%W/16)]=true;
   for(int p=0;p<N;p++){
    if(t.a[p]<.01)continue;
    int x=p%520,y=p/520;double u=sx(x),v=sy(y);
    boolean ear=t.ears[p]>=.1;
    if(ear)n++;
    double dv=0;
    for(int j=0;j<3;j++){
     double c=interp(a,u,v,j)-interp(prev,u,v,j),d=sample(im,u,v,j)-sample(last,u,v,j);
     if(ear){
      deltaBare+=abs(interp(bare,u,v,j)-interp(prevBare,u,v,j));
      deltaJPEG+=abs(sample(jpg,u,v,j)-sample(prevJ,u,v,j));
     }
     if(y<135){forehead+=abs(c);viewerForehead+=abs(d);countForehead++;}
     total+=abs(c);
     if(y>=150&&y<=176)atBrow+=abs(c);
     if(ear){own+=abs(c);view+=abs(d);res+=abs(c-d);dv+=abs(d);}
    }
    if(ear&&dv>.00001){
     affected++;boolean adjacent=false;
     for(int i=(int)u;i<=u+1;i++)for(int j=(int)v;j<=v+1;j++)adjacent|=block[j/16*W+i/16];
     if(adjacent)shared++;else far+=dv;
    }
   }
   extra.printf("%d,%.6f,%.6f,%.6f,%.6f,%.6f,%.6f,%.6f%n",f,opacity,own/(3*n),deltaBare/(3*n),deltaJPEG/(3*n),view/(3*n),forehead/countForehead,viewerForehead/countForehead);
   mouth.printf("%d,%s,%s,%d,%.6f,%.6f,%.6f,%d,%d,%.6f,%.6f,%s%n",f,row[2],row[4],changed,own/(3*n),view/(3*n),res/(3*n),affected,shared,far/(3*n),atBrow/max(total,1e-8),active);
  }
  prev=a;last=im;prevJ=jpg;prevBare=bare;
 }
 public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.ROOT);Path src=Path.of(args[0]);
  atlas=ImageIO.read(src.resolve("atlas.png").toFile());
  coverage=new PrintWriter("coverage.csv");coverage.println("frame,dx,x,y,sampleWeight,layer,triangle,u,v,contribution");
  extra=new PrintWriter("controls.csv");phase=new PrintWriter("phase.csv");
  extra.println("end,altSkinOpacity,earOriginal,omitAltEyeSkin,simulateJPEG,viewerEar,foreheadOriginal,foreheadViewer");
  phase.println("frame,shift,screenX,screenY,offset,customRGBmean,viewerRGBmean,MAE");
  fit=new PrintWriter("fit.csv");report=new PrintWriter("residual.csv");peak=new PrintWriter("peaks.csv");mouth=new PrintWriter("mouth.csv");
  fit.println("x,y,k,greenMAE");
  report.println("layer,end,type,n,switches,v3,fit,fitAA,omit,customMagnitude,viewerMagnitude,x,y,max,fitAtMax,fitAAAtMax,omitAtMax");
  peak.println("end,type,sample,x,y,viewR,viewG,viewB,v3R,v3G,v3B,fitR,fitG,fitB,omitR,omitG,omitB");
  mouth.println("end,eyeOpen,brow,earLayersChanged,customEar,viewerEar,error,affected,inActiveBlocks,outsideMAE,browFraction,activeChangedSinceRest");
  try(var ears=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("ears.bin"))));
      var data=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("motion.bin"))))){
   bin=data;
   for(String r:Files.readAllLines(src.resolve("mesh.csv")))if(!r.startsWith("layer,"))parts.add(new Part(r));
   State before=null;
   for(String line:Files.readAllLines(src.resolve("controls.csv")).subList(1,161)){
    var row=line.split(",");var id=row[0].split("-");int f=n(id[1]);boolean turn=id[0].equals("turn");
    Tagged t=new Tagged();
    for(int i=0;i<parts.size();i++){
     var p=parts.get(i);p.read(f==0);
     if(p.id.contains("Ear")){
      p.op=ears.readFloat();for(float x:p.pos)if(ears.readFloat()!=x)throw new Error();
     }
     if(i>=2)p.paint(t);
    }
    if(turn&&f!=0&&(f<73||f>78&&f<92||f>96))continue;
    var im=ImageIO.read(src.resolve(id[0]+f+".jpg").toFile());
    if(!turn){testMouth(f,t,im,row);continue;}
    if(f==0){calibrate(im);continue;}
    String layer=f>=92?"R_EarLine":"L_IrisRim";
    if(f==94||f==76||f==77)edgeProbe(f,im);
    State a=new State(t,im,layer);log(f,layer,a,null);
    if(f!=73&&f!=92)log(f,layer,a,before);
    before=a;
   }
  }
  coverage.close();extra.close();phase.close();fit.close();report.close();peak.close();mouth.close();
 }
}
