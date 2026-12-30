import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class Proof{
 public static void main(String[] args)throws Exception{
  var canvas=new BufferedImage(1260,920,1);var g=canvas.createGraphics();
  g.setColor(new Color(0xf0f4f8));g.fillRect(0,0,1260,920);
  g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.setColor(new Color(0x192e43));g.setFont(new Font("Yu Gothic",1,26));g.drawString("瀬尾凪　制服メッシュ v1　／　待機姿勢の比較",30,43);
  g.setFont(new Font("Yu Gothic",1,20));
  for(int j=0;j<3;j++){
   int x=20+j*414;
   g.drawString(new String[]{"原画 v45　衣装4種","Cubism 再読込後の頂点で描画","差の位置　91画素（点を拡大）"}[j],x+12,88);
   g.setColor(j==2?new Color(0x24394d):Color.WHITE);g.fillRoundRect(x,104,390,792,14,14);
   var im=ImageIO.read(new File(new String[]{args[0]+"/uniform.png","uniform.png","difference.png"}[j]));
   if(j==2){
    var base=ImageIO.read(new File("uniform.png"));
    g.setComposite(AlphaComposite.SrcOver.derive(.24f));g.drawImage(base,x+59,120,x+331,880,275,310,717,1545,null);g.setComposite(AlphaComposite.SrcOver);
    g.setColor(new Color(0xffb843));
    for(int y=0;y<1586;y++)for(int i=0;i<992;i++)if((im.getRGB(i,y)&0xffffff)!=0)g.fillOval(x+57+(i-275)*272/442,118+(y-310)*760/1235,5,5);
   }else g.drawImage(im,x+59,120,x+331,880,275,310,717,1545,null);
   g.setColor(new Color(0x192e43));
  }
  g.dispose();ImageIO.write(canvas,"png",new File("comparison.png"));
 }
}
