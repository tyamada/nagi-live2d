import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import static java.lang.Math.*;
import javax.imageio.*;
class Audit {
 static int W=320,H=400;
 static boolean ink(int c){return c<0&&((c>>16&255)+(c>>8&255)+(c&255)<704);}
 static boolean dark(int c){return c<0&&(c>>8&255)<134&&(c>>16&255)<146;}
 static BufferedImage norm(BufferedImage a,boolean crop){
  int w=a.getWidth(),h=a.getHeight(),top=h,bot=0;
  for(int y=0;y<h;y++){int n=0;for(int x=0;x<w;x++)if(ink(a.getRGB(x,y)))n++;if(n>4){top=min(top,y);bot=y;}}
  int l=w,r=0;for(int y=crop?top:bot-(bot-top)/28;y<=(crop?top+.095*(bot-top):bot);y++)
   for(int x=0;x<w;x++)if(crop?dark(a.getRGB(x,y)):ink(a.getRGB(x,y))){l=min(x,l);r=max(x,r);}
  if(r<=l)throw new Error("no bounding pixels");
  double s=crop?56./(r-l):399./(bot-top);
  var b=new BufferedImage(W,H,2);var g=b.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,W,H);
  g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  g.translate(W/2,0);g.scale(s,s);g.translate(-(r+l)/2.,-top);g.drawImage(a,0,0,null);g.dispose();return b;
 }
 static int[] pix(BufferedImage a){return ((DataBufferInt)a.getRaster().getDataBuffer()).getData();}
 static double center(int[] a,int from,int to,boolean hair){
  double z=0,n=0;
  for(int i=W*from;i<to*W;i++)if(hair?dark(a[i]):ink(a[i])){z+=i%W;n++;}
  return n>0?z/n:Double.NaN;
 }
 static String score(BufferedImage m,BufferedImage r,boolean crop){
  int[] a=pix(m),b=pix(r);int both=0,union=0,dh=0,du=0;
  for(int i=0;i<W*(crop?72:H);i++){
   boolean x=ink(a[i]),y=ink(b[i]);if(x&&y)both++;if(x||y)union++;
   if(i<W*72){if(dark(a[i])&&dark(b[i]))dh++;if(dark(a[i])||dark(b[i]))du++;}
  }
  return String.format(Locale.ROOT,"%.5f,%.5f,%.3f,",both/(double)max(1,union),dh/(double)max(1,du),center(a,0,60,true)-center(b,0,60,true))+(crop?"":String.format(Locale.ROOT,"%.3f",center(a,150,220,false)-center(b,150,220,false)));
 }
 static double change(BufferedImage a,BufferedImage b,int lo,int hi){
  int[] x=pix(a),y=pix(b);int u=0,d=0;
  for(int i=W*lo;i<W*hi;i++){
   boolean m=ink(x[i]),n=ink(y[i]);if(m||n)u++;if(m!=n)d++;
  }
  return (double)d/max(1,u);
 }
 static Map<String,BufferedImage> refs=new HashMap<>();
 static Map<String,String> scope=new HashMap<>();
 static String key(String m,int n){return m+String.format("-%03d",n);}
 public static void main(String[] args)throws Exception{
  ImageIO.setUseCache(false);String v=args[1];Path d=Path.of(args[0]),dir=d.resolve("trio-key-art-v6");
  var raw=Files.readAllLines(dir.resolve("views.csv"));
  for(String l:raw){var a=l.split(",");if(!a[1].equals(v))continue;
   scope.put(a[0],a[3]);refs.put(a[0],norm(ImageIO.read(dir.resolve("full/"+a[0]+"-"+v+".png").toFile()),a[3].equals("crop")));}
  refs.put("idle",norm(ImageIO.read(d.resolve("uniform-skeleton-v16/standing/"+v+".png").toFile()),false));
  var p=new ProcessBuilder(("ffmpeg -v error -threads 2 -i "+v+".mp4 -vf scale=380:508 -threads 1 -pix_fmt bgr24 -f rawvideo -").split(" ")).redirectError(ProcessBuilder.Redirect.INHERIT).start();
  var a=new BufferedImage(380,508,5);byte[] rgb=((DataBufferByte)a.getRaster().getDataBuffer()).getData();
  var sheet=new BufferedImage(1600,10*260,1);var g=sheet.createGraphics();int cell=0;
  try(var keys=new PrintWriter(v+"-pairs.csv");var in=new DataInputStream(new BufferedInputStream(p.getInputStream()));var w=new PrintWriter(v+"-audit.csv")){
   keys.println("view,start,end,span,scope,artTop,modelTop,artUpper,modelUpper,artHip,modelHip,artLeg,modelLeg");w.println("pose,ref,offset,scope,iou,hairIOU,headDx,midDx,xor,rgbChange,headStep,top,foot,edge,fragments");
   for(String row:Files.readAllLines(Path.of("motions.csv")).subList(1,7)){
    String m=row.split(",")[0];int n=Integer.parseInt(row.split(",")[3]);BufferedImage lastKey=null;int lastFrame=-1;byte[] prev=null;double last=0;
    for(int j=0;j<n;j++){
     in.readFully(rgb);
     int xor=0,edge=0,top=508,foot=0;long diff=0;
     boolean[] mask=new boolean[380*508];
     for(int i=0;i<rgb.length;i+=3){
      boolean fg=(rgb[i]&255)+(rgb[i+1]&255)+(rgb[i+2]&255)<704;
      if(fg){int x=i/3%380,y=i/3/380;mask[i/3]=true;top=min(top,y);foot=max(foot,y);if(x==0||x==379||y==0||y==507)edge++;}
      if(prev!=null){
       if(fg!=((prev[i]&255)+(prev[i+1]&255)+(prev[i+2]&255)<704))xor++;
       for(int k=i;k<i+3;k++)diff+=abs((rgb[k]&255)-(prev[k]&255));
      }
     }
     int frag=0;int[] q=new int[mask.length];
     for(int i=0;i<mask.length;i++)if(mask[i]){
      mask[i]=false;int end=1;q[0]=i;
      for(int u=0;u<end;u++)for(int dy=-380;dy<=380;dy+=380)for(int dx=-1;dx<=1;dx++){
       int z=q[u]+dx+dy;if(z>=0&&z<mask.length&&mask[z]){mask[z]=false;q[end++]=z;}
      }
      if(end>=16)frag++;
     }
     String pose=key(m,j);int r=j;
     for(int h=0;h<=n;h++){if(refs.containsKey(key(m,j-h))){r=j-h;break;}if(refs.containsKey(key(m,j+h))){r=j+h;break;}}
     String ref=key(m,r);boolean crop="crop".equals(scope.get(ref));
     var full=norm(a,false);double x=center(pix(full),0,60,true);
     String tail=","+top+","+foot+","+edge+","+frag;
     if(j==0&&m.equals("wave"))w.println("idle,idle,0,body,"+score(full,refs.get("idle"),false)+",,,"+tail);
     var fit=crop?norm(a,true):full;
     w.println(pose+","+ref+","+(r-j)+","+scope.get(ref)+","+score(fit,refs.get(ref),crop)+","+(prev==null?",,":xor+","+diff/(double)rgb.length+","+(x-last))+tail);
     if(j==r){
      if(lastFrame>=0){
       String src=key(m,lastFrame);boolean upper=crop||scope.get(src).equals("crop");
       keys.print(v+","+src+","+pose+","+(j-lastFrame)+","+(upper?"head":"body"));
       for(int[] z:new int[][]{{0,72},{72,166},{166,240},{240,400}}){
        if(upper&&z[0]>0){keys.print(",,");continue;}
        BufferedImage prevFit=upper?norm(lastKey,true):norm(lastKey,false);
        BufferedImage nowFit=upper?norm(a,true):full;
        BufferedImage prevRef=upper&&scope.get(src).equals("body")?norm(refs.get(src),true):refs.get(src);
        BufferedImage nowRef=upper&&!crop?norm(refs.get(ref),true):refs.get(ref);
        keys.printf(Locale.ROOT,",%.5f,%.5f",change(prevRef,nowRef,z[0],z[1]),change(prevFit,nowFit,z[0],z[1]));
       }
       keys.println();
      }
      lastFrame=j;lastKey=new BufferedImage(380,508,1);lastKey.setRGB(0,0,380,508,a.getRGB(0,0,380,508,null,0,380),0,380);
      int xx=cell%10*160,yy=cell/10*260;cell++;
      g.setColor(new Color(245,247,250));g.fillRect(xx,yy,160,260);g.setColor(Color.BLACK);g.drawString(pose,xx+15,yy+17);
      for(int k=0;k<2;k++){
       var im=k==0?refs.get(ref):fit;int y=yy+20+120*k;
       int h=crop?120:400,sw=crop?160:96;g.drawImage(im,xx+80-sw/2,y,xx+80+sw/2,y+120,160-sw/2*(crop?1:3)-(crop?0:16),0,160+sw/2*(crop?1:3)+(crop?0:16),h,null);
      }
     }
     prev=rgb.clone();last=x;
    }
   }
   if(in.read()!=-1||p.waitFor()!=0||cell!=96)throw new Error(v);
  }
  g.dispose();ImageIO.write(sheet,"jpg",new File(v+"-keys.jpg"));
 }
}
