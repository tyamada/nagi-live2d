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

 static BufferedImage sheet;
 static BufferedImage draw(BufferedImage a,int c)throws Exception{
 var b=blank(W,H);
 if(c==0)a=get("wave-032","right90");
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){
 int col=a.getRGB(x,y);
 if(c==0&&y>65&&y<125&&x>5&&x<W-5)col=crisp(a,x,y,.48*clamp((y-65)/12.)*clamp((125-y)/6.));
 if(c==0&&y>=122&&y<=199&&x>=108&&x<=139){
 double left=116-clamp((y-133)/22.)*4;
 double right=128+clamp((y-145)/12.)*5;
 double w=clamp((x-left+2)/2)*clamp((right+2-x)/2)*clamp((y-122)/5.)*clamp((199-y)/12.);
 double sx=270+(x-122)*2.15,sy=322+(y-144)*2.15;
 int fill=sample(sheet,sx,sy);
 if(y>149)fill=mix(fill,a.getRGB(125,198),.55*clamp((y-149)/11.));
 col=mix(col,fill,w);
 }
 if(c==1&&y>228&&y<294){
 double w=clamp((y-228)/12.)*clamp((294-y)/10.);
 col=sample(a,x+.3*w,y+.32*w);}
 b.setRGB(x,y,col);}
 return b;}
 static double diff(int[] p,int[] q,int l,int h){int n=0,k=0;for(int i=l*W;i<h*W;i++)if(p[i]>1||q[i]>1){n++;if(p[i]!=q[i])k++;}return 100.*k/n;}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 sheet=ImageIO.read(new File("sheet.png"));var card=blank(1200,1280);var g=card.createGraphics();
 try(var o=new PrintWriter("selection.csv")){
 o.println("pose,view,cell,method");
 for(int j=0;j<2;j++){
 String m=j==0?"wave-0":"explain-0";int f=j==0?30:12;
 var start=get(m+f,"right90");var end=get(m+(f+5),"right90");
 int[] prev=null;
 for(int i=j==0?-3:0;i<6;i++){
 String p=m+(i==-3?26:f+i);var a=get(p,"right90");var b=a;
 int c=j==0?(i<=2?0:-1):(i==3?1:-1);
 if(c>=0){b=draw(a,c);var pad=blank(280,352);var pg=pad.createGraphics();pg.drawImage(b,10,16,null);pg.dispose();
 ImageIO.write(pad,"png",new File("keys/"+p+"-right90.png"));o.println(p+",right90,"+(c==0?"0,occlusion":",calf"));b=fit(new File("keys/"+p+"-right90.png"),320);}
 var mask=measure(b);if(prev!=null)System.out.printf("%s %.2f %.2f%n",p,diff(prev,mask,55,181),diff(prev,mask,181,320));prev=mask;
 if(i>=0)for(int k=0;k<2;k++)g.drawImage(k==0?a:b,i*200,j*640+k*320,i*200+200,j*640+k*320+320,30,0,230,320,null);
 }}}
 ImageIO.write(card,"png",new File("compare.png"));}}
