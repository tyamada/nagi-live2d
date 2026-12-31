import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
import java.awt.image.*;
import static java.lang.Math.*;
class Build extends Inspect{
 static double clip(double z){return min(1,max(0,z));}
 static BufferedImage[] cell=new BufferedImage[27];
 static BufferedImage load(String s)throws Exception{return ImageIO.read(new File(s));}
 static BufferedImage normalize(BufferedImage a){
 int t=0,b=a.getHeight()-1,l=a.getWidth(),r=0;
 while(count(a,t)<3)t++;while(count(a,b)<3)b--;
 for(int y=b-12;y<=b;y++)for(int x=0;x<a.getWidth();x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}
 var z=blank(W,H);var g=z.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
 double sc=320./(b-t+1);g.translate(130,0);g.scale(sc,sc);g.translate(-(l+r)*.5,-t);g.drawImage(a,0,0,null);g.dispose();return z;}
 static int[] edges(BufferedImage a,int y){int l=W,r=0;for(int x=0;x<W;x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}return new int[]{l,r};}
 static void neck(BufferedImage a,BufferedImage b){int h=49;
 int[] src=edges(a,h-1),dst=edges(b,h);
 double ratio=(src[1]-src[0]+1.)/(dst[1]-dst[0]+1.);
 double center=(dst[1]+dst[0])*.5,offset=(src[1]+src[0])*.5-center;
 for(int y=0;y<h;y++)for(int x=0;x<W;x++)b.setRGB(x,y,rgb(a,x+offset+(x-center)*(ratio-1)*clip((y-44)/4.),y));}
 static int count(BufferedImage a,int y){int n=0;for(int x=0;x<a.getWidth();x++)if(ink(a.getRGB(x,y)))n++;return n;}
 static int rgb(BufferedImage a,double x,double y){
 if(x<0||x>=259||y<0||y>319)return -1;
 int i=(int)x,j=(int)y,k=min(j+1,319),v=0;double u=x-i,w=y-j;
 for(int s=0;s<24;s+=8)v|=(int)round((1-w)*((1-u)*(a.getRGB(i,j)>>s&255)+u*(a.getRGB(i+1,j)>>s&255))+w*((1-u)*(a.getRGB(i,k)>>s&255)+u*(a.getRGB(i+1,k)>>s&255)))<<s;
 return v;}
 static BufferedImage warp(BufferedImage a,int sign,double scale,double down,double tilt){
 var b=blank(W,H);
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){
 double u=sign*(x-130),z=max(0,u-25),v=clip((y-15)/24.)*clip((201-y)/45.);
 double cut=scale<1?max(12,scale*60-14):60;
 double dist=z+min(z,cut)*(1/scale-1);
 b.setRGB(x,y,rgb(a,x+sign*(dist-z)*v,y-v*(down*clip(z/cut)+tilt*max(0,z-cut))));
 }return b;}
 public static void main(String[] args)throws Exception{
 ImageIO.setUseCache(false);
 for(int j=0;j<3;j++){var a=load(j==0?"sheet.png":j==1?"side.png":"palms.png");for(int i=0;i<9;i++)cell[j*9+i]=normalize(a.getSubimage(i%3*418+6,i/3*418+6,406,406));}
 var d=Path.of(args[0]);var rows=Files.readAllLines(d.resolve("manifest.csv"));new File("keys").mkdir();
 var gallery=blank(1040,1600);var g=gallery.createGraphics();int pos=0;
 try(var out=new PrintWriter("selection.csv")){
 out.println("pose,view,cell,method");
 for(int i=9;i<rows.size();i++){
 var r=rows.get(i).split(",");String p=r[0],v=r[1],m=p.split("-")[0];int f=Integer.parseInt(p.split("-")[1]),j=(i-9)%8,c=-1,s=-1;double scale=1,dy=0,tilt=0;
 var a=fit(d.resolve(r[2]).toFile(),320);BufferedImage b=null;String method="pose";
 if(m.equals("wave")){
 if(j==0){
 if(f>=34&&f<=37){c=f<=35?2:3;scale=new double[]{.72,.81,.78,.84}[f-34];dy=new double[]{-22,-24,-12,-18}[f-34];}
 if(f>=38&&f<=41){c=f==41?24:25;scale=f==41?.84:.71;dy=new double[]{16,7,1,14}[f-38];}
 if(f>=59&&f<=63){c=1;dy=-29+(f-59)*6;scale=1.07;}
 if(f==69)c=2;
 }
 if((j==3||j==4)&&f>=34&&f<=39){s=1;c=(j==4?9:10)+(f>=38?3:0);scale=(j==4?.73:.61)+.04*(f-34)-(f>=38?.29:0);dy=f>=38?(f==38?24:14):2-5*(f-34);}
 if((j==1||j==7)&&f==39){c=j==1?14:11;scale=j==1?.69:.9;dy=7;}
 if(j==6&&f>=34&&f<=63){
 s=1;
 if(f<=37||f>=59){c=f<=35||f>=62?17:16;dy=f<=37?(35-f)*4:(f-60)*5;scale=.94;}
 else{c=f<=40||f>=57?18:f<=42||f>=55?19:20;scale=1+.17*sin((f-40)*1.1);dy=f==38||f==58?13:f==39||f==57?6:0;}}
 }
 if(m.equals("explain")){
 if(j==0&&f>=16&&f<=21){c=f<=18?2:3;scale=new double[]{.81,.86,.92,.72,.72,.65}[f-16];dy=new double[]{-8,-13,-17,-2,-5,-11}[f-16];}
 if(j==0&&f>=22&&f<=26){c=21+(f%3);scale=.57;dy=31-f;tilt=0;}
 if(j==6&&f>=16&&f<=56){c=f==56||f<=19?17:16;s=1;dy=f==45?6:f<=19?(17-f)*4:f<=24?(24-f)*3:0;}
 }
 if(m.equals("bow")&&j==0&&(f==16||f==64))c=f==16?5:6;
 if(m.equals("shift")&&j==0){b=blank(W,H);method="contact";double dx=switch(f){case 15->2;case 28,50,85->-1;default->0;};
 if(dx==0)continue;
 for(int y=0;y<H;y++)for(int x=0;x<W;x++)b.setRGB(x,y,rgb(a,x-dx*clip((y-229)/60.)*max(-1,min(1,(x-130)/4.)),y));}
 if(m.equals("turn")&&j==0&&(f==23||f==24||f==72))c=f==72?8:7;
 if(m.equals("mouth")){
 var fixed=fit(d.resolve(rows.get(i-(i-9)%64+j).split(",")[2]).toFile(),320);
 if(f==9)continue;
 b=fixed;method="neck";neck(a,b);}
 if(c>=0){b=warp(cell[c],s,scale,dy,tilt);
 if(c==16){
 double delta=(sin((f-27)*.46)*2);var z=blank(W,H);
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){double w=clip((y-81)/23.)*clip((145-y)/24.)*clip((s*(x-130)-6)/20.);
 z.setRGB(x,y,rgb(b,x-w*s*delta,y-w*(delta*1.5)));}
 b=z;}
 }
 if(b==null)continue;
 if(c!=24&&c>=0&&j==0&&(m.equals("wave")||m.equals("explain"))){
 neck(a,b);
 }
 if(c>=21&&c<=23){
 var z=blank(W,H);
 double angle=(f-21)*.155;
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){
 double dx=x-94,dy0=y-108,t=angle*clip(-dx/8)*clip((y-65)/20.)*clip((144-y)/20.);
 z.setRGB(x,y,rgb(b,94+dx*cos(t)+dy0*sin(t),108+dy0*cos(t)-dx*sin(t)));}
 b=z;}
 out.println(p+","+v+","+c+","+method);
 var pad=blank(280,352);var pg=pad.createGraphics();pg.drawImage(b,10,16,null);pg.dispose();ImageIO.write(pad,"png",new File("keys/"+p+"-"+v+".png"));
 if(j==0||j==6){int x=pos%8*130,y=pos/8*160;g.drawImage(b,x,y,130,160,null);g.drawString(""+f+"/"+j,x,y+15);pos++;}
 }}ImageIO.write(gallery,"png",new File("check.png"));}}
