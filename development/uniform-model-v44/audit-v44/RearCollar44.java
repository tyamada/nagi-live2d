import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
class RearCollar{
 static BufferedImage read(Path d,String p)throws Exception{return ImageIO.read(d.resolve(p+".png").toFile());}
 public static void main(String[] args)throws Exception{
  Path root=Path.of(args[0]);var out=new BufferedImage(960,600,1);var g=out.createGraphics();
  g.setColor(new Color(0xf0f4fa));g.fillRect(0,0,960,600);g.setFont(new Font("SansSerif",1,18));
  System.out.println("version,view,remaining379to389,remaining335to398,hiddenSkin,upperChangesOutsideCollar");
  for(int k=0;k<2;k++)for(int j=0;j<2;j++){
   String v=j==0?"left90":"right90";Path d=root.resolve("uniform-model-v"+(43+k));
   var a=read(d,"projection/"+v);var b=read(d,"shirt-layer/"+v);var c=read(d,"under-shirt/"+v);var art=read(d,"art/"+v+"/shirt");var old=read(root.resolve("uniform-model-v43"),"art/"+v+"/shirt");
   int raw=0,wide=0,skin=0,other=0;
   for(int y=0;y<1586;y++)for(int x=0;x<992;x++){
    if(y<500&&art.getRGB(x,y)!=old.getRGB(x,y)&&!(y>=325&&y<=402&&(j==0?x>=504&&x<579:x>=396&&x<=462)))other++;
    int p=a.getRGB(x,y),q=c.getRGB(x,y);
    if((p>>>24)>100&&(q>>>24)==0&&(p>>16&255)>175&&(p>>8&255)>135&&(p>>16&255)-(p&255)>20)skin++;
    if(y>=335&&y<=398&&(j==0?x>=516&&x<578:x>=397&&x<459)&&(q>>>24)>185&&(b.getRGB(x,y)>>>24)<128){
     wide++;if(y>=379&&y<390)raw++;
    }
   }
   System.out.printf("v%d,%s,%d,%d,%d,%d%n",43+k,v,raw,wide,skin,other);
   int x=j*480,y=k*300,x0=j==0?413:399;g.setColor(new Color(0x263656));g.drawString(v+"   /   v"+(43+k),x+20,y+25);
   g.drawImage(art,x+10,y+34,x+470,y+294,x0,302,x0+184,406,null);
  }
  g.dispose();ImageIO.write(out,"png",Path.of("sideInspect44.png").toFile());
 }
}