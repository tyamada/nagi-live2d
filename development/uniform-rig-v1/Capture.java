import java.util.*;
import java.nio.file.*;
import java.io.*;
class Capture extends Wardrobe {
 public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.ROOT);
  view="front"; C=1; D=0;
  for(String row:Files.readAllLines(Path.of(args[0],"combined","coordinates.csv"))){
   String[] t=row.split(",");
   if(t[0].equals(view))rest.put(t[1],convert(t,2));
  }
  frontPalm=r("Rhand").sub(r("Rwrist"));
  var lines=Files.readAllLines(Path.of("input.txt"));
  var names=Files.readString(Path.of("names.txt")).trim().split(" ");
  for(String row:lines){
   String[] t=row.split(" ");
   V[] arm=new V[2];
   for(int j=0;j<2;j++)arm[j]=read(t,13+3*Arrays.asList(names).indexOf(j==0?"Elbow.R":"Wrist.R"));
   motion.put(t[0],arm);
  }
  fitSequence(lines,names);
  try(var out=new PrintWriter("track.csv")){
   for(String row:lines){
    String[] t=row.split(" ");id=t[0];
    for(int j=0;j<names.length;j++)raw.put(names[j],read(t,13+j*3));
    solve();
    V a=new V(0,0,0),b=a;
    if(id.startsWith("explain")){a=garment("Relbow","Elbow.R");b=garment("Rwrist","Wrist.R");}
    for(String key:rest.keySet()){
     V v=n(key),q=proj(v);
     V slide=switch(key){case "Rbend" -> a;case "Rforearm" -> a.add(b).m(.5);case "Rcuff","Redge" -> b;default -> new V(0,0,0);};
     out.printf("%s,%s,%.9f,%.9f,%.9f,%.8f,%.8f%n",id,key,q.x(),q.y(),-v.y()*K,slide.x()*scale,-slide.z()*scale);
    }
   }
  }
 }
}
