import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Finish {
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
  for(String line:java.nio.file.Files.readAllLines(java.nio.file.Path.of("../TempleParts2/edges.csv"))){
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
 static int[] raw,base=new int[N],v1=new int[N],newer=new int[N],prior=new int[N],n=new int[N],bits=new int[N],owner=new int[N];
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
   if(skin(prior[i]))return a;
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
 static BufferedImage img(int[] p){
  var a=new BufferedImage(300,300,2);a.setRGB(0,0,300,300,p,0,300);return a;
 }
 static void panel(String id,int f)throws Exception{
  var im=new BufferedImage(1440,480,5);var g=im.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.setColor(new Color(246,244,241));g.fillRect(0,0,1440,480);
  g.drawImage(img(v1),0,0,480,480,null);g.drawImage(img(newer),480,0,480,480,null);
  var solo=ImageIO.read(new File("../TempleParts2/front/"+id+".png"));
  g.drawImage(solo,981,64,1419,412,41,0,401,300,null);
  g.setColor(new Color(25,40,60));g.fillRect(0,0,1440,36);g.setColor(Color.white);
  g.setFont(new Font("SansSerif",1,18));g.drawString("NAGI   /   v7      "+id,18,25);g.drawString("T1 + T2    /    v8",498,25);g.drawString("RIG    /    SOLO",978,25);
  g.setFont(new Font("SansSerif",1,16));
  g.setColor(new Color(25,40,60));g.drawString(String.format("Yaw  %+.2f deg      Speed  %+.1f deg/s",yaw[f],speed(f)),979,59);
  for(int k=0;k<2;k++){
   int y=422+30*k;
   g.setColor(new Color(25,40,60));
   g.drawString(String.format("T%d    Mask %5.1f%%     Reveal",k+1,100*occlusion[f][k]),979,y+14);
   g.setColor(new Color(213,217,224));g.fillRect(1220,y,195,16);
   g.setColor(k==0?new Color(0,140,140):new Color(128,80,190));
   g.fillRect(1220,y,(int)round(195*control[k].fade()),16);
  }
  g.dispose();
  ImageIO.write(im,"png",new File("out/"+id+".png"));
 }
 public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.ROOT);new File("out").mkdirs();
  init(); Controller.load();
  for(String line:java.nio.file.Files.readAllLines(java.nio.file.Path.of("../TempleParts2/profiles.csv"))){
   if(line.startsWith("turn-"))yaw[Integer.parseInt(line.substring(5,8))]=Double.parseDouble(line.split(",")[1]);
  }
  V7.edges=edges;V7.hx=hx;V7.base=base;V7.bits=bits;V7.owner=owner;V7.prior=prior;V7.n=n;
  var discard=new PrintWriter(Writer.nullWriter());
  try(var mask=new PrintWriter("mask.csv");var locks=new PrintWriter("coverage.csv");var log=new PrintWriter("frames.csv");var steps=new PrintWriter("steps.csv")){
   mask.println("frame,strand,near,estimatedBound,frontExcluded,otherUnseen,beforeEdge,addedRear,fringe,visibleV8,extension");
   locks.println("frame,strand,v7Area,visible,reduction,overHair,minX,minY,maxX,maxY,meanLuma,peakChange");
   log.println("frame,gapsV7,gapsV8,earV13,earV7,earV8,areaV7,areaV8,protectedChanges,seamV7,seamV8,lightV7,lightV8,pixelDiff");
   steps.println("from,to,areaDeltaV7,areaDeltaV8,lightDeltaV7,lightDeltaV8,grayMAD7,grayMAD8");
   double[] prev=null;int[] p1=null,p2=null;
   for(int f=0;f<=96;f++){
    String id=String.format("turn-%03d",f);int cx;
    try(var in=new DataInputStream(new BufferedInputStream(new FileInputStream("../TempleParts2/front/"+id+".bin")))){
     cx=in.readInt()-442;
     for(int i=0;i<N;i++){base[i]=in.readInt();v1[i]=in.readInt();prior[i]=in.readInt();n[i]=in.readInt();bits[i]=in.readInt();owner[i]=in.readInt();}
    }
    int diff=0,a=0,b=0,p=0,count=0;double s=0,t=0,l1=0,l2=0,d1=0,d2=0;
    int[] original=raw=v1.clone();
    audit(f,cx,null);
    for(int k=0;k<2;k++)control[k]=Controller.evaluate(k,yaw[f],speed(f),occlusion[f][k]);
    V7.raw=original;V7.v1=original.clone();
    for(int i=0;i<N;i++){
     newer[i]=v1[i]=finish(i,cx);
     V7.v1[i]=V7.finish(i,f,cx);
    }
    audit(f,cx,mask);
    V7.newer=V7.v1.clone();V7.audit(f,cx,discard);
    v1=V7.newer;
    for(int i=0;i<N;i++){
     if(v1[i]!=newer[i])diff++;
     if(base[i]!=v1[i]){
      a++;
     }
     if(base[i]!=original[i]){
      for(int off:new int[]{-1,1,-300,300}){
       int j=i+off;
       if(original[j]==base[j]&&blue(base[j])&&blue(base[i])){
        count++;s+=abs(lum(v1[i])-lum(v1[j]));t+=abs(lum(newer[i])-lum(newer[j]));
       }
      }
     }
     if(base[i]!=newer[i]){
      b++;
      if(n[i]>=142&&n[i]<=145||n[i]>=173&&n[i]<=189||i/300+40<105||i/300+40>=230)p++;
     }
     l1+=abs(lum(base[i])-lum(v1[i]));l2+=abs(lum(base[i])-lum(newer[i]));
     if(f>0){d1+=abs(lum(v1[i])-lum(p1[i]));d2+=abs(lum(newer[i])-lum(p2[i]));}
    }
    for(int side:new int[]{-1,1}){
     int orig=0,seen=0,hair=0,x0=999,y0=999,x1=-1,y1=-1;double sum=0,peak=0;
     for(int i=0;i<N;i++){
      int x=i%300,y=i/300;
      if((x-cx)*side<=0)continue;
      if(v1[i]!=base[i])orig++;
      if(newer[i]==base[i])continue;
      seen++;if(blue(base[i]))hair++;
      x0=min(x,x0);y0=min(y,y0);x1=max(x,x1);y1=max(y,y1);
      sum+=lum(newer[i]);peak=max(peak,abs(lum(newer[i])-lum(base[i])));
     }
     locks.printf("%d,T%d,%d,%d,%d,%d,%d,%d,%d,%d,%.4f,%.4f%n",f,side<0?1:2,orig,seen,orig-seen,hair,seen>0?442+x0:-1,seen>0?40+y0:-1,seen>0?442+x1:-1,seen>0?40+y1:-1,sum/max(1,seen),peak);
    }
    int[] j=scan(v1,cx),k=scan(newer,cx);
    log.printf("%d,%d,%d,%d,%d,%d,%d,%d,%d,%.4f,%.4f,%.3f,%.3f,%d%n",f,j[0],k[0],scan(prior,cx)[1],j[1],k[1],a,b,p,s/max(1,count),t/max(1,count),l1,l2,diff);
    if(f>0)steps.printf("%d,%d,%.0f,%.0f,%.3f,%.3f,%.5f,%.5f%n",f-1,f,a-prev[0],b-prev[1],l1-prev[2],l2-prev[3],d1/N,d2/N);
    prev=new double[]{a,b,l1,l2};p1=v1.clone();p2=newer.clone();
    if(args.length==0){panel(id,f);}
   }
  }
   inspect();
 }
}
