import java.awt.*;import java.awt.image.*;import javax.imageio.*;import java.io.*;import java.nio.file.*;import java.util.*;
class Heads{
 static int col(BufferedImage a,int x,int y){int c=a.getRGB(x,y);return (c>>>24)<128?0xffffff:c&0xffffff;}
 static int edge(BufferedImage a,int s){
 for(int y=s==1?0:a.getHeight()-1;y>=0&&y<a.getHeight();y+=s){
 int n=0;for(int x=0;x<a.getWidth();x++)if((col(a,x,y)>>16)<144)n++;
 if(n>a.getWidth()*.018)return y;
 }return -1;}
 public static void main(String[] args)throws Exception{
 var ids=Files.readAllLines(Path.of("input.txt")).stream().map(l->l.split(" ")[0]).toList();
 var picks=Arrays.asList("wave-041","explain-023","shift-050","bow-040","turn-024","mouth-020");
 var out=new BufferedImage(1320,6*380,1);var g=out.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 g.setFont(new Font("Meiryo",1,18));
 try(var w=new PrintWriter("head.csv")){
 w.println("id,guide,scope,source,top,foot,headX,headWidth,blueCenter720");
 for(String l:Files.readAllLines(Path.of(args[0],"mapping.csv"))){
 var b=l.split(",");if(!b[3].equals("front"))continue;
 String id=b[0]+String.format("-%03d",Integer.valueOf(b[1]));
 int idx=ids.indexOf(id),j=picks.indexOf(id);
 boolean crop=id.startsWith("mouth")||id.matches("turn-(012|023|072)");
 for(int i=0;i<3;i++){
 var im=ImageIO.read((i==0?Path.of(args[0],b[5]):Path.of(i==1?"../../front":"front",id+".png")).toFile());
 int t=edge(im,1),f=edge(im,-1),m=im.getWidth(),r=0;
 for(int y=t;y<t+(f-t)*(crop&&i==0?.23:.095);y++)for(int x=0;x<im.getWidth();x++)if((col(im,x,y)>>16)<125){m=Math.min(m,x);r=Math.max(r,x);}
 double cnt=0,sum=0;
 for(int y=t+(int)((f-t)*.175);!crop&&y<t+(f-t)*.40;y++)for(int x=Math.max(0,(m+r)/2-(f-t)/12);x<Math.min(im.getWidth(),(m+r)/2+(f-t)/12);x++){
 int c=col(im,x,y),red=c>>16,green=c>>8&255,blue=c&255;
 if(blue-red>29&&green-red>21&&red<111&&green>59&&blue<178&&Math.abs(green-blue)<55){cnt++;sum+=(y-t)*720./(f-t);}
 }
 w.printf("%s,%s,%s,%s,%d,%d,%d,%d,%s%n",id,b[7],crop?"crop":"body",new String[]{"art","before","aligned"}[i],t,f,(m+r)/2,r-m+1,cnt>15?Double.toString(sum/cnt):"");
 if(j<0)continue;
 int X=440*i,Y=380*j;double sc=crop?194./(r-m+1):1440./(f-t);
 g.setClip(X,Y,440,380);g.setColor(Color.white);g.fillRect(X,Y,440,380);
 g.drawImage(im,X+220-(int)Math.round(sc*(m+r)/2),Y+35-(int)Math.round(t*sc),(int)Math.round(sc*im.getWidth()),(int)Math.round(sc*im.getHeight()),null);
 g.setColor(new Color(0x1b3248));g.fillRect(X,Y,440,29);g.setColor(Color.white);
 g.setFont(new Font("Meiryo",1,18));g.drawString(new String[]{"ART","before","aligned"}[i]+"   "+id+"   ref F"+b[7]+"   "+(crop?"width":"height"),X+12,Y+22);
 for(int k=0;k<=160;k+=10){g.setColor(new Color(0,150,160,85));g.drawLine(X,Y+35+2*k,X+439,Y+35+2*k);g.setColor(Color.darkGray);g.setFont(new Font("Meiryo",1,14));g.drawString(""+k,X+5,Y+40+2*k);}
 }
 }}
 g.dispose();ImageIO.write(out,"png",new File("heads.png"));
 }}
