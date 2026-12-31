import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
import java.util.*;
import static java.lang.Math.*;
class Angle extends Hair{
 static Map<String,TreeMap<Integer,double[]>> keys=new HashMap<>();
 static boolean vFront(){return view==0;}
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
  setupMotion();Update.strands(name);Arrays.fill(owner,0);Arrays.fill(bits,0);ord=0;
  canvas=new BufferedImage(ww,H,2);bodyPlate=base;Arrays.fill(coats,null);rearOwner=null;g=canvas.createGraphics();quality(g);g.translate(592,0);g.scale(flip,1);if(q==0)drawFront(base);else angled(base);g.dispose();
  if(q==1){var c=canvas.createGraphics();c.setComposite(AlphaComposite.DstOver);c.drawImage(base,0,0,null);c.dispose();}
  if(q==2 && pose.startsWith("bow") && pitch>.001){
   double k=smooth(pitch/.76);
   var h=Wardrobe.proj(Wardrobe.p("Head"));
   var a2=canvas.createGraphics();quality(a2);a2.setComposite(AlphaComposite.DstOver.derive((float)smooth(pitch/.42)));
   a2.translate(h.x(),h.y());a2.scale(flip,1);
   var sheet=new java.awt.geom.Path2D.Double();
   sheet.moveTo(-80*k,-135);
   sheet.curveTo(54-42*k,-191,138+78*k,-50,115+165*k,166);
   sheet.curveTo(103+205*k,230,98+232*k,311,70+200*k,360-28*k);
   sheet.lineTo(12+105*k,212);
   sheet.lineTo(-35*k,20);sheet.closePath();
   a2.setPaint(new GradientPaint(0,100,new Color(0x24243f),120,18,new Color(0x414065)));
   a2.fill(sheet);a2.dispose();
  }
  Audit.frame(base,canvas);
  if(!vFront())return;
  var im=new BufferedImage(592,794,1);var c=im.createGraphics();c.setColor(Color.WHITE);c.fillRect(0,0,592,794);c.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);c.drawImage(canvas,0,0,592,793,null);c.dispose();
  var folder=Path.of(System.getProperty("dest","."),names[view]);Files.createDirectories(folder);ImageIO.write(im,"png",folder.resolve(name+".png").toFile());
 }
}
