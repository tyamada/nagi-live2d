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
 // elbow, wrist and fingertip from the new sheet
 static int[][] src={{127,175,71,266,58,348},{585,173,526,264,517,343},null,{1645,181,1687,267,1703,336},{346,628,390,720,399,799},{760,622,815,718,828,799},null,{1447,622,1397,714,1381,799}};
 static int[][] dst={{81,98,88,132,94,163},{96,99,92,132,92,163},null,{173,100,169,132,170,162},{175,99,171,132,174,163},{173,99,166,132,168,163},null,{82,99,104,132,111,162}};
 static BufferedImage sheet;
 static BufferedImage correct(int j,BufferedImage a)throws Exception{
 var b=blank(W,H);var d=dst[j];var s=src[j];
 var donor=get("wave-013",views[j]);int sign=j==0||j==1||j==7?-1:1;
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){
 int col=a.getRGB(x,y);
 if(d!=null){
 int z=sign*(x-130);

 if(y>=95&&y<=143&&z>=1&&z<68){
 double[] waist={16,16,0,15,16,15,0,16},hip={29,24,0,28,29,25,0,31};
 double edge=waist[j]+(hip[j]-waist[j])*clamp((y-109)/34.)+max(0,106-y)*.36;
 int base=donor.getRGB(130+sign*min(z,12),y);
 base=mix(base,0x333342,clamp(.89-abs(z-edge)*.75));
 base=mix(base,-1,clamp((z-edge-.2)*.85));
 double t=clamp((y-95)/3.)*clamp((143-y)/4.)*clamp(z/4.);
 col=mix(col,base,t);}
 if(y>d[1]-5&&y<d[5]+4){
 int k=y<d[3]?0:2;
 double f=(y-d[k+1])*1./(d[k+3]-d[k+1]);
 double u=x-(d[k]+f*(d[k+2]-d[k]));
 double xx=s[k]+f*(s[k+2]-s[k])+u*2.55,yy=s[k+1]+f*(s[k+3]-s[k+1]);
 if(abs(u)<10){
 int rgb=sample(sheet,xx,yy);
 double alpha=clamp((755-(rgb>>16&255)-(rgb>>8&255)-(rgb&255))/54.);
 col=mix(col,rgb,alpha*clamp((y-d[1]+5)/4.));}}
 }
 if(d!=null){
 double r=hypot(x-d[0],y-d[1]);
 if(r<6)col=mix(col,0xffdfcc,clamp(6-r));
 if(j==7&&x<76&&y>94&&y<106)col=-1; if(j==7&&x<=82&&r<7.6)col=mix(col,mix(0x584547,0xffdfcc,clamp(6.8-r)),clamp(7.6-r));
 for(int i:new int[]{0,2}){
 double rad=i==0?3.2:2.6,dis=hypot(x-d[i],y-d[i+1]);
 col=mix(col,mix(0x555369,0xf5f5f5,clamp(rad-dis)),clamp(rad+1-dis));}}
 b.setRGB(x,y,col);}
 if(d!=null){var soft=blank(W,H);
 for(int y=0;y<H;y++)for(int x=1;x<W-1;x++)soft.setRGB(x,y,y>94&&y<168&&sign*(x-130)>0?crisp(b,x,y,-.4):b.getRGB(x,y));return soft;}
 return b;}
 static BufferedImage nativePatch(int j,BufferedImage b,String file)throws Exception{
 String v=views[j];
 var row=rows.stream().filter(l->l.startsWith("wave-033,"+v+",")).findFirst().get().split(",");
 var a=ImageIO.read(root.resolve(row[2]).toFile());int w=a.getWidth(),h=a.getHeight(),top=h,bot=0,l=w,r=0;
 for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(ink(a.getRGB(x,y))){top=min(top,y);bot=max(bot,y);}
 for(int y=bot-(bot-top)/24;y<=bot;y++)for(int x=0;x<w;x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}
 double sc=320./(bot-top+1);int sign=j==0||j==1||j==7?-1:1;
 for(int y=0;y<h;y++)for(int x=0;x<w;x++){
 double u=129.5+(x+.5-(l+r)/2.)*sc,t=(y+.5-top)*sc-.5;
 if(t<90||t>169||sign*(u-130)<0)continue;
 double alpha=clamp((t-90)/5)*clamp((169-t)/4)*clamp(sign*(u-130)/4);
 a.setRGB(x,y,0xff000000|mix(a.getRGB(x,y),sample(b,u,t),alpha));}
 ImageIO.write(a,"png",new File(file));return fit(new File(file),320);}
 static void save(BufferedImage b,String file)throws Exception{
 var pad=blank(280,352);var pg=pad.createGraphics();pg.drawImage(b,10,16,null);pg.dispose();ImageIO.write(pad,"png",new File(file));}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 sheet=ImageIO.read(new File("sheet.png"));
 var card=blank(1440,640);var g=card.createGraphics();
 try(var o=new PrintWriter("selection.csv")){
 o.println("pose,view,cell,method");
 for(int j=0;j<8;j++){
 String v=views[j];var a=get("wave-033",v);var b=correct(j,a);
 if(dst[j]!=null){b=nativePatch(j,b,"keys/wave-033-"+v+".png");o.println("wave-033,"+v+","+j+",release");}
 for(int k=0;k<2;k++)g.drawImage(k==0?a:b,j*180,k*320,j*180+180,k*320+320,40,0,220,320,null);
 }}
 Lift.run();ImageIO.write(card,"png",new File("compare.png"));}}
