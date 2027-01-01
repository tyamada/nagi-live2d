import java.util.*;
import java.io.*;
import java.nio.file.*;
import static java.lang.Math.*;
import javax.imageio.*;
class Height extends Wardrobe {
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
  var report=new PrintWriter(view+"-height.csv");report.println("pose,view,fit,bend,headY,collarY,pelvisY,ankleY,neckRaw,neck,waist,bandRaw,band,hemRaw,hem,hipRaw,hip,headPelvis3D,torsoY,torso3D,boneErr,hemAngle,bandError,neckError,rightError,leftError");
  for(String line:input){
   String[] a=line.split(" ");id=a[0];int frame=Integer.parseInt(id.split("-")[1]);
   boolean draw=a[1].equals("1")&&(args.length==2||Arrays.asList(args).contains(id));
   open=Double.parseDouble(a[2]);blink=Double.parseDouble(a[3]);hx=read(a,4);hy=read(a,7);hz=read(a,10);
   wave=id.startsWith("wave")?ease(frame,31,40,53,63):0;reach=id.startsWith("explain")?ease(frame,17,24,26,33):0;
   for(int i=0;i<names.length;i++)raw.put(names[i],read(a,13+3*i));
   if(idle.isEmpty())idle.putAll(raw);
   if(frame==0){prev=null;vel.clear();}

   solve();
   Follow.use(id);registerCloth();
   double err=0;
   for(String[] l:links)err=max(err,abs(len(n(l[0]).sub(n(l[1])))*K-Double.parseDouble(l[3])));
   double hem=len(n("shirtHem").sub(n("tuck")))*K;
   if(err>1e-6||abs(hem-140)>1e-6)throw new AssertionError(id);


   points.putAll(raw); Bow.configure(id);
   V collar=p("Collar"),pel=p("Pelvis"),head=p("Head");
   double[] q=new double[6];
   for(int i=0;i<16;i++)for(int j=0;j<3;j++){
    V v=pleat(i,new int[]{0,3,2}[j]);
    q[j*2]+=height(v)/16;q[j*2+1]+=paint(v,1)/16;
   }
   double old=bend;
   double fw=Follow.w,fu=Follow.fit,fh=Follow.h,fm=Follow.m,fb=Follow.b;
   V[] check={proj(n("neck")),proj(n("chest")),proj(n("knot")),proj(pleat(0,0)),proj(pleat(0,3))};
   for(int i=0;i<check.length;i++){
    group=i<3?0:1;int col=i==2?0xffffbf47:0xffbce5ef;
    V ref=cut(check[i],col);
    for(int j=0;j<=18;j++){
     Follow.w=Follow.fit=j/18.;Follow.h=2*Follow.w-1;Follow.m=1-Follow.w;Follow.b=Follow.w;
     if(len(ref.sub(cut(check[i],col)))>1e-8)throw new AssertionError(id);
    }
    Follow.w=fw;Follow.fit=fu;Follow.h=fh;Follow.m=fm;Follow.b=fb;
   }
   report.print(id+","+view);
   for(double x:new double[]{Follow.fit,Follow.b,height(head),height(collar),height(pel),height(p("Ankle.R")),height(neckline()),paint(neckline(),0),height(belt()),q[0],q[1],q[2],q[3],q[4],q[5],len(head.sub(pel))*scale,height(pel)-height(collar),len(collar.sub(pel))*scale,err})report.printf(",%.6f",x);
   report.printf(",%.6f",measure()[0]);
   for(V v:new V[]{belt().sub(r("waist")).sub(axisMove()),neckline().sub(target("neck","Neck")),shoulder("R").sub(target("Rshoulder","Shoulder.R")),shoulder("L").sub(target("Lshoulder","Shoulder.L"))})report.printf(",%.8f",scale*len(v));
   report.println();
  }
  report.close();
 }
 static double height(V v){return 98+4.5*proj(v).y();}
 static double paint(V v,int g){group=g;return cut(proj(v),0xffbce5ef).y();}
}
