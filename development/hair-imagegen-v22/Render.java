import java.nio.file.*;import java.io.*;import javax.imageio.*;import java.awt.image.*;
import static java.lang.Math.*;
class Render extends Trace{
 static int mix(int a,int b,double t){int c=0;for(int s=0;s<24;s+=8)c|=(int)round((a>>s&255)*(1-t)+(b>>s&255)*t)<<s;return c;}
 static double ramp(double a){return min(1,max(0,a));}
 static BufferedImage art;static int adj,dh;static double strength=1;
 static BufferedImage render(BufferedImage a,int i){
 boolean right=i==1686||i==1718;
 int h=switch(i){case 1646->43;case 1678->50;case 1710->54;case 1686->54;default->56;};
 int mid=switch(i){case 1646->63;case 1678->66;case 1710->60;case 1686->72;default->72;};
 switch(i){
 case 1646 -> {adj=2;dh=1;strength=.5;}
 case 1678 -> {adj=1;dh=2;strength=.5;}
 case 1710 -> {adj=-1;dh=-1;strength=.75;}
 case 1686 -> {adj=0;dh=-1;strength=.75;}
 case 1718 -> {adj=-1;dh=-2;strength=.75;}}
 mid+=adj;h+=dh;int w=67;var z=blank(w,h);var g=z.createGraphics();g.drawImage(art.getScaledInstance(w,h,java.awt.Image.SCALE_AREA_AVERAGING),0,0,null);g.dispose();
 for(int y=24;y<min(63,h+19);y++)for(int x=mid-6;x<=mid+6;x++){
 int u=12+(right?mid-x:x-mid),v=y-19;
 int c=z.getRGB(u,v);int b=a.getRGB(x,y);
 double t=ramp((y-25)/6.)*ramp((h*.75+20-y)/3.);
 if(color(c,1)==0){if(y<41||u<10||u>15)continue;t*=.48;}
 if(right)t*=ramp((55-y)/7.);
 if(i==1646)t*=ramp((y-36)/6.);
 if(i==1678)t*=ramp((y-30)/8.);
 if(i==1718)t*=.82;
 if(i==1710)t*=ramp((y-36)/7.);
 if(t>0&&color(c,1)>0)c=mix(c,0xd87831,.37);if(t>0)a.setRGB(x,y,mix(b,c,t*strength));}
 return a;}
 public static void main(String[] args)throws Exception{
 var d=Path.of(args[0]);var old=d.resolve("hair-imagegen-v21");var rows=Files.readAllLines(old.resolve("manifest.csv"));var base=d.resolve("base-body-v1/imagegen-keys-v47");var bodies=Files.readAllLines(base.resolve("manifest.csv"));
 art=ImageIO.read(new File("temple.png"));var out=new PrintWriter("delta.csv");out.println("id,pose,view,part,top,bottom,left,right,pixels");
 var sheet=blank(1000,1100);var g=sheet.createGraphics();g.setColor(java.awt.Color.BLACK);
 stripes=new PrintWriter(OutputStream.nullOutputStream());var log=new PrintWriter(System.out,true);
 int n=0;for(int i:new int[]{1614,1646,1678,1710,1742,1622,1654,1686,1718,1750}){
 var r=rows.get(i).split(",");var src=old.resolve(r[4]).toFile();var body=base.resolve(bodies.get((i-1)/4+1).split(",")[2]).toFile();
 var target=src;
 if(java.util.Set.of(1646,1678,1710,1686,1718).contains(i)){
 var a=render(ImageIO.read(src),i);
 int l=a.getWidth(),rr=0,t=a.getHeight(),b=0,c=0;
 for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)if(ink(a.getRGB(x,y))){l=min(l,x);rr=max(rr,x);t=min(t,y);b=max(b,y);c++;}
 out.println(i+","+r[2]+","+r[3]+","+r[1]+","+t+","+(a.getHeight()-1-b)+","+l+","+(a.getWidth()-1-rr)+","+c);
 target=new File(i+".png");ImageIO.write(a,"png",target);}
 var ref=fit(body,320);int j=0;
 for(var f:new File[]{src,target,body}){var z=fit(f,320);
 int x=n%5*200,y=n/5*550+25+j*174;
 g.drawImage(z,x,y,x+200,y+174,97,0,163,57,null);
 if(j==1){out(log,z,ref,ref,1,false,new boolean[W*190]);log.println();}
 j++;}
 g.drawString(r[3]+"  "+r[2],n%5*200+40,n/5*550+17);n++;}
 out.close();g.dispose();ImageIO.write(sheet,"png",new File("compare.png"));}}
