import java.io.*;
import java.awt.image.*;
import java.util.zip.*;
import static java.lang.Math.*;
class Probe extends Mix{
 static PrintWriter out;
 static BufferedOutputStream msk;
 static void initLog()throws Exception{
  out=new PrintWriter("probe.csv");
  msk=new BufferedOutputStream(new GZIPOutputStream(new FileOutputStream("suit.gz")));
  String keys="shirtSpan,skirtSpan,skirtWidth,beltX,beltY,knotX,knotY";
  out.println("pose,fit,bow,waist,"+keys+","+keys.replaceAll("([a-zA-Z]+)","post_$1")+",pelvisX,pelvisY,collarX,collarY,headX,headY,turn,skinLeft,skinRight,crown,overRear,bodyWaistX,bodyWaistY,shoulderRdx,shoulderLdx");
 }
 static String measure(){
  double top=9999,bot=0,high=9999,low=0,l=9999,r=0;
  for(var p:panels)for(int i=0;i<p.pos.length;i+=2){
   double x=p.pos[i],y=p.pos[i+1];
   if(p.k>=32&&p.k<=37){top=min(top,y);bot=max(bot,y);}
   if(p.k>=55){high=min(high,y);low=max(low,y);l=min(l,x);r=max(r,x);}
  }
  return (bot-top)+","+(low-high)+","+(r-l)+","+mid(63,0)+","+mid(63,1)+","+mid(54,0)+","+mid(54,1);
 }
 static void take(String id,String raw,BufferedImage plate,BufferedImage suit)throws Exception{
  int x0=(int)round(592+hx),y0=(int)round(79+hy);
  int a=0,b=0,c=0,d=0;
  for(int y=y0;y<y0+125;y++)for(int side:new int[]{-1,1}){
   boolean front=false;
   for(int k=130;k>=0;k--){
    int i=y*W+x0+k*side;
    if((Angle.bits[i]&16383)!=0)front=true;
    int col=Angle.canvas.getRGB(x0+k*side,y);
    if(Render.owner[i]<138||col>=0||(col>>16&255)<185||(col>>16&255)-(col&255)<12||Angle.owner[i]!=0)continue;
    if(y<y0+36&&k<45)c++;
    if(!front&&k>=48&&y>=y0+22){if(side<0)a++;else b++;if((Angle.bits[i]>>14)!=0)d++;}
   }
  }
  long rib=(3L<<49)|(7L<<52),shirt=(((1L<<55)-1)^((1L<<18)-1))^rib;
  long[] codes={shirt,-1L<<55,rib,1023,255L<<10};
  for(int y=0;y<320;y++)for(int x=0;x<260;x++){
   int i=(int)round(592+(x-130)*4.5)+W*(int)round(98+y*4.5);
   int z=0;for(int k=0;k<5;k++)if((masks[i]&codes[k])!=0)z|=1<<k;
   msk.write(z);
  }
  double sx=0,sy=0,n=0;
  for(int i=460*W;i<880*W;i++)if(Render.owner[i]==70){sx+=i%W;sy+=i/W;n++;}
  out.println(id+","+Follow.fit+","+Follow.b+","+Follow.waist+","+raw+","+measure()+","+coord("Pelvis",0)+","+coord("Pelvis",1)+","+coord("Collar",0)+","+coord("Collar",1)+","+hx+","+hy+","+Render.t[74]+","+a+","+b+","+c+","+d+","+sx/n+","+sy/n+","+(mid(18,0)-coord("Shoulder.R",0))+","+(mid(25,0)-coord("Shoulder.L",0)));
  if(id.endsWith("000")){out.flush();System.out.println(id);}
 }
}
