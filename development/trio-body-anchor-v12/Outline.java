import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Outline {
 static boolean fg(int c){return c<0&&((c>>16&255)+(c>>8&255)+(c&255)<686);}
 static BitSet mask(BufferedImage im,boolean crop,boolean video){
  int w=im.getWidth(),h=im.getHeight(),t=h,b=0;
  int[] pixels=im.getRGB(0,0,w,h,null,0,w);
  for(int y=0;y<h;y++){
   int n=0;for(int x=0;x<w;x++)if(fg(pixels[y*w+x]))n++;
   if(n>5){t=min(t,y);b=y;}
  }
  if(t>=b)throw new IllegalArgumentException();
  // Same optical scale as Pairs for partial views. Use only the upper common field.
  double scale=crop?(video?.76:246./w):696./(b-t+1);
  int width=crop?246:600, height=crop?185:696;
  BitSet out=new BitSet();
  for(int y=0;y<height;y++){
   int j=t+(int)((y+.5)/scale);if(j>=h)break;
   for(int x=0;x<width;x++){
    int i=(int)floor((x+.5-width*.5)/scale+w*.5);
    if(i>=0&&i<w&&fg(pixels[j*w+i]))out.set(y*width+x);
   }
  }
  return out;
 }
 public static void main(String[] args)throws Exception{
  var root=Path.of(args[0],"trio-key-art-v6");
  Map<String,Boolean> kinds=new HashMap<>();
  for(String line:Files.readAllLines(root.resolve("views.csv"))){
   var a=line.split(",");if(a[1].equals("front"))kinds.put(a[0],a[3].equals("crop"));
  }
  Map<String,BitSet> refs=new HashMap<>();
  var vid=new BufferedImage(760,1016,5);
  byte[] bytes=((DataBufferByte)vid.getRaster().getDataBuffer()).getData();
  var values=new double[511][2];var names=new String[511];var links=Files.readAllLines(Path.of("matches.csv"));
  for(int v=0;v<2;v++){
   String file=v==0?Path.of(args[0],"trio-body-anchor-v11","all.mp4").toString():"all.mp4";
   var p=new ProcessBuilder("ffmpeg","-v","error","-i",file,"-vf","crop=760:1016:0:64","-pix_fmt","bgr24","-f","rawvideo","-").redirectError(ProcessBuilder.Redirect.INHERIT).start();
   for(int f=0;f<511;f++){
    if(p.getInputStream().readNBytes(bytes,0,bytes.length)!=bytes.length)throw new IOException();
    String[] a=links.get(f+1).split(",");
    String id=a[1];boolean crop=kinds.get(id);
    if(!refs.containsKey(id))refs.put(id,mask(ImageIO.read(root.resolve("full/"+id+"-front.png").toFile()),crop,false));
    BitSet r=refs.get(id),m=mask(vid,crop,true);int n=m.cardinality();m.and(r);int overlap=m.cardinality();
    values[f][v]=(double)overlap/(n+r.cardinality()-overlap);
    names[f]=String.join(",",a[0],id,a[2],crop?"upper":"body");
   }
   if(p.getInputStream().read()!=-1||p.waitFor()!=0)throw new IOException();
  }
  try(var csv=new PrintWriter("outline.csv")){
   csv.println("frame,reference,offset,scope,iouV11,iouV12,change");
   for(int f=0;f<511;f++)csv.printf(Locale.ROOT,"%s,%.6f,%.6f,%.6f%n",names[f],values[f][0],values[f][1],values[f][1]-values[f][0]);
  }
 }
}
