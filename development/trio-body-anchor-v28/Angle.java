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
   sample+=new double[]{0,.07,.24,.50,.85,1.26,1.68,2.05,2.27,2.35,2.16,1.87,1.57,1.23,.91,.62,.35,.15,.04,0,0,0,0,0}[f];
  l=t.floorKey((int)floor(sample));r=t.ceilingKey((int)ceil(sample));
  double[] z=t.get(l).clone(),to=t.get(r);if(l!=r)for(int i=0;i<z.length;i++)z[i]=mix(z[i],to[i],(sample-l)/(r-l));
  yaw=z[0];pitch=z[1];int n=2;
  for(int i=0;i<7;i++){bodyPts[i]=Arrays.copyOfRange(z,n,n+3);n+=3;}
  for(var chain:nodes)for(int i=0;i<=16;i++){chain[i]=Arrays.copyOfRange(z,n,n+8);n+=8;}
  // Preserve skin and ear shading before the independent temple locks.
  boolean profile=q==2 && a[0].equals("turn");
  int[] under=profile?base.getRGB(0,140,ww,180,null,0,ww):null;
  Scene.sides(base);setupMotion();Update.strands(name);Response.apply(name);Arrays.fill(owner,0);Arrays.fill(bits,0);ord=0;
  canvas=new BufferedImage(ww,H,2);bodyPlate=base;Arrays.fill(coats,null);rearOwner=null;g=canvas.createGraphics();quality(g);g.translate(592+Scene.headX-dx,Scene.headY-dy);g.scale(flip,1);if(q==0)drawFront(base);else angled(base);g.dispose();
  if(profile){
   // Only expose the depth-tested near ear, starting from the lobe.
   var e=Scene.screen(Draw.p(Draw.D>0?"Ear.R":"Ear.L"));
   double weight=smooth((flip*yaw-.035)/.505);
   int added=0,total=0;
   for(int y=(int)e.y()-34;y<=e.y()+34;y++)for(int x=(int)e.x()-24;x<=e.x()+24;x++){
    int i=y*ww+x;
    if(!Draw.earMask[i]||base.getRGB(x,y)==0)continue;
    total++;
    double edge=(y-e.y())+flip*.21*(x-e.x())-30+55*weight;
    if(edge<=0)continue;
    int before=canvas.getRGB(x,y),skin=under[i-140*ww];
    if(before!=skin && before!=0)added++;
    canvas.setRGB(x,y,edge>=2?skin:Portrait.mix(before,skin,smooth(edge*.5)));
    if(edge>=1){Scene.temple[i]=0;bits[i]=0;owner[i]=0;}
   }
   System.out.println("ear,"+names[view]+","+name+","+total+","+added);
  }

 }

 static boolean test;
 static int bypass;
 static long hash(){
 var crc=new java.util.zip.CRC32();var data=((DataBufferInt)canvas.getRaster().getDataBuffer()).getData();
 var b=java.nio.ByteBuffer.allocate(data.length*4);b.asIntBuffer().put(data);crc.update(b.array());return crc.getValue();
 }
}
