import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.*;
import static java.lang.Math.*;
class Roots extends Hair {
 static BufferedImage renderFrame(String line)throws Exception{
  var p=line.split(" ");pose=p[0];String id=pose;
  var im=ImageIO.read(Path.of("../TrioPreview3/frames",id+".png").toFile());
  yaw=Double.parseDouble(p[1]);pitch=Double.parseDouble(p[2]);int idx=3;
  for(int i=0;i<7;i++){bodyPts[i]=new double[3];for(int j=0;j<3;j++)bodyPts[i][j]=Double.parseDouble(p[idx++]);}
  for(var chain:nodes)for(int i=0;i<=16;i++){chain[i]=new double[8];for(int j=0;j<8;j++)chain[i][j]=Double.parseDouble(p[idx++]);}
  if(idx!=p.length)throw new Error(id);
  setupMotion();mode=4;view=q=0;flip=1;ink=true;
  double dy0=dy;
  int top=0;outer:for(int y=30;y<320;y++)for(int x=405;x<780;x++)if(im.getRGB(x,y)<0){top=y;break outer;}
  long sx=0,n=0;for(int y=top+6;y<top+54;y++)for(int x=392;x<780;x++)if(im.getRGB(x,y)<0){sx+=x;n++;}
  double x=sx/(double)n+.5;
  var all=new BufferedImage(1184,H,2);canvas=all;bodyPlate=im;
  g=all.createGraphics();quality(g);ord=0;Arrays.fill(owner,0);
  var tr=new java.awt.geom.AffineTransform();
  tr.translate(x,top-3);tr.scale(1.04,1.0);tr.translate(-dx,-87-dy0);
  for(int i=0;i<14;i++)for(int j=0;j<=16;j++){
 double w=smooth((nodes[i][j][1]-95)/55);
 move[i][j][1]=mix(dy,move[i][j][1],w);
 }
 g.setTransform(tr);drawFront(im);g.dispose();
  if(ord!=24)throw new Error(id+ord);
  int skin=0;int[][] iris=new int[2][25];int mid=(int)(592+yaw*54);
  for(int yy=top;yy<top+162;yy++)for(int xx=(int)x-77;xx<x+77;xx++){
   int a=all.getRGB(xx,yy),b=im.getRGB(xx,yy),r=a>>16&255,blue=a&255;
   if(yy<top+32&&abs(xx-x)<35&&a<0&&r>154&&r-blue>25)skin++;
   if(yy>=top+132&&pose.startsWith("turn")&&b<0&&(b&255)-(b>>16&255)>30&&(b&255)>92){
    iris[xx<mid?0:1][owner[yy*1184+xx]]++;
   }
  }
  log.print(id+","+top+","+skin);
  for(int[] t:iris){
   int sum=Arrays.stream(t).sum();log.print(","+sum+","+t[0]+",");
   for(int j=1;j<=24;j++)if(t[j]>0)log.print(id(j-1)+":"+t[j]+" ");
  }log.println();
  if(id.matches("bow-0(00|40|43)|turn-0(24|72|00)")){
   var diag=new BufferedImage(680,360,1);var z=diag.createGraphics();z.setColor(Color.WHITE);z.fillRect(0,0,680,360);
   z.drawImage(im,0,0,340,360,422,top-20,762,top+340,null);z.drawImage(all,340,0,680,360,422,top-20,762,top+340,null);z.dispose();ImageIO.write(diag,"png",new File("roots-"+id+".png"));
  }
  return all;
 }
 static PrintWriter log;
 public static void main(String[] args)throws Exception{
 log=new PrintWriter("roots.csv");log.println("id,top,skin,leftIris,leftVisible,leftHair,rightIris,rightVisible,rightHair");
 for(String l:Files.readAllLines(Path.of("front.txt")))if(l.startsWith("bow")||l.startsWith("turn"))renderFrame(l);
 log.close();
 }
}
