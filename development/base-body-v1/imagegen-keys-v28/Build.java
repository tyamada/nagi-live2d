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
 out.printf("%d,%d,%.1f,%.1f,%.1f,%.0f%n",53+i,27+j,sx/n-130,sy/n,deg,n);}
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
 var card=blank(1440,800);var cg=card.createGraphics();
 var detail=blank(1680,520);var dg=detail.createGraphics();
 var next=nativeArt(55);
 for(int f=54;f<=59;f++){
 var src=nativeArt(f);var dst=nativeArt(f);
 if(f==54){
 for(int y=245;y<331;y++)for(int x=86;x<148;x++){
 double w=clamp((y-245)/18.)*clamp((331-y)/20.);
 dst.setRGB(x,y,mix(src.getRGB(x,y),next.getRGB(x,y),.34*w));}}
 if(f>=55&&f<=58){
 double a=new double[]{.24,.58,-.38,-.16}[f-55];
 int cx=f<57?117:78,top=f<57?19:31;
 for(int y=top;y<top+64;y++)for(int x=cx-25;x<=cx+25;x++){
 double w=a*clamp((y-top)/14.)*clamp((top+64-y)/13.);
 dst.setRGB(x,y,cubic(src,x-w*(.5+.04*(x-cx)),y-w*1.15));}}
 if(f>=58){
 for(int y=330;y<=340;y++)for(int x=66;x<=78;x++){
 double r=hypot(x-72,y-335);
 int mark=0;for(int h=-1;h<=1;h++)for(int u=-1;u<=1;u++)
 mark=mix(mark,sample(sheet,391+4.55*(x-72)+1.55*u,1891+4.55*(y-335)+1.55*h),1./((h+1)*3+u+2));
 dst.setRGB(x,y,mix(src.getRGB(x,y),mark,.73*clamp(4.05-r)));}}
  ImageIO.write(dst,"png",new File("keys/wave-0"+f+"-left45.png"));
 for(int j=0;j<2;j++){
 int FRAME=f;var norm=fit(j==1?new File("keys/wave-0"+f+"-left45.png"):root.resolve(rows.stream().filter(l->l.startsWith("wave-0"+FRAME+",left45,")).findFirst().get().split(",")[2]).toFile(),320);
 int u=(f-54)*280;dg.drawImage(norm,u,j*260,u+280,j*260+260,10,20,150,150,null);
 u=(f-54)*240;cg.drawImage(norm,u,j*400,u+240,j*400+400,85,190,163,320,null);}}
 cg.dispose();dg.dispose();ImageIO.write(card,"png",new File("ankles.png"));ImageIO.write(detail,"png",new File("palms-detail.png"));}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 String name="keys/wave-048-left45.png";correct();
 Files.writeString(Path.of("selection.csv"),"pose,view,cell,method\nwave-054,left45,,shin\nwave-055,left45,,head\nwave-056,left45,,head\nwave-057,left45,,head\nwave-058,left45,,head-ankle\nwave-059,left45,,ankle\n");
 var legs=new PrintWriter("legs.csv");legs.println("version,endFrame,thigh,knee,shin,ankle,foot,outlineChanges,total");var zones=new PrintWriter("zones.csv");zones.println("version,endFrame,raisedArmChanges,torsoChanges,restArmChanges,totalPixels");var out=new PrintWriter("swing.csv");out.println("frame,version,skinX,skinY,axis,area");var card=blank(1760,640);var g=card.createGraphics();
 for(int j=0;j<2;j++){
 int[] prev=null;
 for(int i=0;i<8;i++){
 var a=(i>=1&&i<=6)&&j==1?fit(new File(name.replace("048","0"+(53+i))),320):get("wave-0"+(53+i),v);swing(a,i,j,out);var m=measure(a);
 int count=0,diffH=0;if(prev!=null)for(int q=0;q<55*W;q++)if(m[q]>1||prev[q]>1){count++;if(m[q]!=prev[q])diffH++;} System.out.printf("H%.2f ",100.*diffH/max(1,count));int n=0,k=0;if(prev!=null)for(int q=55*W;q<181*W;q++)if(m[q]>1||prev[q]>1){n++;if(m[q]!=prev[q])k++;}
 if(prev!=null){
 int[] diff=new int[5];int footN=0,outer=0;
 for(int q=181*W;q<320*W;q++)if(m[q]>1||prev[q]>1){
 footN++;int y=q/W;
 if((m[q]>1)!=(prev[q]>1))outer++;
 if(m[q]!=prev[q])diff[y<207?0:y<226?1:y<288?2:y<300?3:4]++;}
 legs.printf("%d,%d,%d,%d,%d,%d,%d,%d,%d%n",27+j,53+i,diff[0],diff[1],diff[2],diff[3],diff[4],outer,footN);
 int[] counts=new int[3];for(int q=55*W;q<181*W;q++)if((m[q]>1||prev[q]>1)&&m[q]!=prev[q])counts[q%W<106?0:q%W<150?1:2]++;
 zones.printf("%d,%d,%d,%d,%d,%d%n",27+j,53+i,counts[0],counts[1],counts[2],n);}
 System.out.printf("%.2f ",100.*k/max(1,n));prev=m;
 g.drawImage(a,220*i,320*j,220*i+220,320*j+320,0,0,220,320,null);
 }System.out.println();}
 ImageIO.write(card,"png",new File("compare.png"));out.close();zones.close();legs.close();}}
