import java.io.*;
import java.nio.file.*;
import java.awt.*;
import java.awt.image.*;
import java.util.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Audit{
 static String[] vs="front left45 right45 left90 right90 left135 right135 back".split(" "),jp="正面 左前45° 右前45° 左側面 右側面 左後ろ45° 右後ろ45° 背面".split(" ");
 static String[] en="wave explain bow shift turn mouth".split(" "),ja="あいさつ 説明 お礼 左右の重心移動 顔の左右往復 口の開閉".split(" ");
 static int w=296,h=398;
 static BufferedImage blank(int W,int H){var b=new BufferedImage(W,H,BufferedImage.TYPE_3BYTE_BGR);var g=b.createGraphics();g.setColor(Color.white);g.fillRect(0,0,W,H);g.dispose();return b;}
 static Graphics2D gfx(BufferedImage b){var g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);return g;}
 static boolean fg(int c){return c<0&&(c>>16&255)+(c>>8&255)+(c&255)<704;}
 static BufferedImage faceFit(BufferedImage b){
  int W=b.getWidth(),H=b.getHeight(),top=0;
  for(;top<H;top++){int cnt=0;for(int x=0;x<W;x++)if(fg(b.getRGB(x,top)))cnt++;if(cnt>5)break;}
  double span=(H-top)*(H==794||H==1024||H>1500?.158:.51),mid=W*.5;
  for(int n=0;n<6;n++){
   int sy=top+(int)round(span*.45),sumL=0,sumR=0;
   for(int y=sy-3;y<=sy+3;y++){int l=W,r=0;
    for(int x=0;x<W;x++){int c=b.getRGB(x,y);if(c<0&&(c>>8&255)<135&&(c&255)>(c>>16&255)){l=min(l,x);r=x;}}
    sumL+=l;sumR+=r;
   }
   if(sumR<=sumL)break;
   span=(sumR-sumL)/7.;mid=(sumR+sumL)/14.;
  }
  var out=blank(w,h);var g=gfx(out);g.translate(w/2,12);g.scale(164/span,164/span);g.translate(-mid,-top);g.drawImage(b,0,0,null);g.dispose();return out;
 }
 static BufferedImage norm(BufferedImage b,boolean face,boolean mov){
  int W=b.getWidth(),H=b.getHeight(),top=H,low=0,l=W,r=0;
  for(int y=0;y<H;y++){int cnt=0;for(int x=0;x<W;x++)if(fg(b.getRGB(x,y)))cnt++;if(cnt>5){top=min(top,y);low=y;}}
  int y0=face?top+(mov?54:(low-top)/5):low-(low-top)/28;
  for(int y=y0;y<=min(low,y0+(face?6:(low-top)/28));y++)for(int x=0;x<W;x++)if(fg(b.getRGB(x,y))){l=min(x,l);r=max(x,r);}
  double s=face?164./max(1,r-l):356./(low-top);
  var a=blank(w,h);var g=gfx(a);g.translate(w/2,face?12:20);g.scale(s,s);g.translate(-(l+r)*.5,-top);g.drawImage(b,0,0,null);g.dispose();return a;
 }
 static BufferedImage scale(BufferedImage b){var a=blank(w,h);var g=gfx(a);g.drawImage(b,0,0,w,397,null);g.dispose();return a;}
 static Path d;
 static BufferedImage read(String dir,String file)throws Exception{return ImageIO.read(d.resolve(dir+"/art/"+file).toFile());}
 static BufferedImage parts(String file)throws Exception{
  var cache=Path.of("cache",file);if(Files.exists(cache))return ImageIO.read(cache.toFile());
  var u=read("uniform-motion-v16",file);var b=read("base-body-v1/motion-v5",file);var a=read(file.startsWith("bow")?"hair-motion-v15":"hair-motion-v3",file);
  for(int y=0;y<1000;y++)for(int x=0;x<1184;x++){int c=a.getRGB(x,y);if(c<0&&c!=b.getRGB(x,y))u.setRGB(x,y,c);}
  var z=scale(u);Files.createDirectories(cache.getParent());ImageIO.write(z,"png",cache.toFile());return z;
 }
 static String diff(BufferedImage a,BufferedImage b,boolean face){
  int[] n=new int[4],e=new int[4];long err=0;int count=0;
  for(int y=0;y<(face?210:h);y++)for(int x=0;x<w;x++){
   int c=a.getRGB(x,y),v=b.getRGB(x,y);boolean p=fg(c),q=fg(v);
   if(!p&&!q)continue;int k=face?(y<75?1:y<146?2:3):(y<100?1:y<225?2:3);n[0]++;n[k]++;
   if(p!=q){e[0]++;e[k]++;}
   if(p&&q){count++;for(int j=0;j<=16;j+=8)err+=abs((c>>j&255)-(v>>j&255));}
  }
  String s="";for(int k=0;k<4;k++)s+=String.format(",%.3f",100.*e[k]/max(1,n[k]));return s+String.format(",%.3f",err/(3.*max(1,count)));
 }
 static byte[] bytes(BufferedImage b){return ((DataBufferByte)b.getRaster().getDataBuffer()).getData();}
 static void label(Graphics2D g,int x,int y,int size,String s){g.setFont(new Font("Meiryo",1,size));g.drawString(s,x,y);}
 static int near(TreeSet<Integer> set,int f){Integer a=set.floor(f),b=set.ceiling(f);return a==null?b:b==null?a:f-a<=b-f?a:b;}
 static TreeSet<Integer> times(File dir,String pre,String end){var r=new TreeSet<Integer>();for(String s:dir.list())if(s.startsWith(pre)&&s.endsWith(end))r.add(Integer.parseInt(s.substring(pre.length(),pre.length()+3)));return r;}
 static BufferedImage[] raw=new BufferedImage[8],art=new BufferedImage[8],comp=new BufferedImage[8];
 static String[] last=new String[8],lastA=new String[8];
 static Process enc(String name)throws Exception{return new ProcessBuilder(("ffmpeg -v error -y -f rawvideo -pixel_format bgr24 -video_size 1600x1080 -framerate 30 -i - -c:v libx264 -threads 4 -crf 15 -preset veryfast -pix_fmt yuv420p -movflags +faststart "+name+".mp4").split(" ")).redirectError(ProcessBuilder.Redirect.INHERIT).start();}
 static void prepare(int i)throws Exception{
   try(var stream=Files.list(d.resolve("uniform-motion-v16/art"))){
    for(Path p:stream.filter(p->p.toString().endsWith("-"+vs[i]+".png")).toList())parts(p.getFileName().toString());
   }
 }
 public static void main(String[] args)throws Exception{
 Locale.setDefault(Locale.US);ImageIO.setUseCache(false);d=Path.of(args[0]);
 if(args.length>1){java.util.stream.IntStream.range(0,8).parallel().forEach(k->{try{prepare(k);}catch(Exception ex){throw new RuntimeException(ex);}});return;}var front=Files.readAllLines(Path.of("../Trio7/map.csv"));var procs=new Process[8];for(int i=0;i<8;i++){
  procs[i]=new ProcessBuilder(("ffmpeg -v error -threads 1 -i "+vs[i]+".mp4 -threads 1 -f rawvideo -pix_fmt bgr24 -").split(" ")).redirectError(ProcessBuilder.Redirect.INHERIT).start();raw[i]=blank(592,794);
 }
 var movie=enc("Nagi-8views");var board=enc("compare");
 var log=new PrintWriter("frames.csv");log.println("motion,frame,view,partsFrame,partsXor,partsTop,partsMiddle,partsBottom,partsRgbIgnore,artFrame,scope,artXor,artTop,artMiddle,artBottom,artMAE");
 int global=0;
 for(int m=0;m<6;m++){
 String key=en[m];var ts=times(d.resolve("uniform-motion-v16/art").toFile(),key+"-","-back.png");
 var arts=new ArrayList<TreeSet<Integer>>();for(String v:vs)arts.add(times(new File("art"),v+"-"+key+"-",".png"));
 for(int f=0;f<new int[]{82,85,81,103,97,63}[m];f++){
 var grid=blank(1600,1080);var cmp=blank(1600,1080);
 for(var im:new BufferedImage[]{grid,cmp}){var g=gfx(im);g.setColor(new Color(0x173148));g.fillRect(0,0,1600,1080);g.setColor(Color.white);g.dispose();}
 for(int i=0;i<8;i++){
  var buf=bytes(raw[i]);if(procs[i].getInputStream().readNBytes(buf,0,buf.length)!=buf.length)throw new EOFException();
  int x=i%4*400,y=i/4*540;String v=vs[i];var g=gfx(grid);g.setColor(Color.white);g.fillRect(x+2,y+40,396,498);g.drawImage(raw[i],x+15,y+41,370,496,null);label(g,x+18,y+28,19,jp[i]);label(g,x+162,y+28,16,ja[m]+"   F"+f);g.dispose();
  int t=near(ts,f);String file=String.format("%s-%03d-%s.png",key,t,v);
  if(!file.equals(last[i])){comp[i]=parts(file);last[i]=file;}
  var mini=scale(raw[i]);String row=key+","+f+","+v+","+t+diff(comp[i],mini,false);
  BufferedImage left=comp[i],right=mini;String note="部位別 F"+t;
  if(!arts.get(i).isEmpty()){
   int a=i==0?Integer.parseInt(front.get(global+1).split(",")[2]):near(arts.get(i),f);String path=String.format("art/%s-%s-%03d.png",v,key,a);
   boolean face=m>=4;
   if(!path.equals(lastA[i])){var b=ImageIO.read(new File(path));art[i]=face&&i==0?faceFit(b):norm(b,face,b.getHeight()>950);lastA[i]=path;}
   left=art[i];right=face&&i==0?faceFit(raw[i]):norm(raw[i],face,true);note="着色 F"+a;row+=","+a+","+(face?"head":"full")+diff(left,right,face);
  }else row+=",,parts,,,,,";
  log.println(row);g=gfx(cmp);g.setColor(Color.white);g.fillRect(x+2,y+40,396,498);label(g,x+15,y+28,18,jp[i]+"   "+note+"   /   "+ja[m]);g.drawImage(left,x+3,y+125,196,264,null);g.drawImage(right,x+201,y+125,196,264,null);g.setColor(new Color(0x274262));label(g,x+69,y+452,16,"原画");label(g,x+253,y+452,16,"映像 F"+f);g.dispose();
 }
 if(f==new int[]{41,25,40,28,23,36}[m]){ImageIO.write(cmp,"png",new File(key+".png"));if(m==0)ImageIO.write(grid,"png",new File("preview.png"));}
 movie.getOutputStream().write(bytes(grid));board.getOutputStream().write(bytes(cmp));global++;
 }
 log.flush();System.out.println(key);
 }
 log.close();for(var p:procs)if(p.getInputStream().read()!=-1||p.waitFor()!=0)throw new Error();
 for(var p:new Process[]{movie,board}){p.getOutputStream().close();if(p.waitFor()!=0)throw new Error();}
 }
}
