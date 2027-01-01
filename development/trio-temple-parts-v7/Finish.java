import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Finish {
 static BufferedImage sheet=new BufferedImage(1200,810,BufferedImage.TYPE_INT_RGB);
 static void show(int f,int cx)throws Exception{
  if(f!=24&&f!=72)return;
  int y=f==24?0:405;
  var g=sheet.createGraphics();
  g.setColor(new Color(23,36,55));g.fillRect(0,y,1200,405);
  g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",Font.BOLD,17));
  g.drawString("F"+f+"    /    "+(f==24?"T2":"T1")+"    /    v6",16,y+25);
  g.drawString("v7",415,y+25);g.drawString("Front hair    v6 area    Adjusted",815,y+25);
  int[] map=base.clone();
  for(int row=100;row<229;row++){

   for(int d=130;d>0;d--){
    int i=(row-40)*300+cx+(f==24?d:-d);

    if((bits[i]&16383)!=0)map[i]=0xff52669a;
    if(v1[i]!=base[i])map[i]=0xff35c1a9;
    if(newer[i]!=v1[i])map[i]=0xffff8045;
   }
  }
  int x=f==24?cx+8:cx-133;
  int j=0;
  for(int[] buf:new int[][]{v1,newer,map}){
   g.setColor(Color.WHITE);g.fillRect(j+5,y+36,390,365);
   g.drawImage(img(buf),j+5,y+36,j+395,y+401,x,43,x+125,160+43,null);
   j+=400;
  }
  g.dispose();if(f==72)ImageIO.write(sheet,"png",new File("sheet.png"));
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
   boolean near=k==1?f>0&&f<48:f>48&&f<96;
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
     if(near&&abs(x-c)<=w/2){total++;if(front)blocked++;else if(v1[i]==base[i])other++;}
     // At the antialiased outermost foreground pixel the v6 mask retained skin beneath hair.
     if(k==1&&near&&d==limit&&y>=106&&y<204&&owner[i]>=1&&owner[i]<=14
        &&(n[i]==162||n[i]==163||n[i]==146||n[i]==147)&&v1[i]==base[i]
        &&v1[i+1]!=base[i+1]&&blue(v1[i+1])&&blue(v1[i-1])){
       int a=base[i],under=mix(v1[i-1],v1[i+1],.5);
       double blend=smooth((((a>>16)&255)-(a&255)+20)/23.)*smooth((lum(a)-lum(under)-3)/24.);
       newer[i]=mix(a,under,blend);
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
     newer[i]=mix(base[i],v1[a],weight);
     if(newer[i]!=base[i])added++;
    }
   }
   out.printf("%d,T%d,%b,%d,%d,%d,%d,%d,%d,%d,%.4f%n",f,k+1,near,total,blocked,other,old,added,fringe,old+added+fringe,ext);
  }
 }

 static final double[] start={.282,.34,.391,.435,.456};
 static final double[] shade={.325,.38,.25,.268};
 static final double[] reveal={.523,.554,.583,.636,.712};
 static final double[] contrast={.299,.24,.295,.36,.328};
 static final double[] closing={.622,.547,.511,.477,.437,.38,.32,.251,.198};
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
 static int finish(int i,int f,int cx){
  int a=base[i],b=v1[i],x=i%300-cx,y=i/300+40;
  if(a==b)return a;
  int d=min(f%48,48-f%48);
  double edge=smooth((222-y)/7.);
  double fade=min(1,d/15.);
  if(x<0&&f>=50&&f<=59){
   double[] opening={.25,.310,.369,.420,.455,.485,.497,.528,.568,.625};
   fade=opening[f-50];
  }
  if(x<0&&f>=86&&f<=94)fade=closing[f-86];
  if(x<0&&f>=57&&f<=61)fade=reveal[f-57];
  if(x<0&&f>=50&&f<=54)fade=start[f-50];
  if(blue(a)){
   double gain=x<0&&f>=81&&f<=85?contrast[f-81]:.31;
   if(x<0&&f>=76&&f<=79)gain=lum(b)<lum(a)?shade[f-76]:.31+.32*(shade[f-76]-.31);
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
  double cover=smooth((d-.5)/3.5);
  if(skin(a)&&!skin(b)&&y<204)cover=1;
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
 static void panel(String id)throws Exception{
  var im=new BufferedImage(1440,480,5);var g=im.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.setColor(new Color(246,244,241));g.fillRect(0,0,1440,480);
  g.drawImage(img(v1),0,0,480,480,null);g.drawImage(img(newer),480,0,480,480,null);
  var solo=ImageIO.read(new File("../TempleParts2/front/"+id+".png"));
  g.drawImage(solo,960,57,1440,457,41,0,401,300,null);
  g.setColor(new Color(25,40,60));g.fillRect(0,0,1440,36);g.setColor(Color.white);
  g.setFont(new Font("SansSerif",1,18));g.drawString("NAGI   /   v6      "+id,18,25);g.drawString("T1 + T2    /    v7",498,25);g.drawString("RIG    /    SOLO",978,25);g.dispose();
  ImageIO.write(im,"png",new File("out/"+id+".png"));
 }
 public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.ROOT);new File("out").mkdirs();
  init();
  try(var mask=new PrintWriter("mask.csv");var locks=new PrintWriter("coverage.csv");var log=new PrintWriter("frames.csv");var steps=new PrintWriter("steps.csv")){
   mask.println("frame,strand,near,estimatedBound,frontExcluded,otherUnseen,visibleV6,addedRear,fringe,visibleV7,extension");
   locks.println("frame,strand,v6Area,visible,reduction,overHair,minX,minY,maxX,maxY,meanLuma,peakChange");
   log.println("frame,gapsV6,gapsV7,earV13,earV6,earV7,areaV6,areaV7,protectedChanges,seamV6,seamV7,lightV6,lightV7");
   steps.println("from,to,areaDeltaV6,areaDeltaV7,lightDeltaV6,lightDeltaV7,grayMAD6,grayMAD7");
   double[] prev=null;int[] p1=null,p2=null;
   for(int f=0;f<=96;f++){
    String id=String.format("turn-%03d",f);int cx;
    try(var in=new DataInputStream(new BufferedInputStream(new FileInputStream("../TempleParts2/front/"+id+".bin")))){
     cx=in.readInt()-442;
     for(int i=0;i<N;i++){base[i]=in.readInt();v1[i]=in.readInt();prior[i]=in.readInt();n[i]=in.readInt();bits[i]=in.readInt();owner[i]=in.readInt();}
    }
    int a=0,b=0,p=0,count=0;double s=0,t=0,l1=0,l2=0,d1=0,d2=0;
    int[] original=raw=v1.clone();
    for(int i=0;i<N;i++){

     newer[i]=v1[i]=finish(i,f,cx);
    }
    audit(f,cx,mask);
    for(int i=0;i<N;i++){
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
    log.printf("%d,%d,%d,%d,%d,%d,%d,%d,%d,%.4f,%.4f,%.3f,%.3f%n",f,j[0],k[0],scan(prior,cx)[1],j[1],k[1],a,b,p,s/max(1,count),t/max(1,count),l1,l2);
    if(f>0)steps.printf("%d,%d,%.0f,%.0f,%.3f,%.3f,%.5f,%.5f%n",f-1,f,a-prev[0],b-prev[1],l1-prev[2],l2-prev[3],d1/N,d2/N);
    prev=new double[]{a,b,l1,l2};p1=v1.clone();p2=newer.clone();
    if(args.length==0){panel(id);show(f,cx);}
   }
  }
 }
}
