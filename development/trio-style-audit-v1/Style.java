import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
import java.util.*;
import java.nio.file.*;
class Style {
 static int col(BufferedImage im,int x,int y){return im.getRGB(x,y)&0xffffff;}
 static BufferedImage norm(BufferedImage im,int x,int t,int h){
  BufferedImage out=new BufferedImage(400,740,1);var g=out.createGraphics();g.setColor(Color.white);g.fillRect(0,0,400,740);
  double s=720./h;g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.translate(200-x*s,10-t*s);g.scale(s,s);g.drawImage(im,0,0,null);g.dispose();return out;
 }
 static ArrayList<int[]> runs(BufferedImage im,int y){
  var list=new ArrayList<int[]>();int start=-1;
  for(int x=0;x<400;x++){
   int c=col(im,x,y+10);
   boolean on=(y<378&&(c&255)-((c>>8)&255)>12&&((c>>8)&255)<231)||(c>>16)<206||((c>>8)&255)<207||((c>>16)-(c&255)>21);
   if(on&&start<0)start=x;
   if(!on&&start>=0){
    if(x-start>=5)list.add(new int[]{start,x-1});
    start=-1;
   }
  }return list;
 }
 static double median(ArrayList<Double> a){Collections.sort(a);return a.isEmpty()?0:a.get(a.size()/2);}
 static void sample(PrintWriter w,String id,boolean art,BufferedImage im){
  String label=id+","+(art?"art":"v3")+",";
  for(int y:new int[]{440,490,570,630,700}){
   var widths=new ArrayList<Double>();var gaps=new ArrayList<Double>();
   for(int j=y-4;j<=y+4;j++){
    var rs=runs(im,j);
    if(y==440)rs.removeIf(t->t[0]<115||t[1]>285);
    if(rs.size()!=2)continue;
    int[] l=rs.get(0),r=rs.get(1);
    if(l[0]<88||r[1]>312||l[1]-l[0]<11||r[1]-r[0]<11||r[1]-r[0]>70||l[1]-l[0]>70)continue;
    widths.add((l[1]-l[0]+r[1]-r[0]+2)/2.);
    gaps.add((double)r[0]-l[1]-1);
   }
   if(widths.size()>=5)w.println(label+y+","+median(widths)+","+median(gaps));
  }
  if(!(id.startsWith("wave")||id.startsWith("explain")))return;
  var arm=new ArrayList<Double>();int max=0;
  for(int j=320;j<=425;j++){
   if(j<=341){
    int lo=400,hi=0;
    for(int x=241;x<345;x++){
     int c=col(im,x,j+10),r=c>>16,b=c&255,z=(c>>8)&255;
     if(r>143&&r<244&&z<233&&b-z>=8&&b>r){lo=Math.min(x,lo);hi=x;}
    }
    if(hi-lo>=13&&hi-lo<47)arm.add(hi-lo+1.);
    continue;
   }
   var rs=runs(im,j);if(rs.size()<2)continue;
   var a=rs.get(rs.size()-1);int width=a[1]-a[0]+1;
   if(a[0]<245||a[1]>355||width<8||width>48)continue;

   if(j>=385&&width<34)max=Math.max(max,width);
  }
  if(arm.size()>=8)w.println(label+"sleeve,"+median(arm)+",");
  if(max>0)w.println(label+"hand,"+max+",");
 }
 public static void main(String[] args)throws Exception{
  var ids=Arrays.asList("wave-013","wave-041","explain-023");
  var out=new BufferedImage(2400,770,1);var g=out.createGraphics();
  var w=new PrintWriter("samples.csv");w.println("pose,source,zone,width,gap");
  for(String row:Files.readAllLines(Path.of("../Common3/head.csv"))){
   String[] r=row.split(",");int j=ids.indexOf(r[0]);if(!r[2].equals("body")||r[3].equals("before"))continue;
   boolean art=r[3].equals("art");int a=j*800+(art?0:400);
   BufferedImage raw=ImageIO.read((art?Path.of(args[0],"trio-key-art-v6/full/"+r[0]+"-front.png"):Path.of("../Common3/front",r[0]+".png")).toFile());
   int top=Integer.parseInt(r[4]);var im=norm(raw,Integer.parseInt(r[6]),top,Integer.parseInt(r[5])-top);
   sample(w,r[0],art,im);if(j<0)continue;
   g.setColor(new Color(0x23364a));g.fillRect(a,0,400,770);g.setColor(Color.white);g.setFont(new Font("SansSerif",1,16));g.drawString(r[0]+"    "+(art?"ART":"Common v3"),a+14,21);
   g.drawImage(im,a,30,a+399,770,0,0,399,740,null);
  }
  var face=new BufferedImage(1200,740,1);var h=face.createGraphics();
  h.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  for(int i=0;i<4;i++){
   int x=i%2*600,y=i/2*370;
   h.drawImage(out,x,y,x+600,y+370,i*400+100,40,i*400+300,163,null);
   for(int k=0;k<121;k+=10){
    h.setColor(new Color(36,120,170,65));h.drawLine(x,y+3*k,x+599,y+3*k);
    h.setColor(Color.darkGray);h.drawString(""+k,x+8,y+3*k+5);
   }
   h.drawString((i<2?"F13":"F41")+(i%2==0?"    ART":"    v3"),x+470,y+24);
  }
  h.dispose();ImageIO.write(face,"png",new File("face.png"));
  w.close();g.dispose();ImageIO.write(out,"png",new File("full.png"));
 }
}
