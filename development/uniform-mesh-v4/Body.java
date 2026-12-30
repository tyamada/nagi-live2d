package uniform;
import com.live2d.cubism.doc.model.*;
import com.live2d.cubism.doc.model.id.*;
import com.live2d.graphics3d.rendering.RenderType;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.awt.image.*;
import javax.imageio.ImageIO;
class Body extends Make{
 public static void main(String[] args){try{run(Path.of(args[0]));}catch(Throwable e){e.printStackTrace();System.exit(1);}System.exit(0);}
 static void run(Path path)throws Exception{
  dir=path;
  m=CModelSource.Companion.a(dir.resolve("NagiBaseMeshV17.cmo3").toFile(),false);
  var model=m.createModelInstance(RenderType.NORMAL);m.updateModelInstances();
  for(boolean f:new boolean[]{false,true}){
   var rows=Files.readAllLines(dir.resolve(f?"../parts-v1/reserve.csv":"../parts-v1/layers.csv"));rows.remove(0);
   for(var row:rows){var a=row.split(",");parts.add(new Part(row,new BufferedImage(Integer.parseInt(a[4]),Integer.parseInt(a[5]),2),f));}
  }
  additions();
  extra("DomeTone","WarpCrown","ParamLHead",222,504,82,178,92,0xa07973,"tone");
  for(String s:List.of("R","L"))extra("EarLight"+s,"WarpEar"+s,"ParamAHead",206,s.equals("R")?501:651,210,33,54,0xffe5d8,"soft");
  var cache=m.getTextureManager().getTextureAtlases().get(0);
  if(cache.getCachedAtlasImage()==null){var cl=Class.forName("com.live2d.util.a.a");cache.getClass().getMethod("updateTexture",boolean.class,boolean.class,cl).invoke(cache,true,true,cl.getMethod("e").invoke(null));}
  cache.getCachedAtlasImage().getImage().writeImage(new File("bodyAtlas.png"));var img=ImageIO.read(new File("bodyAtlas.png"));
  var rows=Files.readAllLines(dir.resolve("mesh.csv"));rows.remove(0);
  var map=new HashMap<String,Part>();for(var p:parts)map.put(p.name,p);parts.clear();
  for(var row:rows){var a=row.split(",");var p=map.get(a[0]);var src=model.getArtMesh(p.id).getSource();p.tri=src.getIndices();p.uv=src.getUvs();
   p.rgba=img.getRGB(Integer.parseInt(a[6]),Integer.parseInt(a[7]),p.w,p.h,null,0,p.w);parts.add(p);}
  var poses=Files.readAllLines(Path.of("bodyposes.txt"));var ids=poses.remove(0).split(" ");
  var test=Files.readAllLines(dir.resolve("frames.csv"));int j=1;
  try(var o=new DataOutputStream(new BufferedOutputStream(new java.util.zip.DeflaterOutputStream(new FileOutputStream("body.dat"),new java.util.zip.Deflater(1),65536)))){
   var bytes=new byte[5*N];var buf=java.nio.ByteBuffer.wrap(bytes);
   for(var line:poses){
    var a=line.split(" ");
    for(int k=0;k<ids.length;k++)model.getParameterSet().setValue(new CParameterId(ids[k]),Float.parseFloat(a[k+1]));
    m.updateModelInstances();Arrays.fill(owner,0);Arrays.fill(mask,(byte)0);Arrays.fill(result,0);overlap=inverted=0;
    int k=0;for(var p:parts)paint(p,model,++k);
    var r=test.get(++j).split(",");
    if(overlap!=Integer.parseInt(r[6])||inverted!=Integer.parseInt(r[9]))throw new Error(line.substring(0,9)+" "+overlap+" "+r[6]);
    o.writeUTF(a[0]);buf.clear();buf.asIntBuffer().put(result);
    for(int i=0;i<N;i++)bytes[4*N+i]=(byte)owner[i];o.write(bytes);
   }
  }System.out.println("verified "+poses.size());
 }
}
