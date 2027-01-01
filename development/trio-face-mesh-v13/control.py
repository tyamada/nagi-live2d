import shutil,sys
from pathlib import Path
for folder in ('','free'):
 shutil.copyfile(Path(sys.argv[1])/'trio-face-mesh-v12/controls.csv',Path(folder)/'controls.csv')
