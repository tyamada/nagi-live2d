import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
class Board extends Audit {
 public static void main(String[] a)throws Exception{
  String[] views="front left45 left90 left135 back right135 right90 right45".split(" ");
  var pics=new BufferedImage(8*240,3*332,1);
  var g=pics.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.setFont(new Font("SansSerif",Font.BOLD,15));
  String key=a[1];int fr=Integer.parseInt(a[2]);
  for(int i=0;i<8;i++){
   String v=views[i];
   for(int j=0;j<3;j++){
    BufferedImage img;
    if(j==0)img=ImageIO.read(Path.of(a[0],"trio-key-art-v6","full",key+"-"+v+".png").toFile());
    else{
     var proc=new ProcessBuilder("ffmpeg","-v","error","-threads","1","-i",(j==1?"../Trio22B/":"")+v+".mp4","-vf","select=eq(n\\,"+fr+")","-frames:v","1","-f","image2pipe","-c:v","png","-").start();
     img=ImageIO.read(proc.getInputStream());if(proc.waitFor()!=0)throw new Exception(v);
    }
    int x=i*240,y=j*332;
    g.setColor(new Color(24,47,66));g.fillRect(x,y,240,332);
    g.setColor(Color.WHITE);g.drawString(new String[]{"Art","v22","v23"}[j]+"    "+v+"    "+key,x+10,y+21);
    g.drawImage(norm(img,false),x,y+31,240,300,null);
   }
  }
  g.dispose();ImageIO.write(pics,"png",Path.of(a[3]).toFile());
 }
}
