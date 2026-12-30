import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
class Sheet{
 public static void main(String[] args)throws Exception{
  var im=new BufferedImage(1124,1512,1);var g=im.createGraphics();
  g.setColor(new Color(0xeaf0f5));g.fillRect(0,0,1124,1512);g.setColor(new Color(0x193451));
  g.setFont(new Font("Yu Gothic",1,21));g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  String[] files={"bow-42","bow-40","shift-28","mouth-36","wave-47","explain-25"};
  String[] labels={"後ろ髪 F42","袖 F40","重心 F28","口内 F36","あいさつ  F47","説明  F25"};
  for(int k=0;k<3;k++)g.drawString(new String[]{"正面原画","原画着色版 v5","原画着色版 v6"}[k],172+316*k,36);
  for(int j=0;j<6;j++){
   int y=60+241*j;
   g.drawString(labels[j],12,y+113);
   for(int k=0;k<3;k++){
    var a=ImageIO.read(new File((k==1?"../Trio5/":"")+files[j]+".png"));
    int x=172+316*k,off=k==0?6:452;
    int xx=off+new int[]{102,135,126,136,95,62}[j],yy=new int[]{158,181,395,371,169,187}[j],w=new int[]{236,170,188,168,226,184}[j];
    g.drawImage(a,x,y,x+310,y+232,xx,yy,xx+w,yy+w*3/4,null);
   }
  }g.dispose();ImageIO.write(im,"png",new File("review.png"));
 }
}
