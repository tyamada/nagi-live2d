import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;

class Tips {
 static final int S=8,W=48*S,H=48*S;
 static final double[][] e=new double[49][4];
 static final String dir="audit-v46/";
 // Shared knots keep the two outlines from crossing. Offset x=544, y=500.
 static double[] knots={500.5,506.5,512.5,518.5,522.5,526.5,531,536,542,548};
 static double[][] bounds={
 e[0],e[6],e[12],{562,575,575.5,576},{563,574,574.95,575.55},
 {562,572,572.5,573},{565,575,578,578},{565,572,578,578},{561,564,578,578},{557,557,578,578}};
 static double sample(int c,double y){
  y=max(500.5,y);
  int k=0;while(y>knots[k+1])k++;
  double t=(y-knots[k])/(knots[k+1]-knots[k]);
  double a=bounds[k][c],b=bounds[k+1][c];
  double d=(b-bounds[max(0,k-1)][c])*.5,f=(bounds[min(k+2,knots.length-1)][c]-a)*.5;
  return a+(b-a)*t*t*(3-2*t)+t*(1-t)*((1-t)*d-t*f);
 }
 public static void main(String[] args)throws Exception{
  for(String l:Files.readAllLines(Path.of(dir+"edge.csv"))){
   String[] z=l.split(",");
   if(!z[0].equals("46")||!z[1].equals("right90"))continue;
   int n=Integer.parseInt(z[3])-500,i=z[2].equals("L1")?0:2;
   e[n][i]=Double.parseDouble(z[4]);e[n][i+1]=Double.parseDouble(z[5]);
  }
  e[48]=new double[]{557,557,578,578};
  try(var out=new PrintWriter(dir+"tips8.csv")){
   out.println("view,row8,y,mainWidth8,gap8,fineWidth8,mainOuter8,pairOuter8");
   for(int side=0;side<2;side++){
    String view=side==0?"right90":"left90";
    BufferedImage[] imgs=new BufferedImage[3];
    for(int i=0;i<3;i++)imgs[i]=new BufferedImage(W,H,2);
    int[] prev=null;
    for(int row=0;row<H;row++){
     double y=500+(row+.5)/S;
     int[] x=new int[4];
     for(int j=0;j<4;j++)x[j]=(int)round((sample(j,y)-544)*S);
     x[1]=max(x[1],x[0]+1); if(y<531)x[3]=max(x[3],x[2]+2); if(y>=531)x[2]=x[3]=x[1];
     if(y>=514.5&&x[1]<=x[0]||x[2]<x[1]||x[3]<x[2])throw new Error("bounds "+y);
     if(y>=514.5&&y<531&&(x[2]==x[1]||x[2]==x[3]))throw new Error("gap "+y);
     if(prev!=null)for(int i=0;i<(y<531?4:2);i+=2)
      if(x[i+1]<prev[i]||x[i]>prev[i+1])throw new Error("break "+row);
     prev=x;
     for(int j=0;j<2;j++){
      int a=x[2*j],b=x[2*j+1];
      Color base=Color.decode((side==0?new String[]{"#5245BD","#9084EA"}:new String[]{"#5565DD","#A058C7"})[j]);
      for(int u=a;u<b;u++){
       double t=(u-a+.5)/(b-a);
       Color color=(min(u-a,b-1-u)<min(3,(b-a)/4))?new Color(36,31,68):t<.20?base.darker():t>.65&&t<.78?base.brighter():base;
       for(int id:new int[]{j,2})imgs[id].setRGB(side==0?u:W-1-u,row,color.getRGB());
      }
     }
     out.println(view+","+row+","+y+","+(x[1]-x[0])+","+(x[2]-x[1])+","+(x[3]-x[2])+","+x[1]+","+max(x[1],x[3]));
    }
    for(int j=0;j<3;j++)ImageIO.write(imgs[j],"png",new File(dir+view+"-"+new String[]{"main","fine","pair"}[j]+"-8x.png"));
   }
  }
 }
}