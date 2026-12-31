import java.awt.*;import java.awt.image.*;import java.awt.geom.*;import java.io.*;import javax.imageio.*;
import static java.lang.Math.*;
class Lift extends Build{
 static void line(Graphics2D g,double x,double y,double u,double v,double w,int c){
 g.setStroke(new BasicStroke((float)w,1,1));g.setColor(new Color(c));g.draw(new Line2D.Double(x,y,u,v));}
 static void dot(Graphics2D g,double x,double y,double w){line(g,x,y,x,y,w+1.6,0x575365);line(g,x,y,x,y,w,0xf6f6f6);}
 static void run()throws Exception{
 var a=get("wave-013","right90");var b=get("wave-026","right90");
 var sheet=ImageIO.read(new File("lift.png"));var card=blank(1120,640);var gg=card.createGraphics();
 new File("between").mkdir();
 int[] prev=null;
 try(var log2=new PrintWriter("lift.csv")){
 log2.println("frame,elbowX,elbowY,wristX,wristY,upperProjected,foreProjected,armDelta");
 for(int i=0;i<=13;i++){
 double f=i/13.,t=f*f*(3-2*f);
 double sx=118,sy=63,ex=119.4-19.9*t-3*sin(PI*t),ey=109.5-14.1*t;
 double wx=123.3-5*t+6*sin(PI*t),wy=151.4-33*t;
 var z=blank(W,H);
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){
 int c=mix(a.getRGB(x,y),b.getRGB(x,y),t);
 if(y>51&&y<187){
 // Registered body and fabric below the moving arm

 if(y>=123)c=b.getRGB(x,y);
 if(y>=53&&y<=126){
 c=a.getRGB(x,y);
 if(x<128){
 double edge=113-abs(y-105)*.12+max(0,63-y)*.89;
 int fill=sample(a,129,y);
 c=mix(0xffffff,mix(0x423f51,fill,clamp(x-edge)),clamp(x-edge+1));
 if(y<61)c=mix(a.getRGB(x,y),c,clamp((y-53)/8.));}
 if(y>=121&&y<=126)c=mix(c,b.getRGB(x,y),clamp((y-121)/5.));}
 }
 z.setRGB(x,y,c);}
 var g=z.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
 double mx=(sx+ex)/2,my=(sy+ey)/2;
 for(int j=0;j<2;j++){
 int skin=j==0?0x4e4151:0xffdecb;double w=j==0?2:0;
 line(g,sx,sy,ex,ey,12+w,skin);line(g,ex,ey,wx,wy,10+w,skin);
 line(g,sx,sy,mx,my-5,16+w,j==0?0x373857:0x3979c8);}
 dot(g,sx,sy,7);dot(g,ex,ey,5.8);
 // Rotate the first hand around its wrist, preserving the finger outlines.
 double len=hypot(ex-sx,ey-sy);
 for(int y=54;y<96;y++)for(int x=87;x<135;x++){
 double u=((x-sx)*(ey-sy)-(y-sy)*(ex-sx))/len;
 double v=((x-sx)*(ex-sx)+(y-sy)*(ey-sy))/len;
 if(abs(u)<9&&v>0&&v<24&&v<len*.55&&abs(u)<8.6){
 int col=sample(sheet,266+u*4.7,110+v*110/(len*.55));
 if((col&255)-(col>>16&255)>45||v>len*.51)z.setRGB(x,y,col);}}
 dot(g,sx,sy,7);
 double ang=t*1.49;
 for(int y=90;y<190;y++)for(int x=85;x<164;x++){
 double dx=x-wx,dy=y-wy,u=(dx*cos(ang)-dy*sin(ang)),v=dx*sin(ang)+dy*cos(ang);
 if(v<0||v>31-5*t||abs(u)>8)continue;
 double xx=297+u*5.2,yy=536+v*160/(31-5*t);
 int c=sample(sheet,xx,yy);
 if((c>>16&255)-(c&255)>12)z.setRGB(x,y,c);
 else if((c>>16&255)<90&&(c>>8&255)<85)z.setRGB(x,y,c);}
 dot(g,wx,wy,5.6);g.dispose();
 var soft=blank(W,H);
 for(int y=0;y<H;y++)for(int x=1;x<W-1;x++){
 int c=y>=53&&y<186?crisp(z,x,y,-.53):z.getRGB(x,y);
 c=mix(c,a.getRGB(x,y),clamp(1-i/2.0));
 c=mix(c,b.getRGB(x,y),clamp(1-(13-i)/2.0));
 soft.setRGB(x,y,c);}
 z=soft;
 if(i==0)z=a;else if(i==13)z=b;else save(z,String.format("between/wave-%03d-right90.png",i+13));
 var mask=measure(z);int n=0,h=0;if(prev!=null)for(int q=55*W;q<181*W;q++)if(mask[q]>1||prev[q]>1){n++;if(mask[q]!=prev[q])h++;}
 log2.printf("%d,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f%n",i+13,ex,ey,wx,wy,hypot(ex-sx,ey-sy),hypot(ex-wx,ey-wy),100.*h/max(1,n));prev=mask;
 int x=i%7*160,y=i/7*320;gg.drawImage(z,x,y,x+160,y+320,50,0,210,320,null);
 }}ImageIO.write(card,"png",new File("transition.png"));}}
