import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
import java.util.*;
import static java.lang.Math.*;
class Angle extends Hair{
 static Map<String,TreeMap<Integer,double[]>> keys=new HashMap<>();
 static void init(String v)throws Exception{
  view=Arrays.asList(names).indexOf(v);q=min(view,8-view);flip=view>4?-1:1;ink=true;mode=4;
  Files.createDirectories(Path.of(v));
  for(String path:new String[]{"../../../HairMotion3/draw.txt","../../../HairMotion15/draw.txt"}){
   try(var in=Files.newBufferedReader(Path.of(path))){
    for(String l;(l=in.readLine())!=null;){
     var a=l.split(" ");
     if(!a[1].equals(v)){for(int i=0;i<415;i++)in.readLine();continue;}
     var z=new double[2+21+408*8];int n=0;z[n++]=Double.parseDouble(a[2]);z[n++]=Double.parseDouble(a[3]);
     for(int i=0;i<415;i++)for(double x:numbers(in))z[n++]=x;
     var b=a[0].split("-");keys.computeIfAbsent(b[0],k->new TreeMap<>()).put(Integer.valueOf(b[1]),z);
    }
   }
  }
  int h=0;for(String m:"wave explain bow shift turn mouth".split(" ")){
   var t=keys.get(m);t.put(0,keys.get("bow").get(0));t.put(new int[]{81,84,80,102,96,62}[h++],keys.get("bow").get(0));
  }
 }
 static void out(String name,BufferedImage base)throws Exception{
  pose=name;var a=name.split("-");var t=keys.get(a[0]);int f=Integer.parseInt(a[1]),l,r;
  double sample=f;
  if(view==2 && a[0].equals("turn") && f>72)
   sample-=1.86*Follow.ease((f-78)/11.)*Follow.ease((96-f)/9.);
  if(view==6 && a[0].equals("turn") && f<24)
   sample+=2.13*Follow.ease(f/9.)*Follow.ease((19-f)/11.);
  l=t.floorKey((int)floor(sample));r=t.ceilingKey((int)ceil(sample));
  double[] z=t.get(l).clone(),to=t.get(r);if(l!=r)for(int i=0;i<z.length;i++)z[i]=mix(z[i],to[i],(sample-l)/(r-l));
  yaw=z[0];pitch=z[1];int n=2;
  for(int i=0;i<7;i++){bodyPts[i]=Arrays.copyOfRange(z,n,n+3);n+=3;}
  for(var chain:nodes)for(int i=0;i<=16;i++){chain[i]=Arrays.copyOfRange(z,n,n+8);n+=8;}
  Scene.sides(base);setupMotion();Update.strands(name);Response.apply(name);Arrays.fill(owner,0);Arrays.fill(bits,0);ord=0;
  canvas=new BufferedImage(ww,H,2);bodyPlate=base;Arrays.fill(coats,null);rearOwner=null;g=canvas.createGraphics();quality(g);g.translate(592+Scene.headX-dx,Scene.headY-dy);g.scale(flip,1);if(q==0)drawFront(base);else angled(base);g.dispose();

 }

 static boolean test;
 static int bypass;
 static long hash(){
 var crc=new java.util.zip.CRC32();var data=((DataBufferInt)canvas.getRaster().getDataBuffer()).getData();
 var b=java.nio.ByteBuffer.allocate(data.length*4);b.asIntBuffer().put(data);crc.update(b.array());return crc.getValue();
 }
}
