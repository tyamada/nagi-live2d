# 瀬尾凪　制服の3D骨格 v2

[立ち絵8方向](overview.png) ／ [3D線モデル](uniform.obj) ／ [座標](nodes.csv) ／ [親子関係・骨長・幅・厚み](bones.csv) ／ [待機原画v45](../uniform-model-v45/README.md)

待機姿勢の原画に合わせるための開発版。v45の32枚と立ち絵8枚、v45で画像に付けた関節ガイドと断面の測定値を使用した。[v1](../uniform-skeleton-v1/README.md)の骨長を保ち、共通姿勢と原画別の関節角度を分離した。単位は正面原画の画素相当。実寸と動作は未検証。

## 骨の重ね合わせ

「固定」は共通姿勢の回転のみ。「調整」と単品図・以下の数値には方向別の関節角度補正を含む。灰は接続用の支持骨、青はシャツとリボン、紫はスカート、緑はソックス、橙は靴。腰より奥の終点へ向かう線は破線。紫の周方向の線は断面の目安。単品図の黄土色の円が原画の接続範囲、赤い円は中心が範囲外。隠れた骨も表示している。平均差は各方向20点の平面距離、単位はpx。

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

|検査|v1|v2 共通姿勢|v2 方向別補正後|
|---|---:|---:|---:|
|接続円内|144|146|160|
|素体内|157|158|160|
|平均位置差 px|8.20|8.16|5.97|

[固定時の誤差](fixed.csv) ／ [共通骨格の投影](master_projection.csv) ／ [補正後の3D座標](poses.csv) ／ [全関節の比較](comparison.csv) ／ [補正後の接続判定](connections.csv)

1. 足首と足先。膝から足首までと足の向きを別に調整。斜め後ろは足先の原画座標を拘束し、足首からの距離が一定になる奥側の深さを選択。足先のゼロ誤差はこの拘束による。両足首と足先32点の平均差は10.08→4.93px。靴先の制御点は16点とも着色域内。靴底先端は11/16点で、最も離れた点は5px。共通姿勢の右後ろ45度は右足首28.68px、右足先33.74pxの差が残り、両点とも素体外。
2. 手首とカフス。肘を支点に前腕と袖を同じ回転で動かし、手の向きを独立に補正。手と手首32点の平均差は11.02→5.01px。カフス上端は14→16点が可視色内。下端の軸は手の甲に入り、可視色内は1/16点、最長20px離れる。右前の本人右カフスの骨長39px、投影長37.89px。縦の見かけの丈とは区別する。
3. 腰帯とプリーツ。16列の腰帯から上段を内側へ寄せ、腰・ヒップ・裾を固定して球面の交線上で接続。上段の可視色内は98→113/128点。腰帯は84/128点。両段計256点中、可視色内197、腕の遮蔽候補16、奥側24、残り19は要確認。[分類表](belt.csv)は両腕のうち手前側の肘から水平45px以内で素体に重なる領域などから推定。前後の布が重なるため色だけでは個別のひだの露出を確定できない。

## 測定条件と限界

- [骨長差](lengths.csv)は149点・148本の共通姿勢と8姿勢をv1に照合。親子関係と骨長を維持。シャツの腰帯から隠れた裾までの高さは606〜746の140px。スカート幅の差は最大1.25px。上端以外の裾形状と原画は未変更。
- [断面](sections.csv) ／ [単品の外接寸法と奥行き](coverage.csv) ／ [骨と衣装の距離](projection.csv) ／ [各骨21点の通過状況](traces.csv)。素体とRGB差12超または背景から新たに覆った部分を衣装色とした。立ち絵は髪も含む不透明領域。支持骨行はシャツ図を使用。奥行き、着色域外の理由、実際の布の干渉は静止画だけでは確定できない。
- v1と同じ腰中心基準の正投影。本人左右と右後ろ45度のラベル対応は[v1の判定](right135.csv)を継承。方向別補正では正背面を固定し、他6方向は手足の水平差の94%を上限30pxで補正する方向へ回転。足の前後と手の角度も変わる。角度合わせに使った原画上の誤差であり、未観測方向の精度やモーション中の連続性を保証しない。共通姿勢はOBJとnodes.csv、各方向の姿勢はposes.csv。座標系はv1と同じ。
- JDK 25で java UniformBones.java を実行すると骨格と重ね合わせを生成。比較表2点はv1との別集計。Cubismへの実装や動作検査は未実施。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の待機原画v45と立ち絵、制服骨格v1を参照。
