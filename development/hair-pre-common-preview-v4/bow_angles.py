from pathlib import Path
exec(Path('montage.py').read_text(encoding='utf-8-sig').split('fx=')[0])
args=[];fx=''
for i,(v,name) in enumerate(zip(vs,'正面 左前45° 左側面 左後45° 背面 右後45° 右側面 右前45°'.split())):
 for p in ['../Motion3/','']:
  args+=['-f','rawvideo','-pix_fmt','bgr24','-s','592x460','-r','30','-skip_initial_bytes',str(167*592*460*3),'-t','2.7','-i',p+v+'.bgr']
 fx+=f'[{i*2}:v][{i*2+1}:v]blend=all_mode=difference,lutrgb=r=val*5:g=val*5:b=val*5,scale=480:374,pad=480:408:0:34:0x243048,'+txt(name,'(w-tw)/2',6,20)+f'[v{i}];'
fx+=''.join(f'[v{i}]' for i in range(8))+'xstack=inputs=8:layout=0_0|480_0|960_0|1440_0|0_408|480_408|960_408|1440_408,pad=1920:880:0:64:0x131C30,'+txt(r"お礼     F%{eif\:n\:d\:3}     /     v3 → v4    画素差 × 5",28,16,27)
run(*args,'-filter_complex_threads','3','-filter_complex',fx,'-c:v','libx264','-pix_fmt','yuv420p','-crf','12','-movflags','+faststart','bow-angles.mp4')
check('bow-angles.mp4',81)
run('-i','bow-angles.mp4','-vf','select=eq(n\,40),scale=960:-2','-frames:v','1','changes.png')
