import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
import java.nio.file.*;
import static java.lang.Math.*;
class Fix extends Check {
 static final int[] ids={526,606,1166};
 // wrist, elbow and shoulder control points (body x/y and sheet x/y)
 static final double[][] controls={
 {62,101,222,397, 86,91,360,302, 109,64,477,170},
 {69,92,211,878, 91,94,373,880, 109,64,477,731},
 {84,79,264,1355, 94,96,368,1453, 109,64,477,1292}};
 static BufferedImage src;
 static int sample(int k,int x,int y){
 var p=controls[k];int[] rgb=new int[3];
 for(int a=0;a<5;a++)for(int b=0;b<5;b++){
 double xx=x+(a-2)*.2, yy=y+(b-2)*.2;
 if(k==2&&xx<98&&yy>99)yy-=(yy-99)*.32;
 int j=xx<p[4]?0:4;
 double f=max(0,min(1,(xx-p[j])/(p[j+4]-p[j])));
 double u=p[j+2]+f*(p[j+6]-p[j+2])+min(0,xx-p[0])*(k==2?5.5:4.55)+max(0,xx-p[8])*5;
 double v=p[j+3]+f*(p[j+7]-p[j+3])+(yy-p[j+1]-f*(p[j+5]-p[j+1]))*(xx<p[4]?5.1:4.65);
 int c=u<0||v<k*561||v>k*561+550?0xffffff:src.getRGB((int)u,(int)v);
 for(int i=0;i<3;i++)rgb[i]+=c>>(8*i)&255;
 }
 return rgb[0]/25|(rgb[1]/25<<8)|(rgb[2]/25<<16);
 }
 public static void main(String[]args)throws Exception{
 String d=args[0];load(d);System.setProperty("prior","true");src=ImageIO.read(new File("plate.png"));Files.createDirectories(Path.of("tiles"));
 var grid=blank(1080,720);var g=grid.createGraphics();
 try(var log=new PrintWriter("changes.csv")){
 for(int k=0;k<3;k++){
 int id=ids[k];var old=tile(d,id);var ref=tile(d,-(id/5+1));var result=blank(W,H+16);var pen=result.createGraphics();pen.drawImage(old,0,16,null);pen.dispose();
 var z=result.getSubimage(0,16,W,H);
 for(int y=36;y<120;y++)for(int x=0;x<116;x++){
 if(y<56&&x>111)continue;
 int c=sample(k,x,y);
 if(y>=103&&x>=98){
 int edge=(int)round(112-(y-103)*.23);
 if(y>=115&&x>=edge+1)continue;
 c=x<edge?0xffffff:x==edge?0x495671:0xb6dcf6;
 }
 if(x>=109&&y>=56&&y<=61){
 double border=61-.45*(x-109);
 c=y<border-1?0xffffff:y<border?0x465166:0xb6dcf6;
 }
 z.setRGB(x,y,c);
 }
 for(int y=120;y<H;y++)for(int x=0;x<W;x++)if(z.getRGB(x,y)!=old.getRGB(x,y))throw new AssertionError();
 ImageIO.write(result,"png",new File("tiles/"+id+".png"));log.println(id+",left45-sleeve");
 int j=0;for(var im:new BufferedImage[]{ref,old,z}){
 int xx=j*360,yy=k*240;g.drawImage(im,xx,yy,xx+360,yy+240,20,25,200,145,null);g.setColor(Color.BLACK);g.drawString("F"+new int[]{38,40,54}[k]+"   "+new String[]{"v47","v9","v10"}[j++],xx+8,yy+18);}
 }}g.dispose();ImageIO.write(grid,"png",new File("proof.png"));
 }}
