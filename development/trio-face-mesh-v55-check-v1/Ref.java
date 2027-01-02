import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Ref{
 static BufferedImage atlas;
 static DataInputStream bin;
 static int n(String a){return Integer.parseInt(a);}
 static class Part{
  int[] tri;float[] uv,pos,last;float op,red,green,blue;int tx,ty,x,y,w,h;String id;
  Part(String r)throws Exception{
   var a=r.split(",");id=a[0];uv=new float[2*n(a[1])];tri=new int[3*n(a[2])];x=n(a[3]);y=n(a[4]);w=n(a[5]);h=n(a[6]);tx=n(a[7]);ty=n(a[8]);
   for(int i=0;i<uv.length;i++)uv[i]=bin.readFloat();
   for(int i=0;i<tri.length;i++)tri[i]=bin.readInt();
  }
  void read(boolean start)throws Exception{
   op=bin.readFloat();red=bin.readFloat();green=bin.readFloat();blue=bin.readFloat();last=pos;pos=new float[uv.length];
   for(int i=0;i<pos.length;i+=2){
    pos[i]=bin.readFloat();pos[i+1]=bin.readFloat();
    if(!start)step=max(step,hypot(pos[i]-last[i],pos[i+1]-last[i+1]));
   }
  }
  void paint(BufferedImage b){
   for(int i=0;i<tri.length;i+=3){
    int a=tri[i]*2,d=tri[i+1]*2,e=tri[i+2]*2;
    double X=pos[a],Y=pos[a+1],dx=pos[d]-X,dy=pos[d+1]-Y,ex=pos[e]-X,ey=pos[e+1]-Y,det=dx*ey-ex*dy;
    if(!(det>0))throw new Error(id);
    if(op<=0)continue;
    for(int j=(int)floor(Y+min(0,min(dy,ey)));j<ceil(Y+max(0,max(dy,ey)));j++)
    for(int k=(int)floor(X+min(0,min(dx,ex)));k<ceil(X+max(0,max(dx,ex)));k++){
     double s=((k+.5-X)*ey-(j+.5-Y)*ex)/det,t=((j+.5-Y)*dx-(k+.5-X)*dy)/det;
     if(s<0||t<0||s+t>1)continue;
     int u=(int)floor(uv[a]+s*(uv[d]-uv[a])+t*(uv[e]-uv[a]))-x,v=(int)floor(uv[a+1]+s*(uv[d+1]-uv[a+1])+t*(uv[e+1]-uv[a+1]))-y;
     if(u<0||u>=w||v<0||v>=h)continue;
     int stride=id.equals("LashContact")?5:1;int c=atlas.getRGB(tx+stride*u+stride/2,ty+stride*v+stride/2);if(id.equals("R_EarDetail")){
      int rx=(int)floor(4*(uv[a]+s*(uv[d]-uv[a])+t*(uv[e]-uv[a])-x));
      int ry=(int)floor(4*(uv[a+1]+s*(uv[d+1]-uv[a+1])+t*(uv[e+1]-uv[a+1])-y));
      c=atlas.getRGB(tx+rx,ty+ry);
     }
     double alpha=(c>>>24)*op/255.;
     if(alpha<=0)continue;
     if(red!=1||green!=1||blue!=1)c=(c&0xff000000)|(round((c>>16&255)*red)<<16)|(round((c>>8&255)*green)<<8)|round((c&255)*blue);
     if(alpha>=1)b.setRGB(k,j,c);else{
      int old=b.getRGB(k,j),z=0xff000000;for(int q=0;q<24;q+=8)z|=(int)round((old>>q&255)*(1-alpha)+(c>>q&255)*alpha)<<q;
      b.setRGB(k,j,z);
     }
    }
   }
  }
 }
 static double step;
 public static void main(String[] args)throws Exception{
  Path dev=Path.of(args[0]);atlas=ImageIO.read(new File("atlas.png"));
  bin=new DataInputStream(new BufferedInputStream(new FileInputStream("motion.bin")));
  var parts=new ArrayList<Part>();for(String r:Files.readAllLines(Path.of("mesh.csv")))if(!r.startsWith("layer,"))parts.add(new Part(r));
  for(String line:Files.readAllLines(Path.of("controls.csv")).subList(1,161)){
   var row=line.split(",");String m=row[0].split("-")[0];int f=n(row[0].split("-")[1]);
   parts.get(0).read(f==0);step=0;for(int i=1;i<parts.size();i++)parts.get(i).read(f==0);
   var b=new BufferedImage(520,462,2);
   for(int i=parts.size()-1;i>=2;i--)parts.get(i).paint(b);
   ImageIO.write(b,"png",new File("refs/"+row[0]+".png"));
  }
  bin.close();
 }
}
