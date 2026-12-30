import java.io.*;
import java.util.*;
import static java.lang.Math.*;
class Bend {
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
    if(fit && val+.012>cap[n]){score=1e11;break;}
    score=max(score,val-offset[n]);
    if(score>=best)break;
   }
   if(score<best){best=score;id=k;}
   if(best<-.08)break;
  }
  if(id<0)throw new AssertionError("no plane "+t+" "+part+" "+j);
  if(fit && best>-.012){
   double u=a[id],v=a[id+1];
   for(int m=0;m<4;m++){
    int n=j+(m&1)+(m>>1)*W;
    double val=max(a[id+2]-u*x[t][n]-v*h[t][n]-z[t][n],b[id+2]-u*x[l][n]-v*h[l][n]-z[l][n]);
    offset[n]=max(offset[n],val+.012);
   }
  }
  return -best;
 }
 public static void main(String[] args)throws Exception{
  boolean fit=args.length==1;
  var prior=new Scanner(java.nio.file.Path.of(args[0],"hair-motion-v12","curve.csv"));prior.nextLine();
  var weights=new HashMap<String,double[]>();
  for(String line:java.nio.file.Files.readAllLines(java.nio.file.Path.of("adjust.csv"))){
   var p=line.split(",");weights.put(p[0]+","+p[1]+",",new double[]{Double.parseDouble(p[2]),Double.parseDouble(p[3])});
  }
  var f=new DataInputStream(new BufferedInputStream(new FileInputStream("input.bin")));
  for(int i=0;i<=80;i++){
   for(var a:plane[i])for(int k=0;k<a.length;k++)a[k]=f.readDouble();
   c[i]=f.readDouble();s[i]=f.readDouble();
  }
  PrintWriter out=null;
  Scanner in=null;
  if(fit){out=new PrintWriter("curve.csv");out.println("view,bone,station,column,v12cm,v13cm,dxCm");}
  else {in=new Scanner(new File("curve.csv"));in.nextLine();out=new PrintWriter("verify.csv");out.println("view,bone,frame,next,head,neck,earR,upperR,lowerR,earL,upperL,lowerL,maxStepPx,maxAccPx");}
  for(String view:vs)for(int bone=1;bone<=10;bone++){
   String key=view+",B"+bone+",";
   Arrays.fill(offset,0);
   for(int j=0;j<18;j++)Arrays.fill(cap,j*W,j*W+W,f.readDouble());
   boolean side=view.endsWith("90")&&(bone<=2||bone>=9);
   for(int n=0;n<N;n++){
    int j=n/W;String line=prior.nextLine();
    if(!line.startsWith(key+j+","+(n%W)+","))throw new AssertionError();
    prev[n]=Double.parseDouble(line.split(",")[5]);offset[n]=prev[n];dx[n]=0;
    if(j>0&&j<=6&&(side||weights.containsKey(key))){
     if(side){
      dx[n]=(bone<5?-1:1)*(bone==1||bone==10?((bone==10)==view.equals("left90")?1.05:1.95):1.8)*blend[j];
      offset[n]=0;
     }else{
      var u=weights.get(key);dx[n]=blend[j]*(u[0]+u[1]*(n%W/4.-1));
     }
     cap[n]=8;
    }else cap[n]=prev[n];
   }
   for(int i=0;i<=80;i++)for(int j=0;j<18;j++){
    double X=f.readDouble(),H=f.readDouble(),Z=f.readDouble(),w=f.readDouble();
    for(int r=0;r<W;r++){
     int n=j*W+r;x[i][n]=X+w*(r/4.-1)+dx[n];h[i][n]=H;z[i][n]=Z;
    }
   }
   if(!fit){
    for(int n=0;n<N;n++){
     String line=in.nextLine();
     if(!line.startsWith(key+(n/W)+","+(n%W)+","))throw new AssertionError();
     offset[n]=Double.parseDouble(line.split(",")[5]);
     if(Double.parseDouble(line.split(",")[6])!=dx[n])throw new AssertionError();
     if(offset[n]<0||offset[n]>cap[n]+1e-9)throw new AssertionError();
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
    for(int pass=0;pass<(side?5:0);pass++){
     double[] a=offset.clone();
     for(int n=W;n<N-W;n++){
      double adj=(a[n-W]+a[n+W]+2*a[n])/4;
      if(n%W>0&&n%W<8)adj=.4*adj+.3*(a[n-1]+a[n+1]);
      offset[n]=min(cap[n],max(adj,a[n]));
     }
    }
    if(side&&(bone==2||bone==9))for(int n=0;n<7*W;n++){
     double t=bone==2?n%W/8.:1-n%W/8.;
     offset[n]+=blend[n/W]*(bone==9?(view.equals("right90")?.57:.52):.28)*(1-t)*(1-t);
    }
    for(int n=0;n<N;n++)out.println(key+(n/W)+","+(n%W)+","+prev[n]+","+offset[n]+","+dx[n]);
   }
  }
  out.close();f.close();
 }
}
