# 瀬尾 凪　正面顔メッシュ・リグ v11

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v10・v11・原画](comparison.png)

[全層版](NagiFace-v11.cmo3) ／ [FREE版](free/NagiFace-Free-v11.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

顔単体の開発版。既存の素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、正面顔メッシュ・リグv1〜v10を保全。骨格と骨長は変更せず、v10の頭部回転、視線、開閉、口の制御値を使用。前髪のない待機姿勢は両版とも基準顔053とRGBA一致。

## 3か所の調整

1. F23の遠い目にかかる外側の束をこめかみ側へ戻し、白目の見える幅を調整。全層版の前髪付きの局所平均明度は138.95から150.72へ上昇。原画164.20に対してまだ暗い。
2. [F24](hair-turn-024.png)では前髪の根元を動かさず、毛先と落ち影を連動。F23とF24の顔の角度差は約0.14度のため、F12〜36の間で毛先の遅れを独立制御するParamTipLagを追加した。全層版で髪と重なる虹彩はF23〜26に1、8、9、6画素と推移し、瞳孔の重なりは0画素。[重なり計測](cover.csv)は本人の右目の虹彩・瞳孔のメッシュと前髪を別々に描画して求めた投影上の画素数で、まぶたの遮蔽は含めない。F24は原画の解像度が低く正確な境界は推定。
3. [F72](hair-turn-072.png)は手前の虹彩を横方向に絞り、瞳の中心、上まぶたの傾きと目尻の位置を合わせた。奥行き用の変形は維持。[投影位置](depth/mesh.csv)・[頂点平均](depth/landmarks.csv)・[奥行き比較図](depth/check.png)

## 原画との比較

[前髪付きの局所色差](eyes.csv)は動画圧縮前のRGB平均絶対差（0〜255）。F23・24は画面左の目 x156〜204、F72は手前の目 x244〜386。いずれもy332〜387。小さいほど原画に近い。

|コマ|全層版 v10→v11|FREE版 v10→v11|
|---|---:|---:|
|F23|62.69→58.92|64.51→64.12|
|F24|64.32→55.73|60.86→52.76|
|F72|46.30→42.33|47.53→44.51|

F24の全層版は局所色差が縮小した一方、平均明度は139.60から142.12に上がり、原画131.15との差が2.52拡大した。F23からF24にかけて原画と同じ急な暗転は付けていない。前髪は表示確認用の独立層で、横髪・後ろ髪は含まない。実際のヘアーモデルと合成するときはParamFringeを0にする。

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)

全層版154、FREE版100メッシュ。保存後に再読込し、各版で97＋63コマ、96＋62区間を検査。三角形反転なし。顔単体の左右往復全体の最大頂点移動は全層版3.038px、FREE版3.041pxでv10と同じ。F76→77は全層版2.932→2.957px、FREE版3.016px。隣接区間の画素変化量の差は全層版平均0.317→0.323、FREE版平均0.320→0.319。

前髪付きの同時刻8枚の上顔面の平均色差は全層版48.659→48.564、FREE版48.971→48.813。顔単体で両目領域全体を見ると全層版67.167→67.205、FREE版67.522→67.476。口の開閉は両版とも63コマの計測値がv10と一致。

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画で照合。両端が同時刻原画の区間はF23→24のみ。参照切替14区間には原画自体の差を含む。temporalとfringeのstepErrorは隣接コマのRGB変化の差。動画は1280×720、30fps。左は再読込したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v10と同じCubism 5.3環境でcontrol.pyにdevelopmentを渡し、両版でnagi.Face、Filmにdevelopmentを渡す。各版でDelta、Fringeを実行。全層版作業先でaudit.pyとsmooth.pyにdevelopment、Sheet・Eyes・Close・Coverにv10の作業先（比較連番とmotion.binを含む）を渡し、motions.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。ログ設定に警告あり。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv10](../trio-face-mesh-v10/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
