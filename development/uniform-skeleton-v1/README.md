# 瀬尾凪　制服の3D骨格 v1

[立ち絵8方向](overview.png) ／ [3D線モデル](uniform.obj) ／ [座標](nodes.csv) ／ [親子関係・骨長・幅・厚み](bones.csv) ／ [待機原画v45](../uniform-model-v45/README.md)

待機姿勢の原画に合わせるための開発版。v45の32枚と立ち絵8枚、v45で画像に付けた関節ガイドと断面の測定値を使用した。旧ボーン、リグ、パーツは読み込んでいない。単位は正面原画の画素相当。実寸と動作は未検証。

## 骨の重ね合わせ

灰は接続用の支持骨、青はシャツとリボン、紫はスカート、緑はソックス、橙は靴。腰より奥の終点へ向かう線は破線。紫の周方向の線は断面の目安。単品図の黄土色の円が原画の接続範囲、赤い円は中心が範囲外。隠れた骨も表示している。全160点中、接続円内144点、素体内157点、平均距離8.20px。平均差は各方向20点の平面距離、単位はpx。

|方向|立ち絵|シャツ|スカート|ソックス|靴|接続円内|素体内|平均差|
|---|---|---|---|---|---|---:|---:|---:|
|正面|[全体](standing/front.png)|[襟](overlay/front-shirt.png)|[帯](overlay/front-skirt.png)|[脚](overlay/front-socks.png)|[足](overlay/front-shoes.png)|20|20|2.43|
|左前45°|[全体](standing/left45.png)|[襟](overlay/left45-shirt.png)|[帯](overlay/left45-skirt.png)|[脚](overlay/left45-socks.png)|[足](overlay/left45-shoes.png)|18|20|9.17|
|左側面|[全体](standing/left90.png)|[襟](overlay/left90-shirt.png)|[帯](overlay/left90-skirt.png)|[脚](overlay/left90-socks.png)|[足](overlay/left90-shoes.png)|18|20|10.89|
|左後ろ45°|[全体](standing/left135.png)|[襟](overlay/left135-shirt.png)|[帯](overlay/left135-skirt.png)|[脚](overlay/left135-socks.png)|[足](overlay/left135-shoes.png)|17|19|10.38|
|背面|[全体](standing/back.png)|[襟](overlay/back-shirt.png)|[帯](overlay/back-skirt.png)|[脚](overlay/back-socks.png)|[足](overlay/back-shoes.png)|20|20|2.20|
|右後ろ45°|[全体](standing/right135.png)|[襟](overlay/right135-shirt.png)|[帯](overlay/right135-skirt.png)|[脚](overlay/right135-socks.png)|[足](overlay/right135-shoes.png)|16|18|12.91|
|右側面|[全体](standing/right90.png)|[襟](overlay/right90-shirt.png)|[帯](overlay/right90-skirt.png)|[脚](overlay/right90-socks.png)|[足](overlay/right90-shoes.png)|18|20|7.82|
|右前45°|[全体](standing/right45.png)|[襟](overlay/right45-shirt.png)|[帯](overlay/right45-skirt.png)|[脚](overlay/right45-socks.png)|[足](overlay/right45-shoes.png)|17|20|9.80|

## 設計と検査

- 腰を根とする149点・148本。支持19本、シャツとリボン41本、16列のプリーツ64本、ソックス10本、靴14本。肩・膝・足首から各衣装へ分岐し、袖と肘、履き口と膝下、靴と足首をつないだ。衣装と支持骨が同じ位置を通る箇所もある。全点が根につながり、循環と長さゼロの骨はない。
- xは正面画面の右、yは下、zは人物の前。腰中心が (0,628,0)。OBJは上向きが正で、yを1525から引いた。OBJの線要素は形状確認用。編集用の階層はCSVに保存。各骨の長さは親子の座標間の直線距離。幅と厚みは設計値。支持骨の0は未設定。
- 各方向の腰帯中心を水平原点とし、正面から左回りに45度ずつ正投影。水平位置は x cosθ − z sinθ、奥行きは x sinθ + z cosθ。身体系20点は8方向の水平位置から重み付き最小二乗でxとzを求め、高さは加重平均。正背面2.5、その他1、奥側0.45倍、対応が不確かな右後ろはさらに0.65倍。襟、胸元の輪・垂れ、身頃、裾、足部には正面・側面の見え方から個別に幅と奥行きを与えた。独立した実測3Dデータはない。
- [骨ごとの8方向検査](projection.csv)で全1,184件の投影長と奥行き差から3D長を戻した。最大差は1×10⁻¹²px未満。同一骨格の回転検証であり、原画から推定した骨長の正確さは保証しない。支持骨行の衣装判定はシャツ図を使用。
- [断面検査](sections.csv)でスカート外幅の差は最大1.25px。腰帯上端606から隠れたシャツ裾746まで140px。右前の本人右カフスは骨長39pxで、投影長37.96px。v45の中央の縦丈39pxとは測定方向が違う。靴底の高さは最大7px差。左右が重なるふくらはぎの断面幅には奥側を含む。
- [32枚の可視範囲](coverage.csv)は素体投影とのRGB最大差が12超または背景からの新規被覆を採用。髪のない単品図と立ち絵を別々に照合した。[各骨21点の通過検査](traces.csv)の standing は髪や肌も含む人物の不透明領域。単品の可視色との不一致には腕の裏の腰帯、奥側の靴、内側の骨、自然な隙間も含む。重なりは投影上の前後関係で、布の衝突や隠れた縫製の断定はできない。
- [素体との接続](connections.csv)はガイド中心からの距離と半径、投影素体の不透明度を別に検査。右後ろ45度の四肢はv45の左右表示をそのまま当てると大きく交差したため、この方向のみ対応を反転した。[16点の比較](right135.csv)で同じ骨格への平均差は149.51→14.56px。本人右が手前という推定。原画とガイドは変更していない。

## 次に確認する箇所

1. 右後ろ45度は本人右の足首28.68px、足先34.28px、左後ろ45度は本人左の足先20.25pxの差があり、この3点は素体の輪郭外。足の前後関係と接地位置を優先して見直す。
2. 左側面の奥の手と手首、斜め前の手首で接続円を外れる。カフスの中心と手の甲の奥行きを別々に確認する。
3. 左後ろ45度の腰帯からプリーツ上部で腕の遮蔽と骨のずれを切り分ける。側面のプリーツは正面・背面の列が重なるため、隠れた範囲は推定のまま。

JDK 25でこのフォルダーから java UniformBones.java を実行すると骨格・検査表・重ね合わせを生成する。Live2Dのリグ化、Cubismへの組み込み、動作確認は未実施。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。出典は上記のv45とそこに記載の同作品の立ち絵。
