import java.io.*;
import static java.lang.Math.*;
class Review extends Mix {
 static PrintWriter csv;
 static int elbow0,elbow1,wrist0,wrist1,contacts;
 static int[] prior=new int[N];
 static String previous="";
 static int[] priorMasks=new int[N];
 // Count binary contour outliers relative to a 9x9 local majority.
 static int rough(int[] src,int x,int y,int radius){
  int err=0;
  for(int v=-radius;v<=radius;v++)for(int u=-radius;u<=radius;u++){
   if(u*u+v*v>radius*radius)continue;
   int p=(y+v)*W+x+u;
   boolean on=src[p]<0;
   if((src[p-1]<0)==on&&(src[p+1]<0)==on&&(src[p-W]<0)==on&&(src[p+W]<0)==on)continue;
   int same=0;
   for(int r=-4;r<=4;r++)for(int c=-4;c<=4;c++)if((src[p+r*W+c]<0)==on)same++;
   if(same<39)err++;
  }
  return err;
 }
 static int metric(int[] a,String joint,int r){
  int sum=0;
  for(String s:new String[]{"R","L"})sum+=rough(a,(int)round(coord(joint+"."+s,0)),(int)round(coord(joint+"."+s,1)),r);
  return sum;
 }
 static int sleeves(){
  int[] a=new int[N];
  for(int i=0;i<N;i++)a[i]=pixels[2][i]|pixels[4][i];
  return metric(a,"Elbow",55);
 }
 static void record(String id,int[] suit,int[] hand,int[] im)throws Exception{
  if(csv==null){csv=new PrintWriter("review.csv");csv.println("pose,elbowV1,elbowV2,wristV1,wristV2,elbowCoveredR,elbowCoveredL,cuffContactR,cuffContactL,hairHead,hairUniform,uniformBody,visibleHair,previous,bodyXor,suitXor,hairXor,meanRGBChange");}
  String line=id+","+elbow0+","+elbow1+","+wrist0+","+wrist1;
  for(String joint:new String[]{"Elbow","Wrist"})for(String s:new String[]{"R","L"}){
   int x=(int)round(coord(joint+"."+s,0)),y=(int)round(coord(joint+"."+s,1)),n=0;
   for(int i=-24;i<=24;i++)for(int j=-24;j<=24;j++){
    int p=(y+i)*W+x+j;
    if(suit[p]<0&&(joint.equals("Elbow")||hand[p]<0||hand[p+W]<0||hand[p-W]<0||hand[p-1]<0||hand[p+1]<0))n++;
   }
   line+=","+n;
  }
  int head=0,coat=0,body=0,hair=0,db=0,ds=0,dh=0;
  long change=0;
  for(int i=0;i<N;i++){
   boolean h=Angle.bits[i]!=0,g=suit[i]<0,b=Render.result[i]<0;
   if(h&&Render.owner[i]>=138)head++;
   if(h&&g)coat++;
   if(g&&b)body++;
   if(Angle.owner[i]!=0)hair++;
   int m=(h?1:0)|(g?2:0)|(b?4:0),z=priorMasks[i]^m;
   priorMasks[i]=m;dh+=z&1;ds+=(z>>1)&1;db+=z>>2;
   int a=im[i],c=prior[i];prior[i]=a;
   for(int shift=0;shift<24;shift+=8)change+=abs((a<0?a>>shift&255:255)-(c<0?c>>shift&255:255));
  }
  boolean first=id.endsWith("-000");
  csv.println(line+","+head+","+coat+","+body+","+hair+(first?",,,,,":","+previous+","+db+","+ds+","+dh+","+change/(3.*N)));
  previous=id;
 }
}
