import java.io.*;import java.nio.file.*;import java.awt.*;import java.awt.image.*;import javax.imageio.*;import java.util.*;
class Separate{
 static BufferedImage img(Path p)throws Exception{return ImageIO.read(p.toFile());}
 static int[] span(BufferedImage b,int y,int mode){
 int l=992,r=-1;for(int x=200;x<800;x++){int c=b.getRGB(x,y),red=c>>16&255,blue=c&255;
 if((c>>>24)<=185)continue;
 if(mode==1&&(red<133||blue<143||red-blue>18))continue;
 if(mode==2&&(red>99||blue-red<6||blue>135||y>720))continue;
 l=Math.min(x,l);r=x;}return new int[]{l,r};}
 static void mark(Graphics2D g,int y,int[] v,int col){g.setColor(new Color(col));for(int x:v)if(x>=0&&x<992)g.fillRect(x-2,y,4,1);}
 public static void main(String[] args)throws Exception{
 Path root=Path.of(args[0]),d=root.resolve("uniform-model-v15"),o=Path.of(args[1]);var refs=Files.readAllLines(d.resolve("README.md")).stream().filter(l->l.contains("[参照]")).map(l->l.split("\\]\\(")[1].split("\\)")[0]).toList();
 var panel=new BufferedImage(1920,1160,1);var p=panel.createGraphics();p.setColor(new Color(0xf3f5fa));p.fillRect(0,0,1920,1160);p.setFont(new Font("SansSerif",1,20));
 var csv=new StringBuilder("view,y,lightL,lightR,darkL,darkR,shirt14L,shirt14R,shirt15L,shirt15R\n");
 int i=0;var isolated=Files.readAllLines(o.resolve("side15.csv"));
 for(String v:new String[]{"front","left45","left90","left135","back","right135","right90","right45"}){
 var src=img(d.resolve(refs.get(i)));var ref=new BufferedImage(992,1586,2);
 double scale=new double[]{1.5532831001076426,1.0204513399153738,1.019830028328612,.9965421853388658,1.0006939625260236,.9951590594744122,1.013380281690141,1.0219081272084805}[i];
 var g=ref.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.drawImage(src,new int[]{0,-15,-3,-5,-1,7,0,-28}[i],new int[]{6,3,9,8,3,7,9,4}[i],(int)Math.round(src.getWidth()*scale),(int)Math.round(src.getHeight()*scale),null);
 int x=i%4*480,y=i/4*580;p.setColor(Color.DARK_GRAY);p.drawString(v,x+22,y+30);
 var overlay=new BufferedImage(992,1586,2);var gg=overlay.createGraphics();gg.drawImage(ref,0,0,null);
 for(int ver:new int[]{14,15}){
 Path u=root.resolve("uniform-model-v"+ver);var base=img(Files.exists(u.resolve("projection/"+v+".png"))?u.resolve("projection/"+v+".png"):root.resolve("base-body-v1/"+(i==0?"front-v1/idle":"idle-v1/"+v)+".png"));var shirt=img(u.resolve("shirt-layer/"+v+".png"));
 int n=0,k=0,candidate=0,opaque=0;
 for(int j=390;j<810;j++)for(int t=220;t<780;t++){int c=base.getRGB(t,j),a=shirt.getRGB(t,j)>>>24;if((c>>>24)<=185)continue;
 int limit=new int[][]{{801,801},{791,801},{798,798},{805,788},{801,801},{798,791},{801,801},{798,791}}[i][t<495?0:1];
 if(j<610&&a<128)n++;
 if(j>=610&&j<limit&&(c>>16&255)>165&&(c>>16&255)-(c&255)>20&&a<128)k++;
 if(j<610&&j>=392){int z=shirt.getRGB(t,j);int diff=0;for(int b=0;b<24;b+=8)diff=Math.max(diff,Math.abs((c>>b&255)-(z>>b&255)));if(diff<=8&&a==255)opaque++;}}
 System.out.println(v+" "+ver+" missingUpper="+n+" skin="+k+" sameColorOpaque="+opaque);
 }
 var a=img(root.resolve("uniform-model-v14/shirt-layer/"+v+".png"));var b=img(d.resolve("shirt-layer/"+v+".png"));
 for(int j=315;j<=811;j++){
 int[] light=span(ref,j,1),dark=span(ref,j,2),before=span(a,j,0),after=span(b,j,0);
 if(j>=570&&i!=2&&i!=6&&dark[0]>light[0]&&dark[1]<light[1])dark=new int[]{992,-1};
 if(j>=585){if(dark[0]>light[0])dark[0]=-1;if(dark[1]<light[1])dark[1]=-1;}
 csv.append(v+","+j);for(var pair:new int[][]{light,dark,before,after})for(int t:pair)csv.append(","+(t<0||t==992?"":t));csv.append("\n");
 mark(gg,j,dark,0x0098d6);mark(gg,j,light,0xff8700);mark(gg,j,after,0x13ad64);
 if((i==2||i==6)&&j>=630&&j<=760){String[] t=isolated.get((i==2?0:131)+j-630).split(",");mark(gg,j,new int[]{Integer.parseInt(t[2]),Integer.parseInt(t[3])},0xb640fc);}}
 p.drawImage(overlay,x+5,y+40,x+475,y+565,260,299,730,824,null);i++;}
 Files.writeString(o.resolve("separated.csv"),csv);ImageIO.write(panel,"png",o.resolve("separated.png").toFile());
}}