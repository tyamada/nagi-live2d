import java.io.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Track extends Hair {
 static PrintWriter log;
 static double[][][] bind=new double[2][17][3];

 static Controller.State[] control=new Controller.State[2];
 static double last;
 static void init()throws Exception{
  log=new PrintWriter("track.csv");
  log.println("pose,strand,yaw,pitch,headX,headY,rootX,rootY,tipX,tipY,boneError,footprint,blocked,skinCandidate,mask,fade,cover");
  for(String line:Files.readAllLines(Path.of("../TempleBone14/poses.csv"))){
   if(!line.startsWith("0,"))continue;
   String[] r=line.split(",");
   double[] p=bind[r[2].equals("T1")?0:1][Integer.parseInt(r[3])];
   for(int i=0;i<3;i++)p[i]=Double.parseDouble(r[i+4]);
  }
 }
 static void measure(String id,BufferedImage im)throws Exception{
  if(log==null)init();
  int frame=Integer.parseInt(id.split("-")[1]);
  boolean turn=id.startsWith("turn-");
  double a=turn?Temple14.yaw[frame]:toDegrees(yaw);
  double speed=turn?Temple14.speed(frame):frame==0?0:30*(a-last);last=a;
  if(!turn&&abs(a)>1e-6)throw new IllegalStateException(id+" "+a);
  int cx=(int)round(592+Mix.hx);
  int[] image=Inspect.buffer(im);
  for(int k=0;k<2;k++){
   int sign=2*k-1;
   double[][] e=PanelsT.e[turn?frame:0][k];
   double[] x=new double[17],y=new double[17];double err=0;
   double prevY=0,prevZ=0;
   for(int i=0;i<=16;i++){
    double[] b=bind[k][i];
    double by=b[1]*cos(pitch)-b[2]*sin(pitch),bz=b[1]*sin(pitch)+b[2]*cos(pitch);
    if(i>0)err=max(err,abs(hypot(by-prevY,bz-prevZ)-hypot(b[1]-bind[k][i-1][1],b[2]-bind[k][i-1][2])));
    prevY=by;prevZ=bz;
    double v=i/16.,arch=pow(sin(PI*v),.63);
    x[i]=592+Mix.hx+.28*.64*((e[i][0]+e[i][2])/2-221)+sign*.72*(50+17*arch);
    y[i]=Mix.hy+226.652+(100+129*v-226.652)*cos(pitch)+.64*b[2]*sin(pitch);
   }
   int total=0,blocked=0,skin=0;
   for(int row=(int)ceil(y[0]);row<y[16];row++){
    int j=0;while(j<15&&y[j+1]<row)j++;
    double t=(row-y[j])/(y[j+1]-y[j]),c=x[j]*(1-t)+x[j+1]*t;
    double w=.64*((1-t)*(e[j][2]-e[j][0])+t*(e[j+1][2]-e[j+1][0]))+(k==0?35:22)*pow(sin(PI*(j+t)/16),.63);
    boolean front=false;
    for(int d=140;d>=1;d--){
     int xx=cx+sign*d,i=row*ww+xx;
     if((bits[i]&16383)!=0)front=true;
     if(abs(xx+.5-c)>w/2)continue;
     total++;
     if(front){blocked++;continue;}
     int n=Render.owner[i]-1;
     if(owner[i]==0&&(n==162||n==163)&&Temple14.skin(image[i])&&j<12)skin++;
    }
   }
   double o=(double)blocked/max(1,total);
   control[k]=Controller.evaluate(k,a,speed,o);
   log.printf(Locale.ROOT,"%s,T%d,%.5f,%.5f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.12f,%d,%d,%d,%.6f,%.6f,%.6f%n",id,k+1,a,toDegrees(pitch),592+Mix.hx,226.652+Mix.hy,x[0],y[0],x[16],y[16],err,total,blocked,skin,o,control[k].fade(),control[k].cover());
  }
  log.flush();
 }
 static void composite(String id,BufferedImage im){
  for(int k=0;k<2;k++)if(control[k].presence()!=0||control[k].fade()!=0||control[k].cover()!=0||PanelsT.draws[k]!=0)throw new IllegalStateException(id);
 }
}
