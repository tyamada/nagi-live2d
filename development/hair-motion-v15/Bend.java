import java.io.*;import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Bend {
 static double[] dh=new double[162];static double[][] bound=new double[162][143];
 static int W=9,N=18*W;
 static double[][][] plane=new double[81][8][429];
 static double[][] x=new double[81][N],h=new double[81][N],z=new double[81][N];
 static double[] cap=new double[N],offset=new double[N],c=new double[81],s=new double[81];
 static double[] prev=new double[N],dx=new double[N],blend={0,.42,.78,1,1,.8,.44,0};
 static String[] vs="front left45 left90 left135 back right135 right90 right45".split(" ");
 static double test(int t,int l,int part,int j,boolean fit){
  double[] a=plane[t][part],b=plane[l][part];
  double best=1e10;int id=-1;
  for(int k=0;k<a.length;k+=3){
   double u=a[k],v=a[k+1],score=-1e9;
   for(int m=0;m<4;m++){
    int n=j+(m&1)+(m>>1)*W;
    double val=max(a[k+2]-u*x[t][n]-v*h[t][n]-z[t][n],b[k+2]-u*x[l][n]-v*h[l][n]-z[l][n]);

    score=max(score,val-offset[n]);
    if(score>=best)break;
   }
   if(score<best){best=score;id=k;}
   if(best< -2)break;
  }
  if(id<0)throw new AssertionError("no plane "+t+" "+part+" "+j);
  if(fit){
   double u=a[id],v=a[id+1];
   for(int m=0;m<4;m++){
    int n=j+(m&1)+(m>>1)*W;
    double val=max(a[id+2]-u*x[t][n]-v*h[t][n]-z[t][n],b[id+2]-u*x[l][n]-v*h[l][n]-z[l][n]);
    bound[n][id/3]=max(bound[n][id/3],val);
   }
  }
  return -best;
 }
 public static void main(String[] args)throws Exception{
  boolean fit=args.length==1;
  var prior=new Scanner(java.nio.file.Path.of(args[0],"hair-motion-v14","curve.csv"));prior.nextLine();
  Match.init(args[0]);
  var f=new DataInputStream(new BufferedInputStream(new FileInputStream("input.bin")));
  for(int i=0;i<=80;i++){
   for(var a:plane[i])for(int k=0;k<a.length;k++)a[k]=f.readDouble();
   c[i]=f.readDouble();s[i]=f.readDouble();
  }
  PrintWriter out=null;
  Scanner in=null;
  if(fit){out=new PrintWriter("curve.csv");out.println("view,bone,station,column,v14cm,v15cm,dxCm,dhCm");}
  else {in=new Scanner(new File("curve.csv"));in.nextLine();out=new PrintWriter("verify.csv");out.println("view,bone,frame,next,head,neck,earR,upperR,lowerR,earL,upperL,lowerL,maxStepPx,maxAccPx");}
  for(String view:vs)for(int bone=1;bone<=10;bone++){
   String key=view+",B"+bone+",";
   Arrays.fill(offset,0);
   for(int j=0;j<18;j++)Arrays.fill(cap,j*W,j*W+W,f.readDouble());
   for(int n=0;n<N;n++){
    Arrays.fill(bound[n],-1e6);
    String line=prior.nextLine();
    String id=key+(n/W)+","+(n%W)+",";
    if(!line.startsWith(id))throw new AssertionError();
    prev[n]=offset[n]=Double.parseDouble(line.split(",")[5]);dx[n]=Double.parseDouble(line.split(",")[6]);dh[n]=Double.parseDouble(line.split(",")[7]);
    if(!fit){
     String raw=in.nextLine();if(!raw.startsWith(id))throw new AssertionError();
     var a=raw.split(",");offset[n]=Double.parseDouble(a[5]);dx[n]=Double.parseDouble(a[6]);dh[n]=Double.parseDouble(a[7]);
    }
   }
   for(int i=0;i<=80;i++)for(int j=0;j<18;j++){
    double X=f.readDouble(),H=f.readDouble(),Z=f.readDouble(),w=f.readDouble();
    for(int r=0;r<W;r++){
     int n=j*W+r;x[i][n]=X+w*(r/4.-1)+dx[n];h[i][n]=H+dh[n];z[i][n]=Z;
    }
   }
   for(int t=0;t<=80;t++)for(int l=t+(fit?1:0);l<=min(80,t+1);l++){
    if(!fit)out.print(key+t+","+l);
    for(int p=0;p<8;p++){
     double lo=999;
     for(int j=0;j<N-W;j++)if(j%W<8)lo=min(lo,test(t,l,p,j,fit));
     if(!fit){if(!(lo>0))throw new AssertionError();out.print(","+lo);}
    }
    if(!fit){
     double m=0;
     if(t!=l||t>0&&t<80)for(int j=0;j<N;j++)for(double face:new double[]{-.2,.2}){
      double X=0,Y=0,Z=0;
      for(int i=t-(t==l?1:0);i<=t+1;i++){
       double w=i==t?(t==l?-2:-1):1,r=z[i][j]+offset[j]+face;
       X+=w*x[i][j];Y+=w*(h[i][j]*c[i]-r*s[i]);Z+=w*(h[i][j]*s[i]+r*c[i]);
      }
      m=max(m,sqrt(X*X+Y*Y+Z*Z)*1442/169);
     }
     out.println(t!=l?","+m+",":t>0&&t<80?",,"+m:",,");
    }
   }
   if(fit){
    Match.run(view,bone);
    if(view.equals("left90")&&bone==2||view.equals("right90")&&bone==9)
     for(int n=8*W;n<12*W;n++)offset[n]+=n/W==8||n/W==11?.065:.13;
    for(int n=0;n<N;n++)out.println(key+(n/W)+","+(n%W)+","+prev[n]+","+offset[n]+","+dx[n]+","+dh[n]);
   }
  }
  out.close();f.close();
 }
}
class Match extends Bend{

  static Map<String,double[][]> all=new TreeMap<>();static Map<String,int[][]> scan=new HashMap<>();
  static Map<String,Double> target=new HashMap<>();static void init(String dir)throws Exception{
  for(String line:Files.readAllLines(Path.of("refsections.txt"))){
   String[] a=line.split(" ");String key=a[1]+"/"+a[0]+a[2];
   var block=all.computeIfAbsent(key,y->new double[18][54]);
   for(int n=0;n<54;n++)block[Integer.parseInt(a[3])][n]=Double.parseDouble(a[n+4]);
  }
  for(String line:Files.readAllLines(Path.of("refscan.txt"))){
   String[] a=line.split(" ");String key=a[1]+"/"+a[0]+a[2];
   var row=scan.computeIfAbsent(key,y->new int[1000][2])[Integer.parseInt(a[3])];
   row[0]=Integer.parseInt(a[4]);row[1]=Integer.parseInt(a[5]);
  }


 for(String l:Files.readAllLines(Path.of(dir,"hair-motion-v14","outline.csv")).subList(1,401)){
 var p=l.split(",");if(Double.parseDouble(p[7])>Double.parseDouble(p[6]))target.put(p[1]+"/"+p[0]+p[2],Double.parseDouble(p[6]));
 }
 }
 static double[] P,dd=new double[N],zz=new double[N],hh=new double[N];
 static double[][] base=new double[5][3];
 static String view; static int bone;static boolean side,left;
 static double cost(boolean start){
 double sum=0;
 for(int j=1;j<=6;j++)for(int r=0;r<9;r++){
 int i=j*5,n=j*9+r;double f=r/4.-1;
 dd[n]=P[i]+f*P[i+1];hh[n]=P[i+2];
 double want=prev[n]+P[i+3]+f*P[i+4],q=want;
 for(int k=0;k<143;k++)if(bound[n][k]>-1000)q=max(q,bound[n][k]-plane[0][0][3*k]*dd[n]-plane[0][0][3*k+1]*hh[n]+.0119999999);
 zz[n]=q-prev[n];sum+=.005*pow(q-want,2);
 if(!left)for(int t:new int[]{32,39})for(double fz:new double[]{-.2,.2}){
 double X=0,Y=0,Z=0;
 for(int k=t==32?t:t-1;k<=t+1;k++){
 double w=k==t?(t==32?-1:-2):1,R=z[k][n]+q+fz,H=h[k][n]+hh[n];
 X+=w*x[k][n];Y+=w*(H*c[k]-R*s[k]);Z+=w*(H*s[k]+R*c[k]);
 }
 sum+=2000*max(0,sqrt(X*X+Y*Y+Z*Z)*1442/169-(t==32?25.035486:5.7129936));
 }
 if(left)sum+=2*pow(max(0,q-4.1),2)+pow(max(0,hypot(q,dx[n]+dd[n])-5),2);
 }
 for(int j=5;j<35;j++)sum+=(side?.18:.08)*pow(P[j]*2-P[j-5]-P[j+5],2)+.03*P[j]*P[j];
 double ang=Arrays.asList(vs).indexOf(view)*PI/4;
 int l=-1;
 for(int frame:new int[]{16,28,40,56,64}){
 l++;String key=view+"/bow-0"+frame+"B"+(side?11-bone:bone);
 var ref=scan.get(key);var grid=all.get(key);
 int rows=0;double e=0,w=0,mid=0;
     double[] L=new double[1000],R=new double[1000];Arrays.fill(L,9999);
     double[][] X=new double[8][9],Y=new double[8][9];
     for(int j=0;j<=7;j++)for(int n=0;n<9;n++){
      int p=6*n+3;var a=grid[j];
      int t=j*9+n;double K=1442./169;
 X[j][n]=a[p]+K*(dd[t]*cos(ang)-sin(ang)*(s[frame]*hh[t]+c[frame]*zz[t]));Y[j][n]=a[p+1]+K*(c[frame]*hh[t]-s[frame]*zz[t]);
      for(int d=0;d<2;d++){
       int i=j-d,k=n-1+d;if(i<0||k<0)continue;
       double y0=Y[i][k],y1=Y[j][n],x0=X[i][k],x1=X[j][n];
       for(int y=(int)ceil(min(y0,y1)-.5);y+.5<max(y0,y1);y++){
        double x=x0+(x1-x0)*(y+.5-y0)/(y1-y0);L[y]=min(L[y],x);R[y]=max(R[y],x);
       }
      }
     }
     for(int y=0;y<1000;y++)if(ref[y][1]!=0&&L[y]<9999){
      double a=L[y]-ref[y][0],b=R[y]-ref[y][1];e+=.5*(abs(a)+abs(b));mid+=.5*abs(a+b);w+=abs(a-b);rows++;
     }


 e/=rows;w/=rows;mid/=rows;
 if(start)base[l]=new double[]{e,w,mid};
 var b=base[l];
 sum+=e*(frame==56?5:1)+.32*w+mid+100*(max(0,e-b[0])+max(0,w-b[1])+max(0,mid-b[2]))+20*max(0,mid-target.getOrDefault(key,999.)+.015);
 }
 return sum;
 }
 static void run(String v,int b){
 view=v;bone=b;side=v.endsWith("90");left=v.equals("left90");
 if(!v.equals("right45")||b!=6)return;
 P=new double[40];double best=cost(true);
 double[] limit=side?new double[]{1,.12,.85,1.55,1.25}:new double[]{2.8,.48,.85,1.5,.5};
 for(double step:new double[]{.4,.2,.1,.05,.025,.0125,.00625})for(int pass=0;pass<4;pass++){
 double old=best;
 for(int i=5;i<35;i++){
 double val=P[i],pick=val;
 for(int sign:new int[]{-1,1}){
 P[i]=val+sign*step;if(abs(P[i])>limit[i%5])continue;
 double u=cost(false);if(u<best){pick=P[i];best=u;}
 }P[i]=pick;
 }if(best==old)break;
 }
 cost(false);System.out.println(v+" B"+b+" "+best);
 for(int n=9;n<63;n++){offset[n]+=zz[n];dx[n]+=dd[n];dh[n]=hh[n];}
 }
}
