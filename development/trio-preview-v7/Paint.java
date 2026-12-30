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

 static double ease(double t){t=max(0,min(1,t));return t*t*(3-2*t);}
 static void band(Patch p){
  // Resolve duplicate UV vertices at the waistband seam by using the upper profile.
  Map<Double,Double> edge=new HashMap<>();
  for(int j=1;j<p.pos.length;j+=2)if(p.uv[j]+p.y==619)edge.merge(p.uv[j-1],p.pos[j],Math::min);
  for(int j=1;j<p.pos.length;j+=2){
   double v=p.uv[j]+p.y;
   if(v>=619&&edge.containsKey(p.uv[j-1]))p.pos[j]=min(p.pos[j],edge.get(p.uv[j-1])+v-619);
  }
 }
 static double[] key(boolean wave,int f){
  int[][] a=wave?new int[][]{{0,0,0},{6,0,0},{12,-37,-32},{23,-10,-23},{26,0,-30},{32,108,-28},{39,57,-24},{44,104,24},{47,108,65},{52,132,93},{56,97,59},{61,45,31},{67,0,0},{81,0,0}}:
  new int[][]{{0,0,0},{6,0,0},{14,0,-55},{19,10,-74},{25,66,-99},{30,77,-87},{37,107,-28},{44,108,-32},{52,95,-62},{59,48,-61},{66,14,-60},{74,0,0},{84,0,0}};
  for(int i=1;i<a.length;i++)if(f<=a[i][0]){
   double t=(f-a[i-1][0])*1./(a[i][0]-a[i-1][0]);t=.55*t+.45*ease(t);
   return new double[]{a[i-1][1]*(1-t)+a[i][1]*t,a[i-1][2]*(1-t)+a[i][2]*t};
  }throw new Error();
 }
 static void arm(Patch p,double dx,double dy,boolean wave){
  for(int j=1;j<p.pos.length;j+=2){
   double h=p.uv[j]+p.y;
   double a=ease((h-414)/182),b=ease((h-632)/124);
   double e=wave?.79:.63;
   p.pos[j-1]+=dx*(a*e+b*(1-e));
   p.pos[j]+=dy*(wave?.34*a+.66*b:.50*a+.50*b);
  }
 }

 static void seam(int[] base,String id,int frame,double bend){
  String name=id.split("-")[0];
  int end=switch(name){case "wave"->81;case "explain"->84;case "shift"->102;case "turn"->96;case "mouth"->62;default->80;};
  double w=ease(min(frame,end-frame)/3.);
  if(w==0)return;
  boolean raised=name.equals("wave")||name.equals("explain");
  for(int side:new int[]{-1,1})for(int y=355;y<672;y++){
   int edge=0,join=0;
   long sleeve=side<0?7L<<18:7L<<25;
   for(int d=54;d<=253;d++){
    int i=y*W+592+side*d;
    if((masks[i]&sleeve)!=0)edge=d;
    if(d<165&&(masks[i]&(63L<<32))!=0)join=d;
   }
   if(edge>88&&y<561){
    // Clip only the underlying body. Fingers and cuffs have separate draw orders.
    for(int d=edge;d<edge+24;d++){
     int i=y*W+592+side*d;
     base[i]=(base[i]&0xffffff)|((int)round((base[i]>>>24)*(1-w))<<24);
    }
   }
   if(join>68&&edge>join+5&&y<600){
    double amount=w*ease((y-376)/46.)*ease((595-y)/49.);
    for(int u=-18;u<=18;u++){
     int i=y*W+592+side*(join+u),a=pixels[2][i];
     if(a>=0||pixels[2][i+side*4]>=0||pixels[2][i-side*4]>=0)continue;
     double shade=amount*exp(-pow((u-3)/8.,2));
     if(raised&&side<0&&u>2&&lum(a)<155){
      pixels[2][i]=0xff000000|mix(a,0xb4a8c4,.44*amount*ease((18-u)/6.));
     }else if(u>=-2&&u<=1&&lum(a)<152){
      pixels[2][i]=0xff000000|mix(a,0x3b3147,amount*(raised&&side<0?.07:.32));
     }else if(lum(a)>144){
      pixels[2][i]=0xff000000|mix(a,0x80728f,shade*(name.equals("shift")?.32:.16));
     }
    }
   }
   if(bend>.01&&y>515){
    for(int d=90;d<=175;d++){
     int i=y*W+592+side*d;
     for(int g:new int[]{2,4}){
      int[] a=pixels[g];
      if(a[i]>=0||a[i-6]>=0||a[i+6]>=0||a[i-4*W]>=0||a[i+4*W]>=0)continue;
      if(lum(a[i])<175&&lum(a[i-W*4])+lum(a[i+W*4])>lum(a[i])*2+24)
       a[i]=0xff000000|mix(a[i],0xc2b5ce,.56*bend*exp(-pow((y-602)/53.,2)));
     }
    }
   }
  }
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
  var out=new PrintWriter("belt.csv");out.println("id,bandRows,pleatRows,shirtRows,splitColumns,centerLayers");
  for(var l:lines){
   String id=l.split(" ")[0];if(!id.equals(in.readUTF()))throw new Error();
   for(var arr:plane){in.readFully(bytes);java.nio.ByteBuffer.wrap(bytes).asIntBuffer().get(arr);}

   boolean bow=id.startsWith("bow"),wave=id.startsWith("wave");
   int frame=Integer.parseInt(id.split("-")[1]);
   double[] offset=!(wave||id.startsWith("explain"))?new double[2]:key(wave,frame);
   int dx=(int)round(offset[0]),dy=(int)round(offset[1]),t=abs(dx)+abs(dy);
   double bend=bow?max(0,Double.parseDouble(l.split(" ")[2])):0;
   int lift=(int)round(46*bend);
   double salute=wave?ease((frame-34)/11.)*ease((61-frame)/10.):0;
   for(var a:pixels)Arrays.fill(a,0);Arrays.fill(masks,0);
   for(var p:list){
    p.read(f);
    if(bow&&p.k==63&&Double.parseDouble(l.split(" ")[2])!=0)band(p);
    if(t>0&&p.k>=18&&p.k<=24)arm(p,dx,dy,wave);
    if(bend>0){
     if(p.k>=49&&p.k<=54&&p.k!=51){
      for(int j=1;j<p.pos.length;j+=2)p.pos[j]-=bend*(66+.23*(p.uv[j]+p.y-398));
     }
     if(p.k>=18&&p.k<=31)for(int j=1;j<p.pos.length;j+=2)
       p.pos[j]-=lift*ease((p.uv[j]+p.y-470)/292.);
    }
    if(salute>0&&p.k>=18&&p.k<=24)
     for(int j=1;j<p.pos.length;j+=2){
      double w=salute*exp(-pow((p.uv[j]+p.y-610)/78.,2));
      p.pos[j-1]+=13*w;p.pos[j]+=10*w;
     }
    p.paint(false);
   }
   if(bow){
   int splits=0;
   for(int x=490;x<=694;x++){
    int runs=0;boolean prevBand=false;
    for(int y=515;y<741;y++){boolean band=masks[y*W+x]<0;if(band&&!prevBand)runs++;prevBand=band;}
    if(runs>1)splits++;
   }
   String log="";int prev=-1;int[] counts=new int[65];
   for(int y=530;y<790;y++){
    long mask=masks[y*W+592];int k=mask==0?64:63-Long.numberOfLeadingZeros(mask);counts[k]++;
    if(k!=prev)log+=y+":"+(k==64?"none":list.get(k).name)+" ";prev=k;
   }
   out.println(id+","+counts[63]+","+Arrays.stream(counts,55,63).sum()+","+Arrays.stream(counts,18,55).sum()+","+splits+","+log);

   }
   if(lift>0){
    for(int y=535;y<815;y++)for(int x=300;x<884;x++){
     int i=y*W+x;
     if(abs(x-592)>108&&pixels[4][i]==0&&pixels[2][i]==0&&pixels[3][i]==0)plane[0][i]=0;
    }
    System.arraycopy(plane[1],lift*W,plane[1],0,N-lift*W);
    Arrays.fill(plane[1],N-lift*W,N,0);
   }
   if(t>0){
    int[] hand=plane[1].clone(),under=plane[0].clone();
    // Keep the underlying wrist within a narrow margin of the hand.
    boolean[] wrist=new boolean[N];
    for(int y=130;y<969;y++)for(int x=20;x<563;x++)if(hand[y*W+x]<0){
     if(hand[y*W+x-1]<0&&hand[y*W+x+1]<0&&hand[y*W+x-W]<0&&hand[y*W+x+W]<0)continue;
     for(int v=-14;v<=14;v++)Arrays.fill(wrist,(y+v)*W+x-14,(y+v)*W+x+15,true);
    }
    for(int y=100;y<990;y++)for(int x=0;x<590;x++){
     int i=y*W+x;
     plane[1][i]=x>=dx&&x-dx<590?hand[i-dy*W-dx]:0;
     if(x<487&&y>310&&y<880)plane[0][i]=0;
     int k=i-dy*W-dx;
     if(x>=dx&&x-dx<523&&wrist[k]&&under[k]<0&&plane[0][i]>=0)plane[0][i]=under[k];
    }
   }
   if(id.startsWith("explain")&&frame>=17&&frame<=34){
    double power=ease((frame-17)/7.)*ease((34-frame)/8.);
    int[] a=plane[1].clone();double cx=0,cy=0,n=0;
    for(int y=300;y<920;y++)for(int x=0;x<540;x++)if(a[y*W+x]<0){cx+=x;cy+=y;n++;}
    cx/=n;cy/=n;
    for(int y=300;y<920;y++)for(int x=0;x<550;x++){
     // Local palm basis: preserve the wrist, bring the four fingertips forward.
     double depth=power*ease((y-cy+13)/30.)*ease((cx+26-x)/31.);
     double px=x+(x-cx-3)*.34*depth,py=y+(y-cy-4)*.21*depth;
     double angle=power*.49*ease((cx+38-px)/40.);
     double u=(px-cx)*(1+power*.17),v=py-cy;
     int ix=(int)round(cx+u*cos(angle)+v*sin(angle)),iy=(int)round(cy-u*sin(angle)+v*cos(angle));
     plane[1][y*W+x]=ix>=0&&ix<560&&iy>=0&&iy<H?a[iy*W+ix]:0;
     int color=plane[1][y*W+x];
     if(color<0&&depth>0){
      double crease=exp(-pow((py-cy-11-.48*(px-cx))/6,2));
      plane[1][y*W+x]=(color&0xff000000)|mix(color,0xaa614b,.24*depth*crease);
     }
    }
   }
   seam(plane[0],id,frame,bend);
   for(int i=0;i<N;i++){
    int a=skin(plane[0][i],i%W,i/W,i<5||i>=N-5||plane[0][i-4]>=0||plane[0][i+4]>=0);
    for(int j=0;j<4;j++)a=blend(a,pixels[j][i]);
    c[i]=blend(blend(blend(a,plane[1][i]),pixels[4][i]),plane[2][i]);
   }
   ImageIO.write(im,"png",new File("frames/"+id+".png"));

  }out.close();
 }
}
