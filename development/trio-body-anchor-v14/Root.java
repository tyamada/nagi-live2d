class Root extends Hair {
 static boolean measure;
 static int calls;
 static void underlay(){
  if(measure||!pose.startsWith("turn-"))return;
  if(++calls!=1)throw new IllegalStateException("duplicate underlay");
  PanelsT.draw();
 }
}
