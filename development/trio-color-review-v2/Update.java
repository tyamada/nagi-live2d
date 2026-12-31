import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Update extends Wardrobe{
 static Map<String,TreeMap<Integer,double[]>> trends=new HashMap<>();
 static Map<String,double[][][]> bones=new HashMap<>();
 static double[] get(String id){
  var a=id.split("-");var t=trends.get(a[0]);int f=Integer.parseInt(a[1]);
  var l=t.floorEntry(f);var r=t.ceilingEntry(f);double[] out=l.getValue().clone();
  if(l!=r&&l.getKey().intValue()!=r.getKey().intValue())for(int i=0;i<out.length;i++)out[i]+=(r.getValue()[i]-out[i])*(f-l.getKey())/(r.getKey()-l.getKey());
  return out;
 }
 static void init(String v)throws Exception{
  for(String line:Files.readAllLines(Path.of("guides.txt"))){
   var a=line.split(" ");if(!v.equals(a[0])||a[1].equals("idle"))continue;
   String[] k=a[1].split("-");trends.computeIfAbsent(k[0],z->new TreeMap<>()).put(Integer.parseInt(k[1]),Arrays.stream(a,2,19).mapToDouble(Double::parseDouble).toArray());
  }
  for(var e:Angle.keys.entrySet()){
   var t=trends.get(e.getKey());t.put(0,new double[17]);t.put(e.getValue().lastKey(),new double[17]);
  }
  for(String line:Files.readAllLines(Path.of("nodes.txt"))){
   var a=line.split(" ");if(!v.equals(a[0]))continue;
   var z=bones.computeIfAbsent(a[1],k->new double[24][17][]);
   z[13+Integer.parseInt(a[2].substring(1))][Integer.parseInt(a[3])]=Arrays.stream(a,4,7).mapToDouble(Double::parseDouble).toArray();
  }
  for(String label:new TreeSet<>(bones.keySet())){
   if(label.equals("idle"))continue;
   String[] pair=label.split("-");var map=Angle.keys.get(pair[0]);int f=Integer.parseInt(pair[1]);
   if(map.containsKey(f)||map.floorKey(f)==null||map.ceilingKey(f)==null)continue;
   var lo=map.floorEntry(f);var hi=map.ceilingEntry(f);var z=lo.getValue().clone();
   for(int i=0;i<z.length;i++)z[i]+=(hi.getValue()[i]-z[i])*(f-lo.getKey())/(hi.getKey()-lo.getKey());
   map.put(f,z);
  }
  for(var e:Angle.keys.entrySet())for(var f:e.getValue().entrySet()){
   String key=e.getKey()+String.format("-%03d",f.getKey());var pts=bones.get(key);if(pts==null)continue;
   var z=f.getValue();
   for(int i=14;i<24;i++)for(int j=0;j<=16;j++)if(pts[i][j]!=null){
    int off=23+8*(17*i+j);
    for(int k=0;k<3;k++)z[off+2+k]=pts[i][j][k];
   }
  }
 }
 static void strands(String name){
  var a=get(name);
  for(int i=0;i<24;i++){
   int k=i<6?0:i<10?3:i<14?6:9;
   double scale=k==3&&view.endsWith("135")?1.05:.46;
   for(int j=1;j<=16;j++){
    double t=j/16.,w=t*t*(3-2*t);
    Angle.move[i][j][0]+=w*max(-6,min(6,a[k]*1.3));
    Angle.move[i][j][1]+=w*max(-13,min(13,(a[k+1]-.65*a[1])*scale));
   }
  }
 }
 static V orient(V old,double x,double y,double blend,double sign){
  var screen=X.add(Y).u();var ray=Y.sub(X).u();
  double l=len(old),u=x*.515,v=-y*.515,h=hypot(u,v),s=min(1,.975*l/max(.001,h));
  double depth=copySign(sqrt(max(0,l*l-s*s*h*h)),sign);
  var dst=screen.m(u*s).add(Z.m(v*s)).add(ray.m(depth));
  return old.m(1-blend).add(dst.m(blend)).u().m(l);
 }
 static double size(int i){
  int f=Integer.parseInt(id.substring(id.indexOf('-')+1));String m=id.split("-")[0];
  var t=trends.get(m);double a=0;
  for(int j=-3;j<=3;j++)a+=get(m+"-"+max(0,min(t.lastKey(),f+j)))[12+i]*(4-abs(j))/16;
  return 1+min(1,min(f,t.lastKey()-f)/6.)*max(-.035,min(.035,.16*a));
 }
 static V from,to;
 static void adjust(){
  from=to=null;
  if(!id.startsWith("wave-"))return;
  int f=Integer.parseInt(id.substring(5));if(f<32||f>60)return;
  double[] key=path.get(f);if(key==null)return;
  double[] p=key.clone();for(int j=0;j<6;j++)p[j]=.5*key[j]+.25*(path.getOrDefault(f-1,key)[j]+path.getOrDefault(f+1,key)[j]);
  var a=n("Rshoulder");var b=n("Relbow");var c=n("Rwrist");var h=n("Rhand");
  double w=min(1,min((f-31)/5.,(61-f)/5.));
  V u=b.sub(a),v=c.sub(b),nu=orient(u,p[0]-110,p[1]-63,.82*w,1),nv=orient(v,p[2]-p[0],p[3]-p[1],.87*w,-1);
  from=h.sub(c);to=orient(from,p[4]-p[2],p[5]-p[3],.83*w,-1);
  for(String joint:new String[]{"Relbow","Rsleeve","Rbend"})pose.put(joint,a.add(rot(u,nu,n(joint).sub(a))));
  for(String joint:new String[]{"Rforearm","Rcuff","Redge","Rwrist"})pose.put(joint,a.add(nu).add(rot(v,nv,n(joint).sub(b))));
  pose.put("Rhand",n("Rwrist").add(to));
 }
 static Map<Integer,double[]> path=new HashMap<>();
 static V fingers(V p){return from==null?p:rot(from,to,p);}
}
