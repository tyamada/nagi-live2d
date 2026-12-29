import java.awt.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.ImageIO;
class Sheets {
 static BufferedImage read(String file)throws Exception{return ImageIO.read(new File(file));}
 static BufferedImage paper(int w,int h){var b=new BufferedImage(w,h,1);var g=b.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,w,h);g.dispose();return b;}
 static void add(BufferedImage b,BufferedImage im,int x,int y,int w,int h,int crop,String label){
  var g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  g.setFont(new Font("Yu Gothic",1,19));g.setColor(new Color(0x193551));g.drawString(label,x+(w-g.getFontMetrics().stringWidth(label))/2,y+25);
  int a=im.getHeight()*crop/1586,c=im.getWidth()/2,d=a*w/h/2;
  g.drawImage(im,x,y+32,x+w,y+h+32,c-d,0,c+d,a,null);g.dispose();
 }
 public static void main(String[] args)throws Exception{
  var front=paper(1700,930);var turn=paper(1200,1680);var comp=paper(1560,1856);var compare=paper(1560,1856);
  String[] views="front left45 left90 left135 back right135 right90 right45".split(" "),labels="\u6b63\u9762 \u5de6\u524d45\u00b0 \u5de6\u5074\u9762 \u5de6\u5f8c\u308d45\u00b0 \u80cc\u9762 \u53f3\u5f8c\u308d45\u00b0 \u53f3\u5074\u9762 \u53f3\u524d45\u00b0".split(" "),modes="fringe short long back full".split(" "),names="\u524d\u9aea \u77ed\u3044\u6a2a\u9aea \u9577\u3044\u6a2a\u9aea \u5f8c\u308d\u9aea \u5168\u675f".split(" "),refs={"../nagi-fullbody-new-art-v3/art/idle.png","../fullbody-rebuild-v1/artwork/N0278/v4/idle-left45.png","../fullbody-rebuild-v1/artwork/N0278/v5/idle-left90.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-left.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-right.png","../fullbody-rebuild-v1/artwork/N0278/v5/idle-right90.png","../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png"};
  try(var out=new PrintWriter("check.csv")){
   out.println("view,group,visibleChangedPixels,bodyMismatchBelow800,top,deltaAlphaVsTone");
   for(int i=0;i<8;i++){
    String v=views[i];var ref=read(refs[i]);var tone=read("tone/"+v+".png");var body=read(i==0?"../base-body-v1/front-v1/idle.png":"../base-body-v1/idle-v1/"+v+".png");
    int X=i%2*780,Y=i/2*464;
    add(comp,ref,X,Y,260,426,800,labels[i]+"\u3000\u7acb\u3061\u7d75");add(comp,tone,X+260,Y,260,426,800,"\u65b0\u4f5c\u30fb\u7d3a");
    add(compare,ref,X,Y,260,426,800,labels[i]+"  REF");add(compare,read("../hair-model-v53/tone/"+v+".png"),X+260,Y,260,426,800,"v53");add(compare,tone,X+520,Y,260,426,800,"v54");
    for(int j=0;j<5;j++){
     var im=read("art/"+v+"/"+modes[j]+".png");
     if(im.getWidth()!=992||im.getHeight()!=1586)throw new IOException(v);
     if(i==0)add(front,im,j*340,0,340,890,1586,names[j]);
     if(j==4){add(turn,im,i%4*300,i/4*840,300,800,1586,labels[i]);add(comp,im,X+520,Y,260,426,800,"\u65b0\u4f5c\u30fb\u8b58\u5225\u8272");}
     int n=0,m=0,top=1586,a=0;
     for(int y=0;y<1586;y++)for(int x=0;x<992;x++){
      int p=im.getRGB(x,y),r=body.getRGB(x,y);
      if((p>>>24)>127)top=Math.min(top,y);
      if(p!=r&&((p|r)>>>24)>0){n++;if(y>=800)m++;if(x==0||x==991||y==0||y==1585)throw new IOException(v);}
      if(j==4&&(p>>>24)!=(tone.getRGB(x,y)>>>24))a++;
     }
     out.println(v+","+modes[j]+","+n+","+m+","+top+","+a);
    }
   }
  }
  ImageIO.write(compare,"png",new File("v53-v54.png"));ImageIO.write(front,"png",new File("front.png"));ImageIO.write(turn,"png",new File("turn.png"));ImageIO.write(comp,"png",new File("compare.png"));
 }
}