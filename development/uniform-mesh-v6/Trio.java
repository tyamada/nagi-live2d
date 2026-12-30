import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.*;
import static java.lang.Math.*;
class Trio extends Hair {
 static BufferedImage[] layers=new BufferedImage[4];
 static double[] displacement=new double[4];
 static void start(Path dev)throws Exception{
  view=q=0;flip=1;ink=false;
  for(mode=0;mode<4;mode++){
   var img=layers[mode]=new BufferedImage(W,800,2);g=img.createGraphics();quality(g);g.translate(496,0);
   fall(-1,false);fall(1,false);flowing(-1);flowing(1);side(-1);side(1);fringe();g.dispose();
  }
  var count=new int[4];
  for(String row:Files.readAllLines(dev.resolve("hair-skeleton-v24/projection.csv"))){
   var a=row.split(",");if(!(a[0].equals("left45")||a[0].equals("right45"))||Integer.parseInt(a[2])!=16)continue;
   int i="FSLB".indexOf(a[1].charAt(0));displacement[i]+=Double.parseDouble(a[7])*(a[0].equals("left45")?-1:1);count[i]++;
  }
  for(int i=0;i<4;i++)displacement[i]=displacement[i]*.5/count[i];
  System.err.println(Arrays.toString(displacement));
 }
 static void layer(Graphics2D ctx,int i,double x,int top,double yaw,double bow){
  var src=layers[i];double len=new int[]{165,200,470,650}[i];
  for(int y=52;y<745;y++){
   double t=max(0,min(1,(y-78)/len)),f=t*t*(3-2*t);
   double dx=yaw*displacement[i]*f*(i==0?.50:i==1?.33:.22);
   double s=1.04+.04*bow;
   int l=(int)round(x+dx-496*s);
   int yy=top-80+y+(int)round(bow*f*(i<2?22:-45));
   t=max(0,min(1,(y+1-78)/len));f=t*t*(3-2*t);int end=top-80+y+1+(int)round(bow*f*(i<2?22:-45));
   for(int row=yy;row<end;row++)ctx.drawImage(src,l,row,l+(int)round(992*s),row+1,0,y,992,y+1,null);
  }
 }
 static BufferedImage renderFrame(String line)throws Exception{
  String[] p=line.split(" ");String id=p[0];var im=ImageIO.read(new File("frames/"+id+".png"));
  int top=0;outer:for(int y=30;y<320;y++)for(int x=405;x<780;x++)if(im.getRGB(x,y)<0){top=y;break outer;}
  long sx=0,n=0;for(int y=top+6;y<top+54;y++)for(int x=392;x<780;x++)if(im.getRGB(x,y)<0){sx+=x;n++;}
  double x=sx/(double)n+.5,yaw=Double.parseDouble(p[p.length-2]),bow=id.startsWith("bow")?-Double.parseDouble(p[3]):0;
  var canvas=new BufferedImage(1920,1080,BufferedImage.TYPE_3BYTE_BGR);var c=canvas.createGraphics();quality(c);
  c.setColor(new Color(0xeaf0f6));c.fillRect(0,0,1920,1080);c.setColor(Color.WHITE);c.fillRoundRect(42,42,858,996,42,42);c.fillRoundRect(928,148,950,824,40,40);
  var all=new BufferedImage(1184,H,2);var z=all.createGraphics();quality(z);z.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
  layer(z,3,x,top,yaw,bow);z.drawImage(im,0,0,null);
  for(int j=2;j>=0;j--)layer(z,j,x,top,yaw,bow);z.dispose();
  c.drawImage(all,96,42,744,996,null);
  c.setClip(928,148,950,824);c.drawImage(all,928,148,1878,972,117,0,1067,824,null);c.setClip(null);
  c.setColor(new Color(0x1b344f));c.setFont(new Font("Yu Gothic",Font.BOLD,39));c.drawString("瀬尾 凪",940,101);
  var m=id.split("-");String[] seq={"wave","explain","bow","shift","turn","mouth"};int num=Arrays.asList(seq).indexOf(m[0])+1;
  c.setFont(new Font("Yu Gothic",Font.BOLD,34));c.drawString("0"+num+"   /   "+Inspect.jp.get(m[0]),1240,101);
  c.setFont(new Font("Consolas",1,28));c.drawString("F "+m[1]+"   "+String.format(Locale.ROOT,"%4.2f s",Integer.parseInt(m[1])/30.),1640,100);
  c.setFont(new Font("Yu Gothic",1,24));c.drawString("素体 v17    +    ヘアー待機原画 v60（仮合成）    +    制服メッシュ v6",943,1024);
  c.setColor(new Color(0x257c82));c.fillRoundRect(946,119,num*150,6,6,6);c.dispose();return canvas;
 }
 public static void main(String[] args)throws Exception{
  start(Path.of(args[0]));var lines=Files.readAllLines(Path.of("bodyposes.txt"));lines.remove(0);
  var sheet=new BufferedImage(1152,1296,1);var s=sheet.createGraphics();quality(s);int j=0;
  var keys=Arrays.asList("wave-000","wave-047","explain-025","bow-040","shift-074","turn-024","turn-072","mouth-036");
  OutputStream out=new BufferedOutputStream(System.out);
  for(String line:lines){String id=line.split(" ")[0];boolean key=keys.contains(id);if(!key&&args.length==1)continue;
   var im=renderFrame(line);
   if(id.equals("bow-040"))ImageIO.write(im.getSubimage(1220,270,340,290),"png",new File("detail.png"));if(key){int u=j%2*576,v=j/2*324;s.drawImage(im,u,v,u+576,v+324,0,0,1920,1080,null);j++;}
   if(args.length>1)out.write(((DataBufferByte)im.getRaster().getDataBuffer()).getData());
  }
  out.flush();s.dispose();ImageIO.write(sheet,"png",new File("trio.png"));
 }
}
