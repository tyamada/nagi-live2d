import java.io.*;
import java.nio.file.*;
import java.awt.image.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Build extends Inspect{
 static Path root;static java.util.List<String> rows;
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
 static int mix(int a,int b,double t){int c=0;for(int s=0;s<24;s+=8)c|=(int)round((a>>s&255)*(1-t)+(b>>s&255)*t)<<s;return c;}

 static int crisp(BufferedImage a,int x,int y,double amount){
 int v=0;
 for(int s=0;s<24;s+=8){int mid=a.getRGB(x,y)>>s&255;
 double avg=((a.getRGB(x-1,y)>>s&255)+(a.getRGB(x+1,y)>>s&255)+(a.getRGB(x,y-1)>>s&255)+(a.getRGB(x,y+1)>>s&255))*.25;
 v|=(int)max(0,min(255,round(mid+amount*(mid-avg))))<<s;}
 return v;}

 static String[] views="front left45 left90 left135 back right135 right90 right45".split(" ");

 static void save(BufferedImage b,String file)throws Exception{
 var pad=blank(280,352);var pg=pad.createGraphics();pg.drawImage(b,10,16,null);pg.dispose();
 var history=blank(936,384);var hg=history.createGraphics();
 for(int i=0;i<12;i++)hg.drawImage(fit(new File("between/wave-0"+(14+i)+"-right90.png"),0),i%6*156,i/6*192,156,192,null);
 hg.dispose();ImageIO.write(history,"png",new File("history.png"));ImageIO.write(pad,"png",new File(file));}
 static String v="left45";
 static void swing(BufferedImage a,int i,int j,PrintWriter out){
 int[] m=measure(a);double sx=0,sy=0,xx=0,yy=0,xy=0,n=0;
 for(int y=35;y<111;y++)for(int x=12;x<106;x++)if(m[y*W+x]==2){
 sx+=x;sy+=y;xx+=x*x;yy+=y*y;xy+=x*y;n++;}
 double deg=toDegrees(.5*atan2(2*(xy-sx*sy/n),xx-yy-(sx*sx-sy*sy)/n));
 out.printf("%d,%d,%.1f,%.1f,%.1f,%.0f%n",(59+i),34+j,sx/n-130,sy/n,deg,n);}
 static int[] edgesOrig(BufferedImage a,int y){int l=a.getWidth(),r=0;for(int x=0;x<a.getWidth();x++)if(ink(a.getRGB(x,y))){l=min(l,x);r=max(r,x);}return new int[]{l,r};}
 static BufferedImage nativeArt(int f)throws Exception{
 var row=rows.stream().filter(l->l.startsWith("wave-0"+f+",left45,")).findFirst().get().split(",");
 return ImageIO.read(root.resolve(row[2]).toFile());}
 static double[] coords(BufferedImage a){
 int top=a.getHeight(),bot=0;
 for(int y=0;y<a.getHeight();y++)if(edgesOrig(a,y)[1]>0){top=min(y,top);bot=y;}
 int left=a.getWidth(),right=0;
 for(int y=bot-(bot-top)/24;y<=bot;y++){var e=edgesOrig(a,y);left=min(left,e[0]);right=max(right,e[1]);}
 return new double[]{(left+right)/2.,top,320./(bot-top+1)};}
 static double weight(double t){
 t=abs(t);return t<1?1-2.5*t*t+1.5*t*t*t:t<2?2-4*t+2.5*t*t-.5*t*t*t:0;}
 static int cubic(BufferedImage img,double x,double y){
 int val=0xff000000;
 for(int shift=0;shift<24;shift+=8){
 double sum=0;
 for(int j=(int)y-1;j<=(int)y+2;j++)for(int i=(int)x-1;i<=(int)x+2;i++)
 sum+=weight(i-x)*weight(j-y)*((img.getRGB(i,j)>>>shift)&255);
 val|=(int)round(min(255,max(0,sum)))<<shift;}
 return val;}
 static double[][][] field(BufferedImage a, BufferedImage b){
 double[][][] grid=new double[42][84][2];
 for(int i=0;i<42;i++)for(int j=2;j<81;j++){
 double best=1e12;
 for(int dx=-5;dx<=5;dx++)for(int dy=-5;dy<=5;dy++){
 double score=20000*(dx*dx+dy*dy);
 for(int y=max(5,j*4-5);y<=min(314,j*4+5);y++)for(int x=i*4+42;x<i*4+53;x++){
 int m=a.getRGB(x,y),n=b.getRGB(x+dx,y+dy);
 for(int c=0;c<24;c+=8){int d=(m>>c&255)-(n>>c&255);score+=d*d;}}
 if(score<best){best=score;grid[i][j][0]=dx;grid[i][j][1]=dy;}
 }}return grid;}
 static double flow(double[][][] grid,double x,double y,int axis){
 double val=0,n=0;
 for(int i=max(0,(int)x-2);i<=min(41,(int)x+2);i++)
 for(int j=max(0,(int)y-2);j<=min(83,(int)y+2);j++){
 double w=exp(-.42*((x-i)*(x-i)+(y-j)*(y-j)));
 n+=w;val+=w*grid[i][j][axis];}
 return val/max(.001,n);}
 static double seam(int f,double y){
 if(f<62)return 58-13*clamp((y-127)/35.);
 return 54-12*clamp((y-141)/23.);}
 static int left(BufferedImage a){int x=130;for(int y=70;y<186;y++)x=min(x,edges(a,y)[0]);return x-130;} static double[] params={93.25,102.35,75.0,131.7,.701,9.5,95.827,105.857,78.488,134.754,.37603,8.08}; static double taper=.68; static void limb(BufferedImage sheet,BufferedImage src,BufferedImage dst,double[] c,int f){ boolean first=f==60;
 double elbow=first?params[0]:params[6],ey=first?params[1]:params[7],wx=first?params[2]:params[8],wy=first?params[3]:params[9];
 for(int y=95;y<220;y++)for(int x=2;x<88;x++){
 double h=(y-c[1])*c[2],u=(x-c[0])*c[2]+130;
 if(h<89||u>111-12*clamp((h-94)/26.))continue;
 double sy=h<ey?604+(h-ey)*10.5:h<wy?604+(h-ey)*323/(wy-ey):927+(h-wy)*(first?12.0:11.1);
 double center=sy<604?423+(604-sy)*.40:sy<927?423-(sy-604)*209/323:214-(sy-927)*.55;
 double goal=h<ey?elbow+(ey-h)*(first?(100-elbow)/(ey-95):.63):h<wy?elbow+(wx-elbow)*(h-ey)/(wy-ey):wx-(h-wy)*(first?params[4]:params[10]);
 double ax=center+(u-goal)*(first?params[5]-.48*clamp((h-109)/6.)*clamp((132-h)/6.):params[11]+taper*clamp((h-wy)/7.));
 int art=0;
 for(int r=-2;r<=2;r++)for(int q=-2;q<=2;q++)art=mix(art,sample(sheet,ax+1.5*r,sy+1.9*q),1./((r+2)*5+q+3));
 if(ax>540&&sy>500||ax>420&&sy>800)art=-1;
 double w=clamp((h-95)/4.)*clamp((111-12*clamp((h-94)/26.)-u)/3.);
 dst.setRGB(x,y,mix(src.getRGB(x,y),art,w));}}
 static void correct()throws Exception{
 var sheet=ImageIO.read(root.resolve("sheet.png").toFile());var mark=ImageIO.read(new File("sheet.png"));
 var card=blank(960,800);var cg=card.createGraphics();
 var detail=blank(1960,520);var dg=detail.createGraphics();
 var panel=blank(1872,400);var pg=panel.createGraphics();pg.setColor(java.awt.Color.BLACK);
 var widths=new PrintWriter("width.csv");widths.println("frame,version,forearm,palm");var reach=new PrintWriter("reach.csv");reach.println("frame,v34Left,v35Left,v6Left");
 var footA=nativeArt(61);var footB=nativeArt(62); for(int f=57;f<=69;f++){
 String file="wave-0"+f+"-left45.png";boolean mid=f>=64&&f<=68;
 var src=mid?ImageIO.read(root.resolve("between/"+file).toFile()):nativeArt(f);
 var dst=blank(src.getWidth(),384);var g=dst.createGraphics();g.drawImage(src,0,0,null);g.dispose();
 var c=coords(src);
 if(f==60||f==61){
 limb(sheet,src,dst,c,f);}
 if(f==61){
 var n=nativeArt(62);var a=nativeArt(60);
 for(int y=115;y<193;y++)for(int x=86;x<125;x++){
 int color=src.getRGB(x,y),later=sample(n,96+(x-99.5)*347./332.,19+(y-32)*347./332.),prior=a.getRGB(x,y);
 double diff=0;
 for(int j=0;j<24;j+=8)diff+=abs((prior>>j&255)-(color>>j&255))-abs((prior>>j&255)-(later>>j&255));
 dst.setRGB(x,y,mix(color,later,.08+.24*clamp(diff/32)));}}

 if(f<60){
 double[] pt=new double[][]{{93,90,78,99},{94,94,81,105},{92,101,78,115}}[f-57];
 for(int y=50;y<190;y++)for(int x=0;x<src.getWidth();x++){
 double h=(y-c[1])*c[2],u=(x-c[0])*c[2]+130;
 for(int i=0;i<2;i++){
 double dx=u-pt[2*i],dy=h-pt[2*i+1],a=.61+.085*(f-57);
 double r=dx*cos(a)+dy*sin(a),t=-dx*sin(a)+dy*cos(a);
 double w=i==0?clamp(5.25-hypot(r,t*1.31)):clamp(5.75-abs(r))*clamp(2.65-abs(t));
 if(w<=0)continue;
 double ax=i==0?805+dx*9:490+9*r-8*t,ay=i==0?492+dy*12:875+6*r+11*t;
 int ink=0;
 for(int j=-2;j<=2;j++)for(int k=-2;k<=2;k++)ink=mix(ink,sample(mark,ax+j*2,ay+k*2),1./((j+2)*5+k+3));
 dst.setRGB(x,y,mix(src.getRGB(x,y),ink,w));}}}
  File out=new File((mid?"between/":"keys/")+file);
 if(f<=63)ImageIO.write(dst,"png",out);
 var norm=f<=63?fit(out,320):mid?fit(root.resolve("between/"+file).toFile(),320):get("wave-069",v);
 pg.drawImage(norm,(f-57)*144,0,(f-56)*144,352,40,0,171,320,null);pg.drawString("F"+f,(f-57)*144+68,372);
 if(f>63)continue;
 var before=get("wave-0"+f,v);
 var ref=fit(root.resolve("../../trio-key-art-v6/full/"+file).toFile(),0);
 reach.println(f+","+left(before)+","+left(norm)+","+left(ref));
 for(int j=0;j<2;j++){
 var pic=j==0?before:norm;
 if(f>=60){
 double[] p=new double[][]{{93,102,75,132,62,150},{95,106,79,135,71,154},{101,109,80,142,66,162},{101,109,80,142,66,162}}[f-60];
 widths.print(f+","+(34+j));
 for(int z=0;z<=2;z+=2){
 double dx=p[z+2]-p[z],dy=p[z+3]-p[z+1],len=hypot(dx,dy),total=0;
 for(int i=0;i<9;i++){
 double t=.3+i*.05;
 for(double m=-13;m<13;m+=.125){
 double x=p[z]+t*dx+dy*m/len,y=p[z+1]+t*dy-dx*m/len;
 if(ink(sample(pic,x,y)|0xff000000))total+=.125;}}
 widths.printf(",%.2f",total/9);}
 widths.println();}
 int u=(f-57)*280;dg.drawImage(pic,u,j*260,u+280,j*260+260,14,55,154,185,null);
 u=(f-60)*240;cg.drawImage(pic,u,j*400,u+240,j*400+400,85,190,163,320,null);}}
 widths.close();reach.close();pg.dispose();ImageIO.write(panel,"png",new File("sequence.png"));
 cg.dispose();dg.dispose();ImageIO.write(card,"png",new File("ankles.png"));ImageIO.write(detail,"png",new File("palms-detail.png"));}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 String name="keys/wave-048-left45.png";correct();
 Files.writeString(Path.of("selection.csv"),"pose,view,cell,method\nwave-057,left45,,marks\nwave-058,left45,,marks\nwave-059,left45,,marks\nwave-060,left45,,arm\nwave-061,left45,,arm\n");
 var legs=new PrintWriter("legs.csv");legs.println("version,endFrame,thigh,knee,shin,ankle,foot,outlineChanges,total");var zones=new PrintWriter("zones.csv");zones.println("version,endFrame,raisedArmChanges,torsoChanges,restArmChanges,totalPixels");var out=new PrintWriter("swing.csv");out.println("frame,version,skinX,skinY,axis,area");var card=blank(1100,640);var g=card.createGraphics();
 for(int j=0;j<2;j++){
 int[] prev=null;
 for(int i=0;i<5;i++){
 var a=(i>=0&&i<=4)&&j==1?fit(new File(name.replace("048","0"+((59+i)))),320):get("wave-0"+((59+i)),v);swing(a,i,j,out);var m=measure(a);
 int count=0,diffH=0;if(prev!=null)for(int q=0;q<55*W;q++)if(m[q]>1||prev[q]>1){count++;if(m[q]!=prev[q])diffH++;} System.out.printf("H%.2f ",100.*diffH/max(1,count));int n=0,k=0;if(prev!=null)for(int q=55*W;q<181*W;q++)if(m[q]>1||prev[q]>1){n++;if(m[q]!=prev[q])k++;}
 if(prev!=null){
 int[] diff=new int[5];int footN=0,outer=0;
 for(int q=181*W;q<320*W;q++)if(m[q]>1||prev[q]>1){
 footN++;int y=q/W;
 if((m[q]>1)!=(prev[q]>1))outer++;
 if(m[q]!=prev[q])diff[y<207?0:y<226?1:y<288?2:y<300?3:4]++;}
 legs.printf("%d,%d,%d,%d,%d,%d,%d,%d,%d%n",34+j,(59+i),diff[0],diff[1],diff[2],diff[3],diff[4],outer,footN);
 int[] counts=new int[3];for(int q=55*W;q<181*W;q++)if((m[q]>1||prev[q]>1)&&m[q]!=prev[q])counts[q%W<106?0:q%W<150?1:2]++;
 zones.printf("%d,%d,%d,%d,%d,%d%n",34+j,(59+i),counts[0],counts[1],counts[2],n);}
 System.out.printf("%.2f ",100.*k/max(1,n));prev=m;
 g.drawImage(a,220*i,320*j,220*i+220,320*j+320,0,0,220,320,null);
 }System.out.println();}
 ImageIO.write(card,"png",new File("compare.png"));out.close();zones.close();legs.close();}}
