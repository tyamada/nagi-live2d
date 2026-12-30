import java.io.*;
import java.util.*;
class Fabric extends Wardrobe {
 public static void main(String[] args)throws Exception {
  Locale.setDefault(Locale.US);
  java.nio.file.Path dir=java.nio.file.Path.of(args[0]);
  for(String l:java.nio.file.Files.readAllLines(dir.resolve("combined/coordinates.csv"))){
   String[] a=l.split(",");if(a[0].equals("front"))rest.put(a[1],convert(a,2));
  }
  frontPalm=r("Rhand").sub(r("Rwrist"));
  String[] names=java.nio.file.Files.readString(java.nio.file.Path.of("names.txt")).strip().split(" ");
  var rows=java.nio.file.Files.readAllLines(java.nio.file.Path.of("input.txt"));
  for(String line:rows){
   String[] f=line.split(" ");
   motion.put(f[0],new V[]{read(f,13+3*Arrays.asList(names).indexOf("Elbow.R")),read(f,13+3*Arrays.asList(names).indexOf("Wrist.R"))});
  }
  try(var out=new PrintWriter("fabric.csv")){
   out.println("pose,point,shift,deltaShift,secondDifference,boneStep,clothStep");
   V[] last=new V[2],vel=new V[2],old=new V[2];
   for(String line:rows){
    String[] a=line.split(" ");id=a[0];
    for(int i=0;i<names.length;i++)raw.put(names[i],read(a,13+3*i));
    if(idle.isEmpty())idle.putAll(raw);
    if(!id.startsWith("explain"))continue;
    solve();
    for(int i=0;i<2;i++){
     String key=i==0?"Relbow":"Rwrist";
     V q=garment(key,i==0?"Elbow.R":"Wrist.R");
     V d=last[i]==null?q.m(0):q.sub(last[i]);
     V step=old[i]==null?q.m(0):n(key).sub(old[i]);
     out.printf("%s,%s,%.5f,%.5f,%.5f,%.5f,%.5f%n",id,key,K*len(q),K*len(d),vel[i]==null?0:K*len(d.sub(vel[i])),K*len(step),K*len(step.add(d)));
     old[i]=n(key);last[i]=q;vel[i]=d;
    }
   }
  }
 }
}
