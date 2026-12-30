import java.io.*;
import java.util.*;
class Surface {
 static double[][] n=new double[320][11],p=new double[17][6],delta=new double[17][3];
 static double scan(int part,boolean fix){
  double low=1e5;
  for(int j=0;j<16;j++){
   double best=-1e6;double[] normal=null;
   for(double[] u:n){
    double a=1e5;
    for(int k=j;k<=j+1;k++){
     double[] q=p[k],d=delta[k];
     double b=d[0]*u[0]+d[1]*u[1]+d[2]*u[2]-u[3+part];
     a=Math.min(a,b+Math.min(q[0]*u[0]+q[1]*u[1]+q[2]*u[2],q[3]*u[0]+q[4]*u[1]+q[5]*u[2]));
    }
    if(a>best){best=a;normal=u;}
   }
   low=Math.min(best,low);
   if(fix&&best<.04)for(int k=j;k<=j+1;k++){
      double[] q=p[k],d=delta[k],u=normal;
      double gap=d[0]*u[0]+d[1]*u[1]+d[2]*u[2]-u[3+part]+Math.min(q[0]*u[0]+q[1]*u[1]+q[2]*u[2],q[3]*u[0]+q[4]*u[1]+q[5]*u[2]);
      for(int l=0;l<3;l++)d[l]+=Math.max(0,.04-gap)*normal[l];
     }
  }
  return low;
 }
 static double[] read(BufferedReader f)throws Exception{return Arrays.stream(f.readLine().split(" ")).mapToDouble(Double::parseDouble).toArray();}
 public static void main(String[] args)throws Exception{
  try(var f=new BufferedReader(new FileReader("planes.txt"));var out=new PrintWriter("contact.csv");var surf=new PrintWriter("ribbons.csv")){
   out.print("frame,view,lock");for(String label:new String[]{"before","after"})for(String k:"head earR earL neck shoulderR shoulderL trunk waist".split(" "))out.print(","+label+"_"+k+"_mm");
   out.println(",maxShiftMm");surf.println("frame,view,lock,node,dxCm,dyCm,dzCm,x1,y1,z1,x2,y2,z2");
   for(int i=0;i<5;i++){
    for(int l=0;l<n.length;l++)n[l]=read(f);
    for(int b=0;b<64;b++){
     String id=f.readLine().replace(" ",",");out.print(id);
     for(int j=0;j<17;j++){p[j]=read(f);delta[j]=new double[3];}
     for(int l=0;l<8;l++)out.print(","+10*scan(l,false));
     for(int a=0;a<32;a++){
      if(a<12)for(int j=1;j<16;j++)for(int l=0;l<3;l++)delta[j][l]=delta[j][l]*.6+.2*(delta[j-1][l]+delta[j+1][l]);
      double m=1e3;
      for(int l=0;l<8;l++)m=Math.min(m,scan(l,true));
      if(a>=12&&m>.039)break;
     }
     for(int l=0;l<8;l++)out.print(","+10*scan(l,false));
     double max=0;
     for(int j=0;j<17;j++){
      surf.print(id+","+j);double m=0;for(double x:delta[j]){surf.print(","+x);m+=x*x;}
      for(int l=0;l<6;l++)surf.print(","+(p[j][l]+delta[j][l%3]));surf.println();max=Math.max(max,Math.sqrt(m));
     }
     out.println(","+10*max);
    }
   }
  }
 }
}
