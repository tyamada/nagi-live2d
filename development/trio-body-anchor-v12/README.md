# 瀬尾凪　素体基準の合成確認版 v12

[6モーション連続](all.mp4) ／ [お礼と左右往復の原画・v11・v12](before.png) ／ [動きの確認](peaks.png) ／ [一覧](check.png)

[あいさつ](wave.mp4) ・ [説明](explain.mp4) ・ [お礼](bow.mp4) ・ [左右の重心移動](shift.mp4) ・ [顔の左右往復](turn.mp4) ・ [口の開閉](mouth.mp4)

[合成修正計画書v1](../trio-body-anchor-plan-v1/README.md)の工程4後の追加修正。正面の全身と上半身を併記した部位別識別色の確認映像。1920×1080、30fps、無音。素体メッシュv21、ヘアー確認版v4、制服確認版v3および[合成確認版v11](../trio-body-anchor-v11/README.md)までを保全。独自描画の顔の投影と各部の形状、耳と横髪の重なりを調整した。骨格・骨長・待機姿勢・リグ・動作データ・原画・Cubism編集ファイルは変更していない。Editor・Viewerの実機検査は含まない。

## 顔の左右往復

[4項目の変更と測定方法](diagnosis.md) ／ [正面と左右の比較](align.png) ／ [工程別動画](stages.mp4) ／ [前版との比較](turn-compare.mp4) ／ [原画比較](faces.mp4)

1. 素体の横圧縮から頭部を分離。F0とF48の髪を重ねる前の顔の差は5,366画素から0、F96との差は0を維持。
2. 頭部の投影を一度にまとめ、顎の上下動を除いた。97コマの顎下端はy314。
3. 目・眉・鼻・口を共通の基準で移動。[各時刻の入力との差](spacing.csv)の最大値は虹彩間隔5.25→0.66px、両目に対する鼻の高さ4.93→0.70px、上唇の高さ4.18→0.62px。
4. 耳と前髪・短い横髪・長い横髪の重なりを調整。[短い横髪4束](profiles.csv)は全コマで一部が見え、F72の頬の見える幅は100.33px。顎と首の間の素体の隙間と制服裏面の露出は検査範囲で0。二重線候補は一部に残る。

[原画の顔との比較](features.png) ／ [集計](facial-summary.csv)。原画のある8時刻の眉・目・鼻・口の計48枠では、頭部高を240pxにそろえた中心位置の平均絶対差が横8.15→7.73px、縦3.96→5.25px。幅は4.46→4.70px、高さは2.65→2.77px。肌領域の平均IoUは64.83→63.68%。素体の比率維持を優先したため、縦位置と肌の露出は原画から離れた。残り89コマは最寄りの原画を併記。

[輪郭の重なり](outline.csv)は全511コマを同じ条件で再測定。背景と人物を明度と透明度で分け、全身は高さを合わせ、上半身は共通範囲だけを測った。原画と同時刻の全身85枚で平均IoUは65.249→65.250%、上半身11枚で85.696→85.726%。各部の奥行きの一致までは判定できない。左右往復の隣接輝度差はF91→92が最大で1.178→1.169、前版より増えた量はF44→45の+0.044が最大。

## 原画との比較

[比較用原画v6](../trio-key-art-v6/README.md)の正面96組。各組の左が原画、右がv12。全身85枚は見かけの高さをそろえ、上半身11枚は画角内だけを比較した。

[01](pairs1.png) ・ [02](pairs2.png) ・ [03](pairs3.png) ・ [04](pairs4.png) ・ [05](pairs5.png) ・ [06](pairs6.png)

- [全511コマ](matches.csv) ／ [平均絶対差](summary.csv)。[制服原画v11](../uniform-imagegen-v11/README.md)と足元基準で寸法を照合。原画が同時刻にある96コマと、最寄りの原画を参照した415コマを frameOffset で区別した。
- [寸法変化](steps.csv) ／ [映像と重なり](transitions.csv) は動作の切り替わりを除く505区間。[原画間の変化](reference-steps.csv)は同一動作内の90区間。全コマの数値検査と代表区間の目視を併用。

## 再現

v11の作業環境を複製し、本版のJavaをコンパイルする。Render、range_check.py、JoinTest、Measure、Stages、deformation.py、Align、spacing.py、Features、metrics.py、film.py、stats.py、verify.py、compare.py、retain.py、Detail、Panels、Chart、Before、CompareTurn、Focus、Pairs、audit.py、Outline の順で実行。film.py、Detail、JoinTest、Measure、Panels、Stages、deformation.py 以外には development のパスを指定する。v11の制作作業資料（Trio11のjaw.binを含む）と制服確認版v3の ref.gz が必要。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[出典](https://github.com/tyamada/nagi-live2d)・[CC BY 4.0](../../LICENSE.md)。同作品のモデルと描画処理を使用し、顔の投影と髪の重なりを調整。OpenAI ImageGen由来の原画を比較用に掲載。
