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
 out.printf("%d,%d,%.1f,%.1f,%.1f,%.0f%n",47+i,23+j,sx/n-130,sy/n,deg,n);}
 static int[] edgesOrig(BufferedImage a,int y){int l=a.getWidth(),r=0;for(int x=0;x<a.getWidth();x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}return new int[]{l,r};}
 static BufferedImage nativeArt(int f)throws Exception{
 var row=rows.stream().filter(l->l.startsWith("wave-0"+f+",left45,")).findFirst().get().split(",");
 return ImageIO.read(root.resolve(row[2]).toFile());}
 static double[] coords(BufferedImage a){
 int top=a.getHeight(),bot=0;
 for(int y=0;y<a.getHeight();y++)if(edgesOrig(a,y)[1]>0){top=min(y,top);bot=y;}
 int left=a.getWidth(),right=0;
 for(int y=bot-(bot-top)/24;y<=bot;y++){var e=edgesOrig(a,y);left=min(left,e[0]);right=max(right,e[1]);}
 return new double[]{(left+right)/2.,top,320./(bot-top+1)};}
 static double weight(double t){
 t=abs(t);return t<1?1-2.5*t*t+1.5*t*t*t:t<2?2-4*t+2.5*t*t-.5*t*t*t:0;}
 static int cubic(BufferedImage img,double x,double y){
 int val=0xff000000;
 for(int shift=0;shift<24;shift+=8){
 double sum=0;
 for(int j=(int)y-1;j<=(int)y+2;j++)for(int i=(int)x-1;i<=(int)x+2;i++)
 sum+=weight(i-x)*weight(j-y)*((img.getRGB(i,j)>>>shift)&255);
 val|=(int)round(min(255,max(0,sum)))<<shift;}
 return val;}
 static void correct()throws Exception{
 var sheet=ImageIO.read(new File("sheet.png"));
 var card=blank(960,640);var cg=card.createGraphics();
 var detail=blank(1250,600);var dg=detail.createGraphics();
 for(int f=48;f<=52;f++){
 var src=nativeArt(f);var dst=nativeArt(f);
 if(f==49)for(int y=61;y<140;y++)for(int x=10;x<55;x++){
 double w=clamp((y-61)/4.)*clamp((55-x)/10.)*clamp((140-y)/18.);
 dst.setRGB(x,y,cubic(src,x+.8*w*clamp((y-96)/20.),y+1.3*w));}
 if(f==50||f==51)for(int y=96;y<144;y++)for(int x=18;x<59;x++){
 double w=clamp((y-96)/22.)*clamp((144-y)/12.)*clamp((59-x)/13.);
 dst.setRGB(x,y,cubic(src,x+(f==50?2.7:1.55)*w,y+.95*w));}
 if(f>=50){
 double wx=f==52?30:36, ang=toRadians(f==50?1:f==51?13:22);
 for(int y=62;y<=102;y++)for(int x=2;x<(f==52?44:50);x++){
 double w=clamp((102-y)/4.)*clamp(((f==52?45:51)-x)/3.);
 int col=0;
 for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++){
 double dx=x-wx+i/7.,dy=y-101+j/7.;
 double u=460+33*(dx*cos(ang)-dy*sin(ang)),v=1190+33*(dy*cos(ang)+dx*sin(ang));
 int z=sample(sheet,u,v);
 int minR=255;
 for(int p=-10;p<=10;p+=5)for(int q=-10;q<=10;q+=5)
 if(p*p+q*q<=100)minR=min(minR,sample(sheet,u+p,v+q)>>16&255);
 if(minR<130)z=0x231b1a;
 col=mix(col,z,1./((i+3)*7+j+4));}
 dst.setRGB(x,y,mix(src.getRGB(x,y),col,w));}}
 if(f==52){
 var prev=nativeArt(51);
 for(int y=331;y<=344;y++)for(int x=59;x<111;x++){
 double r=hypot(x-(x<85?73:100),y-338);
 double w=.42*clamp((7-r)/2.)*clamp((6-abs(y-338))/2.);
 dst.setRGB(x,y,mix(src.getRGB(x,y),prev.getRGB(x,y-1),w));}}
 if(f>48)ImageIO.write(dst,"png",new File("keys/wave-0"+f+"-left45.png"));
 for(int j=0;j<2;j++){var z=j==0?src:dst;int u=(f-48)*250;
 dg.drawImage(z,u,j*300,u+250,j*300+300,0,47,75,137,null);
 if(f==50||f==51)for(int y=96;y<144;y++)for(int x=18;x<59;x++){
 double w=clamp((y-96)/22.)*clamp((144-y)/12.)*clamp((59-x)/13.);
 dst.setRGB(x,y,cubic(src,x+(f==50?2.7:1.55)*w,y+.95*w));}
 if(f>=50){int t=(f-50)*320;cg.drawImage(z,t,j*320,t+320,j*320+320,34,286,114,366,null);}}}
 cg.dispose();dg.dispose();ImageIO.write(card,"png",new File("ankles.png"));ImageIO.write(detail,"png",new File("palms-detail.png"));}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 String name="keys/wave-048-left45.png";correct();
 Files.writeString(Path.of("selection.csv"),"pose,view,cell,method\nwave-049,left45,,arm\nwave-050,left45,,palm\nwave-051,left45,,palm\nwave-052,left45,,palm-ankles\n");
 var legs=new PrintWriter("legs.csv");legs.println("version,endFrame,thigh,knee,shin,ankle,foot,outlineChanges,total");var zones=new PrintWriter("zones.csv");zones.println("version,endFrame,raisedArmChanges,torsoChanges,restArmChanges,totalPixels");var out=new PrintWriter("swing.csv");out.println("frame,version,skinX,skinY,axis,area");var card=blank(1540,640);var g=card.createGraphics();
 for(int j=0;j<2;j++){
 int[] prev=null;
 for(int i=0;i<7;i++){
 var a=(i>=2&&i<=5)&&j==1?fit(new File(name.replace("048","0"+(47+i))),320):get("wave-0"+(47+i),v);swing(a,i,j,out);var m=measure(a);
 int n=0,k=0;if(prev!=null)for(int q=55*W;q<181*W;q++)if(m[q]>1||prev[q]>1){n++;if(m[q]!=prev[q])k++;}
 if(prev!=null){
 int[] diff=new int[5];int footN=0,outer=0;
 for(int q=181*W;q<320*W;q++)if(m[q]>1||prev[q]>1){
 footN++;int y=q/W;
 if((m[q]>1)!=(prev[q]>1))outer++;
 if(m[q]!=prev[q])diff[y<207?0:y<226?1:y<288?2:y<300?3:4]++;}
 legs.printf("%d,%d,%d,%d,%d,%d,%d,%d,%d%n",23+j,47+i,diff[0],diff[1],diff[2],diff[3],diff[4],outer,footN);
 int[] counts=new int[3];for(int q=55*W;q<181*W;q++)if((m[q]>1||prev[q]>1)&&m[q]!=prev[q])counts[q%W<106?0:q%W<150?1:2]++;
 zones.printf("%d,%d,%d,%d,%d,%d%n",23+j,47+i,counts[0],counts[1],counts[2],n);}
 System.out.printf("%.2f ",100.*k/max(1,n));prev=m;
 g.drawImage(a,220*i,320*j,220*i+220,320*j+320,0,0,220,320,null);
 }System.out.println();}
 ImageIO.write(card,"png",new File("compare.png"));out.close();zones.close();legs.close();}}
