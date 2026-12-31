import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Assemble extends Check{
 static int[] ids={2873};
 static boolean color(int c){
 int r=c>>16&255,g=c>>8&255,b=c&255;
 return b-g>35&&r>105&&b-r<90||b-r>70&&g>145&&b-g<40||r-g>40&&b-g>22;}
 static boolean legacy(int c){
 int r=c>>16&255,g=c>>8&255,b=c&255;
 return r-b>76&&g-b>37&&g>120||r-g>45&&b-g>6||b-r>44&&g-r>27&&g>115&&b-g<26||b-g>53&&b-r>13&&r>90;}
 static int blend(int a,int b,double w){
 int c=0xff000000;
 for(int k=0;k<=16;k+=8)c|=(int)round((a>>k&255)*(1-w)+(b>>k&255)*w)<<k;
 return c;}
 public static void main(String[] args)throws Exception{
 String d=args[0];load(d);System.setProperty("original","true");
 var p=ImageIO.read(new File("plate.png"));var a=tile(d,2873);var b=tile(d,2913);var base=tile(d,-575);
 int changed=0;
 var mask=ImageIO.read(Path.of(d,"uniform-imagegen-v5/tiles/2913.png").toFile()).getSubimage(0,16,W,H);
 try(var f=new PrintWriter("regions.csv")){
 f.println("region,count,oldSum,newSum,changed");
 for(int part=0;part<2;part++){
 int n=0,s=0,t=0,h=0;
 for(int y=part==0?-7:5;y<(part==0?5:22);y++)for(int x=-10;x<=10;x++){
 int l=a.getRGB(135+x,64+y),r=b.getRGB(134+x,66+y),v=l;
 boolean pair=Pair.fabric(l,3)&&Pair.fabric(mask.getRGB(134+x,66+y),3);
 int col=p.getRGB((int)((187.5+8*x)*p.getWidth()/1080.),(int)((382.5+8*y)*p.getHeight()/600.));
 int R=col>>16&255,G=col>>8&255,B=col&255;
 if(l!=base.getRGB(135+x,64+y)&&ink(l)&&ink(r)&&x>=-8&&x<=6&&y>=-4&&y<=16&&
 (B-G>16||B-R>60||R-G>38)&&Pair.diff(l,r)<150){
 v=blend(l,r,.78);
 if(color(l)!=color(v)||legacy(l)!=legacy(v)||Pair.fabric(v,3)!=Pair.fabric(l,3)||!ink(v))v=l;
 a.setRGB(135+x,64+y,v);}
 if(l!=v){changed++;h++;}
 if(pair){n++;s+=Pair.diff(l,r);t+=Pair.diff(v,r);}
 }
 f.println((part==0?"loops":"tails")+","+n+","+s+","+t+","+h);}}
 if(changed==0)throw new Exception();
 Files.createDirectories(Path.of("tiles"));var frame=blank(W,H+32);var g=frame.createGraphics();g.drawImage(a,0,16,null);g.dispose();ImageIO.write(frame,"png",new File("tiles/2873.png"));System.out.println("2873,bow");}}
