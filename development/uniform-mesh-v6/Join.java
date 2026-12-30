import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
class Join extends Inspect{
 static int[] base=new int[N],zone=new int[256];static byte[] data=new byte[N*5];
 static DataInputStream in,planes;
 static int[] lower=new int[N],hands=new int[N],head=new int[N];
 static int[] role=new int[256];
 static PrintWriter detail;
 static void readLayer(int[] pixels)throws Exception{
  planes.readFully(data,0,N*4);java.nio.ByteBuffer.wrap(data).asIntBuffer().get(pixels);
 }
 static PrintWriter log,spots,closed;
 static ArrayList<String> old;
 static void start(Path dev)throws Exception{
  detail=new PrintWriter("zones.csv");detail.println("frame,upperR,foreR,elbowR,foreL,baseSleeves,baseChest,baseCollar,handLayer,handVisible,handOverSkirt,handUnderSleeve,handHiddenBySkirt");
  planes=new DataInputStream(new java.util.zip.InflaterInputStream(new FileInputStream("planes.dat"),new java.util.zip.Inflater(),65536));
  in=new DataInputStream(new java.util.zip.InflaterInputStream(new FileInputStream("body.dat"),new java.util.zip.Inflater(),65536));
  var names=Files.readAllLines(dev.resolve("base-body-v1/mesh-v17/mesh.csv"));
  for(int i=1;i<names.size();i++){
   String n=names.get(i).split(",")[0];
   role[i]=n.equals("ArtUpperArmR")?1:n.equals("ArtForearmR")?2:n.equals("V2Elbow")?3:n.equals("ArtForearmL")?4:n.startsWith("ArtSleeve")?5:n.equals("ArtShirtChest")?6:n.equals("ArtCollar")?7:0;
   zone[i]=Integer.parseInt(names.get(i).split(",")[3])>=203?1:n.matches("Art(Shirt.*|Sleeve.*|Collar|Waistband)")?2:n.matches("Art(UpperArm|Forearm).*|V2Elbow")?3:n.matches("Art(Toe|Foot|Ankle).*")?4:n.matches(".*(Palm|Thumb|Index|Middle|Little|Ring|Spread).*")?5:0;
  }
  old=new ArrayList<>(Files.readAllLines(dev.resolve("uniform-mesh-v3/holes.csv")));old.remove(0);
  log=new PrintWriter("composite.csv");spots=new PrintWriter("prior.csv");closed=new PrintWriter("closed.csv");
  log.println("frame,bodyUniformOverlap,baseClothingVisible,armVisible,footVisible,handVisible,handBehind,handOverSkirt,hemCovered,hemExposed,closed8px,largest8,small8px");
  spots.println("frame,x,y,oldDiagonal,bodyAlpha,uniformAlpha,compositeAlpha");closed.println("frame,x,y,area");
 }
 static void frame(String id,OutputStream video)throws Exception{
  if(!in.readUTF().equals(id))throw new Error(id);
  if(!planes.readUTF().equals(id))throw new Error(id);
  readLayer(lower);readLayer(hands);readLayer(head);
  int[] counts=new int[8];int hand=0,visible=0,over=0,behind=0,bad=0;
  in.readFully(data);java.nio.ByteBuffer.wrap(data).asIntBuffer().get(base);
  var shirt=combine(0,4);var u=buffer(shirt);
  var im=new BufferedImage(W,H,2);int[] c=buffer(im);int[] vis=new int[6];
  int front=0,both=0,under=0,covered=0,exposed=0;
  for(int i=0;i<N;i++){
   int b=base[i],a=u[i],z=zone[data[4*N+i]&255];
   if(b>>>24>=128){if(a>>>24>=128){both++;if(z==5){if((masks[i]&skirt)!=0&&pixels[4][i]>>>24<128)front++;else under++;}}else vis[z]++;}
   if((masks[i]&hem)!=0){if((masks[i]&skirt)!=0)covered++;else exposed++;}
   if(b<0&&a>=0)counts[role[data[4*N+i]&255]]++;
   int back=lower[i];
   for(int j=0;j<4;j++)back=blend(back,pixels[j][i]);
   int palm=blend(back,hands[i]);
   c[i]=blend(blend(palm,pixels[4][i]),head[i]);
   if(hands[i]<0){
    hand++;
    if(pixels[4][i]<0)behind++;
    else if(head[i]>=0){
     visible++;
     if(pixels[3][i]<0){over++;if(hands[i]>>>24==255&&palm!=hands[i])bad++;}
    }
   }
  }
  detail.print(id);for(int i=1;i<=7;i++)detail.print(","+counts[i]);
  detail.println(","+hand+","+visible+","+over+","+behind+","+bad);
  for(var row:old)if(row.startsWith(id+",")&&!row.contains("skirt")){
   var a=row.split(",");int i=Integer.parseInt(a[2])+96+W*Integer.parseInt(a[3]);
   spots.println(id+","+a[2]+","+a[3]+","+a[5]+","+(base[i]>>>24)+","+(u[i]>>>24)+","+(c[i]>>>24));
  }
  int count=0,max=0,small=0,mark=++stamp;
  for(int i=0;i<N;i++)masks[i]=c[i]>>>31;
  dirs=new int[]{1,-1,W,-W,W+1,W-1,-W+1,-W-1};component(0,false,mark);
  for(int i=0;i<N;i++)if(masks[i]==0&&seen[i]!=mark){
   int n=component(i,false,mark);count+=n;max=Math.max(n,max);if(n<=8)small+=n;
   closed.println(id+","+(i%W)+","+(i/W)+","+n);
   for(int j=0;j<n;j++)u[queue[j]]=0xffff0055;
  }
  log.println(id+","+both+","+vis[2]+","+vis[3]+","+vis[4]+","+(vis[5]+front)+","+under+","+front+","+covered+","+exposed+","+count+","+max+","+small);
  ImageIO.write(im,"png",new File("frames/"+id+".png"));
  if(id.matches("wave-063|bow-046|explain-041|wave-000|wave-043|bow-013|bow-040|explain-025|shift-074|turn-024|mouth-036")){ImageIO.write(im,"png",new File("combined-"+id+".png"));log.flush();}
  var canvas=new BufferedImage(1184,846,BufferedImage.TYPE_3BYTE_BGR);var g=canvas.createGraphics();
  g.setColor(new Color(0xf3f6fb));g.fillRect(0,0,1184,846);g.setColor(new Color(0x1e3550));g.setFont(new Font("Yu Gothic",1,19));
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  g.drawString("瀬尾凪　素体 v17 ＋ 制服 v6　　"+jp.get(id.split("-")[0])+"  F"+id.split("-")[1],32,34);
  g.drawString("制服単体と合成後の空隙（赤）",653,34);
  g.drawImage(im,0,47,592,793,null);g.drawImage(shirt,592,47,592,793,null);g.dispose();video.write(((DataBufferByte)canvas.getRaster().getDataBuffer()).getData());
 }
 public static void main(String[] args)throws Exception{
  Path dev=Path.of(args[0]);start(dev);
  var rows=Files.readAllLines(dev.resolve("uniform-parts-v1/layers.csv"));var m=Files.readAllLines(Path.of("mesh.csv"));var img=ImageIO.read(new File("atlas.png"));
  var f=new DataInputStream(new BufferedInputStream(new FileInputStream("vertices.bin")));var raw=new DataInputStream(new BufferedInputStream(new FileInputStream("pixels.bin")));
  var list=new ArrayList<Patch>();for(int i=1;i<=64;i++)list.add(new Patch(m.get(i),rows.get(i),f,raw,img));
  for(int i=0;i<5;i++){groups[i]=new BufferedImage(W,H,2);pixels[i]=buffer(groups[i]);}
  var ff=new ProcessBuilder("ffmpeg","-loglevel","error","-y","-f","rawvideo","-pix_fmt","bgr24","-s","1184x846","-r","30","-i","-","-c:v","libx264","-preset","veryfast","-crf","15","-pix_fmt","yuv420p","-movflags","+faststart","combined.mp4").redirectError(ProcessBuilder.Redirect.INHERIT).start();
  var lines=Files.readAllLines(Path.of("poses.txt"));lines.remove(0);
  try(var stream=new BufferedOutputStream(ff.getOutputStream())){
   for(var l:lines){Arrays.fill(masks,0);for(var a:pixels)Arrays.fill(a,0);for(var p:list){p.read(f);p.paint(false);}frame(l.split(" ")[0],stream);}
  }
  detail.close();log.close();spots.close();closed.close();if(ff.waitFor()!=0||planes.read()!=-1||in.read()!=-1||f.read()!=-1)throw new Error();System.out.println(lines.size());
 }
}
