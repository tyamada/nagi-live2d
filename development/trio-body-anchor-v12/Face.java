import java.io.*;
import java.awt.image.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Face extends Hair{
 static PrintWriter log;
 static void capture(String id)throws Exception{
  if(!id.startsWith("turn-"))return;
  if(log==null){log=new PrintWriter("ear.csv");log.println("pose,exposedEar,behindShort,behindLong,fringeEye,fringeBrow,s3UnderS4,s3UnderFringe");}
  int cx=(int)round(592+Mix.hx),top=(int)round(79+Mix.hy);
  var im=canvas.getSubimage(cx-140,top-8,280,260);
  ImageIO.write(im,"png",new File(id+".png"));
  int[] r=new int[7];
  for(int y=100;y<230;y++){
   int prev=-1;
   for(int x=-110;x<110;x++){
    int i=(top+y)*ww+cx+x,n=Render.owner[i]-1,h=owner[i];
    if(n>=142&&n<=145){
     if(h==0)r[0]++;else if(h>=7&&h<=10)r[1]++;else if(h>=11&&h<=14)r[2]++;
    }
    if(h>=1&&h<=6&&n>=173&&n<=189)r[n>=188?4:3]++;
    if((bits[i]&256)!=0){if(h==10)r[5]++;if(h>=1&&h<=6)r[6]++;}
    }
  }
  log.print(id);for(int n:r)log.print(","+n);log.println();log.flush();
 }
}
