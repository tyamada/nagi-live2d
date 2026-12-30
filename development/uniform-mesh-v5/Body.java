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
  var source=m;var originalModel=model;
  var order=new HashMap<String,Integer>();
  var rows0=Files.readAllLines(dir.resolve("mesh.csv"));rows0.remove(0);
  m=CModelSource.Companion.a(dir.resolve("NagiBaseMeshV17.cmo3").toFile(),false);
  var copy=m.createModelInstance(RenderType.NORMAL);m.updateModelInstances();
  try(var log=new PrintWriter("stack.csv")){
   log.println("name,original,paired");
   for(String row:rows0){
    var z=row.split(",");int old=Integer.parseInt(z[3]);
    boolean finger=z[0].matches(".*(Wrist|Knuckles|Palm|Thumb|Index|Middle|Little|Ring|Spread|Web).*");
    int n=old>=203?old+160:finger?(old==50?270:old+125):old;
    order.put(z[0],n);log.println(z[0]+","+old+","+n);
    if(n!=old)for(var form:copy.getArtMesh(new CDrawableId(z[0])).getSource().getKeyforms())form.setDrawOrder(n);
   }
  }
  var out=new File("NagiBaseV17-UniformV5.cmo3");if(!m.saveModel(out,false))throw new IOException();
  m=CModelSource.Companion.a(out,false);model=m.createModelInstance(RenderType.NORMAL);m.updateModelInstances();
  var cache=m.getTextureManager().getTextureAtlases().get(0);
  if(cache.getCachedAtlasImage()==null){var cl=Class.forName("com.live2d.util.a.a");cache.getClass().getMethod("updateTexture",boolean.class,boolean.class,cl).invoke(cache,true,true,cl.getMethod("e").invoke(null));}
  cache.getCachedAtlasImage().getImage().writeImage(new File("bodyAtlas.png"));var img=ImageIO.read(new File("bodyAtlas.png"));
  var rows=Files.readAllLines(dir.resolve("mesh.csv"));rows.remove(0);
  var map=new HashMap<String,Part>();for(var p:parts)map.put(p.name,p);parts.clear();
  for(var row:rows){var a=row.split(",");var p=map.get(a[0]);var src=model.getArtMesh(p.id).getSource();p.tri=src.getIndices();p.uv=src.getUvs();
   p.rgba=img.getRGB(Integer.parseInt(a[6]),Integer.parseInt(a[7]),p.w,p.h,null,0,p.w);parts.add(p);}
  var poses=Files.readAllLines(Path.of("bodyposes.txt"));var ids=poses.remove(0).split(" ");
  var test=Files.readAllLines(dir.resolve("frames.csv"));int j=1;
  try(var o=new DataOutputStream(new BufferedOutputStream(new java.util.zip.DeflaterOutputStream(new FileOutputStream("planes.dat"),new java.util.zip.Deflater(1),65536)))){
   var bytes=new byte[4*N];var buf=java.nio.ByteBuffer.wrap(bytes);
   parts.sort(Comparator.comparingInt(p->order.get(p.name)));
   for(var line:poses){
    var a=line.split(" ");
    for(int k=0;k<ids.length;k++)model.getParameterSet().setValue(new CParameterId(ids[k]),Float.parseFloat(a[k+1]));
    for(int k=0;k<ids.length;k++)originalModel.getParameterSet().setValue(new CParameterId(ids[k]),Float.parseFloat(a[k+1]));
    source.updateModelInstances();m.updateModelInstances();
    for(var p:parts){
     var ref=originalModel.getArtMesh(p.id).getCalculatedForm();var act=model.getArtMesh(p.id).getCalculatedForm();
     if(!Arrays.equals(ref.getPositions(),act.getPositions())||ref.getOpacity()!=act.getOpacity()||act.getDrawOrder()!=order.get(p.name))throw new Error(p.name+" "+act.getDrawOrder());
    }
    o.writeUTF(a[0]);Arrays.fill(mask,(byte)0);Arrays.fill(owner,0);overlap=inverted=0;
    int k=0;
    for(int lim:new int[]{200,310,600}){
     Arrays.fill(result,0);
     while(k<parts.size()&&order.get(parts.get(k).name)<lim){var p=parts.get(k);paint(p,model,++k);}
     buf.clear();buf.asIntBuffer().put(result);o.write(bytes);
    }
    var r=test.get(++j).split(",");
    if(overlap!=Integer.parseInt(r[6])||inverted!=Integer.parseInt(r[9]))throw new Error(a[0]);
   }
  }System.out.println("verified "+poses.size());
 }
}
