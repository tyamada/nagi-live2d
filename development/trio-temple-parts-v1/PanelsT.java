import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class PanelsT extends Hair {
 static double[][][][] e=new double[97][2][17][4];
 static BufferedImage[] tex=new BufferedImage[2];
 static int[][] lo,hi;
 static boolean active;
 static BufferedImage solo;
 static {
 try{
 var im=ImageIO.read(new File("source.png"));int w=im.getWidth()/2,h=im.getHeight();
 lo=new int[2][h];hi=new int[2][h];
 for(int k=0;k<2;k++){
 tex[k]=im.getSubimage(k*w,0,w,h);
 ImageIO.write(tex[k],"png",new File("T"+(k+1)+".png"));
 for(int y=0;y<h;y++){
 lo[k][y]=w;
 for(int x=0;x<w;x++)if((tex[k].getRGB(x,y)>>>24)>150){lo[k][y]=min(lo[k][y],x);hi[k][y]=x;}
 }
 }
 var rows=Files.readAllLines(Path.of("edges.csv"));if(rows.size()!=3299)throw new Error("rows "+rows.size());
 for(String line:rows.subList(1,rows.size())){
 String[] r=line.split(",");var q=e[Integer.parseInt(r[0])][r[1].equals("T1")?0:1][Integer.parseInt(r[2])];
 for(int j=0;j<4;j++)q[j]=Double.parseDouble(r[j+3]);
 }
 }catch(Exception ex){throw new RuntimeException(ex);}
 }
 static void draw(){
 int f=Integer.parseInt(pose.substring(5));
 solo=new BufferedImage(444,300,2);var z=solo.createGraphics();
 var tx=g.getTransform();g.setTransform(new AffineTransform());var comp=g.getComposite();
 for(int k=0;k<2;k++){
 int sign=k==0?-1:1;
 var a=e[f][k];
 boolean near=sign*yaw<0;
 int size=4;var layer=new BufferedImage(444*size,300*size,2);var b=layer.createGraphics();
 b.scale(size,size);
 for(int j=0;j<16;j++){
  double[] p=a[j],q=a[j+1];
  double y0=(p[1]+p[3])/2,y1=(q[1]+q[3])/2;
  for(int row=(int)round(y0*size);row<round(y1*size);row++){
   double t=max(0,min(1,((row+.5)/size-y0)/(y1-y0)));
   double x0=p[0]+t*(q[0]-p[0]),x1=p[2]+t*(q[2]-p[2]);
   int sy=(int)round(76+(j+t)/16*(tex[k].getHeight()-176));
   if(hi[k][sy]<lo[k][sy])throw new Error("empty row "+sy);
   int l=(int)round(x0*size),r=(int)round(x1*size);
   for(int i=l;i<r;i++){
    int sx=(int)round(lo[k][sy]+(hi[k][sy]-lo[k][sy])*(i-l+.5)/(r-l));
    layer.setRGB(i,row,tex[k].getRGB(sx,sy));
   }
  }
 }
 b.dispose();quality(z);z.drawImage(layer,0,0,444,300,null);
 double strength=smooth(abs(yaw)/.065);
 if(strength>0){
 var t=new AffineTransform();
 g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,(float)strength));
 if(near){
  var bound=new BufferedImage(280*size,250*size,2);
  for(int y=100*size;y<229*size;y++){
   double v=(y/(double)size-100)/129;
   double sy=a[0][1]+v*(a[16][1]-a[0][1]);
   int j=0;while(j<15&&sy>a[j+1][1])j++;
   double u=max(0,min(1,(sy-a[j][1])/(a[j+1][1]-a[j][1])));
   double l=a[j][0]*(1-u)+a[j+1][0]*u,r=a[j][2]*(1-u)+a[j+1][2]*u;
   double center=.64*sign*((l+r)/2-221);
   double arch=pow(sin(PI*v),.63);
   double c=.28*center+.72*(50+17*arch);
   double w=.64*(r-l)+arch*(sign<0?35:22);
   int row=(int)round(76+(j+u)/16*(tex[k].getHeight()-176));
   int left=(int)round((140+sign*c-w/2)*size),right=(int)round((140+sign*c+w/2)*size);
   for(int x=left;x<right;x++){
    int sx=(int)round(lo[k][row]+(hi[k][row]-lo[k][row])*(x-left+.5)/(right-left));
    int col=tex[k].getRGB(sx,row);
    double shine=smooth(((col>>16&255)-88)/65.);
    double tone=.77-.22*shine;
    bound.setRGB(x,y,(col&0xff000000)|((int)((col>>16&255)*tone)<<16)|((int)((col>>8&255)*tone)<<8)|(int)((col&255)*(tone+.04)));
   }
  }
  t.setToTranslation(452+Mix.hx,Mix.hy);t.scale(1./size,1./size);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  g.drawImage(bound,t,null);
 }
 }
 }
 g.setComposite(comp);g.setTransform(tx);z.dispose();
 }
 static void save(String id,BufferedImage old)throws Exception{
 var panel=new BufferedImage(1440,480,5);var b=panel.createGraphics();quality(b);
 b.setColor(new Color(246,244,241));b.fillRect(0,0,1440,480);
 b.drawImage(old,0,0,480,480,442,40,742,340,null);
 b.drawImage(canvas,480,0,960,480,442,40,742,340,null);
 b.drawImage(solo,960,57,1440,457,41,0,401,300,null);
 b.setColor(new Color(26,39,63));b.fillRect(0,0,1440,36);b.setColor(Color.white);
 b.setFont(new Font("Meiryo",1,19));b.drawString("NAGI    /    v13       "+id,18,25);b.drawString("T1 + T2     /     v1",498,25);b.drawString("T1 + T2     /     SOLO",978,25);b.dispose();
 ImageIO.write(panel,"png",new File("front/"+id+".png"));
 }
}
