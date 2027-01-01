import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class FaceCut {
 static BufferedImage src;
 static int w,h;
 static String key;
 static TreeMap<String,Rectangle> bounds;
 static String[][] map;
 static int r,g,b;
 static double sq(double x){return x*x;}
 static double path(double x,double... a){
  for(int i=2;i<a.length;i+=2)if(x<=a[i])return a[i-1]+(a[i+1]-a[i-1])*(x-a[i-2])/(a[i]-a[i-2]);
  return a[a.length-1];
 }
 static boolean skin(){return r>=130&&r>b+9;}
 static String eye(boolean R,int x,int y,double cx,double cy,double rx,double ry,double top,double bot,double lim,double pupil,boolean half){
  String side=R?"R_":"L_";
  double dx=x-cx,dy=y-cy;
  if(y<=top)return side+(abs(dx)>rx*1.45?"LashTail":"UpperLash");
  if(y>=lim&& (b<g+15||r>150&&g<170))return side+"LowerLid";
  if(sq(dx/rx)+sq(dy/ry)<=1.03){
   if(r>183&&g>180&&b>177&&dy<1&&abs(dx)<rx*.83)return side+"Catchlight";
   if(sq(dx/pupil)+sq(dy/(pupil*1.24))<=1.12&&r<51)return side+"Pupil";
   if(sq(dx/rx)+sq(dy/ry)>.76)return side+"IrisRim";
   return side+(dy<0?"IrisShade":"IrisLight");
  }
  if(y>=bot-1.3)return side+"LowerLid";
  if(r<83&&g<83)return side+"UpperLash";
  return side+(y<top+ry*.30?"WhiteShadow":"Sclera");
 }
 static String base(int x,int y){
  boolean R=x<260;int u=R?x:518-x;
  String s=R?"R_":"L_";
  if(u<158||y<95||y>299)return null;
  if(u<=173){
   if(y<183||y>229)return null;
   int l=174,t=157;
   for(int k=158;k<=173;k++){
    int color=src.getRGB(R?k:518-k,y);
    if((color>>16&255)>120&&(color>>16&255)>(color&255)+12){l=min(l,k);t=k;}
   }
   if(t<l||u<l-1||u>t)return null;
   if(u<=l||y<186)return s+"EarLine";
   if(y>=210)return s+"EarLobe";
   return s+(u>=162&&y>189&&y<207?"EarFold":"EarRim");
  }
  if(u<185)return null;
  if(y>=160&&y<=171&&u>=204&&u<242){
   double mid=path(u,193,165,204,163.8,216,162.7,224,163,233,164.3,243,168.2);
   if(abs(y-mid)<1.85&&r<172&&(skin()||r<110&&u>206))return s+"Brow";
  }
  if(u>=185&&u<=239&&y>=181&&y<=207){
   double t=path(u,185,188,191,187,202,183,213,182.5,223,183,231,185,238,193);
   double z=path(u,185,188,193,193,199,199,206,204,214,206,225,205.8,230,204,235,200,239,196);
   double lid=path(u,185,188,192,191,197,189,205,187.3,216,186.4,227,187.8,233,190.3,239,196);
   if(y>=t-1&&y<=z+1&&(u>=191&&u<236||r<53)){
    if((u<191||u>235)&&r>=53)return null;
    if(y<lid+1&&skin()&&r>160)return s+"LidFold";
    if(y>lid&&skin()&&r>210&&y<z-1)return s+"UnderEye";
    return eye(R,x,y,R?219.6:299.7,194.4,12.4,11.9,lid,z,z-1,2.65,false);
   }
  }
  if(y>=233&&y<=240&&u>=189&&u<=192&&skin())return s+"SideShadow";
  if(y>232){
   double edge=path(u,185,229,190,233,196,242,200,250,205,257,210,263,220,271,230,279,240,286,250,293,259,298.5);
   if(y>=edge-6){
    int best=-1;
    for(int yy=(int)edge-5;yy<=edge+5;yy++){
     int c=src.getRGB(x,yy);
     if((c>>16&255)<55&&(c&255)<55)best=yy;
    }
    if(best<0)best=(int)round(edge);
    if(u>202&&u<235){
     for(int k=(int)edge-5;k<=edge+4;k++){
      int col=src.getRGB(x,k);
      if((col>>16&255)<87){best=k;break;}
     }
    }
    if(y>best)return null;
    if(y>=best-2)return u>=245?"ChinLine":s+"JawLine";
   }
  }
  if(!skin()&&!(r>227&&g>208))return null;
  if(y<182&&u<188||y<225&&u<189||y>224&&u<188)return null;
  if(y<157&&x<200)return null;
  if(y<181&&u>=218&&u<=242&&y>=169&&y>169+(u-225)*.4&&r<247)return s+"BrowShade";
  if(y>=176&&y<=186&&u>=195&&u<=240)return s+"LidFold";
  if(x>=257&&x<=262&&y>=219&&y<=237)return y<=230?"NoseLight":"NoseShade";
  if(x>=244&&x<=276&&y>=254&&y<=265){
   if(y>260)return "LipShadow";
   if(abs(x-260)<3)return "LipCentre";
   return s+"LipCorner";
  }
  if(y<180)return r<239?s+"FringeShadow":"Forehead";
  if(y<210)return r<234?s+"TempleShade":"Bridge";
  if(y>=207&&y<237&&u<239)return r<233?s+"SideShadow":s+"Cheek";
  if(y>270&&u>231)return "Chin";
  return u<213?s+"JawSkin":"FaceSkin";
 }
 static String lips(int x,int y){
  int cx=key.equals("neutral")?450:260;
  double d=abs(x-cx);
  if(key.equals("neutral")){
   if(x<435||x>463||y<296||y>305)return null;
   return y>300?"LipShadow":(x<450?"R_Lip":"L_Lip");
  }
  boolean big=key.equals("028"),mid=key.equals("045");
  double rad=big?17:mid?13.5:12.6;
  if(d>rad||y<247||y>278)return null;
  double q=d/rad;
  double top=big?248.8+pow(q,4)*6:mid?252+pow(q,3)*5:255+pow(q,3)*2.5;
  double bot=big?274.3-9*q*q-4*pow(q,6):mid?266-5*q*q-2*pow(q,4):261.7-2.8*q*q;
  if(y<top-1.2||y>bot+1)return null;
  if(q>.83)return x<260?"R_Corner":"L_Corner";
  if(y>bot-1.6)return "LowerLip";
  if(y<top+1)return "UpperLip";
  if((big||mid)&&r>103&&g>81&&b>80&&g>r*.74&&y<(big?253:mid?257:258))return "Teeth";
  if(y<(big?255+4*q*q:mid?258+2*q*q:258.5+q*q))return "Cavity";
  if(y<(big?260+5*q*q:mid?260+2*q*q:259+q*q))return "TongueShade";
  return "Tongue";
 }
 static String lids(int x,int y){
  boolean R=x<579,half=key.equals("009"),closed=key.equals("013");
  int u=R?x:1161-x;
  String s=R?"R_":"L_";
  if(u<450||u>548||y<455||y>531)return null;
  if(closed){
   if(u<458||u>544||u<467&&y>517||y<506||y>527||r>174)return null;
   return s+(u<477?"ClosedLashes":"ClosedLine");
  }
  double cx=half?(R?510.4:661.7):(R?508.9:659.3);
  double cy=half?489:492;
  if(y<(half?477:470)){

   return null;
  }
  double top=half?path(u,450,485,473,483,495,481,519,482,535,485,548,494):path(u,450,481,471,477,493,473,520,474,534,478,548,491);
  double bot=path(u,450,482,465,487,480,497,492,504,509,510,524,508,539,501,548,494)+(half?0:3);
  double lash=top+(half?7:8);
  if(u<(half?457:454)||u>546||y<top-3||y>bot+4)return null;
  if(skin()&&r>163&&g>=b)return null;
  if(skin()&&r>174&&b-g<14)return null;
  if(u<461&&r>80||u>540&&r>166)return null;
  if(y>bot+1&&r>148&&b<r+5)return null;
  if(skin()&&r>184&&y<lash)return s+"Fold";
  return eye(R,x,y,cx,cy,20.2,half?20:21,lash,bot,bot-2,3.5,half);
 }
 static void cut(String name,Path dev)throws Exception{
  key=name;String id=name.equals("neutral")?"explain-023":"mouth-"+name;
  src=ImageIO.read(dev.resolve("trio-key-art-v6/full/"+id+"-front.png").toFile());
  w=src.getWidth();h=src.getHeight();bounds=new TreeMap<>();map=new String[w][h];
  for(int y=0;y<h;y++)for(int x=0;x<w;x++){
   int c=src.getRGB(x,y);r=c>>16&255;g=c>>8&255;b=c&255;
   String k=key.equals("053")?base(x,y):key.equals("neutral")||key.equals("028")||key.equals("045")||key.equals("048")?lips(x,y):lids(x,y);
   if(k==null)continue;
   map[x][y]=k;
   bounds.computeIfAbsent(k,t->new Rectangle()).add(x,y);
  }
  // Discard only disconnected flecks from the crop boundary.
  boolean[][] seen=new boolean[w][h];
  for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(map[x][y]!=null&&!seen[x][y]){
   var todo=new ArrayList<Integer>();todo.add(x+y*w);seen[x][y]=true;
   for(int i=0;i<todo.size();i++){
    int v=todo.get(i);
    for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
     int X=v%w+dx,Y=v/w+dy;
     if(!seen[X][Y]&&map[X][Y]!=null){seen[X][Y]=true;todo.add(Y*w+X);}
    }
   }
   if(todo.size()<8)for(int v:todo)map[v%w][v/w]=null;
  }
  if(name.equals("053")){
   // Classify enclosed pixels on the blurred brow and lash boundaries.
   boolean[][] outside=new boolean[w][h];var flood=new ArrayList<Integer>();
   flood.add(0);outside[0][0]=true;
   for(int i=0;i<flood.size();i++){
    int v=flood.get(i);
    for(int j:new int[]{v-1,v+1,v-w,v+w})if(j>=0&&j<w*h&&map[j%w][j/w]==null&&!outside[j%w][j/w]){
     flood.add(j);outside[j%w][j/w]=true;
    }
   }
   for(int x=151;x<370;x++)for(int y=95;y<300;y++)if(map[x][y]==null&&!outside[x][y]){
    String tile=(x<260?"R_":"L_")+(y<174?"Brow":y<207?"LidFold":"JawSkin");
    int c=src.getRGB(x,y); if((c>>16&255)<110 || (c>>16&255)<(c&255)&&y<184)continue;
    map[x][y]=tile;
   }
  }
  Files.createDirectories(Path.of("parts",id));
  var composite=new BufferedImage(w,h,2);
  int n=0;for(var e:bounds.entrySet()){
   var a=e.getValue();int l=w,t=h,j=0,z=0;
   for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(e.getKey().equals(map[x][y])){l=min(l,x);t=min(t,y);j=max(j,x);z=max(z,y);}
   if(j<l)continue;
   var patch=new BufferedImage(j-l+1,z-t+1,2);int count=0;
   for(int y=t;y<=z;y++)for(int x=l;x<=j;x++)if(e.getKey().equals(map[x][y])){
    int c=src.getRGB(x,y);patch.setRGB(x-l,y-t,c);composite.setRGB(x,y,c);count++;
   }
   String file="parts/"+id+"/"+e.getKey()+".png";
   ImageIO.write(patch,"png",new File(file));out.println(id+","+e.getKey()+","+l+","+t+","+patch.getWidth()+","+patch.getHeight()+","+count+","+file);
   n+=count;
  }
  ImageIO.write(composite,"png",new File(id+".png"));System.out.println(id+" "+bounds.size()+" "+n);
 }
 static PrintWriter out;
 public static void main(String[] args)throws Exception{
  out=new PrintWriter("layers.csv");out.println("pose,layer,x,y,w,h,pixels,file");
  for(String n:"053 009 013 020 028 045 048 neutral".split(" "))cut(n,Path.of(args[0]));
  out.close();
 }
}
