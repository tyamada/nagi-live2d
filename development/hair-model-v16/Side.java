import javax.imageio.ImageIO;
import java.io.*;
import java.awt.*;
import java.awt.image.BufferedImage;
class Side {
 static int[] span(BufferedImage p,int y){
  int l=999,r=0;
  double u=p.getHeight()/1586.;
  for(int x=200;x<800;x++){
   int c=p.getRGB(p.getWidth()/2+(int)Math.round((x-496)*u),(int)Math.round(y*u));
   if((c>>>24)>128&&(c&0xffffff)<0xfbfafa){l=Math.min(l,x);r=x;}
  }
  return new int[]{l,r};
 }
 public static void main(String[] a)throws Exception{
  String[] files={"../fullbody-rebuild-v1/artwork/N0278/v5/idle-right90.png","../hair-model-v15/tone/right90.png","tone/right90.png"};
  var out=new BufferedImage(990,650,1);
  var g=out.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,990,650);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  int anchor=0;
  try(var w=new PrintWriter("audit-v16/side.csv")){
   w.println("image,y,left,right,shift,alignedLeft,alignedRight");
   for(int i=0;i<3;i++){
    String label=new String[]{"REF","v15","v16"}[i];
    var p=ImageIO.read(new File(files[i]));int[] foot=span(p,1510);
    int mid=(foot[0]+foot[1])/2;
    if(i==0)anchor=mid;
    int shift=anchor-mid;
    for(int y=80;y<=1550;y+=5){
     var row=span(p,y);
     if(row[0]<=row[1])w.println(label+","+y+","+row[0]+","+row[1]+","+shift+","+(row[0]+shift)+","+(row[1]+shift));
    }
    int x=330*i;double u=p.getHeight()/1586.;
    int start=p.getWidth()/2+(int)Math.round((-184-shift)*u);
    g.setClip(x,0,330,650);g.setColor(new Color(0x163351));g.setFont(new Font("SansSerif",1,17));g.drawString(label+"   "+shift+" px",x+60,28);
    for(int y:new int[]{40,1340}){
     int top=y==40?38:435,h=y==40?390:210;
     g.drawImage(p,x,top,x+330,top+h,start,(int)Math.round(y*u),start+(int)Math.round(330*u),(int)Math.round((y+h)*u),null);
    }
    g.setColor(new Color(20,135,168,125));
    for(int z:new int[]{357,574,anchor})g.drawLine(x+z-312,38,x+z-312,645);
    for(int z:new int[]{148,605})g.drawLine(x,z,x+330,z);
   }
  }
  g.dispose();ImageIO.write(out,"png",new File("audit-v16/side.png"));
 }
}