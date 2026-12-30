import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

class Inspect {
 static final int W=1184,H=1586,N=W*H;
 static final double S=1442./1521;
 static int[] owner=new int[N],seen=new int[N],queue=new int[N];
 static long[] masks=new long[N];
 static BufferedImage[] groups=new BufferedImage[5];
 static int[][] pixels=new int[5][];
 static int inverted,clipped,stamp;
 static String[] types={"socks","shoes","shirt","skirt"};
 static int[] buffer(BufferedImage im){return ((DataBufferInt)im.getRaster().getDataBuffer()).getData();}
 static int blend(int a,int b){
  int t=b>>>24;if(t==255||a>>>24==0)return b;if(t==0)return a;
  int u=(a>>>24)*(255-t),d=t*255+u,c=((d+127)/255)<<24;
  for(int sh=0;sh<24;sh+=8)c|=(((a>>sh&255)*u+(b>>sh&255)*t*255+d/2)/d)<<sh;
  return c;
 }
 static class Patch {
  int k,group,w,h,x,y;String name;
  int[] atlas,psd,tri;double[] uv,pos;
  Patch(String row,String info,DataInputStream f,DataInputStream raw,BufferedImage img)throws Exception{
   String[] z=row.split(","),a=info.split(",");name=z[0];k=Integer.parseInt(a[0]);
   group=k<10?0:k<18?1:k<55?2:3;
   if(Integer.parseInt(z[2])>300)group=4;
   x=Integer.parseInt(a[2]);y=Integer.parseInt(a[3]);w=Integer.parseInt(a[4]);h=Integer.parseInt(a[5]);
   atlas=img.getRGB(Integer.parseInt(z[5]),Integer.parseInt(z[6]),w,h,null,0,w);
   psd=new int[w*h];for(int s:new int[]{16,8,0,24})for(int j=0;j<psd.length;j++)psd[j]|=raw.readUnsignedByte()<<s;
   uv=new double[2*Integer.parseInt(z[3])];pos=uv.clone();tri=new int[3*Integer.parseInt(z[4])];
   for(int j=0;j<uv.length;j+=2){uv[j]=Math.round((f.readFloat()-592)/S+496-x);uv[j+1]=Math.round((f.readFloat()-1529)/S+1525-y);}
   for(int j=0;j<tri.length;j++)tri[j]=2*f.readInt();
  }
  void read(DataInputStream f)throws Exception{
   for(int i=0;i<pos.length;i+=2){pos[i]=(f.readFloat()-592)/S+592;pos[i+1]=(f.readFloat()-1529)/S+1525;}
  }
  void paint(boolean source){
   int[] tex=source?psd:atlas,dest=pixels[group];int token=++stamp;
   for(int j=0;j<tri.length;j+=3){
    int a=tri[j],b=tri[j+1],c=tri[j+2];
    double x0=pos[a],y0=pos[a+1],bx=pos[b]-x0,by=pos[b+1]-y0,cx=pos[c]-x0,cy=pos[c+1]-y0,D=bx*cy-by*cx;
    if(D<=0){inverted++;continue;}
    int l=(int)Math.floor(x0+Math.min(0,Math.min(bx,cx))),r=(int)Math.ceil(x0+Math.max(0,Math.max(bx,cx)));
    int t=(int)Math.floor(y0+Math.min(0,Math.min(by,cy))),z=(int)Math.ceil(y0+Math.max(0,Math.max(by,cy)));
    for(int y=t;y<z;y++)for(int x=l;x<r;x++){
     double u=((x+.5-x0)*cy-(y+.5-y0)*cx)/D,v=((y+.5-y0)*bx-(x+.5-x0)*by)/D;
     if(u< -1e-7||v< -1e-7||u+v>1.0000001)continue;
     int sx=(int)(uv[a]+u*(uv[b]-uv[a])+v*(uv[c]-uv[a])),sy=(int)(uv[a+1]+u*(uv[b+1]-uv[a+1])+v*(uv[c+1]-uv[a+1]));
     if(sx>=w||sy>=h)continue;
     int col=tex[sx+w*sy];if(col>>>24==0)continue;
     if(x<0||x>=W||y<0||y>=H){clipped++;continue;}
     int ix=x+W*y;if(owner[ix]==token)continue;owner[ix]=token;
     dest[ix]=blend(dest[ix],col);if(col>>>24>=128)masks[ix]|=1L<<k;
    }
   }
  }
 }
 static int[] dirs={1,-1,W,-W};
 static int component(int start,boolean fill,int mark){
  int n=1;queue[0]=start;seen[start]=mark;
  for(int j=0;j<n;j++){
   int i=queue[j];
   for(int delta:dirs){
    int q=i+delta;
    if(q>=0&&q<N&&seen[q]!=mark&&(masks[q]!=0)==fill){seen[q]=mark;queue[n++]=q;}
   }
  }
  return n;
 }
 static BufferedImage combine(int a,int b){
  var im=new BufferedImage(W,H,2);var g=im.createGraphics();
  for(int i=a;i<b;i++)g.drawImage(groups[i],0,0,null);g.drawImage(groups[4],0,0,null);g.dispose();return im;
 }
 static void idle(Path dev,boolean raw)throws Exception{
  var d=dev.resolve("uniform-model-v45");String mode=raw?"psd":"atlas";
  try(var out=new PrintWriter(mode+"-idle.csv")){
   out.println("group,diffPixels,alphaDiffPixels,maxAlpha,maxRGB,visibleDiffPixels,maxOnWhite");
   for(int j=0;j<=4;j++){
    String name=j==4?"uniform":types[j];
    var ref=ImageIO.read((j==4?dev.resolve("uniform-parts-v1/uniform.png"):d.resolve("art/front/"+name+".png")).toFile());
    var im=new BufferedImage(992,H,2);var g=im.createGraphics();
    if(j!=4)g.drawImage(ImageIO.read(d.resolve((j==2?"under-shirt":"projection")+"/front.png").toFile()),0,0,null);
    g.drawImage(j==4?combine(0,4):j==2?combine(2,3):groups[j],-96,0,null);g.dispose();
    var diff=new BufferedImage(992,H,1);int maxWhite=0,total=0,alpha=0,da=0,dc=0,visible=0;
    for(int y=0;y<H;y++)for(int x=0;x<992;x++){
     int a=ref.getRGB(x,y),b=im.getRGB(x,y);
     if(a==b)continue;
     total++;if((a>>>24)!=(b>>>24))alpha++;
     da=Math.max(da,Math.abs((a>>>24)-(b>>>24)));
     if(blend(-1,a)!=blend(-1,b))visible++;for(int s:new int[]{0,8,16})maxWhite=Math.max(maxWhite,Math.abs((blend(-1,a)>>s&255)-(blend(-1,b)>>s&255)));
     for(int sh=0;sh<24;sh+=8)dc=Math.max(dc,Math.abs((a>>sh&255)-(b>>sh&255)));
     diff.setRGB(x,y,0xffa32c);
    }
    out.printf("%s,%d,%d,%d,%d,%d,%d%n",name,total,alpha,da,dc,visible,maxWhite);
    if(!raw){ImageIO.write(im,"png",new File(name+".png"));if(j==4)ImageIO.write(diff,"png",new File("difference.png"));}
   }
  }
 }
 static Map<String,String> jp=Map.of("wave","あいさつ","explain","説明","bow","お礼","shift","左右の重心移動","turn","顔の左右往復","mouth","口の開閉");
 static OutputStream video;
 static void render(String id,int holes,int large)throws Exception{
  var canvas=new BufferedImage(960,864,BufferedImage.TYPE_3BYTE_BGR);var g=canvas.createGraphics();
  g.setColor(new Color(0xf4f6fa));g.fillRect(0,0,960,864);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  g.setFont(new Font("Yu Gothic",1,23));g.setColor(new Color(0x213454));
  g.drawString("瀬尾凪　制服メッシュ v4",24,42);g.drawString(jp.get(id.split("-")[0])+"   F"+id.split("-")[1],530,42);
  var im=combine(0,4);
  g.drawImage(im,0,98,480,838,184,296,1000,1554,null);
  int[] rgb=buffer(im);
  for(int i=0;i<N;i++){
   if((masks[i]&hem)!=0)rgb[i]=(masks[i]&skirt)==0?0xffec405b:0xff139782;
   else if(Long.bitCount(masks[i])>1)rgb[i]=0xffffaf40;
   if(seen[i]==-stamp)rgb[i]=0xffcb2195;
  }
  g.drawImage(im,480,98,960,838,184,296,1000,1554,null);
  g.setFont(new Font("Yu Gothic",1,16));g.drawString("正面　／　衣装のみ",24,82);g.drawString("橙  重なり　 緑  裾の被覆　 赤  裾の露出　 桃  内部空隙",490,82);
  g.drawString("内部空隙 "+holes+" px     独立領域（64 px以上） "+large,496,850);
  g.dispose();video.write(((DataBufferByte)canvas.getRaster().getDataBuffer()).getData());
 }
 static long hem=(1L<<38)|(1L<<39)|(1L<<41)|(1L<<46)|(1L<<47),skirt=-1L<<55;
 public static void main(String[] args)throws Exception{
  var dev=Path.of(args[0]);var layers=Files.readAllLines(dev.resolve("uniform-parts-v1/layers.csv"));var mesh=Files.readAllLines(Path.of("mesh.csv"));
  var atlas=ImageIO.read(new File("atlas.png"));
  var panels=new ArrayList<Patch>();
  var f=new DataInputStream(new BufferedInputStream(new FileInputStream("vertices.bin")));
  var raw=new DataInputStream(new BufferedInputStream(new FileInputStream("pixels.bin")));
  for(int i=1;i<=64;i++)panels.add(new Patch(mesh.get(i),layers.get(i),f,raw,atlas));
  for(int j=0;j<5;j++){groups[j]=new BufferedImage(W,H,2);pixels[j]=buffer(groups[j]);}
  Process ff=null;
  if(args.length>1){
   ff=new ProcessBuilder("ffmpeg","-hide_banner","-loglevel","error","-y","-f","rawvideo","-pix_fmt","bgr24","-s","960x864","-r","30","-i","-","-vcodec","libx264","-preset","veryfast","-crf","15","-pix_fmt","yuv420p","-movflags","+faststart","inspection.mp4").redirectError(ProcessBuilder.Redirect.INHERIT).start();video=new BufferedOutputStream(ff.getOutputStream());
  }
  String[] samples={"explain-032","explain-020","wave-041","wave-026","wave-027","bow-038","bow-003","bow-074","shift-074","explain-025","bow-040","shift-028","turn-024","mouth-036"};
  try(var holes=new PrintWriter("holes.csv");var out=new PrintWriter("frames.csv");var detail=new PrintWriter("layers-per-frame.csv")){
   holes.println("frame,pixels,x,y,borderLayers,diagonalToOutside");
   out.println("frame,covered,overlap,interiorPixels,largestHole,components64,hiddenHem,exposedHem,inverted,clipped,Rshoulder,Rupper,Relbow,Rwrist,Rcuff,Lshoulder,Lupper,Lelbow,Lwrist,Lcuff");
   detail.println("frame,layer,area,shared,under,visible,exposedSinceIdle");
   var lines=Files.readAllLines(Path.of("poses.txt"));lines.remove(0);boolean first=true;
   int[] prior=new int[64];
   for(String line:lines){
    String id=line.split(" ")[0];
    for(var p:panels)p.read(f);
    if(first){for(var p:panels)p.paint(true);idle(dev,true);}
    Arrays.fill(masks,0);for(var a:pixels)Arrays.fill(a,0);inverted=clipped=0;
    for(var p:panels)p.paint(false);
    if(first)idle(dev,false);
    int[] shared=new int[64],under=new int[64],area=new int[64],joins=new int[64];
    int inside=0,max=0,large=0,covered=0,multi=0,hidden=0,open=0;
    int mark=++stamp;component(0,false,mark);
    for(int i=0;i<N;i++){
     long bits=masks[i];
     if(bits!=0){
      covered++;boolean both=(bits&(bits-1))!=0;
      if(both)multi++;
      if((bits&hem)!=0){if((bits&skirt)!=0)hidden++;else open++;}
      for(long q=bits;q!=0;q&=q-1){
       int k=Long.numberOfTrailingZeros(q);area[k]++;if(both)shared[k]++;
       long front=(15L<<21)|(15L<<28);
       long higher=k==63?0:q&(q-1);
       if(((1L<<k)&front)!=0){if((higher&front)!=0)under[k]++;}
       else if(higher!=0||(bits&front)!=0)under[k]++;
       if(k<63&&(bits&(2L<<k))!=0)joins[k]++;
      }
      if(seen[i]!=mark&&component(i,true,mark)>=64)large++;
     }else if(seen[i]!=mark&&seen[i]!=-mark){
      int n=component(i,false,mark);max=Math.max(max,n);inside+=n;
      long rim=0;for(int j=0;j<n;j++)for(int step:dirs)rim|=masks[queue[j]+step];
      StringBuilder names=new StringBuilder();
      for(long q=rim;q!=0;q&=q-1)names.append(panels.get(Long.numberOfTrailingZeros(q)).name).append('|');
      boolean diag=false;
      for(int j=0;j<n;j++)for(int step:new int[]{W+1,W-1,-W+1,-W-1}){
       int nb=queue[j]+step;
       if(masks[nb]==0 && seen[nb]==mark)diag=true;
      }
      holes.println(id+","+n+","+(i%W-96)+","+(i/W)+","+names+","+diag);
      for(int j=0;j<n;j++)seen[queue[j]]=-mark;
     }
    }
    out.print(id+","+covered+","+multi+","+inside+","+max+","+large+","+hidden+","+open+","+inverted+","+clipped);
    for(int k:new int[]{18,19,20,21,22,25,26,27,28,29})out.print(","+joins[k]);out.println();
    for(int k=0;k<64;k++){
     int visible=area[k]-under[k];if(first)prior[k]=visible;
     detail.println(id+","+panels.get(k).name+","+area[k]+","+shared[k]+","+under[k]+","+visible+","+(visible-prior[k]));
    }
    if(Arrays.asList(samples).contains(id)){ImageIO.write(combine(0,4),"png",new File(id+".png"));out.flush();System.out.println(id+" "+inside+" "+large);}
    if(ff!=null)render(id,inside,large);
    first=false;
   }
   if(f.read()!=-1)throw new Error();
  }
  if(ff!=null){video.close();if(ff.waitFor()!=0)throw new IOException("video");}
 }
}
