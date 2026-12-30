import java.awt.*;import java.awt.image.*;import java.io.*;import javax.imageio.*;import java.nio.file.*;
class Review{
 public static void main(String[] args)throws Exception{
  String[] times="wave-041 explain-025 bow-040 shift-028 turn-024 mouth-036".split(" ");
  String[] labels="あいさつ 説明 お礼 左右の重心移動 顔の左右往復 口の開閉".split(" ");
  String[] angles="正面 左前45° 左側面 左後ろ45° 背面 右後ろ45° 右側面 右前45°".split(" ");
  var out=new BufferedImage(1440,1068,1);var g=out.createGraphics();Hair.quality(g);
  g.setColor(new Color(0xeaf1f7));g.fillRect(0,0,1440,1068);
  for(int j=0;j<6;j++){
   int x=j%3*480,y=j/3*534;
   g.setColor(Color.WHITE);g.fillRoundRect(x+8,y+8,464,518,20,20);
   g.setColor(new Color(0x153655));g.setFont(new Font("Yu Gothic",1,20));g.drawString(labels[j]+"   F"+times[j].split("-")[1],x+28,y+43);
   for(int k=0;k<2;k++){var pic=ImageIO.read(new File((k==0?"art/":"bones/")+times[j]+"-front.png"));
    if(k==0)g.drawImage(pic,x+7,y+72,x+274,y+497,95,0,1090,1586,null);
    else g.drawImage(pic,x+248,y+67,x+465,y+501,390,0,800,820,null);}
  }
  g.dispose();ImageIO.write(out,"png",new File("overview.png"));
  for(String key:times){
   var board=new BufferedImage(1560,1180,1);g=board.createGraphics();Hair.quality(g);g.setColor(new Color(0xedf3f8));g.fillRect(0,0,1560,1180);
   for(int i=0;i<8;i++){
    int x=i%4*390,y=i/4*590;var pic=ImageIO.read(new File("bones/"+key+"-"+Hair.names[i]+".png"));int cx=592;if(key.startsWith("bow"))cx-=Math.round((float)(252*Math.sin(i*Math.PI/4)));
    g.setColor(new Color(0x153655));g.setFont(new Font("Yu Gothic",1,18));g.drawString(angles[i]+"    "+key,x+16,y+32);g.drawImage(pic,x,y+45,x+390,y+585,cx-325,0,cx+325,900,null);
   }
   g.dispose();ImageIO.write(board,"jpg",new File(key+".jpg"));
  }
 }
}
