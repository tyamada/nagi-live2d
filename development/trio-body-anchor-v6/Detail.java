import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Detail{
 static Graphics2D start(BufferedImage img){
  var g=img.createGraphics();g.setColor(new Color(235,240,247));g.fillRect(0,0,img.getWidth(),img.getHeight());g.setColor(new Color(30,43,65));g.setFont(new Font("SansSerif",1,17));return g;
 }
 public static void main(String[] args)throws Exception{
  var out=new BufferedImage(1260,1230,1);var g=start(out);
  for(int i=0;i<10;i++){
   int f=new int[]{0,16,24,40,56,58,59,60,61,64}[i],x=630*(i%2),y=246*(i/2);
   String id=String.format("bow-%03d",f);
   var a=ImageIO.read(new File(id+"a.png"));var b=ImageIO.read(new File(id+"b.png"));
   g.drawString(id+"    /    v5",x+16,y+23);g.drawString("v6",x+320,y+23);
   g.drawImage(a,x+12,y+33,300,150,null);g.drawImage(b,x+318,y+33,300,150,null);
   g.drawString("Changed pixels",x+15,y+213);
   for(int j=0;j<48;j++)for(int k=0;k<96;k++)if(a.getRGB(k,j)!=b.getRGB(k,j))g.fillRect(x+318+k*3,y+184+j,3,1);
  }
  ImageIO.write(out,"png",new File("detail.png"));
  if(!new File("jaw.bin").isFile())return;
  out=new BufferedImage(1350,1020,1);g=start(out);
  try(var data=new DataInputStream(new BufferedInputStream(new FileInputStream("jaw.bin")));var log=new PrintWriter("jaw.csv")){
   log.println("frame,bodyGapPx,largestVerticalGap,exposedRearPx,doubleLineColumns,visibleDoubleColumns");
   int row=0;
   for(int f=0;f<=96;f++){
    int[][] owners=new int[104][220];var a=new BufferedImage(220,104,2);var b=new BufferedImage(220,104,2);var mark=new BufferedImage(220,104,2);
    for(int j=0;j<104;j++)for(int k=0;k<220;k++){
     owners[j][k]=data.readUnsignedByte();a.setRGB(k,j,data.readInt());b.setRGB(k,j,data.readInt());mark.setRGB(k,j,a.getRGB(k,j));
    }
    int gaps=0,maxGap=0,rear=0,doubles=0,seen=0;
    for(int k=92;k<=128;k++){
     int last=-1,dark=-1,light=-1;
     boolean dbl=false,vis=false;
     for(int j=30;j<=94;j++){
      int c=a.getRGB(k,j);
      if(c<0){
       if(last>=0&&last<j-1&&owners[last][k]==162&&(owners[j][k]==138||owners[j][k]==139)){
        gaps+=j-last-1;maxGap=max(maxGap,j-last-1);
        for(int h=last+1;h<j;h++){mark.setRGB(k,h,0xffff0060);if(b.getRGB(k,h)<0)rear++;}
       }
       last=j;
       if((c>>16&255)<105){
        if(dark>=0&&owners[dark][k]==162&&(owners[j][k]==138||owners[j][k]==139)&&light>dark&&j-dark>=3&&j-dark<=23){
         dbl=true;if(b.getRGB(k,j)==c&&b.getRGB(k,dark)==a.getRGB(k,dark))vis=true;
         mark.setRGB(k,j,0xff00bbca);
        }
        dark=j;
       }else if((c>>16&255)>150)light=j;
      }
     }
     if(dbl)doubles++;if(vis)seen++;
    }
    log.println(f+","+gaps+","+maxGap+","+rear+","+doubles+","+seen);
    if(java.util.Set.of(0,12,24,35,62,72).contains(f)){
     int y=170*row++;g.drawString("F"+f+"    /    Body",14,y+20);g.drawString("Gap (pink)   /   second edge (cyan)",465,y+20);g.drawString("Composite",920,y+20);
     for(int i=0;i<3;i++)g.drawImage(new BufferedImage[]{a,mark,b}[i],450*i+15,y+25,450*i+435,y+165,5,20,215,90,null);
    }
   }
  }
  ImageIO.write(out,"png",new File("jaw.png"));
 }
}
