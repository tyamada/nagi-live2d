# 瀬尾凪　制服の3D骨格 v6

[立ち絵8方向](overview.png) ／ [3D線モデル](uniform.obj) ／ [座標](nodes.csv) ／ [親子関係・骨長・幅・厚み](bones.csv) ／ [待機原画v45](../uniform-model-v45/README.md)

待機姿勢の原画に合わせるための開発版。v45の32枚と立ち絵8枚、v45で画像に付けた関節ガイドと断面の測定値を使用した。[v5](../uniform-skeleton-v5/README.md)の骨長を保ち、共通姿勢と原画別の関節角度を分離した。単位は正面原画の画素相当。実寸と動作は未検証。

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

[共通姿勢](fixed-overview.png) ／ [右手首だけ補正](wrist-overview.png) ／ [手首補正の座標・角度](wrist.csv) ／ [v5から固定した投影条件](camera.csv)

1. [左側面](wrist/left90.png)の右手。共通姿勢では23.062→20.475px。手首を中心に手の向きを12.031度追加回転して9.996px。奥の手の位置は原画の関節ガイドに基づく推定。
2. [右前45度](wrist/right45.png)の右手。共通姿勢では18.986→18.356px。9.006度の追加回転で9.973px。どちらも補正は右手の終点だけ。手首以外の関節を動かさず、半径13pxに3pxの余裕を取る解を探索。wrist.csvのxyzが共通姿勢を上書きする値で、角度は回転量。固定の比較図はこの補正を含まない。
3. [左後ろ45度](fixed/left135.png)の両足先。下腿と足部の向きを定長で調整。本人右12.997→11.305、左12.983→10.691px。v5と同じ原画位置合わせで境界まで1.69、2.31px。左後ろの位置合わせを外すと[旧投影](prior.csv)では20.571、16.164pxで範囲外。

v5の接続円内158点を維持。対象部位を優先したため共通姿勢の平均は7.73→7.85px。右手首2方向だけ補正した場合は160/160点、平均7.73px。上表と32枚の単品図は従来の方向別調整姿勢（平均5.97px）を保持。カフス投影長平均35.10px、右前本人右37.89px、靴底高さ14点の平均絶対差0.58px。[腰帯の面](waist.obj)と[断面](shell.csv)を維持。[奥行き](cloth-depth.csv)は腕の後ろ362、奥側880、手前の着色域806、手前の不一致0。立ち絵と単品のマスクを使用。原画の隠れた部分は推定。

肘幅の最大差12.03px。斜め後ろのふくらはぎの測定幅は左右同値の130・136pxで両脚が重なった可能性があり、単脚との差最大57.46pxをそのまま幅補正には使わない。

- [骨長差](lengths.csv)は149点・148本の共通姿勢と8姿勢をv5に照合。親子関係と骨長を維持。シャツの腰帯から隠れた裾までの高さは606〜746の140px。スカート幅の差は最大1.25px。上端以外の裾形状と原画は未変更。
- [断面](sections.csv) ／ [単品の外接寸法と奥行き](coverage.csv) ／ [骨と衣装の距離](projection.csv) ／ [各骨21点の通過状況](traces.csv)。素体とRGB差12超または背景から新たに覆った部分を衣装色とした。立ち絵は髪も含む不透明領域。支持骨行はシャツ図を使用。奥行き、着色域外の理由、実際の布の干渉は静止画だけでは確定できない。
- v5と同じ腰中心基準の正投影。本人左右と右後ろ45度のラベル対応は[v5の判定](right135.csv)を継承。方向別補正では正背面を固定し、他6方向は手足の水平差の94%を上限30pxで補正する方向へ回転。足の前後と手の角度も変わる。角度合わせに使った原画上の誤差であり、未観測方向の精度やモーション中の連続性を保証しない。共通姿勢はOBJとnodes.csv、各方向の姿勢はposes.csv。座標系はv5と同じ。
- JDK 25で java UniformBones.java を実行すると骨格と重ね合わせを生成。比較表2点はv5との別集計。Cubismへの実装や動作検査は未実施。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の待機原画v45と立ち絵、制服骨格v5を参照。
