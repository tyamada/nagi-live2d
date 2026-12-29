import java.io.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.*;
class Sway extends Hair {
 static BufferedImage frame(BufferedImage plate,int shift){
  sway=shift;flip=view>4?-1:1;mode=4;ink=false;
  var img=new BufferedImage(W,H,BufferedImage.TYPE_INT_ARGB);
  g=img.createGraphics();quality(g);g.translate(496,0);g.scale(flip,1);
  if(q==0)drawFront(plate);else angled(plate);
  g.dispose();return img;
 }
 static int idx(int x,int y){return y*W+x;}
 static boolean[] outside(BufferedImage img){
  boolean[] seen=new boolean[W*800];int[] buf=new int[seen.length];int end=1;
  seen[0]=true;
  for(int k=0;k<end;k++){
   int n=buf[k];
   for(int z:new int[]{n-1,n+1,n-W,n+W}){
    if(z<0||z>=seen.length||seen[z]||Math.abs(z%W-n%W)>1)continue;
    if((img.getRGB(z%W,z/W)>>>24)<128){seen[z]=true;buf[end++]=z;}
   }
  }
  return seen;
 }
 public static void main(String[] args)throws Exception{
  Locale.setDefault(Locale.ROOT);locks=new PrintWriter(Writer.nullWriter());
  try(var out=new PrintWriter("audit-v59/sway.csv")){
   out.println("view,dx,changedOpaque,newOuter,newEnclosed,newEnclosedOpaqueSource,shoulderEnclosed");
   for(view=0;view<8;view++){
    q=Math.min(view,8-view);
    var plate=ImageIO.read(new File(view==0?"../base-body-v1/front-v1/idle.png":"../base-body-v1/idle-v1/"+names[view]+".png"));
    var base=frame(plate,0);var full=ImageIO.read(new File("art/"+names[view]+"/full.png"));
    for(int y=60;y<720;y++)for(int x=250;x<740;x++)if(full.getRGB(x,y)!=base.getRGB(x,y))throw new Error(names[view]);
    for(int shift:new int[]{-6,-3,3,6}){
     var img=frame(plate,shift);var ext=outside(img);
     int a=0,b=0,c=0,d=0,e=0;
     for(int y=60;y<720;y++)for(int x=250;x<740;x++){
      int u=base.getRGB(x,y),v=img.getRGB(x,y);
      if(u==v||(u>>>24)<128)continue;
      if((v>>>24)>=128){a++;continue;}
      if(ext[idx(x,y)])b++;
      else {c++;if((u>>>24)>=245&&(v>>>24)<16)d++;if(y>=300&&y<=380)e++;}
     }
     out.printf("%s,%d,%d,%d,%d,%d,%d%n",names[view],shift,a,b,c,d,e);
    }
   }
  }
 }
}
