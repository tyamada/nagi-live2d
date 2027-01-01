from pathlib import Path
import shutil
v=Path('../Trio14')
for p in ['motions.csv','fit.csv','edges.csv','source.png','curves.csv','earMask.csv','guides.txt','nodes.txt','transforms.txt','Controller.java','Temple14.java','PanelsT.java']:
 shutil.copyfile(v/p,p)
s=(v/'Mix.java').read_text(encoding='utf8').replace('return !sample||j==0||(j>=351&&j<448);','return true;').replace('  if(!sample)throw new IllegalArgumentException("turn sample only");','  sample=true;').replace('turn.mp4','all.mp4').replace('v14",1460','v15",1460').replace('  if(!id.startsWith("turn-")){}\n  else{','  {').replace('count!=98','count!=511').replace('Check.log.close();','Track.log.close();Check.log.close();').replace('if(count++%10==0)','if(count++%25==0)')
# Keep a fixed scale with room for the bow and the raised hand.
s=s.replace('340,34,844,475','210,24,974,693')
Path('Mix.java').write_text(s)
s=(v/'Check.java').read_text().replace('  if(!id.startsWith("turn-")){Angle.out(id,plate);return;}','''  Root.calls=0;Arrays.fill(PanelsT.draws,0);
  Root.measure=true;
  Angle.out(id,plate);
  Track.measure(id,canvas);
  if(!id.startsWith("turn-")){
   Track.composite(id,canvas);
   return;
  }''').replace('  Root.measure=true;Angle.out(id,plate);','')
Path('Check.java').write_text(s)
s=(v/'Root.java').read_text().replace('if(measure||!pose.startsWith("turn-"))return;', 'if(measure)return;')
Path('Root.java').write_text(s)
