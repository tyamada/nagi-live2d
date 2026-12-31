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
  pose=name;var a=name.split("-");var t=keys.get(a[0]);int f=Integer.parseInt(a[1]),l=t.floorKey(f),r=t.ceilingKey(f);
  double[] z=t.get(l).clone(),to=t.get(r);if(l!=r)for(int i=0;i<z.length;i++)z[i]=mix(z[i],to[i],(f-l)/(double)(r-l));
  yaw=z[0];pitch=z[1];int n=2;
  for(int i=0;i<7;i++){bodyPts[i]=Arrays.copyOfRange(z,n,n+3);n+=3;}
  for(var chain:nodes)for(int i=0;i<=16;i++){chain[i]=Arrays.copyOfRange(z,n,n+8);n+=8;}
  setupMotion();Update.strands(name);Response.apply(name);Arrays.fill(owner,0);Arrays.fill(bits,0);ord=0;
  canvas=new BufferedImage(ww,H,2);bodyPlate=base;Arrays.fill(coats,null);rearOwner=null;g=canvas.createGraphics();quality(g);g.translate(592+Mix.hx-dx,Mix.hy-dy);g.scale(flip,1);if(q==0)drawFront(base);else angled(base);g.dispose();

 }

 static boolean test;
 static int bypass;
 static long hash(){
 var crc=new java.util.zip.CRC32();var data=((DataBufferInt)canvas.getRaster().getDataBuffer()).getData();
 var b=java.nio.ByteBuffer.allocate(data.length*4);b.asIntBuffer().put(data);crc.update(b.array());return crc.getValue();
 }
 public static void main(String[] args)throws Exception{
 String v=args[0];var anchor=Files.readAllLines(Path.of("../Motion3",v+".csv"));int seq=1;init(v);Update.init(v);Temple.initFit(v);
 var blank=new BufferedImage(ww,H,2);
 try(var video=new BufferedOutputStream(new FileOutputStream(v+".bgr"));var log=new PrintWriter(v+".csv");var out=new DataOutputStream(new BufferedOutputStream(new java.util.zip.DeflaterOutputStream(new FileOutputStream(v+".bin"))))){
 log.println("view,motion,f,dx,dy,bypass,crc,headDelta,cx,top,count,maxDelta");
 for(String row:Files.readAllLines(Path.of("motions.csv")).subList(1,7)){
 String[] a=row.split(",");
 for(int i=0;i<Integer.parseInt(a[3]);i++){
 String id=a[0]+String.format("-%03d",i);
 test=false;bypass=0;out(id,blank);
 long crc=hash();int skips=bypass;
 int top=H;int mask=0;
 for(int j=0;j<bits.length;j++)if(bits[j]!=0){top=min(top,j/ww);mask|=bits[j];}
 int[] mid=new int[15];double scale=1432./320;
 for(int k=0;k<15;k++){int y=top+(int)((7+k)*scale),l=ww,r=0;for(int x=0;x<ww;x++)if(bits[y*ww+x]!=0){l=min(l,x);r=max(r,x);}mid[k]=(l+r)/2;}
 Arrays.sort(mid);
 // Hold the reference origin fixed across revisions even if hair extends outside the cap.
 var bind=anchor.get(seq++).split(",");
 int cx=Integer.parseInt(bind[8]);top=Integer.parseInt(bind[9]);
 for(int y=0;y<200;y++)for(int x=-128;x<128;x++){
 int b=0;
 for(int j=0;j<3;j++)for(int k=0;k<3;k++){
 int u=cx+(int)round((x+(k-1)*.32)*scale),t=top+(int)((y+.15+.33*j)*scale);
 if(u>=0&&u<ww&&t<H)b|=bits[t*ww+u];
 }
 out.writeInt(b);
 }

 if(v.equals("right90")&&id.startsWith("bow"))ImageIO.write(canvas.getSubimage(290,48,700,540),"png",Path.of(v,id+".png").toFile());
 var frame=new BufferedImage(592,460,BufferedImage.TYPE_3BYTE_BGR);
 var c=frame.createGraphics();c.setColor(Color.WHITE);c.fillRect(0,0,592,460);
 c.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
 c.drawImage(canvas,0,0,592,460,0,0,1184,920,null);c.dispose();
 video.write(((DataBufferByte)frame.getRaster().getDataBuffer()).getData());
 for(int x=0;x<ww;x++)if((canvas.getRGB(x,919)>>>24)!=0)throw new Error(id);
 if(v.equals("front")){
  for(int j=0;j<canvas.getHeight();j++)for(int x=0;x<ww;x++)
   if((x<336||x>=848||j<16||j>=784)&&canvas.getRGB(x,j)>>>24!=0)throw new Error(id);
  ImageIO.write(canvas.getSubimage(336,16,512,768),"png",Path.of("front",id+".png").toFile());
 }
 log.printf("%s,%s,%d,%.9f,%.9f,%d,%d,%.8f,%d,%d,%d,%.8f%n",v,a[0],i,dx,dy,skips,crc,Response.head,cx,top,Integer.bitCount(mask),Response.hair);
 }
 log.flush();System.out.println(v+" "+a[0]);
 }
 }
 }
}
