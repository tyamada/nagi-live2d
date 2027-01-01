# 瀬尾 凪　正面顔メッシュ・リグ v26

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v25・v26・原画](comparison.png)

[全層版](NagiFace-v26.cmo3) ／ [FREE版](free/NagiFace-Free-v26.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

正面顔の開発版。素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、顔メッシュ・リグv1〜v25を保全。骨格と骨長は変更していない。確認用前髪はヘアーモデルと合成する際にParamFringe=0で隠す。

## 左右往復のF59〜61

[両目と原画の比較](eye-window.png) ／ [目尻の拡大](neighbors.png) ／ [前髪付きの目尻の計測](neighbors.csv)

原画に比べて画面左の下まぶたの線と画面右のまつ毛が濃く、視線移動だけでは3コマを同時に改善できなかった。顔の角度+16度のキーで、画面左の下まぶたの不透明度をv25の62%、画面右の上まつ毛・端・まぶたの折れ線と接続部を83%に設定。0度と+24度に向かって元の濃さに戻す。虹彩の陰影、瞳孔、ハイライト、頂点座標、全160コマの制御値は維持した。

| 目の平均色差 | 全層版 v25 → v26 | FREE版 v25 → v26 |
|---|---:|---:|
| F59 | 64.4722 → 63.5618 | 64.6265 → 63.7591 |
| F60 | 63.9890 → 63.2215 | 63.6689 → 63.0057 |
| F61 | 63.7275 → 63.1481 | 63.1695 → 62.6521 |
| 左右往復97コマ | 65.0220 → 64.8971 | 65.2076 → 65.0852 |
| 同時刻原画8コマ | 62.3632 → 62.2106 | 62.4315 → 62.2902 |

F59とF61は最寄りのF60を参照。圧縮前の顔単体520×462のx190〜329、y171〜209で両画像のアルファ値が200を超える画素のRGB平均絶対差を比較した。原画側には髪や解像感の違いも含む。目の色差が増えたコマは両版とも0件。原画に比べて瞳孔と白目の境界はまだ明瞭。

## 維持確認

[F72の肌色配置](locations.png) ／ [座標](gap-locations.csv) ／ [幅と面積](gap.csv) ／ [目尻の色差](corner.csv)

両版ともF72の幅6px、肌色8画素を維持。y351のx249〜254、(254,346)、(253,352)が原画と一致。前髪付きの目尻の平均輝度差（圧縮前の左画面x226〜299、y328〜371）はF80→81で全層版33.342→32.676、FREE版35.759→34.989。左右往復の最大頂点移動は全層版3.149px、FREE版3.022pxを維持。FREE版の顔全体のコマ間変化量の一階差分の絶対値平均は0.29343→0.29404と微増。待機時は原画との画素差ゼロ。口の開閉は全63コマでv25と一致。

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)・[連続性](free/smooth.csv)

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画と比較。両端の時刻が一致するのはF23→24のみ。参照切替14区間では原画の差も含む。動画は1280×720、30fps。左は保存後に読み直したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v25と同じCubism 5.3環境でfreeフォルダーを用意し、control.pyにdevelopmentを渡す。CornerArtもnagi.Faceと一緒にコンパイルし、両版でnagi.Face、Filmにdevelopmentを渡し、Filmの第2引数にlegacyを付けて旧位置でも計測し、FREE版でもCloseを実行。Delta、Fringe、Trackを実行し、Trackの標準出力に列名を付けてtravel.csvに保存。全層版作業先でaudit.pyとsmooth.pyにdevelopment、EyeWindow・Detail・Neighbors・CompareMouth・Sheet・Eyes・Close・Cover・Corner・Gap・Registerにv25の作業先（比較連番とmotion.binを含む）を渡し、motions.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv25](../trio-face-mesh-v25/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
