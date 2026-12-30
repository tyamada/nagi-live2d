# 瀬尾凪　制服の3D骨格 v14

[統合した立ち絵8方向](combined-overview.png) ／ [3D線モデル](uniform.obj) ／ [座標](nodes.csv) ／ [親子関係・骨長・幅・厚み](bones.csv) ／ [待機原画v45](../uniform-model-v45/README.md)

待機姿勢の原画に合わせるための開発版。v45の32枚と立ち絵8枚、v45で画像に付けた関節ガイドと断面の測定値を使用した。[v13](../uniform-skeleton-v13/README.md)の骨長を保ち、共通姿勢と原画別の関節角度を分離した。単位は正面原画の画素相当。実寸と動作は未検証。

## v14の統合姿勢

[8方向一覧](combined-overview.png) ／ [149点の座標](combined/coordinates.csv) ／ [全160点の検査](combined/check.csv) ／ [1度刻み](combined/sweep.csv)

v13の共通骨格と投影条件を固定し、右手首と左後ろの前足部の回転を同じ姿勢に統合。角度差45度以内を対象に、正規化した距離 t に対して 1−3t²＋2t³ を回転量に掛け、球面上で補間した。位置合わせは従来の8方向のみ。中間角の検査は骨長と足の面積を対象とし、原画との一致は未検証。

|方向|立ち絵|シャツ・リボン|スカート|ソックス|靴|輪郭の重なり|靴の3D面|
|---|---|---|---|---|---|---|---|
|正面|[全身](combined/front.png)|[重ね図](combined/front-shirt.png)|[重ね図](combined/front-skirt.png)|[重ね図](combined/front-socks.png)|[重ね図](combined/front-shoes.png)|[92.3%](combined/front-shoe-diff.png)|[右](combined/front-R.obj)・[左](combined/front-L.obj)|
|左前45°|[全身](combined/left45.png)|[重ね図](combined/left45-shirt.png)|[重ね図](combined/left45-skirt.png)|[重ね図](combined/left45-socks.png)|[重ね図](combined/left45-shoes.png)|[95.2%](combined/left45-shoe-diff.png)|[右](combined/left45-R.obj)・[左](combined/left45-L.obj)|
|左側面|[全身](combined/left90.png)|[重ね図](combined/left90-shirt.png)|[重ね図](combined/left90-skirt.png)|[重ね図](combined/left90-socks.png)|[重ね図](combined/left90-shoes.png)|[96.8%](combined/left90-shoe-diff.png)|[右](combined/left90-R.obj)・[左](combined/left90-L.obj)|
|左後ろ45°|[全身](combined/left135.png)|[重ね図](combined/left135-shirt.png)|[重ね図](combined/left135-skirt.png)|[重ね図](combined/left135-socks.png)|[重ね図](combined/left135-shoes.png)|[96.6%](combined/left135-shoe-diff.png)|[右](combined/left135-R.obj)・[左](combined/left135-L.obj)|
|背面|[全身](combined/back.png)|[重ね図](combined/back-shirt.png)|[重ね図](combined/back-skirt.png)|[重ね図](combined/back-socks.png)|[重ね図](combined/back-shoes.png)|[92.0%](combined/back-shoe-diff.png)|[右](combined/back-R.obj)・[左](combined/back-L.obj)|
|右後ろ45°|[全身](combined/right135.png)|[重ね図](combined/right135-shirt.png)|[重ね図](combined/right135-skirt.png)|[重ね図](combined/right135-socks.png)|[重ね図](combined/right135-shoes.png)|[97.1%](combined/right135-shoe-diff.png)|[右](combined/right135-R.obj)・[左](combined/right135-L.obj)|
|右側面|[全身](combined/right90.png)|[重ね図](combined/right90-shirt.png)|[重ね図](combined/right90-skirt.png)|[重ね図](combined/right90-socks.png)|[重ね図](combined/right90-shoes.png)|[96.0%](combined/right90-shoe-diff.png)|[右](combined/right90-R.obj)・[左](combined/right90-L.obj)|
|右前45°|[全身](combined/right45.png)|[重ね図](combined/right45-shirt.png)|[重ね図](combined/right45-skirt.png)|[重ね図](combined/right45-socks.png)|[重ね図](combined/right45-shoes.png)|[95.2%](combined/right45-shoe-diff.png)|[右](combined/right45-R.obj)・[左](combined/right45-L.obj)|


右手の共通位置は左右側面の許容円が交わらない。腰基準に逆投影した中心間は30.245px、半径の和は25.981px。共通姿勢158/160点、平均7.775pxを維持。右手首を左側面11.40度、右前45度8.84度回し、中心差9.49・9.78px。左後ろ45度では靴底とかかとを固定し前足部を右7.26度、左3.98度回した。足先差は右0.82、左4.27px。統合後は160/160点、平均7.564px。0〜360度で隣接する補正角の最大差は手0.381度未満、足0.242度未満。

## 靴の修正と再検査

[靴の比較図](shoes14.png)は左がv13、右がv14。薄灰は両方、橙はモデルのみ、青緑は待機原画v45のみ。[重なり率](combined/shoes.csv)は両靴の投影と単品原画の共通面積を和集合で割った値。8方向単純平均94.90%→95.15%。不一致画素は差分画像の左上を原点に右・下端を含めない矩形で集計。周囲の輪郭も含む。

|部位|x、y範囲|不一致画素 v13→v14|両靴の重なり率 v13→v14|
|---|---|---:|---:|
|左側面のかかと|265–360、65–150|75→53|96.64→96.84%|
|左後ろ45度の履き口上端|125–300、40–85|406→284|95.86→96.62%|
|右後ろ45度の履き口上端|125–300、40–85|336→191|96.08→97.10%|
|右後ろ45度のつま先|285–360、100–165|103→77|96.08→97.10%|

骨格・投影はv13のまま。左側面は高さ別にかかとの奥行きを調整。履き口は足首基準で左右の縁の高さを変え、右後ろはつま先の上面を持ち上げ先端を内側に寄せた。方向間は補間。正面・背面・右側面・左右斜め前の10個のOBJ、全方向の靴底側の頂点はv13と一致。v13の測定範囲で斜め後ろの谷は左102→87、右119→74、右後ろの甲から先は188→152画素。v12の範囲で左側面の履き口75→69、左後ろの甲74→74、右後ろのかかと58→58。左側面のかかと下部、左後ろの履き口外端、右後ろのつま先と底の境界に細い差が残る。

[位相検査](topology.csv)で各1058頂点・2112三角形、16個の開いた辺と隣接辺の向きの矛盾は0。[自己交差検査](combined/intersections.csv)は各足を別々に、奥行きが単調に並ぶ断面の同一区間と隣接区間で、頂点を共有しない三角形を分離軸で検査。0〜360度の722件で交差0。最小面積1.986平方px相当。足同士の干渉、頂点を共有する面同士、1度未満の変化、Cubism上の変形は未検証。

## 比較用に維持したv13の方向別姿勢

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

## 旧版から維持した補正の記録

[関節比較](comparison.csv) ／ [共通姿勢の投影](master_projection.csv) ／ [方向別座標](poses.csv) ／ [接続](connections.csv)

[共通姿勢](fixed-overview.png) ／ [右手首だけ補正](wrist-overview.png) ／ [補正値](wrist.csv) ／ [v13と同じ投影条件](camera.csv)

1. [左側面](wrist/left90.png)と[右前45度](wrist/right45.png)の右手。肩・肘・手首と下肢の各骨を長さ一定で向きだけ調整。共通姿勢の中心差は20.475→19.784、18.356→17.674px。左右側面の右手の原画中心を腰基準に逆投影すると、奥行き・高さは左側面(19.232,220.068)、右側面(-7.805,233.624)。中心間30.245に対し許容半径の和は25.981。現投影で共通の一点を両円に入れることはできない。そこで左側面11.404度、右前45度8.836度の手首回転を別に保持。補正後9.492、9.782px。wrist.csvのxyzが補正後の座標。
2. 同じ原画位置合わせで共通姿勢の160点平均7.851→7.775px。接続円内158点を維持。手首補正時は160点、平均7.733→7.662px。素体内は両方160点。個別の増減は比較表を参照。
3. [左後ろ45度](fixed/left135.png)の足先。共通姿勢の本人右11.305→11.036、左10.691→9.618px。[旧投影](prior.csv)は20.222、15.167pxで範囲外。左後ろ用にかかと・靴底・足首を固定した[前足部の回転](ankle.csv)を別保存。右7.259度、左3.978度で[位置合わせあり](ankle-fixed.png)0.824、4.267px、[なし](ankle-raw.png)9.997、9.987px。CSVの誤差は各行の所属する足の足先中心に対する値。靴の甲と底の間の変形はメッシュ実装時に要検証。

上表と32枚の単品図は従来の方向別調整姿勢（平均5.97px）を維持。新しい共通姿勢、手首補正、前足部の補正は別図。方向別のカフス投影長平均35.10px、右前本人右37.89px、靴底高さ14点の平均絶対差0.58px。[腰帯の面](waist.obj)と[断面](shell.csv)を維持。[奥行き](cloth-depth.csv)は腕の後ろ362、奥側880、手前の着色域806、手前の不一致0。隠れた部分は推定。

肘幅の最大差12.03px。斜め後ろのふくらはぎの測定幅は左右同値の130・136pxで両脚が重なった可能性があり、単脚との差最大57.46pxをそのまま幅補正には使わない。

- [骨長差](lengths.csv)は149点・148本の共通姿勢と8姿勢をv13に照合。親子関係と骨長を維持。シャツの腰帯から隠れた裾までの高さは606〜746の140px。スカート幅の差は最大1.25px。上端以外の裾形状と原画は未変更。
- [断面](sections.csv) ／ [単品の外接寸法と奥行き](coverage.csv) ／ [骨と衣装の距離](projection.csv) ／ [各骨21点の通過状況](traces.csv)。素体とRGB差12超または背景から新たに覆った部分を衣装色とした。立ち絵は髪も含む不透明領域。支持骨行はシャツ図を使用。奥行き、着色域外の理由、実際の布の干渉は静止画だけでは確定できない。
- v13と同じ腰中心基準の正投影。本人左右と右後ろ45度のラベル対応は[v13の判定](right135.csv)を継承。方向別補正では正背面を固定し、他6方向は手足の水平差の94%を上限30pxで補正する方向へ回転。足の前後と手の角度も変わる。角度合わせに使った原画上の誤差であり、未観測方向の精度やモーション中の連続性を保証しない。共通姿勢はOBJとnodes.csv、各方向の姿勢はposes.csv。座標系はv13と同じ。
- JDK 25で java UniformBones.java を実行すると骨格と重ね合わせを生成。比較表2点はv13との別集計。Cubismへの実装や動作検査は未実施。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の待機原画v45と立ち絵、制服骨格v13を参照。
