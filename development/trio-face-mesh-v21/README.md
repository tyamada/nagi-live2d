# 瀬尾 凪　正面顔メッシュ・リグ v21

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v20・v21・原画](comparison.png)

[全層版](NagiFace-v21.cmo3) ／ [FREE版](free/NagiFace-Free-v21.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

正面顔の開発版。素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、顔メッシュ・リグv1〜v20を保全。骨格と骨長は変更していない。確認用前髪はヘアーモデルと合成する際にParamFringe=0で隠す。

## 目尻の隙間と目の色

F72の右目尻にまつ毛の影を追加。24度から32度にかけて影を濃くし、FREE版では前髪の先と上まつ毛の位置も調整した。左右往復の中間角度では前髪が目の周囲に落とす影を強めた。両版の動作パラメータはv20と全行一致。全層版は155メッシュ。FREE版は左右のまぶたの下地を別々の領域として1メッシュにまとめて100メッシュを維持した。

| 指標 | 全層版 v20 → v21 | FREE版 v20 → v21 |
|---|---:|---:|
| F72 肌色の最大連続幅 | 6 → 6px | 6 → 6px |
| F72 肌色の面積 | 13 → 8画素 | 13 → 8画素 |
| F72 目尻の暗部一致率 | 40.39% → 40.55% | 37.52% → 38.04% |
| F72 目尻の平均絶対色差 | 43.035 → 42.160 | 46.500 → 44.789 |
| 顔単体の両目の平均絶対色差（97コマ） | 65.926 → 65.323 | 66.161 → 65.526 |
| 同時刻原画の両目の平均絶対色差（8コマ） | 63.320 → 62.700 | 63.489 → 62.828 |
| 前髪付き上顔面の平均絶対色差（同時刻8コマ） | 45.131 → 44.862 | 45.192 → 44.905 |

[全層版](hair-turn-072.png) ／ [FREE版](free/hair-turn-072.png) ／ [FREE版拡大](free/local.png) ／ [面積と幅](gap.csv) ／ [画素座標](gap-locations.csv) ／ [目尻](corner.csv)

測定は非圧縮の1280×720比較画像で実施。肌色はv20と同じく前髪付きのx244〜257、y346〜352で明度180超かつ赤が青より8超高い画素。圧縮後の動画では画素値が変わり得る。原画の6画素の並びはy351のx249〜254。全層版はこの6点が一致し、FREE版では2px左に寄る。残り2画素の位置も原画と異なる。暗部一致率は髪を含むx247〜302、y332〜370の明度65未満の共通面積を和集合で割った値。顔単体の両目の色差は元の描画座標x190〜329、y171〜209の共通不透明領域でRGBの絶対差を平均した。

## 再検査

両版とも左右往復の目の色差は94コマで減り、3コマで同じ。三角形の反転なし。待機時は基準顔053と画素差ゼロ。口の開閉は63コマの描画領域がv20と画素単位で一致。F84→85の最大頂点移動は全層版2.940px、FREE版2.799pxを維持。[全層版の最大移動部位](travel.csv) ／ [FREE版](free/travel.csv)

[F60の虹彩中点の横ずれ](registration.csv)は色からの推定で全層版0.73→0.77px、FREE版2.29→2.29px。影の変更で検出対象が変わる。左右往復の隣接区間の画素変化量の差の絶対値は平均で全層版0.31065→0.30910、FREE版0.29492→0.29433。

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)・[連続性](free/smooth.csv)

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画と比較。両端の時刻が一致するのはF23→24のみ。参照切替14区間では原画の差も含む。動画は1280×720、30fps。左は保存後に読み直したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v20と同じCubism 5.3環境でfreeフォルダーを用意し、control.pyにdevelopmentを渡す。両版でnagi.Face、Filmにdevelopmentを渡し、Filmの第2引数にlegacyを付けて旧位置でも計測し、FREE版でもCloseを実行。Delta、Fringe、Trackを実行し、Trackの標準出力に列名を付けてtravel.csvに保存。全層版作業先でaudit.pyとsmooth.pyにdevelopment、CompareMouth・Sheet・Eyes・Close・Cover・Corner・Gap・Registerにv20の作業先（比較連番とmotion.binを含む）を渡し、motions.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。ログ設定に警告あり。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv20](../trio-face-mesh-v20/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
