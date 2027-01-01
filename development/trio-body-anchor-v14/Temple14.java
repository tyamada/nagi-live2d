import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Temple14 {
 static final double[] yaw=new double[97];
 static final double[][] occlusion=new double[97][2];
 static final Controller.State[] control=new Controller.State[2];
 static double speed(int i){
  return i==0||i==96?0:15*(yaw[i+1]-yaw[i-1]);
 }
 static double lerp(double a,double b,double t){return a+(b-a)*t;}
 static void inspect()throws Exception{
  try(var w=new PrintWriter("samples.csv")){
   w.println("timeFrame,strand,yaw,degPerSecond,occlusion,fade,cover,dark,light,presence");
   for(int j=0;j<=96*16;j++){
    int i=min(95,j/16);double t=j/16.-i;
    double a=lerp(yaw[i],yaw[i+1],t),v=lerp(speed(i),speed(i+1),t);
    for(int k=0;k<2;k++){
     double o=lerp(occlusion[i][k],occlusion[i+1][k],t);
     var p=Controller.evaluate(k,a,v,o);
     w.println(j/16.+",T"+(k+1)+","+a+","+v+","+o+","+p.fade()+","+p.cover()+","+p.dark()+","+p.light()+","+p.presence());
    }
   }
  }
 }


 static double[][][][] edges=new double[97][2][17][4];
 static double[] hx=new double[97];
 static void init()throws Exception{
  for(String line:java.nio.file.Files.readAllLines(java.nio.file.Path.of("edges.csv"))){
   if(line.startsWith("frame"))continue;
   String[] r=line.split(",");
   double[] e=edges[Integer.parseInt(r[0])][r[1].equals("T1")?0:1][Integer.parseInt(r[2])];
   for(int i=0;i<4;i++)e[i]=Double.parseDouble(r[3+i]);
  }
  for(String line:java.nio.file.Files.readAllLines(java.nio.file.Path.of("../../ModelAudit/Mesh21/project.txt"))){
   if(!line.startsWith("turn-"))continue;
   String[] r=line.split(" ");
   hx[Integer.parseInt(r[0].substring(5))]=2*Double.parseDouble(r[13])-442;
   if(abs(2*Double.parseDouble(r[14])-226.65206315373962)>.001)throw new Error("head");
  }
 }
 static void audit(int f,int cx,PrintWriter out){
  if(round(hx[f])!=cx)throw new Error("center");
  for(int k=0;k<2;k++){
   double[][] e=edges[f][k];int sign=k==0?-1:1;
   boolean near=(k==0?1:-1)*yaw[f]>0;
   double maxW=0;
   for(double[] p:e)maxW=max(maxW,p[2]-p[0]);
   int total=0,blocked=0,added=0,fringe=0,old=0,other=0;
   // Scale the lateral allowance by the near-side art width ratio (35/49).
   double ext=near&&k==1?.5*(35.*35/49-22)*smooth((maxW-20)/14.57):0;
   for(int y=100;y<229;y++){
    double v=(y+.5-100)/129,sy=e[0][1]+v*(e[16][1]-e[0][1]);
    int j=0;while(j<15&&sy>e[j+1][1])j++;
    double u=(sy-e[j][1])/(e[j+1][1]-e[j][1]);
    double l=e[j][0]*(1-u)+e[j+1][0]*u,r=e[j][2]*(1-u)+e[j+1][2]*u;
    double arch=pow(sin(PI*v),.63);
    double c=.28*.64*sign*((l+r)/2-221)+.72*(50+17*arch);
    double w=.64*(r-l)+arch*(k==0?35:22);
    boolean front=false;int last=-1;
    for(int d=1;d<=120;d++){
     int i=(y-40)*300+cx+sign*d;
     if(v1[i]!=base[i]){old++;last=d;}
    }
    int limit=0;for(int d=130;d>0;d--)if((bits[(y-40)*300+cx+sign*d]&16383)!=0){limit=d;break;}
    for(int d=1;d<=130;d++){
     int i=(y-40)*300+cx+sign*d;
     front=d<=limit;
     double x=sign*(cx+sign*d+.5-hx[f]);
     if(abs(x-c)<=w/2){total++;if(front)blocked++;else if(v1[i]==base[i])other++;}
     if(out==null)continue;
     // At the antialiased outermost foreground pixel the original mask retained skin beneath hair.
     if(k==1&&near&&d==limit&&y>=106&&y<204&&owner[i]>=1&&owner[i]<=14
        &&(n[i]==162||n[i]==163||n[i]==146||n[i]==147)&&v1[i]==base[i]
        &&v1[i+1]!=base[i+1]&&blue(v1[i+1])&&blue(v1[i-1])){
       int a=base[i],under=mix(v1[i-1],v1[i+1],.5);
       double blend=smooth((((a>>16)&255)-(a&255)+20)/23.)*smooth((lum(a)-lum(under)-3)/24.);
       newer[i]=mix(a,under,blend*control[k].presence());
       if(newer[i]!=a)fringe++;
     }
     if(ext==0||front||owner[i]<15||!blue(base[i])||last<1||d<=last||d-last>2||y<105||y>=215)continue;
     if(n[i]>=142&&n[i]<=145||n[i]>=173&&n[i]<=189)continue;
     if(newer[i-1]==base[i-1])continue;
     int a=i-(d-last);
     if(!blue(base[a])||!blue(v1[a])||owner[a]<15)continue;
     double amount=min(ext*arch,c+w/2+ext*arch+.25-x);
     if(amount<=0||last<c+w/2-2)continue;
     double weight=.18*smooth(amount/1.5)*smooth((215-y)/10.)*smooth((y-105)/10.);
     newer[i]=mix(base[i],v1[a],weight*control[k].presence());
     if(newer[i]!=base[i])added++;
    }
   }
   if(out==null){occlusion[f][k]=(double)blocked/total;continue;}
   out.printf("%d,T%d,%b,%d,%d,%d,%d,%d,%d,%d,%.4f%n",f,k+1,near,total,blocked,other,old,added,fringe,old+added+fringe,ext);
  }
 }

 static final int N=90000;
 static BitSet ear=new BitSet();
 static int[] raw,base=new int[N],v1=new int[N],newer=new int[N],n=new int[N],bits=new int[N],owner=new int[N];
 static double smooth(double x){x=min(1,max(0,x));return x*x*(3-2*x);}
 static int mix(int a,int b,double w){
  int c=a&0xff000000;
  for(int i=0;i<24;i+=8)c|=(int)round((a>>i&255)*(1-w)+(b>>i&255)*w)<<i;
  return c;
 }
 static boolean skin(int c){return c<0&&(c>>16&255)>=185&&(c>>16&255)-(c&255)>=12;}
 static double lum(int c){return .2126*(c>>16&255)+.7152*(c>>8&255)+.0722*(c&255);}
 static boolean blue(int c){return c<0&&(c&255)-(c>>16&255)>12&&lum(c)<105;}
 static int tone(int i){
  double r=0,g=0,b=0,sum=0;
  for(int dy=-3;dy<=3;dy++)for(int dx=-9;dx<=9;dx++){
   int j=i+dx+300*dy;
   int a=base[j];
   if(!blue(a))continue;
   double w=1./(1+dx*dx*.15+dy*dy);
   sum+=w;r+=(a>>16&255)*w;g+=(a>>8&255)*w;b+=(a&255)*w;
  }
  if(sum==0)return 0xff302e4c;
  return 0xff000000|((int)round(r/sum)<<16)|((int)round(g/sum)<<8)|(int)round(b/sum);
 }
 static int finish(int i,int cx){
  int a=base[i],b=v1[i],x=i%300-cx,y=i/300+40;
  if(a==b)return a;
  Controller.State state=control[x<0?0:1];
  double edge=smooth((222-y)/7.),fade=state.fade();
  if(blue(a)){
   double gain=lum(b)<lum(a)?state.dark():state.light();
   // Keep the silhouette and its original contact shading.
   if(gain!=.31)for(int off:new int[]{-1,1,-300,300})
    if(raw[i+off]==base[i+off])gain=.31;
   // Reveal from the hidden root toward the ear, preserve the surrounding sheen.
   double ramp=smooth((fade-(y-100)/129.*.62)/.38);
   int color=mix(a,b,gain*ramp*edge);
   if(gain!=.31){
    int ref=mix(a,b,.31*ramp*edge);
    if((ref==a)!=(color==a))return ref;
   }
   return color;
  }
  if(y>=204&&skin(a)&&(n[i]==162||n[i]==163||n[i]==146||n[i]==147)){
   if(ear.get(i))return a;
   edge=1;
  }
  double cover=state.cover();
  if(skin(a)&&!skin(b)&&y<204)cover=state.presence();
  int c=mix(b,tone(i),.60);
  return mix(a,c,edge*cover);
 }
 static int[] scan(int[] img,int cx){
  int gap=0,ear=0;
  for(int s:new int[]{-1,1})for(int y=101;y<224;y++){
   boolean front=false;
   for(int x=130;x>=48;x--){
    int i=(y-40)*300+cx+x*s;
    if((bits[i]&16383)!=0)front=true;
    if(front||owner[i]!=0||n[i]<137||!skin(img[i]))continue;
    if(y<204)gap++;
    if(n[i]==162||n[i]==163||n[i]==146||n[i]==147)ear++;
   }
  }
  return new int[]{gap,ear};
 }
}
