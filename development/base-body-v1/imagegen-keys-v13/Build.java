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

 static void save(BufferedImage b,String file)throws Exception{
 var pad=blank(280,352);var pg=pad.createGraphics();pg.drawImage(b,10,16,null);pg.dispose();ImageIO.write(pad,"png",new File(file));}
 static String v="left45";
 static void swing(BufferedImage a,int i,int j,PrintWriter out){
 int[] m=measure(a);double sx=0,sy=0,xx=0,yy=0,xy=0,n=0;
 for(int y=35;y<111;y++)for(int x=12;x<106;x++)if(m[y*W+x]==2){
 sx+=x;sy+=y;xx+=x*x;yy+=y*y;xy+=x*y;n++;}
 double deg=toDegrees(.5*atan2(2*(xy-sx*sy/n),xx-yy-(sx*sx-sy*sy)/n));
 out.printf("%d,%d,%.1f,%.1f,%.1f,%.0f%n",39+i,12+j,sx/n-130,sy/n,deg,n);}
 static int[] edgesOrig(BufferedImage a,int y){int l=a.getWidth(),r=0;for(int x=0;x<a.getWidth();x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}return new int[]{l,r};}
 static void correct()throws Exception{
 var a=ImageIO.read(root.resolve("keys/wave-041-left45.png").toFile());
 var card=blank(560,160);var cg=card.createGraphics();
 cg.drawImage(a,0,0,280,160,115,290,185,330,null);
 var g=a.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
 for(int i=0;i<2;i++){
 int x=i==0?137:163,y=i==0?309:310;
 g.setColor(new java.awt.Color(0x575365));g.fillOval(x-4,y-4,8,8);
 g.setColor(new java.awt.Color(0xf6f6f6));g.fillOval(x-3,y-3,6,6);}
 g.dispose();cg.drawImage(a,280,0,560,160,115,290,185,330,null);cg.dispose();
 ImageIO.write(card,"png",new File("ankles.png"));
 ImageIO.write(a,"png",new File("keys/wave-041-left45.png"));
 var src=ImageIO.read(new File("sheet.png"));var b=get("wave-042",v);var prev=get("wave-041",v);
 var row=rows.stream().filter(l->l.startsWith("wave-042,left45,")).findFirst().get().split(",");
 var orig=ImageIO.read(root.resolve(row[2]).toFile());
 int top=orig.getHeight(),bot=0;
 for(int y=0;y<orig.getHeight();y++){if(edgesOrig(orig,y)[1]>0){top=min(y,top);bot=y;}}
 int left=orig.getWidth(),right=0;
 for(int y=bot-(bot-top)/24;y<=bot;y++){var e=edgesOrig(orig,y);left=min(left,e[0]);right=max(right,e[1]);}
 double scale=320./(bot-top+1);
 for(int iy=top;iy<bot;iy++)for(int ix=0;ix<orig.getWidth();ix++){
 double x=130+(ix+.5-(left+right)/2.)*scale-.5,y=(iy+.5-top)*scale-.5;
 if(y<29||y>124||x>177)continue;
 double q=clamp((x-98)/9.);
 double X=385+(x-99)*4.25+10*q+0.32*min(0,y-98);
 double Y=396+(y-99)*4.95+-16*q;
 int c=0;for(int j=-1;j<=1;j++)for(int l=-1;l<=1;l++){
 int val=sample(src,X+1.55*j,Y+1.65*l);
 c=mix(c,val,1./((j+1)*3+l+2));}
 double w=clamp((103-x)/3.);
 double torso=clamp((y-52)/6.)*clamp((124-y)/10.)*clamp((144-x)/14.);
 int old=mix(orig.getRGB(ix,iy),sample(prev,x-2.6*clamp((111-x)/8.),y-1.1*clamp((111-x)/8.)),torso);
 if(y<58&&x<110&&x>101)old=-1;
 orig.setRGB(ix,iy,0xff000000|mix(old,c,w));}
 ImageIO.write(orig,"png",new File("keys/wave-042-left45.png"));}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 String name="keys/wave-041-left45.png";correct();
 Files.writeString(Path.of("selection.csv"),"pose,view,cell,method\nwave-041,left45,,ankles\nwave-042,left45,,lift\n");
 var out=new PrintWriter("swing.csv");out.println("frame,version,skinX,skinY,axis,area");var card=blank(1100,640);var g=card.createGraphics();
 for(int j=0;j<2;j++){
 int[] prev=null;
 for(int i=0;i<5;i++){
 var a=(i==2||i==3)&&j==1?fit(new File(name.replace("041","0"+(39+i))),320):get("wave-0"+(39+i),v);swing(a,i,j,out);var m=measure(a);
 int n=0,k=0;if(prev!=null)for(int q=55*W;q<181*W;q++)if(m[q]>1||prev[q]>1){n++;if(m[q]!=prev[q])k++;}
 System.out.printf("%.2f ",100.*k/max(1,n));prev=m;
 g.drawImage(a,220*i,320*j,220*i+220,320*j+320,0,0,220,320,null);
 }System.out.println();}
 ImageIO.write(card,"png",new File("compare.png"));out.close();}}
