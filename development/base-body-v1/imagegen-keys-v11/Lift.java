import java.awt.*;import java.awt.image.*;import java.awt.geom.*;import java.io.*;import javax.imageio.*;
import static java.lang.Math.*;
class Lift extends Build{
 static void line(Graphics2D g,double x,double y,double u,double v,double w,int c){
 g.setStroke(new BasicStroke((float)w,1,1));g.setColor(new Color(c));g.draw(new Line2D.Double(x,y,u,v));}
 static void dot(Graphics2D g,double x,double y,double w){line(g,x,y,x,y,w+1.6,0x575365);line(g,x,y,x,y,w,0xf6f6f6);}
 static void run()throws Exception{
 var a=get("wave-013","right90");var b=get("wave-026","right90");
 var sheet=ImageIO.read(new File("lift.png"));var card=blank(1120,640);var gg=card.createGraphics();
 new File("between").mkdir();var details=blank(1440,672);var dg=details.createGraphics();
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
 double ang=t*1.49;
 // Fourfold sampling in local limb coordinates; use a curved cuff and inked sleeve hem.
 for(int y=53;y<188;y++)for(int x=82;x<165;x++){
 double U=((x-sx)*(ey-sy)-(y-sy)*(ex-sx))/len,V=((x-sx)*(ex-sx)+(y-sy)*(ey-sy))/len;
 double A=(x-wx)*cos(ang)-(y-wy)*sin(ang),B=(x-wx)*sin(ang)+(y-wy)*cos(ang);
 boolean sleeve=V>=-1&&V<29&&abs(U)<10;
 if(!sleeve&&(abs(A)>10||B<0||B>34))continue;
 int R=0,G=0,L=0;
 for(int m=0;m<4;m++)for(int n=0;n<4;n++){
 double xx=x+(m-1.5)/4.,yy=y+(n-1.5)/4.;
 int c=z.getRGB(x,y);
 if(sleeve){
 double u=((xx-sx)*(ey-sy)-(yy-sy)*(ex-sx))/len,v=((xx-sx)*(ex-sx)+(yy-sy)*(ey-sy))/len;
 double hem=23.6-.13*t*20+.022*u*u;
 if(v>0&&abs(u)<8.9&&v<hem+1){
 c=sample(sheet,266+4.37*u,110+v*98/hem);
 if(abs(u)>7.98||v>hem-.08)c=0x28354d;
 else if(v>hem-1.7&&v<hem-1.12)c=0x325581;
 }else if(v>hem&&abs(u)<8.9)c=abs(u)<6?0xf7cbb9:abs(u)<7?0x4e4151:x<110?-1:0xc0c7d7;
 }else{
 double u=(xx-wx)*cos(ang)-(yy-wy)*sin(ang),v=(xx-wx)*sin(ang)+(yy-wy)*cos(ang);
 double X=297+u*5.2,Y=536+v*163/(31-5*t);
 if(v>=0&&Y<700&&X>260&&X<342){
 int ink=sample(sheet,X,Y);int r=ink>>16&255,h=ink>>8&255,b2=ink&255;
 if(r>b2+8||r<72&&h<80||h<106&&r<123)c=ink;
 }}R+=c>>16&255;G+=c>>8&255;L+=c&255;}
 z.setRGB(x,y,(R/16<<16)|(G/16<<8)|(L/16));}
 dot(g,sx,sy,7);
 dot(g,wx,wy,5.6);g.dispose();
 var soft=blank(W,H);
 for(int y=0;y<H;y++)for(int x=1;x<W-1;x++){
 int c=y>=53&&y<186?crisp(z,x,y,(y<90&&x<128||hypot(x-wx,y-wy)<34)?-.08:-.53):z.getRGB(x,y);
 double target=max(clamp((17-abs(y-84))/7.)*clamp((20-abs(x-112))/6.),clamp((41-hypot(x-wx,y-wy))/6.)*clamp(((x-wx)*sin(ang)+(y-wy)*cos(ang)+15)/11.));
 if((i==1||i==12)&&target>0)c=mix(c,crisp(z,x,y,y<95?(i==1?-.23:-.15):-.09),target);
 c=mix(c,a.getRGB(x,y),clamp(1-i/2.0)*(1-target));
 c=mix(c,b.getRGB(x,y),clamp(1-(13-i)/2.0)*(1-target));
 if(i==1||i==12){
 int end=(i==1?a:b).getRGB(x,y);
 double lock=max(clamp((10-abs(y-(i==1?87:81)))/4.)*clamp((15-abs(x-(i==1?118:108)))/4.),clamp((12-abs((x-wx)*cos(ang)-(y-wy)*sin(ang)))/4.)*clamp(((x-wx)*sin(ang)+(y-wy)*cos(ang)+6)/5.));
 if(y>52&&y<187)c=mix(c,end,(i==1?.34:.46)*(1-lock));
 }
 soft.setRGB(x,y,c);}
 if(i==1||i==12){
 var before=soft;soft=blank(W,H);
 for(int y=0;y<H;y++)for(int x=1;x<W-1;x++)soft.setRGB(x,y,y>71&&y<186?crisp(before,x,y,.08*clamp((y-71)/6.)):before.getRGB(x,y));}
 z=soft;
 if(i==0)z=a;else if(i==13)z=b;else save(z,String.format("between/wave-%03d-right90.png",i+13));
 if(i>0&&i<13){
 var old=ImageIO.read(root.resolve(String.format("between/wave-%03d-right90.png",i+13)).toFile());
 for(int h=0;h<2;h++){
 int x=(i-1)%6*240,y=(i-1)/6*336+h*168;
 int dx=h==0?10:0,dy=h==0?16:0;
 var im=h==0?old:z;
 dg.drawImage(im,x,y,x+120,y+168,92+dx,53+dy,132+dx,109+dy,null);
 dg.drawImage(im,x+120,y,x+240,y+168,112+dx,(int)wy-14+dy,152+dx,(int)wy+42+dy,null);
 }}
 var mask=measure(z);int n=0,h=0;if(prev!=null)for(int q=55*W;q<181*W;q++)if(mask[q]>1||prev[q]>1){n++;if(mask[q]!=prev[q])h++;}
 log2.printf("%d,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f%n",i+13,ex,ey,wx,wy,hypot(ex-sx,ey-sy),hypot(ex-wx,ey-wy),100.*h/max(1,n));prev=mask;
 int x=i%7*160,y=i/7*320;gg.drawImage(z,x,y,x+160,y+320,50,0,210,320,null);
 }}ImageIO.write(details,"png",new File("detail.png"));ImageIO.write(card,"png",new File("transition.png"));}}
