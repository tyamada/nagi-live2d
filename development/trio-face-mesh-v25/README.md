# 瀬尾 凪　正面顔メッシュ・リグ v25

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v24・v25・原画](comparison.png)

[全層版](NagiFace-v25.cmo3) ／ [FREE版](free/NagiFace-Free-v25.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

正面顔の開発版。素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、顔メッシュ・リグv1〜v24を保全。骨格と骨長は変更していない。確認用前髪はヘアーモデルと合成する際にParamFringe=0で隠す。

## F80→81の目尻と左右往復の目の色

[F78〜84の拡大比較](neighbors.png) ／ [前髪付き97コマの色差と96区間の明暗差](neighbors.csv) ／ [制御値](controls.csv)

v24の全160コマの制御値を維持。顔の角度が+16度のキーで、画面左の目尻側の上まつ毛、まつ毛の端、まぶたの折れ線と接続部を横に最大1.95px移動し、中心側ほど補正を弱めた。左右の虹彩の各層は±16度のキーで不透明度を元の88%にした。瞳孔とハイライトは変更していない。正面と±24度以上ではこの補正はゼロ。

| 測定対象 | 全層版 v24 → v25 | FREE版 v24 → v25 |
|---|---:|---:|
| F80→81の目尻の平均輝度差 | 35.645 → 33.342 | 37.239 → 35.759 |
| F81→82の目尻の平均輝度差 | 32.555 → 32.123 | 31.343 → 29.981 |
| 目尻の平均輝度差、全96区間 | 33.582 → 33.308 | 33.671 → 33.430 |
| 目の平均色差、全97コマ | 65.214 → 65.022 | 65.420 → 65.208 |
| 目の平均色差、同時刻の原画8コマ | 62.525 → 62.363 | 62.655 → 62.431 |

輝度差は圧縮前の前髪付き左画面のx226〜299、y328〜371で連続コマ間の絶対差を平均。8ビットRGBに0.2126、0.7152、0.0722を掛けて加算した。F80とF81の参照先はともにF84。目の色差は顔単体の520×462画像でx190〜329、y171〜209の両画像のアルファ値が200を超える画素について、原画とのRGB平均絶対差を計測。

F59〜61では目の色差が増えた。同時刻の原画があるF60で全層版63.534→63.989、FREE版63.283→63.669。目尻の輝度差の増加は全層版でF87→88の+0.659、FREE版でF55→56の+0.612が最大。

## 維持確認

[F72の肌色配置](locations.png) ／ [座標](gap-locations.csv) ／ [幅と面積](gap.csv) ／ [目尻の色差](corner.csv)

両版とも幅6px、肌色8画素。y351のx249〜254、(254,346)、(253,352)が原画と一致。左右往復の最大頂点移動は全層版3.149px、FREE版3.022pxで維持。待機時の原画との画素差はゼロ。口の開閉は全63コマでv24と描画が一致した。

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)・[連続性](free/smooth.csv)

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画と比較。両端の時刻が一致するのはF23→24のみ。参照切替14区間では原画の差も含む。動画は1280×720、30fps。左は保存後に読み直したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v24と同じCubism 5.3環境でfreeフォルダーを用意し、control.pyにdevelopmentを渡す。CornerArtもnagi.Faceと一緒にコンパイルし、両版でnagi.Face、Filmにdevelopmentを渡し、Filmの第2引数にlegacyを付けて旧位置でも計測し、FREE版でもCloseを実行。Delta、Fringe、Trackを実行し、Trackの標準出力に列名を付けてtravel.csvに保存。全層版作業先でaudit.pyとsmooth.pyにdevelopment、Detail・Neighbors・CompareMouth・Sheet・Eyes・Close・Cover・Corner・Gap・Registerにv24の作業先（比較連番とmotion.binを含む）を渡し、motions.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv24](../trio-face-mesh-v24/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
