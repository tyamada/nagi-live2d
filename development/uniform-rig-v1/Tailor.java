package nagi;
import com.live2d.type.*;
import com.live2d.cubism.doc.model.*;
import com.live2d.cubism.doc.model.deformer.*;
import com.live2d.cubism.doc.model.deformer.rotation.*;
import com.live2d.cubism.doc.model.deformer.warp.*;
import com.live2d.cubism.doc.model.param.*;
import com.live2d.cubism.doc.model.id.*;
import com.live2d.graphics3d.rendering.RenderType;
import java.nio.file.*;
import java.io.*;
import java.util.*;
public class Tailor {
 static final File file=new File("NagiUniformRig.cmo3");
 record Dial(float zero,float span,String id){
  Dial(String[] a,int j){this(Float.parseFloat(a[j]),Float.parseFloat(a[j+1]),a[j+2]);}
  float at(Map<String,Float> state){return zero+span*state.getOrDefault(id,0f);}
 }
 record Unit(String name,String parent,boolean pivot,float half,Dial turn,Dial x,Dial y,Dial shape){
  Unit(String[] a){this(a[1],a[2],a[4].equals("1"),Float.parseFloat(a[5]),new Dial(a,6),new Dial(a,9),new Dial(a,12),new Dial(a,15));}
 }
 Map<String,Unit> units=new LinkedHashMap<>();
 Map<String,CParameterSource> params=new LinkedHashMap<>();
 Map<CParameterGuid,String> lookup=new HashMap<>();
 Map<String,CRotationDeformerSource> joints=new HashMap<>();
 CModelSource source;
 void parameter(String[] a){
  var p=new CParameterSource();
  p.setGuid(new CParameterGuid(UUID.randomUUID()));p.setId(new CParameterId("ParamU_"+a[1]));p.setName(a[1]);
  p.setMinValue(Float.parseFloat(a[2]));p.setMaxValue(Float.parseFloat(a[3]));p.setDefaultValue(0);p.setDecimalPlaces(6);
  int i=params.size();source.getParameterSourceSet().add(p,i);source.getRootParameterGroup().add(p,i);
  params.put(a[1],p);lookup.put(p.getGuid(),a[1]);
 }
 void register(ACDeformerSource obj,String label,String parent,ACDeformerForm f,Dial... inputs){
  obj.setId(new CDeformerId(label));obj.setLocalName(label);
  if(joints.containsKey(parent))obj.setTargetDeformerGuid(joints.get(parent).getGuid());
  f.setOpacity(1);f.setGuid(new CFormGuid(UUID.randomUUID()));
  if(obj instanceof CWarpDeformerSource w)w.getKeyforms().add((CWarpDeformerForm)f);
  else ((CRotationDeformerSource)obj).getKeyforms().add((CRotationDeformerForm)f);
  var root=source.getRootPart();root.addChild(obj,root.getChildren().size());
  var grid=obj.getKeyformGridSource();grid.setInitialKeyform(f.getGuid());f.setup(source,obj);grid.setup(obj);
  for(Dial d:inputs)if(d.span!=0){
   var p=params.get(d.id);
   var guid=p.getGuid();
   grid.addKey(p.getMinValue(),guid);grid.addKey(p.getMaxValue(),guid);
   if(p.getMinValue()<0&&p.getMaxValue()>0)grid.addKey(0,guid);
  }
 }
 Map<String,Float> state(com.live2d.cubism.doc.model.interpolator.KeyformOnGrid q){
  Map<String,Float> v=new HashMap<>();
  for(var d:q.a().a())v.put(lookup.get(d.getParameterGuid()),d.getValue());
  return v;
 }
 void attach(Unit n){
  var parent=units.getOrDefault(n.parent,n);
  Dial fixed=new Dial(0,0,"-");
  Dial ox=n.parent.equals("waist")?fixed:parent.x, oy=n.parent.equals("waist")?fixed:parent.y;
  var r=new CRotationDeformerSource(source);
  var init=new CRotationDeformerForm();init.setScale(1);
  r.setCircleRadiusOnCanvas(6);r.setHandleLengthOnCanvas(n.pivot?14:Math.max(8,n.x.zero));
  register(r,"AxisU_"+n.name,n.parent,init,n.turn,ox,oy);
  joints.put(n.name,r);
  for(var q:r.getKeyformGridSource().getKeyformsOnGrid()){
   var v=state(q);var f=r.getKeyForm(q.b());
   f.setAngle(n.turn.at(v));f.setScale(1);
   f.setOriginX(ox.at(v));f.setOriginY(oy.at(v));
  }
  if(n.parent.equals("-"))return;
  var w=new CWarpDeformerSource(source);w.setCol(2);w.setRow(2);w.setQuadTransform(true);
  var seed=new CWarpDeformerForm();seed.setPositions(new float[18]);
  register(w,"GridU_"+n.name,n.name,seed,n.x,n.y,n.shape);
  for(var q:w.getKeyformGridSource().getKeyformsOnGrid()){
   var v=state(q);
   float x=n.x.at(v),y=n.y.at(v),h=n.half,wide=h;
   if(n.name.startsWith("Eye"))h=14-13*n.shape.at(v);
   if(n.name.equals("Lips"))h=1.5f+10*n.shape.at(v);
   float[] mesh=new float[18];
   for(int i=0;i<9;i++){
    float t=(i%3)*.5f;
    mesh[2*i]=n.pivot?x+(2*t-1)*wide:x*t;
    mesh[2*i+1]=(n.pivot?y:y*t)+(i/3-1)*h;
   }
   w.getKeyForm(q.b()).setPositions(mesh);
  }
 }
 void run()throws Exception{
  source=new CModelSource("Nagi Uniform Rig v1",true);
  source.getCanvas().setPixelSize(1184,1586);
  for(String l:Files.readAllLines(Path.of("build.txt"))){
   var a=l.split(" ");
   if(a[0].equals("P"))parameter(a);else units.put(a[1],new Unit(a));
  }
  source.setup();units.values().forEach(this::attach);source.setup();
  if(!source.saveModel(file,false))throw new IOException("save");
  var doc=CModelSource.Companion.a(file,false);
  var player=doc.createModelInstance(RenderType.NORMAL);
  System.out.println("Reloaded "+player.getAllDeformers().size()+" deformers, "+doc.getParameterSourceSet().getSources().size()+" parameters");
  try(var log=new PrintWriter("readback.csv")){
   for(String line:Files.readAllLines(Path.of("play.txt"))){
    String[] fields=line.split(" ");int i=1;
    for(var p:params.values())player.getParameterSet().setValue(p.getId(),Float.parseFloat(fields[i++]));
    doc.updateModelInstances();
    for(Unit n:units.values()){
     var rot=(CRotationDeformer)player.getDeformer(new CDeformerId("AxisU_"+n.name));
     var f=rot.getCalculatedForm();
     float a=f.getOriginX(),b=f.getOriginY(),x=a,y=b,height=0;
     if(!n.parent.equals("-")){
      var d=(CWarpDeformer)player.getDeformer(new CDeformerId("GridU_"+n.name));
      var pts=d.getCalculatedForm().getPositions();
      int j=n.pivot?8:10;x=pts[j];y=pts[j+1];height=(float)Math.hypot(pts[2]-pts[8],pts[3]-pts[9]);
      if(!n.pivot&&Math.hypot(pts[6]-a,pts[7]-b)>.02)throw new IOException(n.name);
     }
     log.println(fields[0]+","+n.name+","+a+","+b+","+x+","+y+","+height);
    }
   }
  }
 }
 public static void main(String[] args){try{new Tailor().run();System.exit(0);}catch(Throwable e){e.printStackTrace();System.exit(1);}}
}
