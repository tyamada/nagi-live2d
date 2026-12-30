import javax.imageio.ImageIO;
import java.io.*;
class Audit{
 public static void main(String[] args)throws Exception{
 try(var out=new PrintWriter("detail.csv")){
 out.println("version,frame,view,shoulderBandX,waistBandX,forwardPx,visibleLockTipY");
 for(String ver:new String[]{"v1","v2"})for(int f:new int[]{16,28,40,56,64})for(String v:"front left45 left90 left135 back right135 right90 right45".split(" ")){
 var im=ImageIO.read(new File((ver.equals("v1")?args[0]+"/hair-bow-imagegen-v1/":"")+"art/F"+f+"-"+v+".png"));
 double[] x={0,0};int[] n={0,0};int tip=0;
 for(int y=0;y<230;y++)for(int i=0;i<384;i++){
 int c=im.getRGB(i,y);int red=c>>16&255,g=c>>8&255,b=c&255;
 if(red+g+b>=660)continue;
 int j=y<150?0:1;
 if(Math.abs(y-(j==0?120:200))<=5){x[j]+=i;n[j]++;}
 if(f==40&&v.endsWith("90")&&y>130&&y<221&&red<135&&b>red+6&&(v.equals("left90")?i>=104&&i<=140:i>=213&&i<=255))tip=y;
 }
 for(int j=0;j<2;j++)x[j]/=n[j];
 out.printf(java.util.Locale.ROOT,"%s,%d,%s,%.1f,%.1f,%.1f,%s%n",ver,f,v,x[0],x[1],(x[0]-x[1])*(v.startsWith("left")?-1:1),tip==0?"":""+tip);
 }
 }}
}
