import java.io.*;
import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import javax.imageio.*;
import static java.lang.Math.*;

class Fix extends Check{
 // Elbow and wrist in a crop starting at (45,50), for oblique and frontal keys
 static final int[][] anchors={
 {376,122,46,144,72},{381,124,45,144,71},{416,123,44,144,70},{421,125,43,146,69},
 {456,124,42,147,64},{461,125,42,147,63},{496,124,40,144,57},{501,125,40,147,57},
 {536,124,53,150,52},{541,123,53,149,52},{576,124,48,149,45},{581,125,44,151,43}};
 static BufferedImage plate;
 static boolean warmArm(int c){return (c>>16&255)>(c&255)+8;}
 static int tex(int x,int y){return plate.getRGB(2*x,2*y);}
 static int mix(int a,int b,double t){
 int v=0;for(int j=0;j<24;j+=8)v|=(int)round((a>>j&255)*(1-t)+(b>>j&255)*t)<<j;return v|0xff000000;}
 static int[] points(int id){
 for(var p:anchors)if(p[0]==id)return new int[]{45+p[1],50+p[2],45+p[3],50+p[4]};
 if(id>=751&&id<=1191)return new int[]{140,93,155,55};
 if(id>=551&&id<=1351)return new int[]{133,104,156,(id==671||id==711||id==1231||id==1271)?69:78};


 return new int[]{118,106,156,(id==471||id==511||id==2711||id==1391||id==1431||id==1471||id==2111)?107:110};}
 public static void main(String[] args)throws Exception{
 System.setProperty("prior","true");String d=args[0];load(d);
 plate=ImageIO.read(new File("plate.png"));Files.createDirectories(Path.of("tiles"));
 var sheet=blank(1200,720);var g=sheet.createGraphics();int j=0;
 try(var out=new PrintWriter("changes.csv")){
 for(var line:Files.readAllLines(Path.of(d,"uniform-imagegen-v8/priority.csv")).subList(1,96)){
 var p=line.split(",");int id=Integer.parseInt(p[0]);var view=p[2];boolean side=view.equals("right90"),rear=view.endsWith("135")||view.equals("back");
 var a=tile(d,id);
 boolean far=(id>=751&&id<=1151||id==711||id==471||id==511||id==391||id==431||id==1871||id==1911||id==1951);
 if(!(side&&(id>=551&&id<=1351||id>=2071&&id<=2751)||rear&&id>=376))continue;
 var ref=tile(d,-(id/5+1));var pts=points(id);
 int ex=pts[0],ey=pts[1],wx=pts[2],wy=pts[3];double len=hypot(wx-ex,wy-ey),ux=(wx-ex)/len,uy=(wy-ey)/len;
 int seam=view.equals("left45")?114:view.equals("right45")?135:130;
 for(int y=0;y<136;y++){
 int[] row=profile(ref,y);
 for(int x=0;x<W;x++){
 int old=a.getRGB(x,y),c=ref.getRGB(x,y),r=c>>16&255,b=c&255,h=c>>8&255;
 double along=(x-ex)*ux+(y-ey)*uy,normal=(x-ex)*uy-(y-ey)*ux;
 boolean near=abs(normal)<11&&along>=-9&&along<len+1;
 if(!side&&(rear?x<seam:x>seam)&&!near)continue;
 if(rear&&y<55){if(x>160)a.setRGB(x,y,0xffffff);continue;}
 if(!side&&y<54&&abs(x-130)<35&&!(abs(x-wx)<18&&wy<70))continue;
 if(!side&&y<50&&abs(x-130)<36&&abs(wx-x)>16)continue;
 int v=c;
 if(ink(c)&&y>=48){
 boolean warm=r>b+12&&r>h+5;
 boolean cloth=b>r+4&&b-r<50&&b>=h&&h>95;
 if(near&&r-b>4&&r>90&&along<len){
 int color=along>len-7?tex(810,153):tex(780+(int)(min(1,max(0,along/len))*20),153+(int)round(normal*.65));
 v=mix(0x162444,color,min(1,max(.15,(h-50)/134.)));
 }else if(warm&&y>78&&hypot(x-ex,y-ey)<29&&along<9&&r>110)v=mix(0x162444,tex(108,104),min(1,h/180.));
 else if(cloth&&y>=51&&y<123){
 v=mix(tex(108,172),c,.29);
 if(side&&row[1]-x<=2&&y>=57)v=0xf2c051;
 }
 if(!side&&cloth&&abs(x-seam)<16&&((old&255)-(old>>16&255)>26&&(old&255)-(old>>8&255)<44||(old>>16&255)-(old&255)>85))v=old;
 if(!side&&y<56&&abs(x-seam)<17&&!near)v=old;
 }
 int ro=old>>16&255,go=old>>8&255,bo=old&255;
 boolean skin=r-b>9&&r>90;
 if(side){
 if(far&&y>77&&x>=112&&x<=134&&(!near||y>ey+9)&&!skin){
 int left=114+(y-78)/14;
 if(y<119&&x>=left&&x<=left+15&&b-r<50&&ink(c))v=x==left||x==left+15?0x243c70:mix(tex(108,104),0x19255a,.22);
 }
 if(y>=113&&(!near||y>ey+8)&&!(y<119&&x>=wx-2&&skin)){
 if(far||id<2000){
 v=old;
 if(!far&&y<121&&x>111&&x<139)v=tex(108,174);
 }
 else if(y<131){
 int edge=108-(y-113)/4;
 v=x<edge||x>143?0xffffff:x==edge||x==143?0x423c47:x>=141?0xf3ca62:tex(108,173);
 }else v=x>150?0xffffff:old;
 }
 if(y>=82&&y<=ey&&skin&&x>ex-18&&x<ex+6&&along<len-8)v=mix(0x162444,tex(108,104),min(1,h/180.));
 if(y>=83&&y<=ey&&hypot(x-ex,y-ey)<21&&r>b&&r>78&&along<len-8)v=mix(0x162444,tex(108,104),min(1,h/180.));
 }else{
 if(y>=111&&!near&&x<164&&x>128){
 if(y>=118)v=old;
 else if(!ink(c))v=0xffffff;
 }
 if(y>=119&&x>=164&&!ink(c))v=0xffffff;
 if(y>=119&&x>=164&&ink(c)&&!near&&r>b+10)v=c;
 if(y<100&&warmArm(c)&&hypot(x-ex,y-ey)<22&&along<len-7)v=mix(0x162444,tex(108,104),min(1,h/180.));
 }
 if(hypot(x-ex,y-ey)<4&&min(r,min(h,b))>164)v=c;
 if(side&&far&&y>=103&&y<=113&&x>=113&&x<136&&!near)v=old;
 if(side&&id<2000&&!far&&y>=112&&y<=117&&x>=107&&x<115&&x>=111-(y-112)/2)v=x==111-(y-112)/2?0x424358:tex(108,171);
 if(side&&id>=2000&&x>150&&y>=126)v=0xffffff;
 if(side&&y>76&&y<110&&near&&abs(normal)>7&&r>170&&r-b>20&&along<len-6)v=mix(0x253458,v,.4);
 if(side&&id>=2000&&x>=wx-1&&y>=109&&y<=120&&skin)v=c;
 if(side&&near&&warmArm(c)&&r>130&&along<len-7&&hypot(x-ex,y-ey)>3.5&&abs(normal)<7)
 v=mix(0x182e64,tex(788,153),min(.98,max(.3,(h-30)/150.)));
 if(side&&y>=83&&y<ey-2&&skin&&x>=ex-10&&x<=ex+3&&along<6)v=mix(0x1c396a,tex(788,153),min(.95,h/165.));
 a.setRGB(x,y,v);
 }}
 var before=tile(d,id);
 if(side){
 // Bridge the waist to the existing lower drawing, ending above the measured hem.
 int bottom=135;int[] edges=profile(before,bottom);
 for(int y=108;y<=bottom;y++){
 double t=(y-108)/27.;
 int left=(int)round((1-t)*profile(ref,108)[0]+t*edges[0]);
 int right=(int)round((1-t)*143+t*min(146,edges[1]));
 for(int x=88;x<=151;x++){
 int c=a.getRGB(x,y),r=c>>16&255,h=c>>8&255,b=c&255;
 if(y<114&&(b-h>27||r-b>13||max(r,max(h,b))<115&&x>left+2))continue;
 if(far&&x>=112&&x<=138)continue;
 if(y<117&&id>=2000&&x>=144)continue;
 int v=x<left||x>right?0xffffff:x==left||x==right?0x485064:x>=right-2?0xf1bf54:tex(108,174);
 if(y>=118&&x>left&&x<right-2){
 int base=before.getRGB(x,y);
 if((base&255)-(base>>16&255)>22&&(base>>8&255)>158)v=mix(v,base,(y-118)/17.);
 }
 a.setRGB(x,y,v);
 }}
 }else{
 var pen=a.createGraphics();pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
 int sx=ex-13,sy=63;
 for(int x=ex-21;x<ex;x++){int c=ref.getRGB(x,sy);if((c&255)-(c>>16&255)>55){sx=x+2;break;}}
 pen.setColor(new Color(0x4c5260));pen.fillOval(sx-3,sy-3,6,6);pen.setColor(Color.WHITE);pen.fillOval(sx-2,sy-2,4,4);pen.dispose();
 }

 for(int yy=136;yy<H;yy++)for(int xx=0;xx<W;xx++)if(a.getRGB(xx,yy)!=before.getRGB(xx,yy))throw new AssertionError();
 var z=blank(W,H+16);var gg=z.createGraphics();gg.drawImage(a,0,16,null);gg.dispose();ImageIO.write(z,"png",new File("tiles/"+id+".png"));
 out.println(id+",sleeve-"+view);int l=j%8*150,t=j/8*120;g.drawImage(a,l,t,l+150,t+120,52,36,202,156,null);g.setColor(Color.black);g.drawString(""+id,l,t+12);j++;
 }}g.dispose();ImageIO.write(sheet,"png",new File("proof.png"));}}
