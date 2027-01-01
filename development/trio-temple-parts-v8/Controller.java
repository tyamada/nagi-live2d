import java.util.*;
import java.nio.file.*;
import static java.lang.Math.*;

// Table columns: effective angle, reveal, skin cover, shadow gain, highlight gain.
class Controller {
 record State(double fade,double cover,double dark,double light,double presence){}
 static double smooth(double t){t=min(1,max(0,t));return t*t*(3-2*t);}
 static final Map<String,List<double[]>> curves=new HashMap<>();
 static void load() throws Exception {
  curves.clear();
  var lines=Files.readAllLines(Path.of("curves.csv"));
  for(String line:lines.subList(1,lines.size())){
   String[] s=line.split(",");
   curves.computeIfAbsent(s[0],k->new ArrayList<>()).add(Arrays.stream(s).skip(1).mapToDouble(Double::parseDouble).toArray());
  }
 }
 static double slope(List<double[]> a,int i,int j){
  if(i==0||i==a.size()-1)return 0;
  double[] p=a.get(i-1),q=a.get(i),r=a.get(i+1);
  double l=(q[j]-p[j])/(q[0]-p[0]),h=(r[j]-q[j])/(r[0]-q[0]);
  return l*h<=0?0:2*l*h/(l+h);
 }
 static double sample(List<double[]> a,double x,int j){
  int i=0;
  while(i+1<a.size()&&a.get(i+1)[0]<x)i++;
  if(i==a.size()-1)return a.get(i)[j];
  double[] p=a.get(i),q=a.get(i+1);
  double dx=q[0]-p[0],t=(x-p[0])/dx;
  return p[j]+(q[j]-p[j])*smooth(t)+dx*t*(1-t)*((1-t)*slope(a,i,j)-t*slope(a,i+1,j));
 }
 // Signed head yaw in degrees, angular velocity in degrees/s, fraction masked by foreground hair.
 static State evaluate(int side,double yaw,double velocity,double occlusion){
  double direction=side==0?1:-1;
  double angle=max(0,direction*yaw), visible=max(0,min(1,1-occlusion));
  double x=angle*(1+.5*visible), out=smooth(.5+direction*velocity/12);
  String name=side==0?"T1":"T2";
  double[] v=new double[4];
  for(int j=1;j<=4;j++){
   double a=sample(curves.get(name+"In"),x,j),b=sample(curves.get(name+"Out"),x,j);
   v[j-1]=a+(b-a)*out;
  }
  double gate=smooth(visible/.025);
  return new State(gate*v[0],gate*v[1],v[2],v[3],gate*smooth(angle/1.14));
 }
}
