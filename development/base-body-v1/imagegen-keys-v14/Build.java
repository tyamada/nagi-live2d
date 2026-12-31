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
 out.printf("%d,%d,%.1f,%.1f,%.1f,%.0f%n",41+i,13+j,sx/n-130,sy/n,deg,n);}
 static int[] edgesOrig(BufferedImage a,int y){int l=a.getWidth(),r=0;for(int x=0;x<a.getWidth();x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}return new int[]{l,r};}
 static void correct()throws Exception{
for(int f=42;f<=43;f++){
 String key="wave-0"+f;
 var row=rows.stream().filter(l->l.startsWith(key+",left45,")).findFirst().get().split(",");
 var orig=ImageIO.read(root.resolve(row[2]).toFile());
 var src=ImageIO.read((f==42?root.resolve("sheet.png"):Path.of("sheet.png")).toFile());
 int top=orig.getHeight(),bot=0;
 for(int y=0;y<orig.getHeight();y++){if(edgesOrig(orig,y)[1]>0){top=min(y,top);bot=y;}}
 int left=orig.getWidth(),right=0;
 for(int y=bot-(bot-top)/24;y<=bot;y++){var e=edgesOrig(orig,y);left=min(left,e[0]);right=max(right,e[1]);}
 double scale=320./(bot-top+1);
 int pad=f==42?14:0;
 var dest=blank(orig.getWidth()+2*pad,orig.getHeight());var g=dest.createGraphics();
 g.drawImage(orig,pad,0,null);
 if(f==42){
 var card=blank(560,160);var cg=card.createGraphics();
 cg.drawImage(orig,0,0,280,160,48,318,118,358,null);
 g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
 g.setColor(new java.awt.Color(0x575365));g.fillOval(pad+67,334,8,8);
 g.setColor(new java.awt.Color(0xf6f6f6));g.fillOval(pad+68,335,6,6);
 cg.drawImage(dest,280,0,560,160,48+pad,318,118+pad,358,null);cg.dispose();
 ImageIO.write(card,"png",new File("ankles.png"));}
 g.dispose();
 for(int iy=top;iy<bot;iy++)for(int ix=-pad;ix<orig.getWidth();ix++){
 double x=130+(ix+.5-(left+right)/2.)*scale-.5,y=(iy+.5-top)*scale-.5;
 if(f==43&&x>=107&&x<117&&y>30&&y<60&&x<111+min(6,(y-30)*.46)-max(0,y-58)*.92){dest.setRGB(ix,iy,-1);continue;}if(f==43&&x>110&&x<115&&y>=60&&y<69&&x<114-(y-60)*.63){dest.setRGB(ix,iy,-1);continue;}if(y<25||y>111||x>112)continue;
 double X,Y,w;
 if(f==42){
 double t=.215*clamp((102-x)/6.);
 double u=(x-99)*cos(t)-(y-99)*sin(t),h=(x-99)*sin(t)+(y-99)*cos(t);
 X=385+u*4.25+.32*min(0,h);
 Y=396+h*4.95;
 w=clamp((99-x)/3.)*clamp((102-y)/6.);
 }else{
 double q=clamp((x-100)/10.);
 X=201+(x-98.5)*6.15-.48*min(0,y-100);
 Y=666+(y-100)*7.05+27*q;
 double palm=clamp((73-y)/9.);X+=(151-X)*.085*palm;Y+=(419-Y)*.075*palm;w=clamp((112-x)/3.)*clamp((109-y)/4.);


 }
 int c=0;for(int j=-1;j<=1;j++)for(int l=-1;l<=1;l++){
 int val=sample(src,X+1.55*j,Y+1.65*l);
 c=mix(c,val,1./((j+1)*3+l+2));}
 dest.setRGB(ix+pad,iy,mix(dest.getRGB(ix+pad,iy),c,w));}
 ImageIO.write(dest,"png",new File("keys/"+key+"-left45.png"));}}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 String name="keys/wave-041-left45.png";correct();
 Files.writeString(Path.of("selection.csv"),"pose,view,cell,method\nwave-043,left45,,lift\nwave-042,left45,,lift-ankle\n");
 var out=new PrintWriter("swing.csv");out.println("frame,version,skinX,skinY,axis,area");var card=blank(1100,640);var g=card.createGraphics();
 for(int j=0;j<2;j++){
 int[] prev=null;
 for(int i=0;i<5;i++){
 var a=(i==1||i==2)&&j==1?fit(new File(name.replace("041","0"+(41+i))),320):get("wave-0"+(41+i),v);swing(a,i,j,out);var m=measure(a);
 int n=0,k=0;if(prev!=null)for(int q=55*W;q<181*W;q++)if(m[q]>1||prev[q]>1){n++;if(m[q]!=prev[q])k++;}
 System.out.printf("%.2f ",100.*k/max(1,n));prev=m;
 g.drawImage(a,220*i,320*j,220*i+220,320*j+320,0,0,220,320,null);
 }System.out.println();}
 ImageIO.write(card,"png",new File("compare.png"));out.close();}}
