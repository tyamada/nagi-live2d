import java.io.*;
import java.util.*;
import java.nio.file.*;
import java.awt.image.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Stages extends Render{
 static int[] examples={0,24,48,55,60,72,84,87,96};
 static BufferedImage grid=new BufferedImage(5*280,examples.length*260+40,1);
 static java.awt.Graphics2D g=grid.createGraphics();
 static String[] labels={"01  Input mesh","02  Body warp","03  Projection","04  Features","05  With hair"};
 static BufferedImage frame=new BufferedImage(1400,300,BufferedImage.TYPE_3BYTE_BGR);
 static java.awt.Graphics2D h=frame.createGraphics();
 static void show(int f,int k,BufferedImage im){
  h.setColor(new java.awt.Color(235,240,247));h.fillRect(280*k,0,280,300);
  h.drawImage(im,k*280,40,null);h.setColor(java.awt.Color.DARK_GRAY);
  h.setFont(new java.awt.Font("SansSerif",1,16));h.drawString(labels[k],280*k+15,27);h.drawString("F"+f,280*k+222,27);
  for(int j=0;j<examples.length;j++)if(examples[j]==f){
   g.drawImage(im,k*280,40+260*j,null);
   g.setColor(java.awt.Color.DARK_GRAY);g.drawString("F"+f,k*280+5,60+260*j);
  }
 }
 public static void main(String[]args)throws Exception{
  var ff=new ProcessBuilder("ffmpeg -v error -y -f rawvideo -pix_fmt bgr24 -s 1400x300 -framerate 10 -i - -vf scale=2100:450 -c:v libx264 -preset veryfast -crf 14 -pix_fmt yuv420p -movflags +faststart stages.mp4".split(" ")).redirectError(ProcessBuilder.Redirect.INHERIT).start();
  var map=new HashMap<String,double[]>();
  for(String s:Files.readAllLines(Path.of("transforms.txt"))){var a=s.split(" ");map.put(a[0],Arrays.stream(a,1,a.length).mapToDouble(Double::parseDouble).toArray());}
  g.setColor(new java.awt.Color(235,240,247));g.fillRect(0,0,grid.getWidth(),grid.getHeight());
  g.setFont(new java.awt.Font("SansSerif",1,16));g.setColor(java.awt.Color.DARK_GRAY);
  for(int k=0;k<5;k++)g.drawString(labels[k],280*k+20,26);
  try(var in=new DataInputStream(new BufferedInputStream(new FileInputStream("../../ModelAudit/Mesh21/source.bin"),1048576));
      var csv=new PrintWriter("stages.csv")){
   csv.println("frame,stage,yaw,cheekWidth,cheekCenter,chinY,irisDistance,irisY,noseX,noseY,mouthY,browWidth,inverted,crownCenter,cheekMinusCrown,chinMinusCrown");
   Part[] ps=new Part[in.readInt()];for(int i=0;i<ps.length;i++)ps[i]=new Part(in);
   float[] alpha=new float[ps.length];
   for(int j=-1;j<448;j++){
    String motion=in.readUTF();int f=in.readInt();
    for(int i=0;i<ps.length;i++){
     Part p=ps[i];alpha[i]=in.readFloat();for(int h=0;h<p.xy.length;h++)p.xy[h]=in.readFloat();
     if(j==-1)p.rest=p.xy.clone();
    }
    if(!motion.equals("turn"))continue;
    String id=String.format("turn-%03d",f);t=map.get(id);int cx=(int)round(t[12]);
    for(int k=0;k<4;k++){
     Arrays.fill(owner,0);Arrays.fill(result,0);Arrays.fill(mask,(byte)0);inverted=0;
     for(int i=137;i<ps.length;i++)if(alpha[i]>0){
      Part p=ps[i];var old=p.xy;p.xy=old.clone();
      if(k>0)warp(p,true);
      if(k==2&&i>=139)for(int z=0;z<p.xy.length;z+=2)p.xy[z]+=Pose.shift(t[74],p.xy[z+1])+Pose.perspective(t[74],p.xy[z+1]);
      if(k==3)Pose.adjust(p,i,f);
      paint(p,alpha[i],i+1);p.xy=old;
     }
     var im=new BufferedImage(280,260,2);im.setRGB(0,0,280,260,result,71*W+cx-140,W);show(f,k,im);
     double[] count=new double[256],xsum=count.clone(),ysum=count.clone();
     int chin=0,left=999,right=-999;double width=0,mid=0,crown=0;
     for(int y=100;y<330;y++){
      int lo=999,hi=-999;
      for(int x=-125;x<=125;x++){
       int pos=y*W+x+cx,n=owner[pos]-1;
       // Mix places the head in both the base and the foreground layer.
       int alpha8=result[pos]>>>24;
       if(n<0||alpha8+Math.round(alpha8*(255-alpha8)/255f)<128)continue;
       if(n>=161&&n<=191){lo=min(lo,x);hi=max(hi,x);}
       if(n==161)chin=max(chin,y);
       if(n==189){left=min(left,x);right=max(right,x);}
       count[n]++;xsum[n]+=x;ysum[n]+=y;
      }
      if(y>=124&&y<=144)crown+=(hi+lo)*.5/21;
      if(y>=259&&y<=279){width+=hi-lo+1;mid+=(hi+lo)*.5;}
     }
     double chinX=0,num=0;
     for(int y=chin-2;y<=chin;y++)for(int x=-125;x<=125;x++){
      int pos=y*W+cx+x;
      if(owner[pos]==162&&(result[pos]>>>24)>=75){chinX+=x;num++;}
     }
     csv.printf(Locale.ROOT,"%d,%d,%.3f,%.3f,%.3f,%d,%.2f,%.2f,%.2f,%.2f,%.2f,%d,%d,%.2f,%.2f,%.2f%n",f,k+1,t[74],width/21,mid/21,chin,
      xsum[179]/count[179]-xsum[178]/count[178],.5*(ysum[178]/count[178]+ysum[179]/count[179]),xsum[170]/count[170],ysum[170]/count[170],ysum[172]/count[172],right-left+1,inverted,crown,mid/21-crown,chinX/num-crown);
    }
    show(f,4,ImageIO.read(new File(id+".png")));
    ff.getOutputStream().write(((DataBufferByte)frame.getRaster().getDataBuffer()).getData());
   }
  }
  ff.getOutputStream().close();if(ff.waitFor()!=0)throw new IOException();
  ImageIO.write(grid,"png",new File("stages.png"));
 }
}
