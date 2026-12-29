class Side {
 public static void main(String[] args){
 for(int i:new int[]{2,6}){
 Uniform.i=i;Uniform.m=2;Uniform.project();
 var arm=Uniform.empty();Uniform.setup(arm);Uniform.arm(i==2?1:0,false);Uniform.g.dispose();
 for(int y=630;y<=760;y++){
 int l=992,r=-1;
 for(int x=0;x<992;x++)if((arm.getRGB(x,y)>>>24)>185){l=Math.min(l,x);r=x;}
 System.out.println(Uniform.V[i]+","+y+","+l+","+r);
 }
 }
 }
}