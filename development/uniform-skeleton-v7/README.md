# 瀬尾凪　制服の3D骨格 v7

[立ち絵8方向](overview.png) ／ [3D線モデル](uniform.obj) ／ [座標](nodes.csv) ／ [親子関係・骨長・幅・厚み](bones.csv) ／ [待機原画v45](../uniform-model-v45/README.md)

待機姿勢の原画に合わせるための開発版。v45の32枚と立ち絵8枚、v45で画像に付けた関節ガイドと断面の測定値を使用した。[v6](../uniform-skeleton-v6/README.md)の骨長を保ち、共通姿勢と原画別の関節角度を分離した。単位は正面原画の画素相当。実寸と動作は未検証。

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

[共通姿勢](fixed-overview.png) ／ [右手首だけ補正](wrist-overview.png) ／ [補正値](wrist.csv) ／ [v6と同じ投影条件](camera.csv)

1. [左側面](wrist/left90.png)と[右前45度](wrist/right45.png)の右手。肩・肘・手首と下肢の各骨を長さ一定で向きだけ調整。共通姿勢の中心差は20.475→19.784、18.356→17.674px。左右側面の右手の原画中心を腰基準に逆投影すると、奥行き・高さは左側面(19.232,220.068)、右側面(-7.805,233.624)。中心間30.245に対し許容半径の和は25.981。現投影で共通の一点を両円に入れることはできない。そこで左側面11.404度、右前45度8.836度の手首回転を別に保持。補正後9.492、9.782px。wrist.csvのxyzが補正後の座標。
2. 同じ原画位置合わせで共通姿勢の160点平均7.851→7.775px。接続円内158点を維持。手首補正時は160点、平均7.733→7.662px。素体内は両方160点。個別の増減は比較表を参照。
3. [左後ろ45度](fixed/left135.png)の足先。共通姿勢の本人右11.305→11.036、左10.691→9.618px。[旧投影](prior.csv)は20.222、15.167pxで範囲外。左後ろ用にかかと・靴底・足首を固定した[前足部の回転](ankle.csv)を別保存。右7.259度、左3.978度で[位置合わせあり](ankle-fixed.png)0.824、4.267px、[なし](ankle-raw.png)9.997、9.987px。CSVの誤差は各行の所属する足の足先中心に対する値。靴の甲と底の間の変形はメッシュ実装時に要検証。

上表と32枚の単品図は従来の方向別調整姿勢（平均5.97px）を維持。新しい共通姿勢、手首補正、前足部の補正は別図。方向別のカフス投影長平均35.10px、右前本人右37.89px、靴底高さ14点の平均絶対差0.58px。[腰帯の面](waist.obj)と[断面](shell.csv)を維持。[奥行き](cloth-depth.csv)は腕の後ろ362、奥側880、手前の着色域806、手前の不一致0。隠れた部分は推定。

肘幅の最大差12.03px。斜め後ろのふくらはぎの測定幅は左右同値の130・136pxで両脚が重なった可能性があり、単脚との差最大57.46pxをそのまま幅補正には使わない。

- [骨長差](lengths.csv)は149点・148本の共通姿勢と8姿勢をv6に照合。親子関係と骨長を維持。シャツの腰帯から隠れた裾までの高さは606〜746の140px。スカート幅の差は最大1.25px。上端以外の裾形状と原画は未変更。
- [断面](sections.csv) ／ [単品の外接寸法と奥行き](coverage.csv) ／ [骨と衣装の距離](projection.csv) ／ [各骨21点の通過状況](traces.csv)。素体とRGB差12超または背景から新たに覆った部分を衣装色とした。立ち絵は髪も含む不透明領域。支持骨行はシャツ図を使用。奥行き、着色域外の理由、実際の布の干渉は静止画だけでは確定できない。
- v6と同じ腰中心基準の正投影。本人左右と右後ろ45度のラベル対応は[v6の判定](right135.csv)を継承。方向別補正では正背面を固定し、他6方向は手足の水平差の94%を上限30pxで補正する方向へ回転。足の前後と手の角度も変わる。角度合わせに使った原画上の誤差であり、未観測方向の精度やモーション中の連続性を保証しない。共通姿勢はOBJとnodes.csv、各方向の姿勢はposes.csv。座標系はv6と同じ。
- JDK 25で java UniformBones.java を実行すると骨格と重ね合わせを生成。比較表2点はv6との別集計。Cubismへの実装や動作検査は未実施。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の待機原画v45と立ち絵、制服骨格v6を参照。
