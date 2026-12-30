import java.awt.image.*;
import java.awt.*;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import javax.imageio.ImageIO;

class Cut extends Uniform {
 static int W=992,H=1586;
 static String src;
 static Set<String> valid;
 static PrintWriter report,parts;
 static LinkedHashMap<String,BufferedImage> stack=new LinkedHashMap<>();
 static Map<String,BufferedImage> originals=new HashMap<>();
 static BufferedImage load(String file)throws Exception{return read(src+"/"+file+"/front");}
 static BufferedImage over(BufferedImage... list){
  var out=empty();var ctx=gg(out);for(var im:list)ctx.drawImage(im,0,0,null);ctx.dispose();return out;
 }
 static int[] pixels(BufferedImage im){return ((DataBufferInt)im.getRaster().getDataBuffer()).getData();}
 static void check(String id,BufferedImage ref,BufferedImage out)throws Exception{
  int count=0,max=0;
  for(int y=0;y<H;y++)for(int x=0;x<W;x++){
   int a=ref.getRGB(x,y),b=out.getRGB(x,y);
   if(a!=b){count++;for(int j=0;j<32;j+=8)max=Math.max(max,Math.abs((a>>j&255)-(b>>j&255)));}
  }
  report.println(id+","+count+","+max);report.flush();System.out.println(id+" "+count+" "+max);
  if(count!=0)throw new IOException(id);
 }
 static String region(String k,int x,int y){
  String s=k.substring(0,1);
  if(k.endsWith("Sleeve"))return s+(y<486?"Shoulder":y<589?"UpperArm":y<628?"Elbow":y<738?"Forearm":"Wrist");
  if(k.equals("Bodice"))return (x<496?"R":"L")+(y<414?"Yoke":y<544?"Chest":y<606?"Waist":"HiddenHem");
  if(k.equals("Placket")&&y>=606)return "HiddenPlacket";
  if(k.endsWith("Stocking")||k.endsWith("Welt")&&y>1188)return s+(y<1274?"Calf":"Hose");
  return k;
 }
 static String guide(String k){
  if(k.startsWith("Pleat")){
   int i=(12+Integer.parseInt(k.substring(5)))%16;
   return String.format("pleat%02dHip pleat%02dHem pleat%02dHem",i,i,(i+1)%16);
  }
  if(k.startsWith("Button"))return Integer.parseInt(k.substring(6))>=183?"shirtHem":Integer.parseInt(k.substring(6))>=151?"tuck":"placket";
  if(k.endsWith("Placket"))return k.startsWith("Hidden")?"shirtHem":"placket tuck";
  if(k.equals("Knot"))return "knot";
  if(k.equals("Band"))return "pleat00Band pleat14Band pleat02Band";
  String s=k.substring(0,1),p=s.equals("R")?"ClothR":"L";
  return switch(k.substring(1)){
   case "Shoulder" -> s+"sleeve";
   case "UpperArm" -> s+"sleeve "+p+"bend";
   case "Elbow" -> p+"bend";
   case "Forearm" -> p+"forearm";
   case "Wrist" -> p+"cuff";
   case "Cuff","Snap" -> p+"edge";
   case "Yoke" -> s+"yoke";
   case "Chest" -> "chest "+s+"yoke";
   case "Waist" -> s.equals("R")?"seam7 seam6":"seam1 seam2";
   case "HiddenHem" -> s.equals("R")?"hidden7 hidden6 hidden0":"hidden1 hidden2 hidden0";
   case "Collar" -> s+"lapel";
   case "Tail" -> s+"tail "+s+"fold";
   case "Loop" -> s+"loop";
   case "Welt" -> s+"welt";
   case "Calf" -> s+"calf";
   case "Hose" -> s+"hose";
   case "Foot" -> s+"sockBall";
   case "SockToe" -> s+"sockToe";
   case "Upper" -> s+"instep "+s+"heel";
   case "Vamp" -> s+"vamp "+s+"shoeToe";
   case "Sole" -> s+"sole "+s+"heelBase";
   case "Strap" -> s+"strap";
   default -> throw new IllegalArgumentException(k);
  };
 }
 static BufferedImage drawGroup(int k,boolean masks){
  sheets.clear();slicing=masks;var im=empty();setup(im);
  if(k==0)shirt();else if(k==1)skirt();else{foot(0,k==3);foot(1,k==3);}
  g.dispose();return im;
 }
 static void group(int k)throws Exception{
  String id=K[k];var ref=read(src+"/art/front/"+id);
  var base=load(k==0?"under-shirt":"projection");
  var plate=k==0?load("shirt-layer"):drawGroup(k,false);
  originals.put(id,plate);
  check("source_"+id,ref,over(base,plate));
  drawGroup(k,true);
  var labels=sheets.keySet().toArray(String[]::new);
  var masks=sheets.values().stream().map(Cut::pixels).toArray(int[][]::new);
  var layers=new LinkedHashMap<String,BufferedImage>();
  for(int j=0;j<labels.length;j++)for(int y=0;y<H;y++){
   for(int x=0;x<W;x++){
    int index=y*W+x,ink=masks[j][index];
    if((ink>>>24)==0)continue;
    int c=plate.getRGB(x,y),a=c>>>24;
    if(a==0)continue;
    int top=j;for(int h=j+1;h<labels.length;h++)if((masks[h][index]>>>24)>0)top=h;
    if(top!=j&&a<255)continue;
    String name=region(labels[j],x,y);
    var layer=layers.computeIfAbsent(name,t->empty());
    int value=j==top?(a==255?ref.getRGB(x,y):c):ink;
    layer.setRGB(x,y,value);
    // Continue each cut into the opaque interior of the following panel.
    if(y>9&&a==255&&(labels[j].endsWith("Sleeve")||labels[j].equals("Bodice")||labels[j].equals("Placket")||labels[j].endsWith("Stocking"))){
     String before=region(labels[j],x,y-9);
     if(!before.equals(name)&&layers.containsKey(before)&&(masks[j][index-9*W]>>>24)==255)
      layers.get(before).setRGB(x,y,ink);
    }
   }
  }
  var flat=empty();
  for(var e:layers.entrySet()){
   String label=e.getKey(),name=id+"_"+label;
   var im=e.getValue();int l=W,t=H,r=0,b=0,n=0;
   for(int y=0;y<H;y++)for(int x=0;x<W;x++)if(im.getRGB(x,y)>>>24!=0){
    n++;l=Math.min(l,x);t=Math.min(t,y);r=Math.max(r,x+1);b=Math.max(b,y+1);
    flat.setRGB(x,y,im.getRGB(x,y));
   }
   var crop=im.getSubimage(l,t,r-l,b-t);write(crop,"parts/"+name);
   String guide=guide(label);
   for(String item:guide.split(" "))if(!valid.contains(item))throw new IOException(item);
   parts.println(stack.size()+","+name+","+l+","+t+","+(r-l)+","+(b-t)+","+n+",GridU_"+guide.replace(" "," GridU_"));
   stack.put(name,im);
  }
  check("plate_"+id,plate,flat);check("split_"+id,ref,over(base,flat));
  write(over(base,flat),"checks/"+id);
 }
 public static void main(String[] args)throws Exception{
  src=args[0];valid=Set.of(Files.readString(Path.of("grid.txt")).split(" "));project();
  report=new PrintWriter("checks.csv");report.println("test,differentPixels,maxChannelDifference");
  parts=new PrintWriter("layers.csv");parts.println("bottomIndex,name,left,top,width,height,pixels,rigGuides");
  for(int k:new int[]{2,3,0,1})group(k);
  parts.close();report.close();System.out.println(stack.size());
 }
}
