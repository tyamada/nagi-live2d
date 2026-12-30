import java.awt.image.*;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Split {
 static boolean ink(int c){return (c>>>24)>100 && (c>>16&255)+(c>>8&255)+(c&255)<648;}
 static int gap(int[] n,int at,int r){
  int best=at,score=Integer.MAX_VALUE;
  for(int x=max(3,at-r);x<min(n.length-3,at+r);x++){
   int s=abs(x-at)+1000*(n[x]+n[x-1])+35*(n[x-2]+n[x+1])+10*(n[x+2]+n[x-3]);
   if(s<score){best=x;score=s;}
  }
  return best;
 }
 static String[] names="front left45 left90 left135 back right135 right90 right45".split(" ");
 public static void main(String[] args)throws Exception{
  ImageIO.setUseCache(false);
  var sheets=new File("sheets").listFiles((p,n)->n.endsWith(".png"));Arrays.sort(sheets);
  try(var out=new PrintWriter("cuts.csv")){
   out.println("pose,view,x,y,width,height,leftMargin,topMargin,rightMargin,bottomMargin,inkPixels,status");
   for(var sheet:sheets){
    var b=ImageIO.read(sheet);int w=b.getWidth(),h=b.getHeight();String id=sheet.getName().split("[.]")[0];
    int[] pix=b.getRGB(0,0,w,h,null,0,w),ys=new int[h];
    for(int i=0;i<pix.length;i++)if(ink(pix[i]))ys[i/w]++;
    int mid=gap(ys,h/2,h/12);
    for(int row=0;row<2;row++){
     int y0=row==0?0:mid,y1=row==0?mid:h;int[] xs=new int[w];
     for(int i=y0*w;i<y1*w;i++)if(ink(pix[i]))xs[i%w]++;
     int x0=0;
     for(int col=0;col<4;col++){
      int x1=col==3?w:gap(xs,w*(col+1)/4,w/12);
      if(id.equals("soft")){x0=col*w/4+4;x1=(col+1)*w/4-4;y0=row*h/2+4;y1=(row+1)*h/2-4;} int l=w,r=0,t=h,u=0,count=0;
      for(int y=y0;y<y1;y++)for(int x=x0;x<x1;x++)if(ink(pix[y*w+x])){
       l=min(l,x);r=max(r,x);t=min(t,y);u=max(u,y);count++;
      }
      var v=names[row*4+col];var status=min(min(l-x0,x1-1-r),min(t-y0,y1-1-u))<3||u-t<h*.30||count<.004*w*h?"review":"ok";
      if(!status.equals("ok"))System.out.println(id+" "+v+" "+count+" "+(u-t));
      out.printf("%s,%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%s%n",id,v,x0,y0,x1-x0,y1-y0,l-x0,t-y0,x1-1-r,y1-1-u,count,status);
      File dst=new File("art/"+id+"-"+v+".png");
      if(!dst.exists()||dst.lastModified()<sheet.lastModified())ImageIO.write(b.getSubimage(x0,y0,x1-x0,y1-y0),"png",dst);
      var img=ImageIO.read(dst);
      if(img.getWidth()!=x1-x0||img.getHeight()!=y1-y0)throw new IOException(dst.toString());
      for(int y=y0;y<y1;y++)for(int x=x0;x<x1;x++)if(pix[y*w+x]!=img.getRGB(x-x0,y-y0))throw new IOException(dst.toString());
      x0=x1;
     }
    }
   }
  }
 }
}
