import java.io.*;
import java.nio.file.*;
import java.awt.image.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Build extends Inspect{
 static BufferedImage sheet;static Path root;static java.util.List<String> rows;
 static double clamp(double t){return max(0,min(1,t));}
 static int sample(BufferedImage a,double x,double y){
 int i=(int)x,j=(int)y;if(x<0||y<0||i+1>=a.getWidth()||j>=a.getHeight())return -1;
 int k=min(j+1,a.getHeight()-1),v=0;double u=x-i,w=y-j;
 for(int s=0;s<=16;s+=8)v|=(int)round((1-w)*((1-u)*(a.getRGB(i,j)>>s&255)+u*(a.getRGB(i+1,j)>>s&255))+w*((1-u)*(a.getRGB(i,k)>>s&255)+u*(a.getRGB(i+1,k)>>s&255)))<<s;
 return v;}
 static BufferedImage get(String p,String v)throws Exception{
 var r=rows.stream().filter(l->l.startsWith(p+","+v+",")).findFirst().get().split(",");
 return fit(root.resolve(r[2]).toFile(),320);}
 static int[] edges(BufferedImage a,int y){int l=W,r=0;for(int x=0;x<W;x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}return new int[]{l,r};}
 static double offset; static BufferedImage side(int c,BufferedImage base,double lean,double size){
 var b=blank(W,H);
 for(int y=0;y<196;y++)for(int x=56;x<218;x++){
 double u=(x-123-(c==4?3.5:2.5)*clamp((68.-y)/18.)-offset-lean*clamp((y-72)/65.))/size,v=y/size;
 b.setRGB(x,y,sample(sheet,c%3*418+new int[]{221,222,221,221,222,222}[c]+u*2,c/3*418+8+v*2));}
 for(int y=0;y<51;y++)for(int x=0;x<W;x++)b.setRGB(x,y,base.getRGB(x,y)); int seam=187;var src=edges(b,seam);var dst=edges(base,seam);
 for(int y=seam;y<H;y++)for(int x=0;x<W;x++){
 double delta=dst[0]-src[0]+(x-src[0])*(1.*(dst[1]-dst[0])/(src[1]-src[0])-1);
 int col=sample(base,x+delta*clamp((217-y)/30.),y);
 if(y<195){
 int before=b.getRGB(x,y);double w=(y-seam)/8.;int mixed=0;
 for(int shift=0;shift<=16;shift+=8)mixed|=(int)round((1-w)*(before>>shift&255)+w*(col>>shift&255))<<shift;
 col=mixed;}
 b.setRGB(x,y,col);}
 return b;}
 static BufferedImage hand(BufferedImage a,double angle,double down){
 var b=blank(W,H);
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){
 double w=clamp((101.-x)/11)*clamp((y-58.)/20)*clamp((142.-y)/15);
 double t=w*angle,dx=x-88-w*1.2,dy=y-107-w*down;
 b.setRGB(x,y,sample(a,88+dx*cos(t)+dy*sin(t),107+dy*cos(t)-dx*sin(t)));}
 return b;}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));sheet=ImageIO.read(new File("sheet.png"));
 new File("keys").mkdir();var panel=blank(1080,840);var g=panel.createGraphics();
 try(var out=new PrintWriter("selection.csv")){
 out.println("pose,view,cell,method");
 int i=0;
 for(String p:"wave-033 wave-034 wave-035 explain-015 explain-016 explain-024 explain-025 explain-026".split(" ")){
 String v=i<5?"right90":"front";var a=get(p,v);offset=i==1?1.5:0;var b=switch(i){
 case 0->side(0,a,0,.96);
 case 1->side(1,a,0,.96);
 case 2->a;
 case 3->side(4,a,0,.99);
 case 4->a;
 default->hand(a,new double[]{.27,.53,.39}[i-5],new double[]{1,5,6}[i-5]);};
 if(i!=2&&i!=4){out.println(p+","+v+","+(i<5?i<3?i:i+1:-1)+","+(i<5?"profile":"palm"));
 var pad=blank(280,352);var pg=pad.createGraphics();pg.drawImage(b,10,16,null);pg.dispose();
 ImageIO.write(pad,"png",new File("keys/"+p+"-"+v+".png"));}
 int x=i%4*270,y=i/4*420;
 for(int j=0;j<2;j++)g.drawImage(j==0?a:b,x,y+j*210,x+260,y+j*210+207,0,0,260,207,null);
 i++;}}
 ImageIO.write(panel,"png",new File("compare.png"));}}
