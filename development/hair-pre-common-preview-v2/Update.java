import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
class Update { static String view;
 static Map<String,TreeMap<Integer,double[]>> trends=new HashMap<>();
 static Map<String,double[][][]> bones=new HashMap<>();
 static double[] get(String id){
  var a=id.split("-");var t=trends.get(a[0]);int f=Integer.parseInt(a[1]);
  var l=t.floorEntry(f);var r=t.ceilingEntry(f);double[] out=l.getValue().clone();
  if(l!=r&&l.getKey().intValue()!=r.getKey().intValue())for(int i=0;i<out.length;i++)out[i]+=(r.getValue()[i]-out[i])*(f-l.getKey())/(r.getKey()-l.getKey());
  return out;
 }
 static void init(String v)throws Exception{view=v;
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
  var a=Response.filtered(name);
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
}
