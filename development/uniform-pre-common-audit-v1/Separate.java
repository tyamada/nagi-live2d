import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

class Separate extends Inspect {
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

  try(var out=new BufferedOutputStream(new java.util.zip.GZIPOutputStream(new FileOutputStream("front.gz")));var log=new PrintWriter("belt.csv")){
   log.println("pose,bandRunsAtX592,knotX,knotY,bandArea");
   for(int t=1;t<=511;t++){
    String id=rows.get(t).split(",")[0];
    Arrays.fill(masks,0);for(var a:pixels)Arrays.fill(a,0);
    for(var p:panels){p.read(f);p.paint(false);}
    long ribbon=(3L<<49)|(7L<<52),shirt=(((1L<<55)-1)^((1L<<18)-1))^ribbon;
    long[] codes={shirt,-1L<<55,ribbon,1023,255L<<10};
    String runs="";boolean on=false;long x=0,y=0,n=0,b=0;
    for(int i=0;i<N;i++){
     if(masks[i]<0)b++;
     if((masks[i]&(1L<<54))!=0){x+=i%W;y+=i/W;n++;}
     if(i%W==592&&on!=(masks[i]<0)){on=!on;runs+=(on?" ":"-")+(i/W-(on?0:1));}
    }
    log.println(id+","+runs.trim()+","+1.*x/n+","+1.*y/n+","+b);
    for(int j=0;j<320;j++)for(int i=0;i<260;i++){
     long v=masks[(int)Math.round(592+(i-130)*4.5)+W*(int)Math.round(98+j*4.5)];
     int z=0;for(int k=0;k<5;k++)if((v&codes[k])!=0)z|=1<<k;
     out.write(z);
    }
   }
  }
 }
}
