import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.*;
import static java.lang.Math.*;
class Trio extends Hair {
 static BufferedImage renderFrame(String line)throws Exception{
  var p=line.split(" ");pose=p[0];String id=pose;
  var im=ImageIO.read(Path.of("frames",id+".png").toFile());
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
  g.setTransform(tr);drawFront(im);g.dispose();
  if(ord!=24)throw new Error(id+ord);
  var canvas=new BufferedImage(1920,1080,BufferedImage.TYPE_3BYTE_BGR);var c=canvas.createGraphics();quality(c);
  c.setColor(new Color(0xeaf0f6));c.fillRect(0,0,1920,1080);c.setColor(Color.WHITE);c.fillRoundRect(42,42,858,996,42,42);c.fillRoundRect(928,148,950,824,40,40);
  c.drawImage(all,96,42,744,996,null);
  c.setClip(928,148,950,824);c.drawImage(all,928,148,1878,972,117,0,1067,824,null);c.setClip(null);
  c.setColor(new Color(0x1b344f));c.setFont(new Font("Yu Gothic",Font.BOLD,39));c.drawString("瀬尾 凪",940,101);
  var m=id.split("-");String[] seq={"wave","explain","bow","shift","turn","mouth"};int num=Arrays.asList(seq).indexOf(m[0])+1;
  c.setFont(new Font("Yu Gothic",Font.BOLD,34));c.drawString("0"+num+"   /   "+new String[]{"あいさつ","説明","お礼","左右の重心移動","顔の左右往復","口の開閉"}[num-1],1190,101);
  c.setFont(new Font("Consolas",1,28));c.drawString("F "+m[1]+"   "+String.format(Locale.ROOT,"%4.2f s",Integer.parseInt(m[1])/30.),1640,100);
  c.setFont(new Font("Yu Gothic",1,24));c.drawString("素体 v17    +    ヘアー 24束    +    制服メッシュ v6     /     原画着色版",943,1024);
  c.setColor(new Color(0x257c82));c.fillRoundRect(946,119,num*150,6,6,6);c.dispose();return canvas;
 }
 public static void main(String[] args)throws Exception{
  var lines=Files.readAllLines(Path.of("front.txt"));
  var sheet=new BufferedImage(1152,1296,1);var s=sheet.createGraphics();quality(s);int j=0;
  var keys=Arrays.asList("wave-000","wave-047","explain-025","bow-040","shift-074","turn-024","turn-072","mouth-036");
  OutputStream out=new BufferedOutputStream(System.out);
  for(String line:lines){String id=line.split(" ")[0];boolean key=keys.contains(id);if(!key&&args.length==0)continue;
   var im=renderFrame(line);
   if(id.equals("bow-040"))ImageIO.write(im.getSubimage(1220,270,340,290),"png",new File("detail.png"));if(key){int u=j%2*576,v=j/2*324;s.drawImage(im,u,v,u+576,v+324,0,0,1920,1080,null);j++;}
   if(args.length>0)out.write(((DataBufferByte)im.getRaster().getDataBuffer()).getData());
  }
  out.flush();s.dispose();ImageIO.write(sheet,"png",new File("trio.png"));
 }
}
