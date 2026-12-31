import java.nio.file.*;import java.io.*;import javax.imageio.*;import java.awt.image.*;
import static java.lang.Math.*;
class Render extends Trace{
 static int mix(int a,int b,double t){int c=0;for(int s=0;s<24;s+=8)c|=(int)round((a>>s&255)*(1-t)+(b>>s&255)*t)<<s;return c;}
 static double ramp(double a){return min(1,max(0,a));}
 static BufferedImage longSide(File src,File body)throws Exception{
 var b=ImageIO.read(body);var a=fit(src,320);
 for(int y=0;y<122;y++)for(int x=90;x<178;x++){
 int c=a.getRGB(x,y);double w=ramp((55-y)/8.);
 if(y>=47&&x>127&&y<110){
 boolean near=false;
 for(int j=-1;j<=1;j++)for(int i=-1;i<=1;i++)if(color(a.getRGB(x+i,y+j),2)>0)near=true;
 if(near&&ink(c))w=max(w,color(c,2)>0||((c>>16&255)<115)?1:.35);
 }
 if(w>0)b.setRGB(x+9,y+16,mix(b.getRGB(x+9,y+16),c,w));}
 return b;}
 static BufferedImage shortSide(File src,int id)throws Exception{
 var a=ImageIO.read(src);var t=ImageIO.read(new File("temple.png"));
 int h=id==1654?51:id==1686?59:61;
 var z=blank(60,h);var g=z.createGraphics();g.drawImage(t.getScaledInstance(60,h,java.awt.Image.SCALE_AREA_AVERAGING),0,0,null);g.dispose();
 int x0=id==1718?23:id==1686?25:27;
 for(int y=23;y<67;y++)for(int x=63;x<81;x++){
 int u=x-x0,v=y-18;
 double w=ramp((y-(id==1686?27:34))/6.)*ramp((64-y)/4.);
 int col=z.getRGB(u,v);
 if(u<45||u>50||id!=1718&&x>=77||id==1718&&x>=76)continue;
 if(id!=1718&&y>56)continue;
 if(id!=1718&&color(col,1)==0&&u<47)continue;
 if(id==1718&&y<48)continue;
 if(id==1718)w*=ramp((y-48)/4.);
 if(w>0)a.setRGB(x,y,mix(a.getRGB(x,y),col,w));}
 return a;}
 public static void main(String[] args)throws Exception{
 var d=Path.of(args[0]);var old=d.resolve("hair-imagegen-v20");var rows=Files.readAllLines(old.resolve("manifest.csv"));var base=d.resolve("base-body-v1/imagegen-keys-v47");var bodies=Files.readAllLines(base.resolve("manifest.csv"));
 var out=new PrintWriter("delta.csv");out.println("id,pose,view,part,top,bottom,left,right,pixels");
 var sheet=blank(1000,840);var g=sheet.createGraphics();g.setColor(java.awt.Color.BLACK);
 stripes=new PrintWriter(OutputStream.nullOutputStream());var log=new PrintWriter(System.out,true);
 int n=0;for(int i:new int[]{1622,1654,1686,1718,1750,2235}){
 var r=rows.get(i).split(",");var src=old.resolve(r[4]).toFile();var body=base.resolve(bodies.get((i-1)/4+1).split(",")[2]).toFile();
 var target=src;
 if(i!=1622&&i!=1750){
 var a=i==2235?longSide(src,body):shortSide(src,i);
 int l=a.getWidth(),rr=0,t=a.getHeight(),b=0,c=0;
 for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)if(ink(a.getRGB(x,y))){l=min(l,x);rr=max(rr,x);t=min(t,y);b=max(b,y);c++;}
 out.println(i+","+r[2]+","+r[3]+","+r[1]+","+t+","+(a.getHeight()-1-b)+","+l+","+(a.getWidth()-1-rr)+","+c);
 target=new File(i+".png");ImageIO.write(a,"png",target);}
 var ref=fit(body,320);int j=0;
 for(var f:new File[]{src,target,body}){var z=fit(f,320);
 if(i==2235)g.drawImage(z,j*330,436,j*330+330,832,49,0,214,198,null);
 else if(j<2)g.drawImage(z,n*200,20+j*200,n*200+200,220+j*200,100,0,165,65,null);
 if(j==1){out(log,z,ref,ref,i==2235?2:1,false,new boolean[W*190]);log.println();}
 j++;}
 if(i!=2235)g.drawString(r[2],n*200+60,15);n++;}
 out.close();g.dispose();ImageIO.write(sheet,"png",new File("compare.png"));}}
