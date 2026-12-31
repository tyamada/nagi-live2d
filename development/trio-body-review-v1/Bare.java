import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.*;
class Bare {
 static Process proc;static OutputStream pipe;static String last="";
 static void close()throws Exception{
  if(pipe!=null){pipe.close();if(proc.waitFor()!=0)throw new IOException(last);}
 }
 static void show(BufferedImage im)throws Exception{
  String id=Wardrobe.id, m=id.split("-")[0];
  if(!last.equals(m)){
   close();last=m;
   proc=new ProcessBuilder(("ffmpeg -v error -y -f rawvideo -pix_fmt bgr24 -s 1184x1586 -r 30 -i - -c:v libx264 -crf 12 -preset veryfast -threads 5 -pix_fmt yuv420p -movflags +faststart "+m+".mp4").split(" ")).redirectError(ProcessBuilder.Redirect.INHERIT).start();
   pipe=proc.getOutputStream();
  }
  var out=new BufferedImage(1184,1586,BufferedImage.TYPE_3BYTE_BGR);
  var g=out.createGraphics();g.setColor(new Color(0xf4f6fa));g.fillRect(0,0,1184,1586);g.drawImage(im,0,0,null);g.dispose();
  pipe.write(((DataBufferByte)out.getRaster().getDataBuffer()).getData());
  if(id.equals("mouth-062"))close();
 }
}
