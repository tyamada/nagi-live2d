import java.awt.*;
import java.awt.image.*;
import java.awt.geom.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
class Overlay{
 static String[] vs="front left45 left90 left135 back right135 right90 right45".split(" ");
 static String[] labels="正面 左前45° 左側面 左後ろ45° 背面 右後ろ45° 右側面 右前45°".split(" ");
 static String[] modes="full fringe short long back".split(" ");
 static String[] titles="立ち絵と投影 合成 前髪 短い横髪 長い横髪 後ろ髪".split(" ");
 static String[] refs={"../nagi-fullbody-new-art-v3/art/idle.png","../fullbody-rebuild-v1/artwork/N0278/v4/idle-left45.png","../fullbody-rebuild-v1/artwork/N0278/v5/idle-left90.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-left.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-right.png","../fullbody-rebuild-v1/artwork/N0278/v5/idle-right90.png","../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png"};
 static int navy=0x192d43;
 static Graphics2D draw(BufferedImage b){
  var g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);return g;
 }
 static void text(Graphics2D g,String s,int x,int y,int sz,int color){
  g.setColor(new Color(color));g.setFont(new Font("Yu Gothic UI",1,sz));g.drawString(s,x,y);
 }
 static double d(String[] r,int k){return Double.parseDouble(r[k]);}
 static void line(Graphics2D g,Shape sh,float width,Color color,boolean dash){
  g.setStroke(new BasicStroke(width,1,1,10,dash?new float[]{3,5}:null,0));g.setColor(color);g.draw(sh);
 }
 public static void main(String[] args)throws Exception{
  var rows=Files.readAllLines(Path.of("projection.csv"));rows.remove(0);
  var out=Files.createDirectories(Path.of("overlays"));
  var sheet=new BufferedImage(1600,1540,1);var z=draw(sheet);z.setColor(new Color(navy));z.fillRect(0,0,1600,1540);
  text(z,"NAGI    /    HAIR   19       24束・384本の投影",22,39,26,0xffffff);
  text(z,"白実線   表示部分      破線   隠れた部分      赤い十字   原画の毛先",770,38,20,0xafdfde);
  for(int i=0;i<8;i++){
   var board=new BufferedImage(2400,816,1);var g=draw(board);
   g.setColor(new Color(navy));g.fillRect(0,0,2400,816);
   text(g,labels[i]+"    /    NAGI   HAIR   19",20,39,26,0xffffff);
   text(g,"実線・破線は各束の断面の見え方   ／   赤十字は原画の毛先   ／   橙は描画ガイド",1350,38,20,0xbbe8ed);
   for(int j=0;j<6;j++){
    int col=400*j;
    text(g,titles[j],col+16,79,21,0xffffff);
    var b=ImageIO.read(new File(j==0?refs[i]:"../hair-model-v60/art/"+vs[i]+"/"+modes[j-1]+".png"));
    var q=(Graphics2D)g.create();q.translate(col+2,96);q.setClip(0,0,396,706);
    q.setColor(new Color(0xedf2f5));q.fillRect(0,0,396,706);
    q.translate(-298,-36);
    double f=1586./b.getHeight();
    q.drawImage(b,new AffineTransform(f,0,0,f,496-b.getWidth()*f/2,0),null);
    var strokes=new ArrayList<String[]>();
    for(String row:rows){
     var a=row.split(",");
     if(!vs[i].equals(a[0])||j>=2&&"FSLB".indexOf(a[1].charAt(0))!=j-2)continue;
     strokes.add(a);
    }
    var ranks=new HashMap<String,Integer>();
    for(var l:Files.readAllLines(Path.of("order.csv"))){
     var a=l.split(",");if(a[0].equals(vs[i]))ranks.put(a[1],Integer.valueOf(a[2]));
    }
    strokes.sort(Comparator.comparingInt(a->ranks.getOrDefault(a[1],20)));
    for(int pass=0;pass<2;pass++)for(int k=0;k<strokes.size();k++){
     var a=strokes.get(k);int n=Integer.parseInt(a[2]);if(n==0)continue;
     var p=strokes.get(k-1);int ix=j<2?11:10;
     boolean hide=d(a,ix)+d(p,ix)==0;if(hide!=(pass==0))continue;
     double x=d(a,3),y=d(a,4);
     var l=new Line2D.Double(d(p,3),d(p,4),x,y);
     line(q,l,hide?2:3,new Color(13,23,49,hide?98:205),hide);
     line(q,l,hide?1:1.4f,new Color(255,255,255,hide?145:255),hide);
     if(j>=2&&n%2==0&&n<16)line(q,new Line2D.Double(x-d(a,6)/2,y,x+d(a,6)/2,y),1,new Color(40,219,240,175),false);
     if(n%4==0||j>=2){
      var pt=new Ellipse2D.Double(x-2,y-2,4,4);q.setColor(Color.WHITE);q.fill(pt);line(q,pt,1,new Color(navy),false);
     }
     if(n==16){
      double u=d(a,7),v=d(a,8);
      for(int t:new int[]{-1,1})line(q,new Line2D.Double(u-3,v-3*t,u+3,v+3*t),1.65f,new Color(244,59,55),false);
      if(j>=2)text(q,a[1],(int)x-6,(int)y+17+(Integer.parseInt(a[1].substring(1))%2)*14,11,navy);
     }
    }
    if(j==2||j==4||j==5){
     String[] prev=null;
     for(String row:Files.readAllLines(Path.of("guide.csv"))){
      var a=row.split(",");
      if(!a[0].equals(vs[i])||!a[1].startsWith(j==2?"F":j==4?"L":"B"))continue;
      if(Integer.parseInt(a[2])>=1)line(q,new Line2D.Double(d(prev,3),d(prev,4),d(a,3),d(a,4)),2,new Color(255,131,12),false);
      prev=a;
     }
    }
    q.dispose();
   }
   g.dispose();ImageIO.write(board,"png",out.resolve(vs[i]+".png").toFile());
   int xx=i%4*400,yy=55+i/4*742;
   text(z,labels[i],xx+14,yy+25,19,0xffffff);
   z.drawImage(board,xx+3,yy+34,xx+397,yy+737,402,96,798,802,null);
  }
  z.dispose();ImageIO.write(sheet,"png",new File("overview.png"));
 }
}