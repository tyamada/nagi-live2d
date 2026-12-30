# 瀬尾凪　制服の3D骨格 v3

[立ち絵8方向](overview.png) ／ [3D線モデル](uniform.obj) ／ [座標](nodes.csv) ／ [親子関係・骨長・幅・厚み](bones.csv) ／ [待機原画v45](../uniform-model-v45/README.md)

待機姿勢の原画に合わせるための開発版。v45の32枚と立ち絵8枚、v45で画像に付けた関節ガイドと断面の測定値を使用した。[v2](../uniform-skeleton-v2/README.md)の骨長を保ち、共通姿勢と原画別の関節角度を分離した。単位は正面原画の画素相当。実寸と動作は未検証。

## 骨の重ね合わせ

「固定」は共通姿勢の投影（右後ろのみ画面内の位置合わせを含む）。「調整」と単品図・以下の数値には方向別の関節角度補正を含む。灰は接続用の支持骨、青はシャツとリボン、紫はスカート、緑はソックス、橙は靴。腰より奥の終点へ向かう線は破線。紫の周方向の線は断面の目安。単品図の黄土色の円が原画の接続範囲、赤い円は中心が範囲外。隠れた骨も表示している。平均差は各方向20点の平面距離、単位はpx。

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

1. 右後ろ45度の右足首と足先。共通の脚を変えると正面などの誤差が増すため、腰を中心にこの原画への投影全体を時計回り1.24度、倍率0.983で位置合わせ。20点の距離、接続円と素体からの逸脱を基に選択。v3の28.68・33.74pxから9.91・9.75pxへ。骨自体は同じで、登録前の差は残る。共通姿勢の接続円内146→148/160、素体内158→160/160、平均8.16→7.85px。方向別姿勢は別にv3の手足の角度と投影条件を保ち、接続円・素体内各160/160、平均5.97px。
2. 方向別のカフス下端・靴底先端は親を固定し、同じ骨長の球面で着色域に入る位置を0.5px刻みで探索。移動量の小さい解を採用。着色域内は1→16/16と11→16/16。カフス骨39pxの投影は最短23.99px、右前45度本人右は37.89pxを維持。端点が入っても面全体の一致は未確定。靴底の高さ推定差は最大7.07px。
3. 腰帯・プリーツは腰・ヒップ・裾を固定し、16列の上部2点を定長で再配置。既に見えていた点を優先。着色域内は腰帯84→90、上段113→116（各128）。[表面ガイド](surface.csv)は軸と分離し、残る50点のうち10点を内側2〜14pxの布端に対応付けた（単品図の青緑）。残りは奥側11点、腕の遮蔽候補29点。側面は素体が不透明で腰中心から左右44px未満の点を遮蔽候補とした。隠れた布の形状は推定。

肘幅の最大差12.03px。斜め後ろのふくらはぎの測定幅は左右同値の130・136pxで両脚が重なった可能性があり、単脚との差最大57.46pxをそのまま幅補正には使わない。

- [骨長差](lengths.csv)は149点・148本の共通姿勢と8姿勢をv2に照合。親子関係と骨長を維持。シャツの腰帯から隠れた裾までの高さは606〜746の140px。スカート幅の差は最大1.25px。上端以外の裾形状と原画は未変更。
- [断面](sections.csv) ／ [単品の外接寸法と奥行き](coverage.csv) ／ [骨と衣装の距離](projection.csv) ／ [各骨21点の通過状況](traces.csv)。素体とRGB差12超または背景から新たに覆った部分を衣装色とした。立ち絵は髪も含む不透明領域。支持骨行はシャツ図を使用。奥行き、着色域外の理由、実際の布の干渉は静止画だけでは確定できない。
- v2と同じ腰中心基準の正投影。本人左右と右後ろ45度のラベル対応は[v2の判定](right135.csv)を継承。方向別補正では正背面を固定し、他6方向は手足の水平差の94%を上限30pxで補正する方向へ回転。足の前後と手の角度も変わる。角度合わせに使った原画上の誤差であり、未観測方向の精度やモーション中の連続性を保証しない。共通姿勢はOBJとnodes.csv、各方向の姿勢はposes.csv。座標系はv2と同じ。
- JDK 25で java UniformBones.java を実行すると骨格と重ね合わせを生成。比較表2点はv2との別集計。Cubismへの実装や動作検査は未実施。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の待機原画v45と立ち絵、制服骨格v2を参照。
