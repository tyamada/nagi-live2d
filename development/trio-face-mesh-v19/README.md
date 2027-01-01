# 瀬尾 凪　正面顔メッシュ・リグ v19

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v18・v19・原画](comparison.png)

[全層版](NagiFace-v19.cmo3) ／ [FREE版](free/NagiFace-Free-v19.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

正面顔の開発版。素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、顔メッシュ・リグv1〜v18を保全。骨格と骨長は変更していない。確認用前髪はヘアーモデルと合成する際にParamFringe=0で隠す。

## 原画との差と調整した3点

1. [F60](turn-060.png)の比較位置をv18に固定し、16度のキーで虹彩と目の周囲の横移動を調整。[虹彩の中点の横ずれ](registration.csv)は全層版7.90→0.73px、FREE版8.25→2.29px。顎先を基準にすると7.90→0.73px、6.25→0.29px。比較画面で青紫色の重心と肌色が4画素以上の最下行を使用。v17以前の比較位置でも別途測定（[全層](legacy.csv)・[FREE](free/legacy.csv)）。
2. [FREE版のF72](free/local.png)では上まつ毛の外端と曲線を調整し、28度と32度で上まつ毛の位置も補正。x247〜302、y332〜370の明度65未満の領域の[一致率](corner.csv)は35.58%→36.45%、平均絶対色差は47.962→47.517。髪を含む暗部の共通面積を和集合で割った値。全層版は39.22%を維持。[肌色候補](gap.csv)の最大連続幅は原画6pxに対し全層5px、FREE3pxで差が残る。
3. F18〜22、25〜30、68〜71、73〜78、90〜95で回転角を最大0.175度調整し視線を連動。原画と同時刻の制御値は維持。左右往復の隣接区間の画素変化量の差の絶対値は平均で全層版0.32185→0.31762、FREE版0.29640→0.29584。最大値は1.42512→1.26069、1.36325→1.26817。最大頂点移動は3.043→3.316px、3.024→3.156pxに増え、両版ともF84→85で最大。FREE版の単一区間の画素変化量の最大は5.175→5.217。

## 動画の再検査

全層版154メッシュとFREE版100メッシュで三角形反転なし。顔単体の待機時は基準顔053と画素差ゼロ。口の開閉63コマはv18と測定値が一致。左右往復97コマの両目の平均絶対色差は全層版65.956→65.919、FREE版66.161→66.137。同時刻8コマでは63.777→63.338、63.872→63.495。前髪付き上顔面の同時刻8コマは45.366→45.145、45.402→45.198。[目元](eyes.csv) ／ [重なり](cover.csv)

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)・[連続性](free/smooth.csv)

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画と比較。両端の時刻が一致するのはF23→24のみ。参照切替14区間では原画の差も含む。動画は1280×720、30fps。左は保存後に読み直したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v18と同じCubism 5.3環境でfreeフォルダーを用意し、control.pyにdevelopmentを渡す。両版でnagi.Face、Filmにdevelopmentを渡し、Filmの第2引数にlegacyを付けて旧位置でも計測し、FREE版でもCloseを実行。Delta、Fringeを実行。全層版作業先でaudit.pyとsmooth.pyにdevelopment、Sheet・Eyes・Close・Cover・Corner・Gap・Registerにv18の作業先（比較連番とmotion.binを含む）を渡し、motions.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。ログ設定に警告あり。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv18](../trio-face-mesh-v18/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
