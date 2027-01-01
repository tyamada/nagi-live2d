import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import static java.lang.Math.*;
import javax.imageio.ImageIO;
class Assemble extends LayerBook{
 static final int W=520,H=462;
 static Path old,art;
 static BufferedImage src,visible,ctx;
 static List<Piece> base=new ArrayList<>(),fill=new ArrayList<>(),alt=new ArrayList<>();
 static Map<String,List<Piece>> groups=new LinkedHashMap<>();
 static PrintWriter reg,table,checks;
 static BufferedImage image(){return new BufferedImage(W,H,2);}
 static BufferedImage readArt(String id)throws Exception{return ImageIO.read(art.resolve(id+".png").toFile());}
 static void save(BufferedImage a,String name)throws Exception{ImageIO.write(a,"png",new File(name+".png"));}
 static int alpha(int c){return c>>>24;}
 static int rgb(int r,int g,int b){return 0xff000000|r<<16|g<<8|b;}
 static int blend(int a,int b,double w){
  w=min(1,max(0,w));int out=0xff000000;
  for(int i=0;i<=16;i+=8)out|=(int)round((a>>i&255)*(1-w)+(b>>i&255)*w)<<i;return out;
 }
 static Piece crop(String id,BufferedImage im){
  int l=W,t=H,r=-1,b=-1,n=0;
  for(int y=0;y<H;y++)for(int x=0;x<W;x++)if(alpha(im.getRGB(x,y))!=0){
   l=min(x,l);r=max(x,r);t=min(y,t);b=max(y,b);n++;
  }
  if(n==0)throw new Error(id);
  return new Piece(id,l,t,im.getSubimage(l,t,r-l+1,b-t+1),n);
 }
 static boolean iris(String n){return n.matches(".*_(Iris.*|Pupil|Catchlight)");}
 static boolean eye(String n){return iris(n)||n.matches(".*_(LashTail|UpperLash|Sclera|WhiteShadow|LowerLid|UnderEye|LidFold)");}
 static boolean lip(String n){return n.contains("Lip");}
 static void load()throws Exception{
  for(String z:Files.readAllLines(old.resolve("layers.csv"))){
   var a=z.split(",");if(a[0].equals("pose"))continue;
   Piece p=new Piece(a[1],Integer.parseInt(a[2]),Integer.parseInt(a[3]),ImageIO.read(old.resolve(a[7]).toFile()),Integer.parseInt(a[6]));
   if(a[0].equals("mouth-053"))base.add(p);else groups.computeIfAbsent(a[0],k->new ArrayList<>()).add(p);
  }
  base.sort(Comparator.comparingInt(p->order(p.id())));
 }
 static double sq(double a){return a*a;}
 static int ax(int x){return min(x,518-x);}
 static boolean inside(int x,int y){
  double a=abs(x-259.);
  if(y<68||y>=243)return false;
  if(y<161)return (a*a/(83*83)+pow((y-161)/93.,2))<=1;
  return a<83-18*pow((y-161)/82.,2);
 }
 static void supplements()throws Exception{
  int[][] colors=new int[W][H];boolean[][] lock=new boolean[W][H];
  for(int y=60;y<=278;y++)for(int x=153;x<=364;x++){
   int c=src.getRGB(x,y);int r=c>>16&255,g=c>>8&255,b=c&255;
   lock[x][y]=alpha(visible.getRGB(x,y))>0&&r>246&&r-b>12&&g>202&&!(y>=158&&y<=210)&&!(y>=250&&y<267&&abs(x-260)<21);
   colors[x][y]=lock[x][y]?c:src.getRGB(260,245);
  }
  for(int k=0;k<360;k++)for(int y=61;y<278;y++)for(int x=154;x<364;x++)if(!lock[x][y]){
   int c=0xff000000;for(int s=0;s<24;s+=8){
    int m=(colors[x-1][y]>>s&255)+(colors[x+1][y]>>s&255)+(colors[x][y-1]>>s&255)+(colors[x][y+1]>>s&255);
    c|=((m+2)/4)<<s;
   }colors[x][y]=c;
  }
  for(boolean R:new boolean[]{true,false}){
   String side=R?"R_":"L_";
   var brow=image();var white=image();var ear=image();var earFold=image();var temple=image();var under=image();
   var ref=readArt("mouth-053-"+(R?"right45":"left45"));
   for(int y=68;y<270;y++)for(int u=155;u<=259;u++){
    int x=R?u:518-u,c=colors[x][y];
    if(inside(x,y)&&u<201)temple.setRGB(x,y,blend(c,0xffd49282,.19*max(0,(193-u)/17.)));
    if(y>=152&&y<=213&&u>=181&&u<=245&&inside(x,y))under.setRGB(x,y,c);
    double mid=162.9+.0054*pow(u-213,2);
    if(u>=190&&u<=242&&abs(y-mid)<1.7){
     double k=min(1,(u-190)/14.);brow.setRGB(x,y,blend(c,0xff3a3044,k*(1.7-abs(y-mid))*.92));
    }
    double q=(u-219.5)/12.5;
    if(abs(q)<1.18){
     double top=186+1.8*q*q,btm=205.4-4.5*q*q;
     if(y>=top&&y<=btm)white.setRGB(x,y,blend(src.getRGB(203,197),src.getRGB(201,189),max(0,(194-y)/7.)));
    }
    if(y>=183&&y<=230&&u>=158&&u<=193){
     if(u>=167&&sq((u-175.)/12)+sq((y-205.)/23)<1)ear.setRGB(x,y,blend(c,0xffd78673,.37));
     double t=(y-183)/47.,v=(u-171.5+3*sin(PI*t))/(11.5*sin(PI*t)+.2);
     if(abs(v)<1){
      int rx=R?115+(int)round((v+1)*12):278-(int)round((v+1)*12);
      int rc=ref.getRGB(rx,150+(int)round(t*45));
      if((rc>>16&255)<135||(rc>>16&255)<(rc&255)+10)rc=src.getRGB(R?161:355,200);
      ear.setRGB(x,y,abs(v)>.91?0xff533544:rc);
      if(y>=192&&y<218&&abs(v)<.8&&(rc>>8&255)<185)earFold.setRGB(x,y,rc);
     }
    }
   }
   for(var l:base)if(l.id().startsWith(side)&&iris(l.id())){
    for(int y=0;y<l.im().getHeight();y++)for(int x=0;x<l.im().getWidth();x++)if(l.im().getRGB(x,y)!=0){
     int X=x+l.x(),Y=y+l.y();if(white.getRGB(X,Y)==0)white.setRGB(X,Y,blend(src.getRGB(203,197),src.getRGB(201,189),(194-Y)/7.));
    }
   }
   fill.add(crop(side+"FillSclera",white));fill.add(crop(side+"FillBrow",brow));fill.add(crop(side+"FillLidSkin",under));fill.add(crop(side+"FillTemple",temple));
   fill.add(crop(side+"FillEarFold",earFold));fill.add(crop(side+"FillEar",ear));
  }
  var scalp=image();var mouth=image();
  for(int y=68;y<274;y++)for(int x=165;x<355;x++){
   if(inside(x,y))scalp.setRGB(x,y,colors[x][y]);
   if(abs(x-260)<23&&y>245)mouth.setRGB(x,y,colors[x][y]);
  }
  fill.add(crop("FillLipSkin",mouth));fill.add(crop("FillForehead",scalp));
 }
 static List<Piece> cover=new ArrayList<>();

 static void smooth(){
  // Detach embedded fringe borders from the texture used under rotating hair.
  var skin=image();var ridge=image();var outline=image();var highlight=image();

  for(int y=68;y<=244;y++)for(int x=157;x<=361;x++){
   boolean right=x<259;int u=ax(x);
   double mid=162.8+.005*sq(u-214);
   int c=src.getRGB(x,y);
   if(inside(x,y)){
    int flesh=blend(src.getRGB(260,245),0xffffe7d8,.28);
    double shade=.19*pow(abs(x-259.)/85.,3)+.08*pow((y-152.)/90,2);
    flesh=blend(flesh,0xffe5967c,shade);
    boolean upper=y<=181,side=u<191&&y>=195,between=u>241&&y<212;
    if(upper||side||between||y>206&&u<211&&y<237){
     double dist=y>=207?min(1,(y-207)/5.):1;
     if(y>=207&&u>210&&!between)dist=0;
     if(upper||between||side||dist>0){
      boolean line=abs(y-mid)<1.7&&u>=189&&u<=242;
      if(y<=177||u>241||u<194||y>206||((c>>16&255)<127||visible.getRGB(x,y)==0)&&y<=181){
       if(!(y>=182&&y<=194&&u<=194)){
        int orig=visible.getRGB(x,y);
        if(upper||orig==0||((orig>>16&255)<242)||y>206&&u<205){
         skin.setRGB(x,y,flesh);
        }
       }
      }
      if(line){
       double a=min(1,max(0,(1.68-abs(y-mid))*.88))*min(1,(u-189)/20.);
       int col=blend(flesh,0xff342945,a);
       ridge.setRGB(x,y,col);
      }
     }
    }
    if(y>=177&&y<212&&u>=183&&u<=248){
     if(y<=181||u>=238||y>=207&&u<205||y>191&&u<194)skin.setRGB(x,y,flesh);
    }
    if(y>=227&&y<=242&&u<205&&y<238+(204-u)*.16)skin.setRGB(x,y,flesh);
    if(y>=176&&y<=181&&u>=197&&u<=237){
     double fold=179+.007*sq(u-214);
     if(abs(y-fold)<1.25)highlight.setRGB(x,y,blend(flesh,0xffb07664,.62*(1-abs(y-fold)/1.25)));
    }
   }
   if(y>=182&&y<=231&&u>=158&&u<=185){
    double t=(y-182)/49.,w=11.6*sqrt(max(0,1-sq(2*t-1)));
    double dx=u-(171-2.5*sin(PI*t)+4*t);
    if(abs(dx)<w&&u<182){
     int tone=src.getRGB(right?161:355,200);
     if(abs(dx)>w-1.2&&dx<0)tone=0xff5a4048;
     if(abs(dx)<=w-1.2||dx>=0){
      double d=sqrt(sq((dx+.4)/max(1,w))+sq((y-205.)/18));
      tone=blend(0xffffddcb,0xffb76e63,.65*exp(-sq((d-.8)/.13))+.50*exp(-sq((dx-3)/5)-sq((y-207.)/10)));
      if(y>192&&y<218&&u>=168&&u<=176) tone=blend(tone,0xff9f524c,.48*exp(-sq((dx-2-3*sin((y-202)*.22))/1.4)));
     }
     if(u<181)
      outline.setRGB(x,y,tone);
    }
   }
  }
  for(int y=216;y<=257;y++){
   double edge=180+0.37*(y-216)+.0055*sq(y-216);
   for(int u=(int)floor(edge);u<211;u++){
    int tone=blend(src.getRGB(260,245),0xffdf876f,.16*max(0,(211-u)/27.));
    if(y>=236)tone=blend(tone,0xff462b34,.86*exp(-sq((u-edge)/1.15))*min(1,(y-236)/7.));
    for(int x:new int[]{u,518-u}){
     if(y<=242||visible.getRGB(x,y)==0&&u<edge+5)skin.setRGB(x,y,tone);
    }
   }
  }
  for(var entry:List.of(Map.entry("BrowJoin",ridge),Map.entry("LidJoin",highlight),Map.entry("EarJoin",outline),Map.entry("FringeClean",skin))){
   for(int i=0;i<2;i++){
    var piece=image();var g=piece.createGraphics();g.setClip(i*260,0,260,H);g.drawImage(entry.getValue(),0,0,null);g.dispose();
    cover.add(crop((i==0?"R_":"L_")+entry.getKey(),piece));
   }
  }
  for(boolean R:new boolean[]{true,false}){
   var edge=image();var white=image();
   for(var l:base)if(!iris(l.id())&&eye(l.id())&&l.id().startsWith(R?"R_":"L_")){
    for(int j=0;j<l.im().getHeight();j++)for(int i=0;i<l.im().getWidth();i++){
     int x=l.x()+i,y=l.y()+j,c=l.im().getRGB(i,j);
     double u=R?x:518-x;
     if(c!=0&&u>=205&&u<=211&&y>=187&&y<=198&&((c>>16&255)<135)){
      edge.setRGB(x,y,c);l.im().setRGB(i,j,0);
      white.setRGB(x,y,blend(src.getRGB(203,197),src.getRGB(201,189),(194-y)/7.));
     }
    }
   }
   var name=R?"R_":"L_";
   base.add(crop(name+"IrisEdge",edge));fill.add(0,crop(name+"FillEdge",white));
  }
  base.replaceAll(p->{int n=0;for(int y=0;y<p.im().getHeight();y++)for(int x=0;x<p.im().getWidth();x++)if(p.im().getRGB(x,y)!=0)n++;
   return new Piece(p.id(),p.x(),p.y(),p.im(),n);});
 }
 static void register(String id,List<Piece> list,int side,double sx,double sy,double tx,double ty,double scale,double vy){
  String label=side==0?"mouth":side==1?"R":"L";
  reg.println(id+","+label+","+sx+","+sy+","+tx+","+ty+","+scale+","+vy);
  Map<String,BufferedImage> dest=new LinkedHashMap<>();
  Map<Long,Piece> pixels=new HashMap<>();
  for(var p:list){
   if(side!=0&&!p.id().startsWith(label+"_"))continue;
   dest.put(p.id(),image());
   for(int y=0;y<p.im().getHeight();y++)for(int x=0;x<p.im().getWidth();x++)if(alpha(p.im().getRGB(x,y))>0)
    pixels.put((long)(p.y()+y)*2000+x+p.x(),p);
  }
  for(int y=(int)ty-26;y<ty+27;y++)for(int x=(int)tx-42;x<tx+43;x++){
   double X=sx+(x-tx)/scale,Y=sy+(y-ty)/vy;
   int R=0,G=0,B=0,A=0;var votes=new LinkedHashMap<Piece,Integer>();
   for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++){
    int xx=(int)round(X+i/(scale*5)),yy=(int)round(Y+j/(vy*5));
    var p=pixels.get((long)yy*2000+xx);if(p==null)continue;
    int c=p.im().getRGB(xx-p.x(),yy-p.y()),a=alpha(c);A+=a;
    R+=a*(c>>16&255);G+=a*(c>>8&255);B+=a*(c&255);
    votes.merge(p,1,Integer::sum);
   }
   if(A==0)continue;
   var win=Collections.max(votes.entrySet(),Map.Entry.comparingByValue()).getKey();
   int c=((A+12)/25<<24)|((R+A/2)/A<<16)|((G+A/2)/A<<8)|(B+A/2)/A;
   if(id.equals("explain-023")){
    double amount=min(1,min((15-abs(x-260))/4.,min(y-255,266-y)/3.));
    double ink=min(1,max(0,(200-(c>>8&255))/40.));
    c=blend(src.getRGB(260,245),c,max(ink,amount*.28));
   }
   dest.get(win.id()).setRGB(x,y,c);
  }
  for(var e:dest.entrySet())alt.add(crop("Alt"+id.substring(id.length()-3)+"_"+e.getKey(),e.getValue()));
 }
 static void align(){
  for(var e:groups.entrySet()){
   String id=e.getKey();var p=e.getValue();
   switch(id){
    case "mouth-009" -> {register(id,p,1,510.5,491,220,194,.60,.62);register(id,p,2,661,491,300,194,.60,.62);}
    case "mouth-013" -> {register(id,p,1,505,521,218,199,.61,.62);register(id,p,2,659,521,302,199,.61,.62);}
    case "mouth-020" -> {register(id,p,1,509,491,220,194,.58,.58);register(id,p,2,658.5,491,300,194,.58,.58);}
    case "explain-023" -> register(id,p,0,449,298,260,258,1,1);
    default -> register(id,p,0,260,258,260,258,1,1);
   }
  }
 }
 static BufferedImage merge(List<Piece> layers){
  var a=image();var g=a.createGraphics();
  for(int i=layers.size()-1;i>=0;i--){var p=layers.get(i);g.drawImage(p.im(),p.x(),p.y(),null);}
  g.dispose();return a;
 }
 static List<Piece> state(String k){
  List<Piece> ls=new ArrayList<>();
  boolean eyes=k.matches("009|013|020"),mouth=k.matches("023|028|045|048");
  for(var p:alt)if(p.id().startsWith("Alt"+k+"_"))ls.add(p);
  if(eyes)ls.add(alt.get(alt.size()-1));
  if(!k.equals("proof"))for(var p:cover)if(!eyes||!p.id().endsWith("LidJoin"))ls.add(p);
  for(var p:base){
   String id=p.id();if(eyes&&eye(id)||mouth&&lip(id)||k.equals("white")&&iris(id))continue;ls.add(p);
  }
  for(var p:fill)if(!eyes||!(p.id().contains("Sclera")||p.id().contains("FillEdge")))ls.add(p);
  return ls;
 }
 static void rows(List<Piece> ls,String group)throws Exception{
  for(var p:ls){
   String file="parts/"+p.id()+".png";ImageIO.write(p.im(),"png",new File(file));
   table.println(group+","+p.id()+","+p.x()+","+p.y()+","+p.im().getWidth()+","+p.im().getHeight()+","+p.count()+","+file);
  }
 }
 static void verifyArt(BufferedImage a)throws Exception{
  var re=image();var mask=image();int full=0,raw=0,n=0,extra=0;
  for(int y=0;y<H;y++)for(int x=0;x<W;x++){
   int c=a.getRGB(x,y),ref=src.getRGB(x,y);boolean oldPixel=visible.getRGB(x,y)!=0;
   if(oldPixel){n++;if(c!=ref)raw++;}else if(c!=0){extra++;mask.setRGB(x,y,c);}
   int v=oldPixel?c:ctx.getRGB(x,y);re.setRGB(x,y,v);if(v!=ref)full++;
  }
  System.out.println("source="+n+" new="+extra+" pixelDiff="+raw+" frameDiff="+full);
  require(raw==0&&full==0&&n==16716);save(re,"restored");save(mask,"hidden");
 }
 public static void main(String[] args)throws Exception{
  Path dev=Path.of(args[0]);old=dev.resolve("trio-face-parts-v1");art=dev.resolve("trio-key-art-v6/full");
  src=readArt("mouth-053-front");visible=ImageIO.read(old.resolve("mouth-053.png").toFile());ctx=ImageIO.read(old.resolve("context.png").toFile());
  Files.createDirectories(Path.of("parts"));Files.createDirectories(Path.of("states"));
  load();supplements();smooth();
  reg=new PrintWriter("registration.csv");reg.println("pose,side,sourceX,sourceY,baseX,baseY,scaleX,scaleY");align();reg.close();
  var lid=image();
  for(int y=174;y<213;y++)for(int x=180;x<339;x++){
   int u=ax(x);
   if(u>=182&&u<=254)lid.setRGB(x,y,blend(src.getRGB(260,245),0xfff9c3ad,.13*sq((259-u)/80.)));
  }
  alt.add(crop("AltEyeSkin",lid));
  table=new PrintWriter("layers.csv");table.println("group,id,x,y,w,h,pixels,file");rows(base,"Original");rows(cover,"Clean");rows(fill,"Support");rows(alt,"Variant");table.close();
  var all=new ArrayList<>(alt);all.addAll(cover);all.addAll(base);all.addAll(fill);
  var face=merge(state("053"));write("NagiFace-v2.psd",W,H,all,face);
  read("NagiFace-v2.psd",W,H,all);
  var proof=state("proof");write("Proof.psd",W,H,proof,merge(proof));verifyArt(read("Proof.psd",W,H,proof));
  System.out.println(base.size()+" "+fill.size()+" "+alt.size());
  var vis=new PrintWriter("visibility.csv");vis.println("state,id");
  checks=new PrintWriter("checks.csv");checks.println("state,changedVisiblePixels,missingVisiblePixels,newPixels");
  for(String k:"proof 053 009 013 020 023 028 045 048 white".split(" ")){
   var ls=state(k);var im=merge(ls);save(im,"states/"+k);
   for(var p:ls)vis.println(k+","+p.id());
   int miss=0,change=0,extra=0;
   for(int y=0;y<H;y++)for(int x=0;x<W;x++){
    int v=im.getRGB(x,y);
    if(visible.getRGB(x,y)!=0){if(alpha(v)!=255)miss++;if(v!=src.getRGB(x,y))change++;}
    else if(alpha(v)>0)extra++;
   }
   checks.println(k+","+change+","+miss+","+extra);
  }
  vis.close();checks.close();
 }
}
