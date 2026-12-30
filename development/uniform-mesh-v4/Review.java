import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
class Review extends Inspect{
 public static void main(String[] args)throws Exception{
  Path dev=Path.of(args[0]),old=Path.of(args[1]);
  var layers=Files.readAllLines(dev.resolve("uniform-parts-v1/layers.csv"));
  var mesh=Files.readAllLines(dev.resolve("uniform-mesh-v3/mesh.csv"));
  var atlas=ImageIO.read(old.resolve("atlas.png").toFile());
  var f=new DataInputStream(new BufferedInputStream(Files.newInputStream(old.resolve("vertices.bin"))));
  var raw=new DataInputStream(new BufferedInputStream(new FileInputStream("pixels.bin")));
  var panels=new ArrayList<Patch>();
  for(int i=1;i<=64;i++)panels.add(new Patch(mesh.get(i),layers.get(i),f,raw,atlas));
  for(int i=0;i<5;i++){groups[i]=new BufferedImage(W,H,2);pixels[i]=buffer(groups[i]);}
  var canvas=new BufferedImage(1080,985,1);var g=canvas.createGraphics();
  g.setColor(new Color(0xeff4f7));g.fillRect(0,0,1080,985);
  g.setColor(new Color(0x17314a));g.setFont(new Font("Yu Gothic",1,23));g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  g.drawString("瀬尾凪　制服メッシュ v4　／　動作原画と修正前後",24,38);
  String[] keys={"wave-043","bow-040","bow-070","bow-013"};
  int[][] crop={{656,547,70,55},{405,390,374,294},{650,551,117,92},{431,558,117,92}};
  String[] labels={"あいさつ F43　左上腕と身頃","お礼 F40　襟と腰帯","お礼 F70　左肘（原画 F64）","お礼 F13　右肘（原画 F16）"};
  var lines=Files.readAllLines(Path.of("poses.txt"));lines.remove(0);
  var updated=new ArrayList<Patch>();
  var cur=Files.readAllLines(Path.of("mesh.csv"));
  var now=ImageIO.read(new File("atlas.png"));
  var data=new DataInputStream(new BufferedInputStream(new FileInputStream("vertices.bin")));
  var px=new DataInputStream(new BufferedInputStream(new FileInputStream("pixels.bin")));
  for(int i=1;i<=64;i++)updated.add(new Patch(cur.get(i),layers.get(i),data,px,now));
  for(String line:lines){
   for(var p:updated)p.read(data);
   for(var p:panels)p.read(f);
   String key=line.split(" ")[0];int j=Arrays.asList(keys).indexOf(key);if(j<0)continue;
   for(var a:pixels)Arrays.fill(a,0);
   for(var p:panels)p.paint(false);
   int row=new int[]{0,1,3,2}[j],y=93+row*221;
   var ref=dev.resolve("uniform-motion-v16/art/"+(j==2?"bow-064":j==3?"bow-016":key)+"-front.png");
   if(!Files.exists(ref))throw new IOException(ref.toString());
   var prev=combine(0,4);
   for(var a:pixels)Arrays.fill(a,0);
   for(var p:updated)p.paint(false);
   BufferedImage[] pics={ImageIO.read(ref.toFile()),prev,combine(0,4)};
   g.setFont(new Font("Yu Gothic",1,17));g.drawString(labels[j],25,y);
   int[] z=crop[j];int u=z[0],v=z[1];
   for(int i=0;i<3;i++){
    int x=24+348*i;
    g.setColor(Color.WHITE);g.fillRoundRect(x,y+10,336,183,12,12);
    int l=u,r=u+z[2],t=v,b=v+z[3];
    if(i==0){l=(int)Math.round(592+(l-592)*S);r=(int)Math.round(592+(r-592)*S);t=(int)Math.round(1529+(t-1525)*S);b=(int)Math.round(1529+(b-1525)*S);}
    g.drawImage(pics[i],x+54,y+12,x+282,y+191,l,t,r,b,null);
    g.setColor(new Color(0x17314a));g.drawString(new String[]{"動作原画 v16","メッシュ v3","メッシュ v4"}[i],x+106,65);
   }
  }
  g.dispose();ImageIO.write(canvas,"png",new File("review.png"));
 }
}
