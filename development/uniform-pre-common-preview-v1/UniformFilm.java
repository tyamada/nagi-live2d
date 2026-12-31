import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

class UniformFilm extends Inspect {
 static void title(Graphics2D g,String text,int x,int y,int size){
  g.setFont(new Font("Yu Gothic",Font.BOLD,size));g.setColor(new Color(0x213956));g.drawString(text,x,y);
 }
 public static void main(String[] args)throws Exception{
  Path dev=Path.of(args[0]),src=Path.of(args[1]),model=dev.resolve("uniform-mesh-v6");
  var layers=Files.readAllLines(dev.resolve("uniform-parts-v1/layers.csv"));
  var mesh=Files.readAllLines(model.resolve("mesh.csv"));
  var rows=Files.readAllLines(model.resolve("frames.csv"));
  var poses=Files.readAllLines(src.resolve("poses.txt"));
  var atlas=ImageIO.read(src.resolve("atlas.png").toFile());
  var panels=new ArrayList<Patch>();
  var f=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("vertices.bin"))));
  var raw=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("pixels.bin"))));
  for(int i=1;i<=64;i++)panels.add(new Patch(mesh.get(i),layers.get(i),f,raw,atlas));
  for(int j=0;j<5;j++){groups[j]=new BufferedImage(W,H,2);pixels[j]=buffer(groups[j]);}
  var names=Map.of("wave","あいさつ","explain","説明","shift","左右の重心移動","bow","お礼","mouth","口の開閉","turn","顔の左右往復");
  int[] fixed=null;
  var canvas=new BufferedImage(1920,1080,BufferedImage.TYPE_3BYTE_BGR);
  String motion="";Process encoder=null;int count=0;
  try(var log=new PrintWriter("review.csv")){
   log.println("id,area,overlap,left,top,right,bottom,rgbaHash");
   for(int t=1;t<=511;t++){
    var row=rows.get(t).split(",");String id=row[0],m=id.split("-")[0];
    if(!id.equals(poses.get(t).split(" ")[0]))throw new IOException(id);
    if(!m.equals(motion)){
     if(encoder!=null){video.close();if(encoder.waitFor()!=0)throw new IOException();}
     motion=m;count=0;
     encoder=new ProcessBuilder(("ffmpeg -v error -y -f rawvideo -pix_fmt bgr24 -s 1920x1080 -r 30 -i - -c:v libx264 -threads 6 -preset veryfast -crf 14 -pix_fmt yuv420p -movflags +faststart "+m+".mp4").split(" ")).redirectError(ProcessBuilder.Redirect.INHERIT).start();
     video=encoder.getOutputStream();
    }
    if(count!=Integer.parseInt(id.split("-")[1]))throw new IOException(id);
    Arrays.fill(masks,0);for(var a:pixels)Arrays.fill(a,0);inverted=clipped=0;
    for(var p:panels){p.read(f);p.paint(false);}
    var im=combine(0,4);var a=buffer(im);
    if(m.equals("turn")||m.equals("mouth")){if(fixed==null)fixed=a.clone();if(!Arrays.equals(fixed,a))throw new IOException(id);}
    int left=W,right=0,top=H,bottom=0,area=0,over=0;
    for(int i=0;i<N;i++){
     if(masks[i]!=0){area++;if(Long.bitCount(masks[i])>1)over++;}
     if(a[i]>>>24!=0){int x=i%W,y=i/W;left=Math.min(x,left);right=Math.max(x,right);top=Math.min(y,top);bottom=Math.max(y,bottom);}
    }
    if(area!=Integer.parseInt(row[1])||over!=Integer.parseInt(row[2])||clipped!=0||inverted!=0)throw new IOException(id+" "+area+" "+over);
    if(top<254||bottom>=1586)throw new IOException(id);
    log.println(id+","+area+","+over+","+left+","+top+","+right+","+bottom+","+Arrays.hashCode(a));
    var g=canvas.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setColor(new Color(0xeff3f8));g.fillRect(0,0,1920,1080);
    g.setColor(Color.WHITE);g.fillRoundRect(24,90,860,966,22,22);g.fillRoundRect(904,90,992,966,22,22);
    title(g,"瀬尾 凪    /    制服 v6     ・     "+names.get(m),40,59,32);
    title(g,String.format(Locale.ROOT,"F%03d     %05.2f s     /     30 fps",count,count/30.),1465,58,27);
    g.drawImage(im,54,150,854,1050,0,254,W,1586,null);
    g.drawImage(im,908,156,1892,1051,130,270,1054,1110,null);
    title(g,"全体",56,137,25);title(g,"上半身・腰まわり",938,137,25);
    g.dispose();video.write(((DataBufferByte)canvas.getRaster().getDataBuffer()).getData());count++;
   }
  }
  video.close();if(encoder.waitFor()!=0||f.read()!=-1)throw new IOException();
 }
}
