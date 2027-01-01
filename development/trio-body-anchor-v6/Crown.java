import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Crown extends Hair {
 static DataOutputStream raw;
 static PrintWriter log;
 static void under(){
  if(!pose.startsWith("bow-")||Follow.b<=0)return;
  double u=smooth(Follow.b/.044);
  // Inner roots sit on the head plate. The original foreground draws the part lines.
  var tx=g.getTransform();var comp=g.getComposite();
  g.setTransform(new AffineTransform());g.translate(592+Mix.hx,79+Mix.hy);
  var s=new Path2D.Double();
  s.moveTo(-22,9);s.curveTo(-14,4,14,4,21,9);s.curveTo(14,20,9,33,-5,33);s.curveTo(-13,29,-18,19,-22,9);
  g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP,(float)u));
  g.setPaint(new GradientPaint(-14,8,new Color(41,39,65),8,19,new Color(30,27,53)));
  g.fill(s);
  g.setTransform(tx);g.setComposite(comp);
 }
 static void record(String id,BufferedImage plate)throws Exception{
  int x=(int)round(592+Mix.hx),y=(int)round(79+Mix.hy);
  if(id.startsWith("turn-")){
   if(raw==null)raw=new DataOutputStream(new BufferedOutputStream(new FileOutputStream("jaw.bin")));
   for(int j=176;j<280;j++)for(int k=-110;k<110;k++){
    int i=(j+y)*ww+x+k;
    raw.writeByte(Render.owner[i]);raw.writeInt(plate.getRGB(x+k,y+j));raw.writeInt(canvas.getRGB(x+k,y+j));
   }
   if(id.equals("turn-096"))raw.close();
  }
  if(!id.startsWith("bow-"))return;
  if(log==null){log=new PrintWriter("crown.csv");log.println("pose,blend,changed,outlineChanges,outside,topV5,topV6");}
  BufferedImage fixed=canvas;
  int[] own=owner.clone(),flags=bits.clone();
  disabled=true;Angle.out(id,plate);disabled=false;
  int top=100,top2=100,outline=0,total=0,outside=0;
  for(int j=-60;j<450;j++)for(int k=-190;k<=190;k++){
   int a=canvas.getRGB(x+k,y+j),b=fixed.getRGB(x+k,y+j);
   if(a<0)top=min(top,j);if(b<0)top2=min(top2,j);
   if(a==b)continue;
   total++;if((a>>>24)!=(b>>>24))outline++;
   if(abs(k)>22||j<5||j>33)outside++;
  }
  log.println(id+","+smooth(Follow.b/.044)+","+total+","+outline+","+outside+","+(y+top)+","+(y+top2));
  if(id.equals("bow-080"))log.close();
  if(java.util.Set.of("bow-000","bow-016","bow-024","bow-040","bow-056","bow-058","bow-059","bow-060","bow-061","bow-064").contains(id)){
   ImageIO.write(canvas.getSubimage(x-48,y-8,96,48),"png",new File(id+"a.png"));
   ImageIO.write(fixed.getSubimage(x-48,y-8,96,48),"png",new File(id+"b.png"));
  }
  canvas=fixed;System.arraycopy(own,0,owner,0,own.length);System.arraycopy(flags,0,bits,0,flags.length);
 }
 static boolean disabled;
}
