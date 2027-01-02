import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.*;
import java.awt.image.*;
import static java.lang.Math.*;
class Isolate extends Ref{
 static double err(BufferedImage a,BufferedImage b,int x,int y){
  int c=a.getRGB(x,y),d=b.getRGB((int)(496.25+1.079999999999999*(x-259.5)),(int)(400.5+1.079999999999999*(y-230.5)));
  int alpha=c>>>24,sum=0;
  for(int i=0;i<24;i+=8)sum+=abs(((c>>i&255)*alpha+255*(255-alpha)+127)/255-(d>>i&255));
  return sum/3.;
 }
 public static void main(String[] args)throws Exception{
  atlas=ImageIO.read(new File("atlas.png"));
  bin=new DataInputStream(new BufferedInputStream(new FileInputStream("motion.bin")));
  var ears=new DataInputStream(new BufferedInputStream(new FileInputStream("ears.bin")));
  var parts=new ArrayList<Part>();for(String r:Files.readAllLines(Path.of("mesh.csv")))if(!r.startsWith("layer,"))parts.add(new Part(r));
  var w=new PrintWriter("isolate.csv");
  w.println("frame,yaw,farJoinBefore,farJoinAfter,bandBefore,bandAfter,commonBefore,commonAfter,changedPixels,changedBefore,changedAfter,unchangedMAE,innerEyeBefore,innerEyeAfter,whiteBefore,whiteAfter");
  for(String line:Files.readAllLines(Path.of("controls.csv")).subList(1,98)){
   var row=line.split(",");int f=n(row[0].split("-")[1]);double yaw=Double.parseDouble(row[1]);
   var v=ImageIO.read(new File("turn"+f+".jpg"));
   var a=ImageIO.read(new File("refs/"+row[0]+".png"));
   var b=new BufferedImage(520,462,2);
   var white=new BufferedImage(520,462,2);
   var both=new BufferedImage(520,462,2);
   for(var im:new BufferedImage[]{white,both}){
    var gfx=im.createGraphics();gfx.setColor(java.awt.Color.WHITE);gfx.fillRect(0,0,520,462);gfx.dispose();
   }
   float pre=0,post=0;
   for(var p:parts)p.read(f==0);
   for(int i=parts.size()-1;i>=2;i--)parts.get(i).paint(white);
   for(var p:parts){

    if(p.id.contains("Ear")){
     float op=ears.readFloat();
     if(p.id.equals((yaw<0?"R":"L")+"_EarJoin")){pre=p.op;post=op;}
     p.op=op;
     for(float x:p.pos)if(ears.readFloat()!=x)throw new Error("ear moved");
    }
   }
   for(int i=parts.size()-1;i>=2;i--)parts.get(i).paint(b);
   for(int i=parts.size()-1;i>=2;i--)parts.get(i).paint(both);
   double wa=0,wb=0;
   double sa=0,sb=0,ca=0,cb=0,da=0,db=0,ia=0,ib=0;int na=0,nb=0,nc=0,nd=0,ni=0;
   for(int y=181;y<211;y++)for(int x=145;x<375;x++){
    int u=a.getRGB(x,y),t=b.getRGB(x,y);
    double e=err(a,v,x,y),g=err(b,v,x,y);
    if((u>>>24)>=250){sa+=e;na++;}
    if((t>>>24)>=250){sb+=g;nb++;}
    if((u>>>24)<250||(t>>>24)<250)continue;
    wa+=err(white,v,x,y);wb+=err(both,v,x,y);
    ca+=e;cb+=g;nc++;
    if(u!=t){da+=e;db+=g;nd++;}
    double z=abs(x-260-yaw*1.15);
    if(z>=15&&z<56){ia+=e;ib+=g;ni++;}
   }
   w.printf("%d,%.5f,%.4f,%.4f,%.5f,%.5f,%.4f,%.4f,%d,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f%n",f,yaw,pre,post,sa/na,sb/nb,ca/nc,cb/nc,nd,da/max(1,nd),db/max(1,nd),(ca-da)/(nc-nd),ia/ni,ib/ni,wa/nc,wb/nc);
  }
  w.close();
 }
}
