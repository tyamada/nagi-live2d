import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class JoinTest{
 public static void main(String[] args)throws Exception{
  boolean test=args.length>0;
  var out=new BufferedImage(1260,1200,1);var g=Detail.start(out);
  var sheet=new BufferedImage(1184,500,2);
  try(var old=new DataInputStream(new BufferedInputStream(new FileInputStream("../Trio10/jaw.bin")));
      var now=test?null:new DataInputStream(new BufferedInputStream(new FileInputStream("jaw.bin")));
      var log=new PrintWriter("joint.csv")){
   log.println("frame,holesV10,holesV11,fillInkV10,fillInkV11,neckInkChanged,faceChanges,bodyChanges,compositeChanges");
   int row=0;
   var probes=java.nio.file.Files.readAllLines(java.nio.file.Path.of("../Trio10/probe.csv"));
   for(int f=0;f<=96;f++){
    var cols=probes.get(352+f).split(",");
    int mid=592+(int)Math.round(Double.parseDouble(cols[23]));
    var a=new BufferedImage(220,104,2);var b=new BufferedImage(220,104,2);var c=new BufferedImage(220,104,2);var d=new BufferedImage(220,104,2);
    int[] m=new int[22880],n=new int[22880],count=new int[8];
    for(int j=0;j<104;j++)for(int k=0;k<220;k++){
     int i=(j+255)*1184+mid-110+k;
     Render.owner[i]=n[j*220+k]=old.readUnsignedByte();a.setRGB(k,j,old.readInt());b.setRGB(k,j,old.readInt());
     if(test)sheet.setRGB(mid+k-110,j+255,a.getRGB(k,j));
     else{m[j*220+k]=now.readUnsignedByte();c.setRGB(k,j,now.readInt());d.setRGB(k,j,now.readInt());}
    }
    if(test){Neck.join(String.format("turn-%03d",f),sheet);c=sheet.getSubimage(mid-110,255,220,104);d=c;}
    for(int k=0;k<220;k++){
     int jaw=-1,neck=-1;
     for(int j=10;j<=69;j++){
      int o=n[j*220+k],v=a.getRGB(k,j);
      if(v<0&&o==162)jaw=j;
      if(v<0&&(o==138||o==139))neck=j;
      if(v!=c.getRGB(k,j)){
       count[6]++;if(o==162&&v<0)count[5]++;
       if((o==138||o==139)&&v<0)count[4]++;
      }
      if(b.getRGB(k,j)!=d.getRGB(k,j))count[7]++;
     }
     for(int r=0;r<=1;r++){
      int[] owner=r==0?n:m;var img=r==0?a:c;
      jaw=neck=-1;
      for(int j=10;j<=69;j++){
       int o=owner[j*220+k],v=img.getRGB(k,j);
       if(v<0&&o==162)jaw=j;
       if(v<0&&(o==138||o==139))neck=j;
      }
      if(jaw<0||neck<=jaw)continue;
      for(int j=jaw+1;j<neck;j++){
       int o=owner[j*220+k],v=img.getRGB(k,j);
       if(v>=0)count[r]++;
       if((o==7||o==8)&&v<0&&(v>>16&255)<115)count[2+r]++;
      }
     }
    }
    log.print(f);for(int h:count)log.print(","+h);log.println();
    if(java.util.Set.of(0,12,24,35,48,62,66,72).contains(f)){
     int y=150*row++;g.drawString("F"+f+"   /   v10",10,y+18);g.drawString("v11   /   body",430,y+18);g.drawString("v11",850,y+18);
     for(int i=0;i<3;i++)g.drawImage(new BufferedImage[]{b,c,d}[i],420*i+10,y+25,420*i+410,y+145,10,20,210,80,null);
    }
   }
  }
  ImageIO.write(out,"png",new File("joint.png"));
 }
}
