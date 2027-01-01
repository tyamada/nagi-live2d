import java.nio.file.*;
import java.util.*;
class Temple extends Hair{
 static Map<String,double[]> keys=new HashMap<>();
 static double[] fit;
 static double start,end;
 static void initFit(String v)throws Exception{
  for(String row:Files.readAllLines(Path.of("fit.csv"))){
   String[] a=row.split(",");
   if(a[0].equals(v))keys.put(a[1],Arrays.stream(a,2,10).mapToDouble(Double::parseDouble).toArray());
  }
 }
 static void bind(int i,double y,double tip){
  fit=null;
  if(i!=7&&i!=9)return;
  double[] a=keys.get(pose);
  int offset=i==7?0:4;
  fit=Arrays.copyOfRange(a,offset,offset+4);
  if(Arrays.stream(fit).allMatch(x->x==0)){fit=null;return;}
  if(q==2){
   // Side profiles collapse both temple pairs onto one line. Limit lateral drift.
   double gain=.21+.25*smooth(pitch/.78);
   fit[0]*=gain;fit[1]*=gain;
   fit[2]=Math.max(-.43,fit[2]*1.7);
  }
  if(view==1 && pose.startsWith("bow")){
   double gain=1-.9*smooth((pitch-.46)/.27);
   fit[0]*=gain;fit[1]*=gain;
  }
  if(q==0&&pose.startsWith("turn-")){
   // Keep the temple root and tip in the moving head space.
   int frame=Integer.parseInt(pose.substring(5));
   double active=smooth(Math.min(frame,96-frame)/10.);
   double[] filtered=new double[4];
   for(int j=-3;j<=3;j++){
    double[] neighbor=keys.get(String.format("turn-%03d",Math.max(0,Math.min(96,frame+j))));
    for(int k=0;k<4;k++)filtered[k]+=(4-Math.abs(j))*neighbor[offset+k]/16.;
   }
   for(int k=0;k<4;k++)fit[k]=mix(fit[k],filtered[k],active);
   double across=smooth((Math.abs(yaw)-.10)/.43);
   double slide=(i==9&&yaw>0?-.30:i==7&&yaw<0?.16:0)*across;
   fit[0]=fit[0]*(.34+(i==7?.61*smooth(yaw/.50):0))+slide;fit[1]=fit[1]*.34+slide;
   fit[2]*=.22;fit[3]*=.16;
  }
  start=y;end=tip;
 }
 static double envelope(){
  String[] tag=pose.split("-");
  int f=Integer.parseInt(tag[1]),last=Angle.keys.get(tag[0]).lastKey();
  return smooth(Math.min(f,last-f)/10.);
 }
 static double x(double y){
  double t=(y-start)/(end-start);
  double a=smooth((t-.04)/.49),b=smooth((t-.53)/.47);
  double x=a*fit[0]+b*(fit[1]-fit[0]);
  double w=envelope();
  // Keep the root in place. Distribute the lateral bend earlier along the visible shaft.
  if(q==4){
   double sign=current==7?1:-1;
   double d=smooth(t/.20)*(1-.26*smooth((t-.245)/.31)+.18*smooth((t-.69)/.26));
   x+=sign*w*(2.38+3.74*smooth(pitch/.76))*d;
  }else if(q==1||q==3){
   boolean outer=(q==1?lr(7):lr(9))==current;
   if(outer){
    double early=smooth((t-.015)/.265)*(1-smooth((t-.33)/.43));
    double tail=smooth((t-.69)/.20);
    double lower=q==1?1.55:0;
    double soften=q==1?1-.88*smooth(pitch/.62):1-.6*smooth(pitch/.72);
    double offset=2.55*early-lower*tail;
    if(q==3){
     // Ease the root into the outer profile before it emerges from the crown.
     offset=4.45*smooth(t/.185)*(1-smooth((t-.29)/.31))
       +1.36*smooth((t-.59)/.16)-2.24*smooth((t-.78)/.16);
    }
    x-=flip*w*soften*offset;
   }
  }
  return (1432./320)*x*(view==4?-1:flip);
 }
 static double y(double y){return (1432./320)*(fit[3]-(q==4?1.45*envelope():0))*smooth(((y-start)/(end-start)-.42)/.58);}
}
