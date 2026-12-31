import java.io.*;
import java.nio.file.*;
import java.awt.image.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Build extends Inspect{
 static Path root;static java.util.List<String> rows;
 static double clamp(double t){return max(0,min(1,t));}
 static int sample(BufferedImage a,double x,double y){
 int i=(int)x,j=(int)y;if(x<0||y<0||i+1>=a.getWidth()||j>=a.getHeight())return -1;
 int k=min(j+1,a.getHeight()-1),v=0;double u=x-i,w=y-j;
 for(int s=0;s<=16;s+=8)v|=(int)round((1-w)*((1-u)*(a.getRGB(i,j)>>s&255)+u*(a.getRGB(i+1,j)>>s&255))+w*((1-u)*(a.getRGB(i,k)>>s&255)+u*(a.getRGB(i+1,k)>>s&255)))<<s;
 return v;}
 static BufferedImage get(String p,String v)throws Exception{
 var r=rows.stream().filter(l->l.startsWith(p+","+v+",")).findFirst().get().split(",");
 return fit(root.resolve(r[2]).toFile(),320);}
 static int[] edges(BufferedImage a,int y){int l=W,r=0;for(int x=0;x<W;x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}return new int[]{l,r};}
 static int mix(int a,int b,double t){int c=0;for(int s=0;s<24;s+=8)c|=(int)round((a>>s&255)*(1-t)+(b>>s&255)*t)<<s;return c;}

 static int crisp(BufferedImage a,int x,int y,double amount){
 int v=0;
 for(int s=0;s<24;s+=8){int mid=a.getRGB(x,y)>>s&255;
 double avg=((a.getRGB(x-1,y)>>s&255)+(a.getRGB(x+1,y)>>s&255)+(a.getRGB(x,y-1)>>s&255)+(a.getRGB(x,y+1)>>s&255))*.25;
 v|=(int)max(0,min(255,round(mid+amount*(mid-avg))))<<s;}
 return v;}

 static String[] views="front left45 left90 left135 back right135 right90 right45".split(" ");

 static BufferedImage sheet;
 static String pose;
 static int[][] src={{254,184,218,242},{737,185,702,242},{239,543,190,597},{725,545,676,599},{227,901,168,950},{715,903,659,955},{214,1256,144,1295},{702,1256,630,1296}};
 static int[][] dst={{89,94,68,129},{74,93,76,130},{89,94,60,122},{73,93,56,127},{88,93,56,117},{72,92,46,119},{87,91,51,109},{72,91,40,111}};
 static BufferedImage correct(int n,BufferedImage a)throws Exception{
 var b=blank(W,H);boolean right=n%2==1;
 var donor=get("wave-033",right?"right45":"left45");
 int[] s=src[n],d=dst[n];
 double angle=atan2(s[3]-s[1],s[2]-s[0])-atan2(d[3]-d[1],d[2]-d[0]);
 double ratio=hypot(s[2]-s[0],s[3]-s[1])/hypot(d[2]-d[0],d[3]-d[1]);
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){
 int col=a.getRGB(x,y);
 if(y>=89&&y<=145&&x<131){
 double edge=(right?107:114)-(y<107?(right?-.18:.31):.26)*abs(y-107);
 int mid=donor.getRGB(right?122:120,y);if(y<121&&x>edge+2)mid=donor.getRGB(max(x,right?121:116),y);
 if(y>122)mid=donor.getRGB(125,y);
 int base=mix(-1,mix(0x3e3e53,mid,clamp(x-edge)),clamp(x-edge+1));
 double t=clamp((y-89)/6.)*clamp((139-y)/2.)*clamp((131-x)/5.);
 if(y>=132&&x<96)t=1; if(n==0&&x>=80&&x<95&&y>135)base=-1;col=mix(col,base,t);}
 if(y>=81&&y<172&&x<d[0]+14){
 double dx=x-d[0],dy=y-d[1],len=hypot(d[2]-d[0],d[3]-d[1]);
 double along=(dx*(d[2]-d[0])+dy*(d[3]-d[1]))/len;
 double side=(dx*(d[3]-d[1])-dy*(d[2]-d[0]))/len;
 if(dy<0&&abs(dx)<7&&dy>-6&&dx>-4&&dx<5)col=0xffdfcb; if(dx>2&&dy>0&&dx<8&&dy<5&&hypot(dx,dy)>6)col=mix(0x554455,-1,clamp(hypot(dx,dy)-6.5)); if(dx<0&&hypot(dx,dy)<7.6)col=mix(col,0x564553,clamp(7.6-hypot(dx,dy))); if(along>=-3&&along<len+34&&abs(side)<(along<len-2?10:24)){
 double r=along<len?ratio:2.24;
 double u=(along<len?s[0]:s[2])+r*((x-(along<len?d[0]:d[2]))*cos(angle)-(y-(along<len?d[1]:d[3]))*sin(angle));
 double v=(along<len?s[1]:s[3])+r*((y-(along<len?d[1]:d[3]))*cos(angle)+(x-(along<len?d[0]:d[2]))*sin(angle));
 int rgb=sample(sheet,u,v);
 if(u<s[0]+20&&!(n==0&&x>=80&&y>132))col=mix(col,rgb,clamp((750-(rgb>>16&255)-(rgb>>8&255)-(rgb&255))/60.)*clamp((along+5)/3));}
 double rad=hypot(dx,dy);
 col=mix(col,0xffdfcb,clamp(6.9-rad));
 for(int h:new int[]{0,2}){double dis=hypot(x-d[h],y-d[h+1]),rr=h==0?3.3:2.85;
 col=mix(col,mix(0x575266,0xfafafa,clamp(rr-dis)),clamp(rr+1-dis));}
 }
 if(n==0&&x>81&&x<96&&y>133)col=-1; b.setRGB(x,y,col);}
 return b;}
 static BufferedImage bridge(BufferedImage a,String v)throws Exception{
 var b=blank(W,H);var donor=get("wave-039",v);boolean left=v.equals("left45");
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){
 double w=clamp((y-54)/8.)*clamp((124-y)/9.)*clamp((130-x)/6.);
 double f=clamp((102.-x)/44.);
 int col=sample(donor,x+(left?4:2)+f*(left?7:13),y-(left?15:16)*f);
 b.setRGB(x,y,mix(a.getRGB(x,y),col,w));}var g=b.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);Lift.dot(g,left?87:85,left?91:106,5.5);Lift.dot(g,left?62:70,left?101:110,4.6);g.dispose();
 return b;}
 static BufferedImage nativePatch(int j,BufferedImage b,String file)throws Exception{
 String v=views[j];
 var row=rows.stream().filter(l->l.startsWith(pose+","+v+",")).findFirst().get().split(",");
 var a=ImageIO.read(root.resolve(row[2]).toFile());int w=a.getWidth(),h=a.getHeight(),top=h,bot=0,l=w,r=0;
 for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(ink(a.getRGB(x,y))){top=min(top,y);bot=max(bot,y);}
 for(int y=bot-(bot-top)/24;y<=bot;y++)for(int x=0;x<w;x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}
 double sc=320./(bot-top+1);int sign=j==0||j==1||j==7?-1:1;
 var out=blank(w+160,h);out.createGraphics().drawImage(a,80,0,null);for(int y=0;y<h;y++)for(int x=-80;x<w;x++){
 double u=129.5+(x+.5-(l+r)/2.)*sc,t=(y+.5-top)*sc-.5;
 double lo=pose.equals("wave-038")?56:81;if(t<lo||t>173||sign*(u-130)<0)continue;
 double alpha=clamp((t-lo)/5)*clamp((173-t)/4)*clamp(sign*(u-130)/4);
 out.setRGB(x+80,y,0xff000000|mix(out.getRGB(x+80,y),sample(b,u,t),alpha));}
 ImageIO.write(out,"png",new File(file));return fit(new File(file),320);}
 static void save(BufferedImage b,String file)throws Exception{
 var pad=blank(280,352);var pg=pad.createGraphics();pg.drawImage(b,10,16,null);pg.dispose();ImageIO.write(pad,"png",new File(file));}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 sheet=ImageIO.read(new File("sheet.png"));

 var card=blank(1400,680);var g=card.createGraphics();
 try(var o=new PrintWriter("selection.csv")){
 o.println("pose,view,cell,method");
 for(int i=0;i<7;i++)for(int j=0;j<2;j++){
 pose="wave-0"+(i+33);String v=views[j==0?1:7];var a=get(pose,v);var b=a;
 if(i>0&&i<5){int n=2*(i-1)+j;b=nativePatch(j==0?1:7,correct(n,a),"keys/"+pose+"-"+v+".png");o.println(pose+","+v+","+n+",reach");}
 if(i==5){b=nativePatch(j==0?1:7,bridge(a,v),"keys/"+pose+"-"+v+".png");o.println(pose+","+v+",,bridge");}
 for(int k=0;k<2;k++){int y=(2*j+k)*170;g.drawImage(k==0?a:b,i*200,y,i*200+200,y+170,0,30,200,200,null);}
 }}
 Lift.run();ImageIO.write(card,"png",new File("compare.png"));}}
