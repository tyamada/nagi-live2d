import java.io.*;
import java.util.*;
class Surface{
 static boolean opt;static int N=1280+6144+10000;
 static double[][][] planes=new double[81][N][];
 static double[][][][] points=new double[81][64][17][],delta=new double[81][64][17][3];
 static String[][] ids=new String[81][64];
 static double gap(int i,int b,int j,int l,int part){
  double[] u=planes[i][l],q=points[i][b][j],d=delta[i][b][j];
  return d[0]*u[0]+d[1]*u[1]+d[2]*u[2]-u[3+part]+Math.min(q[0]*u[0]+q[1]*u[1]+q[2]*u[2],q[3]*u[0]+q[4]*u[1]+q[5]*u[2]);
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
    if(fix&&opt&&g>best&&g<.04001){
      double cost=0;
      for(int t=i;t<=e;t++)for(int k=j;k<=j+1;k++){
       double r=Math.max(0,.04001-gap(t,b,k,l,part)),m=0;
       for(int c=0;c<3;c++){double x=delta[t][b][k][c]+r*planes[t][l][c];m+=x*x;}
       cost=Math.max(cost,Math.sqrt(m));
      }
      g=Math.min(g,.04001-cost);
    }
    if(g>best){best=g;win=l;}
   }
   low=Math.min(low,best);
   if(fix&&best<.04001)for(int t=i;t<=e;t++)for(int k=j;k<=j+1;k++){
    double r=Math.max(0,.04001-gap(t,b,k,win,part));
    for(int c=0;c<3;c++)delta[t][b][k][c]+=r*planes[t][win][c];
   }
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
   for(int i=0;i<=80;i++)for(int l=0;l<8;l++)raw[i][l]=scan(i,i,b,l,false);
   for(int r=0;r<3;r++){
    double[][][] buf=new double[81][17][3];
    for(int i=0;i<=80;i++)for(int j=0;j<17;j++){
     double[] d=delta[i][b][j];double m=Math.sqrt(d[0]*d[0]+d[1]*d[1]+d[2]*d[2]);
     double[] profile={0,.015,.04,.03,-.025,-.125,-.21,-.28,-.31,-.30,-.25,-.17,-.09,-.03,0};
     double weight=r==0&&i>=58&&i<=72?profile[i-58]:0;
     for(int c=0;c<3;c++){
       double x=d[c];
       if(weight!=0)for(int l=c;l<=c+3;l+=3)x+=weight*.5*Math.min(1,Math.max(0,(1.9-m)/.5))*(pos(65,b,j,l)-pos(64,b,j,l));
       buf[i][j][c]=x;
     }
     double[] v=buf[i][j];double len=Math.sqrt(v[0]*v[0]+v[1]*v[1]+v[2]*v[2]);
     double cap=(i>=37&&i<=41)?10:ids[0][b].contains(",S")?1.99:1.82;
     if(len>cap)for(int c=0;c<3;c++)v[c]*=cap/len;
    }
    for(int i=0;i<=80;i++)delta[i][b]=buf[i];
    opt=true;
    for(int i=0;i<80;i++)scan(i,i+1,b,0,true);
   }
   if(ids[0][b].endsWith(",right135,L2")){
    for(int c=0;c<3;c++){
      double d=0;
      for(int l=c;l<=c+3;l+=3)d+=.022*(pos(62,b,0,l)+pos(64,b,0,l)-2*pos(63,b,0,l));
      delta[63][b][0][c]+=d;delta[64][b][0][c]+=.85*d;delta[65][b][0][c]+=.4*d;
    }
    for(int i=62;i<=65;i++)scan(i,i+1,b,0,true);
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
