import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.*;
import static java.lang.Math.*;
public class Extract {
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
 boolean[] foreign=new boolean[w*h];int[] me=groups.get(col);int stray=0,edge=0,unknown=0,lo=h,hi=-1;Set<Integer> others=new TreeSet<>();
 for(int y=0;y<h;y++)for(int x=0;x<w;x++){
 int c=a.getRGB(x,y);if(c!=s.getRGB(X+x,Y+y))throw new Exception("not original");
 int id=owner[X+x+y*W];if(id==0||id==me[2])continue;
 int j=0;while(j<8&&groups.get(j)[2]!=id)j++;
 if(j==8){unknown++;continue;}
 foreign[y*w+x]=true;stray++;others.add(j);if(x==0||x==w-1){edge++;lo=min(lo,y);hi=max(hi,y);}
 }
 for(int y=0;y<h;y++)for(int x=0;x<w;x++){
 boolean guard=false,near=false;
 for(int v=max(0,y-3);v<=min(h-1,y+3);v++)for(int u=max(0,x-3);u<=min(w-1,x+3);u++){
 near|=foreign[v*w+u];guard|=owner[X+u+v*W]==me[2]&&abs(v-y)<=1&&abs(u-x)<=1;}
 if(foreign[y*w+x]||near&&!guard)a.setRGB(x,y,0xffffffff);
 }
 return (me[0]-X)+","+(X+w-1-me[1])+","+stray+","+edge+","+lo+","+hi+","+others+","+unknown;
 }

 public static void main(String[] args)throws Exception{
 Path d=Path.of(args[0]),p=d.resolve("hair-imagegen-v17");
 var m=Files.readAllLines(p.resolve("manifest.csv"));
 for(String line:Files.readAllLines(d.resolve("hair-imagegen-v17-audit/audit.csv")).subList(1,41)){
 int id=Integer.parseInt(line.split(",")[0]);if(line.contains("fringe")&&line.contains("mouth")||id==17)continue;
 String[] a=m.get(id).split(",",-1);var im=read(p,a[4]);int w=im.getWidth(),h=im.getHeight();
 if(id==19){
 var src=read(Path.of("."),"source.png");
 var scaled=new BufferedImage(w,h,1);var g=scaled.createGraphics();g.drawImage(src.getScaledInstance(w,h,Image.SCALE_AREA_AVERAGING),0,0,null);g.dispose();
 for(int y=42;y<=62;y++)for(int x=74;x<=103;x++){
 int c=scaled.getRGB(x,y);
 if(Trace.color(c,2)>0&&!ink(im.getRGB(x,y))&&abs(x-89)>=8)im.setRGB(x,y,c);
 }
 }else{
 String res=measure(im,read(p,a[5]),a);
 if(!res.equals(String.join(",",Arrays.copyOfRange(line.split(","),7,15))))throw new Exception(line+" "+res);
 }
 int l=w,r=w,t=h,b=h,n=0;
 for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(ink(im.getRGB(x,y))){
 l=min(l,x);r=min(r,w-1-x);t=min(t,y);b=min(b,h-1-y);n++;}
 ImageIO.write(im,"png",Path.of(id+".png").toFile());
 System.out.println(id+","+t+","+b+","+l+","+r+","+n);
 }
 }
}
