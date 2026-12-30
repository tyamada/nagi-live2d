import java.io.*;
import java.util.*;
class Surface{
 static int[][] chosen=new int[80][16];static int N=1280+6144+10000;
 static double[][][] planes=new double[81][N+33][];
 static double[][][][] points=new double[81][64][17][],delta=new double[81][64][17][3];
 static String[][] ids=new String[81][64];
 static double gap(int i,int b,int j,int l,int part){
  double[] u=planes[i][l],q=points[i][b][j],d=delta[i][b][j];
  return d[0]*u[0]+d[1]*u[1]+d[2]*u[2]-u[3+part]+Math.min(q[0]*u[0]+q[1]*u[1]+q[2]*u[2],q[3]*u[0]+q[4]*u[1]+q[5]*u[2]);
 }
 static double[][][] skull=new double[81][13][];
 static double[] support(int t,double x,double y,double z){
  double m=Math.sqrt(x*x+y*y+z*z);x/=m;y/=m;z/=m;
  double h=-1e6;
  for(double[] a:skull[t]){
   double u=a[3]*x,v=a[4]*(x*a[5]+y*a[6]+z*a[7]);
   h=Math.max(h,x*a[0]+y*a[1]+z*a[2]+Math.sqrt(u*u+v*v));
  }
  return new double[]{x,y,z,h+.2};
 }
 static double score(int i,int e,int b,int j,int l){
  return Math.min(Math.min(gap(i,b,j,l,0),gap(i,b,j+1,l,0)),Math.min(gap(e,b,j,l,0),gap(e,b,j+1,l,0)));
 }
 static double scan(int i,int e,int b,int part,boolean fix){
  double low=1e5;
  for(int j=0;j<16;j++){
   int win=0;double best=-1e6;
   boolean dense=part==0 && j<8;
   for(int l=0;l<(dense?((ids[0][b].contains(",S")&&j>=3||ids[0][b].contains(",L")&&j<=3)?N:7424):1280);l++){
    double g=gap(i,b,j,l,part);if(g<=best)continue;
    g=Math.min(g,gap(i,b,j+1,l,part));
    if(e!=i&&g>best)g=Math.min(g,Math.min(gap(e,b,j,l,part),gap(e,b,j+1,l,part)));
    if(g>best){best=g;win=l;}
   }
   if(fix&&best<.11&&j<8){
    int slot=N+j+16*(i%2);
    for(double step=.018;step>.0001;step*=.5){
     double[] a=planes[i][win];
     for(int v=0;v<3;v++)for(int sign=-1;sign<=1;sign+=2){
      double x=a[0]+(v==0?step*sign:0),y=a[1]+(v==1?step*sign:0),z=a[2]+(v==2?step*sign:0);
      for(int t=i;t<=e;t++)planes[t][N+32]=support(t,x,y,z);
      double g=score(i,e,b,j,N+32);
      if(g>best){best=g;win=slot;for(int t=i;t<=e;t++)planes[t][slot]=planes[t][N+32];}
     }
    }
   }
   if(!fix&&part==0){
    if(i<80&&chosen[i][j]>=N)best=Math.max(best,score(i,e,b,j,chosen[i][j]));
    if(i==e&&i>0&&chosen[i-1][j]>=N)best=Math.max(best,score(i,e,b,j,chosen[i-1][j]));
   }
   low=Math.min(low,best);
   if(fix)chosen[i][j]=win;
  }
  return 10*low;
 }
 static double[] read(BufferedReader f)throws Exception{return Arrays.stream(f.readLine().split(" ")).mapToDouble(Double::parseDouble).toArray();}
 public static void main(String[] args)throws Exception{
 try(var f=new BufferedReader(new FileReader("planes.txt"));var out=new PrintWriter("contact.csv");var surf=new PrintWriter("ribbons.csv");var time=new PrintWriter("interval.csv")){
  for(int i=0;i<=80;i++){
   for(int l=0;l<N;l++)planes[i][l]=read(f);
   for(int b=0;b<64;b++){
    ids[i][b]=f.readLine().replace(" ",",");if(!ids[i][b].equals(i+ids[0][b].substring(1)))throw new Error();
    for(int j=0;j<17;j++)points[i][b][j]=read(f);
   }
  }
  try(var shape=new BufferedReader(new FileReader("skull.txt"))){
   for(double[][] frame:skull)for(int j=0;j<13;j++)frame[j]=read(shape);
  }
  String parts="head earR earL neck shoulderR shoulderL trunk waist";
  out.print("frame,view,lock");time.print("frame,view,lock,next,maxStepMm,maxSecondDiffMm");
  for(String label:new String[]{"before","after"})for(String k:parts.split(" "))out.print(","+label+"_"+k+"_mm");
  for(String k:parts.split(" "))time.print(","+k+"_mm");time.println();
  out.println(",maxShiftMm");surf.println("frame,view,lock,node,dxCm,dyCm,dzCm,x1,y1,z1,x2,y2,z2");
  for(int b=0;b<64;b++){
   double[][] raw=new double[81][8];

   if(b==0)try(var old=new BufferedReader(new FileReader(args[0]))){
    old.readLine();
    for(int z=0;z<64;z++)for(int i=0;i<=80;i++)for(int j=0;j<17;j++){
     String line=old.readLine();if(!line.startsWith(ids[i][z]+","+j+","))throw new Error();
     String[] fields=line.split(",");
     for(int c=0;c<3;c++)delta[i][z][j][c]=Double.parseDouble(fields[c+4]);
    }
   }
   chosen=new int[80][16];
   for(int i=0;i<=80;i++)for(int l=0;l<8;l++)raw[i][l]=scan(i,i,b,l,false);
   // Hold the separating plane shared by both ends of each time interval.
   for(int i=0;i<80;i++)scan(i,i+1,b,0,true);
   for(int j=0;j<17;j++){
    double[][] orig=new double[81][3];
    for(int i=0;i<=80;i++)orig[i]=delta[i][b][j].clone();
    for(int iter=0;iter<150;iter++){
     for(int i=0;i<=80;i++){
      if(i>=37&&i<=40&&j>3||i>=61&&i<=65||i==0||i==80)continue;
      double[] v=delta[i][b][j];double m=0;
      for(double x:v)m+=x*x;
      double cap=ids[0][b].contains(",S")?2.00:1.83;
      if(iter<100&&m>cap*cap)for(int c=0;c<3;c++)v[c]*=1-.15*(1-cap/Math.sqrt(m));
     }
     // Share a small displacement across the recovery and taper the offsets to zero.
     if(iter<100)for(int i=1;i<=78;i++)for(int c=0;c<3;c++){
       if(i>=37&&i<=40&&j>3||i>=61&&i<=65)continue;
       double d=delta[i-1][b][j][c]-orig[i-1][c]+delta[i+1][b][j][c]-orig[i+1][c];
       delta[i][b][j][c]=.6*delta[i][b][j][c]+.4*orig[i][c]+.198*d;
     }
     double[] speed={.894,.884,.856,.810,.776,.740,.706,.654,.590,.512,.430,.343,.237};
     for(int h=66;h<79;h++)for(int end:new int[]{0,3}){
      double limit=speed[h-66];
      double[] diff=new double[3];double m=0;
      for(int c=0;c<3;c++){double x=pos(h+1,b,j,end+c)-pos(h,b,j,end+c);diff[c]=x;m+=x*x;}
      if(m>limit*limit)for(int c=0;c<3;c++){
       double z=.5*(1-limit/Math.sqrt(m))*diff[c];
       if(h>66)delta[h][b][j][c]+=z;if(h<78)delta[h+1][b][j][c]-=z;
      }
     }
     for(int i=1;i<80;i++)for(int t=i-1;t<=i;t++)for(int k=Math.max(0,j-1);k<=Math.min(15,j);k++){
      int l=chosen[t][k];double r=.04001-gap(i,b,j,l,0);
      if(r>0)for(int c=0;c<3;c++)delta[i][b][j][c]+=r*planes[i][l][c];
     }
    }
   }
   for(int i=0;i<=80;i++){
    String id=ids[i][b];out.print(id);
    for(double x:raw[i])out.print(","+x);
    for(int l=0;l<8;l++)out.print(","+scan(i,i,b,l,false));
    double max=0,step=0,acc=0;
    for(int j=0;j<17;j++){
     surf.print(id+","+j);double m=0;for(double x:delta[i][b][j]){surf.print(","+x);m+=x*x;}
     for(int l=0;l<6;l++)surf.print(","+pos(i,b,j,l));surf.println();max=Math.max(max,Math.sqrt(m));
     if(i<80)for(int s=0;s<=3;s+=3){
      double v=0,w=0;for(int l=s;l<s+3;l++){
       double x=pos(i+1,b,j,l)-pos(i,b,j,l);v+=x*x;
       if(i>0){x-=pos(i,b,j,l)-pos(i-1,b,j,l);w+=x*x;}
      }step=Math.max(step,Math.sqrt(v));acc=Math.max(acc,Math.sqrt(w));
     }
    }
    out.println(","+10*max);
    if(i<80){time.print(id+","+(i+1)+","+10*step+","+(i==0?"":10*acc));for(int l=0;l<8;l++)time.print(","+scan(i,i+1,b,l,false));time.println();}
   }
  }
 }}
 static double pos(int i,int b,int j,int l){return points[i][b][j][l]+delta[i][b][j][l%3];}
}
