import java.awt.image.*;
import java.util.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Paint extends Inspect{
 static BufferedImage ref;
 static int lum(int a){return (3*(a>>16&255)+5*(a>>8&255)+2*(a&255))/10;}
 static int mix(int a,int b,double t){
  int out=0;t=min(1,max(0,t));for(int j=0;j<24;j+=8)out|=(int)round((a>>j&255)*(1-t)+(b>>j&255)*t)<<j;return out;
 }
 static int sample(double x,double y){return ref.getRGB((int)round(x*1.28),(int)round(y*1.28));}
 static void dye(Patch p){
  int k=p.k;boolean shoe=k>=10&&k<18,skirt=k>=55,sock=k<10,ribbon=k>=49&&k<=54&&k!=51;
  int[] hist=new int[256];int n=0;
  for(int a:p.atlas)if(a<0){hist[lum(a)]++;n++;}
  int peak=0,m=0;while(peak<255&&(m+=hist[peak])<n*.72)peak++;
  int base=sock?0x38364b:shoe?0x644540:skirt?0x3c3a4e:ribbon?0x2a6680:0xdfd5e8;
  int shadow=sock?0x242231:shoe?0x392322:skirt?0x242332:ribbon?0x103949:0xa79bb9;
  int line=shoe?0x21161a:skirt||sock?0x191724:ribbon?0x0e2b40:0x42394e;
  for(int i=0;i<p.atlas.length;i++){
   int a=p.atlas[i];if((a>>>24)==0)continue;
   double x=(p.x+i%p.w)*800./1586,y=(p.y+i/p.w)*800./1586;
   double v=(lum(a)-53.)/max(14,peak-53);
   int c=base;
   if(skirt&&k<63){
    double w=45+min(1,max(0,(y-320)/125))*32;
    int t=sample(250+(x-250)*(.98*w/(50+.226*(y-320))),min(440,max(320,y)));
    if(lum(t)>25&&lum(t)<84&&(t&255)>(t>>16&255))c=mix(base,t,.68);
   }else if(shoe){
    int t=sample((k<14?224:276)+(x-(k<14?220:280))*.86, min(764,max(727,727+(y-730)*.86)));
    if(lum(t)>29&&lum(t)<141&&(t>>16&255)>(t&255))c=mix(base,t,.83);
    if(k==11||k==15)c=0x322329;
   }else if(ribbon){
    int t=sample(250+(x-250)*.85,200+(y-207)*.72);
    if((t&255)>(t>>16&255)+20&&lum(t)<143)c=mix(base,t,.77);
   }else if(!sock&&!skirt){
    int t=sample(x,y);
    if(lum(t)>141&&(t&255)>(t>>8&255)+4&&(t&255)>(t>>16&255))c=mix(base,t,.49);
   }
   c=mix(c,shadow,(1-v)*2.3);if(v<.63)c=mix(line,c,v/.63);
   if(v>1)c=mix(c,0xfff8fe,min(.2,(v-1)*.68));
   p.atlas[i]=(a&0xff000000)|c;
  }
 }
 static int skin(int a,int x,int y,boolean edge){
  if((a>>>24)==0)return a;
  int r=a>>16&255,g=a>>8&255,b=a&255;
  if(y<875&&r>g+8&&r>b+10)return a;
  int col=0xdfd5e8;
  if(y>825){
   col=0xf6cebd;
   if(y>1158)col=0x38364b;
   else{
    double h=y*800./1586;
    int t=sample((x<592?223:277)+max(-13,min(13,(x-(x<592?534:650))*.37)),max(458,min(h,575)));
    if((t>>16&255)>180&&(t>>16&255)>(t&255)+22)col=t&0xffffff;
    if(h<465)col=mix(col,0xd89f8c,(465-h)/16);
   }
  }
  if(lum(a)<78 && (y<1010||y>1080||edge))col=mix(0x392a37,col,(lum(a)-43)/35.);
  return (a&0xff000000)|col;
 }
 public static void main(String[] args)throws Exception{
  Path dev=Path.of(args[0]),src=Path.of(args[1]);
  ref=ImageIO.read(dev.resolve("nagi-fullbody-new-art-v3/art/idle.png").toFile());
  var rows=Files.readAllLines(dev.resolve("uniform-parts-v1/layers.csv"));var m=Files.readAllLines(src.resolve("mesh.csv"));var img=ImageIO.read(src.resolve("atlas.png").toFile());
  var f=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("vertices.bin"))));var raw=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("pixels.bin"))));
  var list=new ArrayList<Patch>();for(int i=1;i<=64;i++){var p=new Patch(m.get(i),rows.get(i),f,raw,img);dye(p);list.add(p);}
  for(int i=0;i<5;i++){groups[i]=new BufferedImage(W,H,2);pixels[i]=buffer(groups[i]);}
  var in=new DataInputStream(new java.util.zip.InflaterInputStream(Files.newInputStream(src.resolve("planes.dat")),new java.util.zip.Inflater(),65536));
  var lines=Files.readAllLines(src.resolve("poses.txt"));lines.remove(0);
  var plane=new int[3][N];var bytes=new byte[4*N];var im=new BufferedImage(W,H,2);var c=buffer(im);
  Files.createDirectories(Path.of("frames"));
  for(var l:lines){
   String id=l.split(" ")[0];if(!id.equals(in.readUTF()))throw new Error();
   for(var arr:plane){in.readFully(bytes);java.nio.ByteBuffer.wrap(bytes).asIntBuffer().get(arr);}
   for(var a:pixels)Arrays.fill(a,0);for(var p:list){p.read(f);p.paint(false);}
   for(int i=0;i<N;i++){
    int a=skin(plane[0][i],i%W,i/W,i<5||i>=N-5||plane[0][i-4]>=0||plane[0][i+4]>=0);
    for(int j=0;j<4;j++)a=blend(a,pixels[j][i]);
    c[i]=blend(blend(blend(a,plane[1][i]),pixels[4][i]),plane[2][i]);
   }
   ImageIO.write(im,"png",new File("frames/"+id+".png"));
   if(args.length>2)break;
  }
 }
}
