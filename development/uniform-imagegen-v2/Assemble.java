import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Assemble extends Check{
 static BufferedImage plate;static int[] arow=new int[W];
 static int[] edges(BufferedImage a,int y){
 var e=profile(a,y);int l=e[0],r=e[1],c=(l+r)/2,p=c,q=c;
 for(int x=l+(r-l)/4;x<r-(r-l)/4;x++){
 int j=x;while(j<=r&&!ink(a.getRGB(j,y)))j++;
 if(j-x>q-p){p=x;q=j;}x=j;}
 return new int[]{l,p,q,r+1};}
 static double map(double x,int[] from,int[] to){
 int k=x<from[1]?0:x<from[2]?1:2;
 return to[k]+(x-from[k])*(to[k+1]-to[k])/max(1.,from[k+1]-from[k]);}
 static double smooth(double[][] u,int x,int y,int lo,int hi){
 double sum=0,t=0;for(int i=-8;i<=8;i++){int weight=9-abs(i);sum+=weight*u[max(lo,min(hi,y+i))][x];t+=weight;}return sum/t;}
 static int sample(BufferedImage a,double x,double y){
 if(x<0||x>=a.getWidth()-1||y<0||y>=a.getHeight())return -1;
 int i=(int)x,j=(int)y,l=min(j+1,a.getHeight()-1);double t=x-i,v=y-j;int out=0xff000000;
 int A=a.getRGB(i,j),B=a.getRGB(i+1,j),C=a.getRGB(i,l),D=a.getRGB(i+1,l);
 for(int z=0;z<=16;z+=8)out|=(int)round(((A>>z&255)*(1-t)+(B>>z&255)*t)*(1-v)+((C>>z&255)*(1-t)+(D>>z&255)*t)*v)<<z;
 return out;}
 static BufferedImage attach(BufferedImage a,BufferedImage f,int y0,int sy){
 int[] e=edges(a,y0-1),s=edges(f,sy);
 var out=blank(W,H);var g=out.createGraphics();g.drawImage(a,0,0,null);g.dispose();
 if(f.getWidth()==418){
 double[][] uv=new double[H][W];double[] Y=new double[H];int end=sy==426?592:1226;
 int ankle=sy==426?549:1169;
 for(int y=y0;y<H;y++){
 double fy=y<=294?sy+(ankle-sy)*(y-y0)/(294.-y0):ankle+(end-ankle)*(y-294)/25.;
 int yy=min(290,y);
 int[] body=edges(a,yy),piece=edges(f,(int)round(sy+(ankle-sy)*(yy-y0)/(294.-y0)));
 double alpha=min(1.,max(0.,(y-289)/16.));
 int[] shoe=edges(f,sy==426?563:1205);
 int[] foot=edges(a,308);
 double scale=max(1.42,min(2.65,(shoe[3]-shoe[0])*1./(foot[3]-foot[0])));
 for(int x=0;x<W;x++){
 double xx=map(x,body,piece);

 double dest=(shoe[0]+shoe[3])/2.+(x-130)*scale;
 uv[y][x]=xx*(1-alpha)+alpha*dest;Y[y]=fy;}}
 for(int y=y0;y<H;y++)for(int x=0;x<W;x++)out.setRGB(x,y,sample(f,smooth(uv,x,y,y0,319),Y[y]));
 return out;}
 double scale=(s[3]-s[0])*1./(e[3]-e[0]);
 int last=f.getHeight()-1;while(profile(f,last)[1]<0)last--;
 int[] foot=profile(f,last);
 int l=f.getWidth(),r=0;for(int j=last-(last-sy)/6;j<=last;j++){int[] row=profile(f,j);l=min(l,row[0]);r=max(r,row[1]);}
 for(int y=y0;y<H;y++){
 double t=(y-y0)*1./(319-y0),v=min(1,t*1.12),w=v*v*(3-2*v),fy=sy+t*(last-sy);
 for(int x=0;x<W;x++){
 double xx=map(x,e,s),target=(l+r)/2.+(x-130)*max(scale*.96,min(scale*1.08,(last-sy)*1./(319-y0)));

 out.setRGB(x,y,sample(f,xx*(1-w)+w*target,fy));}}
 return out;}
 static BufferedImage register(BufferedImage a,BufferedImage b,int start){
 int best=Integer.MAX_VALUE,dx=0,dy=0;int[][] pa=new int[320][],pb=new int[320][];
 for(int y=0;y<320;y++){pa[y]=profile(a,y);pb[y]=profile(b,y);}
 for(int i=-10;i<=10;i++)for(int j=-9;j<=9;j++){
 int score=abs(i)+abs(j);
 for(int y=start;y<320;y+=2){double w=max(0,min(1,(y-start)/18.))*min(1,(319-y)/24.);
 int sy=(int)round(y+w*j),sx=(int)round(i*w);
 for(int x=75;x<185;x++)if(ink(a.getRGB(x+sx,sy))!=ink(b.getRGB(x,y)))score++;}
 if(score<best){best=score;dx=i;dy=j;}}
 var out=blank(W,H);
 for(int y=0;y<H;y++){double w=max(0,min(1,(y-start)/18.))*min(1,(319-y)/24.);
 for(int x=0;x<W;x++)out.setRGB(x,y,w==0?a.getRGB(x,y):sample(a,x+w*dx,y+w*dy));}
 return out;}
 public static void main(String[] args)throws Exception{
 String d=args[0];load(d);plate=ImageIO.read(Path.of("plate.png").toFile());Files.createDirectories(Path.of("tiles"));
 var rows=Files.readAllLines(Path.of(d,"uniform-imagegen-review-v1/images.csv"));
 for(int id=1;id<=3880;id++){if(args.length>1&&id!=3059)continue;
 String[] r=rows.get(id).split(",",-1);int k=(id-1)%5,v=(id-1)/5%8,j=(id-1)/5+1;
 boolean rear=v>=3&&v<=5,feet=k>=3&&rear&&id>40;
 if(k==3&&v==3&&id>3059&&id<=3560)continue;
 boolean arm=k>=3&&id>40&&(Double.parseDouble(r[3])>=19||id==384||id==424||id==464||id==504||id==2134);
 boolean ribbon=rows.get(id).contains("rearBow");
 boolean idle=id<=40&&v!=0;
 if(!feet&&!arm&&!ribbon&&!idle&&id!=1596)continue;
 var a=tile(d,id);var base=tile(d,-j);BufferedImage out=a;
 if(arm||feet){
 int y=k==3?223:273;
 BufferedImage donor=feet?plate.getSubimage((v-3)*418,0,418,k==3?620:1254):a;
 if(id==3059)out=attach(base,tile(d,3139),223,223);else out=attach(base,donor,y,feet?(k==3?426:1142):y);}
 if(ribbon)out=base;
 if(idle){
 out=register(a,base,201);double[][] uv=new double[H][W];
 for(int y=202;y<=301;y++){
 int[] src=edges(out,y),dst=edges(base,y);
 double w=min(1.,min((y-201)/18.,(302-y)/16.));
 if(v==2||v==6||src[1]==src[2]||dst[1]==dst[2]){
 double ratio=max(.86,min(1.16,(src[3]-src[0])*1./(dst[3]-dst[0])));
 for(int x=0;x<W;x++){double u=(src[3]+src[0])/2.+ratio*(x-(dst[3]+dst[0])/2.);
 uv[y][x]=w*(u-x);}}
 else for(int x=0;x<W;x++)uv[y][x]=.87*w*(map(x,dst,src)-x);}
 for(int y=202;y<=301;y++){for(int x=0;x<W;x++)arow[x]=sample(out,x+smooth(uv,x,y,201,302),y);
 out.setRGB(0,y,W,1,arow,0,W);
 }}
 if(id==1596){out=blank(W,H);for(int y=0;y<H;y++)for(int x=0;x<W;x++)out.setRGB(x,y,sample(a,x+7*min(1,max(0,(116-y)/48.)),y));}
 int cut=0;for(int y=0;y<H;y++)for(int x=0;x<W;x++)if(out.getRGB(x,y)!=a.getRGB(x,y)){cut++;if(k==0&&y>=120&&y<=200)throw new Exception();}
 if(cut==0)continue;
 var frame=blank(W,H+32);var gfx=frame.createGraphics();gfx.drawImage(out,0,16,null);gfx.dispose();ImageIO.write(frame,"png",Path.of("tiles",id+".png").toFile());
 System.out.println(id+","+(arm?"arm":"")+(feet?"foot":"")+(idle?"idle":"")+(ribbon?"ribbon":"")+(id==1596?"shoulder":""));
 }}}
