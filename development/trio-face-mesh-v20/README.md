# 瀬尾 凪　正面顔メッシュ・リグ v20

[前髪付き左右往復](hair-turn.mp4) ／ [顔単体の左右往復](turn.mp4) ／ [口の開閉](mouth.mp4) ／ [目元の拡大](local.png) ／ [v19・v20・原画](comparison.png)

[全層版](NagiFace-v20.cmo3) ／ [FREE版](free/NagiFace-Free-v20.cmo3) ／ FREE版動画 [前髪付き](free/hair-turn.mp4)・[顔単体](free/turn.mp4)・[開閉](free/mouth.mp4)

動作データ [前髪付き](hair-turn.motion3.json)・[顔単体](turn.motion3.json)・[開閉](mouth.motion3.json)

正面顔の開発版。素体・ヘアー・制服、合成確認版v1〜v28、側頭部T1・T2、正面顔パーツv1・v2、顔メッシュ・リグv1〜v19を保全。骨格と骨長は変更していない。確認用前髪はヘアーモデルと合成する際にParamFringe=0で隠す。

## F72の目尻

[全層版](local.png)と[FREE版](free/local.png)で、確認用前髪と右上まつ毛の外端が重なる位置を調整。28度と32度のキーで接点周辺の頂点を移動し、FREE版は上まつ毛の傾きも調整。原画の位置と測定範囲はv19と共通。

| 比較指標 | 全層版 v19 → v20 | FREE版 v19 → v20 |
|---|---:|---:|
| 肌色の最大連続幅（原画6px） | 5 → 6px | 3 → 6px |
| 肌色候補（原画8画素） | 8 → 13 | 9 → 13 |
| 目尻の暗部一致率 | 39.22% → 40.39% | 36.45% → 37.52% |
| 目尻の平均絶対色差 | 45.290 → 43.035 | 47.517 → 46.500 |

[肌色候補](gap.csv)は左の比較枠のx244〜257、y346〜352で明度180超かつ赤が青より8超高い画素。横幅が原画と一致し、縦方向に肌色が多く残った。[暗部一致率](corner.csv)はx247〜302、y332〜370の明度65未満の領域の共通面積を和集合で割った値。前髪も含む。[両目の比較](eyes.csv) ／ [前髪の重なり](cover.csv)

## F84から正面に戻る動き

v19ではF84→85に右の虹彩の縁が最も大きく移動した。F84とF96を固定し、F85〜95の頭部回転と視線の進み方を連動させた。F84→85の最大頂点移動は全層版3.316→2.940px、FREE版3.156→2.799px。F84〜96の12区間の最大はF88→89で全層版2.952px、FREE版2.820px。終盤の一部に移動を分散した。全96区間の最大移動部位は[全層版](travel.csv)と[FREE版](free/travel.csv)に記録。Trackは前髪を含む各層を調べるため、顔単体を測るFilmとは対象範囲が異なる。

## 再検査

全層版154メッシュ、FREE版100メッシュで三角形反転なし。顔単体の待機姿勢は基準顔053と画素差ゼロ。[F60の虹彩中点](registration.csv)と口の開閉63コマの測定値はv19と一致。比較位置をv19と統一した。左右往復で両目の平均絶対色差は同時刻8コマで全層版63.338→63.320、FREE版63.495→63.489。近い時刻の原画を含む97コマでは65.919→65.926、66.137→66.161と微増。顔単体の全区間の最大頂点移動は全層版3.149px（F58→59）、FREE版3.022px（F16→17）。隣接区間の画素変化量の差の絶対値は平均で全層版0.31762→0.31065、FREE版0.29584→0.29492。

[全160コマ](compare.csv) ／ [全158区間](intervals.csv) ／ [上顔面](temporal.csv) ／ [前髪付き97コマ](fringe.csv) ／ [連続性](smooth.csv) ／ FREE版 [コマ](free/compare.csv)・[区間](free/intervals.csv)・[上顔面](free/temporal.csv)・[前髪付き](free/fringe.csv)・[連続性](free/smooth.csv)

同時刻の原画は左右往復F12・23・24・36・48・60・72・84、口の開閉F9・13・20・28・36・45・48・53。残り144コマは最寄りの原画と比較。両端の時刻が一致するのはF23→24のみ。参照切替14区間では原画の差も含む。動画は1280×720、30fps。左は保存後に読み直したモデルの頂点、色、不透明度から独自描画した結果、右は位置合わせした原画。Editor画面とViewerでの実再生、moc3書き出しは未実施。

## 再現と出典

v19と同じCubism 5.3環境でfreeフォルダーを用意し、control.pyにdevelopmentを渡す。両版でnagi.Face、Filmにdevelopmentを渡し、Filmの第2引数にlegacyを付けて旧位置でも計測し、FREE版でもCloseを実行。Delta、Fringe、Trackを実行し、Trackの標準出力に列名を付けてtravel.csvに保存。全層版作業先でaudit.pyとsmooth.pyにdevelopment、Sheet・Eyes・Close・Cover・Corner・Gap・Registerにv19の作業先（比較連番とmotion.binを含む）を渡し、motions.pyを実行。depth内でCheckにdevelopmentと全層版作業先を渡す。連番PNGをFFmpegでH.264に変換。ログ設定に警告あり。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[素体原画v47](../base-body-v1/imagegen-keys-v47/README.md)、[比較用原画v6](../trio-key-art-v6/README.md)、[顔パーツv1](../trio-face-parts-v1/README.md)・[v2](../trio-face-parts-v2/README.md)、[顔リグv19](../trio-face-mesh-v19/README.md)を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
