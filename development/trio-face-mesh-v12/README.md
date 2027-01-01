# 瀬尾 凪　正面顔メッシュ・リグ v12

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v11・v12・原画](comparison.png)

[全層版](NagiFace-v12.cmo3) ／ [FREE版](free/NagiFace-Free-v12.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

顔単体の開発版。素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、顔メッシュ・リグv1〜v11を保全。全身の骨格、骨長、待機姿勢は変更していない。全層版154メッシュ、FREE版100メッシュ。ヘアーモデルと組み合わせる場合は確認用の前髪をParamFringe=0で隠す。

## 変更と検査

1. F23〜24は毛先の遅れに応じて落ち影の濃さを切り替え、影の中心と色を調整した。前髪付き全層版の目元の平均明度はF23で150.72から159.15（原画164.20）、[F24](hair-turn-024.png)で142.12から132.03（原画131.15）。F23の画素単位のRGB平均絶対誤差は58.92から59.17に増加。F24は55.73から52.63に減少。F24の原画はぼけがあり輪郭は推定。全層版F23〜26の前髪と虹彩の投影上の重なりは1、10、14、8画素。瞳孔との重なりは0画素。[重なり](cover.csv)にはまぶたを含めない。
2. [F72](hair-turn-072.png)は手前の虹彩の幅と上下の丸みを調整し、目尻の傾きと位置を修正。前髪付きの目元のRGB平均絶対誤差は全層版42.33から39.87、FREE版44.51から41.48へ低下。[局所比較](eyes.csv) ／ [奥行き](depth/check.png) ／ [投影位置](depth/mesh.csv)
3. 原画のある8時刻の頭部角度を維持し、中間の頭部角度と視線を連動させた。顔単体で連続する2区間の画素変化量の差の最大値は全層版1.531から1.432、FREE版1.529から1.484に減少。平均は全層版0.32314から0.32311でほぼ同じ、FREE版0.31910から0.30745に減少。全層版の最大頂点移動は3.038から3.043pxに微増。FREE版の単一区間の最大画素変化量は5.303から5.352に増加。

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)・[連続性](free/smooth.csv)

両版で待機時の顔単体の差は0、三角形の反転なし。口の開閉63コマはv11と全計測値が一致。左右往復97コマの顔単体の両目領域の平均色差は全層版67.205から67.299、FREE版67.476から67.541に増加。前髪付きの同時刻8枚の上顔面の平均色差は全層版48.564から48.585、FREE版48.813から48.754となった。

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画と比較。両端の時刻が一致するのはF23→24のみ。参照切替14区間では原画の差も含む。動画は1280×720、30fps。左は保存後に読み直したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v11と同じCubism 5.3環境で試作時の計測値pilot.csvとfree/pilot.csvを置き、control.pyにdevelopmentを渡す。両版でnagi.Face、Filmにdevelopmentを渡し、Delta、Fringeを実行。全層版作業先でaudit.pyとsmooth.pyにdevelopment、Sheet・Eyes・Close・Coverにv11の作業先（比較連番とmotion.binを含む）を渡し、motions.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。ログ設定に警告あり。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv11](../trio-face-mesh-v11/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
