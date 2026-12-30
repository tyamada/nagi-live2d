# 瀬尾凪　制服モデル待機原画 v44

[制作計画](plan-v1.md) ／ [確認画面](gallery.html) ／ [正面](front.png) ／ [全32枚](turn.png) ／ [関節あり](turn-joints.png) ／ [裾の重なり](hem.png)

髪なしの[半袖・パンツ姿の正面原画](../base-body-v1/front-v1/idle.png)と[7方向の原画](../base-body-v1/idle-v1/)を下絵にした。立ち絵の長袖シャツ、胸元のリボン、腰帯とプリーツ、膝下ソックス、ローファーを参照。[v43の検査](../uniform-model-v43/README.md)を基に右前45度の本人右カフス上端の縫い目を調整。旧骨格・リグ・分割パーツは不使用。方向名は画面の向き、左右の部位名は本人基準。

|方向|立ち絵|シャツ＋リボン|スカート|ソックス|靴|裾の確認|シャツ透過|関節|
|---|---|---|---|---|---|---|---|---|
|正面|[参照](../nagi-fullbody-new-art-v3/art/idle.png)|[PNG](art/front/shirt.png)|[PNG](art/front/skirt.png)|[PNG](art/front/socks.png)|[PNG](art/front/shoes.png)|[PNG](waist/front.png)|[PNG](shirt-layer/front.png)|[PNG](joints/front.png)|
|左前45°|[参照](../fullbody-rebuild-v1/artwork/N0278/v4/idle-left45.png)|[PNG](art/left45/shirt.png)|[PNG](art/left45/skirt.png)|[PNG](art/left45/socks.png)|[PNG](art/left45/shoes.png)|[PNG](waist/left45.png)|[PNG](shirt-layer/left45.png)|[PNG](joints/left45.png)|
|左側面|[参照](../fullbody-rebuild-v1/artwork/N0278/v5/idle-left90.png)|[PNG](art/left90/shirt.png)|[PNG](art/left90/skirt.png)|[PNG](art/left90/socks.png)|[PNG](art/left90/shoes.png)|[PNG](waist/left90.png)|[PNG](shirt-layer/left90.png)|[PNG](joints/left90.png)|
|左後ろ45°|[参照](../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-left.png)|[PNG](art/left135/shirt.png)|[PNG](art/left135/skirt.png)|[PNG](art/left135/socks.png)|[PNG](art/left135/shoes.png)|[PNG](waist/left135.png)|[PNG](shirt-layer/left135.png)|[PNG](joints/left135.png)|
|背面|[参照](../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back.png)|[PNG](art/back/shirt.png)|[PNG](art/back/skirt.png)|[PNG](art/back/socks.png)|[PNG](art/back/shoes.png)|[PNG](waist/back.png)|[PNG](shirt-layer/back.png)|[PNG](joints/back.png)|
|右後ろ45°|[参照](../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-right.png)|[PNG](art/right135/shirt.png)|[PNG](art/right135/skirt.png)|[PNG](art/right135/socks.png)|[PNG](art/right135/shoes.png)|[PNG](waist/right135.png)|[PNG](shirt-layer/right135.png)|[PNG](joints/right135.png)|
|右側面|[参照](../fullbody-rebuild-v1/artwork/N0278/v5/idle-right90.png)|[PNG](art/right90/shirt.png)|[PNG](art/right90/skirt.png)|[PNG](art/right90/socks.png)|[PNG](art/right90/shoes.png)|[PNG](waist/right90.png)|[PNG](shirt-layer/right90.png)|[PNG](joints/right90.png)|
|右前45°|[参照](../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png)|[PNG](art/right45/shirt.png)|[PNG](art/right45/skirt.png)|[PNG](art/right45/socks.png)|[PNG](art/right45/shoes.png)|[PNG](waist/right45.png)|[PNG](shirt-layer/right45.png)|[PNG](joints/right45.png)|

## v44 の修正と再検査

[カフス比較](audit-v44/cuff44.png)は左から立ち絵、v43、投影素体、v44。立ち絵の暗い縫い目に合わせてカフス上端を緩い弧に変更した。右前45度のシャツ層の不透明度は全画素でv43と同一。素体投影8方向と関節160点の位置・半径・被覆率も不変。

y783で従来の4pxは立ち絵の明色端x333と制服の不透明度185超の端x329の差。この異なる基準の差はv44でも4px。外周を削らず、[同一条件の比較](audit-v44/edge44.csv)で外周と縫い目の内側を別々に検証した。外周は不透明度127超、塗りは不透明度185超かつ青成分143以上。色分けの異なる2枚の明るさの近似であり、縫い目の全形状の一致は意味しない。原画フォルダーから java audit-v44/Edge44.java で再測定できる。

|y783の左端|立ち絵|v43|v44|
|---|---:|---:|---:|
|外周|328|328|328|
|塗り|333|330|333|

y780〜807の外周の平均絶対差は0.61pxのまま。塗りの平均絶対差は1.14→0.96px、最大は3→2px。上端を下げ、下端とボタンを固定したため、カフスの見える丈は立ち絵より短い。y760の袖端はx324で一致。手首中心との横差0px、y790の幅39pxを維持。奥行きと髪の下の縫い目は推定。

身頃は腰帯上端から下が全方向でv43と画素一致。腰帯上端から裾まで140px、裾の露出0画素。[肩・袖の露出候補](audit-v44/cover44.txt)は元の素体で正面488、背面924画素、他6方向0画素。[着用時の検査](audit-v44/layer-check.txt)ではy390〜609の未被覆は全方向0画素。素体α>185、衣装α<128でx220〜779、y390〜609の未被覆とy610〜袖口手前の肌色候補を集計。似た色でも不透明な衣装は除外。

[髪と制服の比較](audit-v44/separated.png)の青は暗い髪、橙は明るいシャツの外縁候補、緑はシャツ全体、紫は側面の独立した袖。[高さ別](audit-v44/separated.csv) ／ [袖の比較](audit-v44/separation-summary.csv)。側面以外はy480〜700の221段で斜め後ろは向いた側、それ以外は両端。色分離はリボンや肌、影を含み得る。髪に隠れた輪郭は推定。

[側面v43](audit-v44/side43.csv)と[側面v44](audit-v44/side44.csv)は方向、y、左端、右端。Side.javaを各版Uniform.javaのclass Uniform直前に連結して先頭のSideを実行。audit-v44 から java Separate.java ../.. . で比較図を再作成できる。

左右斜め後ろで手を含む幅はy841で302・299px。靴底は手前1529、奥1523で両靴の重なりは左2,481、右5,469画素を維持。重なりは各層の不透明度185超で集計。

[正面](audit-v44/front.png) ／ [左前](audit-v44/left45.png) ／ [左側面](audit-v44/left90.png) ／ [左後ろ](audit-v44/left135.png) ／ [背面](audit-v44/back.png) ／ [右後ろ](audit-v44/right135.png) ／ [右側面](audit-v44/right90.png) ／ [右前](audit-v44/right45.png)

各高さの左右外幅を立ち絵／v43／v44の順にpxで示す。髪や左右の空間も含む外幅なので、片袖や片脚の太さと区別する。

|方向|袖付近 y761|ソックス y1250|靴 y1508|
|---|---:|---:|---:|
|正面|389/404/404|185/208/208|173/198/198|
|左前|338/337/337|176/176/176|221/217/217|
|左側面|217/167/167|76/81/81|166/166/166|
|左後ろ|278/281/281|130/130/130|188/187/187|
|背面|388/404/404|183/223/223|169/198/198|
|右後ろ|280/279/279|134/136/136|184/184/184|
|右側面|213/162/162|76/81/81|166/173/173|
|右前|335/337/337|182/182/182|223/226/226|

関節中心160点が表示素体内。肩・肘・手首48点がシャツ内、足首16点がソックス内、足先16点が靴・ソックス内。袖口の横差は可視14か所の測定断面で0px。足の肌色検査帯で完全透明0、左側面のソックスの縁に半透明2画素。身頃8枚はv43と同一。腰中心の帯上端606、裾746、差140px。腕を除く腰中心±130、y640〜763の136,841画素でスカート外0。スカートの高さ298、正背幅312、側面245〜246、斜め285〜286pxも維持。

[32枚の位置・長さ・幅](audit-v44/parts-comparison.csv) ／ [関節160点](audit-v44/checks-comparison.csv) ／ [断面](audit-v44/sections-comparison.csv) ／ [腰帯・裾](audit-v44/hem-comparison.csv) ／ [重なり](audit-v44/overlap.csv) ／ [高さ別輪郭](audit-v44/contours.csv) ／ [足元の被覆](audit-v44/coverage.csv)

[測定基準](../uniform-model-v1/audit-v1/README.md)を継承。右前45度のシャツ1枚を更新。他31枚はv43と同一。全32枚ともy906以降は同一。側面の完全に隠れた袖口は測定対象外。断面の一致は輪郭全体の一致を保証しない。足の肌色帯は不透明度ゼロの箇所なし。左後ろの靴の差分候補1画素（x474、y1474）は下絵 #F4C8B8 に対し、靴単独と合成後がともに #EEC2C0、アルファ255。最大色差8以内のため候補に含まれたが、素体の露出はない。奥行きは静止画の前後関係から推定。JDK 25で audit-v44 内から java Audit.java、原画フォルダーから java audit-v44/Verify.java で測定。

## 側面の台襟

[拡大比較](audit-v44/sideInspect44.png) ／ [測定結果](audit-v44/collar-check.txt)。上段はv43、下段はv44。素体の不透明度が185を超え、制服が128未満の画素を着用時の下絵で集計。左はx516〜577、右はx397〜458。

|範囲|左側面 v43 → v44|右側面 v43 → v44|
|---|---:|---:|
|前回 y379〜389|0 → 0|0 → 0|
|拡張 y335〜398|0 → 0|0 → 0|

両区間には重複がある。拡張範囲の画素数は下絵の輪郭線を含む。肌色の非表示候補とy500未満の襟周辺の検査枠外でのシャツの画素変化は左右とも0。原画フォルダーから java audit-v44/RearCollar44.java .. で再測定できる。

## 原画の読み方

- 長袖シャツの身頃・袖・カフスは本人右が青系、左が赤系。後ろ身頃は藤色。前立てとボタン、淡黄の襟、黄の結び目、青緑と桃の輪、紫と黄緑の垂れを分けた。シャツの裾は腰帯を越えて骨盤まで伸ばした。裾比較図の上段が単独、下段がスカート着用時。透過素材には素体を含めない。
- 腰帯は紺紫。プリーツは16色を周方向に割り当て、方向ごとに2面ずつずらした。ソックスは履き口・脚・足・つま先、靴は甲・踵・つま先・金色のベルト・濃紺の底を識別する。背面や側面の不可視部は省略し、立ち絵の髪に隠れた背中の縫製などは推定した。
- [関節座標](joints.csv)は全身原画から新規に目測した頭、首、胸、腰、左右の肩、肘、手首、手、股、膝、足首、足先の20点。左上が原点で単位はpx。中心点、接続域の円、中心を結ぶ線を別画像で用意。青が本人右、赤が本人左、黄が体軸。破線は奥側の推定。円は接続の目安。指関節や立体骨格の確定は別工程。
- 確認画面はフォルダーごと保存し、ローカルで開く。全32枚とガイドは992×1586。全方向の配色、袖と腕、裾の重なり、足元を一覧で目視確認。下絵の輪郭に残る微小な色や、斜め方向の袖・靴の局所的な合いは今後の精査対象。動作、物理的な干渉、Cubismへの接続は未検査。
- JDK 25で Uniform.java に引数8を渡し、その後 Sheet.java で一覧を作成。個別の衣装図は原画資料であり、リグ用の分割済みデータとは区別する。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。参照は上記の同作品の原画。
