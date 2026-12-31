import java.awt.*;import java.awt.image.*;import java.io.*;import java.nio.file.*;import java.util.*;import javax.imageio.*;
class Panels extends Heads{
 static BufferedImage img(String k,String v)throws Exception{return ImageIO.read(Path.of("detail",v,k+".png").toFile());}
 static String[] vs={"front","left45","left90","left135","back","right135","right90","right45"};
 public static void main(String[] args)throws Exception{
  ImageIO.setUseCache(false);
  boolean ref=args.length>1;
  var keys=new LinkedHashSet<String>();
  var scopes=new HashMap<String,String>();
  if(ref){
   for(String l:Files.readAllLines(Path.of(args[0],"trio-key-art-v6/views.csv")).subList(1,769)){
    var a=l.split(",");keys.add(a[0]);scopes.put(a[0]+a[1],a[3]);
   }
  }else for(String l:Files.readAllLines(Path.of("input.txt")))keys.add(l.split(" ")[0]);
  var out=new BufferedImage(ref?1728:1088,ref?568:692,BufferedImage.TYPE_3BYTE_BGR);
  var g=out.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  var w=new PrintWriter(ref?"refcheck.csv":"tiles.csv");w.println("pose,view,scope,skinArt,skinRender");
  for(String k:keys){
   g.setColor(new Color(0x16283c));g.fillRect(0,0,out.getWidth(),out.getHeight());
   for(int j=0;j<8;j++){
    int x=(j%4)*(ref?432:272),y=(j/4)*(ref?284:346);String v=vs[j];
    var b=img(k,v);
    g.setFont(new Font("SansSerif",1,16));g.setColor(Color.WHITE);g.drawString(v+"     "+k+(ref?"     ART    /    v4":""),x+10,y+22);
    if(ref){
     String scope=scopes.get(k+v);
     var a=ImageIO.read(Path.of(args[0],"trio-key-art-v6/full",k+"-"+v+".png").toFile());
     int t=edge(a,1),h=edge(a,-1)-t,min=a.getWidth(),max=0;
     for(int yy=t;yy<t+h*(scope.equals("body")?.092:.23);yy++)for(int xx=0;xx<a.getWidth();xx++)if((col(a,xx,yy)>>16)<125){min=Math.min(min,xx);max=Math.max(max,xx);}
     int m=(min+max)/2;double s=160./Math.max(1,max-min+1);
     g.setClip(x,y+32,215,250);g.setColor(Color.WHITE);g.fillRect(x,y+32,215,250);
     g.drawImage(a,x+108-(int)(m*s),y+43-(int)(t*s),(int)(a.getWidth()*s),(int)(a.getHeight()*s),null);g.setClip(null);
     g.drawImage(b,x+216,y+32,215,250,null);
     w.println(k+","+v+","+scope+","+skin(out,x,y+32)+","+skin(out,x+216,y+32));
    }else{g.drawImage(b,x,y+32,null);w.println(k+","+v+",render,,");}
   }
   if(k.equals("wave-000")||k.equals("bow-040")||k.equals("turn-024")||k.equals("wave-041"))ImageIO.write(out,"png",new File((ref?"pair-":"grid-")+k+".png"));
   System.out.write(((DataBufferByte)out.getRaster().getDataBuffer()).getData());
  }
  g.dispose();w.close();
 }
 static int skin(BufferedImage im,int x,int y){
  int n=0;for(int i=x+31;i<x+184;i++)for(int j=y+63;j<y+196;j++){
   int c=im.getRGB(i,j),r=c>>16&255,g=c>>8&255;if(r>166&&r-g>10&&g>112)n++;
  }return n;
 }
}
