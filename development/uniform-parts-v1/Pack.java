import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

class Pack extends Cut {
 static int[] shifts={16,8,0,24};
 static void channels(DataOutputStream w,BufferedImage im,boolean layer)throws Exception{
  int width=im.getWidth(),height=im.getHeight();
  for(int sh:shifts){
   if(layer)w.writeShort(0);
   for(int y=0;y<height;y++)for(int x=0;x<width;x++){
    int c=im.getRGB(x,y),v=c>>sh&255;
    if(!layer&&sh!=24)v=255-((255-v)*(c>>>24)+127)/255;
    w.writeByte(v);
   }
  }
 }
 static String psd="NagiUniformParts-v1.psd";
 static void save(BufferedImage merged)throws Exception{
  var buf=new ByteArrayOutputStream();var content=new ByteArrayOutputStream();
  var rec=new DataOutputStream(buf);var data=new DataOutputStream(content);
  rec.writeShort(-stack.size());
  for(String row:Files.readAllLines(Path.of("layers.csv")).subList(1,stack.size()+1)){
   String[] v=row.split(",");String id=v[1];int x=Integer.parseInt(v[2]),y=Integer.parseInt(v[3]);
   var im=read("parts/"+id);int w=im.getWidth(),h=im.getHeight();
   rec.writeInt(y);rec.writeInt(x);rec.writeInt(y+h);rec.writeInt(x+w);rec.writeShort(4);
   for(int i:new int[]{0,1,2,-1}){rec.writeShort(i);rec.writeInt(2+w*h);}
   rec.writeBytes("8BIMnorm");rec.writeInt(0xff000800);
   int len=(id.length()+4)/4*4;
   rec.writeInt(8+len);rec.writeLong(0);rec.writeByte(id.length());rec.writeBytes(id);
   rec.write(new byte[len-id.length()-1]);channels(data,im,true);
  }
  content.writeTo(buf);if(buf.size()%2==1)rec.writeByte(0);
  try(var f=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(psd)))){
   f.writeBytes("8BPS");f.writeShort(1);f.write(new byte[6]);f.writeShort(4);
   f.writeInt(H);f.writeInt(W);f.writeShort(8);f.writeShort(3);f.writeLong(0);
   f.writeInt(8+buf.size());f.writeInt(buf.size());buf.writeTo(f);f.writeInt(0);
   f.writeShort(0);channels(f,merged,false);
  }
 }
 record Layer(String name,int x,int y,int w,int h){}
 static void verify()throws Exception{
  var f=new DataInputStream(new BufferedInputStream(new FileInputStream(psd)));
  if(f.readInt()!=0x38425053||f.readShort()!=1)throw new IOException();
  f.skipNBytes(6);
  if(f.readShort()!=4||f.readInt()!=H||f.readInt()!=W)throw new IOException();
  f.skipNBytes(12);int total=f.readInt(),size=f.readInt();
  if(total!=size+8||f.readShort()!=-stack.size())throw new IOException();
  var list=new ArrayList<Layer>();
  for(String key:stack.keySet()){
   int y=f.readInt(),x=f.readInt(),h=f.readInt()-y,w=f.readInt()-x;
   if(f.readShort()!=4)throw new IOException();
   for(int i:new int[]{0,1,2,-1})if(f.readShort()!=i||f.readInt()!=w*h+2)throw new IOException();
   if(f.readLong()!=0x3842494d6e6f726dL||f.readInt()!=0xff000800)throw new IOException();
   int extra=f.readInt();f.skipNBytes(8);
   String name=new String(f.readNBytes(f.readUnsignedByte()),"ASCII");f.skipNBytes(extra-9-name.length());
   if(!key.equals(name))throw new IOException(name);list.add(new Layer(name,x,y,w,h));
  }
  var flat=new HashMap<String,BufferedImage>();
  for(var l:list){
   int[] patch=new int[l.w*l.h];
   for(int shift:shifts){
    if(f.readShort()!=0)throw new IOException();
    for(int j=0;j<patch.length;j++)patch[j]|=f.readUnsignedByte()<<shift;
   }
   var dest=flat.computeIfAbsent(l.name.split("_")[0],key->empty());
   for(int j=0;j<patch.length;j++){
    int x=j%l.w+l.x,y=j/l.w+l.y,c=patch[j];
    if(c!=stack.get(l.name).getRGB(x,y))throw new IOException(l.name);
    if(c>>>24!=0){
     if((c>>>24)<255&&dest.getRGB(x,y)!=0){
      var single=new BufferedImage(1,1,2);single.setRGB(0,0,c);
      var painter=dest.createGraphics();painter.drawImage(single,x,y,null);painter.dispose();continue;
     }
     dest.setRGB(x,y,c);
    }
   }
  }
  f.close();
  for(String name:K){
   check("psd_"+name,originals.get(name),flat.get(name));
   check("psd_front_"+name,read(src+"/art/front/"+name),over(load(name.equals("shirt")?"under-shirt":"projection"),flat.get(name)));
  }
  var ref=combine(originals);var out=combine(flat);
  check("uniform",ref,out);ImageIO.write(out,"png",new File("uniform.png"));
  var waist=over(load("under-shirt"),over(flat.get("shirt"),flat.get("skirt")));
  var raw=load("waist");
  int diff=0,max=0,hidden=0;
  slicing=false;var direct=empty();setup(direct);shirt();skirt();g.dispose();
  check("direct_waist",raw,over(load("under-shirt"),direct));
  int left=W,right=0,top=H,bottom=0,aa=0;
  for(int y=0;y<H;y++)for(int x=0;x<W;x++){
   int a=waist.getRGB(x,y),b=raw.getRGB(x,y);
   if(a!=b){left=Math.min(left,x);right=Math.max(right,x);top=Math.min(top,y);bottom=Math.max(bottom,y);
    int alpha=flat.get("skirt").getRGB(x,y)>>>24;if(alpha>0&&alpha<255)aa++;diff++;for(int j=0;j<32;j+=8)max=Math.max(max,Math.abs((a>>j&255)-(b>>j&255)));}
   if(y>=606&&x>=389&&x<=602&&(flat.get("shirt").getRGB(x,y)>>>24)>0&&(flat.get("skirt").getRGB(x,y)>>>24)==255)hidden++;
  }
  System.out.printf("bounds %d %d %d %d translucent %d%n",left,right,top,bottom,aa);
  write(waist,"checks/waist");
  report.println("waist_reference,"+diff+","+max);
  System.out.printf("waist diff %d max %d hidden %d%n",diff,max,hidden);
  var proof=new BufferedImage(1320,890,1);var g=proof.createGraphics();
  g.setColor(new Color(0xf0f4f8));g.fillRect(0,0,1320,890);
  g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  g.setColor(new Color(0x162c43));g.setFont(new Font("Yu Gothic",1,26));g.drawString("瀬尾凪　制服パーツ v1     /     正面原画とPSDの比較",32,44);
  g.setFont(new Font("Yu Gothic",1,18));
  String[] labels={"原画 v45　衣装4種の合成","PSD　64層の再合成","シャツの隠れ裾","スカート重ね合わせ"};
  for(int i=0;i<2;i++){
   int x=24+393*i;g.drawString(labels[i],x+10,88);g.setColor(Color.WHITE);g.fillRoundRect(x,104,380,758,18,18);
   g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
   g.drawImage(i==0?ref:out,x+60,113,x+320,851,279,314,713,1546,null);g.setColor(new Color(0x162c43));
  }
  for(int i=0;i<2;i++){
   int y=88+i*331;g.drawString(labels[2+i],832,y);g.setColor(Color.WHITE);g.fillRoundRect(827,y+16,468,275,18,18);
   g.drawImage(i==0?flat.get("shirt"):out,835,y+23,1285,y+283,321,564,671,766,null);
   g.setColor(new Color(0x162c43));
  }
  g.setColor(new Color(0x006958));g.drawString("4種類の正面原画との差　各0画素",837,775);
  g.setColor(new Color(0x162c43));g.drawString("原寸 992 × 1586 px　／　裾の基準長 140",837,817);
  g.dispose();ImageIO.write(proof,"png",new File("comparison.png"));
 }
 static BufferedImage combine(Map<String,BufferedImage> m){return over(m.get("socks"),m.get("shoes"),m.get("shirt"),m.get("skirt"));}
 public static void main(String[] args)throws Exception{
  Cut.main(args);report=new PrintWriter(new FileOutputStream("checks.csv",true));save(combine(originals));verify();report.close();
 }
}
