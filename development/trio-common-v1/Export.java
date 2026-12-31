import java.util.*;
import java.nio.file.*;
import java.io.*;
class Export extends Wardrobe {
 public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.ROOT);
  view=args[1];int idx=Arrays.asList(views).indexOf(view);
  C=Math.cos(idx*Math.PI/4);D=Math.sin(idx*Math.PI/4);
  Map<String,V> front=new HashMap<>();
  for(String row:Files.readAllLines(Path.of(args[0],"combined","coordinates.csv"))){
   String[] a=row.split(",");
   if(a[0].equals(view))rest.put(a[1],convert(a,2));
   if(a[0].equals("front"))front.put(a[1],convert(a,2));
  }
  frontPalm=front.get("Rhand").sub(front.get("Rwrist"));
  var lines=Files.readAllLines(Path.of("input.txt"));
  var names=Files.readString(Path.of("names.txt")).trim().split(" ");
  for(String row:lines){
   String[] t=row.split(" ");
   motion.put(t[0],new V[]{read(t,13+3*Arrays.asList(names).indexOf("Elbow.R")),read(t,13+3*Arrays.asList(names).indexOf("Wrist.R"))});
  }
  fitSequence(lines,names);
  try(var out=new PrintWriter(view+".csv")){
   for(String line:lines){
    String[] a=line.split(" ");id=a[0];int f=Integer.parseInt(id.split("-")[1]);
    open=Double.parseDouble(a[2]);blink=Double.parseDouble(a[3]);hx=read(a,4);hy=read(a,7);hz=read(a,10);
    wave=id.startsWith("wave")?ease(f,31,40,53,63):0;reach=id.startsWith("explain")?ease(f,17,24,26,33):0;
    for(int i=0;i<names.length;i++)raw.put(names[i],read(a,13+3*i));
    if(idle.isEmpty())idle.putAll(raw);
    solve();
    for(String k:rest.keySet()){
     V p=n(k);out.println(id+","+k+","+p.x()+","+p.y()+","+p.z());
    }
   }
  }
 }
}
