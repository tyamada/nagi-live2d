# 瀬尾 凪　正面顔メッシュ・リグ v24

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v23・v24・原画](comparison.png)

[全層版](NagiFace-v24.cmo3) ／ [FREE版](free/NagiFace-Free-v24.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

正面顔の開発版。素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、顔メッシュ・リグv1〜v23を保全。骨格と骨長は変更していない。確認用前髪はヘアーモデルと合成する際にParamFringe=0で隠す。

## 目尻と額の動き

[F76〜82比較](neighbors.png) ／ [F66〜85の計測](neighbors.csv) ／ [制御値](controls.csv) ／ [FREE版の頂点移動](free/travel.csv)

F75・76とF80〜83だけで回転角を最大0.095度調整し、視線を連動させた。F77〜79、待機姿勢、原画と時刻が一致する全コマを固定した。形状や着色は変更せず、調整を同梱の動作データに保存した。

前髪付き動画の圧縮前の左画面でx226〜299、y328〜371の連続コマ間の輝度差の絶対値を平均。輝度は8ビットRGBに0.2126、0.7152、0.0722を掛けて加算した。以下はモデル同士の時間変化で、原画との色差は別列に記録した。

| 区間 | 全層版 v23 → v24 | FREE版 v23 → v24 |
|---|---:|---:|
| F76→77 | 30.26 → 29.01 | 30.73 → 30.09 |
| F77→78 | 33.86 → 33.86 | 35.57 → 35.57 |
| F80→81 | 34.97 → 35.64 | 35.60 → 37.24 |
| F81→82 | 33.61 → 32.56 | 33.33 → 31.34 |

左右往復のFREE版で額の補完面のF81→82の最大移動量は3.092→3.017px。全97コマの最大は3.092→3.022px。全層版は3.149pxを維持。顔全体の変化量の一階差分の絶対値平均は全層版0.31320→0.30643、FREE版0.29589→0.29363と低下したが、最大値は各1.496→1.528、1.500→1.550に増加した。目の平均色差は全層版65.2116→65.2136、FREE版65.4148→65.4198と微増。F80→81の局所変化が今後の確認点。

## 維持確認

[F72の肌色配置](locations.png) ／ [座標](gap-locations.csv) ／ [幅と面積](gap.csv) ／ [目尻の色差](corner.csv)

両版とも幅6px、肌色8画素。y351のx249〜254、(254,346)、(253,352)が原画と一致。口の開閉は全63コマでv23と描画が一致した。

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)・[連続性](free/smooth.csv)

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画と比較。両端の時刻が一致するのはF23→24のみ。参照切替14区間では原画の差も含む。動画は1280×720、30fps。左は保存後に読み直したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v23と同じCubism 5.3環境でfreeフォルダーを用意し、control.pyにdevelopmentを渡す。CornerArtもnagi.Faceと一緒にコンパイルし、両版でnagi.Face、Filmにdevelopmentを渡し、Filmの第2引数にlegacyを付けて旧位置でも計測し、FREE版でもCloseを実行。Delta、Fringe、Trackを実行し、Trackの標準出力に列名を付けてtravel.csvに保存。全層版作業先でaudit.pyとsmooth.pyにdevelopment、Detail・Neighbors・CompareMouth・Sheet・Eyes・Close・Cover・Corner・Gap・Registerにv23の作業先（比較連番とmotion.binを含む）を渡し、motions.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv23](../trio-face-mesh-v23/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
