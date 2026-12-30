import java.io.*;import java.awt.*;import java.awt.image.*;import javax.imageio.*;import java.nio.file.*;
class Proof{
 public static void main(String[] args)throws Exception{
 ImageIO.setUseCache(false);
 String[] key={"wave-041","explain-025","bow-040","shift-028","turn-024","mouth-036"};
 String[] views="front left45 left90 left135 back right135 right90 right45".split(" ");
 BufferedImage board=new BufferedImage(8*235,6*350,1);Graphics2D g=board.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
 try(PrintWriter out=new PrintWriter("silhouette.csv")){
 out.println("pose,view,x,y,width,height,area,componentsOver25px");
 for(String l:Files.readAllLines(Path.of("input.txt"))){
 String[] a=l.split(" ");if(!a[1].equals("1"))continue;
 for(int i=0;i<8;i++){
 String n=a[0]+"-"+views[i];
 var b=ImageIO.read(new File("art/"+n+".png"));int w=b.getWidth(),h=b.getHeight();if(w!=1184||h!=1586)throw new Error();
 int[] rgb=b.getRGB(0,0,w,h,null,0,w),q=new int[w*h];
 int count=0,cc=0,x0=w,y0=h,x1=0,y1=0;
 for(int j=0;j<rgb.length;j++)if(rgb[j]!=0){
 int k=0,e=1;q[0]=j;rgb[j]=0;
 while(k<e){int p=q[k++],x=p%w,y=p/w;if(x<1||x>=w-1||y<1||y>=h-1)throw new Error(n);
 x0=Math.min(x,x0);y0=Math.min(y,y0);x1=Math.max(x,x1);y1=Math.max(y,y1);
 for(int t=-w;t<=w;t+=w)for(int u=p+t-1;u<=p+t+1;u++)if(rgb[u]!=0){q[e++]=u;rgb[u]=0;}}
 count+=e;if(e>25)cc++;
 }
 out.println(a[0]+","+views[i]+","+x0+","+y0+","+(x1-x0+1)+","+(y1-y0+1)+","+count+","+cc);
 int row=java.util.Arrays.asList(key).indexOf(a[0]);if(row>=0){
 int x=i*235,y=row*350;g.setColor(new Color(i%2==0?0xf8faff:0xedf1fa));g.fillRect(x,y,235,350);
 g.drawImage(b,x,y+24,235,315,null);g.setColor(new Color(0x19385b));g.setFont(new Font("SansSerif",1,14));g.drawString(n,x+15,y+23);}
 for(String type:new String[]{"bones","parts"})if(ImageIO.read(new File(type+"/"+n+".jpg"))==null)throw new Error(n);
 }}}
 g.dispose();ImageIO.write(board,"png",new File("overview.png"));
 }
}
