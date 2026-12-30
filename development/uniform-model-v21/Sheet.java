import java.awt.*;import java.awt.image.*;import javax.imageio.*;import java.io.*;
class Sheet{
 static String[] names={"正面","左前 45°","左側面","左後ろ 45°","背面","右後ろ 45°","右側面","右前 45°"},v={"front","left45","left90","left135","back","right135","right90","right45"},k={"shirt","skirt","socks","shoes"};
 static BufferedImage read(String n)throws Exception{return ImageIO.read(new File(n+".png"));}
 static void sheet(int n,int h,boolean guide)throws Exception{
 int w=Math.round(h*992f/1586),t=n==1?66:34;BufferedImage b=new BufferedImage(4*w,(h+t)*n,1);Graphics2D g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
 for(int i=0;i<n;i++)for(int j=0;j<4;j++){int x=j*w,y=i*(h+t);
 g.setColor(new Color(0x203451));g.fillRect(x,y,w,t);g.setColor(Color.WHITE);g.setFont(new Font("Yu Gothic",1,n==1?24:15));g.drawString((j==0?names[i]+"   /   ":"")+new String[]{"シャツ ＋ リボン","スカート","ソックス","靴"}[j],x+14,y+t*2/3);
 g.setColor(new Color(j%2==0?0xf1f5fa:0xfbfaff));g.fillRect(x,y+t,w,h);g.drawImage(read("art/"+v[i]+"/"+k[j]),x,y+t,w,h,null);if(guide)g.drawImage(read("joints/"+v[i]),x,y+t,w,h,null);}
 g.dispose();ImageIO.write(b,"png",new File((n==1?"front":"turn")+(guide?"-joints":"")+".png"));}
 public static void main(String[] args)throws Exception{BufferedImage w=new BufferedImage(1440,640,1);Graphics2D g=w.createGraphics();g.setColor(new Color(0xf0f4fa));g.fillRect(0,0,1440,640);g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 for(int i=0;i<8;i++){int x=i*180;for(int j=0;j<2;j++){int y=j*320;g.drawImage(read(j==0?"art/"+v[i]+"/shirt":"waist/"+v[i]),x,y,x+180,y+300,298,299,694,959,null);g.setColor(new Color(0x233652));g.drawString(names[i],x+48,y+313);}}g.dispose();ImageIO.write(w,"png",new File("hem.png"));sheet(1,800,false);sheet(1,800,true);sheet(8,425,false);sheet(8,425,true);}
}