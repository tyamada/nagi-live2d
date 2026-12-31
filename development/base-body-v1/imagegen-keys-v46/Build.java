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
 for(int i=0;i<16;i++)hg.drawImage(fit(new File("between/wave-0"+(14+i)+"-right90.png"),0),i%6*156,i/6*192,156,192,null);
 hg.dispose();ImageIO.write(history,"png",new File("history.png"));ImageIO.write(pad,"png",new File(file));}
 static String v="left45";
 static void swing(BufferedImage a,int i,int j,PrintWriter out){
 int[] m=measure(a);double sx=0,sy=0,xx=0,yy=0,xy=0,n=0;
 for(int y=35;y<111;y++)for(int x=12;x<106;x++)if(m[y*W+x]==2){
 sx+=x;sy+=y;xx+=x*x;yy+=y*y;xy+=x*y;n++;}
 double deg=toDegrees(.5*atan2(2*(xy-sx*sy/n),xx-yy-(sx*sx-sy*sy)/n));
 out.printf("%d,%d,%.1f,%.1f,%.1f,%.0f%n",(46+i),45+j,sx/n-130,sy/n,deg,n);}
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
 static int left(BufferedImage a){int x=130;for(int y=70;y<186;y++)x=min(x,edges(a,y)[0]);return x-130;} static double a56=54,a57=54; static void correct()throws Exception{
 var tips=new PrintWriter("tips.csv");var hand=new PrintWriter("hand48.csv");hand.println("frame,source,xOffset,yFirst,leftmostY,yEnd");tips.println("frame,source,xFrom70,xFrom35,topmostLeftY,wristX,wristY,elbowX,elbowY,projectedLength,outerMeanAngle,outerAngularSpan");
 var markers=new PrintWriter("markers.csv");markers.println("frame,joint,oldClassDiff,newClassDiff,oldRGBDiff,newRGBDiff");var mark=ImageIO.read(new File("sheet.png"));
 var card=blank(960,800);var cg=card.createGraphics();
 var detail=blank(5040,520);var dg=detail.createGraphics();
 var panel=blank(3456,400);var pg=panel.createGraphics();pg.setColor(java.awt.Color.BLACK);
 var widths=new PrintWriter("width.csv");widths.println("frame,version,forearm,palm");var reach=new PrintWriter("reach.csv");reach.println("frame,v45Left,v46Left,v6Left");
 var footA=nativeArt(61);var footB=nativeArt(62); for(int f=46;f<=69;f++){
 String file="wave-0"+f+"-left45.png";boolean mid=f>=64&&f<=68;
 var src=mid?ImageIO.read(root.resolve("between/"+file).toFile()):nativeArt(f);
 var dst=blank(src.getWidth(),384);var g=dst.createGraphics();g.drawImage(src,0,0,null);g.dispose();
 var c=coords(src);
 if(f==47||f==49||f==50||f==56){
 var base=get("wave-0"+f,v);var prev=get("wave-0"+(f-1),v);var next=get("wave-0"+(f+1),v);
 double[][] grid=new double[50*50][2];
 for(int j=8;j<=32;j++)for(int i=9;i<=34;i++){
 double best=1e20;
 for(int a=-2;a<=2;a++)for(int b=-2;b<=2;b++){
 double cost=240*(a*a+b*b);
 for(int yy=j*6-6;yy<=j*6+6;yy++)for(int xx=i*6-6;xx<=i*6+6;xx++){
 int col=base.getRGB(xx+a,yy+b),l=prev.getRGB(xx,yy),r=next.getRGB(xx,yy);
 for(int z=0;z<24;z+=8){
 double dl=abs((col>>z&255)-(l>>z&255)),dr=abs((col>>z&255)-(r>>z&255));
 cost+=min(60,dl)*(f==47?.5:f==49?.49:f==50?.59:.37)+min(60,dr)*(f==47?.5:f==49?.51:f==50?.41:.63);}}
 if(cost<best){best=cost;grid[j*50+i]=new double[]{a,b};}}}
 for(int y=55;y<210;y++)for(int x=3;x<src.getWidth()-5;x++){
 double h=(y-c[1])*c[2],u=(x-c[0])*c[2]+130;
 double w=clamp((h-55)/12.)*clamp((177-h)/16.)*clamp((u-(f==56?81:76))/10.)*clamp((196-u)/12.);
 if(f==56)w*=clamp((hypot(u-97.6,h-92.25)-2)/6.);if(w<=0)continue;
 double dx=0,dy=0;
 int i=(int)(u/6),j=(int)(h/6);
 for(int a=i;a<=i+1;a++)for(int b=j;b<=j+1;b++){
 double k=(1-abs(u/6-a))*(1-abs(h/6-b));
 dx+=k*grid[b*50+a][0];dy+=k*grid[b*50+a][1];}
 dst.setRGB(x,y,cubic(src,x+.66*w*dx,y+.66*w*dy));}}
 if(f>=49&&f<=51){
 for(int y=42;y<138;y++)for(int x=2;x<60;x++){
 double h=(y-c[1])*c[2],u=(x-c[0])*c[2]+130;
 double a=clamp((100-u)/9.)*clamp((94-h)/14.)*clamp((h-35)/9.);
 double dy=f==51?2:f==50?2.5:1.8;
 if(a>0)dst.setRGB(x,y,cubic(src,x,y-dy*a));}}
 if(f==46){for(int y=35;y<110;y++)for(int x=4;x<52;x++){double h=(y-c[1])*c[2],u=(x-c[0])*c[2]+130;double a=clamp((115-u)/14.)*clamp((76-h)/24.)*clamp((h-20)/10.);if(a>0)dst.setRGB(x,y,cubic(src,x+4*a,y));}}if(f==47){
 for(int y=32;y<129;y++)for(int x=2;x<src.getWidth()-6;x++){
 double h=(y-c[1])*c[2],u=(x-c[0])*c[2]+130;
 double dx=u-97,dy=h-67;
 if(u>(h<40?111:116)||h<18||dy>7)continue;
 double ax=515+38*(dx-.19*dy),ay=1270+42*(dy+.43*dx);
 double band=ay-1270+.001*(ax-515)*(ax-515);
 if(abs(band)<110)ay-=.46*band*clamp((110-abs(band))/60.);
 int rgb=0;
 for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++){
 int m=sample(mark,ax+7*i,ay+6*j);
 for(int a=-13;a<=13;a+=6)for(int b=-13;b<=13;b+=6){
 int q=sample(mark,ax+7*i+a,ay+6*j+b);
 if((q&255)<100 && abs(band)>38)m=mix(m,q,.4);}
 rgb=mix(rgb,m,1./((i+3)*7+j+4));}
 double w=clamp((5-dy)/4.)*clamp((6+clamp((-dy-2)/7.)*15-dx)/2.);if(w>0)dst.setRGB(x,y,mix(dst.getRGB(x,y),rgb,w));}}
  File out=new File((mid?"between/":"keys/")+file);
 if(f<=63)ImageIO.write(dst,"png",out);
 var norm=f<=63?fit(out,320):mid?fit(root.resolve("between/"+file).toFile(),320):get("wave-069",v);
 pg.drawImage(norm,(f-46)*144,0,(f-45)*144,352,40,0,171,320,null);pg.drawString("F"+f,(f-46)*144+68,372);
 if(f>63)continue;
 var before=get("wave-0"+f,v);
 var ref=fit(root.resolve("../../trio-key-art-v6/full/"+file).toFile(),0);
 if(f==58){
 var plain=fit(root.resolve("../imagegen-keys-v"+(f==57?29:30)+"/keys/"+file).toFile(),320);
 var b0=measure(plain);var b1=measure(before);var b2=measure(norm);
 for(int j=0;j<2;j++){
 int px=j==0?(f==57?93:94):(f==57?78:81),py=j==0?(f==57?90:94):(f==57?99:105);
 int a=0,b=0,d=0,e=0;
 for(int y=py-7;y<=py+7;y++)for(int x=px-7;x<=px+7;x++){
 int q=y*W+x;if(b0[q]!=b1[q])a++;if(b0[q]!=b2[q])b++;
 for(int shift=0;shift<24;shift+=8){
 int z=plain.getRGB(x,y)>>shift&255;
 d+=abs(z-(before.getRGB(x,y)>>shift&255));e+=abs(z-(norm.getRGB(x,y)>>shift&255));}}
 markers.println(f+","+(j==0?"elbow":"wrist")+","+a+","+b+","+d+","+e);}}
 for(int j=0;j<3;j++){
 var z=j==0?before:j==1?norm:ref;
 if(f<=48){int l0=130,y1=0,end=f==48?(j==2?65:56):66;for(int y=20;y<end;y++)if(edges(z,y)[0]<l0){l0=edges(z,y)[0];y1=y;}hand.println(f+","+new String[]{"v45","v46","v6"}[j]+","+(l0-130)+",20,"+y1+","+(end-1));} int l=130,y0=0;for(int y=35;y<186;y++)if(edges(z,y)[0]<l){l=edges(z,y)[0];y0=y;}
 tips.printf("%d,%s,%d,%d,%d",f,new String[]{"v45","v46","v6"}[j],left(z),l-130,y0);
 if(f>=55&&f<=57&&j<2){
 double wx=f==55?83:f==56?80.8:77.5;
 double wy=f==55?87.5:f==56?92.5:97.5;
 double ex=f==55?98:f==56?97.6:93,ey=f==55?96:f==56?92.25:90;
 double lo=90,hi=-90,sum=0;int count=0;
 for(int y=52;y<124;y++)for(int x=45;x<wx-10;x++){
 double d=hypot(x-wx,y-wy);
 if(d<13||d>24||!ink(z.getRGB(x,y)))continue;
 double angle=toDegrees(atan2(y-wy,wx-x));lo=min(lo,angle);hi=max(hi,angle);sum+=angle;count++;}
 tips.printf(",%.1f,%.1f,%.1f,%.1f,%.2f,%.2f,%.2f",wx,wy,ex,ey,hypot(wx-ex,wy-ey),sum/count,hi-lo);
 }else tips.print(",,,,,,,"); tips.println();}
 reach.println(f+","+left(before)+","+left(norm)+","+left(ref));
 for(int j=0;j<2;j++){
 var pic=j==0?before:norm;
 if(f>=60){
 double[] p=new double[][]{{93,102,75,132,62,150},{95,106,79,135,71,154},{101,109,80,142,66,162},{101,109,80,142,66,162}}[f-60];
 widths.print(f+","+(45+j));
 for(int z=0;z<=2;z+=2){
 double dx=p[z+2]-p[z],dy=p[z+3]-p[z+1],len=hypot(dx,dy),total=0;
 for(int i=0;i<9;i++){
 double t=.3+i*.05;
 for(double m=-13;m<13;m+=.125){
 double x=p[z]+t*dx+dy*m/len,y=p[z+1]+t*dy-dx*m/len;
 if(ink(sample(pic,x,y)|0xff000000))total+=.125;}}
 widths.printf(",%.2f",total/9);}
 widths.println();}
 int u=(f-46)*280;dg.drawImage(pic,u,j*260,u+280,j*260+260,14,20,154,150,null);
 u=(f-60)*240;cg.drawImage(pic,u,j*400,u+240,j*400+400,85,190,163,320,null);}}
 hand.close();tips.close();markers.close();widths.close();reach.close();pg.dispose();ImageIO.write(panel,"png",new File("sequence.png"));
 cg.dispose();dg.dispose();ImageIO.write(card,"png",new File("ankles.png"));ImageIO.write(detail,"png",new File("palms-detail.png"));}
 public static void main(String[] args)throws Exception{
 root=Path.of(args[0]);rows=Files.readAllLines(root.resolve("manifest.csv"));new File("keys").mkdir();log=new PrintWriter(OutputStream.nullOutputStream());
 String name="keys/wave-048-left45.png";correct();
 Files.writeString(Path.of("selection.csv"),"pose,view,cell,method\nwave-046,left45,,reach\nwave-047,left45,,palm\nwave-049,left45,,align\nwave-050,left45,,align\nwave-051,left45,,height\nwave-056,left45,,alignment\n");
 var top=new PrintWriter("top.csv");top.println("version,endFrame,handChanges,headChanges,forearmChanges");var legs=new PrintWriter("legs.csv");legs.println("version,endFrame,thigh,knee,shin,ankle,foot,outlineChanges,total");var zones=new PrintWriter("zones.csv");zones.println("version,endFrame,raisedArmChanges,torsoChanges,restArmChanges,totalPixels");var out=new PrintWriter("swing.csv");out.println("frame,version,skinX,skinY,axis,area");var card=blank(3960,640);var g=card.createGraphics();
 for(int j=0;j<2;j++){
 int[] prev=null;
 for(int i=0;i<18;i++){
 var a=(i>=0&&i<=17)&&j==1?fit(new File(name.replace("048","0"+((46+i)))),320):get("wave-0"+((46+i)),v);swing(a,i,j,out);var m=measure(a);
 if(prev!=null){
 int handCount=0,headCount=0,fore=0;
 for(int q=0;q<181*W;q++)if((m[q]>1||prev[q]>1)&&m[q]!=prev[q]){
 if(q/W<55){if(q%W<114)handCount++;else headCount++;}
 if(q%W>=77&&q%W<=102&&q/W>=80&&q/W<=105)fore++;}
 top.println((45+j)+","+(46+i)+","+handCount+","+headCount+","+fore);}
 int count=0,diffH=0;if(prev!=null)for(int q=0;q<55*W;q++)if(m[q]>1||prev[q]>1){count++;if(m[q]!=prev[q])diffH++;} System.out.printf("H%.2f ",100.*diffH/max(1,count));int n=0,k=0;if(prev!=null)for(int q=55*W;q<181*W;q++)if(m[q]>1||prev[q]>1){n++;if(m[q]!=prev[q])k++;}
 if(prev!=null){
 int[] diff=new int[5];int footN=0,outer=0;
 for(int q=181*W;q<320*W;q++)if(m[q]>1||prev[q]>1){
 footN++;int y=q/W;
 if((m[q]>1)!=(prev[q]>1))outer++;
 if(m[q]!=prev[q])diff[y<207?0:y<226?1:y<288?2:y<300?3:4]++;}
 legs.printf("%d,%d,%d,%d,%d,%d,%d,%d,%d%n",45+j,(46+i),diff[0],diff[1],diff[2],diff[3],diff[4],outer,footN);
 int[] counts=new int[3];for(int q=55*W;q<181*W;q++)if((m[q]>1||prev[q]>1)&&m[q]!=prev[q])counts[q%W<106?0:q%W<150?1:2]++;
 zones.printf("%d,%d,%d,%d,%d,%d%n",45+j,(46+i),counts[0],counts[1],counts[2],n);}
 System.out.printf("%.2f ",100.*k/max(1,n));prev=m;
 g.drawImage(a,220*i,320*j,220*i+220,320*j+320,0,0,220,320,null);
 }System.out.println();}
 ImageIO.write(card,"png",new File("compare.png"));out.close();zones.close();legs.close();top.close();}}
