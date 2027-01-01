import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import javax.imageio.*;
import java.io.*;
class Overlay{
 static int n(String s){return (int)Math.round(Double.parseDouble(s));}
 public static void main(String[] a)throws Exception{
 var dir=Path.of(a.length>0?a[0]:"..","trio-temple-imagegen-v5");
 var edges=Files.readAllLines(Path.of("bands.csv"));var rows=Files.readAllLines(Path.of("projection.csv"));
 var files=Files.readAllLines(dir.resolve("manifest.csv"));
 Files.createDirectories(Path.of("overlays"));
 var panel=new BufferedImage(1200,1280,1);var pg=panel.createGraphics();
 pg.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 for(int i=0;i<16;i++){
 var v=files.get(i+1).split(",");
 var im=ImageIO.read(dir.resolve(v[4]).toFile());var g=im.createGraphics();
 g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
 for(String mode:new String[]{"hidden","edge","main"})for(String h:new String[]{"T1","T2"}){
 int[] x=new int[17],y=new int[17],w=new int[17];int count=0;
 for(String line:rows){
 var p=line.split(",");
 if(!p[0].equals(""+i)||!p[1].equals(h)||!p[2].equals(mode))continue;
 int j=n(p[3]);x[j]=n(p[4]);y[j]=n(p[5]);w[j]=n(p[7]);count++;
 }
 if(count==0)continue;if(count!=17)throw new Error();
 boolean solid=mode.equals("main");
 Color c=h.equals("T1")?new Color(255,202,44):new Color(143,255,151);
 if(solid||((i==13||i==14||i==15)&&h.equals("T2"))||((i==8||i==9||i==10||i==11)&&h.equals("T1"))||(i==1||i==7||i>=3 && i<=5) && !mode.equals("hidden")){
 g.setColor(new Color(255,255,255,250));g.setStroke(new BasicStroke(1.65f));
 if(i==2||i==6){
 int[] last=new int[2];int y0=-1;
 for(String line:Files.readAllLines(Path.of("profile.csv"))){
 var row=line.split(",");
 if(!row[0].equals(""+i))continue;
 int idx=n(row[2]),u=idx%2,xx=n(row[6]),yy=n(row[7]);
 if(idx>=2)g.drawLine(last[u],y0,xx,yy);
 last[u]=xx;if(u==1)y0=yy;
 }
 }
 int k=1+(2*i+(h.equals("T1")?0:1))*17;
 for(int d:new int[]{3,5})for(int j=1;j<17;j++){
 var l=edges.get(k+j-1).split(",");var b=edges.get(k+j).split(",");
 g.drawLine(n(l[d]),n(l[d+1]),n(b[d]),n(b[d+1]));
 }
 }
 for(int pass=0;pass<2;pass++){
 g.setColor(pass==0?new Color(17,35,55,solid?230:135):c);
 g.setStroke(solid?new BasicStroke(pass==0?4:2):new BasicStroke(pass==0?3:1,BasicStroke.CAP_BUTT,BasicStroke.JOIN_ROUND,1,new float[]{4,4},0));
 g.drawPolyline(x,y,17);
 }
 for(int j=0;j<=16;j+=solid?1:4){
 int r=j==0?5:j==16?4:2;
 g.setColor(new Color(21,35,53));g.fillOval(x[j]-r-1,y[j]-r-1,2*r+2,2*r+2);
 g.setColor(c);g.fillOval(x[j]-r,y[j]-r,2*r,2*r);
 }
 }
 g.dispose();ImageIO.write(im,"png",new File("overlays/"+Path.of(v[4]).getFileName()));
 int u=i%4*300,t=i/4*320;pg.drawImage(im,u,t,300,296,null);
 pg.setColor(new Color(22,36,55));pg.fillRect(u,t+296,300,24);pg.setColor(Color.WHITE);
 pg.setFont(new Font("SansSerif",1,13));pg.drawString((i<8?v[2]:v[1])+"     "+v[3]+" deg",u+10,t+313);
 }
 pg.dispose();ImageIO.write(panel,"png",new File("overview.png"));
 }
}
