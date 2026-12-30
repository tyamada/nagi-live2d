import java.awt.*;import java.awt.image.*;import javax.imageio.*;import java.io.*;
class Board{
 static Graphics2D g;
 static void cut(String file,int x,int y,int w,int h,int u,int v,int s,int t)throws Exception{
 g.drawImage(ImageIO.read(new File(file+".png")),u,v,u+s,v+t,x,y,x+w,y+h,null);
 }
 public static void main(String[] args)throws Exception{
 var im=new BufferedImage(1136,1210,1);g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);g.setColor(new Color(0xeaf0f6));g.fillRect(0,0,1136,1210);
 g.setColor(new Color(0x16334b));g.setFont(new Font("Yu Gothic",1,27));g.drawString("瀬尾 凪　／　お礼と顔の左右往復",30,45);
 g.setFont(new Font("Yu Gothic",1,20));
 for(int i=0;i<3;i++){
 int y=103+i*366;String id=new String[]{"bow-040","turn-026","turn-072"}[i];
 g.drawString(new String[]{"お礼  F40　頭頂","左向き  F26　画面左の目","右向き  F72　画面右の目"}[i],32,y-16);
 g.drawString("着色版の合成",398,y-16);g.drawString(i==0?"検証用　根元の高さを固定":"検証用　髪の回転を弱める",764,y-16);
 for(int j=0;j<3;j++)cut((j<2?"test-":i==0?"roots-":"half-")+id,j==0?0:340,0,340,312,32+366*j,y,340,312);
 }
 g.drawString("左列は髪を重ねる前の素体。右列は原因を調べるための試験描画で、モデルには未反映。",30,1183);
 g.dispose();ImageIO.write(im,"png",new File("diagnosis.png"));
 }}
