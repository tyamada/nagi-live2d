import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

class Front extends Inspect {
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

  Follow.load(src.resolve("poses.txt"));
  var report=new PrintWriter("mesh.csv");report.println("pose,hemExposed,inverted,clipped,hash");
  var img=new BufferedOutputStream(new java.util.zip.GZIPOutputStream(new FileOutputStream("front.rgb.gz")));
  var movie=new ProcessBuilder("ffmpeg -v error -y -f rawvideo -pix_fmt bgr24 -s 800x1080 -r 30 -i - -c:v libx264 -threads 4 -crf 14 -preset veryfast -pix_fmt yuv420p front.mp4".split(" ")).redirectError(ProcessBuilder.Redirect.INHERIT).start();
  var canvas=new BufferedImage(800,1080,BufferedImage.TYPE_3BYTE_BGR);
  double[][] rest=new double[64][];
  try(var out=new BufferedOutputStream(new java.util.zip.GZIPOutputStream(new FileOutputStream("front.gz")));var log=new PrintWriter("belt.csv")){
   log.println("pose,bandRunsAtX592,knotX,knotY,bandArea");
   for(int t=1;t<=511;t++){
    String id=rows.get(t).split(",")[0];
    Follow.use(id);inverted=clipped=0;
    Arrays.fill(masks,0);for(var a:pixels)Arrays.fill(a,0);
    for(var p:panels){p.read(f);Follow.adjust(p);
     if(t==1)rest[p.k]=p.pos.clone();
     if(Follow.returning>0&&p.k>=18&&p.k<=31){
      for(int j=0;j<p.pos.length;j++)p.pos[j]+=.18*Follow.returning*(rest[p.k][j]-p.pos[j]);
     }
     p.paint(false);}
    long ribbon=(3L<<49)|(7L<<52),shirt=(((1L<<55)-1)^((1L<<18)-1))^ribbon;
    long[] codes={shirt,-1L<<55,ribbon,1023,255L<<10};
    String runs="";boolean on=false;long x=0,y=0,n=0,b=0;
    for(int i=0;i<N;i++){
     if(masks[i]<0)b++;
     if((masks[i]&(1L<<54))!=0){x+=i%W;y+=i/W;n++;}
     if(i%W==592&&on!=(masks[i]<0)){on=!on;runs+=(on?" ":"-")+(i/W-(on?0:1));}
    }
    var frame=combine(0,4);var pix=buffer(frame);int exposed=0;
    for(long bits:masks)if((bits&hem)!=0&&(bits&skirt)==0)exposed++;
    report.println(id+","+exposed+","+inverted+","+clipped+","+Arrays.hashCode(pix));
    var g=canvas.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,800,1080);
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    g.drawImage(frame,0,72,800,1072,72,254,1112,1554,null);
    title(g,"NAGI    /    UNIFORM     03                                  "+id.replace("-","    F").toUpperCase(),38,48,23);g.dispose();
    movie.getOutputStream().write(((DataBufferByte)canvas.getRaster().getDataBuffer()).getData());
    log.println(id+","+runs.trim()+","+1.*x/n+","+1.*y/n+","+b);
    for(int j=0;j<320;j++)for(int i=0;i<260;i++){
     long v=masks[(int)Math.round(592+(i-130)*4.5)+W*(int)Math.round(98+j*4.5)];
     int z=0;for(int k=0;k<5;k++)if((v&codes[k])!=0)z|=1<<k;
     out.write(z);
     int c=pix[(int)Math.round(592+(i-130)*4.5)+W*(int)Math.round(98+j*4.5)];
     if((c>>>24)<128)c=-1;
     img.write(c>>16);img.write(c>>8);img.write(c);
    }
   }
  }
  report.close();img.close();movie.getOutputStream().close();if(movie.waitFor()!=0)throw new IOException();
 }
}
