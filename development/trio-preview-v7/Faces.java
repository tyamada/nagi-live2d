import java.io.*;import java.awt.*;import java.awt.image.*;import java.nio.file.*;import javax.imageio.*;
class Faces extends Compare{
 public static void main(String[] args)throws Exception{
  var sheet=new BufferedImage(1170,1496,1);var g=sheet.createGraphics();
  g.setColor(new Color(0xeaf0f6));g.fillRect(0,0,1170,1496);
  g.setColor(new Color(0x17344d));g.setFont(new Font("Yu Gothic",1,20));g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  g.drawString("正面原画",144,34);g.drawString("原画着色版 v7",488,34);g.drawString("橙  原画　／　青  v7",832,34);
  int j=0;
  for(String l:Files.readAllLines(Path.of("map.csv"))){
   String[] f=l.split(",");if(!l.matches("(turn,(0|26|72)|mouth,(0|36|48)),.*"))continue;
   int n=Integer.parseInt(f[1]);boolean jaw=f[0].equals("mouth");
   var a=crop(ImageIO.read(new File("../TrioAudit3/refs/"+f[4])),true,0);
   var pr=new ProcessBuilder("ffmpeg","-v","error","-i",f[0]+".mp4","-vf","select=eq(n\\,"+n+"),crop=950:824:928:148","-frames:v","1","-f","image2pipe","-vcodec","png","-").start();
   var b=crop(ImageIO.read(pr.getInputStream()),true,1);if(pr.waitFor()!=0)throw new Error();
   a=standard(a);b=standard(b);int y=52+j++*240;
   g.drawString(jaw?"口の開閉":"左右往復",16,y+91);g.drawString("F"+n,16,y+120);g.drawString("原画 F"+f[2],16,y+151);
   var overlay=new BufferedImage(440,320,1);var c=overlay.createGraphics();
   c.drawImage(b,0,0,null);c.setColor(new Color(255,255,255,180));c.fillRect(0,0,440,320);
   for(var src:new BufferedImage[]{a,b}){
    c.setColor(new Color(src==a?0xec641d:0x007ba8));
    if(!jaw){
     for(int yy=50;yy<184;yy++)for(int sign:new int[]{-1,1})c.fillOval(219+sign*rim(src,yy,sign),yy,3,3);
     for(int x=157;x<282;x++){
      int yy=94;while(yy<184&&lum(src.getRGB(x,yy))<135)yy++;
      if(yy<184)c.fillOval(x,yy,2,2);
     }
    }else for(int x=168;x<=272;x++){int yy=chin(src,x);if(yy>0)c.fillOval(x,yy,2,2);}
   }
   c.dispose();int i=0;
   for(var src:new BufferedImage[]{a,b,overlay}){
    int x=136+i++*345;int u=jaw?146:12;int w=jaw?254:320;g.drawImage(src,x,y,x+332,y+225,220-w/2,u,220+w/2,u+w*225/332,null);
   }
  }
  g.dispose();ImageIO.write(sheet,"png",new File("faces.png"));
 }
}
