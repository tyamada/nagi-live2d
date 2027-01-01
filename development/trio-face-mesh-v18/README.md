# 瀬尾 凪　正面顔メッシュ・リグ v18

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v17・v18・原画](comparison.png)

[全層版](NagiFace-v18.cmo3) ／ [FREE版](free/NagiFace-Free-v18.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

正面顔の開発版。素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、顔メッシュ・リグv1〜v17を保全。骨格と骨長は変更していない。確認用前髪はヘアーモデルと合成する際にParamFringe=0で隠す。

## 原画との比較で調整した3点

1. [F60の比較枠](turn-060.png)は全層版の顎先を基準に、原画の中心をx195から203に変更。倍率3.75、表示2倍で原画が60px左に移る。両版共通でF55〜66の参照に適用。F60のモデルの角度・目線は維持。[虹彩中点の横ずれ](registration.csv)は全層版67.90→7.90px、FREE版68.25→8.25px。顎先の差を引くとそれぞれ7.90、6.25pxで従来通り。顎先は肌色が4画素以上の最下行、虹彩は青紫の画素の重心による推定。比較枠の補正による差を区別できるよう、旧位置でのv18の計測も保存した（[全層](legacy.csv)・[FREE](free/legacy.csv)）。
2. [FREE版のF72](free/local.png)で上まつ毛の高さと外端の曲線を調整。x247〜302、y332〜370の明度65未満の領域の[一致率](corner.csv)は34.81%から35.58%、平均絶対色差は48.741から47.962。髪を含む暗部の共通面積を和集合で割った値。全層版は39.22%を維持。[肌色候補](gap.csv)は原画8画素に対して全層8、FREE9。最大連続幅は原画6pxに対して5、3pxで、目尻の抜け方には差が残る。
3. 左右往復F49〜67のうちF60を除く18コマで、前後の画素変化量から回転角を最大0.04553度調整し視線を連動。隣接区間の画素変化量の差の絶対値は平均で全層版0.32741→0.32185、FREE版0.30441→0.29640。最大値は1.42512と1.36325のまま。FREE版の単一区間の画素変化量の最大は5.16913→5.17456と微増。

## 動画の再検査

全層版154メッシュ、FREE版100メッシュで三角形反転なし。顔単体の待機時は基準顔053と画素差ゼロ。口の開閉63コマはv17と測定値が一致。左右往復97コマの両目の平均絶対色差は全層版68.049→65.956、FREE版68.267→66.161。同時刻8コマでは66.159→63.777、66.278→63.872。これらはF60原画の比較枠変更を含む。全層版F60単独の両目の色差は旧位置で85.678、新位置で66.622。[目元](eyes.csv) ／ [重なり](cover.csv)

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)・[連続性](free/smooth.csv)

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画と比較。両端の時刻が一致するのはF23→24のみ。参照切替14区間では原画の差も含む。動画は1280×720、30fps。左は保存後に読み直したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v17と同じCubism 5.3環境でfreeフォルダーを用意し、control.pyにdevelopmentを渡す。両版でnagi.Face、Filmにdevelopmentを渡し、Filmの第2引数にlegacyを付けて旧位置でも計測し、FREE版でもCloseを実行。Delta、Fringeを実行。全層版作業先でaudit.pyとsmooth.pyにdevelopment、Sheet・Eyes・Close・Cover・Corner・Gap・Registerにv17の作業先（比較連番とmotion.binを含む）を渡し、motions.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。ログ設定に警告あり。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv17](../trio-face-mesh-v17/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
