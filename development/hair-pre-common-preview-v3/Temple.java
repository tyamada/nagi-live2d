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
  start=y;end=tip;
 }
 static double x(double y){
  double t=(y-start)/(end-start);
  double a=smooth((t-.04)/.49),b=smooth((t-.53)/.47);
  return (1432./320)*(a*fit[0]+b*(fit[1]-fit[0]))*(view==4?-1:flip);
 }
 static double y(double y){return (1432./320)*fit[3]*smooth(((y-start)/(end-start)-.42)/.58);}
}
