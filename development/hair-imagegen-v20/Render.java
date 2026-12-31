import java.nio.file.*;import java.io.*;import javax.imageio.*;import java.awt.image.*;
import static java.lang.Math.*;
class Render extends Trace{
 static double fall(double t){t=max(0,min(1,t));return 1-t*t*(3-2*t);}
 static int mix(int a,int b,double t){
 int c=0;for(int s=0;s<24;s+=8)c|=(int)round((a>>s&255)*(1-t)+(b>>s&255)*t)<<s;return c;}
 static void patch(BufferedImage a)throws Exception{
 var t=ImageIO.read(new File("temple.png"));var z=blank(110,101);var g=z.createGraphics();g.drawImage(t.getScaledInstance(110,101,java.awt.Image.SCALE_AREA_AVERAGING),0,0,null);g.dispose();
 for(int y=39;y<114;y++)for(int x=99;x<138;x++){
 double w=fall((x-128)/9.)*fall((52-y)/13.)*fall((y-102)/11.);
 if(y>=88&&x<127)w=1;if(w>0)a.setRGB(x,y,mix(a.getRGB(x,y),z.getRGB(x-93-(int)round(6*(1-fall((y-86)/22.))),y-31),w));}}
 public static void main(String[] args)throws Exception{
 var d=Path.of(args[0]);var old=d.resolve("hair-imagegen-v19");var rows=Files.readAllLines(old.resolve("manifest.csv"));var stats=Files.readAllLines(old.resolve("images.csv"));
 var out=new PrintWriter("delta.csv");out.println("id,pose,view,part,dxBefore,dxAfter,shiftNative,width,height,top,bottom,left,right,pixels");
 var sheet=blank(1200,720);var g=sheet.createGraphics();int n=0;
 for(String motion:new String[]{"mouth","wave","explain"})for(int i=1;i<rows.size();i++){
 var r=rows.get(i).split(",");String p=r[2],v=r[3];if(!p.startsWith(motion))continue;
 int f=Integer.parseInt(p.substring(p.length()-3));int dx=Integer.parseInt(stats.get(i).split(",")[3]);
 boolean active=switch(motion){case "mouth"->(v.equals("left90")||v.equals("right90"))&&f>=13&&f<=36;
 case "wave"->v.equals("left135")&&f>=30&&f<=41;
 default->v.equals("right90")&&f>=35&&f<=64;};
 if(!active||dx==0&&i!=206)continue;
 File src=resolve(d,r[4]);var a=ImageIO.read(src);int h=a.getHeight(),w=a.getWidth(),t=h,b=0;
 for(int y=0;y<h;y++)if(profileNative(a,y)[1]>=0){t=min(t,y);b=y;}
 if(i==206)patch(a);
 double scale=(b-t+1)/320.;int delta=(int)round(-dx*scale);int pad=abs(delta)+2;
 var z=blank(w+pad*2,h);
 for(int y=0;y<h;y++){
 double offset=delta*(motion.equals("mouth")?fall(((y-t)/scale-33)/24.):fall(((y-t)/scale-42)/66.));int k=(int)floor(offset);double m=offset-k;
 for(int x=0;x<w;x++)z.setRGB(x+pad+k,y,mix(a.getRGB(x,y),x==0?-1:a.getRGB(x-1,y),m));}
 int l=z.getWidth(),rr=0,c=0;
 for(int y=0;y<h;y++)for(int x=0;x<z.getWidth();x++)if(ink(z.getRGB(x,y))){l=min(l,x);rr=max(rr,x);c++;}
 File dst=new File(i+".png");ImageIO.write(z,"png",dst);var before=fit(src,320);var after=fit(dst,320);
 int residual=center(after)-center(before)+dx;
 out.println(i+","+p+","+v+","+r[1]+","+dx+","+residual+","+delta+","+z.getWidth()+","+h+","+t+","+(h-b-1)+","+l+","+(z.getWidth()-1-rr)+","+c);
 if(java.util.Set.of(2953,2954,2955,2956,206,270,304,493,2201,2204,2235,2236).contains(i)){
 int x=n%4*300,y=n/4*240;
 for(var pic:new BufferedImage[]{before,after}){g.drawImage(pic,x,y,x+150,y+220,79,0,181,150,null);x+=150;}
 g.drawString(p+" "+v+" "+r[1]+"  "+dx+" > "+residual,x-290,y+235);n++;}
 }
 out.close();g.dispose();ImageIO.write(sheet,"png",new File("compare.png"));}
 static int[] profileNative(BufferedImage a,int y){for(int x=0;x<a.getWidth();x++)if(ink(a.getRGB(x,y)))return new int[]{x,x};return new int[]{0,-1};}
}
