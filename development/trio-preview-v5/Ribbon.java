import java.io.*;import javax.imageio.*;import java.awt.image.*;import java.nio.file.*;
class Ribbon{
 static String measure(BufferedImage a){
  int top=250,bot=0,n=0,sum=0,chin=0,band=0;
  for(int y=86;y<260;y++){
   int count=0,dark=0;
   for(int x=192;x<=248;x++){
    int c=a.getRGB(x,y),r=c>>16&255,g=c>>8&255,b=c&255;
    if(y>128&&y<222&&g>r+16&&b>r+27&&b>g&&r<122)count++;
    if(Math.abs(x-220)<9&&y<148&&r>166&&r-b>28&&g>b+4)chin=y;
    if(y>194&&b-r<37&&r<83&&g<83&&b<111)dark++;
   }
   if(count>=4){n+=count;sum+=count*y;top=Math.min(top,y);bot=y;}
   if(dark>41&&band==0)band=y;
  }
  if(n==0)throw new Error();
  return top+","+bot+","+(sum*1./n)+","+chin+","+band;
 }
 public static void main(String[] args)throws Exception{
  var streams=new InputStream[2];int k=0;
  for(String f:new String[]{"../Trio4/bow.mp4","bow.mp4"})streams[k++]=new ProcessBuilder("ffmpeg","-v","error","-i",f,"-vf","crop=648:996:96:42","-pix_fmt","bgr24","-f","rawvideo","-").start().getInputStream();
  var a=new BufferedImage(648,996,BufferedImage.TYPE_3BYTE_BGR);byte[] buf=((DataBufferByte)a.getRaster().getDataBuffer()).getData();
  try(var out=new PrintWriter("ribbon.csv")){
   out.println("frame,ref,artTop,artBottom,artCenter,artSkinBottom,artBand,v4Top,v4Bottom,v4Center,v4SkinBottom,v4Band,v5Top,v5Bottom,v5Center,v5SkinBottom,v5Band");
   for(String l:Files.readAllLines(Path.of("map.csv")))if(l.startsWith("bow,")){
    var f=l.split(",");out.print(f[1]+","+f[2]+","+measure(Compare.crop(ImageIO.read(new File("../TrioAudit3/refs/"+f[4])),false,0)));
    for(var stream:streams){if(stream.readNBytes(buf,0,buf.length)!=buf.length)throw new Error();out.print(","+measure(Compare.crop(a,false,1)));}
    out.println();
   }
  }
 }
}
