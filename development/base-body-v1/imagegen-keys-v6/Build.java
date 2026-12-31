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

 static BufferedImage draw(BufferedImage a,int c){
 var b=blank(W,H);
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){
 double u=0,v=0;
 if(c==3){
 v=-.35*clamp((y-201)/9.)*clamp((231-y)/10.)*clamp((11-abs(x-121))/4.);
 }else if(c!=0){double w=clamp((y-57)/36.)*clamp((127-y)/15.);

 if(c==1)u=w*clamp((135-x)/13.);v=(c==1?1:-1)*w*clamp((135-x)/14.);
 }
 b.setRGB(x,y,u==0&&v==0?a.getRGB(x,y):sample(a,x-u,y-v));}
 var out=blank(W,H);
 for(int y=0;y<H;y++)for(int x=1;x<W-1;x++){
 double amount=c==0?-.51:c==1?.09:c==2?.15:0;
 double w=clamp((y-65)/16.)*clamp((177-y)/12.);
 out.setRGB(x,y,w*amount==0?b.getRGB(x,y):crisp(b,x,y,w*amount));}
 return out;}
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
 int c=(j==0?new int[]{-1,0,1,2,-1,-1}:new int[]{-1,-1,-1,3,-1,-1})[i];
 if(c>=0){b=draw(a,c);var pad=blank(280,352);var pg=pad.createGraphics();pg.drawImage(b,10,16,null);pg.dispose();
 ImageIO.write(pad,"png",new File("keys/"+p+"-right90.png"));o.println(p+",right90,"+c+",profile");b=fit(new File("keys/"+p+"-right90.png"),320);}
 var mask=measure(b);if(prev!=null)System.out.printf("%s %.2f %.2f%n",p,diff(prev,mask,55,181),diff(prev,mask,181,320));prev=mask;
 for(int k=0;k<2;k++)g.drawImage(k==0?a:b,i*200,j*640+k*320,i*200+200,j*640+k*320+320,30,0,230,320,null);
 }}}
 ImageIO.write(card,"png",new File("compare.png"));}}
