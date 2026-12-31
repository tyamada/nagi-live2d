import java.io.*;
import java.awt.*;
import java.awt.image.*;
import java.util.zip.*;
import java.nio.file.*;
class Review {
 public static void main(String[] args)throws Exception{
 var v="front left45 left90 left135 back right135 right90 right45".split(" ");
 var names="正面 左前45° 左側面 左後45° 背面 右後45° 右側面 右前45°".split(" ");
 var parts="前髪 短い横髪 長い横髪 後ろ髪".split(" ");
 var mask=new int[]{63,960,15360,16760832};
 var refs=Files.readAllBytes(Path.of("ref.bin"));
 var in=new InputStream[8];for(int i=0;i<8;i++)in[i]=new InflaterInputStream(new FileInputStream(v[i]+".bin"));
 var img=new BufferedImage(2048,1080,5);var g=img.createGraphics();g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
 var tile=new BufferedImage(256,200,1);int[] pixels=((DataBufferInt)tile.getRaster().getDataBuffer()).getData();
 var buf=new byte[51200*4];int[] colors={0xf7f8fa,0x007b93,0xe07428,0x292945};
 for(String line:Files.readAllLines(Path.of("timing.txt"))){
 var a=line.split(" ",4);int ref=Integer.parseInt(a[2]);
 g.setColor(new Color(0x1d2038));g.fillRect(0,0,2048,1080);
 g.setFont(new Font("Meiryo",1,32));g.setColor(Color.WHITE);g.drawString(a[0]+String.format("    F%03d",Integer.parseInt(a[1])),36,60);
 g.setFont(new Font("Meiryo",0,26));g.drawString("原画   "+a[3],600,60);
 for(int j=1;j<=3;j++){int x=1040+(j-1)*310;g.setColor(new Color(colors[j]));g.fillRect(x,32,34,34);g.setColor(Color.WHITE);g.drawRect(x,32,34,34);g.drawString(new String[]{"","モデルのみ","原画のみ","一致"}[j],x+52,59);}
 for(int j=0;j<4;j++){g.drawString(parts[j],12,253+226*j);g.drawString(new String[]{"80 px","88 px","160 px","208 px"}[j],12,293+226*j);}
 for(int i=0;i<8;i++){
 int left=162+i*235;
 g.setColor(Color.WHITE);g.drawString(names[i],left+115-g.getFontMetrics().stringWidth(names[i])/2,128);
 if(in[i].readNBytes(buf,0,buf.length)!=buf.length)throw new IOException();
 for(int j=0;j<4;j++){
 for(int p=0;p<51200;p++){
 int b=(buf[4*p+1]&255)<<16|(buf[4*p+2]&255)<<8|(buf[4*p+3]&255);
 int c=((b&mask[j])!=0?1:0)+((refs[(i*97+ref)*51200+p]>>j)&1)*2;
 pixels[p]=colors[c];
 }
 int y0=144+226*j;
 int width=j==0?80:j==1?88:j==2?160:208,high=width*222/231;
 for(int k=0;k<pixels.length;k++)if(pixels[k]!=colors[0]&&(k/256>=high||k%256<128-width/2||k%256>=128+width/2))throw new Error(line+" "+i+" "+j+" "+(k%256-128)+" "+k/256);
 g.drawImage(tile,left,y0,left+231,y0+222,128-width/2,0,128+width/2,high,null);
 }
 }
 System.out.write(((DataBufferByte)img.getRaster().getDataBuffer()).getData());
 }
 System.out.flush();
 }
}
