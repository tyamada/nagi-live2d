# 瀬尾 凪　正面顔メッシュ・リグ v23

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v22・v23・原画](comparison.png)

[全層版](NagiFace-v23.cmo3) ／ [FREE版](free/NagiFace-Free-v23.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

正面顔の開発版。素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、顔メッシュ・リグv1〜v22を保全。骨格と骨長は変更していない。確認用前髪はヘアーモデルと合成する際にParamFringe=0で隠す。

## F77→78の目尻

[F75〜81の拡大比較](neighbors.png) ／ [F66〜85の測定値](neighbors.csv) ／ [角度と視線](controls.csv)

前髪の縁と上まつ毛が離れて明るい肌が見える区間で、F75〜83の回転角を最大0.21度調整し、視線を連動させた。F77→78の角度変化は1.49134度から1.28634度。メッシュ形状と着色はv22を維持し、動作データに反映した。再生には同梱のmotion3.jsonを使用する。

前髪付き動画の圧縮前の左画面、x226〜299、y328〜371で、連続する画像の同一位置の輝度差の絶対値を平均。輝度はRGB各8ビットに0.2126、0.7152、0.0722を掛けた和。原画との色差は別列。F77・78ともF72が最寄りのため、明暗変化の評価はモデルの連続コマ同士で行った。

| 区間 | 全層版 v22 → v23 | FREE版 v22 → v23 |
|---|---:|---:|
| F77→78 | 37.48 → 33.86 | 36.95 → 35.57 |
| F78→79 | 38.75 → 36.46 | 38.18 → 37.55 |

F76→77やF81→82では変化が増えたが、F74〜84の区間最大値は両版で低下。顔全体の変化量の一階差分の絶対値平均は全層版0.31041→0.31320、FREE版0.29530→0.29589。左右往復の最大頂点移動量は全層版3.149pxを維持、FREE版は3.022→3.092px（F81→82、額の補完面）。

## 維持確認

[F72の肌色配置](locations.png) ／ [座標](gap-locations.csv) ／ [幅と面積](gap.csv) ／ [目尻の色差](corner.csv)

両版とも幅6px、肌色8画素。y351のx249〜254、(254,346)、(253,352)が原画と一致し、余分な画素はない。口の開閉の描画は全63コマでv22と一致。左右往復97コマの目の平均色差は全層版65.2118→65.2116、FREE版65.4200→65.4148。同時刻の原画があるコマは全て制御値を維持。

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)・[連続性](free/smooth.csv)

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画と比較。両端の時刻が一致するのはF23→24のみ。参照切替14区間では原画の差も含む。動画は1280×720、30fps。左は保存後に読み直したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v22と同じCubism 5.3環境でfreeフォルダーを用意し、control.pyにdevelopmentを渡す。CornerArtもnagi.Faceと一緒にコンパイルし、両版でnagi.Face、Filmにdevelopmentを渡し、Filmの第2引数にlegacyを付けて旧位置でも計測し、FREE版でもCloseを実行。Delta、Fringe、Trackを実行し、Trackの標準出力に列名を付けてtravel.csvに保存。全層版作業先でaudit.pyとsmooth.pyにdevelopment、Detail・Neighbors・CompareMouth・Sheet・Eyes・Close・Cover・Corner・Gap・Registerにv22の作業先（比較連番とmotion.binを含む）を渡し、motions.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv22](../trio-face-mesh-v22/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
