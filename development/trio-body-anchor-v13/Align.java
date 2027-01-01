import java.io.*;
import java.nio.file.*;
import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
class Align{
 public static void main(String[] args)throws Exception{
  var a=ImageIO.read(Path.of(args[0],"trio-body-anchor-v12","stages.png").toFile());
  var b=ImageIO.read(new File("stages.png"));
  var out=new BufferedImage(1450,1480,1);var g=Detail.start(out);
  g.setFont(new Font("Meiryo",1,23));int i=0;
  for(String title:new String[]{"入力","v12　素体＋顔補正","v13　素体＋顔補正","v12　合成","v13　合成"})
   g.drawString(title,24+285*i++,42);
  int y=68;
  for(int r:new int[]{0,2,8,5,6,1}){
   int sy=40+260*r;
   for(int j=0;j<5;j++){
    var img=j==1||j==3?a:b;
    int x=12+285*j,src=j==0?0:j<3?840:1120;
    g.drawImage(img,x,y,x+280,y+230,src,sy+22,src+280,sy+252,null);
    g.drawString("F"+Stages.examples[r],x+3,y+26);
   }
   if(r==2||r==8){
    for(var img:new BufferedImage[]{a,b}){
     int diff=0;
     for(int v=100;v<239;v++)for(int u=70;u<210;u++)if(img.getRGB(840+u,40+v)!=img.getRGB(840+u,sy+v))diff++;
     System.out.println((img==a?"v12 ":"v13 ")+Stages.examples[r]+" changed pixels "+diff);
    }
   }
   y+=234;
  }
  ImageIO.write(out,"png",new File("align.png"));
 }
}
