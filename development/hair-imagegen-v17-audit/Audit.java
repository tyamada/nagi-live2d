import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.*;
import static java.lang.Math.*;
public class Audit {
 static boolean ink(int c){return ((c>>16&255)+(c>>8&255)+(c&255))<698;}
 static int num(String[] a,int i){return Integer.parseInt(a[i]);}
 static BufferedImage read(Path p,String f)throws Exception{return ImageIO.read(p.resolve(f).toFile());}
 static void place(Graphics2D g,BufferedImage im,int x,int y,int w,int h){
 double sc=min((double)w/im.getWidth(),(double)h/im.getHeight());int W=(int)(im.getWidth()*sc),H=(int)(im.getHeight()*sc);
 g.drawImage(im,x+(w-W)/2,y+(h-H)/2,W,H,null);}
 static String measure(BufferedImage a,BufferedImage s,String[] m)throws Exception{
 int X=num(m,9),Y=num(m,10),w=a.getWidth(),h=a.getHeight(),W=s.getWidth();
 int[] owner=new int[W*h],q=new int[W*h];ArrayList<int[]> groups=new ArrayList<>();
 for(int i=0;i<W*h;i++){
 if(owner[i]!=0||!ink(s.getRGB(i%W,i/W+Y)))continue;
 int l=W,r=0,t=h,b=0,n=1;q[0]=i;owner[i]=i+1;
 for(int j=0;j<n;j++){
 int u=q[j],x=u%W,y=u/W;l=min(l,x);r=max(r,x);t=min(t,y);b=max(b,y);
 for(int d:new int[]{1,-1,W,-W,W+1,W-1,1-W,-W-1}){
 int v=u+d;if(v>=0&&v<W*h&&abs(x-v%W)<=1&&owner[v]==0&&ink(s.getRGB(v%W,v/W+Y))){owner[v]=i+1;q[n++]=v;}}}
 if(n>600&&b-t>h*.55)groups.add(new int[]{l,r,i+1});
 }
 groups.sort(Comparator.comparingInt(z->z[0]+z[1]));
 int col=num(m,8);if(groups.size()!=8)return "groups="+groups.size();
 int[] me=groups.get(col);int stray=0,edge=0,unknown=0,lo=h,hi=-1;Set<Integer> others=new TreeSet<>();
 for(int y=0;y<h;y++)for(int x=0;x<w;x++){
 int c=a.getRGB(x,y);if(c!=s.getRGB(X+x,Y+y))throw new Exception("not original");
 int id=owner[X+x+y*W];if(id==0||id==me[2])continue;
 int j=0;while(j<8&&groups.get(j)[2]!=id)j++;
 if(j==8){unknown++;continue;}
 stray++;others.add(j);if(x==0||x==w-1){edge++;lo=min(lo,y);hi=max(hi,y);}
 }
 return (me[0]-X)+","+(X+w-1-me[1])+","+stray+","+edge+","+lo+","+hi+","+others+","+unknown;
 }
 public static void main(String[] args)throws Exception{
 Path d=Path.of(args[0]),p=d.resolve("hair-imagegen-v17"),b=d.resolve("base-body-v1/imagegen-keys-v1");
 var rows=Files.readAllLines(p.resolve("images.csv"));var m=Files.readAllLines(p.resolve("manifest.csv"));
 BufferedImage out=null;Graphics2D g=null;int z=0;
 for(int pass=0;pass<2;pass++)for(int i=1;i<rows.size();i++){
 var r=rows.get(i).split(",",-1);if(r[30].isEmpty()||r[11].equals("0")!=(pass==0))continue;
 var a=m.get(i).split(",",-1);var hair=read(p,a[4]);var body=read(b,r[32]);
 if(z%10==0){out=new BufferedImage(1420,1250,1);g=out.createGraphics();g.setColor(Color.white);g.fillRect(0,0,1420,1250);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);}
 int x=z%2*710,y=z%10/2*250;
 g.setFont(new Font("SansSerif",1,15));g.setColor(Color.darkGray);g.drawString(i+"  "+r[0]+"  "+r[1]+"  "+r[2],x+12,y+16);
 g.setColor(Color.lightGray);g.drawRect(x,y,709,249);
 place(g,body,x+4,y+19,136,228);place(g,hair,x+144,y+19,136,228);
 if(pass==0){
 int top=0;
 while(top<hair.getHeight()){boolean found=false;for(int k=0;k<hair.getWidth();k++)if(ink(hair.getRGB(k,top)))found=true;if(found)break;top++;}
 int n=0;
 for(int yy=0;yy<top+(hair.getHeight()-top)*(i==19?40:19)/100;yy++)for(int xx=0;xx<hair.getWidth();xx++){
 int c=hair.getRGB(xx,yy),R=c>>16&255,G=c>>8&255,B=c&255;
 if(i==19?B-G>28&&B-R>6&&R+30>G:G-R>28&&B-R>5){n++;if(i==19)System.err.println(xx+" "+yy);}}
 System.out.println(i+","+n);
 for(int j=-1;j<=1;j++){var im=read(p,m.get(i+4*j).split(",")[4]);place(g,im.getSubimage(0,0,im.getWidth(),im.getHeight()*(i==19?60:i==17?32:24)/100),x+280+(j+1)*142,y+20,140,227);}
 }else{
 var sheet=read(p,a[5]);int X=num(a,9),Y=num(a,10),w=hair.getWidth(),h=hair.getHeight();
 System.out.println(i+","+measure(hair,sheet,a));
 int u=X+(num(a,15)==0?0:w),L=max(0,u-215),R=min(sheet.getWidth(),u+215);
 int t=max(0,min(h-225,Integer.parseInt(measure(hair,sheet,a).split(",")[4])-92));g.drawImage(sheet.getSubimage(L,Y+t,R-L,225),x+280,y+20,null);
 g.setColor(Color.red);g.drawLine(x+280+u-L,y+20,x+280+u-L,y+27);g.drawLine(x+280+u-L,y+237,x+280+u-L,y+244);
 }
 if(++z%10==0){g.dispose();ImageIO.write(out,"png",Path.of("panel"+(z/10)+".png").toFile());}
 }if(z!=40)throw new Exception("count "+z);
 }}
