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
 static double margin(int i,int b,int j,int l){
  double g=1e6;
  for(int t=i;t<=i+1;t++)for(int k=j;k<=j+1;k++){
   double[] v=delta[t][b][k],n=planes[t][l];
   double dot=v[0]*n[0]+v[1]*n[1]+v[2]*n[2];
   g=Math.min(g,gap(t,b,k,l,0)-.2*dot);
  }
  return g;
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
    for(double step=.018;step>.00001;step*=.5){
     double[] a=planes[i][win];
     for(int v=0;v<3;v++)for(int sign=-1;sign<=1;sign+=2){
      double x=a[0]+(v==0?step*sign:0),y=a[1]+(v==1?step*sign:0),z=a[2]+(v==2?step*sign:0);
      for(int t=i;t<=e;t++)planes[t][N+32]=support(t,x,y,z);
      double g=score(i,e,b,j,N+32);
      if(g>best){best=g;win=slot;for(int t=i;t<=e;t++)planes[t][slot]=planes[t][N+32];}
     }
    }
   }
   if(fix&&j<8&&best>.04001&&i>1&&i<78&&!(i>=35&&i<=41||i>=59&&i<=66)){
    int slot=N+j+16*(i%2);

    double value=margin(i,b,j,win);
    for(double step=.012;step>.00002;step*=.5){
     double[] a=planes[i][win];
     for(int v=0;v<3;v++)for(int sign=-1;sign<=1;sign+=2){
      double x=a[0]+(v==0?step*sign:0),y=a[1]+(v==1?step*sign:0),z=a[2]+(v==2?step*sign:0);
      for(int t=i;t<=e;t++)planes[t][N+32]=support(t,x,y,z);
      double g=margin(i,b,j,N+32);
      if(g>value&&score(i,e,b,j,N+32)>.04001){value=g;win=slot;for(int t=i;t<=e;t++)planes[t][slot]=planes[t][N+32];}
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
  double[][][] limits=new double[2][81][3];
  try(var input=new BufferedReader(new FileReader(args[2]))){
   input.readLine();
   for(int t=0;t<2;t++)for(int i=0;i<=80;i++){
    String[] r=input.readLine().split(",",-1);
    if(Integer.parseInt(r[0])!=i||!r[1].equals(t==0?"S":"L"))throw new Error();
    for(int k=0;k<3;k++)if(!r[3+k*2].isEmpty())limits[t][i][k]=Double.parseDouble(r[3+k*2])/10;
   }
  }
  limits[1][34][1]=2.594;limits[1][35][1]=2.356;limits[1][42][2]=.288;
  double[][][][] previous=new double[81][64][17][3];
  try(var input=new BufferedReader(new FileReader(args[1]))){
   input.readLine();
   for(int z=0;z<64;z++)for(int i=0;i<=80;i++)for(int j=0;j<17;j++){
    String line=input.readLine();if(!line.startsWith(ids[i][z]+","+j+","))throw new Error();
    String[] fields=line.split(",");
    for(int c=0;c<3;c++)previous[i][z][j][c]=Double.parseDouble(fields[c+4]);
   }
  }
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
   // Recover the same common separating planes used in v14.
   for(int i=0;i<80;i++)scan(i,i+1,b,0,true);
   double[][][] saved=new double[81][17][3]; for(int i=0;i<=80;i++){delta[i][b]=previous[i][b];for(int j=0;j<17;j++)saved[i][j]=previous[i][b][j].clone();}
   for(int i=0;i<=80;i++)for(int l=0;l<8;l++)raw[i][l]=scan(i,i,b,l,false);
   for(int j=0;j<17;j++){
    double[][] orig=new double[81][3];
    for(int i=0;i<=80;i++)orig[i]=delta[i][b][j].clone();
    boolean sh=ids[0][b].contains(",S");
    double[][] cap=limits[sh?0:1];
    if(sh&&j==6&&ids[0][b].endsWith("90,S4"))continue;
    double[] v=new double[3];
    int last=!sh&&j<=2&&ids[0][b].endsWith("right135,L2")?49:56;
    for(int iter=0;iter<1300;iter++){
     for(int i=2;i<=last;i++){
      double[] u=delta[i][b][j];double m=0;
      for(double x:u)m+=x*x;
      double target=sh?1.29:1.10;
      if(iter<140&&m>target*target)for(int c=0;c<3;c++)u[c]*=1-.014*(1-target/Math.sqrt(m));
      if(iter<140)for(int c=0;c<3;c++)u[c]=.55*u[c]+.45*orig[i][c]+.221*(delta[i-1][b][j][c]-orig[i-1][c]+delta[i+1][b][j][c]-orig[i+1][c]);
     }
     for(int i=1;i<=last+1;i++)for(int e=0;e<=3;e+=3)for(int order=1;order<=2;order++){
      double bound=cap[i][order]-(i==29&&order==2?.00001:0),m=0,w=0;
      for(int c=0;c<3;c++){
       v[c]=pos(i+1,b,j,c+e)-pos(i,b,j,c+e);
       if(order==2)v[c]+=pos(i-1,b,j,c+e)-pos(i,b,j,c+e);
       m+=v[c]*v[c];
      }
      if(m<=bound*bound)continue;
      for(int h=Math.max(2,i+1-order);h<=Math.min(last,i+1);h++)w+=h==i?order*order:1;
      for(int h=Math.max(2,i+1-order);h<=Math.min(last,i+1);h++)for(int c=0;c<3;c++)
       delta[h][b][j][c]-=(h==i?-order:1)*v[c]*(1-bound/Math.sqrt(m))/w;
     }
     for(int i=2;i<=last;i++){
      double m=0;for(double x:delta[i][b][j])m+=x*x;
      if(m>cap[i][0]*cap[i][0])for(int c=0;c<3;c++)delta[i][b][j][c]*=cap[i][0]/Math.sqrt(m);
     }
     for(int i=2;i<=last;i++)for(int t=i-1;t<=i;t++)for(int k=Math.max(0,j-1);k<=Math.min(15,j);k++){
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
