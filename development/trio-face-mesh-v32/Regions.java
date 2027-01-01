import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

class Regions {
 static final int W=270,H=182,N=W*H;
 static final Map<String,String[]> data=new HashMap<>();
 static final Map<String,Regions> refs=new LinkedHashMap<>();
 int[] rgb=new int[N],type=new int[N]; // 1 skin and features, 2 fringe, 3 ears
 int dx,dy,mid;
 static int at(int x,int y){return y*W+x;}
 static Polygon poly(String line){
  Polygon p=new Polygon();String[] z=line.split(" ");
  for(int i=0;i<z.length;i+=2)p.addPoint(Integer.parseInt(z[i]),Integer.parseInt(z[i+1]));
  return p;
 }
 Regions(BufferedImage face,BufferedImage hair,BufferedImage ear){
  for(int i=0;i<N;i++){
   int x=i%W+125,y=i/W+120,c=face.getRGB(x,y),h=hair.getRGB(x,y);
   if((h>>>24)>127){type[i]=2;rgb[i]=h;}
   else if((c>>>24)>127){type[i]=(ear.getRGB(x,y)>>>24)>127?3:1;rgb[i]=c;}
  }
 }
 Regions(String name,BufferedImage raw,boolean align){
  var a=data.get(name);int[] v=Arrays.stream(a[1].split(" ")).mapToInt(Integer::parseInt).toArray();
  dx=v[2]-v[0];dy=v[3]-v[1];mid=v[2];if(!align){dx=dy=0;}
  Polygon face=poly(a[2]);var ears=Arrays.stream(a[3].split(";")).map(Regions::poly).toList();
  for(int i=0;i<N;i++){
   int x=i%W-dx,y=i/W-dy;
   if(x<0||x>=W||y<0||y>=H)continue;
   int c=raw.getRGB(x+125,y+120);if((c>>>24)<128)continue;
   int r=c>>16&255,b=c&255;
   boolean lock=b>r+5 && r<148;
   boolean eye=y>=36&&y<97&&Math.abs(x-v[0])<72;
   if(face.contains(x,y)&&(!lock||eye))type[i]=1;
   else if(lock||r<63&&y<105)type[i]=2;
   for(var p:ears)if(p.contains(x,y)&&!lock)type[i]=3;
   rgb[i]=c;
  }
 }
 // Fit one translation per key. Mouth, ears and hair do not participate.
 void fit(Regions model,Regions raw){
  int gx=dx,gy=dy;
  double best=Double.POSITIVE_INFINITY;
  for(int y=Math.min(0,gy)-3;y<=Math.max(0,gy)+3;y++)
  for(int x=Math.min(0,gx)-3;x<=Math.max(0,gx)+3;x++){
   int d=x+y*W;
   double loss=.055*(Math.abs(x)+Math.abs(y))+.035*(Math.abs(x-gx)+Math.abs(y-gy));
   for(int side=-1;side<=1;side++){
    int n=0,total=0;
    for(int j=side==0?98:54;j<(side==0?124:94);j++)
    for(int k=mid+side*38-30;k<=mid+side*38+30;k++){
     int i=at(k,j);
     if(model.type[i]!=1||raw.type[i-d]!=1)continue;
     n++;total+=Math.min(360,Film.diff(model.rgb[i],raw.rgb[i-d]));
    }
    loss+=n<300?120:total/(3.*n);
   }
   if(loss<best){best=loss;dx=x;dy=y;}
  }
  Arrays.fill(type,0);Arrays.fill(rgb,0);
  for(int i=0;i<N;i++){
   int x=i%W-dx,y=i/W-dy;
   if(x<0||x>=W||y<0||y>=H)continue;
   type[i]=raw.type[at(x,y)];rgb[i]=raw.rgb[at(x,y)];
  }
 }
 static int zone(int i,int mid){
  int y=i/W,x=Math.abs(i%W-mid);
  return y>=51&&y<96&&x<76?1:y>=96&&y<126&&x<44?2:y>=126&&y<154&&x<46?3:0;
 }
 static String div(double sum,int count){return count==0?"":String.format("%.4f",sum/count);}
 static String paired(Regions m,Regions r,Regions old){
  int d=0,e=0,n=0;
  for(int i=W;i<N-W;i++)if(i%W>=4&&i%W<266&&i/W>=12&&m.type[i]==1&&r.type[i]==1&&old.type[i]==1){
   d+=Film.diff(m.rgb[i],old.rgb[i]);e+=Film.diff(m.rgb[i],r.rgb[i]);n++;
  }
  return ","+n+","+div(d,3*n)+","+div(e,3*n);
 }
 // Keep visible area and overlap even when there are no common ear pixels.
 static String ears(Regions a,Regions b,Regions r){
  String s="";
  for(int side=0;side<2;side++){
   int total=0,ref=0,shared=0;
   for(int i=0;i<N;i++)if(i%W/135==side&&i/W>=12&&i%W>=4&&i%W<266){
    int v=(a.type[i]==3?1:0)+(b.type[i]==3?1:0);
    total+=v;
    if(r.type[i]==3){ref+=2;shared+=v;}
   }
   s+=","+total/2.0+","+ref/2+","+div(shared,total+ref-shared);
  }
  return s;
 }
 static String metrics(Regions m,Regions r){
  int[] both=new int[4],un=new int[4],sum=new int[5],num=new int[5];int occ=0,expose=0,den=0;
  for(int i=0;i<N;i++){
   int x=i%W,y=i/W,a=m.type[i],b=r.type[i];
   if(x<4||x>=266||y<12)continue;
   if(y<100&&Math.abs(x-135)<72){
    den++;if(a==2&&b==1)occ++;if(a==1&&b==2)expose++;
   }
   for(int k=1;k<=3;k++){
    if(k==2&&(y>=100||Math.abs(x-135)>=72))continue;
    if(a==k||b==k)un[k]++;
    if(a==k&&b==k)both[k]++;
   }
   if(a!=b||a!=1&&a!=3)continue;
   if(i>=N-W||m.type[i-1]!=a||m.type[i+1]!=a||m.type[i-W]!=a||m.type[i+W]!=a||
       r.type[i-1]!=b||r.type[i+1]!=b||r.type[i-W]!=b||r.type[i+W]!=b)continue;
   int d=Film.diff(m.rgb[i],r.rgb[i]);
   int z=a==3?4:zone(i,r.mid);
   if(a==1){sum[0]+=d;num[0]++;}
   if(z>0){sum[z]+=d;num[z]++;}
  }
  String s="";
  for(int k=0;k<5;k++)s+=","+num[k]+","+div(sum[k],3*num[k]);
  for(int k=1;k<=3;k++)s+=","+div(both[k],un[k]);
  return s+","+occ+","+expose+","+den;
 }
 static String interval(Regions m0,Regions m1,Regions l,Regions h,int dt,Regions nearest){
  String s="";
  for(int k=1;k<=3;k++){
   int count=0,mid=0;int n=0,change=0,rate=0,res=0,flips=0,rf=0;
   for(int i=0;i<N;i++){
    int x=i%W,y=i/W;
    if(x<4||x>=266||y<12||k==2&&(y>=100||Math.abs(x-135)>=72))continue;
    if(m0.type[i]==k&&m1.type[i]==k&&nearest.type[i]==k){
     count++;
     for(int j=0;j<24;j+=8)mid+=Math.abs((m0.rgb[i]>>j&255)+(m1.rgb[i]>>j&255)-2*(nearest.rgb[i]>>j&255));
    }
    if((m0.type[i]==k)!=(m1.type[i]==k))flips++;
    if(dt>0&&(l.type[i]==k)!=(h.type[i]==k))rf++;
    if(m0.type[i]!=k||m1.type[i]!=k||l.type[i]!=k||h.type[i]!=k)continue;
    n++;
    for(int j=0;j<24;j+=8){
     int a=(m1.rgb[i]>>j&255)-(m0.rgb[i]>>j&255),b=(h.rgb[i]>>j&255)-(l.rgb[i]>>j&255);
     change+=Math.abs(a);rate+=Math.abs(b);res+=Math.abs(a*dt-b);
    }
   }
   s+=","+n+","+div(change,3*n)+","+div(rate,3*n*dt)+","+div(res,3*n*dt)+","+flips+","+div(rf,dt)+","+count+","+div(mid,6*count);
  }
  return s;
 }
 BufferedImage preview(){
  var im=new BufferedImage(W,H,1);
  for(int i=0;i<N;i++)im.setRGB(i%W,i/W,type[i]==0?0x141c29:rgb[i]);
  return im;
 }
 BufferedImage mask(){
  var im=new BufferedImage(W,H,1);
  int[] colors={0x141c29,0xffb980,0x8494ff,0x32e4ba};
  for(int i=0;i<N;i++)im.setRGB(i%W,i/W,colors[type[i]]);
  return im;
 }
}
