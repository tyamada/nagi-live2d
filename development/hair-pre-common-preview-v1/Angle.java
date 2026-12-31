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
  for(String path:new String[]{"../../HairMotion3/draw.txt","../../HairMotion15/draw.txt"}){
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
  pose=name;var a=name.split("-");var t=keys.get(a[0]);int f=Integer.parseInt(a[1]),l=t.floorKey(f),r=t.ceilingKey(f);
  double[] z=t.get(l).clone(),to=t.get(r);if(l!=r)for(int i=0;i<z.length;i++)z[i]=mix(z[i],to[i],(f-l)/(double)(r-l));
  yaw=z[0];pitch=z[1];int n=2;
  for(int i=0;i<7;i++){bodyPts[i]=Arrays.copyOfRange(z,n,n+3);n+=3;}
  for(var chain:nodes)for(int i=0;i<=16;i++){chain[i]=Arrays.copyOfRange(z,n,n+8);n+=8;}
  setupMotion();Update.strands(name);Arrays.fill(owner,0);Arrays.fill(bits,0);ord=0;
  canvas=new BufferedImage(ww,H,2);bodyPlate=base;Arrays.fill(coats,null);rearOwner=null;g=canvas.createGraphics();quality(g);g.translate(592,0);g.scale(flip,1);if(q==0)drawFront(base);else angled(base);g.dispose();

 }
 public static void main(String[] args)throws Exception{
  String v=args[0];init(v);Update.init(v);if(args.length>1){ink=false;v="colors";Files.createDirectories(Path.of(v));}
  BufferedImage blank=new BufferedImage(ww,H,2);
  try(var log=new PrintWriter(v+".csv")){
   log.println("motion,frame,left,top,right,bottom,strands");
   for(String row:Files.readAllLines(Path.of("motions.csv")).subList(1,7)){
    String[] a=row.split(",");
    for(int i=0;i<Integer.parseInt(a[3]);i++){
     String id=a[0]+String.format("-%03d",i);
     out(id,blank);
     int x0=ww,x1=0,y0=H,y1=0,mask=0;
     int[] buf=((DataBufferInt)canvas.getRaster().getDataBuffer()).getData();
     for(int j=0;j<buf.length;j++)if(buf[j]>>>24!=0){
      x0=min(x0,j%ww);x1=max(x1,j%ww);y0=min(y0,j/ww);y1=max(y1,j/ww);mask|=bits[j];
     }
     log.printf("%s,%d,%d,%d,%d,%d,%d%n",a[0],i,x0,y0,x1,y1,Integer.bitCount(mask));
     if(i==0)System.out.println(id+" "+x0+" "+y0+" "+x1+" "+y1+" "+Integer.bitCount(mask));
     ImageIO.write(canvas,"png",Path.of(v,id+".png").toFile());
    }
   }
  }
 }
}
