import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
class Preview {
 static BufferedImage im=new BufferedImage(1600,900,BufferedImage.TYPE_3BYTE_BGR);
 static Graphics2D g=im.createGraphics();
 static int navy=0x14293b,ink=0x21364b,grey=0x50677c,teal=0x007b75,orange=0xcd551d,purple=0x7150b7;
 static void color(int c){g.setColor(new Color(c));}
 static void label(String s,int x,int y,int size,int c){
  color(c);g.setFont(new Font("Meiryo",Font.BOLD,size));g.drawString(s,x,y);
 }
 static void line(double a,double b,double x,double y,float w,int color){
  g.setStroke(new BasicStroke(w,1,1));color(color);g.draw(new Line2D.Double(a,b,x,y));
 }
 static void dot(double a,double b,double r,int c){color(c);g.fill(new Ellipse2D.Double(a-r,b-r,2*r,2*r));}
 static void panel(int left,int width,String title){
  color(0xffffff);g.fillRoundRect(left,108,width,692,18,18);
  label(title,left+24,151,22,ink);line(left+24,168,left+width-24,168,1,0xdfe8eb);
  g.setClip(left,173,width,621);
 }
 static void plot(DataInputStream in,int x,int w,String title)throws Exception{
  panel(x,w,title);
  for(int j=0;j<4;j++){
   int n=in.readInt();
   for(int i=0;i<n;i++){
    double a=in.readFloat()+x,b=in.readFloat(),c=in.readFloat()+x,d=in.readFloat();
    int col=new int[]{0xb5a3da,orange,teal,navy}[j];
    if(j==3){
     color(0x52677b);g.setStroke(new BasicStroke(1.6f,1,1,10,new float[]{4,4},0));g.draw(new Line2D.Double(a,b,c,d));
     dot(a,b,5,teal);dot(c,d,4,orange);
    }else{
     line(a,b,c,d,j==0?1.45f:j==1?1.65f:2.6f,col);
     if(j>0)dot(c,d,j==1?2.4:3.1,col);
     if(j==0&&i%16==0)dot(a,b,3,purple);
    }
   }
  }g.setClip(null);
 }
 public static void main(String[] args)throws Exception{
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
  String[] motions={"あいさつ","説明","お礼","左右の重心移動","顔の左右往復","口の開閉"};
  try(var in=new DataInputStream(new BufferedInputStream(new FileInputStream("scratch/inspect.bin")));var out=new BufferedOutputStream(System.out)){
   for(int j=0;j<512;j++){
    int m=in.readInt(),f=in.readInt();String id=m<0?"待機姿勢":motions[m];
    color(0xeff4f6);g.fillRect(0,0,1600,900);color(navy);g.fillRect(0,0,1600,87);
    label("NAGI",30,55,31,0x79ddd0);label("共通座標 v1  ／  接続の確認",162,53,22,0xffffff);
    label(id,714,56,29,0xffffff);label(String.format("F%03d",f),1432,56,30,0x79ddd0);
    plot(in,20,458,"正面  ／  全身");plot(in,492,540,"正面  ／  上半身");plot(in,1046,534,"右側面  ／  上半身");
    label("● 素体",36,856,21,teal);label("● 制服",174,856,21,orange);label("● 毛束",313,856,21,purple);
    label("┄  素体と制服の対応点",456,856,20,grey);
    label("制御点の比較    /    毛束は中間補間を含む",1065,856,19,grey);
    color(0x128c85);g.fillRect(0,893,1600*j/511,7);
    if(j==0||j==48||j==208)javax.imageio.ImageIO.write(im,"png",new File("scratch/frame"+j+".png"));
    if(j!=0)out.write(((DataBufferByte)im.getRaster().getDataBuffer()).getData());
   }
  }
 }
}
