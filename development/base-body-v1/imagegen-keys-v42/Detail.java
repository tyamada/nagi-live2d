import java.io.*;
import java.nio.file.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Detail extends Inspect{
 public static void main(String[] args)throws Exception{
 ImageIO.setUseCache(false);var rows=Files.readAllLines(Path.of("manifest.csv"));
 var card=blank(540,150);var g=card.createGraphics();g.setColor(java.awt.Color.BLACK);int n=0;
 try(var o=new PrintWriter("regions.csv")){
 o.println("pose,view,tealX,purpleX,blueX,redX,eyeDarkX,eyeDarkN,lipRedN,handROI,armSkinAxis");
 log=new PrintWriter(OutputStream.nullOutputStream());
 for(int i=1;i<rows.size();i++){
 var r=rows.get(i).split(",",-1);var a=fit(resolve(args[0],r[2]),320);var m=measure(a);o.print(r[0]+","+r[1]);
 for(int id=3;id<=6;id++){int cnt=0,sum=0;for(int y=id<=4?166:54;y<(id<=4?207:95);y++)for(int x=0;x<W;x++)if(m[y*W+x]==id){cnt++;sum+=x-130;}o.print(","+(cnt<30?"":""+round(sum*10./cnt)/10.));}
 int ne=0,se=0,nl=0;double sx=0,sy=0,xx=0,xy=0,yy=0,b=0;
 int f=r[0].equals("idle")?0:Integer.parseInt(r[0].split("-")[1]);boolean wave=r[0].startsWith("wave");
 int cut=wave?(f<36?42:f<=37?53:f<=41?58:67):(f<19?50:f<=21?51:37);
 for(int y=0;y<190;y++)for(int x=0;x<W;x++){
 int c=a.getRGB(x,y),R=c>>16&255,G=c>>8&255,B=c&255;
 if(y>=22&&y<=32&&R+G+B<390){ne++;se+=x-130;}
 if(y>=33&&y<44&&R>G+50&&G<130&&B>G-15)nl++;
 if(x<130-cut&&y>42&&m[y*W+x]==2){b++;sx+=x-130;sy+=y;xx+=(x-130)*(x-130);xy+=(x-130)*y;yy+=y*y;}}
 o.print(","+(ne>0?""+round(se*10./ne)/10:"")+","+ne+","+nl+",");
 if(r[1].equals("front")&&(wave||r[0].startsWith("explain"))&&f>=24&&f<=26&&!wave){
 int x=n%5*180,y=n/5*150;n++;g.drawImage(a,x,y+14,x+180,y+150,18,40,138,180,null);g.drawString(r[0],x,y+12);
 o.printf("%.1f:%.1f,%.1f",sx/b,sy/b,toDegrees(.5*atan2(2*(xy-sx*sy/b),xx-yy-(sx*sx-sy*sy)/b)));
 }else o.print(",");o.println();
 }}ImageIO.write(card,"png",new File("hands.png"));}}
