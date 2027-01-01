import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
class CompareTurn{
 static String[] data(int i,java.util.List<String> table){return table.get(i+1).split(",");}
 public static void main(String[] args)throws Exception{
  Path v7=Path.of(args[0],"trio-body-anchor-v7");
  var frames=new BufferedImage(1280,720,5);var g=frames.createGraphics();
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  var bytes=((DataBufferByte)frames.getRaster().getDataBuffer()).getData();
  var img=new BufferedImage(340,316,5);var pixels=((DataBufferByte)img.getRaster().getDataBuffer()).getData();
  var inputs=new Process[2];
  var tables=java.util.List.of(Files.readAllLines(v7.resolve("profiles.csv")),Files.readAllLines(Path.of("profiles.csv")));
  for(int i=0;i<2;i++)inputs[i]=new ProcessBuilder("ffmpeg","-v","error","-i",i==0?v7.resolve("turn.mp4").toString():"turn.mp4","-vf","crop=340:316:1170:98","-pix_fmt","bgr24","-f","rawvideo","-").redirectError(ProcessBuilder.Redirect.INHERIT).start();
  var out=new ProcessBuilder("ffmpeg -v error -y -f rawvideo -pix_fmt bgr24 -s 1280x720 -framerate 10 -i - -c:v libx264 -preset veryfast -crf 14 -pix_fmt yuv420p -movflags +faststart turn-compare.mp4".split(" ")).redirectError(ProcessBuilder.Redirect.INHERIT).start();
  for(int f=0;f<=96;f++){
   g.setColor(new Color(24,34,54));g.fillRect(0,0,1280,720);
   for(int i=0;i<2;i++){
    if(inputs[i].getInputStream().readNBytes(pixels,0,pixels.length)!=pixels.length)throw new IOException();
    int x=640*i;g.drawImage(img,x+14,64,612,569,null);
    g.setColor(i==0?Color.white:new Color(115,237,208));g.setFont(new Font("SansSerif",1,26));
    g.drawString(i==0?"v7":"v8",x+32,41);g.setFont(new Font("SansSerif",0,21));g.drawString(String.format("F%02d   /   %.3f s",f,f/30.),x+421,40);
    var r=data(f,tables.get(i));
    g.drawString("Cheek width   "+r[2]+" px",x+30,677);
    g.drawString("S2   "+r[14]+" px     S4   "+r[24]+" px",x+335,677);
    g.setColor(new Color(71,88,110));g.fillRect(x+30,699,580,4);
    g.setColor(new Color(115,237,208));g.fillRect(x+30,699,580*f/96,4);
   }
   out.getOutputStream().write(bytes);
  }
  out.getOutputStream().close();for(var p:inputs)if(p.waitFor()!=0)throw new IOException();if(out.waitFor()!=0)throw new IOException();
 }
}
