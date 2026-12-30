package uniform;
import com.live2d.cubism.doc.model.*;
import com.live2d.cubism.doc.model.id.*;
import com.live2d.cubism.doc.model.param.*;
import com.live2d.cubism.doc.model.deformer.warp.*;
import com.live2d.cubism.doc.model.deformer.rotation.*;
import com.live2d.cubism.doc.model.drawable.artMesh.*;
import com.live2d.cubism.doc.model.extension.textureInput.*;
import com.live2d.cubism.doc.model.texture.modelImage.CModelImage;
import com.live2d.cubism.doc.model.texture.textureAtlas.CTextureAtlas;
import com.live2d.doc.CoordType;
import com.live2d.graphics.CImageResource;
import com.live2d.graphics3d.editableMesh.*;
import com.live2d.graphics3d.rendering.RenderType;
import com.live2d.graphics3d.type.GVector2;
import com.live2d.type.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import javax.imageio.ImageIO;

public class Weave {
 static final double S=1442./1521;
 static float X(double a){return (float)(592+(a-496)*S);}
 static float Y(double b){return (float)(1529+(b-1525)*S);}
 static String[] ids;
 static CModelSource doc,base,bent;
 static CModel idle,bow;
 static CTextureAtlas atlas;
 static int left=8,top=8,rowH;
 static void apply(CModelSource src,CModel ins,String line){
  String[] fields=line.split(" ");
  for(int i=0;i<ids.length;i++)ins.getParameterSet().setValue(new CParameterId(ids[i]),Float.parseFloat(fields[i+1]));
  src.updateModelInstances();
 }
 static double mix(double a,double b,double t){return a+(b-a)*Math.max(0,Math.min(1,t));}
 static double dy(String name){
  var id=new CDeformerId("GridU_"+name);
  int ix=name.equals("pleat00Band")?9:11;
  return ((CWarpDeformer)bow.getDeformer(id)).getCalculatedForm().getPositions()[ix]-((CWarpDeformer)idle.getDeformer(id)).getCalculatedForm().getPositions()[ix];
 }
 static double arc(double x,double y,boolean belt){
  double t=Math.max(0,Math.min(1,(y-616)/278)),u=Math.abs(x-496)/mix(95,155,t);
  double v=Math.min(4,Math.asin(Math.min(1,u))*8/Math.PI);
  int k=Math.min(3,(int)v);
  String suffix=belt?"Band":"Hem";
  return mix(dy("pleat0"+k+suffix),dy("pleat0"+(k+1)+suffix),v-k);
 }
 static double bend(String name,double x,double y){
  if(name.equals("skirt_Band")){
   double mid=Math.max(0,1-Math.pow((x-496)/97.,2));
   return arc(x,y,true)-mid*mix(57,3,(y-606)/30);
  }
  if(name.startsWith("skirt"))return mix(arc(x,y,true),arc(x,y,false),(y-619)/119);
  double side=Math.min(1,Math.abs(x-496)/114.);
  double shoulder=mix(dy("collar"),dy("Ryoke"),side);
  double chest=mix(dy("placket"),dy("chest"),side);
  double waist=mix(dy("tuck"),dy("seam2"),side*side);
  if(y<460)return mix(shoulder,chest,(y-351)/109);
  if(y<606)return mix(chest,waist,(y-460)/146);
  return mix(waist,mix(dy("shirtHem"),dy("hidden2"),side*side),(y-606)/140);
 }
 static class Panel{
  String name,parent;int x,y,w,h,tx,ty,index;CDrawableId id;int[] rgba,tri;float[] uv;
  boolean flex;
  Panel(String row,DataInputStream f)throws Exception{
   String[] a=row.split(",");index=Integer.parseInt(a[0]);name=a[1];id=new CDrawableId("Uniform_"+name);
   x=Integer.parseInt(a[2]);y=Integer.parseInt(a[3]);w=Integer.parseInt(a[4]);h=Integer.parseInt(a[5]);
   parent=a[7].split(" ")[0];
   if(name.endsWith("UpperArm"))parent=a[7].split(" ")[1];
   flex=name.startsWith("skirt")||name.matches("shirt_.*(Chest|Waist|Yoke|HiddenHem|Placket|Button[0-9]+|Collar|Knot|Loop|Tail)");
   if(name.equals("shirt_Placket")||name.endsWith("Button135"))parent="GridU_chest";
   if(name.startsWith("skirt_"))parent="GridU_pleat00Band";
   if(name.endsWith("Waist"))parent="GridU_chest";
   rgba=new int[w*h];
   for(int shift:new int[]{16,8,0,24})for(int i=0;i<w*h;i++)rgba[i]|=f.readUnsignedByte()<<shift;
  }
  int order(){return 200+index+(name.matches("shirt_[RL](Forearm|Wrist|Cuff|Snap)")?100:0);}
  void build(){
   if(left+w+8>2048){left=8;top+=rowH+16;rowH=0;}
   tx=left;ty=top;rowH=Math.max(rowH,h);left+=w+16;
   if(top+h>2040)throw new Error();
   var im=new BufferedImage(w,h,2);im.setRGB(0,0,w,h,rgba,0,w);
   var tex=CModelImage.Companion.a(doc,name,new CImageResource(im,false),"Uniform",new CModelImageGuid(UUID.randomUUID()));
   var entry=new CTextureAtlas.ModelImageEntry(atlas,tex.getGuid(),new CAffine());
   entry.setupWithModelImageLocalToAtlasTransform(new CAffine(AffineTransform.getTranslateInstance(tx,ty)));
   atlas.getModelImages().add(entry);
   var mesh=new CArtMeshSource(doc);mesh.setId(id);mesh.setLocalName(name);
   var anchor=new CDeformerId(parent);
   mesh.setTargetDeformerGuid(doc.getDeformerSource(anchor).getGuid());
   doc.getRootPart().addChild(mesh,doc.getRootPart().getChildren().size());
   var ext=new CTextureInputExtension(mesh);mesh.addExtension(ext,0);
   ext.addTextureInput(new CTextureInput_ModelImage(ext,tex));
   var region=new CTextureInput_TextureAtlasRegion(ext,atlas);
   region.setAtlasLocalToCanvasTransform(new CAffine(new AffineTransform(S,0,0,S,X(x-tx),Y(y-ty))));
   ext.addTextureInput(region);ext.setCurrentTextureInputData(region);
   mesh.setTextureState(com.live2d.cubism.doc.model.drawable.TextureState.TEXTURE_ATLAS);mesh.setVisible(true);
   var edit=new GEditableMesh2();edit.setCoordType(new CoordType("Canvas"));edit.setUseDelaunayTriangulation(false);
   int pitch=name.matches(".*(Elbow|Forearm|Hose|Cuff|Collar)")?5:Math.min(12,Math.max(4,Math.min(w,h)/6)),nx=(w+pitch-1)/pitch,ny=(h+pitch-1)/pitch;
   var pts=new LinkedHashMap<Integer,Integer>();var tris=new ArrayList<Integer>();var edges=new TreeSet<Long>();
   boolean seam=index==18||index==19;
   var xs=new TreeSet<Integer>();var ys=new TreeSet<Integer>();
   for(int i=0;i<=nx;i++)xs.add(w*i/nx);
   for(int j=0;j<=ny;j++)ys.add(h*j/ny);
   int[][] spots=switch(index){
    case 18->new int[][]{{383,367},{347,486}};
    case 19->new int[][]{{398,575},{395,595},{340,565}};
    case 21->new int[][]{{346,733},{345,735},{342,738},{341,740},{340,742}};
    default->new int[][]{};
   };
   for(var spot:spots)for(int d:new int[]{-2,0,1,3}){
    xs.add(spot[0]+d-x);ys.add(spot[1]+d-y);
   }
   if(index==63)ys.add(619-y);
   var xxGrid=xs.toArray(Integer[]::new);var yyGrid=ys.toArray(Integer[]::new);
   for(int j=0;j<ys.size()-1;j++)for(int i=0;i<xs.size()-1;i++){
    int l=xxGrid[i],r=xxGrid[i+1],t=yyGrid[j],b=yyGrid[j+1];
    boolean hit=false;for(int u=t;u<b&&!hit;u++)for(int v=l;v<r;v++)if(rgba[u*w+v]>>>24!=0){hit=true;break;}
    if(!hit)continue;
    int[] corners={l+t*512,r+t*512,r+b*512,l+b*512};
    if(index==63&&t+y>=619)for(int h0=0;h0<4;h0++)corners[h0]+=512*512;
    int[] ix=new int[4];for(int k=0;k<4;k++)ix[k]=pts.computeIfAbsent(corners[k],v->pts.size());
    int off=(i+j)%2;
    for(int k:new int[]{0,1,2,2,3,0})tris.add(ix[(k+off)%4]);
    for(int k=0;k<5;k++){
     int a=ix[(k+off)%4],b2=ix[(k+off+(k==4?2:1))%4];
     edges.add(((long)Math.min(a,b2)<<32)|Math.max(a,b2));
    }
   }
   tri=tris.stream().mapToInt(n->n).toArray();uv=new float[pts.size()*2];float[] local=uv.clone(),low=uv.clone(),rounded=uv.clone(),folded=uv.clone();
   for(var e:pts.entrySet()){
    int u=x+e.getKey()%512,v=y+e.getKey()/512%512,i=e.getValue();
    float a=X(u),b=Y(v);uv[i*2]=a;uv[i*2+1]=b;
    edit.addPoint(a,b,MPoint2.PointType.NORMAL,i+1);
    var q=idle.getDeformer(anchor).transformCanvasToLocal(new GVector2(a,b),new GVector2(),0);
    local[i*2]=q.getX();local[i*2+1]=q.getY();
    if(name.endsWith("Elbow")){
     boolean right=name.contains("_R");
     double end=mix(0,1,(v-598)/39.);
     double center=(right?362:630)+(right?-1:1)*.24*(v-605);
     double radial=Math.min(1,Math.abs(u-center)/33);
     double drop=(15*radial*radial+3)*end;
     double px=(right?19.18*mix(.37,1,(v-589)/18.)*mix(0,1,(u-center)/29.):0)+center+(u-center)*(1-.27*end*end)+(right?1:-1)*drop*.24;

     var adj=idle.getDeformer(anchor).transformCanvasToLocal(new GVector2(X(px),Y(v-drop)),new GVector2(),0);
     rounded[i*2]=adj.getX();rounded[i*2+1]=adj.getY();
     double theta=Math.toRadians(right?-32.24:17.09)*mix(0,1,(v-591)/38.);
     double cx=right?361.84:630.16,cy=605;
     double xx=cx+(u-cx)*Math.cos(theta)-(v-cy)*Math.sin(theta);
     double yy=cy+(u-cx)*Math.sin(theta)+(v-cy)*Math.cos(theta);
     adj=idle.getDeformer(anchor).transformCanvasToLocal(new GVector2(X(xx),Y(yy)),new GVector2(),0);
     folded[i*2]=adj.getX();folded[i*2+1]=adj.getY();
    }
    if(flex){
     float fx=a,fy=(float)(b+bend(name,u,v));
     double mid=Math.max(0,1-Math.pow((u-496)/97.,2));
     if(index==32||index==33)fy-=16*mix(1,0,(v-360)/52.)*mix(1,0,(Math.abs(u-496)-79)/43.);
     if(index==32||index==33)fx+=(index==32?1:-1)*6*mix(1,0,Math.abs(u-496)/40.)*mix(1,0,(v-370)/48.);
     if(index==63){
      boolean lower=e.getKey()>=512*512;
      fy=(float)(b+arc(u,v,true)-mid*(lower?mix(11,3,(v-619)/17.):mix(57,46,(v-606)/13.)));
     }else if(index>=55)fy-=mid*47*mix(1,0,(v-625)/115.);
     if(index==36||index==37)fx=X(u+(index==36?-1:1)*4*mix(0,1,(Math.abs(u-496)-64)/23.)*mix(0,1,(v-553)/24.)*mix(1,0,(v-598)/17.));
     double side=Math.abs(u-496)/54.;
     if(name.endsWith("Collar")){
      fx=X(496+(u-496)*1.16+(name.contains("_R")?4:-4));
      fy=Y(451+(v-377)*.57-25*side*side);
     }else if(name.endsWith("Loop")){
      fx=X(496+(u-496)*(1.21-.16*Math.pow((v-405)/26.,2)));
      fy=Y(524+(v-405)*(.82-.23*Math.pow((side-0.58)*1.8,2))-2*side);
     }else if(name.endsWith("Knot")){
      fx=X(496+(u-496)*(1.24-.46*Math.pow((v-398)/13.,2)));
      fy=Y(531+(v-398)*(.94-.27*Math.pow((u-496)/11.,2)));
     }else if(name.endsWith("Tail")){
      fx=X(496+(u-496)*.81);
      fy=Y(523+(v-398)*1.18);
     }
     q=bow.getDeformer(anchor).transformCanvasToLocal(new GVector2(fx,fy),new GVector2(),0);
     low[i*2]=q.getX();low[i*2+1]=q.getY();
    }
   }
   for(long pair:edges)edit.addEdge((int)(pair>>32),(int)pair,MEdge.EdgeType.USER_TRIANGULATION,false,false);
   edit.setNextPointUid(pts.size()+1);mesh.setEditableMesh(edit);mesh.setUvs(uv);mesh.setPositions(uv.clone());mesh.setIndices(tri);
   var form=new CArtMeshForm(mesh,order(),1,local,new CoordType("DeformerLocal"));
   mesh.getKeyforms().add(form);var grid=mesh.getKeyformGridSource();grid.setInitialKeyform(form.getGuid());form.setup(doc,mesh);grid.setup(mesh);
   boolean wrist=index==22,leftArm=index==26||index==25;
   if(leftArm||wrist||seam||name.matches("shirt_R(Cuff|Snap)|shirt_[RL]Forearm|socks_RHose")){
    boolean ankle=name.endsWith("Hose"),sleeve=name.endsWith("Forearm"),right=name.contains("_R");
    String driver="ParamU_"+(leftArm?"Turn_Lsleeve":wrist?"Turn_ClothRforearm":seam?"Turn_Rsleeve":ankle?"Span_waist":sleeve?(right?"Turn_ClothRforearm":"Turn_Lforearm"):"Span_ClothRedge");
    var par=doc.getParameterSourceSet().getSources().stream().filter(z->z.getId().toString().equals(driver)).findFirst().orElseThrow();
    grid.addKey(0,par.getGuid());
    if(par.getMinValue()<0)grid.addKey(par.getMinValue(),par.getGuid());
    if(par.getMaxValue()>0)grid.addKey(par.getMaxValue(),par.getGuid());
    if(index==18||index==19){grid.addKey(-.14f,par.getGuid());grid.addKey(.35f,par.getGuid());grid.addKey(.78f,par.getGuid());}
    if(seam){grid.addKey(-.003f,par.getGuid());grid.addKey(.003f,par.getGuid());}
    if(wrist||index==21){grid.addKey(.29f,par.getGuid());grid.addKey(.65f,par.getGuid());}
    if(wrist){grid.addKey(.06f,par.getGuid());grid.addKey(-.06f,par.getGuid());}
    if(leftArm){grid.addKey(.45f,par.getGuid());grid.addKey(.016f,par.getGuid());grid.addKey(.08f,par.getGuid());grid.addKey(.16f,par.getGuid());}
    if(!leftArm&&!wrist&&!seam&&!ankle&&!sleeve)for(float key:new float[]{-.85f,-.7f,-.45f,-.2f})grid.addKey(key,par.getGuid());
    if(sleeve){grid.addKey(.12f,par.getGuid());if(right)grid.addKey(-.025f,par.getGuid());}
    for(var key:grid.getKeyformsOnGrid())for(var q:key.a().a()){
     double k=q.getValue();var val=local.clone();
     if(k!=0)for(var e:pts.entrySet()){
      int u=x+e.getKey()%512,v=y+e.getKey()/512%512,i=e.getValue();
      double px=u,py=v;
      if(leftArm){
       if(index==26&&k>0&&k<.12)px-=2.4*mix(1,0,(u-596)/18.)*mix(1,0,Math.abs(v-576)/18.);
      double reach=mix(0,1,(k-.16)/.6);
       px+=reach*8*mix(0,1,(u-603)/29.)*mix(1,0,(v-511)/32.);
      }else if(wrist){
       double w0=mix(1,0,(v-738)/17.);
       px+=w0*(u-322)*.08;
       py-=w0*2;
       double loose=mix(0,1,k/.29)*mix(1,.40,(k-.65)/.35);
       py-=loose*2*w0-mix(0,1,Math.abs(k)/.06)*1.54*w0;
       px+=mix(0,1,Math.abs(k)/.25)*6*mix(0,1,(u-317)/21.)*mix(1,0,(v-754)/27.);
       px+=loose*21*mix(0,1,(u-312+.25*(v-738))/26.)*mix(1,0,(v-739)/40.);
      }else if(seam){
       double bowWeight=mix(0,1,(-k-.003)/.137);
       px-=mix(0,1,(v-382)/35.)*bowWeight*10*mix(1,0,(u-364)/29.)*mix(1,0,(v-514)/30.);
       if(index==19)px+=mix(0,1,(k-.65)/.21)*10*mix(0,1,(u-366)/28.)*mix(0,1,(v-545)/43.);
       if(index==19)px+=mix(0,1,(k-.35)/.43)*12*mix(0,1,(u-366)/28.)*mix(0,1,(v-520)/60.);
       // Narrow single-texel notches while spreading their immediate neighbours.
       for(var a:spots)if(v==a[1]||v==a[1]+1){
        if(u==a[0])px+=a[1]==575?.994:.498;
        if(u==a[0]+1)px-=a[1]==575?0:.498;
       }
      }else if(ankle){
       // Neutralize shin rotation close to the fixed foot only.
       double theta=-k*.0472*mix(0,1,(v-1374)/34.);
       double dx=u-436.506,dy=v-1420.945;
       px+=dx*(Math.cos(theta)-1)-dy*Math.sin(theta);
       py+=dy*(Math.cos(theta)-1)+dx*Math.sin(theta);
      }else if(sleeve){
       double t=Math.min(1,Math.abs(k)/(k<0?.025:.12))*mix(1,0,(v-628)/32.);
       if(right){
        double extra=mix(0,1,k/.29)*mix(1,.40,(k-.65)/.35);
        double gain=mix(0,14,(v-636)/49.)+mix(0,1.8,(v-690)/42.);
        for(var a:spots)if(v==a[1]||v==a[1]+1){
         if(u==a[0])px+=a[1]>=738?.82:.477*extra;
         if(u==a[0]+1)px-=a[1]>=738?.174:.477*extra;
        }
        px+=(mix(0,1,Math.abs(k)/.12)*(5+mix(0,6,(v-700)/39.))+gain*extra)*mix(0,1,(u-346+.36*(v-628))/30.);
       }
       py-=t*6;px+=t*(right?1:-1)*1.55;
      }else{
       double pull=-k,scale=1-.69784*pull;
       double axisX=-.253,axisY=.967;
       double along=(u-310.3)*axisX+(v-801.6)*axisY;
       double lateral=(u-310.3)*axisY-(v-801.6)*axisX;
       double extra=pull*pull*(.55*along-5*(1-lateral*lateral/440.))/scale;
       double taper=.23-.28*Math.pow(Math.min(1,Math.abs(along+8)/23),2);
       px+=axisX*extra+taper*pull*pull*lateral*axisY;
       py+=axisY*extra-taper*pull*pull*lateral*axisX;
      }
      var point=idle.getDeformer(anchor).transformCanvasToLocal(new GVector2(X(px),Y(py)),new GVector2(),0);
      val[i*2]=point.getX();val[i*2+1]=point.getY();
     }
     mesh.getKeyForm(key.b()).setPositions(val);
    }
   }
   if(name.endsWith("Elbow")){
    String driver=name.contains("_R")?"ParamU_Turn_ClothRforearm":"ParamU_Turn_Lforearm";
    var joint=doc.getParameterSourceSet().getSources().stream().filter(z->z.getId().toString().equals(driver)).findFirst().orElseThrow();
    grid.addKey(0,joint.getGuid());grid.addKey(1,joint.getGuid());
    if(joint.getMinValue()<0)grid.addKey(joint.getMinValue(),joint.getGuid());
    for(var key:grid.getKeyformsOnGrid())for(var q:key.a().a()){
     float amount=1;float[] target=q.getValue()==0?local:q.getValue()<0||name.endsWith("LElbow")?folded:rounded;var val=local.clone();
     for(int i=0;i<val.length;i++)val[i]+=amount*(target[i]-val[i]);
     mesh.getKeyForm(key.b()).setPositions(val);
    }
   }
   if(flex){
    var par=doc.getParameterSourceSet().getSources().stream().filter(z->z.getId().toString().equals("ParamU_Lift_pleat00Band")).findFirst().orElseThrow();
    grid.addKey(0,par.getGuid());grid.addKey(1,par.getGuid());
    if(index==63){grid.addKey(.22f,par.getGuid());grid.addKey(.48f,par.getGuid());}
    if(index==36||index==37){grid.addKey(.036f,par.getGuid());grid.addKey(.09f,par.getGuid());grid.addKey(.25f,par.getGuid());}
    for(var key:grid.getKeyformsOnGrid())for(var q:key.a().a()){
     float t=q.getValue();var val=local.clone();
     for(int i=0;i<val.length;i++)val[i]+=t*(low[i]-local[i]);
     if(index==63&&t>0&&t<1){
      // Keep both lips together through the shallow portion of the bow.
      for(var e:pts.entrySet()){
       int u=x+e.getKey()%512,v=y+e.getKey()/512%512,i=e.getValue();
       double mid=Math.max(0,1-Math.pow((u-496)/97.,2));
       boolean lower=e.getKey()>=512*512;
       double h=lower?mix(11,3,(v-619)/17.):mix(57,46,(v-606)/13.);
       double closed=mix(57,3,(v-606)/30.);
       double diff=mid*(h-closed)*(t<.3?1:.62);
       var adj=idle.getDeformer(anchor).transformCanvasToLocal(new GVector2(X(u),Y(v+diff)),new GVector2(),0);
       val[2*i]+=t*(adj.getX()-local[2*i]);val[2*i+1]+=t*(adj.getY()-local[2*i+1]);
      }
     }
     if(t>0&&t<.2f)for(var e:pts.entrySet()){
      int u=x+e.getKey()%512,v=y+e.getKey()/512,i=e.getValue();
      double extra=(index==36?-1:1)*5*mix(0,1,(Math.abs(u-496)-69)/19.)*mix(0,1,(v-553)/26.)*mix(1,0,(v-598)/17.);
      var adj=idle.getDeformer(anchor).transformCanvasToLocal(new GVector2(X(u+extra),Y(v)),new GVector2(),0);
      val[2*i]+=adj.getX()-local[2*i];val[2*i+1]+=adj.getY()-local[2*i+1];
     }
     mesh.getKeyForm(key.b()).setPositions(val);
    }
   }
  }
 }
 static void update(CTextureAtlas t)throws Exception{
  var api=Class.forName("com.live2d.util.a.a");
  t.getClass().getMethod("updateTexture",boolean.class,boolean.class,api).invoke(t,true,true,api.getMethod("e").invoke(null));
 }
 static void run(Path dev)throws Exception{
  Locale.setDefault(Locale.ROOT);
  var ps=dev.resolve("uniform-parts-v1");var rig=dev.resolve("uniform-rig-v1/NagiUniformRig.cmo3").toFile();
  var panels=new ArrayList<Panel>();var rows=Files.readAllLines(ps.resolve("layers.csv"));rows.remove(0);
  try(var f=new DataInputStream(new BufferedInputStream(new FileInputStream("pixels.bin")))){
   for(var row:rows)panels.add(new Panel(row,f));
  }
  var poses=Files.readAllLines(Path.of("poses.txt"));ids=poses.remove(0).split(" ");
  int control=Arrays.asList(ids).indexOf("ParamU_Lift_pleat00Band")+1;
  base=CModelSource.Companion.a(rig,false);idle=base.createModelInstance(RenderType.NORMAL);base.updateModelInstances();
  bent=CModelSource.Companion.a(rig,false);bow=bent.createModelInstance(RenderType.NORMAL);
  apply(bent,bow,poses.stream().filter(line->line.startsWith("bow-")&&Float.parseFloat(line.split(" ")[control])==1).findFirst().orElseThrow());
  doc=CModelSource.Companion.a(rig,false);atlas=new CTextureAtlas(doc,"Uniform",2048,2048);doc.getTextureManager().addTextureAtlas(atlas,0);
  for(var p:panels)p.build();
  doc.setup();update(atlas);
  var out=new File("NagiUniformMesh-v6.cmo3");
  if(!doc.saveModel(out,false))throw new IOException("save");
  doc=CModelSource.Companion.a(out,false);var live=doc.createModelInstance(RenderType.NORMAL);doc.updateModelInstances();
  var cache=doc.getTextureManager().getTextureAtlases().get(0);
  if(cache.getCachedAtlasImage()==null)update(cache);
  cache.getCachedAtlasImage().getImage().writeImage(new File("atlas.png"));
  var img=ImageIO.read(new File("atlas.png"));
  if(live.getAllDeformers().size()!=319||doc.getParameterSourceSet().getSources().size()!=258)throw new Error("rig");
  try(var log=new PrintWriter("mesh.csv");var bin=new DataOutputStream(new BufferedOutputStream(new FileOutputStream("vertices.bin")))){
   log.println("name,parent,order,vertices,triangles,atlasX,atlasY,textureDiff,idleMaxPx,bowCorrection");
   for(var p:panels){
    var mesh=live.getArtMesh(p.id);var src=mesh.getSource();
    if(!Arrays.equals(src.getIndices(),p.tri)||!Arrays.equals(src.getUvs(),p.uv))throw new Error(p.name);
    int diff=0;double max=0;
    var pos=mesh.getCalculatedForm().getPositions();
    for(int i=0;i<pos.length;i++){max=Math.max(max,Math.abs(p.uv[i]-pos[i]));bin.writeFloat(p.uv[i]);}
    for(int i:p.tri)bin.writeInt(i);
    for(int i=0;i<p.rgba.length;i++){
     int c=img.getRGB(p.tx+i%p.w,p.ty+i/p.w);
     if(c!=p.rgba[i]&&((c|p.rgba[i])>>>24)!=0)diff++;
    }
    log.println(p.name+","+p.parent+","+p.order()+","+p.uv.length/2+","+p.tri.length/3+","+p.tx+","+p.ty+","+diff+","+max+","+p.flex);
   }
   if(poses.size()!=511)throw new Error();
   for(String line:poses){
    apply(base,idle,line);apply(doc,live,line);
    for(var d:idle.getAllDeformers()){
     var copy=live.getDeformer(d.getId());
     if(d instanceof CWarpDeformer w){
      if(!Arrays.equals(w.getCalculatedForm().getPositions(),((CWarpDeformer)copy).getCalculatedForm().getPositions()))throw new Error("warp");
     }else{
      var a=((CRotationDeformer)d).getCalculatedForm();var b=((CRotationDeformer)copy).getCalculatedForm();
      if(a.getOriginX()!=b.getOriginX()||a.getOriginY()!=b.getOriginY()||a.getScale()!=b.getScale()||a.getAngle()!=b.getAngle())throw new Error("axis");
     }
    }
    for(var p:panels){if(live.getArtMesh(p.id).getCalculatedForm().getDrawOrder()!=p.order())throw new Error("order");}
    for(var p:panels)for(float x:live.getArtMesh(p.id).getCalculatedForm().getPositions()){
     if(!Float.isFinite(x))throw new Error(line.substring(0,10));bin.writeFloat(x);
    }
   }
   System.out.println("PASS 511 x 319");
  }
 }
 public static void main(String[] args){try{run(Path.of(args[0]));System.exit(0);}catch(Throwable e){e.printStackTrace();System.exit(1);}}
}
