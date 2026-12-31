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
 static double blend=.5,ratio=.5;
 static double[] marks={180,216.5,295,319};
 static double[] other={180,211.5,293,319};
 static double at(double y,double t,boolean later){
 for(int i=1;i<4;i++){
 double lo=marks[i-1]*(1-t)+other[i-1]*t,hi=marks[i]*(1-t)+other[i]*t;
 if(y<=hi){var a=later?other:marks;return a[i-1]+(a[i]-a[i-1])*(y-lo)/(hi-lo);}}
 return y;}
 static double[] line(BufferedImage a,double y){
 double l=0,r=0;
 for(int i=-2;i<=2;i++){
 double yy=max(0,min(319,y+i));int n=(int)yy;
 var e=edges(a,n);var f=edges(a,min(n+1,319));
 l+=(e[0]+(f[0]-e[0])*(yy-n))*(3-abs(i))/9.;
 r+=(e[1]+(f[1]-e[1])*(yy-n))*(3-abs(i))/9.;}
 return new double[]{l,r};}
 static double[][] shift={{2,-2},{-2,-2},{0,0},{-1,-2}};
 static int crisp(BufferedImage a,int x,int y,double amount){
 int v=0;
 for(int s=0;s<24;s+=8){int mid=a.getRGB(x,y)>>s&255;
 double avg=((a.getRGB(x-1,y)>>s&255)+(a.getRGB(x+1,y)>>s&255)+(a.getRGB(x,y-1)>>s&255)+(a.getRGB(x,y+1)>>s&255))*.25;
 v|=(int)max(0,min(255,round(mid+amount*(mid-avg))))<<s;}
 return v;}
 static BufferedImage draw(BufferedImage orig,int cell,double t,BufferedImage start,BufferedImage end){
 var b=blank(W,H);var q=shift[cell];var temp=blank(W,H);
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){
 double w=clamp((y-101)/32.)*clamp((185-y)/19.);
 w*=cell==0?clamp((x-104)/17.)*clamp((149-x)/10.):clamp((x-124)/19.);
 temp.setRGB(x,y,sample(orig,x-w*q[0],y-w*q[1]));}
 for(int y=0;y<200;y++)for(int x=5;x<W-5;x++){
 double w=clamp((y-68)/13.)*clamp((180-y)/14.);
 b.setRGB(x,y,w==0?orig.getRGB(x,y):crisp(temp,x,y,w*(cell==0?1.5:cell==3?.86:.40)));}
 for(int y=187;y<H;y++){
 double u=cell==3?t-.14*clamp(abs(y-215)/25.):t; double s=at(y,u,false),z=at(y,u,true);var e=line(start,s);var f=line(end,z);
 double w=clamp((y-187)/12.);var h=line(orig,min(y,199));
 double l=(1-w)*h[0]+w*(e[0]*(1-u)+f[0]*u),r=(1-w)*h[1]+w*(e[1]*(1-u)+f[1]*u);
 for(int x=60;x<200;x++){
 double v=(x-l)/(r-l);
 int a=sample(start,e[0]+v*(e[1]-e[0]),s),d=sample(end,f[0]+v*(f[1]-f[0]),z);
 b.setRGB(x,y,mix(orig.getRGB(x,y),mix(a,d,ratio),w));}}
 var result=blank(W,H);
 for(int y=0;y<H;y++)for(int x=3;x<W-3;x++)
 result.setRGB(x,y,y<194||y>=319?b.getRGB(x,y):crisp(b,x,y,blend));
 return result;}
 static double diff(int[] p,int[] q,int l,int h){int n=0,k=0;for(int i=l*W;i<h*W;i++)if(p[i]>1||q[i]>1){n++;if(p[i]!=q[i])k++;}return 100.*k/n;}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 var card=blank(1200,1280);var g=card.createGraphics();
 try(var o=new PrintWriter("selection.csv")){
 o.println("pose,view,cell,method");
 for(int j=0;j<2;j++){
 String m=j==0?"wave-0":"explain-0";int f=j==0?31:12;
 var start=get(m+f,"right90");var end=get(m+(f+5),"right90");
 int[] prev=null;
 for(int i=0;i<6;i++){
 String p=m+(f+i);var a=get(p,"right90");var b=a;
 int c=(j==0?new int[]{-1,-1,0,1,-1,-1}:new int[]{-1,-1,-1,3,-1,-1})[i];
 if(c>=0){double t=j==0?(i-1)/3.:.5;
 blend=j==0?1:.4;ratio=c==0?.30:c==1?.7:.45; b=draw(a,c,t,get(m+(j==0?32:14),"right90"),get(m+(j==0?35:16),"right90"));var pad=blank(280,352);var pg=pad.createGraphics();pg.drawImage(b,10,16,null);pg.dispose();
 ImageIO.write(pad,"png",new File("keys/"+p+"-right90.png"));o.println(p+",right90,"+c+",profile");b=fit(new File("keys/"+p+"-right90.png"),320);}
 var mask=measure(b);if(prev!=null)System.out.printf("%s %.2f %.2f%n",p,diff(prev,mask,55,181),diff(prev,mask,181,320));prev=mask;
 for(int k=0;k<2;k++)g.drawImage(k==0?a:b,i*200,j*640+k*320,i*200+200,j*640+k*320+320,30,0,230,320,null);
 }}}
 ImageIO.write(card,"png",new File("compare.png"));}}
