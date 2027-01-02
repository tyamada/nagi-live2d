import javax.imageio.*;
import java.io.*;
import static java.lang.Math.*;
class Corner{
 public static void main(String[] args)throws Exception{
 var a=ImageIO.read(new File(args[0]));
 var w=new PrintWriter("viewer-gap.csv");
 w.println("scale,anchorX,anchorY,x,y,screenX,screenY,r,g,b,skin,original");
 for(int i=1;i<=3;i++){
 var b=ImageIO.read(new File("zoom"+i+".jpg"));
 double k=new double[]{0,1.533,2.166,3.066}[i],cx=0,cy=0,best=1e12;
 for(double u=442;u<=476;u+=.25)for(double v=340;v<=370;v+=.25){
 long sum=0;
 for(int y=-38;y<=38;y++)for(int x=-20;x<=68;x++){
 if(y>=-3&&y<=3&&x>=-6&&x<=7)continue;
 int c=a.getRGB(250+x,349+y),d=b.getRGB((int)round(u+k*x),(int)round(v+k*y));
 sum+=abs((c>>8&255)-(d>>8&255));
 }
 if(sum<best){best=sum;cx=u;cy=v;}
 }
 System.out.print(k+" "+cx+" "+cy+" ");
 for(int y=346;y<=352;y++)for(int x=244;x<=257;x++){
 int X=(int)round(cx+k*(x-250)),Y=(int)round(cy+k*(y-349)),c=b.getRGB(X,Y),r=c>>16&255,g=c>>8&255,h=c&255;
 boolean ok=skin(c);
 if(ok)System.out.print(x+"/"+y+" ");
 w.println(k+","+cx+","+cy+","+x+","+y+","+X+","+Y+","+r+","+g+","+h+","+ok+","+skin(a.getRGB(x+628,y)));
 }
 System.out.println();
 }
 w.close();
 }
 static boolean skin(int c){int r=c>>16&255,g=c>>8&255,h=c&255;return .2126*r+.7152*g+.0722*h>180&&r>h+8;}
}
