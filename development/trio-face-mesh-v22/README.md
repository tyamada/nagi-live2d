# 瀬尾 凪　正面顔メッシュ・リグ v22

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v21・v22・原画](comparison.png)

[全層版](NagiFace-v22.cmo3) ／ [FREE版](free/NagiFace-Free-v22.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

正面顔の開発版。素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、顔メッシュ・リグv1〜v21を保全。骨格と骨長は変更していない。確認用前髪はヘアーモデルと合成する際にParamFringe=0で隠す。

## F72の目尻

[肌色8画素の位置](locations.png) ／ [座標](gap-locations.csv) ／ [幅と面積](gap.csv) ／ [目尻](corner.csv) ／ [FREE版](free/local.png)

比較用原画v6のturn-072-front.pngから上まつ毛と肌の陰影を取り込み、前髪とまつ毛の接点に角度連動のメッシュを追加した。+24度から徐々に重ね、+31度で完全表示する。待機時は非表示。v21の動作制御、待機姿勢とF84→85を含む既存の動きを維持した。

動画圧縮前の比較画像の左上を原点として、x244〜257、y346〜352で明度180超かつ赤が青より8超大きい画素を抽出。全層版は6/8、FREE版は4/8から両版8/8に改善。y351のx249〜254に連続6画素、ほかに(254,346)と(253,352)。過不足なし。圧縮後の色や目元全体の一致は保証しない。

髪を含む目尻のRGB平均絶対差は全層版42.160→34.203、FREE版44.789→35.972。暗部の重なり率は40.55→50.65%、38.04→48.03%。[F66〜78比較](neighbors.png) ／ [区間別数値](neighbors.csv) では目尻の平均差が全層版41.67→41.77、FREE版43.59→43.32。両版ともこの範囲で変化が最大のF77→78は前版より増加した。

## 動作の再検査

左右往復97コマの目の平均色差は全層版65.323→65.212、FREE版65.526→65.420。連続コマの変化量の差の絶対値平均は全層版0.30910→0.31041、FREE版0.29433→0.29530と微増。最大頂点移動量は各版とも据え置き。口の開閉63コマは両版ともv21の描画と一致。

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)・[連続性](free/smooth.csv)

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画と比較。両端の時刻が一致するのはF23→24のみ。参照切替14区間では原画の差も含む。動画は1280×720、30fps。左は保存後に読み直したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v21と同じCubism 5.3環境でfreeフォルダーを用意し、control.pyにdevelopmentを渡す。CornerArtもnagi.Faceと一緒にコンパイルし、両版でnagi.Face、Filmにdevelopmentを渡し、Filmの第2引数にlegacyを付けて旧位置でも計測し、FREE版でもCloseを実行。Delta、Fringe、Trackを実行し、Trackの標準出力に列名を付けてtravel.csvに保存。全層版作業先でaudit.pyとsmooth.pyにdevelopment、Detail・Neighbors・CompareMouth・Sheet・Eyes・Close・Cover・Corner・Gap・Registerにv21の作業先（比較連番とmotion.binを含む）を渡し、motions.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。ログ設定に警告あり。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv21](../trio-face-mesh-v21/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
