import java.io.*;
import java.nio.file.*;
import java.awt.image.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Build extends Inspect{
 static BufferedImage sheet;static Path root;static java.util.List<String> rows;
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
 static int filter(double u,double v){
 int red=0,green=0,blue=0;
 for(int y=-2;y<=2;y++)for(int x=-2;x<=2;x++){
 int col=sheet.getRGB((int)round(u)+x,(int)round(v)+y);
 int wt=(3-abs(x))*(3-abs(y));red+=wt*(col>>16&255);green+=wt*(col>>8&255);blue+=wt*(col&255);}
 return (red/81<<16)|(green/81<<8)|(blue/81);}
 static double bend=6.5;static double swing;static BufferedImage draw(BufferedImage orig,int cell,double dx,double step,BufferedImage start,BufferedImage end){
 var b=blank(W,H);double cx=180+261*(cell%4),cy=cell<4?32:728;
 for(int y=0;y<198;y++)for(int x=0;x<W;x++){
 double u=cx+2*(x-130-dx-swing*clamp((y-60)/75.)-(cell==1?bend:0)*clamp((126-x)/21.)*clamp(1-abs(y-100)/40.)),v=cy+2*y;
 if(abs(x-130)<64)b.setRGB(x,y,mix(filter(floor(u),v),filter(ceil(u),v),u-floor(u)));}
 int[] from=edges(b,49),to=edges(orig,49);
 for(int y=0;y<68;y++)for(int x=0;x<W;x++){
 if(y<50)b.setRGB(x,y,orig.getRGB(x,y));
 else if(abs(x-130)<46){double d=from[0]-to[0]+(x-to[0])*(1.*(from[1]-from[0])/(to[1]-to[0])-1);
 b.setRGB(x,y,sample(sheet,cx+2*(x-130-dx+d*clamp((68-y)/18.)),cy+2*y));}}
 for(int y=187;y<H;y++){
 double w=clamp((y-187)/10.),a=y+5.3*step*clamp(min((y-187)/23.,(319-y)/102.)),z=y-5.3*(1-step)*clamp(min((y-187)/23.,(319-y)/102.));
 int[] e=edges(start,(int)round(a)),f=edges(end,(int)round(z)),h=edges(b,min(y,197));
 double l=(1-w)*h[0]+w*((1-step)*e[0]+step*f[0]),r=(1-w)*h[1]+w*((1-step)*e[1]+step*f[1]);
 for(int x=0;x<W;x++){double t=(x-l)/(r-l);
 double fade=clamp((205-y)/15.);
 double adjust=(1-step)*(3.0*clamp((297-y)/40.)+.04*(122-x)*clamp((y-203)/25.));
 int col=sample(end,x+fade*(f[0]+t*(f[1]-f[0])-x)-(1-fade)*adjust,z);
 b.setRGB(x,y,mix(b.getRGB(x,y),col,w));}}
 var result=blank(W,H);
 for(int y=0;y<H;y++){
 double strength=(1-step)*(.11*clamp((y-168)/12.)*clamp((210-y)/16.)+.115*clamp((y-222)/18.)*clamp((298-y)/10.));
 double mid=124-6*clamp((y-197)/33.);
 for(int x=0;x<W;x++)result.setRGB(x,y,sample(b,x+(x-mid)*strength,y));}
 return result;}
 static double diff(int[] p,int[] q,int l,int h){int n=0,k=0;for(int i=l*W;i<h*W;i++)if(p[i]>1||q[i]>1){n++;if(p[i]!=q[i])k++;}return 100.*k/n;}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));sheet=ImageIO.read(new File("sheet.png"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 var card=blank(1200,1280);var g=card.createGraphics();
 try(var o=new PrintWriter("selection.csv")){
 o.println("pose,view,cell,method");
 for(int j=0;j<2;j++){
 String m=j==0?"wave-0":"explain-0";int f=j==0?31:12;
 var start=get(m+f,"right90");var end=get(m+(f+5),"right90");
 int[] prev=null;
 for(int i=0;i<6;i++){
 String p=m+(f+i);var a=get(p,"right90");var b=a;
 int c=(j==0?new int[]{-1,-1,1,3,-1,-1}:new int[]{-1,-1,-1,6,-1,-1})[i];
 if(c>=0){double t=j==0?(i-1)/3.:.5;
 swing=j==0?-2:-3;b=draw(a,c,j==0?2:2.75,t,start,get(m+(j==0?35:16),"right90"));var pad=blank(280,352);var pg=pad.createGraphics();pg.drawImage(b,10,16,null);pg.dispose();
 ImageIO.write(pad,"png",new File("keys/"+p+"-right90.png"));o.println(p+",right90,"+c+",profile");b=fit(new File("keys/"+p+"-right90.png"),320);}
 var mask=measure(b);if(prev!=null)System.out.printf("%s %.2f %.2f%n",p,diff(prev,mask,55,181),diff(prev,mask,181,320));prev=mask;
 for(int k=0;k<2;k++)g.drawImage(k==0?a:b,i*200,j*640+k*320,i*200+200,j*640+k*320+320,30,0,230,320,null);
 }}}
 ImageIO.write(card,"png",new File("compare.png"));}}
