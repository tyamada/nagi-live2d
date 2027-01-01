# 瀬尾 凪　正面顔メッシュ・リグ v27

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v26・v27・原画](comparison.png)

[全層版](NagiFace-v27.cmo3) ／ [FREE版](free/NagiFace-Free-v27.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

全層版の動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

正面顔の開発版。素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、顔メッシュ・リグv1〜v26を保全。骨格と骨長は変更していない。確認用前髪はヘアーモデルと合成する際にParamFringe=0で隠す。

## FREE版の左右往復

FREE版では専用の動作データを使用する。[前髪付き](free/hair-turn.motion3.json) ／ [顔単体](free/turn.motion3.json) ／ [口の開閉](free/mouth.motion3.json) ／ [制御値](free/controls.csv)

[変化量の比較グラフ](stability.svg) ／ [両版の集計](stability.csv) ／ [目の比較](eye-window.png) ／ [F72の配置](locations.png) ／ [画素座標](gap-locations.csv)

F73→74からF74→75にかけて顔全体の変化量が急増していた。FREE版の中間姿勢を0.015度刻みで比較し、前後の変化量、頂点移動、原画との色差を見ながら43コマの角度を最大0.075度調整した。視線は角度に連動。待機姿勢、同時刻原画のある全コマ、F55〜62とF75〜84、両版の口の開閉、全層版の動きは固定した。形状や着色、骨長に変更なし。

圧縮前の顔単体のx145〜375、y68〜301で隣接コマのRGB平均絶対差を各区間の変化量とした。96区間の変化量から隣り合う区間の差の絶対値を95件求めた。原画との色差は別に集計した。

| FREE版の左右往復 | v26 | v27 |
|---|---:|---:|
| 隣接区間の差の平均 | 0.29404 | 0.25064 |
| 隣接区間の差の最大 | 1.55021 | 1.12674 |
| 区間の変化量の標準偏差 | 0.95829 | 0.94045 |
| 最大頂点移動量 | 3.02181px | 3.02181px |
| 目の平均色差 | 65.08521 | 65.07180 |

F73→74、F74→75の顔全体の変化量は2.449、3.999から2.695、3.817に変化。F74は最寄りのF72原画との目の色差が0.308増え、F73→74の前髪付きの目尻の平均輝度差は16.630から18.560に増えた。F80→81は34.989を維持した。[目尻の全区間](neighbors.csv)

F72の肌色は両版とも幅6px、8画素。y351のx249〜254と(254,346)、(253,352)が原画と一致。待機時の画素差はゼロ。口の開閉の描画は両版とも全63コマでv26と一致。

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)・[連続性](free/smooth.csv)

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画と比較。両端の時刻が一致するのはF23→24のみ。参照切替14区間では原画の差も含む。動画は1280×720、30fps。左は保存後に読み直したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v26と同じCubism 5.3環境でfreeフォルダーを用意し、control.pyにdevelopmentを渡す。CornerArtもnagi.Faceと一緒にコンパイルし、両版でnagi.Face、Filmにdevelopmentを渡し、Filmの第2引数にlegacyを付けて旧位置でも計測し、FREE版でもCloseを実行。Delta、Fringe、Trackを実行し、Trackの標準出力に列名を付けてtravel.csvに保存。全層版作業先でaudit.pyとsmooth.pyにdevelopment、EyeWindow・Detail・Neighbors・CompareMouth・Sheet・Eyes・Close・Cover・Corner・Gap・Registerにv26の作業先（比較連番とmotion.binを含む）を渡し、両版の作業先でmotions.pyを実行。全層版の作業先でverify.pyとchart.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv26](../trio-face-mesh-v26/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
