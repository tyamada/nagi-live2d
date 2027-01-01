# 瀬尾凪　素体基準の合成確認版 v13

[6モーション連続](all.mp4) ／ [お礼と左右往復の原画・v12・v13](before.png) ／ [動きの確認](peaks.png) ／ [一覧](check.png)

[あいさつ](wave.mp4) ・ [説明](explain.mp4) ・ [お礼](bow.mp4) ・ [左右の重心移動](shift.mp4) ・ [顔の左右往復](turn.mp4) ・ [口の開閉](mouth.mp4)

[合成修正計画書v1](../trio-body-anchor-plan-v1/README.md)の工程4後の追加修正。正面の全身と上半身を併記した部位別識別色の確認映像。1920×1080、30fps、無音。素体メッシュv21、ヘアー確認版v4、制服確認版v3および[合成確認版v12](../trio-body-anchor-v12/README.md)までを保全。独自描画の顔各部の高さ、頬にかかる長い横髪、顎の外縁を調整した。骨格・骨長・待機姿勢・リグ・動作データ・原画・Cubism編集ファイルは変更していない。Editor・Viewerの実機検査は含まない。

## 顔の左右往復

[検査報告書](diagnosis.md) ／ [前版との比較](turn-compare.mp4) ／ [原画との比較](faces.mp4) ／ [工程別](stages.mp4) ／ [短い横髪](locks.png)

1. 表情を維持し、眉・目・鼻・口を共通の基準で最大4px上げ、正面に戻る区間は補正を緩めた。8時刻48枠の縦位置の平均絶対差は5.25→3.56px。髪を重ねる前のF0・48・96の顔の一致と顎下端y314を維持。
2. 長い横髪の頬にかかる部分だけを内側に寄せた。毛束間は塗りつぶしていない。顔全体の肌色IoUは63.68→65.24%。F23では頬の遮蔽が強くなった。
3. 首の外側で顎線の下に残る肌色を除き、首と襟の輪郭を維持。外縁の露出候補は延べ1,797→39画素。首を含む二重線候補は残る。

[位置合わせ](bindings.csv)と[裏面検査](surface.csv)はv12と全511コマ一致。制服裏面の表示は0画素。ほかの5動作は描画時の検査値を維持。動画の版表示と圧縮による画素差はあり得る。左右往復の上半身の隣接輝度差はF91→92が最大で1.169→1.170。[動画と原画の輪郭](outline.csv)は同時刻の全身85枚で平均IoUが両版とも約65.25%、上半身11枚は85.73→85.72%。同時刻の原画がない部分は厳密な一致を評価できない。

## 原画との比較

[比較用原画v6](../trio-key-art-v6/README.md)の正面96組。各組の左が原画、右がv13。全身85枚は見かけの高さをそろえ、上半身11枚は画角内だけを比較した。

[01](pairs1.png) ・ [02](pairs2.png) ・ [03](pairs3.png) ・ [04](pairs4.png) ・ [05](pairs5.png) ・ [06](pairs6.png)

- [全511コマ](matches.csv) ／ [平均絶対差](summary.csv)。[制服原画v11](../uniform-imagegen-v11/README.md)と足元基準で寸法を照合。原画が同時刻にある96コマと、最寄りの原画を参照した415コマを frameOffset で区別した。
- [寸法変化](steps.csv) ／ [映像と重なり](transitions.csv) は動作の切り替わりを除く505区間。[原画間の変化](reference-steps.csv)は同一動作内の90区間。全コマの数値検査と代表区間の目視を併用。

## 再現

v12の作業環境を複製し、本版のJavaをコンパイルする。Render、movement.py、rim.py、Cheek、range_check.py、JoinTest、Measure、Stages、deformation.py、Align、spacing.py、Features、metrics.py、film.py、stats.py、verify.py、compare.py、retain.py、Detail、Panels、Chart、Before、CompareTurn、Focus、Pairs、audit.py、Outline の順で実行。movement.py、rim.py、film.py、Detail、JoinTest、Measure、Panels、Stages、deformation.py 以外には development のパスを指定する。v12の制作作業資料（Trio12のjaw.bin、turn-*.png、boxes.csvを含む）と制服確認版v3の ref.gz が必要。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[出典](https://github.com/tyamada/nagi-live2d)・[CC BY 4.0](../../LICENSE.md)。同作品のモデルと描画処理を使用し、顔の投影と髪の重なりを調整。OpenAI ImageGen由来の原画を比較用に掲載。
