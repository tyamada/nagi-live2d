# 瀬尾 凪　正面顔メッシュ・リグ v28

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v27・v28・原画](comparison.png)

[全層版](NagiFace-v28.cmo3) ／ [FREE版](free/NagiFace-Free-v28.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

全層版の動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

正面顔の開発版。素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、顔メッシュ・リグv1〜v27を保全。骨格と骨長は変更していない。確認用前髪はヘアーモデルと合成する際にParamFringe=0で隠す。

## FREE版の左右往復

FREE版では専用の動作データを使用する。[前髪付き](free/hair-turn.motion3.json) ／ [顔単体](free/turn.motion3.json) ／ [口の開閉](free/mouth.motion3.json) ／ [制御値](free/controls.csv)

## F72〜76の調整

[両目と原画](eye-window.png) ／ [目尻の推移](neighbors.png) ／ [F71〜77の数値](window.csv) ／ [F72の配置](locations.png) ／ [座標](gap-locations.csv)

F72とF76を固定し、FREE版の動作データだけで回転角をF73で−0.009度、F74で+0.006度、F75で+0.019度補正した。視線は従来の比率で連動。比較した候補から顔全体の変化量のばらつきと最大頂点移動を抑え、3コマとも目の色差が減る組み合わせを選んだ。形状、着色、骨長、待機姿勢、全層版の制御は維持した。

| FREE版 | v27 | v28 |
|---|---:|---:|
| F74の目の平均色差 | 67.5486 | 67.5078 |
| F73→74の目尻の平均輝度差 | 18.56032 | 17.96217 |
| 左右往復97コマの目の平均色差 | 65.07180 | 65.07009 |
| 顔全体の隣接区間の変化量の差の平均 | 0.250639 | 0.250639 |
| 同最大値 | 1.12674 | 1.12533 |
| 最大頂点移動量 | 3.02181px | 3.02181px |

F74の同時刻原画はなく、F72を参照した。目の色差は顔単体の圧縮前画像のx190〜329、y171〜209で両画像のアルファが200を超える画素のRGB平均絶対差。輝度差は前髪付きの左画面x226〜299、y328〜371の連続コマの平均絶対差。F72→73、F74→75、F75→76ではそれぞれ約0.210、0.266、0.045増加した。顔全体の区間変化量の標準偏差は0.940448から0.940642に微増した。

F72の肌色は両版とも幅6px、y351のx249〜254と(254,346)、(253,352)の計8画素が原画と一致。F59〜61、F80→81は維持し、口の開閉は両版とも全63コマでv27と描画が一致した。

[比較グラフ](stability.svg) ／ [集計](stability.csv) ／ [目尻の全区間](neighbors.csv)

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)・[連続性](free/smooth.csv)

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画と比較。両端の時刻が一致するのはF23→24のみ。参照切替14区間では原画の差も含む。動画は1280×720、30fps。左は保存後に読み直したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v27と同じCubism 5.3環境でfreeフォルダーを用意し、control.pyにdevelopmentを渡す。CornerArtもnagi.Faceと一緒にコンパイルし、両版でnagi.Face、Filmにdevelopmentを渡し、Filmの第2引数にlegacyを付けて旧位置でも計測し、FREE版でもCloseを実行。Delta、Fringe、Trackを実行し、Trackの標準出力に列名を付けてtravel.csvに保存。全層版作業先でaudit.pyとsmooth.pyにdevelopment、EyeWindow・Detail・Neighbors・CompareMouth・Sheet・Eyes・Close・Cover・Corner・Gap・Registerにv27の作業先（比較連番とmotion.binを含む）を渡し、両版の作業先でmotions.pyを実行。全層版の作業先でverify.py、window.pyとchart.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv27](../trio-face-mesh-v27/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
