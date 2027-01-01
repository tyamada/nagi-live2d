import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
class Chart {
 static Color old=new Color(173,96,47),cur=new Color(0,113,116),ink=new Color(29,47,68);
 public static void main(String[] args)throws Exception{
  var sets=java.util.List.of(Files.readAllLines(Path.of(args[0],"trio-body-anchor-v12","profiles.csv")),Files.readAllLines(Path.of("profiles.csv")));
  var out=new BufferedImage(1400,1060,BufferedImage.TYPE_INT_RGB);
  var g=out.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  g.setColor(Color.WHITE);g.fillRect(0,0,1400,1060);
  g.setColor(ink);g.setFont(new Font("SansSerif",1,31));g.drawString("顔の左右往復　｜　頬幅と短い横髪の変化",45,55);
  g.setFont(new Font("SansSerif",0,20));g.drawString("正面から見た97コマ　　F24・F72 で左右を向き、F48 で正面を通過",48,97);
  for(int j=0;j<2;j++){g.setColor(j==0?old:cur);g.fillRoundRect(1060+j*145,48,48,6,4,4);g.drawString("v"+(12+j),1120+j*145,58);}
  int[] cols={2,3,15,25,19,24},lo={100,94,160,160,0,0},hi={124,112,184,184,1000,900};
  String[] titles={"素体の頬幅（px）","髪を重ねた後に見える頬幅（px）","S2　見えている毛先の高さ（下向き、px）","S4　見えている毛先の高さ（下向き、px）","S2　見えている面積（画素）","S4　見えている面積（画素）"};
  for(int k=0;k<6;k++){
   int x=100+680*(k%2),y=180+295*(k/2);
   g.setFont(new Font("SansSerif",1,22));g.setColor(ink);g.drawString(titles[k],x-49,y-22);g.setFont(new Font("SansSerif",0,16));
   boolean invert=k==2||k==3;
   for(int j=0;j<=4;j++){
    int px=x+144*j;g.setColor(new Color(216,226,230));g.drawLine(px,y,px,y+192);
    g.setColor(ink);g.drawString("F"+(24*j),px-12,y+218);
   }
   for(int j=0;j<=3;j++){
    int py=y+64*j;g.setColor(new Color(216,226,230));g.drawLine(x,py,x+576,py);
    g.setColor(ink);g.drawString(""+(lo[k]+(hi[k]-lo[k])*(invert?j:3-j)/3),x-42,py+5);
   }
   for(int r=0;r<2;r++){
    var path=new Path2D.Double();
    for(int f=0;f<=96;f++){
     double v=Double.parseDouble(sets.get(r).get(f+1).split(",")[cols[k]]);
     double p=(v-lo[k])/(hi[k]-lo[k]);double Y=y+192*(invert?p:1-p);
     if(f==0)path.moveTo(x,Y);else path.lineTo(x+6*f,Y);
    }
    g.setColor(r==0?old:cur);g.setStroke(new BasicStroke(r==0?3:4,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(path);g.setStroke(new BasicStroke(1));
   }
  }
  g.setColor(ink);g.drawString("描画時の座標で測定。毛先は頭部基準。面積は頬の周辺に限り、前髪などに隠れた部分を除く。",49,1040);
  ImageIO.write(out,"png",new File("chart.png"));
 }
}
