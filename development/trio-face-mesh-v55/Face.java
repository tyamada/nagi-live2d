package nagi;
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

import static java.lang.Math.*;
public class Face {
 static BufferedImage earAtlas;
 static CModelSource doc;
 static CTextureAtlas atlas;
 static CWarpDeformerSource head;
 static int left=8,top=8,rowH;
 static Map<String,CParameterSource> params=new LinkedHashMap<>();
 static Map<String,Set<String>> states=new LinkedHashMap<>();
 static ArrayList<Panel> panels=new ArrayList<>();
 static void param(String name,float lo,float hi,float def){
  var p=new CParameterSource();p.setGuid(new CParameterGuid(UUID.randomUUID()));p.setId(new CParameterId(name));p.setName(name);
  p.setMinValue(lo);p.setMaxValue(hi);p.setDefaultValue(def);p.setDecimalPlaces(4);
  int i=params.size();doc.getParameterSourceSet().add(p,i);doc.getRootParameterGroup().add(p,i);params.put(name,p);
 }
 static boolean light;
 static void rig(boolean compact){
  light=compact;
  doc=new CModelSource("Nagi Face v29",true);doc.getCanvas().setPixelSize(520,462);
  param("ParamAngleX",-32,32,0);param("ParamEyeOpen",0,1.2f,1);param("ParamMouthOpenY",0,1,0);
  param("ParamBrowY",-1,1,0);param("ParamEyeBallX",-1,1,0);
  param("ParamLipY",0,3,0);param("ParamTipLag",-1,1,0);param("ParamFringe",0,1,0);
  doc.setup();
  head=new CWarpDeformerSource(doc);int count=compact?8:14,N=count+1;head.setCol(count);head.setRow(count);head.setQuadTransform(true);
  head.setId(new CDeformerId("FaceTurn"));head.setLocalName("FaceTurn");
  var form=new CWarpDeformerForm();form.setGuid(new CFormGuid(UUID.randomUUID()));form.setPositions(new float[2*N*N]);form.setOpacity(1);
  head.getKeyforms().add(form);doc.getRootPart().addChild(head,0);
  var grid=head.getKeyformGridSource();grid.setInitialKeyform(form.getGuid());form.setup(doc,head);grid.setup(head);
  for(float k:new float[]{-32,-24,-16,-8,0,8,15.25f,16,17.25f,24,32})grid.addKey(k,params.get("ParamAngleX").getGuid());
  var baseTurn=new TreeMap<Float,float[]>();
  for(var key:grid.getKeyformsOnGrid()){
   double a=toRadians(key.a().a().iterator().next().getValue());
   float[] data=new float[2*N*N];
   for(int i=0;i<N*N;i++){
    double x=(i%N-count/2)*280./count,y=40+i/N*280./count;
    double side=x*signum(a);
    double z=13+61*exp(-pow(x/89,2)-pow((y-228)/146,2))+9*exp(-pow(x/38,2)-pow((y-225)/27,2));
    z+=9*exp(-pow(x/48,2)-pow((y-295)/33,2));
    z-=.29*max(0,side-26);
    // A narrower far eye opening, with a forward nasal ridge and lip plane.
    double turn=abs(a)/toRadians(32);
    double cheek=exp(-pow(x/89,2)-pow((y-220)/64,2));
    double push=(a>0?9.2:6.4)*cheek*turn*turn;
    double eye=exp(-pow((y-194)/21,2));
    double sx=signum(a)*(push+turn*turn*eye*(2+max(-3,min(3,side/16))));
    double lip=a>0?turn*turn*exp(-pow((y-260)/23,2)-pow(x/42,2)):0;
    sx+=lip*3.6;
    // Temper cranial motion away from the nose and lips.
    sx-=sin(a)*turn*(14*max(0,min(1,(abs(x)-42)/40))*max(0,min(1,(190-y)/45))+(a<0?8:0)*(1-exp(-pow(x/36,2)-pow((y-239)/51,2)))*max(0,min(1,(y-230)/20)));
    // Reduce the lateral drift of the scalp above the brow, leaving facial landmarks alone.
    double cap=max(0,min(1,(140-y)/50));
    sx-=sin(a)*5*cap*cap*(3-2*cap);
    if(a<0) sx-=turn*turn*eye*1.5;
    // Profile correction in mesh pixels at 32 degrees. Sample from crown to nose.
    double[] arc=compact?new double[]{0,5,15,21.5,1.4,0}:new double[]{0,1.8,6,11.5,16,16,11.4,2.6,-2.3,0};
    int row=i/N;
    double relief=row<arc.length?arc[row]:0;
    // Fade toward the ears. Keep the bridge, lips and the neutral key unchanged.
    double falloff=exp(-pow(x/84,4));
    double yaw=sin(a)/sin(toRadians(32));
    double socket=exp(-pow((abs(x)-40)/25,2));
    double farSide=max(0,min(1,side/42));
    double recess=(compact?3.7:1.3)*socket*eye;
    sx+=yaw*(relief*falloff-recess-turn*eye*farSide*1.6);
    // Carry orbital skin with the eye, without moving the nasal column.
    double reach=max(0,a/toRadians(32));
    double sideFit=(x<0?8.2:2.7)*min(1,abs(x)/28)*exp(-pow((abs(x)-45)/42,4));
    double band=exp(-pow((y-176)/40,4));
    double fit=reach*reach*band*sideFit;
    sx+=fit;
    if(abs(toDegrees(a)-16)<.01)sx+=1.48*exp(-pow(x/82,4)-pow((y-189)/43,4));
    // Shared lower face projection. Fade before the orbit, taper at the lip plane.
    double lower=max(0,min(1,(y-215)/35));
    double edge=min(1,pow(abs(x)/70,2));
    double chin=max(0,min(1,(y-250)/35));
    double depth=(a>0?10:4)*chin*exp(-pow(x/48,2));
    sx+=sin(a)*depth - signum(a)*turn*lower*edge*(side<0?(a>0?8:4):2.8);
    if(a>0&&x>=70&&y==250)sx-=turn*(turn==.75?8:turn<.75?1:4);
    double jawArc=exp(-pow(x/58,4));
    double soften=(a>0?9.0:8.3)*chin*jawArc;
    sx-=signum(a)*turn*(soften+lower*edge*(side<0?(a>0?5:2):2));
    double temple=(y==215?1:0)*edge;
    sx-=signum(x)*temple*turn*(side<0?12*max(0,1-turn/.75):3.5);
    // Ease into the mid-turn cheek, below the orbit.
    double midYaw=a>0?4*turn*(1-turn)*min(1,(1-turn)*4):0;
    sx+=midYaw*edge*((y==250?1:0)*(x<0?1.0:1.2)-(y==285&&x<0?10:0));
    // Thin the projected chin on the return side, preserving the lip plane.
    double end=a<0?turn*turn*chin:0;
    sx-=end*(x<0?4:7)*x/35*exp(-pow(x/51,4));
    data[2*i]=(float)(260+x*(.32+.68*cos(a))+z*sin(a)+sx);
    data[2*i+1]=(float)(y-2*end*jawArc+turn*lower*(edge*3.2+chin*(3.2-4.6*exp(-pow(x/15,2))))+fit*(x<0?.13:.66)+(a<0?-1.8*turn*eye:0)-(compact?2.25:2.38)*lip+sin(a)*x*.026+.115*turn*eye*(194-y)-abs(sin(a))*3*exp(-pow((y-208)/45,2)));
   }
   baseTurn.put(key.a().a().iterator().next().getValue(),data);
  }
  // Preserve the old interpolation outside the cheek and fade the extra projection by 17.25 degrees.
  for(var key:grid.getKeyformsOnGrid()){
   float angle=key.a().a().iterator().next().getValue();
   float[] data=baseTurn.get(angle).clone();
   if(angle==15.25f||angle==17.25f){
    float lo=angle<16?8:16, t=(angle-lo)/8;
    float[] left=baseTurn.get(lo),right=baseTurn.get(lo+8);
    for(int i=0;i<data.length;i++)data[i]=left[i]*(1-t)+right[i]*t;
   }
   if(compact && (angle==15.25f||angle==16))
    data[2*(6*N+6)]+=angle==16?1.65f:2.65f;
   head.getKeyForm(key.b()).setPositions(data);
  }
  doc.setup();
 }
 static void parent(String name,String param,float... keys){
  var p=new CWarpDeformerSource(doc);
  p.setCol(8);p.setRow(8);p.setQuadTransform(true);
  p.setId(new CDeformerId(name));p.setLocalName(name);
  p.setTargetDeformerGuid(head.getGuid());
  var form=new CWarpDeformerForm();form.setGuid(new CFormGuid(UUID.randomUUID()));
  float[] xy=new float[162];for(int i=0;i<81;i++){xy[2*i]=i%9/8f;xy[2*i+1]=i/9/8f;}form.setPositions(xy);form.setOpacity(1);
  p.getKeyforms().add(form);doc.getRootPart().addChild(p,doc.getRootPart().getChildren().size());
  var grid=p.getKeyformGridSource();grid.setInitialKeyform(form.getGuid());form.setup(doc,p);grid.setup(p);
  for(float k:keys)grid.addKey(k,params.get(param).getGuid());
  for(var key:grid.getKeyformsOnGrid()){
   float v=key.a().a().iterator().next().getValue();
   var f=p.getKeyForm(key.b());
   if(param.equals("ParamFringe"))f.setOpacity(v);
   else f.setOpacity(min(1,1.43f*max(0,v<=1?(v-.5f)/.5f:(1.2f-v)/.2f)));
  }
  doc.setup();
 }
 static class Panel{
  String name;int x,y,w,h,tx,ty,index;CDrawableId id;int[] rgba,tri;float[] uv;BufferedImage image;
  Panel(Path dir,String[] row,int i)throws Exception{
   index=i;name=row[1];id=new CDrawableId("Face_"+name);
   x=Integer.parseInt(row[2]);y=Integer.parseInt(row[3]);image=packed.containsKey(name)?packed.get(name):ImageIO.read(dir.resolve(row[7]).toFile());
   w=image.getWidth();h=image.getHeight();rgba=image.getRGB(0,0,w,h,null,0,w);
   // Bake the same soft lip shading in both atlas layouts, in original canvas coordinates.
   if(name.startsWith("Alt023"))for(int j=0;j<rgba.length;j++){
    int c=rgba[j];if((c>>>24)==0)continue;
    double dx=(x+j%w+.5-260.5)/14.5,dy=(y+j/w+.5-259.5)/5.5;
    double t=max(0,1-dx*dx-dy*dy);
    double weight=pow(t,.35)*(1-.36*t*t);
    int red=(int)round((c>>16&255)*(1-.041*weight));
    int green=(int)round((c>>8&255)*(1-.090*weight));
    int blue=(int)round((c&255)*(1-.108*weight));
    rgba[j]=(c&0xff000000)|(red<<16)|(green<<8)|blue;
   }
  }
  void build(){
   int density=name.equals("R_EarDetail")?4:name.equals("LashContact")?5:1;
   if(left+w*density+8>2048){left=8;top+=rowH+16;rowH=0;}
   tx=left;ty=top;rowH=Math.max(rowH,h*density);left+=w*density+16;
   if(top+h*density>2040)throw new Error();
   var im=new BufferedImage(w,h,2);im.setRGB(0,0,w,h,rgba,0,w);
   if(density==4)im=earAtlas;
   if(density==5)im=CornerArt.detail(im);
   var tex=CModelImage.Companion.a(doc,name,new CImageResource(im,false),"Face",new CModelImageGuid(UUID.randomUUID()));
   var entry=new CTextureAtlas.ModelImageEntry(atlas,tex.getGuid(),new CAffine());
   entry.setupWithModelImageLocalToAtlasTransform(new CAffine(AffineTransform.getTranslateInstance(tx,ty)));
   atlas.getModelImages().add(entry);
   var mesh=new CArtMeshSource(doc);mesh.setId(id);mesh.setLocalName(name);
   boolean gaze=name.matches("[RL]_(Iris.*|Catchlight|Pupil)");
   var anchor=new CDeformerId((name.equals("FrontLocks")||name.equals("FringeCast"))?"FringeVisibility":gaze?"IrisVisibility":"FaceTurn");
   mesh.setTargetDeformerGuid(doc.getDeformerSource(anchor).getGuid());
   doc.getRootPart().addChild(mesh,doc.getRootPart().getChildren().size());
   var ext=new CTextureInputExtension(mesh);mesh.addExtension(ext,0);
   ext.addTextureInput(new CTextureInput_ModelImage(ext,tex));
   var region=new CTextureInput_TextureAtlasRegion(ext,atlas);
   region.setAtlasLocalToCanvasTransform(new CAffine(new AffineTransform(1./density,0,0,1./density,x-tx/(double)density,y-ty/(double)density)));
   ext.addTextureInput(region);ext.setCurrentTextureInputData(region);
   mesh.setTextureState(com.live2d.cubism.doc.model.drawable.TextureState.TEXTURE_ATLAS);mesh.setVisible(true);
   var edit=new GEditableMesh2();edit.setCoordType(new CoordType("Canvas"));edit.setUseDelaunayTriangulation(false);

   int pitch=max(2,min(7,min(w,h)/4)),nx=(w+pitch-1)/pitch,ny=(h+pitch-1)/pitch;
   var pts=new LinkedHashMap<Integer,Integer>();var tris=new ArrayList<Integer>();var edges=new TreeSet<Long>();
   var xs=new TreeSet<Integer>();var ys=new TreeSet<Integer>();
   for(int i=0;i<=nx;i++)xs.add(w*i/nx);
   for(int j=0;j<=ny;j++)ys.add(h*j/ny);
   // Keep each eyelid island on its original grid and diagonal pattern.
   if(name.equals("FillTemple")){
    xs.clear();for(int origin:new int[]{0,141})for(int k=0;k<=4;k++)xs.add(origin+k*6);
    xs.add(80);ys.clear();for(int k=0;k<=25;k++)ys.add(147*k/25);
   }
   if(name.equals("FillLidSkin")){
    xs.clear();
    for(int origin:new int[]{0,92})for(int k=0;k<=10;k++)xs.add(origin+65*k/10);
    xs.add(72);xs.add(78);xs.add(85);
   }
   var xxGrid=xs.toArray(Integer[]::new);var yyGrid=ys.toArray(Integer[]::new);
   for(int j=0;j<ys.size()-1;j++)for(int i=0;i<xs.size()-1;i++){
    int l=xxGrid[i],r=xxGrid[i+1],t=yyGrid[j],b=yyGrid[j+1];
    boolean hit=false;for(int u=t;u<b&&!hit;u++)for(int v=l;v<r;v++)if(rgba[u*w+v]>>>24!=0){hit=true;break;}
    if(!hit)continue;
    int[] corners={l+t*512,r+t*512,r+b*512,l+b*512};
    int[] ix=new int[4];for(int k=0;k<4;k++)ix[k]=pts.computeIfAbsent(corners[k],v->pts.size());
    int off=(i+j)%2;
    for(int k:new int[]{0,1,2,2,3,0})tris.add(ix[(k+off)%4]);
    for(int k=0;k<5;k++){
     int a=ix[(k+off)%4],b2=ix[(k+off+(k==4?2:1))%4];
     edges.add(((long)Math.min(a,b2)<<32)|Math.max(a,b2));
    }
   }
   int original=pts.size();
   var splits=new ArrayList<int[]>();
   if(name.equals("FrontLocks")){
    // Insert controls inside the source triangles at the two contour bends.
    var coords=new ArrayList<>(pts.keySet());
    for(int[] xy:new int[][]{{195,216},{195,217},{196,217},{197,221},{200,231},{200,232},{201,232},{199,232},{201,231},{202,232},{201,230}}){
     int m=coords.size(),target=xy[0]-x+512*(xy[1]-y);
     int end=tris.size();for(int t=0;t<end;t+=3){
      int a=tris.get(t),b=tris.get(t+1),c=tris.get(t+2);
      int X=coords.get(a)%512,Y=coords.get(a)/512;
      int bx=coords.get(b)%512-X,by=coords.get(b)/512-Y,cx=coords.get(c)%512-X,cy=coords.get(c)/512-Y;
      int dx=target%512-X,dy=target/512-Y,det=bx*cy-cx*by,B=dx*cy-dy*cx,C=bx*dy-by*dx,A=det-B-C;
      if(A<0||B<0||C<0||A==det||B==det||C==det)continue;
      if(coords.size()==m){coords.add(target);splits.add(new int[]{a,b,c,A,B,C,det});}
      if(A*B*C==0){
       int j=A==0?1:B==0?2:0;
       int r=tris.get(t+(j+1)%3),q=tris.get(t+(j+2)%3);
       tris.set(t+(j+1)%3,m);Collections.addAll(tris,m,r,q);continue;
      }
      tris.set(t+2,m);Collections.addAll(tris,b,c,m,c,a,m);break;
     }
    }
    edges.clear();
    for(int t=0;t<tris.size();t+=3)for(int j=0;j<3;j++){
     int a=tris.get(t+j),b=tris.get(t+(j+1)%3);
     edges.add(((long)Math.min(a,b)<<32)|Math.max(a,b));
    }
   }
   tri=tris.stream().mapToInt(n->n).toArray();uv=new float[(original+splits.size())*2];float[] local=uv.clone();
   for(var e:pts.entrySet()){
    int u=x+e.getKey()%512,v=y+e.getKey()/512,i=e.getValue();
    uv[2*i]=u;uv[2*i+1]=v;
    edit.addPoint(u,v,MPoint2.PointType.NORMAL,i+1);
    local[2*i]=(u-120)/280f;local[2*i+1]=(v-40)/280f;
   }
   for(int j=0;j<splits.size();j++){
    int i=original+j;var ab=splits.get(j);
    for(int h=0;h<2;h++){
     uv[i*2+h]=(uv[2*ab[0]+h]*ab[3]+uv[2*ab[1]+h]*ab[4]+uv[2*ab[2]+h]*ab[5])/ab[6];
     local[i*2+h]=(local[2*ab[0]+h]*ab[3]+local[2*ab[1]+h]*ab[4]+local[2*ab[2]+h]*ab[5])/ab[6];
    }
    edit.addPoint(uv[2*i],uv[2*i+1],MPoint2.PointType.NORMAL,i+1);
   }
   for(long pair:edges)edit.addEdge((int)(pair>>32),(int)pair,MEdge.EdgeType.USER_TRIANGULATION,false,false);
   edit.setNextPointUid(original+splits.size()+1);mesh.setEditableMesh(edit);mesh.setUvs(uv);mesh.setPositions(uv.clone());mesh.setIndices(tri);
   var form=new CArtMeshForm(mesh,450-index,1,local,new CoordType("DeformerLocal"));
   mesh.getKeyforms().add(form);var grid=mesh.getKeyformGridSource();grid.setInitialKeyform(form.getGuid());form.setup(doc,mesh);grid.setup(mesh);

   String[] eyes={"013","009","053","020"},mouth={"023","048","045","028"};
   boolean base=on("053"),isEye=false,isMouth=false;
   for(String s:eyes)if(on(s)!=base)isEye=true;
   for(String s:mouth)if(on(s)!=base)isMouth=true;
   boolean ear=name.contains("Ear");
   boolean nose=name.startsWith("Nose");
   boolean bangs=name.equals("FrontLocks");
   if(name.equals("FringeCast"))for(float v:new float[]{-1,-.54f,0,1})grid.addKey(v,params.get("ParamTipLag").getGuid());
   if(bangs)for(float v:new float[]{-1,0,1})grid.addKey(v,params.get("ParamTipLag").getGuid());

   boolean ocular=name.equals("FillEdges")||name.matches("[LR]_(Iris.*|Catchlight|Pupil|UpperLash|LashTail|LowerLid|LidFold|LidJoin|Sclera|WhiteShadow|FillEdge|FillSclera|UnderEye)");
   boolean contact=name.equals("LashContact");
   boolean shade=name.equals("FringeCast");
   boolean orbit=name.matches("R_(UpperLash|LidFold|LashTail|LidJoin)");
   if(ear){
    grid.addKey(0,params.get("ParamFringe").getGuid());
    grid.addKey(1,params.get("ParamFringe").getGuid());
    for(float angle:new float[]{-12,-8,8,12})grid.addKey(angle,params.get("ParamAngleX").getGuid());
   }
   boolean innerEar=name.equals("R_EarDetail")||name.equals("R_EarJoin");
   if(innerEar)for(float a:new float[]{15.25f,15.8568f,16.859f,17.26818f,18.483f,18.67397f,20.06411f,20.105f,21.45471f,21.72f,22.81519f,23.342f,28.11735f,28.95474f,29.28042f})grid.addKey(a,params.get("ParamAngleX").getGuid());
   if(bangs)grid.addKey(17.25f,params.get("ParamAngleX").getGuid());
   if(contact)grid.addKey(31,params.get("ParamAngleX").getGuid());

   if(contact||bangs||ocular||shade||ear||nose)for(float v:new float[]{-32,-28,-24,-16,0,16,24,28,32})grid.addKey(v,params.get("ParamAngleX").getGuid());
   if(isEye&&!gaze)for(float v:new float[]{0,.21f,.29f,.5f,.67f,.83f,1,1.1f,1.2f})grid.addKey(v,params.get("ParamEyeOpen").getGuid());
   if(isMouth)for(float v:new float[]{0,.02f,.04f,.10f,.18f,.26f,.34f,.42f,.56f,.65f,.74f,.86f,1})grid.addKey(v,params.get("ParamMouthOpenY").getGuid());
   if(isMouth&&name.startsWith("Alt"))for(float v:new float[]{0,3})grid.addKey(v,params.get("ParamLipY").getGuid());
   boolean iris=name.matches(".*_(Iris.*|Catchlight|Pupil)"),brow=name.endsWith("BrowJoin");
   if(iris||brow)for(float v:new float[]{-1,0,1})grid.addKey(v,params.get(iris?"ParamEyeBallX":"ParamBrowY").getGuid());
   var lockShapes=new HashMap<Float,float[]>();
   for(var key:grid.getKeyformsOnGrid()){
    float[] val=local.clone();float opacity=(base||bangs)?1:0;
    for(var k:key.a().a()){
     float v=k.getValue();
     if(k.getParameterGuid().equals(params.get("ParamLipY").getGuid())){
      for(int i=1;i<val.length;i+=2)val[i]+=v/280;
     }else if(bangs){
      if(k.getParameterGuid().equals(params.get("ParamTipLag").getGuid())){
       for(int i=0;i<val.length;i+=2){
        double x=uv[i],y=uv[i+1];
        double tip=exp(-pow((x-249)/29,2))*max(0,min(1,(y-142)/55));
        val[i]+=v*5.7*tip/280;
        val[i+1]-=v*1.35*tip/280;
       }
      }
      else for(int i=0;i<val.length;i+=2){
       double u=uv[i],y=uv[i+1],t=max(0,-v/32.);
       double inner=exp(-pow((u-249)/30,2)),outer=exp(-pow((u-180)/24,2));
       double w=max(0,min(1,(y-80)/118));
       if(v>=28){
        double taper=exp(-pow((u-188)/8,2)-pow((y-191)/6,2))*1.65/280;
        val[i]+=taper*(light?-0.775:-0.711556);
        val[i+1]+=taper*(light?-0.367:-0.068392);
       }
       // The outer margin follows the ear root without pulling the canthus.
       double lock=max(0,min(1,(y-133)/51))*max(0,min(1,(abs(u-260)-76+.56*max(0,y-193))/15));
       val[i]+=signum(u-260)*lock*max(0,-signum(u-260)*v/32.)*(u<260?17+6*max(0,min(1,(y-187)/24)):9)/280;
       // Cover the root, not the outer rim. Taper toward the distal tip.
       double peak=pow(max(0,v/32.),3);
       val[i]-=peak*lock*8.75*max(0,min(1,(y-155)/24))/280;
       double half=max(0,v/32.);
       double tipDrop=4*half*(1-half)*min(1,max(0,(24-v)/8.))*max(0,min(1,(y-194)/25))*max(0,min(1,(210-u)/24));
       val[i+1]+=tipDrop*12/280;
       // Evolve the visible cheek edge under the temple lock.
       double endLock=max(0,min(1,(y-201)/16))*max(0,min(1,(215-u)/25));
       val[i]+=endLock*(v==16?-.27:v==24?-3.1:v>=28?-5:0)/280;
       val[i+1]+=endLock*(v==16?1.4:v==24?1.28:v>=28?-6:0)/280;
       double midLock=v==16?1:v==24?.45:0;
       val[i]-=midLock*11*max(0,min(1,(y-176)/24))*max(0,min(1,(196-u)/15))/280;
       // Draw the lower strand toward the ear without displacing its root.
       double tEnd=max(0,min(1,(y-205)/16))*max(0,min(1,(198-u)/7));
       double gain=v==16?1:0;
       val[i]-=tEnd*gain*2.5/280;
       if(u==198&&y>=226){val[i]+=gain*(-2.7)/280;val[i+1]+=gain*(-0.6)/280;}
       if(u==205&&y>=226)val[i]+=gain*(-2.06)/280;
       if(u==198&&y==219)val[i]+=gain*2.98/280;
       // Ease the edge passing in front of the ear and fan the tapered end.
       double cover=max(0,min(1,(191-u)/9))*exp(-pow((y-194)/15,4));
       val[i]+=cover*(v==24?-1.8105:v==28?-2.025:v==32?.675:0)/280;
       if(u==191&&y>=219)val[i+1]+=(v==16?1.35:v==24?.06:0)/280;
       if(u==198&&y==219)val[i]+=gain*.65/280;
       if(u==205&&y>=226)val[i]-=(gain*4.6+(v==24?1.45:0))/280;
       // Ease the final two rows without moving the cheek-side anchor.
       if(v==16&&u==205&&y>=233){val[i]-=.7/280;val[i+1]+=.2/280;}
       if(v==16&&u==198&&y==219)val[i+1]-=.1/280;
       // Bring the two terminal rows into a continuous taper.
       if(v==16){
        if(u==198&&y>=226)val[i]-=(y==226?.42:.58)/280;
        if(u==198&&y==226)val[i+1]+=.16/280;
        if(u==198&&y>=233)val[i+1]+=.026/280;
        if(u==191&&y>=226)val[i+1]+=.027/280;
        if(u==205&&y==219)val[i]+=.1/280;
        if(u==205&&y==226){val[i]+=.45/280;val[i+1]+=.09/280;}
       }
       if(v==24&&u==198&&y>=233)val[i]-=.35/280;
       // Soften the tip where the lower contour joins the cheek.
       if(v==16){
        if(u==198&&y==226)val[i]+=.23/280;
        if(u==205&&y==226)val[i+1]-=.45/280;
        if(u==205&&y==219)val[i]-=.05/280;
        if(u==198&&y==212)val[i]-=.1/280;
        if(u==205&&y>=233)val[i+1]+=.05/280;
        if(u==198&&y>=233){val[i]-=.51/280;val[i+1]+=.25/280;}
       }
       if(v==24){
        if(u==198&&y>=233)val[i+1]-=1.0/280;
        if(u==205&&y==219)val[i+1]+=.55/280;
       }
       // Let the temple lock uncover the outer canthus at positive yaw.
       val[i]-=min(1,max(0,(v-16)/15.))*3.55*exp(-pow((u-190)/9,2)-pow((y-191)/7,2))/280;
       double side=pow(max(0,v/32.),3)*exp(-pow((u-178)/22,2)-pow((y-188)/26,2));
       val[i]+=side*((light?-2.25:-2.65)-.45*max(0,min(1,(y-(light?188:186))/9)))/280;
       val[i]+=t*w*((light?-2.55:1.25)*outer-(5+10*max(0,min(1,(y-174)/25)))*inner)/280;
      }
     }else if(contact){
      float t=max(0,min(1,(v-24)/7));
      opacity=t*t*(3-2*t);
      double blend=min(1,max(0,v/24.));
      for(int i=0;i<val.length;i+=2){
       double x=uv[i]-189,y=uv[i+1]-188;
       val[i]+=blend*((light?-2.85:-2.94)-.28*x+.006*y)/280;
       val[i+1]+=blend*((light?.96:1.30)+.12*y-.025*x)/280;
      }
     }else if(shade&&k.getParameterGuid().equals(params.get("ParamAngleX").getGuid())){
      float t=max(0,min(1,(-v-16)/16));
      opacity=.35f*t*t*(3-2*t);
      for(int i=1;i<val.length;i+=2)val[i]+=t*7.8/280;
     }else if(shade){
      continue;
     }else if(ocular&&k.getParameterGuid().equals(params.get("ParamAngleX").getGuid())){
      float t=max(0,min(1,(-v-18)/14));
      if(orbit)for(int i=0;i<val.length;i+=2)val[i+1]+=t*t*(3-2*t)*2.9f/280;
      double w=pow(max(0,v/32.),3);
      for(int i=0;i<val.length;i+=2){
       boolean near=uv[i]<260;
       double u=uv[i]-(near?220:300),dy=uv[i+1]-194;

       // Maintain the corner tangent as the fringe uncovers the eye.
       if(v==16 && orbit)val[i]+=1.95*exp(-pow((u+24)/17,2))/280;
       if(v==16)val[i]+=(iris?(light?4.95:6.1):2.1)/280;
       double dx=near?-.65-.045*u:.04*u;
       double negative=pow(max(0,-v/32.),3);
       if(near){
        val[i]+=negative*(-1.2+.16*u)/280;
        val[i+1]+=negative*(.3-.14*dy)/280;
       }
       if(!near){
        double rise=min(1,max(0,(-v-22)/10.));
        double fit=rise*rise*(3-2*rise);
        val[i]+=fit*(iris?2.1-.06*u:-.05*u)/280;
        val[i+1]+=fit*(-.65-.04*dy)/280;
       }
       if(!near){
        val[i]+=w*(-.7+.035*u)/280;
        val[i+1]+=w*(-.1-.02*dy)/280;
       }
       if(iris)dx+=near?-.10*u:.03*u;
       double a=min(1,max(0,v/24.)),peak=a*a*(3-2*a);
       if(near&&iris){
        val[i]+=peak*(light?.88-.125*u:.70-.138*u)/280;
        val[i+1]+=peak*(light?-.42+.122*dy:.48+.095*dy)/280;
       }
       if(near&&orbit){
        if(light&&v>=28&&name.equals("R_UpperLash")){
         double d=(uv[i]-206)/15., weight=exp(-pow((uv[i]-206)/17.,2))/280;
         val[i]+=weight*(.13-.04*d);
         val[i+1]+=weight*(-.085+.69*d-.034*(uv[i+1]-188));
         val[i]+=.453/280;
         val[i+1]-=.823/280;
        }
        if(name.equals("R_LashTail")){
         // Extend only the join, easing into the positive turn.
         if(light && v>16)val[i]+=1.10f*min(1,(v-16)/12)*max(0,min(1,(uv[i]-196)/6))/280f;
         if(v>=28){
          if(light){
           double t0=(uv[i]-188)/2;
           double falloff=exp(-pow(t0/2.6,2))/280;
           val[i]+=falloff*(-2.04+.58*t0);
           val[i+1]+=falloff*(.519-.19*t0-.17*(uv[i+1]-188));
          }
          double h=(uv[i]-189)/4.,fall=exp(-pow((uv[i]-188)/5.,2))/280;
          val[i]+=fall*((light?0.169047:-0.617533)+(light?-0.325285:0.204076)*h);
          val[i+1]+=fall*((light?-0.872589:-0.197545)+(light?-0.412524:-0.475792)*h+(light?0.166200:-0.287208)*(uv[i+1]-188)*.38);
         }
         val[i]-=w*max(0,-u-29)*(light?.79:1.12)/280;
         val[i+1]+=w*max(0,-u-29)*(light?-.12:-.058)/280;
        }
        if(name.equals("R_UpperLash"))val[i+1]+=w*(light?.9:.7)*exp(-pow((u+19)/5,2))/280;
        double tail=exp(-pow((u+28)/(light?5.9:5.5),2));
        val[i]+=peak*(1.72-(light?2.65:3.1)*tail)/280;
        val[i+1]+=(peak*((light?-2.22:-2.24)*tail+(light?.74:1.08)*exp(-pow((u+18)/8,2)))+w*(name.equals("R_UpperLash")?((light?.18:.21)+(light?.29:.36)*exp(-pow(u/15,2)))*(dy+8.4):0))/280;
       }
       if(near&&orbit)val[i+1]+=peak*((light?-.05:.63)-(light?.047:.038)*u+(light?1.5:.5)*exp(-pow((u+22)/9,2)))/280;
       val[i]+=w*dx/280;
       val[i+1]+=w*((near?-.55:0)-.075*dy)/280;
      }
     }else if(nose){
      for(int i=0;i<val.length;i+=2){
       float ridge=max(0,1-abs(uv[i+1]-230)/11);
       float reach=max(0,(-v-16)/16);
       val[i]+=(v/32*(5*ridge-1)-reach*(1+2*ridge))/280;
       val[i+1]-=reach*1.5f/280;
      }
     }else if(ear){
      if(!k.getParameterGuid().equals(params.get("ParamAngleX").getGuid()))continue;
      float side=name.startsWith("R_")?-1:1;
      double far=max(0,v*side),near=max(0,-v*side)/32.;
      double t=min(1,far/26);
      opacity=far<17?1:far<26?.25f:0;
      for(int i=0;i<val.length;i+=2){
       double x=uv[i],y=uv[i+1],out=(x-260)*side;
       double attach=max(0,min(1,(out-74)/8));
       double offset=near*(side<0?44-26*near:18-10*near);
       double widen=near*(side<0?.06:.14)*(out-92);
       if(side<0)widen-=near*near*near*(.18*(out-90)-1.2);
       if(side<0&&v>=16){
        // Taper the lower rim, shift the upper fold toward its attachment.
        double top=exp(-pow((y-190)/10,2)),lobe=max(0,min(1,(y-209)/18));
        double outer=max(0,min(1,(177-x)/14));
        double strength=min(1,(v-16)/12.);
        double[] p={-2.487554,6.116697,2.480578,9.905347,-6.530533,9.352273,-8.855395,.558304,1.204716,-.435122,-1.232816};
        double arc=exp(-pow((y-213)/9,2));
        val[i]+=strength*(outer*(p[0]+p[1]*lobe+p[2]*top)+(1-outer)*(p[3]*top+p[4]+p[5]*lobe+p[6]*arc))/280;
        val[i+1]+=strength*(p[7]+p[8]*outer+p[9]*top+p[10]*lobe)/280;
       }
       double lean=near*(y-205)*.08;
       val[i]+=side*(attach*(offset+widen-lean)-t*.54*(out-79))/280;
       val[i+1]+=near*attach*(3.4+.09*(y-205)-(side<0?1.1*near*near:0))/280;
      }
     }else if(k.getParameterGuid().equals(params.get("ParamEyeOpen").getGuid())){
      opacity=mixAt(v,new float[]{0,.5f,1,1.2f},eyes);
      if(!name.equals("AltEyeSkin")&&name.startsWith("Alt")){
       float rest=name.startsWith("Alt013")?0:name.startsWith("Alt009")?.5f:1.2f;
       float delta=max(-.36f,min(.36f,v-rest));
       for(int i=1;i<val.length;i+=2)val[i]+=delta*(.52f*(uv[i]-197)-2.5f)/280f;
      }
     }else if(k.getParameterGuid().equals(params.get("ParamMouthOpenY").getGuid())){
      opacity=mixAt(v,new float[]{0,.04f,.18f,.42f,1},new String[]{"053","023","048","045","028"});
      if(name.startsWith("Alt023")&&!name.contains("Shadow")){
       float w=max(0,1-abs(v-.04f)/.04f);
       for(int i=1;i<val.length;i+=2)val[i]+=(uv[i]-258)*w*.6f/280;
      }
      if(v>=.42f && (name.startsWith("Alt045")||name.startsWith("Alt028"))){
       float t=max(0,min(1,(v-.61f)/.18f));
       opacity=name.startsWith("Alt045")?1-t:t;
      }
      if(name.startsWith("Alt")&&!name.startsWith("Alt023")){
       float rest=name.startsWith("Alt028")?1:name.startsWith("Alt045")?.42f:.18f;
       float scale=max(.52f,min(1.6f,(.1f+v)/(.1f+rest)));
       for(int i=1;i<val.length;i+=2){
        val[i]+=(uv[i]-259)*(scale-1)*.79f/280;
        if(rest>=.42f){
         float t=max(0,(v-.42f)/.58f);
         float width=(27+8*t)/(rest==1?35:27);
         val[i-1]+=(uv[i-1]-260)*(width-1)/280;
         val[i]+=(t-(rest==1?1:0))*2/280;
        }
       }
      }
     }
     else for(int i=0;i<val.length;i+=2)val[i+(iris?0:1)]+=v*(iris?4:-4)/280f;
    }
    if(ocular)for(var k:key.a().a())if(k.getParameterGuid().equals(params.get("ParamAngleX").getGuid())){
     float mid=max(0,1-abs(k.getValue()-16)/8f);
     // Soften the near lower contour and far upper lash at the intermediate turn.
     // Cubism interpolates back to the original values at 0 and +24 degrees.
     if(k.getValue()==16){
      if(name.equals("R_LowerLid"))opacity*=.62f;
      if(name.matches("L_(UpperLash|LashTail|LidJoin|LidFold)"))opacity*=.83f;
     }
     // Restore the softer iris shading at intermediate yaw without fading the pupil or highlight.
     if(abs(k.getValue())==16 && name.matches("[RL]_Iris.*"))opacity*=.88f;
     float blend=min(1,abs(k.getValue())/20f);
     if(name.endsWith("_Sclera")||name.endsWith("_FillSclera"))opacity*=1-(.32f+.37f*mid)*blend;
     if(name.endsWith("_UpperLash")||name.endsWith("_LashTail"))opacity*=1-(.088f+.175f*mid-(light?.017f:.029f)*max(0,(k.getValue()-20)/12f)+(name.startsWith("L_")?.16f:0)*max(0,(-k.getValue()-23)/9f))*blend;
    }
    if(shade)for(var k:key.a().a())if(k.getParameterGuid().equals(params.get("ParamTipLag").getGuid()))
     opacity*=(light?.012f:.132f)+(light?2.08f:1.96f)*min(1,max(0,-k.getValue()/.54f));
    if(shade)for(var k:key.a().a())if(k.getParameterGuid().equals(params.get("ParamAngleX").getGuid())){
     float a=abs(k.getValue());
     float mid=max(0,1-abs(a-16)/14);
     opacity+=.14f*mid;
     // Limit only the receding eye. Retain the timing of the cast shadow.
     if(light && k.getValue()<0){
      float turn=min(1,max(0,(a-8)/20));
      opacity*=1-.76f*turn*turn*(3-2*turn);
     }
    }
    if(ear){
     float fringe=0,yaw=0;
     for(var k:key.a().a())if(k.getParameterGuid().equals(params.get("ParamFringe").getGuid()))fringe=k.getValue();else yaw=k.getValue();
     // Occlusion belongs to hair visibility. Face-only keys retain the far ear.
     float u=min(1,max(0,((name.startsWith("R_")?-yaw:yaw)-1)/11));
     if(name.equals("R_EarDetail"))opacity=yaw>=32?1f:yaw>=28?.5322f:yaw>=24?.5272f:yaw>=23.342f?.52131086f:
       yaw>=22.81519f?.51666284f:yaw>=21.72f?.5072f:yaw>=21.45471f?.50680292f:yaw>=20.105f?.50582f:yaw>=20.06411f?.50521767f:yaw>=18.67397f?.4872f:yaw>=18.483f?.48256f:yaw>=17.26818f?.470f:yaw>=16.859f?.45776f:yaw>=16?.4556f:yaw>=15.8568f?.4274f:yaw>=15.25f?.370175f:0;
     if(name.equals("R_EarJoin")&&yaw>15.25f&&yaw<23.342f)opacity*=yaw>=22.81519f?.99545294f:yaw>=21.72f?.9858f:yaw>=21.45471f?.986f:yaw>=20.105f?.9861f:yaw>=20.06411f?.98597479f:yaw>=18.67397f?.981f:yaw>=18.483f?.9852f:yaw>=17.26818f?.982f:yaw>=16.859f?.985f:.987f;
     // Preserve the original opacity on either side of the shading change.
     if(innerEar && yaw>28 && yaw<32){
      if(name.equals("R_EarDetail"))opacity=yaw==28.95474f?.6492f:.5322f+(yaw-28)*.4678f/4;
      else if(yaw==28.95474f)opacity*=.981f;
     }
     if(innerEar)lockShapes.put(yaw*10+fringe,val.clone());
     opacity*=1-fringe*u*u*(3-2*u);
    }
    for(int j=0;j<splits.size();j++){
     int i=2*(original+j);var ab=splits.get(j);
     for(int h=0;h<2;h++)val[i+h]=(val[2*ab[0]+h]*ab[3]+val[2*ab[1]+h]*ab[4]+val[2*ab[2]+h]*ab[5])/ab[6];

    }
    if(bangs){
     float angle=0,lag=0;
     for(var k:key.a().a())if(k.getParameterGuid().equals(params.get("ParamAngleX").getGuid()))angle=k.getValue();else lag=k.getValue();
     lockShapes.put(angle*10+lag,val.clone());
    }
    if(bangs)for(var k:key.a().a())if(k.getParameterGuid().equals(params.get("ParamAngleX").getGuid())&&k.getValue()==16){
     double[] tip={0.37894,-0.04005,-0.5218,0.25072,-1.05371,-0.07656,-0.24942,-0.51139,-0.71446,-0.27972,-0.9043,-0.24122,-0.74352,-0.37225,-0.19369,-0.14233,-1.02858,0.01984,0.01543,-0.08574,-0.32741,-0.29112,-0.28247,-0.32064,0.21158,0.56287,0.03734,0.00051,0.06927,0.04997,0.03361,-0.05081,-0.21629,-0.01078,-1.04755,0.63629,-0.29014,0.12041,0.02187,0.02953,0.29797,0.01535};
     for(int i=0;i<val.length;i+=2){
      double u=uv[i],v=uv[i+1];
      int n=i>=2*original?i-2*original:22+(u==198&&v==219?0:u==198&&v==226?2:u==205&&v==226?4:u==205&&v==219?6:u==198&&v==212?8:u==205&&v>=233?10:u==198&&v>=233?12:u==191&&v>=226?14:u==191&&v==219?16:u==191&&v==212?18:-49);
      if(n>=0){val[i]+=tip[n]/280;val[i+1]+=tip[n+1]/280;}
     }
    }
    var f=mesh.getKeyForm(key.b());f.setPositions(val);f.setOpacity(opacity);
   }
   // Preserve the v54 ear geometry by interpolating its two original keyforms.
   if(innerEar)for(var key:grid.getKeyformsOnGrid()){
    float angle=0,fringe=0;
    for(var k:key.a().a())if(k.getParameterGuid().equals(params.get("ParamAngleX").getGuid()))angle=k.getValue();else fringe=k.getValue();
    if(angle>28&&angle<32){
     float[] a=lockShapes.get(280+fringe),b=lockShapes.get(320+fringe),v=a.clone();
     float t=(angle-28)/4;
     for(int i=0;i<v.length;i++)v[i]=a[i]+t*(b[i]-a[i]);
     mesh.getKeyForm(key.b()).setPositions(v);
     continue;
    }
    if(angle<15.25f||angle==16||angle>=24)continue;
    if(angle<16){
     float[] a=lockShapes.get(120+fringe),b=lockShapes.get(160+fringe),v=a.clone();
     float t=(angle-12)/4;
     for(int i=0;i<v.length;i++)v[i]=a[i]+t*(b[i]-a[i]);
     mesh.getKeyForm(key.b()).setPositions(v);
     continue;
    }
    float[] a=lockShapes.get(160+fringe),b=lockShapes.get(240+fringe),v=a.clone();
    float t=(angle-16)/8;
    for(int i=0;i<v.length;i++)v[i]=a[i]+t*(b[i]-a[i]);
    mesh.getKeyForm(key.b()).setPositions(v);
   }
   if(bangs)for(var key:grid.getKeyformsOnGrid()){
    float angle=0,lag=0;
    for(var k:key.a().a())if(k.getParameterGuid().equals(params.get("ParamAngleX").getGuid()))angle=k.getValue();else lag=k.getValue();
    if(angle!=17.25f)continue;
    float[] a=lockShapes.get(160+lag),b=lockShapes.get(240+lag),v=a.clone();
    for(int j=0;j<v.length;j++)v[j]=a[j]*.84375f+b[j]*.15625f;
    mesh.getKeyForm(key.b()).setPositions(v);
   }
  }
  float mixAt(float v,float[] keys,String[] poses){
   int j=1;while(j<keys.length-1&&v>keys[j])j++;
   float t=(v-keys[j-1])/(keys[j]-keys[j-1]);
   boolean l=on(poses[j-1]),r=on(poses[j]);
   if(l==r)return l?1:0;
   float x=l?1-t:t;
   return min(1,x*1.43f);
  }
  boolean on(String s){return states.get(s).contains(name);}
 }
 static void update(CTextureAtlas t)throws Exception{
  var api=Class.forName("com.live2d.util.a.a");
  t.getClass().getMethod("updateTexture",boolean.class,boolean.class,api).invoke(t,true,true,api.getMethod("e").invoke(null));
 }
 static Map<String,BufferedImage> packed=new LinkedHashMap<>();
 static LinkedHashMap<String,String[]> pack(Path dir,LinkedHashMap<String,String[]> rows)throws Exception{
  var result=new LinkedHashMap<String,String[]>();
  var groups=new LinkedHashMap<String,ArrayList<String[]>>();
  for(var row:rows.values()){
   String id=row[1];
   if(id.endsWith("_FillTemple")){groups.computeIfAbsent("FillTemple",k->new ArrayList<>()).add(row);continue;}
   if(id.endsWith("_FillLidSkin")){groups.computeIfAbsent("FillLidSkin",k->new ArrayList<>()).add(row);continue;}
   if(id.endsWith("_FillEdge")){
    groups.computeIfAbsent("FillEdges",k->new ArrayList<>()).add(row);
    continue;
   }
   if(id.endsWith("_FillBrow")){
    groups.computeIfAbsent("FillBrows",k->new ArrayList<>()).add(row);
    continue;
   }
   if(!id.startsWith("Alt")||id.equals("AltEyeSkin")){result.put(id,row);continue;}
   String label=id.substring(0,6);
   if(id.matches("Alt0(09|13|20)_.*")){
    label+=id.substring(6,8);
    label+=id.matches(".*_(Iris.*|Pupil|Catchlight)")?"_Pupil":"_Lids";
   }
   groups.computeIfAbsent(label,k->new ArrayList<>()).add(row);
  }
  var merged=new LinkedHashMap<String,String[]>();
  try(var out=new PrintWriter("groups.csv")){
   out.println("mesh,layer");
   for(var entry:groups.entrySet()){
    var layers=entry.getValue();String id=entry.getKey();
    var im=new BufferedImage(520,462,2);int x=520,y=462,r=0,b=0;
    for(var row:layers){
     out.println(id+","+row[1]);
     int u=Integer.parseInt(row[2]),v=Integer.parseInt(row[3]);
     var source=ImageIO.read(dir.resolve(row[7]).toFile());
     x=min(x,u);y=min(y,v);r=max(r,u+source.getWidth());b=max(b,v+source.getHeight());
     for(int j=0;j<source.getHeight();j++)for(int i=0;i<source.getWidth();i++){
      int c=source.getRGB(i,j);if(c==0)continue;
      if(im.getRGB(u+i,v+j)!=0)throw new Error("overlap");
      im.setRGB(u+i,v+j,c);
     }
    }
    for(var st:states.values()){
     boolean on=st.contains(layers.get(0)[1]);
     for(var row:layers)if(st.contains(row[1])!=on)throw new Error("visibility");
     if(on)st.add(id);
    }
    packed.put(id,im.getSubimage(x,y,r-x,b-y));merged.put(id,new String[]{id.startsWith("Fill")?"Support":"Variant",id,""+x,""+y});
   }
  }
  var temples=merged.remove("FillTemple");var lids=merged.remove("FillLidSkin");
  for(var pair:result.entrySet()){
   if(pair.getKey().equals("L_FillSclera"))continue;
   if(pair.getKey().equals("R_FillEarFold"))merged.put("FillTemple",temples);merged.put(pair.getKey(),pair.getValue());
   if(pair.getKey().equals("R_FillSclera")){
    merged.put("L_FillSclera",result.get("L_FillSclera"));
    merged.put("FillLidSkin",lids);
   }
  }
  return merged;
 }
 static void run(Path dev,String[] args)throws Exception{
  var dir=dev.resolve("trio-face-parts-v2");
  var rows=new LinkedHashMap<String,String[]>();
  for(String r:Files.readAllLines(dir.resolve("layers.csv"))){var a=r.split(",");if(!a[1].equals("id"))rows.put(a[1],a);}
  for(String r:Files.readAllLines(dir.resolve("visibility.csv"))){var a=r.split(",");states.computeIfAbsent(a[0],k->new HashSet<>()).add(a[1]);}
  boolean compact=args.length>1&&args[1].equals("free");
  if(compact)rows=pack(dir,rows);
  // A separate feathered fringe shadow, removable when compositing real hair.
  var shadow=new BufferedImage(64,54,2);
  for(int j=0;j<54;j++)for(int i=0;i<64;i++){
   double u=(i-24+.16*j)/31.,v=(j-29)/24.;
   double mask=pow(max(0,1-u*u-v*v),1.1);
   shadow.setRGB(i,j,((int)round(255*mask*min(1,j/16.))<<24)|0x50415c);
  }
  // Use the registered F53 alpha cutout to preserve the eye openings.
  var original=ImageIO.read(dev.resolve("trio-key-art-v6/full/mouth-053-front.png").toFile());
  var cut=ImageIO.read(dev.resolve("trio-face-parts-v1/mouth-053.png").toFile());
  var fringe=new BufferedImage(260,228,2);
  for(int y=12;y<240;y++)for(int x=130;x<390;x++){
   int c=original.getRGB(x,y),r=c>>16&255,b=c&255;
   if(r>182||b-r<5&&r>95||(cut.getRGB(x,y)>>>24)>90)continue;
   double taper=y<=88?0: y<=177?36*pow((y-88)/89.,1.65):36+(y-177)*.56;
   if(x<130+taper||x>390-taper)continue;
   if(y>203&&x>211&&x<308)continue;
   if(y>=158&&y<=174&&x>188&&x<325&&(cut.getRGB(x,y+7)>>>24)>128&&b-r<12)continue;
   fringe.setRGB(x-130,y-12,c);
  }
  packed.put("FrontLocks",fringe);
  rows.put("FrontLocks",new String[]{"Cast","FrontLocks","130","12"});
  packed.put("FringeCast",shadow);
  rows.put("FringeCast",new String[]{"Cast","FringeCast","194","155"});
  var contactMap=CornerArt.build(dev,compact);
  packed.put("LashContact",contactMap);
  rows.put("LashContact",new String[]{"Cast","LashContact","180","181"});
  if(!compact)throw new IllegalArgumentException("free only");
  var join=rows.get("R_EarJoin");
  var mask=ImageIO.read(dir.resolve(join[7]).toFile());
  var ref=ImageIO.read(dev.resolve("trio-key-art-v6/full/turn-072-front.png").toFile());
  var coords=new ArrayList<double[]>();
  for(String line:Files.readAllLines(Path.of("join.csv")))coords.add(Arrays.stream(line.split(",")).mapToDouble(Double::parseDouble).toArray());
  var detail=new BufferedImage(22,48,2);
  // Transfer only the inner helix and concha, with a feathered margin.
  for(int j=0;j<48;j++)for(int i=0;i<22;i++){
   if((mask.getRGB(i,j)>>>24)<250)continue;
   double px=0,py=0,sum=0;
   for(var pt:coords){
    double dx=i+159.5-pt[0],dy=j+183.5-pt[1],wt=1/pow(.25+dx*dx+dy*dy,1.65);
    px+=(pt[2]+dx)*wt;py+=(pt[3]+dy)*wt;sum+=wt;
   }
   px=px/sum-125;py=py/sum-120;
   double weight=min(1,min(min(i,21-i)/2.,min(j,47-j)/4.));
   int col=ref.getRGB((int)(608+(px-135)/.56),(int)(492+(py-74)/.56));
   if((col>>16&255)>110&&(col>>16&255)>(col&255)+8)
    detail.setRGB(i,j,((int)round(weight*255)<<24)|(col&0xffffff));
  }
  // Follow the projected triangles rather than averaging across the fold.
  earAtlas=new BufferedImage(88,192,2);
  var sample=new BufferedImage(520,462,2);
  var g=sample.createGraphics();
  g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
  g.translate(260,194);g.scale(.56,.56);g.translate(-608,-492);g.drawImage(ref,0,0,null);g.dispose();
  coords.clear();
  for(String line:Files.readAllLines(Path.of("projection.csv")))coords.add(Arrays.stream(line.split(",")).mapToDouble(Double::parseDouble).toArray());
  for(String line:Files.readAllLines(Path.of("triangles.csv"))){
   int[] ids=Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray();
   double[] a=coords.get(ids[0]),b=coords.get(ids[1]),c=coords.get(ids[2]);
   double ux=b[0]-a[0],uy=b[1]-a[1],vx=c[0]-a[0],vy=c[1]-a[1],det=ux*vy-uy*vx;
   for(int j=0;j<192;j++)for(int i=0;i<88;i++){
    double x=159+(i+.5)/4-a[0],y=183+(j+.5)/4-a[1];
    double u=(x*vy-y*vx)/det,v=(y*ux-x*uy)/det;
    if(u<0||v<0||u+v>1||(mask.getRGB(i/4,j/4)>>>24)<250)continue;
    int px=(int)(a[2]+u*(b[2]-a[2])+v*(c[2]-a[2])),py=(int)(a[3]+u*(b[3]-a[3])+v*(c[3]-a[3]));
    int col=sample.getRGB(px,py);
    // Filter within the ear to reduce high-frequency flicker.
    int avg=0;
    for(int shift=0;shift<=16;shift+=8){
     int acc=0;
     for(int yy=-1;yy<=1;yy++)for(int xx=-1;xx<=1;xx++)
      acc+=(yy==0?2:1)*(xx==0?2:1)*(sample.getRGB(px+xx,py+yy)>>shift&255);
     double sharp=.26+.74*max(0,min(1,(px-174)/7.));
     avg|=(int)round((1-sharp)*acc/16.+sharp*(col>>shift&255))<<shift;
    }
    col=avg;
    if((col>>16&255)>95&&(col>>16&255)>(col&255)+6){
     double blend=min(1,min(min(i,87-i)/1.4,min(j,191-j)/8.));
     earAtlas.setRGB(i,j,((int)round(255*blend)<<24)|(col&0xffffff));
    }
   }
  }
  packed.put("R_EarDetail",detail);
  rows.put("R_EarDetail",new String[]{"Cast","R_EarDetail","159","183"});
  rig(compact);
  parent("FringeVisibility","ParamFringe",0,1);
  parent("IrisVisibility","ParamEyeOpen",0,.21f,.29f,.5f,.67f,.83f,1,1.1f,1.2f);
  atlas=new CTextureAtlas(doc,"Face",2048,2048);doc.getTextureManager().addTextureAtlas(atlas,0);
  for(String group:"Cast Variant Clean Original Support".split(" "))for(var row:rows.values())if(row[0].equals(group)){
   var p=new Panel(dir,row,panels.size());panels.add(p);p.build();
  }
  doc.setup();update(atlas);File out=new File(compact?"NagiFace-v55-FREE.cmo3":"NagiFace-v55.cmo3");
  if(args.length>2)out=new File(args[2]);
  else if(!doc.saveModel(out,false))throw new IOException();
  doc=CModelSource.Companion.a(out,false);var live=doc.createModelInstance(RenderType.NORMAL);doc.updateModelInstances();
  for(String id:java.util.List.of("FaceTurn","FringeVisibility","IrisVisibility")){
   var names=new TreeSet<String>();
   var source=live.getDeformer(new CDeformerId(id)).getSource();
   for(var key:source.getKeyformGridSource().getKeyformsOnGrid())for(var k:key.a().a())
    names.add(doc.getParameterSourceSet().get(k.getParameterGuid()).getId().toString());
   System.out.println("BIND,"+id+","+names.size()+","+String.join("|",names));
   if(names.size()!=1)throw new Error(id);
  }
  var cache=doc.getTextureManager().getTextureAtlases().get(0);
  if(cache.getCachedAtlasImage()==null)update(cache);
  cache.getCachedAtlasImage().getImage().writeImage(new File("atlas.png"));
  var img=ImageIO.read(new File("atlas.png"));
  try(var log=new PrintWriter("mesh.csv");var bare=new DataOutputStream(new BufferedOutputStream(new FileOutputStream("ears.bin")));var bin=new DataOutputStream(new BufferedOutputStream(new FileOutputStream("motion.bin")))){
   log.println("layer,vertices,triangles,x,y,w,h,atlasX,atlasY,textureDiff,restError");
   for(var p:panels){
    var m=live.getArtMesh(p.id);var src=m.getSource();
    var names=new TreeSet<String>();
    for(var key:src.getKeyformGridSource().getKeyformsOnGrid())for(var k:key.a().a())
     names.add(doc.getParameterSourceSet().get(k.getParameterGuid()).getId().toString());
    System.out.println("BIND,"+p.name+","+names.size()+","+String.join("|",names));
    if(names.size()>2)throw new Error(p.name);
    if(src.getIndices().length!=p.tri.length||src.getUvs().length!=p.uv.length)throw new Error(p.name);
    if(!Arrays.equals(src.getIndices(),p.tri))throw new Error(p.name);
    float uvError=0;
    for(int u=0;u<p.uv.length;u++){
     int span=u%2==0?p.w:p.h;
     int scale=1;
     uvError=max(uvError,abs(src.getUvs()[u]*scale-p.uv[u]));
    }
    System.out.println("UV "+p.name+" "+uvError);
    int diff=0;float err=0;var pos=m.getCalculatedForm().getPositions();
    for(int i=0;i<pos.length;i++){err=max(err,abs(p.uv[i]-pos[i]));bin.writeFloat(p.uv[i]);}
    for(int i:p.tri)bin.writeInt(i);
    for(int i=0;i<p.rgba.length;i++){int step=p.name.equals("R_EarDetail")?4:p.name.equals("LashContact")?5:1;int c=img.getRGB(p.tx+step*(i%p.w)+step/2,p.ty+step*(i/p.w)+step/2);if(c!=p.rgba[i]&&((c|p.rgba[i])>>>24)!=0)diff++;}
    log.println(p.name+","+pos.length/2+","+p.tri.length/3+","+p.x+","+p.y+","+p.w+","+p.h+","+p.tx+","+p.ty+","+diff+","+err);
   }
   for(String row:Files.readAllLines(Path.of("controls.csv")).subList(1,161)){
    var a=row.split(",");int j=1;
    for(String name:params.keySet())live.getParameterSet().setValue(new CParameterId(name),Float.parseFloat(a[j++]));
    doc.updateModelInstances();
    if(live.getDeformer(new CDeformerId("FringeVisibility")).getCalculatedForm().getOpacity()!=0)throw new Error("default");
    for(var p:panels)if(p.name.contains("Ear")){
     var form=live.getArtMesh(p.id).getCalculatedForm();
     bare.writeFloat(form.getOpacity());
     for(float v:form.getPositions())bare.writeFloat(v);
    }
    live.getParameterSet().setValue(new CParameterId("ParamFringe"),1);
    doc.updateModelInstances();
    if(live.getDeformer(new CDeformerId("FringeVisibility")).getCalculatedForm().getOpacity()<.99999f)throw new Error("fringe "+row);
    for(var p:panels){
     var m=live.getArtMesh(p.id);var f=m.getCalculatedForm();
     float alpha=f.getOpacity();
     if(p.name.matches("[RL]_(Iris.*|Catchlight|Pupil)"))alpha*=live.getDeformer(new CDeformerId("IrisVisibility")).getCalculatedForm().getOpacity();
     bin.writeFloat(alpha);
     var tint=f.getMultiplyColor();
     bin.writeFloat(tint==null?1:tint.getR());bin.writeFloat(tint==null?1:tint.getG());bin.writeFloat(tint==null?1:tint.getB());
     for(float v:f.getPositions())bin.writeFloat(v);
    }
   }
  }
  System.out.println("OK "+panels.size());
 }
 public static void main(String[] args){try{run(Path.of(args[0]),args);System.exit(0);}catch(Throwable e){e.printStackTrace();System.exit(1);}}
}
