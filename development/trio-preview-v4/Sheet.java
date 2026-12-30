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
  String[] files={"bow-42","bow-40","turn-26","turn-72","wave-47","explain-25"};
  String[] labels={"帯  F42","頭頂  F40","左目  F26","右目  F72","あいさつ  F47","説明  F25"};
  for(int k=0;k<3;k++)g.drawString(new String[]{"正面原画","原画着色版 v3","原画着色版 v4"}[k],172+316*k,36);
  for(int j=0;j<6;j++){
   int y=60+241*j;
   g.drawString(labels[j],12,y+113);
   for(int k=0;k<3;k++){
    var a=ImageIO.read(new File((k==1?"../TrioAudit3/":"")+files[j]+".png"));
    int x=172+316*k,off=k==0?6:452;
    int xx=off+new int[]{145,145,65,65,26,30}[j],yy=new int[]{249,62,160,160,116,184}[j],w=j<2?150:j<4?310:219;
    g.drawImage(a,x,y,x+310,y+232,xx,yy,xx+w,yy+w*3/4,null);
   }
  }g.dispose();ImageIO.write(im,"png",new File("review.png"));
 }
}
