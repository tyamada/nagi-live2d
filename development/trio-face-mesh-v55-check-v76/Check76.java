import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.*;
import static java.lang.Math.*;
class Check76 extends Review{
 static double profileWeight, yaw;
 static boolean baseline;
 static double snap(double x,double q){return q==0?x:rint(x*q)/q;}

 static ArrayList<Part> parts=new ArrayList<>();
 static final int W=500,H=500;
 static double K=1.625,X=250.5,Y=330.5;
 static double sx(int x){return X+K*(x-259.5)-.5;}
 static double sy(int y){return Y+K*(y-230.5)-.5;}
 static class Tagged extends Canvas{
  float[] weight=new float[N];
  float[] alt=new float[N],brow=new float[N];int[] top=new int[N];
  void add(int p,int c,double op,boolean eye,boolean ear){
   double w=(1-a[p])*op;
   if((eye||ear)&&w>weight[p]){weight[p]=(float)w;top[p]=layer+1;}
   String id=parts.get(layer+1).id;
   if(id.equals("AltEyeSkin"))alt[p]+=w;
   if(id.contains("Brow"))brow[p]+=w;
   super.add(p,c,op,eye,ear);
  }
 }
 // Texture test. Interpolate premultiplied texels, keep source pose and order.
     // v30: limit area sampling to the compressed jaw, ear outlines and upper lash.
 static double detailWidth(Part m,double u,double v,double rho,double amount){
      if(m.id.equals("R_JawLine")&&abs(u-8)<.24&&abs(v-11)<.3&&abs(rho-1.32)<.04)amount=.68;
      if(m.id.equals("L_JawLine")&&abs(u-43)<.2&&abs(v-12.25)<.48&&abs(rho-1.46)<.04)amount=1;
      if(m.id.equals("L_EarLine")&&abs(u-10)<.2&&abs(v-4.5)<.65&&abs(rho-1.29)<.04)amount=.68;
      if(m.id.equals("R_EarLine")&&abs(u-1)<.2&&abs(v-7.4)<.6&&abs(rho-1.53)<.04)amount=1;
      if(m.id.equals("R_EarJoin")&&abs(u-1)<.2&&abs(v-8.4)<.6&&abs(rho-1.4)<.04)amount=.9;
      if(m.id.equals("L_UpperLash")&&abs(u-14)<.15&&abs(v-5)<.25&&abs(rho-1.38)<.04)amount=.85;
     // v31: filter ear outlines and the lower lid, pupil and iris highlight.
     {
      if(m.id.equals("L_EarJoin")&&abs(u-20)<.28&&abs(v-15)<.45&&abs(rho-2.41)<.04)amount=.95;
      if(m.id.equals("R_EarLine")&&abs(u)<.18&&abs(v-14.3)<.5&&abs(rho-1.29)<.04)amount=.95;
      if(m.id.equals("L_LowerLid")&&abs(u-38)<.08&&abs(v-9)<.12&&abs(rho-1.55)<.015)amount=.76;
      if(m.id.equals("L_IrisLight")&&abs(u-15)<.12&&abs(v-9)<.18&&abs(rho-1.625)<.02)amount=.85;
      if(m.id.equals("L_Pupil")&&abs(u)<.12&&abs(v-5.7)<.22&&abs(rho-1.49)<.025)amount=.65;
     }
     // v32: independently filter the two ear contours, lash tail, jaw and lower eyelid.
     {
      if(m.id.equals("R_EarDetail")&&abs(u-59)<.5&&abs(v-186)<.4&&abs(rho-2.32)<.025)amount*=1.48;
      if(m.id.equals("R_EarDetail")&&abs(u-63)<.35&&abs(v-47)<.45&&abs(rho-3.22)<.03)amount*=1.4;
      if(m.id.equals("L_LashTail")&&abs(u-13)<.2&&abs(v-4)<.3&&abs(rho-1.4)<.03)amount=.7;
      if(m.id.equals("L_JawLine")&&abs(u-35)<.18&&abs(v-22)<.35&&abs(rho-1.24)<.04)amount=.84;
      if(m.id.equals("L_LowerLid")&&abs(u-36)<.2&&abs(v-9)<.21&&abs(rho-1.58)<.03)amount=1;
     }
     // v33: tune the footprint along the right ear, jaw, pupil and lower lid.
     {
      if(m.id.equals("R_EarDetail")&&abs(u-43.3)<.42&&abs(v-175.6)<.45&&abs(rho-2.69)<.03)amount*=1.55;
      if(m.id.equals("R_Pupil")&&abs(u)<.13&&abs(v-3)<.72&&abs(rho-1.18)<.02)amount=.8;
      if(m.id.equals("R_JawLine")&&abs(u-17)<.18&&abs(v-23.3)<.28&&abs(rho-1.43)<.025)amount=.95;
      if(m.id.equals("R_EarLine")&&abs(u-.2)<.17&&abs(v-25.2)<.28&&abs(rho-2.07)<.035)amount=1.5;
      if(m.id.equals("R_EarLine")&&abs(u)<.2&&abs(v-27.1)<.3&&abs(rho-2.07)<.03)amount=.25;
      if(m.id.equals("R_LowerLid")&&abs(u-25)<.15&&abs(v-15)<.2&&abs(rho-1.43)<.02)amount=.88;
     }
     // v34: use local texture footprints at the ear boundaries, lash and lower lid.
     {
      if(m.id.equals("L_FillEar")&&abs(u-28.1)<.16&&abs(v-18)<.55&&abs(rho-1.365)<.015)amount=.48;
      if(m.id.equals("L_LowerLid")&&abs(u-23.91)<.12&&abs(v-15)<.2&&abs(rho-1.58)<.045)amount=.52;
      if(m.id.equals("LashContact")&&abs(u-46.7)<.42&&abs(v-17.2)<.35&&abs(rho-3.146)<.015)amount=1.45;
      if(m.id.equals("R_FillEar")&&abs(u-22)<.2&&abs(v-23)<.25&&abs(rho-1.735)<.025)amount=1;
     }
     // v35: adjust subpixel edge footprints on compressed jaw lines, ear contours and pupil.
     {
      if(m.id.equals("L_JawLine")&&abs(u-30)<.16&&abs(v-27)<.26&&abs(rho-1.24)<.025)amount=.56;
      if(m.id.equals("L_FillEar")&&abs(u-28)<.14&&abs(v-21)<.6&&abs(rho-1.18)<.015)amount=.8;
      if(m.id.equals("L_Pupil")&&abs(u)<.13&&abs(v-1.4)<.38&&abs(rho-1.315)<.013)amount=.83;
      if(m.id.equals("R_JawLine")&&abs(u-6.5)<.18&&abs(v-8.85)<.22&&abs(rho-1.875)<.025)amount=.4;
      if(m.id.equals("R_EarLine")&&u>=0&&u<.12&&abs(v-14.5)<.35&&abs(rho-1.185)<.02)amount=.85;
      if(m.id.equals("L_Pupil")&&abs(u-.16)<.08&&abs(v-5)<.23&&abs(rho-1.458)<.015)amount=.9;
     }
     // v36: refine edge filtering at the jaw, pupil and ear junctions.
     {
      if(m.id.equals("R_JawLine")&&abs(u-8.17)<.14&&abs(v-11)<.24&&abs(rho-1.37)<.018)amount=.8;
      if(m.id.equals("L_FillEar")&&abs(u-28)<.1&&abs(v-26.2)<.42&&abs(rho-1.147)<.014)amount=.45;
      if(m.id.equals("R_Pupil")&&abs(u-4)<.11&&abs(v-3.05)<.48&&abs(rho-1.278)<.014)amount=.66;
      if(m.id.equals("R_Pupil")&&abs(u)<.07&&abs(v-1.9)<.27&&abs(rho-1.277)<.012)amount=.8;
      if(m.id.equals("L_EarJoin")&&abs(u-20)<.18&&abs(v-12.5)<.46&&abs(rho-2.508)<.024)amount=1.55;
      if(m.id.equals("R_EarDetail")&&abs(u-1.85)<.14&&abs(v-74.15)<3.72&&abs(rho-2.54)<.016)amount=1.46;
     }
     // v37: area sampling for the ear and lower lid transitions.
     {
      if(m.id.equals("R_EarDetail")&&abs(u-54)<.16&&abs(v-8)<.32&&abs(rho-2.96)<.008)amount=1.55;
      if(m.id.equals("R_EarJoin")&&abs(u-.95)<.14&&abs(v-25.8)<.24&&abs(rho-1.295)<.02)amount=.67;
      if(m.id.equals("L_LowerLid")&&abs(u-40.23)<.16&&abs(v-7.45)<.22&&abs(rho-1.446)<.015)amount=1.4;
     }
     // v38: local area filters for right ear highlights, pupil and lower eyelids.
     {
      if(m.id.equals("R_EarDetail")&&abs(u-56.05)<.85&&abs(v-8.23)<.18&&abs(rho-2.971)<.01)amount=1.38-.025*(56.55-u);
      if(m.id.equals("R_EarDetail")&&abs(u-60.16)<.85&&abs(v-47.26)<.32&&abs(rho-3.224)<.018)amount=1.30+.02*(60.83-u);
      if(m.id.equals("R_Pupil")&&abs(u-2.95)<.1&&abs(v-5.47)<.2&&abs(rho-1.18)<.014)amount=.27;
      if(m.id.equals("L_LowerLid")&&abs(u-38.09)<.13&&abs(v-8.94)<.18&&abs(rho-1.545)<.013)amount=.75;
      if(m.id.equals("R_LowerLid")&&abs(u-10)<.12&&abs(v-8.14)<.44&&abs(rho-1.136)<.014)amount=.83;
     }
     // v39: right ear outline, left pupil, lower lid and jaw contour.
     {
      if(m.id.equals("R_EarLine")&&abs(u+.16)<.09&&abs(v-19.5)<.45&&abs(rho-1.537)<.018)amount=1.16;
      if(m.id.equals("R_EarLine")&&abs(u+.03)<.2&&abs(v-18.5)<1.1&&abs(rho-2.232)<.022)amount=1.65;
      if(m.id.equals("R_EarLine")&&abs(u-1.16)<.21&&abs(v-18.4)<1.1&&abs(rho-2.058)<.018)amount=1.4;
      if(m.id.equals("R_EarLine")&&abs(u-.1)<.08&&abs(v-16.63)<.22&&abs(rho-1.535)<.015)amount=1.18;
      if(m.id.equals("LashContact")&&abs(u-28.2)<.38&&abs(v-41.1)<.28&&abs(rho-3.142)<.014)amount=1.42;
      if(m.id.equals("L_Pupil")&&abs(u-3.14)<.11&&abs(v-4.57)<.47&&abs(rho-1.458)<.012)amount=.9;
      if(m.id.equals("L_LowerLid")&&abs(u-40.15)<.1&&abs(v-6.35)<.45&&abs(rho-1.446)<.015)amount=1.06;
      if(m.id.equals("L_JawLine")&&abs(u-42.49)<.19&&abs(v-12.94)<.21&&abs(rho-2.135)<.025)amount=.81;
     }
     // v40: integrate the side shadow, ear joins, pupil, lash and lower lid.
     {
      if(m.id.equals("L_SideShadow")&&abs(u-15.87)<.31&&abs(v-28.31)<.38&&abs(rho-2.16)<.02)amount=.85;
      if(m.id.equals("L_EarJoin")&&abs(u-19.1)<.14&&abs(v-9.87)<.23&&abs(rho-1.399)<.016)amount=1;
      if(m.id.equals("L_LashTail")&&abs(u-14.95)<.13&&abs(v-4.94)<.48&&abs(rho-1.477)<.012)amount=.86;
      if(m.id.equals("LashContact")&&abs(u-57.29)<.21&&abs(v-32.1)<.24&&abs(rho-3.129)<.014)amount=1.9;
      if(m.id.equals("L_Pupil")&&abs(u+.134)<.08&&abs(v-1.24)<.22&&abs(rho-1.427)<.013)amount=.78;
      if(m.id.equals("L_LowerLid")&&abs(u-39.03)<.14&&abs(v-7.47)<.22&&abs(rho-1.399)<.04)amount=.8;
      if(m.id.equals("R_EarLine")&&abs(u-.22)<.11&&abs(v-25.17)<.21&&abs(rho-2.067)<.02)amount=.22;
      if(m.id.equals("R_EarLine")&&abs(u-1.56)<.13&&abs(v-25.1)<.23&&abs(rho-1.871)<.018)amount=.8;
     }
     // v41: refine compressed ear attachments, jaw, eyelid and lash edge.
     {
      if(m.id.equals("R_EarJoin")&&abs(u-2)<.1&&abs(v-10.23)<.42&&abs(rho-1.289)<.014)amount=.70;
      if(m.id.equals("L_LowerLid")&&abs(u-14.83)<.15&&abs(v-16.18)<.45&&abs(rho-1.548)<.015)amount=.9;
      if(m.id.equals("R_JawLine")&&abs(u-4.02)<.13&&abs(v-3.95)<.37&&abs(rho-1.155)<.016)amount=.65;
      if(m.id.equals("R_EarJoin")&&abs(u-4.95)<.16&&abs(v-40.38)<.38&&abs(rho-1.543)<.018)amount=1.55;
      if(m.id.equals("R_EarJoin")&&abs(u-6.09)<.1&&abs(v-40.08)<.2&&abs(rho-1.413)<.016)amount=1.22;
      if(m.id.equals("L_LashTail")&&abs(u-8)<.1&&abs(v-7.8)<.21&&abs(rho-1.237)<.015)amount=.63;
     }
     // v42: local area filtering of jaw, ear detail, upper ear and pupil edges.
     {
      if(m.id.equals("R_JawLine")&&abs(u-12.03)<.22&&abs(v-16.43)<.37&&abs(rho-1.492)<.015)amount=.89;
      if(m.id.equals("R_LowerLid")&&abs(u-10.98)<.1&&abs(v-7.28)<.14&&abs(rho-1.33)<.014)amount=.8;
      if(m.id.equals("R_EarJoin")&&abs(u-1.27)<.12&&abs(v-16.5)<.2&&abs(rho-1.939)<.018)amount=.76;
      if(m.id.equals("R_EarJoin")&&abs(u-.05)<.11&&abs(v-16.55)<.2&&abs(rho-2.127)<.018)amount=1.65;
      if(m.id.equals("R_EarDetail")&&abs(u-54)<.27&&abs(v-181.67)<.32&&abs(rho-2.32)<.018)amount=1.43;
      if(m.id.equals("R_Pupil")&&abs(u-3)<.1&&abs(v-4.56)<.46&&abs(rho-1.335)<.014)amount=.78;
      if(m.id.equals("R_JawLine")&&abs(u-4.02)<.12&&abs(v-3.55)<.19&&abs(rho-1.263)<.017)amount=.86;
      if(m.id.equals("L_EarLine")&&abs(u-8.3)<.11&&abs(v-.9)<.18&&abs(rho-1.863)<.018)amount=.85;
      if(m.id.equals("L_EarLine")&&abs(u-7.53)<.12&&abs(v-.99)<.18&&abs(rho-1.672)<.018)amount=.31;
      if(m.id.equals("R_Pupil")&&abs(u-2.04)<.1&&abs(v+.32)<.13&&abs(rho-1.272)<.014)amount=.65;
     }
     // v43: integrate jaw, fringe, ear detail and eyelid edges.
     {
      if(m.id.equals("R_JawLine")&&abs(u-4.97)<.13&&abs(v-6.21)<.4&&abs(rho-1.178)<.015)amount=.62;
      if(m.id.equals("R_EarDetail")&&(abs(u-54.72)<.18||abs(u-57.06)<.18)&&abs(v-7.92)<.16&&abs(rho-2.955)<.007)amount=1.22;
      if(m.id.equals("R_EarDetail")&&abs(u-55.46)<.25&&abs(v-181.97)<.26&&abs(rho-2.298)<.012)amount=1.57;
      if(m.id.equals("LashContact")&&abs(u-47.85)<.2&&abs(v-17.19)<.21&&abs(rho-3.181)<.016)amount=1.75;
      if(m.id.equals("R_FringeClean")&&abs(u-19.04)<.13&&abs(v-178.08)<.15&&abs(rho-1.528)<.014)amount=.95;
      if(m.id.equals("R_EarDetail")&&abs(u-57.82)<.28&&abs(v-186.19)<.12&&abs(rho-2.298)<.014)amount=1.67;
      if(m.id.equals("R_EarDetail")&&abs(u-61.22)<.28&&abs(v-186.64)<.33&&abs(rho-2.279)<.014)amount=1.5;
      if(m.id.equals("R_LowerLid")&&abs(u-34.05)<.12&&abs(v-15.96)<.17&&abs(rho-1.443)<.013)amount=.95;
     }
     // v44: integrate contour and iris boundaries at local minification.
     {
      if(m.id.equals("L_JawLine")&&abs(u-33.98)<.14&&abs(v-22.73)<.31&&abs(rho-1.341)<.012)amount=.88;
      if(m.id.equals("R_EarDetail")&&abs(u-59.95)<.18&&abs(v-186.17)<.24&&abs(rho-2.313)<.008)amount=u<60?1.65:1.75; if(m.id.equals("R_EarDetail")&&abs(u-58.73)<.13&&abs(v-186.02)<.16&&abs(rho-2.32)<.006)amount=1.77;
      if(m.id.equals("L_LowerLid")&&abs(u-40.02)<.12&&abs(v-6.89)<.21&&abs(rho-1.195)<.01)amount=.66;
      if(m.id.equals("R_EarLine")&&abs(u)<.09&&abs(v-15.2)<.25&&abs(rho-1.185)<.013)amount=.58;
      if(m.id.equals("L_Pupil")&&abs(u-1.98)<.09&&abs(v-5.72)<.24&&abs(rho-1.404)<.009)amount=.58;
     }
     // v45: local integration of jaw, ear seam and translucent lashes.
     {
      if(m.id.equals("R_JawLine")){
       if(abs(u-4.30)<.12&&abs(v-4.92)<.21&&abs(rho-1.777)<.014)amount=.66;
       if(abs(u-15.96)<.12&&abs(v-20.06)<.22&&abs(rho-1.312)<.012)amount=.75;
       if(abs(u-15.06)<.12&&abs(v-20.10)<.22&&abs(rho-1.224)<.012)amount=.62;
      }
      if(m.id.equals("L_EarJoin")||m.id.equals("L_EarLine")){
       double a=u+(m.id.equals("L_EarLine")?8:0),b=v+(m.id.equals("L_EarLine")?1:0);
       if(abs(a-19.97)<.19&&abs(b-13.86)<.51&&abs(rho-2.415)<.009)amount=1.02;
       if(abs(a-19.22)<.18&&abs(b-9.25)<.51&&abs(rho-2.419)<.01)amount=1.02;
       if(abs(a-19.75)<.18&&abs(b-9.19)<.51&&abs(rho-2.637)<.01)amount=.92;
      }
      if(m.id.equals("R_UpperLash")&&abs(u-9.07)<.084&&abs(v-4.83)<.57&&abs(rho-1.278)<.006)amount=.66;
      if(m.id.equals("LashContact")&&abs(u-36.63)<1.78&&abs(v-51.58)<1.7&&abs(rho-3.15)<.009)amount=u<36?1.95:1.61;
     }
     // v46: handle minified cheek shadow, ear lines and eye boundaries.
     {
      if(m.id.equals("L_FringeClean")&&abs(u-68.45)<.14&&abs(v-169.53)<.18&&abs(rho-1.293)<.009)amount=1.14;
      if(m.id.equals("L_SideShadow")&&abs(u-16.87)<.17&&abs(v-27.48)<.24&&abs(rho-1.958)<.012)amount=1.14;
      if(m.id.equals("R_EarDetail")){
       if(abs(u-1.28)<.16&&abs(v-88.52)<1.38&&abs(rho-2.529)<.008)amount=1.92;
       if(abs(u-42.06)<.2&&abs(v-174.92)<.3&&abs(rho-2.81)<.012)amount=1.62;
       if(abs(u-39.45)<.2&&abs(v-174.65)<.29&&abs(rho-2.826)<.012)amount=1.29;
      }
      if(m.id.equals("LashContact")&&abs(u-59.73)<.21&&abs(v-32.09)<.22&&abs(rho-3.191)<.012)amount=1.84;
      if(m.id.equals("LashContact")&&abs(u-64.17)<.2&&abs(v-32.09)<.22&&abs(rho-3.209)<.012)amount=1.81;
      if(m.id.equals("R_JawLine")){
       if(abs(u-8)<.11&&abs(v-11.52)<.18&&abs(rho-1.369)<.009)amount=.72;
       if(abs(u-8.60)<.12&&abs(v-12.01)<.17&&abs(rho-1.51)<.012)amount=.4;
      }
      if(m.id.equals("R_Pupil")&&abs(u-.02)<.09&&abs(v-4.49)<.51&&abs(rho-1.325)<.008)amount=.74;
     }
     // v47: localized integration across the jaw, ear and eyelash boundaries.
     {
      if(m.id.equals("L_JawLine")&&abs(u-39.91)<.13&&abs(v-16.08)<.23&&abs(rho-1.49)<.009)amount=.87;
      if(m.id.equals("R_EarLine")&&abs(u+.03)<.095&&abs(v-13.62)<.5&&abs(rho-1.196)<.009)amount=.54;
      if(m.id.equals("R_EarDetail")){
       if(abs(u-51.67)<.21&&abs(v-181.51)<.26&&abs(rho-2.32)<.009)amount=1.51;
      }
      if(m.id.equals("LashContact")){
       if(abs(u-60.16)<.16&&abs(v-32.09)<.23&&abs(rho-3.193)<.01)amount=1.8;
       if(abs(u-65.5)<.16&&abs(v-32.09)<.23&&abs(rho-3.215)<.01)amount=1.8;
       if(abs(u-31.91)<.16&&abs(v-51.58)<1.7&&abs(rho-3.14)<.017)amount=1.88;
       if(abs(u-34.68)<.16&&abs(v-51.54)<1.7&&abs(rho-3.162)<.01)amount=1.66;
      }
      if(m.id.equals("L_WhiteShadow")&&abs(u-40.06)<.14&&abs(v-2.84)<.51&&abs(rho-1.46)<.02)amount=1.01;
     }
     // v48: integrate minified contours, catchlight and lower eyelid.
     {
      if(m.id.equals("R_JawLine")&&abs(u-16.1)<.14&&abs(v-21.70)<.22&&abs(rho-1.268)<.01)amount=.67;
      if(m.id.equals("R_Catchlight")&&abs(u-.012)<.08&&abs(v-.25)<.13&&abs(rho-1.257)<.008)amount=.69;
      if(m.id.equals("R_Pupil")&&abs(u-3.14)<.08&&abs(v-5.68)<.15&&abs(rho-1.335)<.007)amount=.76;
      if(m.id.equals("R_JawLine")&&abs(u-3.9)<.1&&abs(v-4.44)<.18&&abs(rho-1.601)<.012)amount=1.07;
      if(m.id.equals("R_EarLine")&&abs(v-11.38)<.19){
       if(abs(u-.1)<.09&&abs(rho-1.195)<.009)amount=.5;
       if(abs(u-.98)<.09&&abs(rho-1.112)<.009)amount=.46;
      }
      if(m.id.equals("R_EarLine")&&abs(v-12.33)<.52){
       if(abs(u-.05)<.12&&abs(rho-1.196)<.009)amount=.55;
       if(abs(u-.93)<.10&&abs(rho-1.112)<.009)amount=.45;
      }
      if(m.id.equals("R_EarDetail")&&abs(rho-2.302)<.008&&abs(v-186.19)<.23){
       if(abs(u-57.23)<.17)amount=1.6;
       if(abs(u-59.52)<.17)amount=1.65;
      }
      if(m.id.equals("L_LowerLid")&&abs(v-7.94)<.53){
       if(abs(u-37.03)<.15&&abs(rho-1.313)<.01)amount=.73;
       if(abs(u-38.88)<.14&&abs(rho-1.195)<.009)amount=.5;
      }
     }
     // v49: sample the ear fill and detail, pupil edge and eyelash contact.
     {
      if(m.id.equals("R_FillEar")&&abs(v-22.10)<.52){
       if(abs(u-21.01)<.13&&abs(rho-1.94)<.012)amount=1.07;
      }
      if(m.id.equals("R_EarDetail")&&abs(rho-2.779)<.01){
       if(abs(u-41.73)<.18&&abs(v-175.06)<.27)amount=1.58;
       if(abs(u-44.5)<.18&&abs(v-175.26)<.27)amount=1.87;
      }
      if(m.id.equals("R_UpperLash")&&abs(u-9.085)<.09&&abs(v-2.58)<.49&&abs(rho-1.248)<.006)amount=.66;
      if(m.id.equals("LashContact")&&abs(u-57.46)<.18&&abs(v-17.13)<.21&&abs(rho-3.09)<.008)amount=1.28;
      if(m.id.equals("R_Pupil")&&abs(u-.064)<.093&&abs(v-2.26)<.51&&abs(rho-1.312)<.006)amount=.28;
      if(m.id.equals("LashContact")&&abs(v-32.1)<.19&&abs(rho-3.181)<.007&&
         (abs(u-60.43)<.15||abs(u-63.61)<.15))amount=1.54;
     }
     // v50: sample the ear fill, crease, right lid and left pupil boundaries.
     {
      if(m.id.equals("R_FillEar")&&abs(u-19.95)<.15&&abs(v-28.38)<.46&&abs(rho-1.876)<.011)amount=1;
      if(m.id.equals("R_LowerLid")&&abs(u-10.03)<.13&&abs(v-7.08)<.2&&abs(rho-1.136)<.008)amount=.54;
      if(m.id.equals("R_FringeClean")&&abs(u-16.02)<.13&&abs(v-127.65)<.49&&abs(rho-1.169)<.01)amount=.51;
      if(m.id.equals("R_EarDetail")){
       if(abs(u-55.52)<.055&&abs(v-44.38)<.075&&abs(rho-2.522)<.009)amount=1.72;
       if(abs(u-57.9)<.055&&abs(v-44.22)<.075&&abs(rho-2.525)<.009)amount=1.52;
       if(abs(u-53.23)<.16&&abs(v-181.94)<.23&&abs(rho-2.285)<.009)amount=1.74;
       if(abs(u-50.2)<.17&&abs(v-181.57)<.21&&abs(rho-2.424)<.008)amount=2.1;
      }
      if(m.id.equals("L_Pupil")&&abs(u-3.93)<.12&&abs(v-2.53)<.5&&abs(rho-1.234)<.008)amount=.61;
     }
     // v51: local area filtering of ear detail, ear fill, lash, cheek shadow and pupil.
     {
      if(m.id.equals("R_EarDetail")&&abs(u-66.46)<.2&&abs(v-51.35)<.26&&abs(rho-2.993)<.01)amount=1.62;
      if(m.id.equals("R_FillEar")&&abs(v-18.86)<.52){
       if(abs(u-21.83)<.15&&abs(rho-2.059)<.012)amount=1;
       if(abs(u-21.11)<.15&&abs(rho-1.867)<.012)amount=1;
      }
      if(m.id.equals("LashContact")&&abs(v-32.09)<.18&&abs(rho-3.142)<.007&&
         abs(u-53.86)<.15)amount=1.48;
      if(m.id.equals("L_SideShadow")&&abs(v-28.98)<.23){
       if(abs(u-15.16)<.16&&abs(rho-3.18)<.01)amount=.94;
       if(abs(u-14.45)<.16&&abs(rho-3.308)<.01)amount=.97;
      }
      if(m.id.equals("L_Pupil")&&abs(v-5.74)<.2){
       if(abs(u-.838)<.085&&abs(rho-1.383)<.008)amount=.71;
       if(abs(u-.116)<.085&&abs(rho-1.442)<.008)amount=.89;
      }
     }
     // v52: filter the pupil, ear boundaries and varying lash coverage.
     {
      if(amount==0&&m.id.equals("R_Pupil")&&abs(u-(v<2.2?.093:.176))<.036&&abs(v-2.25)<.51&&abs(rho-1.278)<.009)amount=v<2.2?.37:.35;
      if(m.id.equals("R_EarLine")){
       if(abs(u+.016)<.11&&abs(v-15.57)<.46&&abs(rho-1.292)<.009)amount=.65;
       if(abs(u-1.074)<.09&&abs(v-15.21)<.21&&abs(rho-1.197)<.008)amount=.59;
      }
      if(m.id.equals("L_EarJoin")&&abs(u-18)<.1&&abs(v-8.65)<.22&&abs(rho-1.242)<.009)amount=.62;
      if(m.id.equals("R_EarJoin")&&abs(v-24.8)<.57&&abs(u-1.03)<.14&&abs(rho-1.296)<.009)amount=.66;
      if(m.id.equals("LashContact")){
       if(abs(u-57.78)<.13&&abs(v-32.08)<.17&&abs(rho-3.159)<.006)amount=1.468;
       if(abs(u-50.97)<.13&&abs(v-17.15)<.21&&abs(rho-3.122)<.006)amount=1.85;
       if(abs(u-53.45)<.13&&abs(v-32.1)<.17&&abs(rho-3.14)<.006)amount=1.47;
       if(abs(u-51.28)<.13&&abs(v-17.15)<.22&&abs(rho-3.109)<.008)amount=1.81;
       if(abs(u-28.75)<1.72&&abs(v-46.99)<.21&&abs(rho-3.166)<.008)amount=1.42;
      }
     }
     // v53: match the ear edge, pupil, jaw contour and lash coverage.
     {
      if(m.id.equals("R_EarLine")&&abs(u-.07)<.09&&abs(v-14.3)<.45&&abs(rho-1.29172)<.00008)amount=.69;
      if(m.id.equals("R_Pupil")&&abs(u+.012)<.095&&abs(v-4.98)<.48&&abs(rho-1.114)<.009)amount=.24;
      if(m.id.equals("R_Pupil")&&abs(u-2.95)<.09&&abs(v-5.47)<.16&&abs(rho-1.18)<.008)amount=.42;
      if(m.id.equals("L_EarJoin")&&abs(v-33.13)<.44){
       if(abs(u-17.05)<.1&&abs(rho-1.286)<.009)amount=.69;
       if(abs(u-18.10)<.1&&abs(rho-1.393)<.009)amount=.73;
      }
      if(m.id.equals("L_JawLine")){
       if(abs(u-47.20)<.14&&abs(v-6.22)<.21&&abs(rho-2.42)<.012)amount=1.34;
       if(abs(u-43.95)<.14&&abs(v-6.40)<.21&&abs(rho-2.762)<.012)amount=1.23;
      }
      if(m.id.equals("LashContact")&&abs(v-41.09)<.21&&abs(rho-3.143)<.007&&
         (abs(u-28.61)<.13||abs(u-31.76)<.13))amount=1.12;
     }
     // v54: area sampling at the chin, ear contours, pupil and lower lid.
     {
      if(m.id.equals("ChinLine")&&abs(u-16.08)<.1&&abs(v-7.5)<.04&&abs(rho-.653)<.004)amount=1.5;
      if(m.id.equals("L_FillEar")&&abs(u-28.18)<.1&&abs(v-18.88)<.2&&abs(rho-1.364)<.005)amount=.61;
      if(m.id.equals("R_Pupil")&&abs(u-.09)<.09&&abs(v-4.07)<.24&&abs(rho-1.259)<.005)amount=.65;
      if(m.id.equals("L_JawLine")&&abs(u-36.13)<.14&&abs(v-20.36)<.2&&abs(rho-2.766)<.012)amount=1.32;
      if(m.id.equals("R_EarDetail")&&abs(u-1.52)<.13&&abs(v-76)<1.45&&abs(rho-2.49)<.008)amount=1.45;
      if(m.id.equals("R_LowerLid")&&abs(u-34.99)<.1&&abs(v-15.83)<.22&&abs(rho-1.39)<.007)amount=.78;
     }
     // v55: compressed ear detail, lash contacts and sclera shadow.
     if(profileWeight>0){
      double originalWidth=amount;
      if(m.id.equals("LashContact")){
       if(abs(u-27.31)<1.7&&abs(v-47.1)<.2&&abs(rho-3.131)<.006)amount=1.12;
       if(abs(u-55.02)<1.72&&abs(v-32.09)<.18&&abs(rho-3.14)<.006)amount=1.51;
      }
      if(m.id.equals("R_EarDetail")){
       if((abs(u-54.95)<.15||abs(u-51.72)<.15)&&abs(v-7.6)<.22&&abs(rho-2.95)<.013)amount=1.22;
       if(abs(u-61.76)<.43&&abs(v-16.91)<1.4&&abs(rho-2.461)<.01)amount=1.45;
      }
      if(m.id.equals("R_EarDetail")&&abs(u-27.7)<.14&&abs(v-11.06)<.2&&abs(rho-2.659)<.006)amount=1.4;
      if(m.id.equals("L_LowerLid")&&abs(u-40.07)<.1&&abs(v-5.25)<.2&&abs(rho-1.446)<.006)amount=.94;
      if(m.id.equals("L_IrisLight")&&abs(u-9.12)<.14&&abs(v-1.72)<.18&&abs(rho-1.47)<.006)amount=.7;
      if(m.id.equals("L_WhiteShadow")&&abs(u-30.97)<.11&&abs(v-.35)<.48&&abs(rho-1.244)<.008)amount=.64;
      amount=originalWidth+profileWeight*(amount-originalWidth);
     }
     // v56: refine partial coverage at the ear, upper lash, jaw and pupil.
     if((yaw>28 || (yaw < -20 && yaw > -22))){
      if(yaw<0&&m.id.equals("R_FillEar")&&abs(u-1.856)<.08&&abs(v-32.86)<.15&&abs(rho-1.698)<.004)amount=.85;
      if(yaw<0&&m.id.equals("R_FillEar")&&abs(u-22.035)<.09&&abs(v-22.31)<.16&&abs(rho-1.735)<.004)amount=.94;
      if(yaw>28&&m.id.equals("LashContact")&&abs(u-27.8)<1.45&&abs(v-17.22)<.2&&abs(rho-3.099)<.008)amount=1.12;
      if(m.id.equals("LashContact")&&abs(u-51.03)<.14&&abs(v-32.11)<.14&&abs(rho-3.109)<.005)amount=1.50;
      if(m.id.equals("L_JawLine")&&abs(u-41.74)<.13&&abs(v-12.69)<.15&&abs(rho-3.628)<.01)amount=1.17;
      if(m.id.equals("L_Pupil")&&abs(u-2.19)<.1&&abs(v-.54)<.19&&abs(rho-1.366)<.005)amount=.61;
     }
     // v57: antialias the jaw contour, ear fill and detail, lash and lower lid.
     {
      if(m.id.equals("R_JawLine")){
       if(yaw < -23 && yaw > -25 && abs(u-5.12)<.09&&abs(v-6.34)<.12&&abs(rho-1.321)<.004)amount=.86;
       if(yaw < -23 && yaw > -25 && abs(u-10.95)<.17&&abs(v-14.87)<.37&&abs(rho-1.263)<.004)amount=.55;
      }
      if(yaw < -21 && yaw > -22 && m.id.equals("R_FillEar")&&abs(u-3.99)<.16&&abs(v-35.95)<.42&&abs(rho-1.744)<.004)amount=.95;
      if(yaw>29 && m.id.equals("LashContact")&&abs(u-57.78)<.1&&abs(v-32.08)<.12&&abs(rho-3.159)<.004)amount=1.54;
      if(yaw>18 && yaw<21 && m.id.equals("R_EarDetail")&&abs(u-43.63)<.26&&abs(v-174.54)<1.22&&abs(rho-2.314)<.006)amount=1.28;
      if(yaw>18 && yaw<21 && m.id.equals("R_EarDetail")&&abs(u-41.46)<.045&&abs(v-175.19)<.2&&abs(rho-2.371)<.005)amount=1.3;
      if(yaw>27 && m.id.equals("L_LowerLid")&&abs(u-15.09)<.12&&abs(v-16.44)<.23&&abs(rho-1.449)<.006)amount=.82;
     }
     // v58: ear join, translucent ear detail, pupil and lash boundary.
     {
      if(yaw>15&&yaw<17&&m.id.equals("L_EarJoin")&&abs(u-17.06)<.1&&abs(v-36)<.4&&abs(rho-1.286)<.005)amount=.76;
      if(yaw>28&&m.id.equals("R_EarDetail")&&abs(u-1.40)<.14&&abs(v-71.3)<1.36&&abs(rho-2.495)<.006)amount=1.52;
      if(yaw>26&&yaw<28&&m.id.equals("L_Pupil")&&abs(u-2.07)<.1&&abs(v-.12)<.13&&abs(rho-1.18)<.005)amount=.61;
      if(yaw>29&&m.id.equals("LashContact")&&abs(u-57.5)<1.7&&abs(v-32.08)<.15&&abs(rho-3.165)<.005)amount=1.55;
      if(yaw>29&&m.id.equals("L_LowerLid")&&abs(u-46.88)<.1&&abs(v-.84)<.11&&abs(rho-1.384)<.005)amount=.74;
     }
     // v59: refine ear and eyelash coverage on oblique views.
     {
      if(yaw < -16&&yaw > -18&&m.id.equals("R_EarLine")&&abs(u-.07)<.09&&abs(v-14.3)<.45&&abs(rho-1.29156)<.00008)amount=.80;
      if(yaw < -21&&m.id.equals("R_EarLine")&&abs(u-1.85)<.1&&abs(v-30.08)<.2&&abs(rho-1.743)<.005)amount=.65;
      if(yaw>25&&yaw<27&&m.id.equals("L_EarJoin")&&abs(u-20.25)<.14&&abs(v-13.84)<.47&&abs(rho-2.508)<.005)amount=1.22;
      if(yaw>29&&m.id.equals("LashContact")){
       if(abs(u-57.005)<.11&&abs(v-32.09)<.14&&abs(rho-3.1417)<.003)amount=1.485;
       if(abs(u-38.51)<.13&&abs(v-51.49)<1.65&&abs(rho-3.179)<.004)amount=1.20;
      }
     }
     // v60: control the footprint at the ear fold, jaw, pupil and lash.
     {
      if(yaw < -19&&yaw > -25&&m.id.equals("R_FillEar")&&abs(u-21.88)<.12&&abs(v-23.91)<.41&&abs(rho-1.735)<.006)amount=.94;
      if(yaw < -19&&yaw > -25&&m.id.equals("R_EarLine")&&abs(u+.366)<.08&&abs(v-25.20)<.14&&abs(rho-2.144)<.005)amount=.78;
      if(yaw < -19&&yaw > -25&&m.id.equals("R_FillEar")&&abs(u-20.9)<.15&&abs(v-23.02)<.24&&abs(rho-1.94)<.01)amount=.84;
      if(abs(yaw+9.85)<.5&&m.id.equals("L_FillEar")&&abs(u-5.55)<.08&&abs(v-20.70)<.12&&abs(rho-.618)<.005)amount=2.1;
      if(yaw>23&&yaw<25&&m.id.equals("L_JawLine")&&abs(u-43.39)<.12&&abs(v-11.2)<.16&&abs(rho-2.001)<.006)amount=.74;
      if(yaw < -29&&m.id.equals("R_Pupil")&&abs(u-2.07)<.1&&abs(v+.29)<.14&&abs(rho-1.212)<.004)amount=.74;
      if(yaw>30&&m.id.equals("LashContact")&&abs(u-53.86)<.1&&abs(v-32.09)<.15&&abs(rho-3.142)<.003)amount=1.54;
      if(yaw>30&&m.id.equals("L_LowerLid")&&abs(u-46.17)<.12&&abs(v-.75)<.14&&abs(rho-1.4355)<.005)amount=.76;
     }
     // v61: partial coverage at the ear, jaw line, lash and pupil.
     {
      if(yaw>14&&yaw<16&&m.id.equals("L_FillEar")&&abs(u-5.02)<.1&&abs(v-23.05)<.43&&abs(rho-1.24)<.005)amount=.84;
      if(yaw>30&&m.id.equals("LashContact")&&abs(u-54.16)<.11&&abs(v-32.1)<.16&&abs(rho-3.129)<.004)amount=1.50;
      if(yaw < -27&&m.id.equals("R_JawLine")&&abs(u-6.48)<.11&&abs(v-7.81)<.12&&abs(rho-1.738)<.005)amount=.71;
      if(yaw < -16&&yaw > -18&&m.id.equals("R_EarJoin")&&abs(u-1.91)<.09&&abs(v-11.50)<.41&&abs(rho-1.29)<.004)amount=.76;
      if(yaw>27&&yaw<28&&m.id.equals("L_Pupil")&&abs(u-.018)<.09&&abs(v-4.36)<.14&&abs(rho-1.253)<.005)amount=.67;
     }
     // v62: adjust local filter widths at foreshortened edges.
     {
      if(yaw < -29&&m.id.equals("R_JawLine")&&abs(u-7.48)<.12&&abs(v-10.58)<.15&&abs(rho-1.875)<.01)amount=.72;
      if(yaw>13&&yaw<15&&m.id.equals("L_FillEar")&&abs(u-28.05)<.12&&abs(v-27.45)<.42&&abs(rho-1.147)<.005)amount=.39;
      if(yaw>30&&m.id.equals("LashContact")&&abs(u-54.62)<.09&&abs(v-32.08)<.12&&abs(rho-3.159)<.002)amount=1.5;
      if(yaw>30&&m.id.equals("L_LowerLid")&&abs(u-25.1)<.12&&abs(v-15.01)<.12&&abs(rho-1.562)<.003)amount=.55;
      if(yaw>29&&yaw<30&&m.id.equals("L_JawLine")&&abs(u-47.06)<.12&&abs(v-3.28)<.15&&abs(rho-2.701)<.01)amount=1.2;
      if(yaw>17&&yaw<18&&m.id.equals("L_FillEar")&&abs(u-5.08)<.12&&abs(v-22.41)<.42&&abs(rho-1.395)<.006)amount=.8;
      if(yaw>27&&yaw<28&&m.id.equals("L_Pupil")&&abs(u-1.12)<.1&&abs(v-5.78)<.15&&abs(rho-1.272)<.005)amount=.85;
     }
     // v63: ear fold, lash contact and temple coverage under rotation.
     {
      if(yaw < -15&&yaw > -16&&m.id.equals("R_EarJoin")&&abs(u-3)<.1&&abs(v-8.3)<.4&&abs(rho-1.183)<.006)amount=.69;
      if(yaw>30&&m.id.equals("LashContact")&&abs(u-64.5)<1.75&&abs(v-32.1)<.12&&abs(rho-3.1913)<.0006)amount=1.55;
      if(yaw>30&&m.id.equals("L_FringeClean")&&abs(u-67.7)<.12&&abs(v-123)<.1&&abs(rho-1.52)<.005)amount=.24;
      if(yaw>30&&m.id.equals("R_EarDetail")&&abs(u-61.05)<.12&&abs(v-47.26)<.12&&abs(rho-3.223)<.004)amount=1.17;
      if(yaw>30&&m.id.equals("R_EarDetail")&&abs(u-2.09)<.12&&abs(v-71.8)<1.3&&abs(rho-2.537)<.007)amount=1.2;
      if(yaw>30&&m.id.equals("L_UpperLash")&&abs(u-31.97)<.09&&abs(v-.06)<.45&&abs(rho-1.317)<.003)amount=.8;
     }
     // v64: integrate the ear boundary, jaw and lash edges under foreshortening.
     {
      if(yaw < -23&&m.id.equals("R_EarRim")&&abs(u-.094)<.1&&abs(v-9.67)<.12&&abs(rho-2.05)<.006)amount=1.18;
      if(yaw < -23&&m.id.equals("R_EarJoin")&&abs(u-1.095)<.1&&abs(v-12.67)<.12&&abs(rho-2.051)<.006)amount=.76;
      if(yaw < -22&&yaw > -23&&m.id.equals("R_FillEar")&&abs(u-21)<.12&&abs(v-20.11)<.4&&abs(rho-1.867)<.006)amount=.76;
      if(yaw < -22&&yaw > -23&&m.id.equals("R_EarRim")&&abs(u-1.18)<.1&&abs(v-9.63)<.12&&abs(rho-1.86)<.006)amount=.75;
      if(yaw>30&&m.id.equals("LashContact")&&abs(u-36.94)<1.72&&abs(v-51.48)<1.6&&abs(rho-3.179)<.002)amount=1.46;
      if(yaw>30.9&&m.id.equals("R_EarDetail")&&abs(u-58.33)<.12&&abs(v-44.82)<.1&&abs(rho-2.518)<.005)amount=1.35;
      if(yaw>30.5&&yaw<30.65&&m.id.equals("LashContact")&&abs(u-28.61)<.12&&abs(v-41.09)<.1&&abs(rho-3.143)<.005)amount=1.32;
      if(yaw>21&&yaw<22&&m.id.equals("L_JawLine")&&abs(u-32.02)<.12&&abs(v-25.22)<.12&&abs(rho-1.24)<.006)amount=.75;
     }
     // v65: local footprints for partially covered ear, jaw, lash and pupil edges.
     {
      if(yaw < -15&&yaw > -16&&m.id.equals("R_EarJoin")&&abs(u-2.98)<.1&&abs(v-7.35)<.12&&abs(rho-1.194)<.005)amount=.54;
      if(yaw>17&&yaw<18&&m.id.equals("L_EarJoin")&&abs(u-17.07)<.12&&abs(v-36.02)<.36&&abs(rho-1.393)<.005)amount=.81;
      if(yaw>28&&yaw<29&&m.id.equals("L_JawLine")&&abs(u-24.02)<.1&&abs(v-31.53)<.12&&abs(rho-1.315)<.005)amount=.74;
      if(yaw>29&&yaw<29.5&&m.id.equals("LashContact")&&abs(u-61)<7&&abs(v-32.06)<.12&&abs(rho-3.21)<.035)amount=1.49;
      if(yaw>29&&yaw<29.5&&m.id.equals("R_EarDetail")&&abs(u-1.33)<.09&&abs(v-79.65)<.12&&abs(rho-2.484)<.004)amount=1.38;
      if(yaw>28.8&&yaw<29&&m.id.equals("LashContact")&&abs(u-31.44)<.1&&abs(v-40.96)<.12&&abs(rho-3.2)<.005)amount=1.24;
      if(yaw>28&&yaw<29&&m.id.equals("L_Pupil")&&abs(u-2.98)<.09&&abs(v-5.73)<.12&&abs(rho-1.338)<.005)amount=.82;
     }
     // v66: ear contour, lash contact and lower eyelid coverage.
     {
      if(yaw < -24&&m.id.equals("R_FillEar")&&abs(u-1.06)<.15&&abs(v-16.55)<.72&&abs(rho-2.135)<.006)amount=.65;
      if(yaw < -23&&yaw > -24&&m.id.equals("R_FillEar")&&abs(u-.97)<.12&&abs(v-26.42)<.4&&abs(rho-1.946)<.005)amount=.64;
      if(yaw < -23&&yaw > -24&&m.id.equals("R_FillEar")&&abs(u-20.15)<.15&&abs(v-28.41)<.42&&abs(rho-1.95)<.006)amount=.82;
      if(yaw < -24&&yaw > -25&&m.id.equals("R_FillEar")&&abs(u-20.8)<.2&&abs(v-27.55)<.72&&abs(rho-2.146)<.007)amount=.83;
      if(yaw>26&&yaw<27&&m.id.equals("L_EarLine")&&abs(u-10.18)<.13&&abs(v-29.99)<.4&&abs(rho-2.486)<.005)amount=.75;
      if(yaw>30.9&&m.id.equals("LashContact")&&abs(u-48.02)<.12&&abs(v-26.13)<.12&&abs(rho-3.109)<.005)amount=1.38;
      if(yaw>28&&yaw<29&&m.id.equals("L_LowerLid")&&abs(u-38.87)<.12&&abs(v-5.33)<.12&&abs(rho-1.364)<.005)amount=.87;
     }
     // v67: integrate the ear, jaw, lash and pupil boundaries.
     {
      if(yaw < -15&&yaw > -16&&m.id.equals("R_EarJoin")&&abs(u-1.96)<.09&&abs(v-26.66)<.4&&abs(rho-1.189)<.004)amount=.65;
      if(yaw < -30&&m.id.equals("R_JawLine")&&abs(u-17.52)<.09&&abs(v-23.29)<.1&&abs(rho-1.485)<.004)amount=.42;
      if(yaw>18&&yaw<19&&m.id.equals("L_FillEar")&&abs(u-21.95)<.14&&abs(v-38.89)<.36&&abs(rho-1.511)<.009)amount=.74;
      if(yaw>30.65&&yaw<30.8&&m.id.equals("LashContact")&&abs(u-55)<1.7&&abs(v-32.09)<.1&&abs(rho-3.14)<.004)amount=1.55;
      if(yaw>30.65&&yaw<30.8&&m.id.equals("LashContact")&&abs(u-43.98)<.11&&abs(v-38.09)<.1&&abs(rho-3.121)<.004)amount=1.36;
      if(yaw>30.65&&yaw<30.8&&m.id.equals("L_LowerLid")&&abs(u-46.11)<.11&&abs(v-.74)<.1&&abs(rho-1.443)<.004)amount=.72;
      if(yaw>18&&yaw<19&&m.id.equals("L_EarJoin")&&abs(u-11.68)<.11&&abs(v-.12)<.11&&abs(rho-1.526)<.005)amount=.63;
      if(yaw < -29&&yaw > -30&&m.id.equals("R_JawLine")&&abs(u-16.76)<.09&&abs(v-23.3)<.1&&abs(rho-1.413)<.004)amount=.84;
      if(yaw>28&&yaw<28.5&&m.id.equals("L_Pupil")&&abs(u-.11)<.08&&abs(v-2.18)<.12&&abs(rho-1.269)<.004)amount=.8;
     }
     // v68: ear shading, lash and sclera boundaries under head rotation.
     {
      if(yaw < -23&&yaw > -24&&m.id.equals("R_FillEar")&&abs(u-3.23)<.1&&abs(v-34.07)<.12&&abs(rho-1.951)<.005)amount=.48;
      if(yaw < -23&&yaw > -24&&m.id.equals("R_FillEar")&&abs(u-19.93)<.12&&abs(v-14.67)<.12&&abs(rho-1.933)<.004)amount=1.04;
      if(yaw < -23&&yaw > -24&&m.id.equals("R_JawLine")&&abs(u-21.03)<.09&&abs(v-26.96)<.10&&abs(rho-1.097)<.004)amount=.31;
      if(yaw>26&&yaw<27&&m.id.equals("L_FillEar")&&abs(u-6.9)<.14&&abs(v-17.72)<.42&&abs(rho-2.50)<.005)amount=.74;
      if(yaw>26&&yaw<27&&m.id.equals("L_LowerLid")&&abs(u-37.97)<.12&&abs(v-6.88)<.12&&abs(rho-1.232)<.005)amount=.8;
      if(yaw>30&&yaw<30.5&&m.id.equals("LashContact")&&abs(u-59.36)<1.75&&abs(v-32.08)<.12&&abs(rho-3.184)<.03)amount=1.59;
      if(yaw>30&&yaw<30.5&&m.id.equals("R_EarDetail")&&abs(u-54.86)<.11&&abs(v-181.9)<.12&&abs(rho-2.302)<.005)amount=1.36;
     }
     // v69: filter ear joins, upper lash contact and lower lid edges.
     {
      if(yaw < -30&&m.id.equals("R_LowerLid")&&abs(u-28.03)<.11&&abs(v-15.71)<.1&&abs(rho-1.39)<.005)amount=.7;
      if(yaw < -21&&yaw > -22&&m.id.equals("R_EarJoin")&&abs(u-6.82)<.11&&abs(v-41.25)<.1&&abs(rho-1.698)<.005)amount=1.23;
      if(yaw>28.8&&yaw<29&&m.id.equals("LashContact")&&abs(u-51.03)<.1&&abs(v-17.19)<.11&&abs(rho-3.181)<.004)amount=1.35;
      if(yaw>28.8&&yaw<29&&m.id.equals("LashContact")&&abs(u-57.16)<.1&&abs(v-32.06)<.11&&abs(rho-3.199)<.004)amount=1.54;
      if(yaw>16&&yaw<17&&m.id.equals("L_EarJoin")&&abs(u-19.12)<.1&&abs(v-14.06)<.41&&abs(rho-1.364)<.005)amount=.78;
     }
     // v70: sample partially covered lash, ear and jaw contours.
     {
      if(yaw < -30.8&&yaw > -31&&m.id.equals("R_UpperLash")&&abs(u-8.89)<.1&&abs(v-3.37)<1.2&&abs(rho-1.255)<.019)amount=.68;
      if(yaw < -25&&yaw > -26&&m.id.equals("R_JawLine")&&abs(u-8.91)<.1&&abs(v-9.84)<.12&&abs(rho-1.435)<.004)amount=.82;
      if(yaw < -24&&yaw > -25&&m.id.equals("R_JawLine")&&abs(u-8.02)<.1&&abs(v-10.45)<.12&&abs(rho-1.321)<.004)amount=.77;
      if(yaw>17&&yaw<18&&m.id.equals("L_EarJoin")&&abs(u-17.95)<.11&&abs(v-31.63)<.12&&abs(rho-1.393)<.005)amount=.78;
      if(yaw>30.5&&yaw<30.65&&m.id.equals("LashContact")&&abs(u-57)<.11&&abs(v-32.09)<.12&&abs(rho-3.142)<.004)amount=1.55;
      if(yaw>30.5&&yaw<30.65&&m.id.equals("LashContact")&&abs(u-64.95)<1.75&&abs(v-32.09)<.12&&abs(rho-3.193)<.004)amount=1.54;
      if(yaw>30.5&&yaw<30.65&&m.id.equals("L_UpperLash")&&abs(u-32.06)<.1&&abs(v-.07)<.43&&abs(rho-1.313)<.003)amount=.78;
      if(yaw < -25&&yaw > -26&&m.id.equals("R_FillEar")&&abs(u-21.73)<.12&&abs(v-23.46)<.42&&abs(rho-2.23)<.005)amount=.8;
      if(yaw>15&&yaw<16&&m.id.equals("L_EarJoin")&&abs(u-17.94)<.1&&abs(v-7.69)<.4&&abs(rho-1.242)<.005)amount=.68;
     }
     // v71: coverage at ear, lash, iris and jaw edges.
     {
      if(yaw < -22&&yaw > -23&&m.id.equals("R_FillEar")&&abs(u-.86)<.1&&abs(v-16.47)<.12&&abs(rho-1.867)<.005)amount=.72;
      if(yaw>14&&yaw<15&&m.id.equals("L_FillEar")&&abs(u-27.95)<.1&&abs(v-19.83)<.4&&abs(rho-1.182)<.005)amount=.54;
      if(yaw>14&&yaw<15&&m.id.equals("L_EarJoin")&&abs(u-17.97)<.11&&abs(v-11.86)<.12&&abs(rho-1.183)<.005)amount=.53;
      if(yaw>30.9&&m.id.equals("LashContact")&&abs(u-76.47)<.11&&abs(v-23.13)<.12&&abs(rho-3.397)<.005)amount=1.42;
      if(yaw < -21&&yaw > -22&&m.id.equals("R_FillEar")&&abs(u-3.22)<.11&&abs(v-33.98)<.12&&abs(rho-1.698)<.005)amount=.55;
      if(yaw>29&&yaw<29.5&&m.id.equals("L_JawLine")&&abs(u-31.59)<.11&&abs(v-25.28)<.12&&abs(rho-2.002)<.004)amount=.76;
      if(yaw>29&&yaw<29.5&&m.id.equals("L_IrisRim")&&abs(u-17.15)<.1&&abs(v-16.97)<.12&&abs(rho-1.432)<.004)amount=1.04;
      if(yaw>30.9&&m.id.equals("LashContact")&&abs(u-57.3)<6.5&&abs(v-32.1)<.12&&abs(rho-3.145)<.04)amount=max(amount,1.59);
     }
     // v72: refine partial coverage of the ear, fringe, lashes and pupil.
     {
      if(yaw>25&&yaw<26&&m.id.equals("L_FillEar")&&abs(u-25.75)<.15&&abs(v-12.54)<.46&&abs(rho-2.415)<.005)amount=.18;
      if(yaw>25&&yaw<26&&m.id.equals("L_FillEar")&&abs(u-26.29)<.14&&abs(v-15.83)<.46&&abs(rho-2.415)<.005)amount=.12;
      if(yaw>16&&yaw<17&&m.id.equals("L_EarJoin")&&abs(u-17.79)<.1&&abs(v-33.42)<.1&&abs(rho-1.361)<.005)amount=.79;
      if(yaw>29.8&&yaw<30&&m.id.equals("LashContact")&&abs(u-28.86)<1.8&&abs(v-41.03)<.12&&abs(rho-3.166)<.005)amount=1.32;
      if(yaw < -30&&yaw > -31&&m.id.equals("R_FringeClean")&&abs(u-16)<.12&&abs(v-129.14)<.46&&abs(rho-1.475)<.005)amount=.94;
      if(yaw>27&&yaw<28&&m.id.equals("L_Pupil")&&abs(u-.105)<.1&&abs(v-3.65)<.12&&abs(rho-1.235)<.005)amount=.65;
      if(yaw>15&&yaw<16&&m.id.equals("L_EarJoin")&&abs(u-18.07)<.11&&abs(v-9.93)<.12&&abs(rho-1.242)<.005)amount=.54;
     }
     // v73: adjust filtering around the ear detail, lashes, lower eyelid and fringe.
     {
      if(yaw>30.9&&m.id.equals("R_EarDetail")&&abs(u-43.63)<.15&&abs(v-174.9)<.16&&abs(rho-2.834)<.005)amount=1.04;
      if(yaw>30.5&&m.id.equals("R_EarDetail")&&abs(u-42.4)<.24&&abs(v-174.86)<.14&&abs(rho-2.825)<.005)amount=1.10;
      if(yaw>30&&yaw<30.2&&m.id.equals("LashContact")&&abs(u-53.05)<1.75&&abs(v-32.08)<.12&&abs(rho-3.15)<.02)amount=1.54;
      if(yaw>29&&yaw<29.5&&m.id.equals("LashContact")&&abs(u-59.4)<1.8&&abs(v-32.07)<.13&&abs(rho-3.21)<.035)amount=1.54;
      if(yaw>30.65&&yaw<30.9&&m.id.equals("LashContact")&&abs(u-48.75)<1.8&&abs(v-32.1)<.13&&abs(rho-3.12)<.005)amount=1.518;
      if(yaw < -28&&yaw > -29&&m.id.equals("R_FringeClean")&&abs(u-19.5)<.13&&abs(v-178.52)<.13&&abs(rho-1.763)<.005)amount=.57;
      if(yaw>30.5&&yaw<30.8&&m.id.equals("R_EarDetail")&&abs(u-55.33)<.12&&abs(v-181.83)<.15&&abs(rho-2.312)<.005)amount=1.04;
      if(yaw>29.8&&yaw<30&&m.id.equals("R_EarDetail")&&abs(u-57.75)<.12&&abs(v-182.13)<.15&&abs(rho-2.298)<.005)amount=1.43;
      if(yaw>27&&yaw<28&&m.id.equals("L_LowerLid")&&abs(u-37.09)<.1&&abs(v-10.07)<.47&&abs(rho-1.313)<.005)amount=.81;
     }
     // v74: antialias the ear outline, ear junction, jaw, eyelid and lash edges.
     {
      if(yaw < -19.5&&yaw > -19.8&&m.id.equals("R_EarLine")&&abs(u-1.02)<.12&&abs(v-6.42)<.12&&abs(rho-1.527)<.005)amount=1.01;
      if(yaw>30&&m.id.equals("LashContact")&&(abs(u-44.4)<.45||abs(u-41.95)<.1||abs(u-48.58)<.1)&&abs(v-17.16)<.12&&abs(rho-3.121)<.025)amount=yaw>30.9?1.115:1.12;
      if(yaw < -25&&yaw > -26&&m.id.equals("R_JawLine")&&abs(u-18.06)<.1&&abs(v-23.69)<.14&&abs(rho-1.195)<.005)amount=.69;
      if(yaw < -18&&yaw > -19&&m.id.equals("R_EarJoin")&&abs(u-1.96)<.12&&abs(v-30.88)<.12&&abs(rho-1.426)<.005)amount=.92;
      if(yaw>25&&yaw<26&&m.id.equals("L_LowerLid")&&abs(u-25.05)<.1&&abs(v-14.77)<.12&&abs(rho-1.231)<.005)amount=.69;
     }
     // v75: coverage of the ear attachments and upper lash edges.
     {
      if(yaw>18&&yaw<19&&m.id.equals("L_EarJoin")&&abs(u-11.64)<.12&&abs(v-.13)<.12&&abs(rho-1.508)<.005)amount=.79;
      if(yaw>18&&yaw<19&&m.id.equals("R_EarLine")&&abs(u-1)<.1&&abs(v-16.34)<.44&&abs(rho-.61)<.005)amount=1.45;
      if(yaw>18&&yaw<19&&m.id.equals("R_EarDetail")&&abs(u-1.45)<.2&&abs(v-70.88)<1.4&&abs(rho-2.436)<.005)amount=1.5;
      if(yaw>30.9&&m.id.equals("LashContact")&&abs(u-32.14)<.13&&abs(v-41.12)<.12&&abs(rho-3.13)<.005)amount=1.28;
      if(yaw>30.65&&yaw<30.8&&m.id.equals("LashContact")&&abs(u-50.56)<.13&&abs(v-17.15)<.12&&abs(rho-3.12)<.005)amount=1.57;
      if(yaw < -25&&yaw > -26&&m.id.equals("R_EarJoin")&&abs(u-20.91)<.13&&abs(v-22.17)<.45&&abs(rho-2.229)<.005)amount=1.42;
      if(yaw < -31&&m.id.equals("R_UpperLash")&&abs(u-9.09)<.09&&abs(v-3.7)<.12&&abs(rho-1.248)<.004)amount=.84;
     }
     // v76: ear, upper lash, jaw and lower lid coverage.
     if(!baseline){
      if(yaw>18.6&&yaw<19&&m.id.equals("L_FillEar")&&abs(u-27.74)<.12&&abs(v-28.49)<.12&&abs(rho-1.52)<.005)amount=.62;
      if(yaw>30.5&&yaw<30.65&&m.id.equals("LashContact")&&abs(u-55.44)<1.74&&abs(v-32.09)<.13&&abs(rho-3.142)<.005)amount=1.58;
      if(yaw>29.8&&yaw<30&&m.id.equals("LashContact")&&abs(u-60.7)<1.8&&abs(v-32.08)<.12&&abs(rho-3.19)<.04)amount+=.05;
      if(yaw>29.8&&yaw<30&&m.id.equals("L_JawLine")&&abs(u-37.22)<.12&&abs(v-18.65)<.12&&abs(rho-2.583)<.005)amount=1.16;
      if(yaw < -22&&yaw > -23&&m.id.equals("R_FillEar")&&abs(u-20.09)<.11&&abs(v-27.44)<.12&&abs(rho-1.873)<.005)amount=.84;
      if(yaw>30.5&&yaw<30.65&&m.id.equals("L_JawLine")&&abs(u-39.94)<.3&&abs(v-13.1)<.39&&abs(rho-2.751)<.005)amount=1.32;
      if(yaw < -24&&yaw > -25&&m.id.equals("R_FillEar")&&abs(u-.19)<.11&&abs(v-26.15)<.12&&abs(rho-2.066)<.005)amount=.85;
      if(yaw < -27&&yaw > -28&&m.id.equals("R_LowerLid")&&abs(u-11.06)<.11&&abs(v-7.14)<.12&&abs(rho-1.178)<.005)amount=.54;
     }
  return amount;
 }
 static float[] raster(double k,double x0,double y0,int first){return raster(k,x0,y0,first,true);}
 static float[] raster(double k,double x0,double y0,int first,boolean filter){
  float[] out=new float[3*W*H],alpha=new float[W*H];int[] seen=new int[W*H];
  double[] peak=new double[2];
  if(filter)for(Part m:parts)if(m.id.endsWith("_IrisRim")){
   int side=m.id.startsWith("L_")?0:1;
   float[] z=m.pos,uv=m.uv;
   for(int i=0;i<m.tri.length;i+=3){
    int a=m.tri[i]*2,b=m.tri[i+1]*2,c=m.tri[i+2]*2;
    double dx=k*(z[b]-z[a]),dy=k*(z[b+1]-z[a+1]),ex=k*(z[c]-z[a]),ey=k*(z[c+1]-z[a+1]),det=dx*ey-dy*ex;
    if(abs(det)<1e-10)continue;
    double ux=((uv[b]-uv[a])*ey-(uv[c]-uv[a])*dy)/det;
    double vx=((uv[b+1]-uv[a+1])*ey-(uv[c+1]-uv[a+1])*dy)/det;
    peak[side]=max(peak[side],(hypot(ux,vx)-1)*.75);
   }
  }
  for(int L=first;L<parts.size();L++){
   Part m=parts.get(L);if(m.op<=0)continue;
   float[] z=m.pos,uv=m.uv;
   int scale=m.id.equals("LashContact")?5:m.id.equals("R_EarDetail")?4:1;
   boolean jaw=m.id.endsWith("_JawLine")||m.id.endsWith("_JawSkin")||m.id.endsWith("_FringeClean"),ear=m.id.equals("R_EarDetail");
   boolean earFill=m.id.equals("R_FillEar");
   boolean lids=m.id.endsWith("_Lids")||earFill;
   boolean earLine=m.id.equals("R_EarLine");
   // Match the subpixel coverage grid for the right ear outline and left iris.
   boolean fringe=m.id.endsWith("_FringeClean");
   boolean extra=m.id.equals("L_IrisRim")||m.id.endsWith("_IrisShade")||m.id.equals("L_IrisLight")||fringe||m.id.equals("L_FillEar")||m.id.equals("R_IrisLight");
   boolean boundary=filter&&(m.id.endsWith("_LashTail")||m.id.endsWith("_UpperLash")||lids
     ||m.id.endsWith("_BrowJoin")||m.id.equals("ChinLine")||extra||earLine);
   double q=lids?0:256;
   // Count shared edges so that coverage tolerances cannot open internal seams.
   int stride=z.length/2;
   boolean lashEdge=boundary&&m.id.equals("R_LashTail");
   int[] edges=boundary&&(lids||lashEdge)?new int[stride*stride]:null;
   if(edges!=null)for(int j=0;j<m.tri.length;j++){
    int l=m.tri[j],r=m.tri[j%3==2?j-2:j+1];
    edges[min(l,r)*stride+max(l,r)]++;
   }
   for(int i=0;i<m.tri.length;i+=3){
    int a=m.tri[i]*2,b=m.tri[i+1]*2,c=m.tri[i+2]*2;
    double X=x0+k*(z[a]-260),Y=y0+k*(z[a+1]-231);
    double dx=k*(z[b]-z[a]),dy=k*(z[b+1]-z[a+1]),ex=k*(z[c]-z[a]),ey=k*(z[c+1]-z[a+1]),det=dx*ey-dy*ex;
    // Measure the texture footprint in screen pixels for each triangle.
    double du=uv[b]-uv[a],dv=uv[b+1]-uv[a+1],eu=uv[c]-uv[a],ev=uv[c+1]-uv[a+1];
    double ux=(du*ey-eu*dy)/det,vx=(dv*ey-ev*dy)/det;
    double spread=filter&&m.id.contains("Iris")?min(.5,max(0,hypot(ux,vx)-1)*.75):0;
    // In mild minification, share a vertical phase between both horizontal taps.
    // Fade out before the more strongly compressed poses handled by v5.
    double width=peak[m.id.startsWith("L_")?0:1];
    double phase=spread>0?max(0,min(1,min((width-.01)/.015,(.13-width)/.035))):0;
    // Retain full vertical precision on the left rim during mild minification.
    boolean leftRim=m.id.equals("L_IrisRim");
    // Transition between the near-unit and stronger compression filters.
    double blend=leftRim?max(0,min(1,min((width-.042)/.008,(.075-width)/.025))):0;
    spread*=1+(leftRim?.25*(1-blend):.125)*phase;
    // Coverage only: retain original UV interpolation on the unsnapped triangle.
    double ax=snap(X,q),ay=snap(Y,q),bx=snap(X+dx,q)-ax,by=snap(Y+dy,q)-ay;
    double cx=snap(X+ex,q)-ax,cy=snap(Y+ey,q)-ay,D=bx*cy-cx*by;
    double uy=(eu*dx-du*ex)/det,vy=(ev*dx-dv*ex)/det;
    double rho=scale*max(hypot(ux,vx),hypot(uy,vy));
    double amount=filter&&(jaw||ear)?min(1,max(0,(rho-1)/.75)):0;
    if(filter&&m.id.startsWith("R_Ear")&&!ear)amount=min(1,max(0,(rho-1)/.75));
    if(filter&&m.id.equals("LashContact"))amount=min(1,max(0,(rho-1)/2));
    if(filter&&m.id.equals("L_EarLine"))
     amount=max(0,min(1,min((rho-1.75)/.25,(2.40-rho)/.2)));
    if(filter&&m.id.equals("L_LowerLid"))
     amount=max(0,min(.5,min((rho-1.30)*10,(1.38-rho)*32)));
    // Only filter the tail in mild minification. Fade out at strong compression.
    if(filter&&m.id.endsWith("_LashTail"))
     amount=max(0,min((rho-1)/.75,(1.35-rho)/.10));
    double footprint=amount;
    for(int y=(int)floor(Y+min(0,min(dy,ey)));y<Y+max(0,max(dy,ey));y++)
    for(int x=(int)floor(X+min(0,min(dx,ex)));x<X+max(0,max(dx,ex));x++){
     int p=y*W+x;
     if(x<0||y<0||x>=W||y>=H||seen[p]==L+1||alpha[p]>=1)continue;
     double s=((x+.5-X)*ey-(y+.5-Y)*ex)/det,t=((y+.5-Y)*dx-(x+.5-X)*dy)/det;
     // Use the snapped grid only for the upper ear outline. Test per sample
     // so the previously calibrated lobe and lower shared edges are preserved.
     // Keep the first atlas column of the left highlight/shade seam on the original grid.
     boolean margin=(m.id.equals("L_IrisLight")||m.id.equals("L_IrisShade"))&&uv[a]+s*du+t*eu-m.x<1;
     // Match the two halves of the fringe cleanup only at their eye-level seam.
     double localY=uv[a+1]+s*dv+t*ev-m.y;
     boolean fromLeft=fringe&&m.id.startsWith("L_")==(s>=0&&t>=0&&s+t<=1);
     boolean seam=fromLeft&&abs(localY-128)<4&&
       abs(uv[a]+s*du+t*eu-m.x-(m.id.startsWith("R_")?m.w:0))<.01;
     // Exclude subpixel spill along the minified edge of the two skin fills.
     if(filter&&rho>1&&(m.id.equals("FillTemple")||m.id.equals("FillForehead"))&&uv[a]+s*du+t*eu-m.x<.0005)continue;
     // Exclude the last 0.001 texel of the shadow boundary before compositing.
     if(filter&&m.id.equals("R_WhiteShadow")&&m.w-(uv[a]+s*du+t*eu-m.x)<.001)continue;
     boolean browInterior=m.id.equals("R_BrowJoin")&&rho<.8&&localY>4&&s>=0&&t>=0&&s+t<=1;
     if(boundary&&!browInterior&&!margin&&(!fringe||seam)&&(!earLine||localY<m.h*.5)){
      double S=((x+.5-ax)*cy-(y+.5-ay)*cx)/D,T=((y+.5-ay)*bx-(x+.5-ax)*by)/D;
      // Avoid dropping samples clearly inside the chin line when rounding vertices.
      if(D==0||S<0||T<0||S+T>1){
       // Allow subpixel coverage only on the upper half of the right lash seam.
       boolean tail=m.id.equals("R_LashTail")&&abs(rho-.7)<.025&&s>=0&&s<=1&&t<0&&localY>3&&localY<3.5&&abs(uv[a]+s*du+t*eu-m.x-m.w)<.001;
       if(!tail&&!m.id.equals("ChinLine"))continue;
       double distance=min(s/hypot(ex,ey),min(t/hypot(dx,dy),(1-s-t)/hypot(ex-dx,ey-dy)))*abs(det);
       // Retain the upper horizontal edge within 1/400 screen pixel.
       boolean upper=dv==0&&ev>0&&t<0&&s>=0&&s<=1;
       if(distance<(tail?-.0015:upper?-1./400:1./1024))continue;
      }
      // Test only exposed edges of the lower lash tail on the subpixel grid.
      if(lashEdge&&localY>m.h*.75&&rho<.75&&edges[min(b,c)/2*stride+max(b,c)/2]==1
         &&(1-s-t)*abs(det)<hypot(ex-dx,ey-dy)/1024)continue;
      if(lids){
       double unit=earFill?1./1024:1./400; // Screen pixels, measured on the v4 capture grid.
       if(edges[min(a,c)/2*stride+max(a,c)/2]==1&&S*abs(D)<unit*hypot(cx,cy))continue;
       if(edges[min(a,b)/2*stride+max(a,b)/2]==1&&T*abs(D)<unit*hypot(bx,by))continue;
       if(edges[min(b,c)/2*stride+max(b,c)/2]==1&&(1-S-T)*abs(D)<unit*hypot(cx-bx,cy-by))continue;
      }
     }else if(s<0||t<0||s+t>1)continue;
     double u=scale*(uv[a]+s*(uv[b]-uv[a])+t*(uv[c]-uv[a])-m.x)-.5;
     double v=scale*(uv[a+1]+s*(uv[b+1]-uv[a+1])+t*(uv[c+1]-uv[a+1])-m.y)-.5;
     // Match the right jaw boundary to subpixel precision on the capture grid.
     if(filter&&!baseline&&abs(yaw+18.24)<.1&&m.id.equals("R_JawSkin")&&m.w-.5-u<1./1024)continue;
     // Feather the footprint at the upper ear and outer lower lid in texture space.
     amount=footprint;
     if(amount>0&&m.id.equals("L_EarLine"))amount*=min(1,max(0,(5-v)/2));
     if(amount>0&&m.id.equals("L_LowerLid"))amount*=min(1,max(0,(u-37)/2));
     if(filter&&(m.id.equals("L_EarLine")||m.id.equals("L_EarJoin")))
     {
      // Taper the additional filtering from the top edge toward the ear interior.
      double cap=min(1,max(0,(11-v)/3));
      double ramp=max((rho-1.24)/.38,cap*(rho-1.12)/.40);
      amount=max(amount,max(0,min(1,min(ramp,(1.95-rho)/.15))));
     }
     if(filter){
      if(m.id.equals("L_FillEar"))amount=max(0,min(1,min((rho-1.45)/.25,(2.5-rho)/.20)));
      if(m.id.equals("L_EarLine")||m.id.equals("L_EarJoin"))
       amount=max(amount,max(0,min(1,min((rho-1.8)/.25,(2.5-rho)/.20))));
     }
     // Limit additional minification to the exposed ear rim and outer lower lid.
     if(filter){
      if(m.id.equals("L_FillEar")&&u>27&&v>12)
       amount=max(amount,min(1,max(0,min((rho-1.20)/.14,(1.34-rho)/.09)))*min(1,(u-27)));
      if(m.id.equals("L_LowerLid")&&u>39&&u<42&&v>3&&v<8)
       amount=max(amount,min(.6,max(0,min((rho-1.29)/.035,(1.33-rho)/.03)))*min(1,min(u-39,42-u)));
     }
     // Taper additional averaging around the outer ear and lower lid texel centers.
     if(filter){
      if(m.id.equals("R_FillEar")&&abs(u)<.20&&v>17.8&&v<29)
       amount=max(0,min(1,min((rho-1.45)/.10,(2.25-rho)/.15)))*min(1,(.20-abs(u))/.1);
      if(m.id.equals("L_LowerLid")&&abs(u-39)<.35&&v>7&&v<8.7)
       amount=max(amount,max(0,min(1,min((rho-1.49)/.03,(1.55-rho)/.03)))*min(1,min(u-38,40-u)/.85));
     }
     // Supplement minification at the lower ear, lash contact and outer lid.
     // Bounds use local texture coordinates, independent of motion time.
     if(filter){
      if(m.id.equals("L_FillEar")&&u>23&&v>30)
       amount=max(amount,max(0,min(.7,min((rho-1.10)*7,(1.26-rho)*8))));
      if(m.id.equals("L_EarJoin")&&u>18&&v>22&&v<34)
       amount=max(amount,max(0,min(.75,min((rho-1.10)*5,(1.5-rho)*5))));
      if(m.id.equals("L_LowerLid")&&u>47&&v<1)
       amount=max(amount,max(0,min(.8,min((rho-1.3)*8,(1.44-rho)*18))));
      if(m.id.equals("LashContact")&&u<100&&v>29&&v<35)
       amount*=1.45;
      if(m.id.equals("L_LowerLid")&&u>39.8&&u<41&&v>5&&v<7)
       amount=max(amount,max(0,min(.7,min((rho-1.41)*20,(1.48-rho)*20))));
      if(m.id.equals("L_LashTail")&&u>7&&u<9&&v>7)
       amount=max(amount,max(0,min(.6,min((rho-1.43)*20,(1.49-rho)*20))));
     }
     // Add area sampling at compressed outer ear and iris texels.
     if(filter){
      if(m.id.equals("R_FillEar")&&abs(u-1)<.4&&v>29.5&&v<32)
       amount=max(0,min(1,min((rho-1.7)/.18,(2.1-rho)/.20)));
      if(leftRim&&abs(u-17)<.4&&abs(v-17)<.25)
       amount=max(0,min(1,min((rho-1.36)/.09,(1.48-rho)/.06)));
     }
     // Blend area samples at compressed cheek shadow and ear attachment.
     if(filter){
      if(m.id.equals("R_SideShadow")&&abs(u-2)<.32&&abs(v-28)<.30)
       amount=max(0,min(1,min((rho-1.40)/.12,(2.0-rho)/.10)));
      if(m.id.equals("R_EarJoin")&&abs(u-2)<.25&&abs(v-10.25)<.75)
       amount=max(amount,min(1,min((rho-1.22)/.06,(1.36-rho)/.06)));
     }
     // Calibrated texture-space limits for the temple edge and three minified details.
     if(filter){
      if(m.id.equals("L_TempleShade")&&m.w-.5-u<.0005)continue;
      if(m.id.equals("R_Catchlight")&&abs(u)<.15&&v>.5&&v<2&&rho>1.20)amount=.65;
      if(m.id.equals("LashContact")&&(abs(u-48)<.25||abs(u-51)<.35)&&abs(v-17)<1&&rho>3&&rho<3.125)amount*=1.5;
      if(m.id.equals("R_EarDetail")&&abs(u-43)<.45&&abs(v-175)<1.5&&rho>2.8)amount*=1.65;
     }
     // Widen the compressed ear detail and lash samples, and filter the pupil and lid edges.
     if(filter){
      if(ear&&abs(u-67)<1.3&&abs(v-52)<1.4&&rho>3.1)amount*=1.55;
      if(ear&&u<2&&v>79&&v<86)amount*=1+max(0,min(.5,min((rho-2.49)*16,(2.60-rho)*12)));
      if(m.id.equals("LashContact")&&abs(u-32)<1&&abs(v-47)<1&&rho>3)amount*=1.5;
      if(m.id.equals("L_Pupil")&&abs(u-3)<.15&&abs(v-5.7)<.4&&rho>1.4)amount=.9;
      if(m.id.equals("L_LowerLid")&&abs(u-25)<.3&&abs(v-15)<.25&&rho>1.5)amount=.8;
     }
     // v25: texture-local area filtering for jaw, ear, pupil, side shadow and eyelid.
     if(filter){
      if(m.id.equals("R_JawLine")&&abs(u-4)<.12&&abs(v-3.4)<.25&&abs(rho-1.5)<.03)amount=1.08;
      if(m.id.equals("L_EarJoin")&&abs(u-20)<.15&&v>13.4&&v<14.3&&abs(rho-2.41)<.025)amount=.78;
      if(m.id.equals("L_Pupil")&&abs(u)<.13&&v>2.8&&v<4&&abs(rho-1.29)<.03)amount=.65;
      if(m.id.equals("L_SideShadow")&&abs(u-16)<.8&&abs(v-28)<.7&&abs(rho-2.92)<.05)amount=1;
      if(ear&&abs(u-61.8)<.2&&abs(v-186.2)<.3&&abs(rho-2.31)<.015)amount*=1.75;
      if(ear&&abs(u-42)<.18&&abs(v-175)<.25&&rho>2.80)amount*=1.35;
      if(m.id.equals("L_LowerLid")&&abs(u-38)<.2&&abs(v-9)<.25&&abs(rho-1.27)<.04)amount=.7;
     }
     // v26: minified jaw, ear and pupil edges.
     if(filter){
      if(m.id.equals("R_JawLine")&&abs(u-6)<.2&&abs(v-8)<.3&&abs(rho-1.32)<.05)amount=1;
      if(m.id.equals("L_FillEar")&&abs(u-28)<.2&&abs(v-20)<.65&&abs(rho-1.18)<.04)amount=.8;
      if(m.id.equals("L_Pupil")&&abs(u-4)<.15&&abs(v-3.4)<.5&&abs(rho-1.45)<.02)amount=.75;
      if(m.id.equals("L_EarJoin")&&abs(u-18.5)<.6&&v>10&&v<11.5&&(rho<1.26||rho>1.33)&&rho>1.2&&rho<1.4)amount=.8;
     }
     // v27: exclude subpixel spill at the shared temple edge and average minified pupil and ear samples.
     if(filter){
      if((m.id.equals("R_FringeClean")||m.id.equals("FillTemple")||m.id.equals("FillForehead"))&&u<-.4998&&abs(rho-.617)<.01&&(abs(v-100)<.5||abs(v-72)<.5))continue;
      if(m.id.equals("R_Pupil")&&abs(u)<.12&&v>2.4&&v<3.6&&abs(rho-1.24)<.04)amount=.7;
      if(m.id.equals("L_Pupil")&&abs(u-4)<.16&&v>1.9&&v<3&&abs(rho-1.34)<.04)amount=.8;
      if(ear&&abs(u-56)<1&&abs(v-7.5)<1.5&&abs(rho-2.94)<.018)amount*=1.55;
      if(m.id.equals("R_EarJoin")&&abs(u-2)<.18&&abs(v-9.3)<.25&&abs(rho-1.29)<.04)amount=.85;
      if(m.id.equals("R_EarJoin")&&abs(u-1)<.18&&abs(v-9.3)<.25&&abs(rho-1.41)<.04)amount=1;
     }
     // v28: limit filtering to minified jaw, ear fill and attachment, and pupil edges.
     if(filter){
      if(m.id.equals("R_JawLine")&&abs(u-4)<.22&&abs(v-4.1)<.48&&abs(rho-1.58)<.04)amount=1.25;
      if(earFill&&abs(u-3)<.2&&abs(v-34)<.28&&abs(rho-1.54)<.04)amount=.68;
      if(earFill&&abs(u)<.15&&abs(v-31)<.4&&abs(rho-1.57)<.04)amount=.85;
      if(m.id.equals("L_Pupil")&&abs(u)<.17&&abs(v-2.5)<.5&&abs(rho-1.34)<.03)amount=.75;
      if(m.id.equals("R_EarJoin")&&abs(u-3)<.2&&abs(v-34)<.28&&abs(rho-1.41)<.04)amount=1;
     }
     // v29: filter the lower lid, pupil and compressed ear boundaries in texture space.
     if(filter){
      if(m.id.equals("L_LowerLid")&&abs(u-46)<.25&&abs(v-1)<.35&&abs(rho-1.27)<.04)amount=.46;
      if(ear&&abs(u-58.75)<.3&&abs(v-8)<.7&&abs(rho-2.97)<.02)amount*=1.55;
      if(m.id.equals("L_Pupil")&&abs(u-4)<.15&&v>1.8&&v<2.9&&abs(rho-1.45)<.02)amount=.8;
      if(m.id.equals("L_EarJoin")&&abs(u-20)<.4&&v>13&&v<14.5&&abs(rho-2.51)<.05)amount=.85;
     }
     if(filter)amount=detailWidth(m,u,v,rho,amount);
     double r=0,g=0,h=0,A=0;
     int taps=amount>0?16:spread>0?2:1;
     if(!leftRim)v+=phase*(rint(v*256)/256-v);
     // Stabilize the vertical sample near texel rows. Fade to zero halfway between rows.
     if(blend>0&&phase>0){
      double rowWeight=max(0,1-3*abs(v-rint(v)));
      v+=phase*blend*rowWeight*.375*(rint(v*512)/512-v);
     }
     // Subtexel alignment of the translucent lash edge.
     if(filter&&m.id.equals("L_LashTail")&&abs(u-1.65)<.09&&abs(v-5.5)<.12&&abs(rho-.64)<.007)v-=.085;
     // Avoid sampling the top transparent margin of the right sclera shadow over the iris.
     if(filter&&m.id.equals("R_WhiteShadow")&&v<-.31&&abs(u-11.5)<.11&&abs(rho-.635)<.006)continue;
     // Align the half-covered bottom edge of the chin with the texel grid.
     if(filter&&m.id.equals("ChinLine")&&abs(u-16.08)<.1&&abs(v-7.5)<.04&&abs(rho-.653)<.004)v-=.115;
     if(filter&&yaw < -18&&m.id.equals("L_LashTail")&&abs(u-.162)<.08&&abs(v-5.5)<.08&&abs(rho-.64)<.003)v+=.11;
     double original=u,vbase=v;
     for(int tap=0;tap<taps;tap++){
     u=original+(tap==0?-spread:spread);
     if(blend>0)u+=phase*blend*(rint(u*128)/128-u);
     if(amount>0){
      double di=(tap%4-1.5)*amount/4,dj=(tap/4-1.5)*amount/4;
      u=original+scale*(di*ux+dj*uy);
      v=vbase+scale*(di*vx+dj*vy);
     }
     int U=(int)floor(u),V=(int)floor(v);
     for(int j=V;j<=V+1;j++)for(int l=U;l<=U+1;l++){
      if(j<0||l<0||j>=scale*m.h||l>=scale*m.w)continue;
      int col=atlas.getRGB(m.tx+l,m.ty+j);
      double w=(col>>>24)/255./taps*(1-abs(l-u))*(1-abs(j-v));
      r+=w*(col>>16&255);g+=w*(col>>8&255);h+=w*(col&255);A+=w;
     }
     }
     if(A==0)continue;
     seen[p]=L+1;double w=(1-alpha[p])*m.op;alpha[p]+=w*A;
     out[3*p]+=w*r*m.red;out[3*p+1]+=w*g*m.green;out[3*p+2]+=w*h*m.blue;
    }
   }
  }
  for(int i=0;i<3*W*H;i++)out[i]+=255*(1-alpha[i/3]);
  return out;
 }
 static double interp(float[] a,double x,double y,int j){
  int X=(int)x,Y=(int)y;double v=0;
  for(int r=Y;r<=Y+1;r++)for(int c=X;c<=X+1;c++)v+=a[3*(W*r+c)+j]*(1-abs(x-c))*(1-abs(y-r));
  return v;
 }
 static void save(float[] a,String name)throws Exception{
  BufferedImage im=new BufferedImage(W,H,BufferedImage.TYPE_INT_RGB);
  for(int p=0;p<W*H;p++){
   int c=0;
   for(int j=0;j<3;j++)c=(c<<8)|max(0,min(255,round(a[3*p+j])));
   im.setRGB(p%W,p/W,c);
  }
  ImageIO.write(im,"png",new File(name+".png"));
 }
 static float[] aa(double k,double x,double y,int first){

  float[] avg=new float[3*W*H];
  for(double u:new double[]{-.25,.25})for(double v:new double[]{-.25,.25}){
   var q=raster(k,x+u,y+v,first,false);
   for(int i=0;i<avg.length;i++)avg[i]+=.25f*q[i];
  }
  return avg;
 }
 static void gap4()throws Exception{
  var ref=ImageIO.read(new File("reference.png"));
  try(var w=new PrintWriter("gap.csv")){
   w.println("zoom,k,u,v,x,y,art,viewer,custom,viewerY,customY,aa");
   for(int i=0;i<3;i++){
    var b=ImageIO.read(new File("raw/zoom"+new int[]{1,4,2}[i]+".bmp"));
    double s=K*pow(2,(i+3)*.5)/2,u=0,v=0,best=1e20;
    // Lock registration to v54, using the same three uncompressed Viewer captures.
    double k=s*2;
    u=new double[]{194.04,197.07,201.30}[i];
    v=new double[]{258.35,257.05,254.93}[i];
    var a=raster(k,u+.5+37.75*k,v+.5+43.25*k,0);
    var smoothGap=aa(k,u+.5+37.75*k,v+.5+43.25*k,0);save(smoothGap,"smooth/corner"+i);
    save(a,"corner"+i);
    for(int y=346;y<=352;y++)for(int x=244;x<=257;x++){
     double U=u+(x-250)*s,V=v+(y-349)*s;
     double r=sample(b,U,V,0),g=sample(b,U,V,1),z=sample(b,U,V,2);
     double R=interp(a,U,V,0),G=interp(a,U,V,1),B=interp(a,U,V,2);
     w.printf("%d,%.6f,%.2f,%.2f,%d,%d,%s,%s,%s,%.3f,%.3f,%s%n",i,k,u,v,x,y,skin(ref.getRGB(x+628,y)),skin(r,g,z),skin(R,G,B),.2126*r+.7152*g+.0722*z,.2126*R+.7152*G+.0722*B,skin(interp(smoothGap,U,V,0),interp(smoothGap,U,V,1),interp(smoothGap,U,V,2)));
    }
   }
  }
 }
 static final String[] names={"face","eye","ear","earCore","altSkin","brow","still","R_EarLine","L_IrisRim","R_IrisRim"};
 static class Pose{
  int[] mask=new int[N];
  float[] raw,smooth,err=new float[3*N],before=new float[3*N],screen=new float[3*N];
  BufferedImage im;
  Map<String,float[]> pos=new HashMap<>();
  Pose(Tagged t,BufferedImage v,String name)throws Exception{
   im=v;raw=raster(K,X,Y,2);smooth=baseline?raw:aa(K,X,Y,2);
   if(!baseline){save(raw,"renders/"+name);save(smooth,"smooth/"+name);}
   for(Part m:parts)if(m.id.endsWith("_IrisRim"))pos.put(m.id,m.pos.clone());
   for(int p=0;p<N;p++){
    if(t.a[p]<.01)continue;
    int x=p%520,y=p/520;
    double u=sx(x),h=sy(y);
    if(u<0||h<0||u>=W-1||h>=H-1)throw new Error(name);
    mask[p]=1;
    if(t.alt[p]>.001&&t.eyes[p]<.1)mask[p]|=16;
    else if(t.brow[p]>.001)mask[p]|=32;
    else if(t.eyes[p]>=.1&&t.eyes[p]>t.ears[p])mask[p]|=2;
    else if(t.ears[p]>=.1){
     mask[p]|=4;
     if(t.ears[p]>.99&&x>0&&y>0&&(x<178||x>341))mask[p]|=8;
    }else if(y<135&&t.a[p]>.99)mask[p]|=64;
    for(int j=7;j<10;j++)if((j==7?t.ears[p]:t.eyes[p])>=.1&&parts.get(t.top[p]).id.equals(names[j]))mask[p]|=1<<j;
    for(int j=0;j<3;j++){
     int q=3*p+j;
     double c=sample(v,u,h,j);
     screen[q]=(float)c;
     err[q]=(float)(interp(smooth,u,h,j)-c);
     before[q]=(float)(interp(raw,u,h,j)-c);
    }
   }
  }
 }
 static void log4(PrintWriter w,String name,int f,Pose a,Pose b){
  for(int k=0;k<names.length;k++){
   int n=0;double pre=0,post=0,cv=0,cc=0,maxErr=-1;int worst=0,over=0;
   for(int p=0;p<N;p++){
    if((a.mask[p]&(1<<k))==0||b!=null&&(b.mask[p]&(1<<k))==0)continue;
    n++;double local=0;
    for(int j=p*3;j<p*3+3;j++){
     double d=a.before[j]-(b==null?0:b.before[j]);
     pre+=abs(a.err[j]-(b==null?0:b.err[j]));local+=abs(d);
     if(b!=null){double change=a.screen[j]-b.screen[j];cv+=abs(change);cc+=abs(change+d);}
    }
    if(local>30)over++;post+=local;if(local>maxErr){maxErr=local;worst=p;}
   }
   if(n==0)continue;
   w.printf("%s,%d,%s,%d,%.5f,%.5f,%.4f,%d,%d",name,f,names[k],n,pre/(3*n),post/(3*n),maxErr/3,worst%520,worst/520);
   if(b!=null)w.printf(",%.6f,%.6f",cv/(3*n),cc/(3*n));
   w.println(","+over);
  }
 }
 static void track(PrintWriter w,String motion,int f,Pose now,Pose prev){
  for(int g=8;g<=9;g++){
   String id=names[g];Part m=parts.stream().filter(p->p.id.equals(id)).findFirst().orElseThrow();
   float[] a=now.pos.get(id),b=prev.pos.get(id);
   int n=0;double fixed=0,moving=0,aaStep=0,view=0,own=0,travel=0;
   for(int p=0;p<N;p++)if((now.mask[p]&(1<<g))!=0){
    int x=p%520,y=p/520;
    for(int i=0;i<m.tri.length;i+=3){
     int l=m.tri[i]*2,r=m.tri[i+1]*2,t=m.tri[i+2]*2;
     double u=x+.5-a[l],v=y+.5-a[l+1],dx=a[r]-a[l],dy=a[r+1]-a[l+1],ex=a[t]-a[l],ey=a[t+1]-a[l+1];
     double den=dx*ey-dy*ex,s=(u*ey-v*ex)/den,h=(v*dx-u*dy)/den;
     if(s<0||h<0||s+h>1)continue;
     double xx=(1-s-h)*b[l]+s*b[r]+h*b[t],yy=(1-s-h)*b[l+1]+s*b[r+1]+h*b[t+1];
     int q=(int)yy*520+(int)xx;
     if((prev.mask[q]&2)==0)break;
     double U=X+K*(xx-260)-.5,V=Y+K*(yy-231)-.5;
     travel+=hypot(xx-x-.5,yy-y-.5);
     for(int j=0;j<3;j++){
      double deltaV=now.screen[3*p+j]-sample(prev.im,U,V,j);
      double deltaC=interp(now.raw,sx(x),sy(y),j)-interp(prev.raw,U,V,j);
      aaStep+=abs(interp(now.smooth,sx(x),sy(y),j)-interp(prev.smooth,U,V,j)-deltaV);fixed+=abs(now.before[3*p+j]-prev.before[3*p+j]);moving+=abs(deltaC-deltaV);
      view+=abs(deltaV);own+=abs(deltaC);
     }
     n++;break;
    }
   }
   if(n>0)w.printf("%s,%d,%s,%d,%.5f,%.5f,%.5f,%.5f,%.5f,%.5f%n",motion,f,id,n,travel/n,fixed/(3*n),moving/(3*n),view/(3*n),own/(3*n),aaStep/(3*n));
  }
 }
 public static void main(String[] args)throws Exception{
  baseline=args.length>1&&args[1].equals("baseline");
  Locale.setDefault(Locale.ROOT);Path src=Path.of(args[0]);
  Files.createDirectories(Path.of("renders"));Files.createDirectories(Path.of("smooth"));
  atlas=ImageIO.read(src.resolve("atlas.png").toFile());
  try(var ears=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("ears.bin"))));
      var data=new DataInputStream(new BufferedInputStream(Files.newInputStream(src.resolve("motion.bin"))));
      var frames=new PrintWriter((baseline?"base-":"")+"frames.csv");var steps=new PrintWriter((baseline?"base-":"")+"intervals.csv");var iris=new PrintWriter((baseline?"base-":"")+"iris.csv")){
   bin=data;
   for(String r:Files.readAllLines(src.resolve("mesh.csv")))if(!r.startsWith("layer,"))parts.add(new Part(r));
   String hdr="motion,end,region,n,aa,matched,peak,x,y";
   frames.println(hdr+",over10");steps.println(hdr+",viewerChange,renderChange,over10");
   iris.println("motion,end,region,n,travel,fixed,tracked,viewerChange,renderChange,aaTracked");
   Pose prev=null;
   for(String line:Files.readAllLines(src.resolve("controls.csv")).subList(1,161)){
    String[] row=line.split(","),id=row[0].split("-");
    int f=n(id[1]);
    // Ease into the strongly foreshortened profile using the model yaw.
    yaw=Double.parseDouble(row[1]);
    double q=max(0,min(1,(yaw-27.6)/.5));
    profileWeight=q*q*(3-2*q);
    for(var p:parts)p.read(f==0);
    var im=ImageIO.read(new File("raw/"+id[0]+f+".bmp"));
    K=1.6211250000000001;X=251;Y=331;
    if(!baseline&&row[0].equals("turn-072"))gap4();
    Tagged c=new Tagged();
    for(int i=2;i<parts.size();i++){
     Part p=parts.get(i);
     if(p.id.contains("Ear")){
      p.op=ears.readFloat();
      for(float v:p.pos)if(ears.readFloat()!=v)throw new Error("ear vertex mismatch");
     }
     p.paint(c);
    }

    var now=new Pose(c,im,row[0]);
    log4(frames,id[0],f,now,null);
    if(f!=0){log4(steps,id[0],f,now,prev);track(iris,id[0],f,now,prev);}
    prev=now;
   }
  }
 }
}
