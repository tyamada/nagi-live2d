import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import static java.lang.Math.*;
class Check{
 static double[] at(Film.Part p,int x,int y){
 for(int n=0;n<p.tri.length;n+=3){
 int a=p.tri[n]*2,b=p.tri[n+1]*2,c=p.tri[n+2]*2;
 float[] u=p.uv;
 double dx=u[b]-u[a],dy=u[b+1]-u[a+1],ex=u[c]-u[a],ey=u[c+1]-u[a+1],d=dx*ey-dy*ex;
 double s=((x-u[a])*ey-(y-u[a+1])*ex)/d,t=((y-u[a+1])*dx-(x-u[a])*dy)/d;
 if(s>=0&&t>=0&&s+t<=1){double[] q=new double[2];for(int i=0;i<2;i++)q[i]=(1-s-t)*p.pos[a+i]+s*p.pos[b+i]+t*p.pos[c+i];return q;}
 }throw new Error(x+" "+y);}
 static int edge(BufferedImage im,int y,int dir,boolean skin){
 int[] xs=new int[5];
 for(int j=-2;j<=2;j++)for(int i=0;i<im.getWidth();i++){
 int x=dir<0?i:im.getWidth()-1-i;
 int c=im.getRGB(x,y+j),r=c>>16&255,g=c>>8&255,b=c&255;
 if((c>>>24)>180&&(!skin||r>168&&r-g>14&&g>105&&g-b<50)){xs[j+2]=x;break;}
 }Arrays.sort(xs);return xs[2];}
 public static void main(String[] args)throws Exception{
 Path dev=Path.of(args[0]),src=Path.of(args[1]);
 var sheet=new BufferedImage(1160,780,1);var g=sheet.createGraphics();g.setColor(new Color(0x152132));g.fillRect(0,0,1160,780);
 g.setFont(new Font("SansSerif",1,18));g.setColor(Color.white);
 String[] titles={"BODY v47 / profile","FACE v19 / guide","FACE v19 / turned","ImageGen v6 / front"};
 for(int i=0;i<4;i++)g.drawString(titles[i],20+i*286,32);
 int[] colors={0x008379,0x8549c4,0xd02742,0x2154cb};
 int[] yy={120,166,194,224};
 String[] labels={"forehead","brow","eye","nose"};
 try(var marks=new PrintWriter("landmarks.csv");var report=new PrintWriter("mesh.csv");var profile=new PrintWriter("profile.csv")){
 marks.println("edition,frame,id,opacity,dx,dy");
 report.println("edition,frame,angle,x,y,dx,dy");profile.println("view,level,cropY,skinX,forwardPxRelativeToEye");
 for(String sub:new String[]{"full","free"}){
 Path root=sub.equals("full")?src:src.resolve("free");
 Film.bin=new DataInputStream(new BufferedInputStream(Files.newInputStream(root.resolve("motion.bin"))));
 Film.atlas=ImageIO.read(root.resolve("atlas.png").toFile());
 var parts=new ArrayList<Film.Part>();for(String r:Files.readAllLines(root.resolve("mesh.csv")).subList(1,Files.readAllLines(root.resolve("mesh.csv")).size()))parts.add(new Film.Part(r));
 var face=parts.stream().filter(p->p.id.equals("FillForehead")).findFirst().get();
 var controls=Files.readAllLines(root.resolve("controls.csv"));
 for(int f=0;f<97;f++){
 for(var p:parts)p.read(f==0);
 for(var p:parts)if(p.id.matches("[LR]_(Pupil|Brow)|Nose(Light|Shade)")){
 double dx=0,dy=0;
 for(int i=0;i<p.pos.length;i+=2){dx+=p.pos[i]-p.uv[i];dy+=p.pos[i+1]-p.uv[i+1];}
 marks.printf(Locale.ROOT,"%s,%d,%s,%.3f,%.4f,%.4f%n",sub,f,p.id,p.op,dx*2/p.pos.length,dy*2/p.pos.length);
 }
 for(int x:new int[]{220,260,300})for(int y:yy){var a=at(face,x,y);report.printf(Locale.ROOT,"%s,%d,%s,%d,%d,%.4f,%.4f%n",sub,f,controls.get(f+1).split(",")[1],x,y,a[0]-x,a[1]-y);}
 if(!sub.equals("full")||f!=24&&f!=72)continue;
 int row=f==24?0:1,dir=row==0?-1:1,y0=50+row*345;
 String view=row==0?"left90":"right90";
 var ref=ImageIO.read(dev.resolve("base-body-v1/idle-v1/"+view+".png").toFile()).getSubimage(346,50,300,300);
 var model=new BufferedImage(520,462,2);
 for(int i=parts.size()-1;i>=1;i--)parts.get(i).paint(model);
 var film=ImageIO.read(root.resolve("turn-0"+f+".png").toFile());
 g.drawImage(ref,14,y0,280,280,null);
 for(int z:new int[]{300,586})g.drawImage(model,z,y0,z+280,y0+280,120,50,400,330,null);
 g.drawImage(film,872,y0+10,1152,y0+260,674,94,1234,594,null);
 int[] pos=row==0?new int[]{103,146,178,202}:new int[]{96,139,169,194};
 g.setColor(Color.WHITE);g.drawString("F"+f+"   "+controls.get(f+1).split(",")[1]+" deg",314,y0+270);
 for(int j=0;j<4;j++){
 int y=pos[j],x=edge(ref,y,dir,true);
 profile.println(view+","+labels[j]+","+y+","+x+","+dir*(x-edge(ref,pos[2],dir,true)));
 g.setColor(new Color(colors[j]));g.fillOval(14+(int)(x*280./300)-4,y0+(int)(y*280./300)-4,8,8);
 for(int h:new int[]{220,260,300}){
 var q=at(face,h,yy[j]);int tx=180+(int)round(q[0]),ty=y0-50+(int)round(q[1]);
 if(j!=0){var prev=at(face,h,yy[j-1]);g.drawLine(180+(int)round(prev[0]),y0-50+(int)round(prev[1]),tx,ty);}
 g.fillOval(tx-4,ty-4,8,8);}
 g.setColor(Color.WHITE);g.drawString(labels[j],43+139*j,y0+312);g.setColor(new Color(colors[j]));g.fillOval(21+139*j,y0+300,13,13);
 }
 }
 Film.bin.close();
 }
 }
 g.dispose();ImageIO.write(sheet,"png",new File("check.png"));
 }
}
