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
 out.printf("%d,%d,%.1f,%.1f,%.1f,%.0f%n",48+i,22+j,sx/n-130,sy/n,deg,n);}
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
 var a=nativeArt(50);var b=nativeArt(51);var c=nativeArt(52);
 for(int f=49;f<=50;f++){
 var src=nativeArt(f);var dst=nativeArt(f);
 for(int y=61;y<145;y++)for(int x=10;x<62;x++){
 double hand=clamp((108-y)/12.),elbow=clamp((y-90)/33.);
 double fall=clamp((y-61)/7.)*clamp((145-y)/13.)*clamp(((f==49?53:57)-x)/12.);
 double dx=f==49?2.3*elbow:-3.2-2.2*elbow+.23*(x-37)*hand;
 dst.setRGB(x,y,cubic(src,x-dx*fall,y-(f==49?1:-1)*fall*elbow));}
 ImageIO.write(dst,"png",new File("keys/wave-0"+f+"-left45.png"));}
  for(var z:new BufferedImage[]{a,b,c})System.out.println(java.util.Arrays.toString(coords(z)));
 var card=blank(960,1280);var cg=card.createGraphics();
 for(int r=0;r<2;r++){
 if(r==1){
 var sheet=ImageIO.read(new File("sheet.png"));
 var B=coords(b);var C=coords(c);
 var original=new BufferedImage(b.getWidth(),b.getHeight(),BufferedImage.TYPE_INT_RGB);
 original.setData(b.getData());
 for(int y=65;y<=102;y++)for(int x=15;x<=49;x++){
 double w=clamp((102-y)/5.)*clamp((48-x)/3.);
 int palm=0;
 for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++)
 palm=mix(palm,sample(sheet,202+5.7*(x-35)+i,570+5.8*(y-101)+j),1./((i+2)*5+j+3));
 b.setRGB(x,y,mix(original.getRGB(x,y),palm,w));}
 for(int y=332;y<=365;y++)for(int x=40;x<=115;x++){
 double w=clamp((y-332)/4.)*clamp((365-y)/3.);
 int prev=cubic(a,x,y+.85);
 int col=mix(prev,original.getRGB(x,y),y<343?.66:.46);
 double cx=x<85?72.8:99.8;
 double d=hypot(x-cx,y-337);
 if(d<4.3){
 int mark=0;for(int h=-1;h<=1;h++)for(int u=-1;u<=1;u++)
 mark=mix(mark,sample(sheet,(x<85?416:567)+5.2*(x-cx)+1.7*u,(x<85?1909:1911)+5.3*(y-337)+1.7*h),1./((h+1)*3+u+2));
 col=mix(col,mark,.47*clamp(4.25-d));}
 b.setRGB(x,y,mix(original.getRGB(x,y),col,w));}

 }
 int i=0;
 for(var z:new BufferedImage[]{a,b,c}){
 cg.drawImage(z,i*320,r*640,i*320+320,r*640+640,34,206,114,366,null);i++;}}
 cg.dispose();ImageIO.write(card,"png",new File("ankles.png"));
 ImageIO.write(b,"png",new File("keys/wave-051-left45.png"));}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 String name="keys/wave-048-left45.png";correct();
 Files.writeString(Path.of("selection.csv"),"pose,view,cell,method\nwave-049,left45,,arm\nwave-050,left45,,arm-palm\nwave-051,left45,,palm-ankles-feet\n");
 var legs=new PrintWriter("legs.csv");legs.println("version,endFrame,thigh,knee,shin,ankle,foot,outlineChanges,total");var zones=new PrintWriter("zones.csv");zones.println("version,endFrame,raisedArmChanges,torsoChanges,restArmChanges,totalPixels");var out=new PrintWriter("swing.csv");out.println("frame,version,skinX,skinY,axis,area");var card=blank(1100,640);var g=card.createGraphics();
 for(int j=0;j<2;j++){
 int[] prev=null;
 for(int i=0;i<5;i++){
 var a=(i>=1&&i<=3)&&j==1?fit(new File(name.replace("048","0"+(48+i))),320):get("wave-0"+(48+i),v);swing(a,i,j,out);var m=measure(a);
 int n=0,k=0;if(prev!=null)for(int q=55*W;q<181*W;q++)if(m[q]>1||prev[q]>1){n++;if(m[q]!=prev[q])k++;}
 if(prev!=null){
 int[] diff=new int[5];int footN=0,outer=0;
 for(int q=181*W;q<320*W;q++)if(m[q]>1||prev[q]>1){
 footN++;int y=q/W;
 if((m[q]>1)!=(prev[q]>1))outer++;
 if(m[q]!=prev[q])diff[y<207?0:y<226?1:y<288?2:y<300?3:4]++;}
 legs.printf("%d,%d,%d,%d,%d,%d,%d,%d,%d%n",22+j,48+i,diff[0],diff[1],diff[2],diff[3],diff[4],outer,footN);
 int[] counts=new int[3];for(int q=55*W;q<181*W;q++)if((m[q]>1||prev[q]>1)&&m[q]!=prev[q])counts[q%W<106?0:q%W<150?1:2]++;
 zones.printf("%d,%d,%d,%d,%d,%d%n",22+j,48+i,counts[0],counts[1],counts[2],n);}
 System.out.printf("%.2f ",100.*k/max(1,n));prev=m;
 g.drawImage(a,220*i,320*j,220*i+220,320*j+320,0,0,220,320,null);
 }System.out.println();}
 ImageIO.write(card,"png",new File("compare.png"));out.close();zones.close();legs.close();}}
