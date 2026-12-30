import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
class Sleeve{
 public static void main(String[] args)throws Exception{
  var im=new BufferedImage(811,1512,1);var g=im.createGraphics();
  g.setColor(new Color(0xeaf0f5));g.fillRect(0,0,811,1512);g.setColor(new Color(0x193451));
  g.setFont(new Font("Yu Gothic",1,21));g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  String[] files={"wave-47","explain-25","bow-42","shift-28","turn-26","mouth-36"};
  String[] labels={"あいさつ F47","説明 F25","お礼 F42","重心 F28","顔 F26","口 F36"};
  for(int k=0;k<2;k++)g.drawString(new String[]{"正面原画","原画着色版 v6"}[k],172+316*k,36);
  for(int j=0;j<6;j++){
   int y=60+241*j;
   g.drawString(labels[j],12,y+113);
   for(int k=0;k<2;k++){
    var a=ImageIO.read(new File(("")+files[j]+".png"));
    int x=172+316*k,off=k==0?6:452;
    int xx=off+new int[]{126,126,126,118,65,65}[j],yy=new int[]{167,167,167,167,417,417}[j],w=new int[]{188,188,188,188,310,310}[j];
    if(j<4)g.drawImage(a,x,y,x+310,y+232,xx,yy,xx+w,yy+w*3/4,null);
    else{
     String name=j==4?"turn":"mouth";int n=j==4?26:36;
     if(k==0){
      for(String l:java.nio.file.Files.readAllLines(java.nio.file.Path.of("map.csv")))if(l.startsWith(name+","+n+","))a=Compare.upper(Compare.crop(ImageIO.read(new File("../TrioAudit3/refs/"+l.split(",")[4])),true,0));
     }else{
      var process=new ProcessBuilder("ffmpeg","-v","error","-i",name+".mp4","-vf","select=eq(n\\,"+n+"),crop=950:824:928:148","-frames:v","1","-f","image2pipe","-vcodec","png","-").start();
      a=Compare.upper(Compare.crop(ImageIO.read(process.getInputStream()),true,1));process.waitFor();
     }
     g.drawImage(a,x,y,x+310,y+232,132,113,308,245,null);
    }
   }
  }g.dispose();ImageIO.write(im,"png",new File("sleeve.png"));
 }
}
