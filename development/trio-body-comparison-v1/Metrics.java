import java.awt.*;import java.awt.image.*;import java.nio.file.*;import javax.imageio.*;import java.io.*;import java.util.*;import static java.lang.Math.*;
class Metrics {
 static int W=520,H=720;
 static boolean fg(int c){return c<0&&((c>>16&255)+(c>>8&255)+(c&255))<704;}
 static double scale,x0,y0;
 static BufferedImage norm(BufferedImage im,boolean crop){
 if(im.getType()!=1){var tmp=new BufferedImage(im.getWidth(),im.getHeight(),1);var gg=tmp.createGraphics();gg.setColor(Color.white);gg.fillRect(0,0,tmp.getWidth(),tmp.getHeight());gg.drawImage(im,0,0,null);gg.dispose();im=tmp;}int w=im.getWidth(),h=im.getHeight(),t=h,b=0,l=w,r=0;
 for(int y=0;y<h;y++){int n=0;for(int x=0;x<w;x++)if(fg(im.getRGB(x,y)))n++;if(n>=max(3,w/110)){t=min(t,y);b=y;}}
 for(int y=crop?t+(b-t)/6:b-(b-t)/24;y<=(crop?t+(b-t)/5:b);y++)for(int x=0;x<w;x++)if(fg(im.getRGB(x,y))){l=min(l,x);r=max(r,x);}
 scale=crop?106./(r-l+1):720./(b-t+1);x0=(l+r)*.5;y0=t;
 var a=new BufferedImage(W,H,1);var g=a.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,W,H);
 g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.translate(260,0);g.scale(scale,scale);g.translate(-x0,-y0);g.drawImage(im,0,0,null);g.dispose();return a;
 }
 static int red(BufferedImage a,int x,int y){return a.getRGB(x,y)>>16&255;}
 static int span(BufferedImage a,int x,int y,boolean skin){
 int n=0;for(int s:new int[]{-1,1})for(int d=s==1?1:0;d<90;d++){
 int c=a.getRGB(x+d*s,y);if(skin?(c>>16&255)<165||((c>>16&255)-(c&255)<12):!fg(c))break;n++;}
 return n;
 }
 static PrintWriter log;
 static void calc(BufferedImage a,String id,String kind,boolean crop){
 int best=0,cx=260;for(int x=100;x<420;x++){
 int n=0;for(int y=28;y<91;y+=3)for(int dx=-32;dx<=32;dx+=4){int c=a.getRGB(x+dx,y);if((c>>16&255)-(c&255)>18)n++;}
 if(n>best){best=n;cx=x;}}
 int ex=cx,ey=0;best=0;
 for(int y=56;y<90;y++){int n=0,sx=0;for(int x=cx-28;x<=cx+28;x++)for(int j=-2;j<=2;j++){
 int c=a.getRGB(x,y+j);if((c&255)-(c>>16&255)>11&&(c>>8&255)<165&&(c&255)>85&&red(a,x,y+6)>165&&red(a,x,y+9)>165&&abs(x-cx)>6){n++;sx+=x;}}
 if(n>best){best=n;ey=y;ex=sx/n;}}
 if(best<7)ey=0;
 if(ey>0){
 int le=cx,ri=cx;
 while(le>cx-45&&red(a,le,ey+19)>160)le--;
 while(ri<cx+45&&red(a,ri,ey+19)>160)ri++;
 if(ri-le>32)cx=(le+ri)/2;
 }
 int chin=0,score=0;
 if(ey>0)for(int y=ey+33;y<=ey+55;y++){
 int s=0;for(int x=cx-6;x<=cx+6;x++)s+=max(0,red(a,x,y-3)-red(a,x,y));
 if(s>score){score=s;chin=y;}}
 if(score<115)chin=0;
 log.printf("%s,%s,%s,%d,%d,%d,%d,%d",id,kind,crop,cx,ex,ey,chin,ey>0?span(a,cx,ey+20,true):0);
 for(int y:new int[]{255,307,359,403,454,505,568,630,680,704}){
 var runs=new ArrayList<Integer>();int n=0;
 for(int x=0;x<W;x++){if(fg(a.getRGB(x,y)))n++;else {if(n>5)runs.add(n);n=0;}}
 int k=runs.size();log.print(","+(!crop&&k==(y<430?3:2)?runs.get(0):0)+","+(!crop&&k==(y<430?3:2)?runs.get(k-1):0));}
 log.println();
 }
 public static void main(String[] args)throws Exception{
 ImageIO.setUseCache(false);
 log=new PrintWriter("fine.csv");log.print("pose,source,cropped,headX,irisX,eyeY,chinY,cheek");for(int y:new int[]{255,307,359,403,454,505,568,630,680,704})log.print(",R"+y+",L"+y);log.println();
 var raw=new BufferedImage(1184,1586,5);byte[] bytes=((DataBufferByte)raw.getRaster().getDataBuffer()).getData();
 var input=new BufferedInputStream(System.in);var output=new BufferedOutputStream(System.out);
 var board=new BufferedImage(1560,1024,5);var g=board.createGraphics();
 var cache=new HashMap<String,BufferedImage>();var coords=new PrintWriter("trans2.csv");
 var joints=Files.readAllLines(Path.of("projection.csv"));int z=0;
 for(String line:Files.readAllLines(Path.of("sources.txt"))){
 String[] f=line.split("[|]");String id=f[0];if(input.readNBytes(bytes,0,bytes.length)!=bytes.length)throw new IOException();
 for(int j=0;j<3;j++){
 String name=j==0?f[2]:f[4];boolean crop=j==0&&(id.startsWith("mouth")||id.startsWith("turn")&&ImageIO.read(new File(f[2])).getWidth()>1100);
 var a=j==1?norm(raw,false):cache.get(name);
 if(a==null){a=norm(ImageIO.read(new File(name)),crop);cache.put(name,a);}
 if(j==1)coords.printf("%s,%.3f,%.3f,%.8f%n",id,x0,y0,scale);
 calc(a,id,new String[]{"ART","VIDEO","V47"}[j],crop);
 }}coords.close();log.close();}}
