import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
class Exhibit extends Check{
 public static void main(String[] args)throws Exception{
  var dir=Path.of(args[0],"uniform-imagegen-v11");
  var rows=Files.readAllLines(dir.resolve("manifest.csv"));
  var out=blank(1210,846);var g=out.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  g.setFont(new Font("Yu Gothic",1,22));g.setColor(new Color(0x173755));
  g.drawString("お礼   /   正面　　上段から  原画 v11 リボン、制服メッシュ v6、原画 v11 スカート",20,34);
  for(int i=0;i<5;i++){
   int t=new int[]{16,28,40,56,64}[i],x=5+240*i;
   g.setColor(new Color(i==2?0xc05032:0x173755));g.drawString("F"+t,x+94,74);
   for(int j=0;j<3;j++){
    int y=88+250*j;
    BufferedImage a;
    if(j==1)a=ImageIO.read(new File("video"+(i+1)+".png"));
    else{
     String f=rows.get(2843+40*i-j/2).split(",")[4];
     var p=dir.resolve(f).toFile();
     a=f.startsWith("tiles/")||f.matches("../uniform-imagegen-v(?:[3-9]|10)/tiles/.*")?ImageIO.read(p).getSubimage(0,16,W,H):fit(p,320);
    }
    g.drawImage(a,x,y,x+238,y+244,71,35,190,157,null);
    g.setColor(new Color(0xd3dce7));g.drawRect(x,y,238,244);
    g.setColor(new Color(0x508492));
    for(int k:new int[]{72,120}){int z=y+2*(k-35);g.drawLine(x,z,x+25,z);g.drawLine(x+212,z,x+238,z);}
   }
  }
  g.dispose();ImageIO.write(out,"png",new File("comparison.png"));
 }
}
