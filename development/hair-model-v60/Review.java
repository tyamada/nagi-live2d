import java.awt.*;
import java.awt.image.*;
import javax.imageio.*;
import java.io.*;
class Review extends Sway {
 public static void main(String[] args)throws Exception{
 String[] ref={"../nagi-fullbody-new-art-v3/art/idle.png","../fullbody-rebuild-v1/artwork/N0278/v4/idle-left45.png","../fullbody-rebuild-v1/artwork/N0278/v5/idle-left90.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-left.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back.png","../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-right.png","../fullbody-rebuild-v1/artwork/N0278/v5/idle-right90.png","../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png"};
 locks=new PrintWriter(Writer.nullWriter());
 int[][] tests={{1,420,320,-6},{6,510,340,6},{3,435,320,-6},{3,375,525,-6},{5,610,525,6},{6,565,525,6},{5,578,245,-3}};
 var board=new BufferedImage(1152,7*319+48,1);var c=board.createGraphics();
 c.setColor(new Color(240,245,250));c.fillRect(0,0,1152,board.getHeight());
 c.setFont(new Font("SansSerif",1,20));c.setColor(new Color(27,42,69));
 String[] titles={"Reference","Rest v59","Shift v59","Shift v60"};
 for(int j=0;j<4;j++)c.drawString(titles[j],j*288+12,32);
 int row=0;
 for(int[] t:tests){
  view=t[0];q=Math.min(view,8-view);var v=names[view];
  var plate=ImageIO.read(new File("../base-body-v1/idle-v1/"+v+".png"));
  showUnderpaint=false;var old=frame(plate,t[3]);showUnderpaint=true;
  BufferedImage[] ims={ImageIO.read(new File(ref[view])),ImageIO.read(new File("../hair-model-v59/art/"+v+"/full.png")),old,frame(plate,t[3])};
  int top=48+319*row++;c.setColor(new Color(27,42,69));c.drawString(v+"   "+t[3]+" px",12,top+22);
  for(int j=0;j<4;j++){
   var im=ims[j];double r=im.getHeight()/1586.;
   int x=im.getWidth()/2+(int)Math.round((t[1]-496)*r),y=(int)Math.round(t[2]*r),d=(int)Math.round(70*r);
   int a=j*288+4,b=top+30;
   c.setColor(new Color(177,222,215));c.fillRect(a,b,280,280);
   c.drawImage(im,a,b,a+280,b+280,x-d,y-d,x+d,y+d,null);
  }
 }
 c.dispose();ImageIO.write(board,"png",new File("audit-v60/exposure.png"));
 }
}