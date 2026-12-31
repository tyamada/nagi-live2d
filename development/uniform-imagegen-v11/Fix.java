import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
import java.nio.file.*;
import static java.lang.Math.*;
class Fix extends Check {
 static final int[] ids={486,526,566,606,646,1126,1166,1206};
 // Paired wrist, elbow and shoulder positions, hand scale, source row and column.
 static final double[][] controls={
 {51,109,195,310,87,91,288,206,110,63,369,90,3.1,0,0},
 {},
 {65,97,807,235,88,91,928,203,109,64,1002,90,3.25,0,1},
 {},
 {74,76,204,531,96,98,295,622,110,63,369,488,3.85,1,0},
 {88,87,878,601,97,97,967,632,110,63,1002,488,6.1,1,1},
 {84,79,209,967,94,96,307,1025,110,63,369,885,4.55,2,0},
 {83,89,815,1021,97,96,937,1025,110,63,1002,885,4.9,2,1}};
 static BufferedImage src;
 static int sample(int k,int x,int y){
 var p=controls[k];int[] rgb=new int[3];
 for(int a=0;a<5;a++)for(int b=0;b<5;b++){
 double xx=x+(a-2)*.2, yy=y+(b-2)*.2;
 int j=xx<p[4]?0:4;
 double f=max(0,min(1,(xx-p[j])/(p[j+4]-p[j])));
 double u=p[j+2]+f*(p[j+6]-p[j+2])+min(0,xx-p[0])*p[12]+max(0,xx-p[8])*3.7;
 double v=p[j+3]+f*(p[j+7]-p[j+3])+(yy-p[j+1]-f*(p[j+5]-p[j+1]))*4.2;
 if(k>=4&&yy>p[5]-6&&abs(xx-p[4])<10){
 double t=max(0,min(1,(yy-p[5]+6)/6))*min(1,(10-abs(xx-p[4]))/4);
 u+=t*(p[6]+(xx-p[4])*5.3-u);
 v+=t*(p[7]+(yy-p[5])*5.7-v);
 }
 if(k==6&&xx>82&&xx<95&&yy<96){
 double f2=min(1,min((xx-82)/4,(95-xx)/4));
 double center=967+58*(xx-84)/10;
 v+=(center-v)*.35*f2;
 }
 int c=u<p[14]*661||v<p[13]*396||v>p[13]*396+390?0xffffff:src.getRGB((int)u,(int)v);
 for(int i=0;i<3;i++)rgb[i]+=c>>(8*i)&255;
 }
 return rgb[0]/25|(rgb[1]/25<<8)|(rgb[2]/25<<16);
 }
 public static void main(String[]args)throws Exception{
 String d=args[0];load(d);System.setProperty("prior","true");src=ImageIO.read(new File("plate.png"));Files.createDirectories(Path.of("tiles"));
 var grid=blank(1080,1920);var g=grid.createGraphics();
 try(var log=new PrintWriter("changes.csv")){
 for(int k=0;k<8;k++){
 int id=ids[k];var old=tile(d,id);var ref=tile(d,-(id/5+1));var result=blank(W,H+16);var pen=result.createGraphics();pen.drawImage(old,0,16,null);pen.dispose();
 var z=result.getSubimage(0,16,W,H);
 for(int y=36;y<134;y++)for(int x=0;x<116;x++){
 if(k==1||k==3){
 if(k==1&&x<60&&y>=80)z.setRGB(x,y,old.getRGB((int)round(60+(x-60)*.88),y+(int)round(3*min(1.,(60-x)/8.))));
 if(k==3&&x<67&&y>=65)z.setRGB(x,y,old.getRGB(max(0,(int)round(67+(x-67)*1.065)),y));
 continue;
 }
 if(y>=116&&k!=0&&x>99)continue;
 if(y<56&&x>111)continue;
 int c=sample(k,x,y);
 if(k>=4&&y>=106&&x<104)c=0xffffff;
 if(k>=4&&y>controls[k][5]+1&&x>=84&&x<105){
 double dist=hypot(x-controls[k][4],y-controls[k][5]);
 if(dist>6.0){if(y>=controls[k][5]+4||dist>8)c=0xffffff;}
 else if(dist>5.1&&y>=controls[k][5]+4)c=0x293d68;
 else if(dist>3.0)c=0x32589c;
 }
 if(y>=103&&x>=(k<4?98:104)){
 int edge=(int)round(112-(y-103)*(k==0?.31:.23));
 if(y>=115&&x>=edge+1&&k!=0)continue;
 c=x<edge?0xffffff:x==edge?0x495671:0xb6dcf6;
 }
 if(x>=109&&y>=56&&y<=61){
 double border=61-.45*(x-109);
 c=y<border-1?0xffffff:y<border?0x465166:0xb6dcf6;
 }
 z.setRGB(x,y,c);
 }
 if(k==0)for(int y=101;y<=132;y++)for(int x=114;x<126;x++){
 int c=old.getRGB(x,y);
 if((c>>16&255)>(c&255)+4&&x>=121)continue;
 z.setRGB(x,y,0xb6dcf6);
 }
 for(int y=134;y<H;y++)for(int x=0;x<W;x++)if(z.getRGB(x,y)!=old.getRGB(x,y))throw new AssertionError();
 ImageIO.write(result,"png",new File("tiles/"+id+".png"));log.println(id+",left45-sleeve");
 int j=0;for(var im:new BufferedImage[]{ref,old,z}){
 int xx=j*360,yy=k*240;g.drawImage(im,xx,yy,xx+360,yy+240,0,25,180,145,null);g.setColor(Color.BLACK);g.drawString("F"+(38+(id-526)/40)+"   "+new String[]{"v47","v10","v11"}[j++],xx+8,yy+18);}
 }}g.dispose();ImageIO.write(grid,"png",new File("proof.png"));
 }}
