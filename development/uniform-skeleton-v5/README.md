# 瀬尾凪　制服の3D骨格 v5

[立ち絵8方向](overview.png) ／ [3D線モデル](uniform.obj) ／ [座標](nodes.csv) ／ [親子関係・骨長・幅・厚み](bones.csv) ／ [待機原画v45](../uniform-model-v45/README.md)

待機姿勢の原画に合わせるための開発版。v45の32枚と立ち絵8枚、v45で画像に付けた関節ガイドと断面の測定値を使用した。[v4](../uniform-skeleton-v4/README.md)の骨長を保ち、共通姿勢と原画別の関節角度を分離した。単位は正面原画の画素相当。実寸と動作は未検証。

## 骨の重ね合わせ

「固定」は共通姿勢の投影（正背面以外は原画全体の位置合わせを含む）。「調整」と単品図・以下の数値には方向別の関節角度補正を含む。灰は接続用の支持骨、青はシャツとリボン、紫はスカート、緑はソックス、橙は靴。腰より奥の終点へ向かう線は破線。紫の周方向の線は断面の目安。単品図の黄土色の円が原画の接続範囲、赤い円は中心が範囲外。隠れた骨も表示している。平均差は各方向20点の平面距離、単位はpx。

|方向|立ち絵|シャツ|スカート|ソックス|靴|接続円内|素体内|平均差|
|---|---|---|---|---|---|---:|---:|---:|
|正面|[固定](fixed/front.png)・[調整](standing/front.png)|[襟](overlay/front-shirt.png)|[帯](overlay/front-skirt.png)|[脚](overlay/front-socks.png)|[足](overlay/front-shoes.png)|20|20|2.72|
|左前45°|[固定](fixed/left45.png)・[調整](standing/left45.png)|[襟](overlay/left45-shirt.png)|[帯](overlay/left45-skirt.png)|[脚](overlay/left45-socks.png)|[足](overlay/left45-shoes.png)|20|20|6.76|
|左側面|[固定](fixed/left90.png)・[調整](standing/left90.png)|[襟](overlay/left90-shirt.png)|[帯](overlay/left90-skirt.png)|[脚](overlay/left90-socks.png)|[足](overlay/left90-shoes.png)|20|20|7.41|
|左後ろ45°|[固定](fixed/left135.png)・[調整](standing/left135.png)|[襟](overlay/left135-shirt.png)|[帯](overlay/left135-skirt.png)|[脚](overlay/left135-socks.png)|[足](overlay/left135-shoes.png)|20|20|6.64|
|背面|[固定](fixed/back.png)・[調整](standing/back.png)|[襟](overlay/back-shirt.png)|[帯](overlay/back-skirt.png)|[脚](overlay/back-socks.png)|[足](overlay/back-shoes.png)|20|20|2.49|
|右後ろ45°|[固定](fixed/right135.png)・[調整](standing/right135.png)|[襟](overlay/right135-shirt.png)|[帯](overlay/right135-skirt.png)|[脚](overlay/right135-socks.png)|[足](overlay/right135-shoes.png)|20|20|7.53|
|右側面|[固定](fixed/right90.png)・[調整](standing/right90.png)|[襟](overlay/right90-shirt.png)|[帯](overlay/right90-skirt.png)|[脚](overlay/right90-socks.png)|[足](overlay/right90-shoes.png)|20|20|6.93|
|右前45°|[固定](fixed/right45.png)・[調整](standing/right45.png)|[襟](overlay/right45-shirt.png)|[帯](overlay/right45-skirt.png)|[脚](overlay/right45-socks.png)|[足](overlay/right45-shoes.png)|20|20|7.27|

## 修正と検証

[関節比較](comparison.csv) ／ [共通姿勢の投影](master_projection.csv) ／ [方向別座標](poses.csv) ／ [接続](connections.csv)

[共通姿勢の一覧](fixed-overview.png) ／ [v4と同じ投影での比較](prior.csv) ／ [原画ごとの位置合わせ](camera.csv) ／ [位置合わせ後](fixed.csv)

1. 共通姿勢の手首と手。肘・膝の位置と全骨長を固定し、v4の範囲内点を保ちながら四肢末端の向きを調整。v4の投影条件と初回の全体位置合わせの両方で探索後、原画ごとに全20点に共通の回転、倍率、平行移動を再計算。正背面は固定。左前・左側面・右後ろの手首はそれぞれ16.983、16.939、16.162pxで範囲内。本人の右手は左側面31.007→23.062、右前20.624→18.986pxで範囲外。
2. 左後ろの足先。本人右22.323→12.997、左21.883→12.983px。半径13pxに対する余裕が小さく、画像の丸めで判定が変わり得る。v4と同じ投影なら22.068、18.220px。全体もv4の153/160点、平均7.84pxから、骨格だけの変更で153/160点、7.92px、位置合わせ後158/160点、7.73px。素体内は各160点。単品と調整図ではv4の方向別姿勢を保持（160/160、5.97px）。カフス投影長平均35.10px、右前本人右37.89px、靴底高さ14点の平均絶対差0.58px。
3. [腰帯・プリーツ面](waist.obj)の[上下の輪郭](shell.csv)を支持骨から分離。腰帯は半径95・75、上段は102・79の楕円に収め、左後ろで袖に近い第4列付近を最大4px滑らかに調整。共通の128面を全方向で使用。スカート単品の青緑線が新しい面、紫線は従来の軸。旧[布端ガイド](surface.csv)は比較用。腕は半径33→27pxの円断面として[奥行き](cloth-depth.csv)を再計算。2,048点中、腕の後ろ362点、奥側880点、手前の着色域806点。旧差分52点はすべて着色域内。旧遮蔽候補40点は腕の後ろ29点、奥側11点。面の検査は方向別姿勢で実施。原画に合わせた標本点の結果で、隠れた布の実形状や点間の一致は未確定。

肘幅の最大差12.03px。斜め後ろのふくらはぎの測定幅は左右同値の130・136pxで両脚が重なった可能性があり、単脚との差最大57.46pxをそのまま幅補正には使わない。

- [骨長差](lengths.csv)は149点・148本の共通姿勢と8姿勢をv4に照合。親子関係と骨長を維持。シャツの腰帯から隠れた裾までの高さは606〜746の140px。スカート幅の差は最大1.25px。上端以外の裾形状と原画は未変更。
- [断面](sections.csv) ／ [単品の外接寸法と奥行き](coverage.csv) ／ [骨と衣装の距離](projection.csv) ／ [各骨21点の通過状況](traces.csv)。素体とRGB差12超または背景から新たに覆った部分を衣装色とした。立ち絵は髪も含む不透明領域。支持骨行はシャツ図を使用。奥行き、着色域外の理由、実際の布の干渉は静止画だけでは確定できない。
- v4と同じ腰中心基準の正投影。本人左右と右後ろ45度のラベル対応は[v4の判定](right135.csv)を継承。方向別補正では正背面を固定し、他6方向は手足の水平差の94%を上限30pxで補正する方向へ回転。足の前後と手の角度も変わる。角度合わせに使った原画上の誤差であり、未観測方向の精度やモーション中の連続性を保証しない。共通姿勢はOBJとnodes.csv、各方向の姿勢はposes.csv。座標系はv4と同じ。
- JDK 25で java UniformBones.java を実行すると骨格と重ね合わせを生成。比較表2点はv4との別集計。Cubismへの実装や動作検査は未実施。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の待機原画v45と立ち絵、制服骨格v4を参照。
