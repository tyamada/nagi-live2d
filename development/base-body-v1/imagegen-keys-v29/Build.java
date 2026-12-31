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
 out.printf("%d,%d,%.1f,%.1f,%.1f,%.0f%n",55+i,28+j,sx/n-130,sy/n,deg,n);}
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
 static double[][][] field(BufferedImage a, BufferedImage b){
 double[][][] grid=new double[42][84][2];
 for(int i=0;i<42;i++)for(int j=13;j<81;j++){
 double best=1e12;
 for(int dx=-3;dx<=3;dx++)for(int dy=-3;dy<=3;dy++){
 double score=20000*(dx*dx+dy*dy);
 for(int y=j*4-5;y<=min(316,j*4+5);y++)for(int x=i*4+42;x<i*4+53;x++){
 int m=a.getRGB(x,y),n=b.getRGB(x+dx,y+dy);
 for(int c=0;c<24;c+=8){int d=(m>>c&255)-(n>>c&255);score+=d*d;}}
 if(score<best){best=score;grid[i][j][0]=dx;grid[i][j][1]=dy;}
 }}return grid;}
 static double flow(double[][][] grid,double x,double y,int axis){
 double val=0,n=0;
 for(int i=max(0,(int)x-2);i<=min(41,(int)x+2);i++)
 for(int j=max(0,(int)y-2);j<=min(83,(int)y+2);j++){
 double w=exp(-.42*((x-i)*(x-i)+(y-j)*(y-j)));
 n+=w;val+=w*grid[i][j][axis];}
 return val/max(.001,n);}
 static void correct()throws Exception{
 var sheet=ImageIO.read(new File("sheet.png"));
 var card=blank(1200,800);var cg=card.createGraphics();
 var detail=blank(1400,520);var dg=detail.createGraphics();
 var a=get("wave-056",v);var b=get("wave-057",v);
 for(int f=56;f<=60;f++){
 var src=nativeArt(f);var dst=nativeArt(f);
 var cs=coords(src);
 if(f<=57){
 var grid=f==56?field(a,b):field(b,a);
 for(int y=70;y<src.getHeight()-2;y++)for(int x=2;x<src.getWidth()-2;x++){
 double u=(x-cs[0])*cs[2]+130,h=(y-cs[1])*cs[2];
 double w=clamp((h-55)/10.)*clamp((317-h)/12.)*(f==56?.11*clamp((180-h)/22.):(.58-.12*clamp((h-230)/24.)));
 if(w==0)continue;
 w*=h<170?(.25+.75*clamp((u-85)/24.)):1.;
 double dx=flow(grid,(u-47)/4,h/4,0),dy=flow(grid,(u-47)/4,h/4,1);
 dst.setRGB(x,y,cubic(src,max(1,min(src.getWidth()-3,x-w*dx)),y-w*dy));}}
 if(f>=58){
 double angle=f==58?.111:f==59?-.088:.055;
 for(int y=94;y<198;y++)for(int x=0;x<56;x++){
 double t=angle*clamp((56-x)/15.)*clamp((46-x)/9.+(157-y)/15.)*clamp((y-94)/15.)*clamp((198-y)/15.);
 double u=55+(x-55)*cos(t)-(y-103)*sin(t),h=103+(x-55)*sin(t)+(y-103)*cos(t);
 dst.setRGB(x,y,u<1?-1:cubic(src,u,h));}}
 if(f==60){
  for(int y=330;y<=340;y++)for(int x=66;x<=78;x++){
 double r=hypot(x-72,y-335);
 int mark=0;for(int h=-1;h<=1;h++)for(int u=-1;u<=1;u++)
 mark=mix(mark,sample(sheet,395+4.75*(x-72)+1.55*u,1897+4.75*(y-335)+1.55*h),1./((h+1)*3+u+2));
 dst.setRGB(x,y,mix(src.getRGB(x,y),mark,.73*clamp(4.05-r)));}}
  ImageIO.write(dst,"png",new File("keys/wave-0"+f+"-left45.png"));
 for(int j=0;j<2;j++){
 int FRAME=f;var norm=fit(j==1?new File("keys/wave-0"+f+"-left45.png"):root.resolve(rows.stream().filter(l->l.startsWith("wave-0"+FRAME+",left45,")).findFirst().get().split(",")[2]).toFile(),320);
 int u=(f-56)*280;dg.drawImage(norm,u,j*260,u+280,j*260+260,10,20,150,150,null);
 u=(f-56)*240;cg.drawImage(norm,u,j*400,u+240,j*400+400,85,190,163,320,null);}}
 cg.dispose();dg.dispose();ImageIO.write(card,"png",new File("ankles.png"));ImageIO.write(detail,"png",new File("palms-detail.png"));}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 String name="keys/wave-048-left45.png";correct();
 Files.writeString(Path.of("selection.csv"),"pose,view,cell,method\nwave-056,left45,,torso-leg\nwave-057,left45,,torso-leg\nwave-058,left45,,arm\nwave-059,left45,,arm\nwave-060,left45,,arm-ankle\n");
 var legs=new PrintWriter("legs.csv");legs.println("version,endFrame,thigh,knee,shin,ankle,foot,outlineChanges,total");var zones=new PrintWriter("zones.csv");zones.println("version,endFrame,raisedArmChanges,torsoChanges,restArmChanges,totalPixels");var out=new PrintWriter("swing.csv");out.println("frame,version,skinX,skinY,axis,area");var card=blank(1540,640);var g=card.createGraphics();
 for(int j=0;j<2;j++){
 int[] prev=null;
 for(int i=0;i<7;i++){
 var a=(i>=1&&i<=5)&&j==1?fit(new File(name.replace("048","0"+(55+i))),320):get("wave-0"+(55+i),v);swing(a,i,j,out);var m=measure(a);
 int count=0,diffH=0;if(prev!=null)for(int q=0;q<55*W;q++)if(m[q]>1||prev[q]>1){count++;if(m[q]!=prev[q])diffH++;} System.out.printf("H%.2f ",100.*diffH/max(1,count));int n=0,k=0;if(prev!=null)for(int q=55*W;q<181*W;q++)if(m[q]>1||prev[q]>1){n++;if(m[q]!=prev[q])k++;}
 if(prev!=null){
 int[] diff=new int[5];int footN=0,outer=0;
 for(int q=181*W;q<320*W;q++)if(m[q]>1||prev[q]>1){
 footN++;int y=q/W;
 if((m[q]>1)!=(prev[q]>1))outer++;
 if(m[q]!=prev[q])diff[y<207?0:y<226?1:y<288?2:y<300?3:4]++;}
 legs.printf("%d,%d,%d,%d,%d,%d,%d,%d,%d%n",28+j,55+i,diff[0],diff[1],diff[2],diff[3],diff[4],outer,footN);
 int[] counts=new int[3];for(int q=55*W;q<181*W;q++)if((m[q]>1||prev[q]>1)&&m[q]!=prev[q])counts[q%W<106?0:q%W<150?1:2]++;
 zones.printf("%d,%d,%d,%d,%d,%d%n",28+j,55+i,counts[0],counts[1],counts[2],n);}
 System.out.printf("%.2f ",100.*k/max(1,n));prev=m;
 g.drawImage(a,220*i,320*j,220*i+220,320*j+320,0,0,220,320,null);
 }System.out.println();}
 ImageIO.write(card,"png",new File("compare.png"));out.close();zones.close();legs.close();}}
