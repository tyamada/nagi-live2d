import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
class LayerBook {
 record Piece(String id,int x,int y,BufferedImage im,int count){}
 static int[] shifts={16,8,0,24};
 static void channels(DataOutputStream o,BufferedImage a,boolean layer)throws IOException{
  for(int s:shifts){
   if(layer)o.writeShort(0);
   for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++){
    int c=a.getRGB(x,y);o.writeByte(layer||s==24?c>>>s:255-((255-(c>>>s&255))*(c>>>24)+127)/255);
   }
  }
 }
 static int order(String id){
  String k=id.substring(id.indexOf('_')+1);
  return switch(k){
   case "Catchlight","ClosedLine","ClosedLashes","Corner","LashTail","Brow" ->0;
   case "Pupil","UpperLash","LowerLid","Teeth","UpperLip","LowerLip" ->1;
   case "IrisRim","IrisShade","IrisLight","Tongue","TongueShade" ->2;
   case "Sclera","WhiteShadow","UnderEye","Cavity" ->3;
   case "FaceSkin","Forehead","Chin","Cheek","JawSkin","Bridge" ->6;
   default ->4;
  };
 }
 static void write(String name,int w,int h,List<Piece> ls,BufferedImage merged)throws Exception{
  var records=new ByteArrayOutputStream();var pixels=new ByteArrayOutputStream();
  var a=new DataOutputStream(records);var b=new DataOutputStream(pixels);
  a.writeShort(-ls.size());
  for(var l:ls){
   int x=l.x,y=l.y,W=l.im.getWidth(),H=l.im.getHeight();
   for(int n:new int[]{y,x,y+H,x+W})a.writeInt(n);
   a.writeShort(4);
   for(int ch:new int[]{0,1,2,-1}){a.writeShort(ch);a.writeInt(2+W*H);}
   a.writeBytes("8BIMnorm");a.writeInt((0xff000800|(l.id.startsWith("Alt")?0x200:0)));
   int len=(l.id.length()+4)/4*4;
   a.writeInt(8+len);a.writeLong(0);a.writeByte(l.id.length());a.writeBytes(l.id);a.write(new byte[len-1-l.id.length()]);
   channels(b,l.im,true);
  }
  pixels.writeTo(a);if(records.size()%2!=0)a.writeByte(0);
  try(var o=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(name)))){
   o.writeBytes("8BPS");o.writeShort(1);o.write(new byte[6]);o.writeShort(4);o.writeInt(h);o.writeInt(w);
   o.writeShort(8);o.writeShort(3);o.writeLong(0);
   o.writeInt(records.size()+8);o.writeInt(records.size());records.writeTo(o);o.writeInt(0);
   o.writeShort(0);channels(o,merged,false);
  }
 }
 static void require(boolean b){if(!b)throw new IllegalStateException();}
 static BufferedImage read(String file,int w,int h,List<Piece> ls)throws Exception{
  var out=new BufferedImage(w,h,2);
  try(var input=new DataInputStream(new BufferedInputStream(new FileInputStream(file)))){
   require(input.readInt()==0x38425053&&input.readShort()==1);input.skipNBytes(6);
   require(input.readShort()==4&&input.readInt()==h&&input.readInt()==w);
   input.skipNBytes(12);require(input.readInt()==input.readInt()+8&&input.readShort()==-ls.size());
   for(var p:ls){
    int t=input.readInt(),l=input.readInt(),b=input.readInt(),r=input.readInt();
    require(l==p.x&&t==p.y&&b-t==p.im.getHeight()&&r-l==p.im.getWidth()&&input.readShort()==4);
    for(int ch:new int[]{0,1,2,-1})require(input.readShort()==ch&&input.readInt()==2+(b-t)*(r-l));
    require(input.readLong()==0x3842494d6e6f726dL&&input.readInt()==(0xff000800|(p.id.startsWith("Alt")?0x200:0)));
    int len=input.readInt();input.skipNBytes(8);int n=input.readUnsignedByte();
    require(new String(input.readNBytes(n),"ASCII").equals(p.id));input.skipNBytes(len-9-n);
   }
   for(var p:ls){
    int W=p.im.getWidth(),H=p.im.getHeight(),count=0;
    int[] data=new int[W*H];
    for(int shift:shifts){require(input.readShort()==0);for(int i=0;i<data.length;i++)data[i]|=input.readUnsignedByte()<<shift;}
    for(int i=0;i<data.length;i++){
     int x=i%W,y=i/W,c=data[i];require(c==p.im.getRGB(x,y));
     if(c==0)continue;
     require((c>>>24)>0);
     if(!p.id.startsWith("Alt")&&out.getRGB(x+p.x,y+p.y)==0)out.setRGB(x+p.x,y+p.y,c);count++;
    }
    require(count==p.count&&count>0);
   }
   require(input.readInt()==0&&input.readShort()==0);
   for(int s:shifts)for(int y=0;y<h;y++)for(int x=0;x<w;x++){
    int c=out.getRGB(x,y);require(input.readUnsignedByte()==(s==24?c>>>24:255-((255-(c>>>s&255))*(c>>>24)+127)/255));
   }
   require(input.read()==-1);
  }
  return out;
 }
}
