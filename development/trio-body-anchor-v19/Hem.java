import java.util.*;
import java.io.*;
import java.nio.file.*;
import static java.lang.Math.*;
import javax.imageio.*;
class Hem extends Wardrobe {
 static double[] measure(){
  group=1;V lo=null,hi=null;
  for(int i=0;i<16;i++){
   var v=cut(proj(pleat(i,3)),colors[i]);
   if(lo==null||v.x()<lo.x())lo=v;
   if(hi==null||v.x()>hi.x())hi=v;
  }
  return new double[]{toDegrees(atan2(D*(hi.y()-lo.y()),hi.x()-lo.x())),hi.x()-lo.x()};
 }
 public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.US);ImageIO.setUseCache(false);
  Path dir=Path.of(args[0]);view=args[1];int idx=Arrays.asList(views).indexOf(view);
  C=cos(idx*PI/4);D=sin(idx*PI/4);
  for(String l:Files.readAllLines(dir.resolve("combined/coordinates.csv"))){String[] a=l.split(",");if(a[0].equals(view))rest.put(a[1],convert(a,2));}
  for(String l:Files.readAllLines(dir.resolve("bones.csv")))if(!l.startsWith("parent"))links.add(l.split(","));
  Map<String,V> front=new HashMap<>();
  for(String l:Files.readAllLines(dir.resolve("combined/coordinates.csv"))){String[] a=l.split(",");if(a[0].equals("front"))front.put(a[1],convert(a,2));}
  frontPalm=front.get("Rhand").sub(front.get("Rwrist"));
  cloth=new PrintWriter(Writer.nullWriter());
  boots(dir.resolve("combined"),view);
  String[] names=Files.readString(Path.of("names.txt")).strip().split(" ");
  Map<String,V> prev=null,vel=new HashMap<>();
  var input=Files.readAllLines(Path.of("input.txt"));
  for(String line:input){
   String[] f=line.split(" ");
   motion.put(f[0],new V[]{read(f,13+3*Arrays.asList(names).indexOf("Elbow.R")),read(f,13+3*Arrays.asList(names).indexOf("Wrist.R"))});
  }
  fitSequence(input,names);
  Follow.load(Path.of(args[2]));
  var report=new PrintWriter(view+"-hem.csv");report.println("pose,view,unadjustedAngle,angle19,unadjustedWidth,width19,earX,earY,shoulderX,shoulderY,lead");

  for(String line:input){
   String[] a=line.split(" ");id=a[0];int frame=Integer.parseInt(id.split("-")[1]);
   boolean draw=a[1].equals("1")&&(args.length==2||Arrays.asList(args).contains(id));
   open=Double.parseDouble(a[2]);blink=Double.parseDouble(a[3]);hx=read(a,4);hy=read(a,7);hz=read(a,10);
   wave=id.startsWith("wave")?ease(frame,31,40,53,63):0;reach=id.startsWith("explain")?ease(frame,17,24,26,33):0;
   for(int i=0;i<names.length;i++)raw.put(names[i],read(a,13+3*i));
   if(idle.isEmpty())idle.putAll(raw);
   if(frame==0){prev=null;vel.clear();}

   solve();
   Follow.use(id);
   double err=0;
   for(String[] l:links)err=max(err,abs(len(n(l[0]).sub(n(l[1])))*K-Double.parseDouble(l[3])));
   double hem=len(n("shirtHem").sub(n("tuck")))*K;
   if(err>1e-6||abs(hem-140)>1e-6)throw new AssertionError(id);

   if(id.startsWith("bow-")){
    Bow.lead=Bow.b=0;var old=measure();Bow.configure(id);var now=measure();
    points.putAll(raw);
    String side=D>0?".R":".L";
    V e=Scene.screen(p("Ear"+side)),sh=Scene.screen(p("Shoulder"+side));
    report.println(id+","+view+","+old[0]+","+now[0]+","+old[1]+","+now[1]+","+(e.x()-D*13*Bow.b)+","+(e.y()-11*Bow.b)+","+sh.x()+","+sh.y()+","+Bow.lead);
   }
  }
  report.close();
 }
}
