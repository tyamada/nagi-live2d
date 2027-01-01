import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
class Compare {
 static BufferedImage read(String name)throws Exception{return ImageIO.read(new File(name+".png"));}
 public static void main(String[] args)throws Exception{
  var original=ImageIO.read(Path.of(args[0],"trio-key-art-v6/full/mouth-053-front.png").toFile());
  var face=read("mouth-053");var restored=read("restored");var context=read("context");
  var parts=new BufferedImage(520,462,2);var pg=parts.createGraphics();
  int i=0;
  for(String row:Files.readAllLines(Path.of("layers.csv")))if(row.startsWith("mouth-053,")){
   var v=row.split(",");var p=ImageIO.read(new File(v[7]));
   pg.setColor(Color.getHSBColor((float)((.618034*i+++.12)%1),.58f,.93f));
   for(int y=0;y<p.getHeight();y++)for(int x=0;x<p.getWidth();x++)if(p.getRGB(x,y)!=0)pg.fillRect(Integer.parseInt(v[2])+x,Integer.parseInt(v[3])+y,1,1);
  }
  pg.dispose();ImageIO.write(parts,"png",new File("map.png"));
  var board=new BufferedImage(1350,548,1);var g=board.createGraphics();
  g.setColor(new Color(21,32,53));g.fillRect(0,0,1350,548);g.setColor(Color.WHITE);
  g.setFont(new Font("Meiryo",1,21));g.drawString("瀬尾 凪    /    正面の基準顔     F53",23,36);
  g.setFont(new Font("Meiryo",0,16));g.drawString("顔 59 層      •      16,716 画素      •      RGBA 差 0",955,35);
  int n=0;for(var a:new BufferedImage[]{original,face,restored}){
   int x=23+440*n;g.setColor(new Color(173,197,211));g.fillRoundRect(x,58,424,424,16,16);
   g.setClip(new java.awt.geom.RoundRectangle2D.Double(x,58,424,424,16,16));
   g.drawImage(a,x,58,x+424,482,154,92,366,304,null);g.setClip(null);
   g.setColor(Color.WHITE);g.setFont(new Font("Meiryo",1,18));g.drawString(new String[]{"01    ImageGen 原画","02    顔のパーツのみ","03    再合成 ＋ 顔以外の原画"}[n],x,518);n++;
  }
  g.dispose();ImageIO.write(board,"png",new File("comparison.png"));
 }
}
