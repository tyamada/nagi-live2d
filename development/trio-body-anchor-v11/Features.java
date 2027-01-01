import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
import javax.imageio.ImageIO;
class Features extends Ref {
 static class Head{
  BufferedImage im=new BufferedImage(280,260,1);
  double m,s;int top;
  Head(BufferedImage raw,int chin,boolean model){
   top=model?8:10;s=240./(chin-top);
   for(int j=45;j<85;j++){
    int l=280,r=0;
    for(int i=0;i<280;i++){
     int c=raw.getRGB(i,j);
     if(c<0&&(c>>16&255)<148){l=min(l,i);r=max(r,i);}
    }
    m+=(l+r)/80.;
   }
   var g=im.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,280,260);
   g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
   g.translate(140,10);g.scale(s,s);g.translate(-m,-top);g.drawImage(raw,0,0,null);g.dispose();
  }
  double[] box(String str){
   int[] a=Arrays.stream(str.split(" ")).mapToInt(Integer::parseInt).toArray();
   return new double[]{140+s*((a[0]+a[2])*.5-m),10+s*((a[1]+a[3])*.5-top),s*(a[2]-a[0]),s*(a[3]-a[1])};
  }
  boolean skin(int x,int y){
   int c=im.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;
   return r>=165&&g>103&&r-g>=9&&r-b>=17&&g-b>=0;
  }
 }
 static void mark(Graphics2D g,int x,int y,double[] b,int k){
  g.setColor(k<2?new Color(241,124,10):k<4?new Color(3,163,162):new Color(190,39,121));
  g.drawRect(x+(int)round(b[0]-b[2]/2),y+(int)round(b[1]-b[3]/2),(int)round(b[2]),(int)round(b[3]));
 }
 public static void main(String[] args)throws Exception{
  var table=Files.readAllLines(Path.of("boxes.csv"));var sheet=new BufferedImage(880,8*300,1);var g=Detail.start(sheet);
  var names=table.get(0).split(",");
  var mov=new ProcessBuilder("ffmpeg -v error -y -f rawvideo -pix_fmt bgr24 -s 1680x580 -framerate 10 -i - -c:v libx264 -preset veryfast -crf 14 -pix_fmt yuv420p -movflags +faststart faces.mp4".split(" ")).redirectError(ProcessBuilder.Redirect.INHERIT).start();
  var page=new BufferedImage(1680,580,5);var hh=page.createGraphics();
  hh.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  try(var parts=new PrintWriter("facial.csv");var counts=new PrintWriter("skin.csv")){
   parts.println("frame,feature,refX,refY,refW,refH,v11X,v11Y,v11W,v11H,dx,dy,dw,dh");
   counts.println("frame,reference,offset,refSkin,v11Skin,both,refOnly,v11Only,iou");
   for(int f=0;f<97;f++){
    int i=0;for(int j=1;j<fs.length;j++)if(abs(fs[j]-f)<abs(fs[i]-f))i=j;
    var a=table.get(2*i+1).split(",");var b=table.get(2*i+2).split(",");
    var raw=ImageIO.read(new File(String.format("turn-%03d.png",f)));
    int chin=Integer.parseInt(b[2]);
    if(fs[i]!=f){chin=242;for(int j=0;j<fs.length-1;j++)if(f>fs[j]&&f<fs[j+1]){
     int l=Integer.parseInt(table.get(2*j+2).split(",")[2]),r=Integer.parseInt(table.get(2*j+4).split(",")[2]);chin=l+(int)round((r-l)*(f-fs[j])/(double)(fs[j+1]-fs[j]));}}
    Head ref=new Head(image(Path.of(args[0]),fs[i]),Integer.parseInt(a[2]),false),model=new Head(raw,chin,true);
    var diff=new BufferedImage(280,260,1);
    int both=0,lo=0,hi=0;
    for(int y=0;y<260;y++)for(int x=0;x<280;x++){
     boolean u=ref.skin(x,y),v=model.skin(x,y);
     diff.setRGB(x,y,0xff243048);
     if(y<80||y>=229||x<23||x>256)continue;
     if(u&&v)both++;else if(u)lo++;else if(v)hi++;
     diff.setRGB(x,y,u&&v?0xfff4d3b4:u?0xffff945c:v?0xff48d6cf:0xff243048);
    }
    counts.printf(Locale.ROOT,"%d,%d,%d,%d,%d,%d,%d,%d,%.4f%n",f,fs[i],f-fs[i],both+lo,both+hi,both,lo,hi,both/(double)(both+hi+lo));
    hh.setColor(new Color(30,43,66));hh.fillRect(0,0,1680,580);hh.setColor(Color.WHITE);hh.setFont(new Font("SansSerif",1,24));
    hh.drawString("ImageGen    F"+fs[i]+(f==fs[i]?"    MATCH":"    NEAREST"),20,38);hh.drawString("v11    F"+f,580,38);hh.drawString("Skin   /   orange: reference     cyan: v11",1140,38);
    hh.drawImage(ref.im,0,60,560,520,null);hh.drawImage(model.im,560,60,560,520,null);hh.drawImage(diff,1120,60,560,520,null);
    mov.getOutputStream().write(((DataBufferByte)page.getRaster().getDataBuffer()).getData());
    if(f!=fs[i])continue;
    int y=i*300;g.setColor(new Color(30,43,66));
    g.drawString("F"+f+"    /    ImageGen",13,y+24);g.drawString("v11",302,y+24);g.drawString("ImageGen only   /   v11 only",594,y+24);
    g.drawImage(ref.im,10,y+30,null);g.drawImage(model.im,300,y+30,null);g.drawImage(diff,590,y+30,null);
    for(int k=0;k<6;k++){
     var u=ref.box(a[k+3]);var v=model.box(b[k+3]);mark(g,10,y+30,u,k);mark(g,300,y+30,v,k);
     parts.print(f+","+names[k+3]);
     for(double[] z:new double[][]{u,v})for(double d:z)parts.printf(Locale.ROOT,",%.2f",d);
     for(int j=0;j<4;j++)parts.printf(Locale.ROOT,",%.2f",v[j]-u[j]);parts.println();
    }
   }
  }
  mov.getOutputStream().close();if(mov.waitFor()!=0)throw new IOException();
  ImageIO.write(sheet,"png",new File("features.png"));
 }
}
