import java.awt.*;
import java.awt.image.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
class Layers {
 static double n(String[] r,int i){return Double.parseDouble(r[i]);}
 public static void main(String[] args)throws Exception{
  var panel=new BufferedImage(1280,3000,1);var g=Overlay.draw(panel);
  g.setColor(new Color(Overlay.navy));g.fillRect(0,0,1280,3000);
  String[] heads={"原画 v60","v15  中心の奥行き","v16  中心の奥行き","v16  表示順"};
  for(int j=0;j<4;j++)Overlay.text(g,heads[j],320*j+12,34,21,0xffffff);
  var edges=Files.readAllLines(Path.of("edges.csv"));var bands=Files.readAllLines(Path.of("bands.csv"));int top=54;
  var depths=new HashMap<String,Double>();
  var names=new HashMap<String,String>();
  for(var l:Files.readAllLines(Path.of("binding.csv"))){var r=l.split(",");names.put(r[0]+r[1],r[2]);}
  for(var l:Files.readAllLines(Path.of("display.csv"))){var r=l.split(",");if(r[0].equals("90")||r[0].equals("270"))depths.put((r[0].equals("90")?"left90":"right90")+r[1],n(r,3));}
  for(String v:new String[]{"right135","left135","left90","right90"}){
   var ids=new ArrayList<String>();var col=new HashMap<String,Color>();
   for(var l:Files.readAllLines(Path.of("../hair-model-v60/locks.csv"))){
    String[] r=l.split(",");if(r[0].equals(v)&&r[1].startsWith("B")){ids.add(r[1]);col.put(r[1],Color.decode(r[2]));}
   }
   Overlay.text(g,v+"    /    "+String.join("   ›   ",ids),12,top+18,18,0xacdedc);
   int y0=top+30;
   var src=ImageIO.read(new java.io.File("../hair-model-v60/art/"+v+"/back.png"));
   for(int j=0;j<4;j++){
    int a=j*320+3;g.setColor(new Color(0xeef2f5));g.fillRect(a,y0,314,690);
    if(j==0){g.drawImage(src,a,y0,a+314,y0+690,339,69,653,759,null);continue;}
    var map=new HashMap<String,ArrayList<String[]>>();
    for(String line:Files.readAllLines(Path.of((j==1?"../hair-skeleton-v15/":"")+"projection.csv"))){
     String[] r=line.split(",");if(r[0].equals(v)&&ids.contains(r[1]))map.computeIfAbsent(r[1],key->new ArrayList<>()).add(r);
    }
    for(int y=69;y<759;y++){
     var row=new LinkedHashMap<String,double[]>();
     for(String id:ids){
      var p=map.get(id);
      for(int t=1;t<p.size();t++){
       var u=p.get(t-1);var w=p.get(t);
       if(y<n(u,4)||y>n(w,4))continue;
       double f=(y-n(u,4))/(n(w,4)-n(u,4));
       double[] val=new double[7];for(int h:new int[]{3,5,6})val[h]=n(u,h)*(1-f)+n(w,h)*f;
       row.put(id,val);
      }
     }
     var order=new ArrayList<>(row.keySet());

     if(j==1||j==2)order.sort(Comparator.comparingDouble(id->row.get(id)[5]));
     if(j==3&&v.endsWith("90"))order.sort(Comparator.comparingDouble(id->depths.get(v+names.get(v+id)+"_01")));
     for(var id:order){
      var r=row.get(id);int x=a-339+(int)Math.rint(r[3]-r[6]/2),b=y0+y-69;
      g.setColor(col.get(id));g.fillRect(x,b,(int)Math.rint(r[6]),1);
      g.setColor(new Color(0x502a55));g.fillRect(x,b,1,1);g.fillRect(x+(int)Math.rint(r[6]),b,1,1);
     }
    if(j==3)for(String line:edges){
      String[] r=line.split(",");
      if(!r[0].equals(v)||Integer.parseInt(r[1])!=y)continue;
      g.setColor(col.get(r[3]));g.fillRect(a-339+Integer.parseInt(r[2]),y0+y-69,1,1);
    }
    if(j==3)for(String line:bands){
      String[] r=line.split(",");
      if(!r[0].equals(v)||Integer.parseInt(r[1])!=y||!r[7].equals("1"))continue;
      if((panel.getRGB(a-339+Integer.parseInt(r[2]),y0+y-69)&0xffffff)==0xeef2f5)continue;
      g.setColor(col.get(r[3]));g.fillRect(a-339+Integer.parseInt(r[2]),y0+y-69,1,1);
     }}
   }
   top+=735;
  }
  g.dispose();ImageIO.write(panel,"png",new java.io.File("layers.png"));
 }
}