import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
import java.awt.*;
class Bridge extends Fix{
 public static void main(String[]args)throws Exception{
 String d=args[0];load(d);src=ImageIO.read(new File("plate.png"));
 int[] frames={34,35,36,42,43,56};
 double[][] anchors={{68,129,89,94,4.5},{60,122,89,94,6.2},{56,117,88,93,4.35},{77,72,98,99,4.35},{87,65,98,100,5.0},{82,94,96,94,5.0}};
 Files.createDirectories(Path.of("bridge"));
 var grid=blank(1120,960);var g=grid.createGraphics();
 try(var log=new PrintWriter("bridge.csv")){
 log.println("frame,bodyLeft,mainLeft,optionLeft");
 int n=0;
 for(int f:new int[]{33,34,35,36,37,38,39,40,41,42,43,44,52,53,54,55,56,57}){
 int id=526+(f-38)*40;var ref=tile(d,-(id/5+1));var a=tile(d,id);int before=Continuity.left(a);
 int k=f<37?0:f<50?4:7;
 for(int i=0;i<frames.length;i++)if(f==frames[i]){
 var p=controls[k];var q=anchors[i];p[0]=q[0];p[1]=q[1];p[4]=q[2];p[5]=q[3];p[12]=q[4];
 var guide=tile(d,k==0?486:k==4?646:1206);
 for(int y=34;y<154;y++)for(int x=0;x<116;x++){
 if(y<56&&x>116||y>=134&&x>=85)continue;
 int c=sample(k,x,y);
 if(x>=105&&y>=102||x>=109&&y<63)c=guide.getRGB(x,y);
 if(x<105&&y>q[3]+9&&x>q[2]+7)c=0xffffff;
 if(k>0&&y>111&&x<105)c=0xffffff;
 if(x>=99&&x<105&&y>111)c=0xffffff;
 a.setRGB(x,y,c);
 }
 if(k==0)for(int y=100;y<134;y++)for(int x=116;x<124;x++)a.setRGB(x,y,guide.getRGB(x,y));
 ImageIO.write(a,"png",new File("bridge/F"+f+".png"));
 }
 log.println(f+","+Continuity.left(ref)+","+before+","+Continuity.left(a));
 int x=n%4*280,y=n/4*192;
 g.setColor(Color.DARK_GRAY);g.drawString("F"+f,x+5,y+17);g.drawImage(a,x,y+18,x+280,y+192,0,34,185,149,null);n++;
 }}
 g.dispose();ImageIO.write(grid,"png",new File("bridge.png"));}}
