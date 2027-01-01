import static java.lang.Math.*;
import java.util.*;
import java.awt.*;
import java.awt.geom.*;
class Root extends Hair {
 static boolean baseline;
 static void underlay(){
  if(baseline||!pose.startsWith("turn")||(!PanelsT.active&&abs(yaw)<1e-8))return;
  if(PanelsT.active){PanelsT.draw();return;}
  int sign=yaw>0?-1:1;
  double k=min(1,abs(yaw)/.54),t=smooth(k);
  double strength=smooth(abs(yaw)/.065);
  // The ear is fixed to the body. The far-side root has greater foreshortening.
  double inner=sign<0?70-20*t-10*Pose.gain(toDegrees(yaw)):70-11*t;
  double edge=sign<0?88-3*t:88;
  var path=new Path2D.Double();
  path.moveTo(45,102);
  path.curveTo(68,109,edge+6,138,edge,184);
  path.curveTo(edge-1,209,inner+16,202,inner-3,229);
  path.curveTo(inner+1,177,inner+2,143,45,102);path.closePath();
  var tx=g.getTransform();
  g.setTransform(new AffineTransform());g.translate(592+Mix.hx,Mix.hy);g.scale(sign,1);
  var comp=g.getComposite();g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,(float)strength));
  current=sign<0?6:8;
  g.setPaint(new GradientPaint(67,110,new Color(43,42,68),78,203,new Color(62,59,91)));
  g.fill(path);
  var clip=g.getClip();g.clip(path);
  var highlight=new Path2D.Double();
  highlight.moveTo(51,106);highlight.curveTo(84,129,76,174,71,211);
  highlight.curveTo(81,176,84,135,51,106);g.setColor(new Color(161,154,210,34));g.fill(highlight);
  g.setClip(clip);line(1.2,new Color(34,30,62,218));g.draw(path);
  captureFinal(path);
  g.setComposite(comp);g.setTransform(tx);
 }
}
