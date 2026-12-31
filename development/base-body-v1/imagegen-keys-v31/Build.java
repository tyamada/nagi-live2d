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
 var pad=blank(280,352);var pg=pad.createGraphics();pg.drawImage(b,10,16,null);pg.dispose();
 var history=blank(936,384);var hg=history.createGraphics();
 for(int i=0;i<12;i++)hg.drawImage(fit(new File("between/wave-0"+(14+i)+"-right90.png"),0),i%6*156,i/6*192,156,192,null);
 hg.dispose();ImageIO.write(history,"png",new File("history.png"));ImageIO.write(pad,"png",new File(file));}
 static String v="left45";
 static void swing(BufferedImage a,int i,int j,PrintWriter out){
 int[] m=measure(a);double sx=0,sy=0,xx=0,yy=0,xy=0,n=0;
 for(int y=35;y<111;y++)for(int x=12;x<106;x++)if(m[y*W+x]==2){
 sx+=x;sy+=y;xx+=x*x;yy+=y*y;xy+=x*y;n++;}
 double deg=toDegrees(.5*atan2(2*(xy-sx*sy/n),xx-yy-(sx*sx-sy*sy)/n));
 out.printf("%d,%d,%.1f,%.1f,%.1f,%.0f%n",(i==4?69:60+i),30+j,sx/n-130,sy/n,deg,n);}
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
 for(int i=0;i<42;i++)for(int j=2;j<81;j++){
 double best=1e12;
 for(int dx=-5;dx<=5;dx++)for(int dy=-5;dy<=5;dy++){
 double score=20000*(dx*dx+dy*dy);
 for(int y=max(5,j*4-5);y<=min(314,j*4+5);y++)for(int x=i*4+42;x<i*4+53;x++){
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
 var card=blank(960,800);var cg=card.createGraphics();
 var detail=blank(1120,520);var dg=detail.createGraphics();
 var a=get("wave-061",v);var b=get("wave-062",v);
 var ab=field(a,b);var ba=field(b,a);
 for(int f:new int[]{61,62,63,69}){
 var src=nativeArt(f);var dst=nativeArt(f);
 var cs=coords(src);
 if(f<69){
  var grid=f<=61?ab:ba;
 double amp=new double[]{.0,.0,.27,.29,.26}[f-59];
 for(int y=6;y<src.getHeight()-3;y++)for(int x=0;x<src.getWidth()-2;x++){
 double u=(x-cs[0])*cs[2]+130,h=(y-cs[1])*cs[2];
 double w=amp*clamp((h-2)/10.)*clamp((302-h)/13.);
 if(h<56)w*=.22; if(f==63)w*=.65+.35*clamp((h-180)/30.); if(f==62)w*=clamp((hypot(u-153,h-143)-5)/9.);if(w==0)continue;
 if(h>280&&h<303)w*=1-.85*clamp((h-280)/8.)*clamp((303-h)/6.);
 double dx=flow(grid,(u-47)/4,h/4,0),dy=flow(grid,(u-47)/4,h/4,1);
 double arm=clamp((110-u-0.58*min(43,max(0,h-108)))/10.)*clamp((h-75)/21.)*clamp((214-h)/20.);
 double angle=new double[]{0,0,.047,-.006,-.036}[f-59];
 double px=f<=61?55:50,py=f<=61?102:91;
 double xx=(x-px)*(cos(angle)-1)-(y-py)*sin(angle);
 double yy=(x-px)*sin(angle)+(y-py)*(cos(angle)-1);
 double sx=x-w*dx*(1-arm)+arm*xx;
 dst.setRGB(x,y,sx<1?-1:cubic(src,min(src.getWidth()-3,sx),y-w*dy*(1-arm)+arm*yy));}}
 if(f==69){
 var ref=nativeArt(63);
 for(int y=332;y<344;y++)for(int x=65;x<76;x++)
 dst.setRGB(x,y,mix(src.getRGB(x,y),ref.getRGB(x,y),clamp(5-hypot(x-70,y-338))));}
   System.out.println(f+" "+java.util.Arrays.toString(cs)+" "+java.util.Arrays.toString(coords(dst))); ImageIO.write(dst,"png",new File("keys/wave-0"+f+"-left45.png"));
 for(int j=0;j<2;j++){
 int FRAME=f;var norm=fit(j==1?new File("keys/wave-0"+f+"-left45.png"):root.resolve(rows.stream().filter(l->l.startsWith("wave-0"+FRAME+",left45,")).findFirst().get().split(",")[2]).toFile(),320);
 int u=(f==69?3:f-61)*280;dg.drawImage(norm,u,j*260,u+280,j*260+260,10,54,150,184,null);
 u=(f==69?3:f-61)*240;cg.drawImage(norm,u,j*400,u+240,j*400+400,85,190,163,320,null);}}
 var panel=blank(1260,400);var pg=panel.createGraphics();
 var base=ImageIO.read(new File("keys/wave-063-left45.png"));
 for(int f=61;f<=69;f++){
 var pic=ImageIO.read(new File("keys/wave-0"+(f>=64&&f<=68?63:f)+"-left45.png"));
 if(f>=64&&f<=68){
 int i=f-64;
 var endArt=ImageIO.read(new File("keys/wave-069-left45.png"));
 for(int y=0;y<pic.getHeight();y++)for(int x=0;x<pic.getWidth();x++){
 double k=clamp((x-48)/8.+max(0,max(96-y,y-219))/12.);
 pic.setRGB(x,y,mix(base.getRGB(x,y),endArt.getRGB(x,y),k*(i+1)/6.));}
 double cx=new double[]{186,487,787,1088,1389}[i];
 for(int y=105;y<231;y++)for(int x=0;x<55;x++){
 double u=cx+(x-73)*2.615, v=58+(y-19)*2.615;
 double t=clamp((y-119)/53.);
 u-=2.615*t*new double[]{3,2,1,0,0}[i];
 v+=2.615*t*new double[]{0,1,2,3,5}[i];
 double limit=53-11*clamp((y-144)/19.);
 if(i==4)limit+=6*clamp((y-163)/19.);
 double w=clamp((limit-x)/2.)*clamp((y-105)/13.);
 if(w==0)continue;
 int col=0;
 for(int j=-1;j<=1;j++)for(int k=-1;k<=1;k++){
 int z=u<new int[]{4,313,626,941,1255}[i]?-1:sample(sheet,u+.85*j,v+.85*k);
 col=mix(col,z,1./((j+1)*3+k+2));}
 pic.setRGB(x,y,mix(pic.getRGB(x,y),col,w));}
 ImageIO.write(pic,"png",new File("between/wave-0"+f+"-left45.png"));}
 pg.drawImage(pic,140*(f-61),0,null);pg.setColor(java.awt.Color.BLACK);pg.drawString("F"+f,140*(f-61)+40,396);}
 pg.dispose();
 var history=blank(936,384);var hg=history.createGraphics();
 for(int i=0;i<12;i++)hg.drawImage(fit(new File("between/wave-0"+(14+i)+"-right90.png"),0),i%6*156,i/6*192,156,192,null);
 hg.dispose();ImageIO.write(history,"png",new File("history.png"));ImageIO.write(panel,"png",new File("sequence.png"));
 cg.dispose();dg.dispose();ImageIO.write(card,"png",new File("ankles.png"));ImageIO.write(detail,"png",new File("palms-detail.png"));}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 String name="keys/wave-048-left45.png";correct();
 Files.writeString(Path.of("selection.csv"),"pose,view,cell,method\nwave-061,left45,,align\nwave-062,left45,,align\nwave-063,left45,,align\nwave-069,left45,,ankle\n");
 var legs=new PrintWriter("legs.csv");legs.println("version,endFrame,thigh,knee,shin,ankle,foot,outlineChanges,total");var zones=new PrintWriter("zones.csv");zones.println("version,endFrame,raisedArmChanges,torsoChanges,restArmChanges,totalPixels");var out=new PrintWriter("swing.csv");out.println("frame,version,skinX,skinY,axis,area");var card=blank(1100,640);var g=card.createGraphics();
 for(int j=0;j<2;j++){
 int[] prev=null;
 for(int i=0;i<5;i++){
 var a=(i>=1&&i<=4)&&j==1?fit(new File(name.replace("048","0"+((i==4?69:60+i)))),320):get("wave-0"+((i==4?69:60+i)),v);swing(a,i,j,out);var m=measure(a);
 int count=0,diffH=0;if(prev!=null)for(int q=0;q<55*W;q++)if(m[q]>1||prev[q]>1){count++;if(m[q]!=prev[q])diffH++;} System.out.printf("H%.2f ",100.*diffH/max(1,count));int n=0,k=0;if(prev!=null)for(int q=55*W;q<181*W;q++)if(m[q]>1||prev[q]>1){n++;if(m[q]!=prev[q])k++;}
 if(prev!=null){
 int[] diff=new int[5];int footN=0,outer=0;
 for(int q=181*W;q<320*W;q++)if(m[q]>1||prev[q]>1){
 footN++;int y=q/W;
 if((m[q]>1)!=(prev[q]>1))outer++;
 if(m[q]!=prev[q])diff[y<207?0:y<226?1:y<288?2:y<300?3:4]++;}
 legs.printf("%d,%d,%d,%d,%d,%d,%d,%d,%d%n",30+j,(i==4?69:60+i),diff[0],diff[1],diff[2],diff[3],diff[4],outer,footN);
 int[] counts=new int[3];for(int q=55*W;q<181*W;q++)if((m[q]>1||prev[q]>1)&&m[q]!=prev[q])counts[q%W<106?0:q%W<150?1:2]++;
 zones.printf("%d,%d,%d,%d,%d,%d%n",30+j,(i==4?69:60+i),counts[0],counts[1],counts[2],n);}
 System.out.printf("%.2f ",100.*k/max(1,n));prev=m;
 g.drawImage(a,220*i,320*j,220*i+220,320*j+320,0,0,220,320,null);
 }System.out.println();}
 ImageIO.write(card,"png",new File("compare.png"));out.close();zones.close();legs.close();}}
