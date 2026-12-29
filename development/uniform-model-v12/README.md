# 瀬尾凪　制服モデル待機原画 v12

[制作計画](plan-v1.md) ／ [確認画面](gallery.html) ／ [正面](front.png) ／ [全32枚](turn.png) ／ [関節あり](turn-joints.png) ／ [裾の重なり](hem.png)

髪なしの[半袖・パンツ姿の正面原画](../base-body-v1/front-v1/idle.png)と[7方向の原画](../base-body-v1/idle-v1/)を下絵にした。立ち絵の長袖シャツ、胸元のリボン、腰帯とプリーツ、膝下ソックス、ローファーを参照。[v11の検査](../uniform-model-v11/README.md)を基に全方向の袖・手首付近の素体投影と衣装の輪郭を変更。旧骨格・リグ・分割パーツは不使用。方向名は画面の向き、左右の部位名は本人基準。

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

## v12 の修正と再検査

1. [髪と衣装の8方向比較](audit-v12/separated.png)で青が暗い髪、橙が明るいシャツの外縁候補、緑がv12シャツ。髪が外側に出る区間では髪を袖幅に含めない。[高さ別](audit-v12/separated.csv)のy480〜700で側面・斜め後ろは向いている側の外端、正面・背面・斜め前は両端を[比較](audit-v12/separation-summary.csv)。左前の画面右は平均絶対差2.55→1.62px、画面左は2.44→2.87px。背面の画面右は7.21→7.97px、右後ろの画面右は15.28→16.72px。露出防止を優先。側面の約31〜32pxは裾や身頃と袖の混在を含む。色による推定でリボン・影・肌やスカートも混ざり得る。髪の下の実際の縫い目は未確定。
2. 手首と前腕の下絵を局所的に整え、半径17pxの手首接続円が素体に全て収まる箇所は10→16点。側面奥は投影上の評価。全160中心点の座標を保存。正面の本人右手の円は84.3%など、手首以外は輪郭をまたぐ例あり。
3. 肩・袖の不足部分を補い、[露出候補](audit-v12/cover12.txt)を再集計。x220〜779、素体α>185、衣装α<128。y390〜609の未被覆629→0画素、y610から方向別の袖口手前までの肌色候補（赤>165、赤−青>20）1,589→0画素。素体と似た色でも不透明な衣装は除外。見える袖口14点の中心差0px。各方向で裾は腰帯上端から140px、スカート外への身頃のはみ出し0画素。

audit-v12 から java Separate.java ../.. . で輪郭と露出を再測定できる。elbow.csv と Edges.java は左前の旧検査（v10・v11）を保存。

左右斜め後ろで手を含む幅はy841で302・299px。靴底は手前1529、奥1523で両靴の重なりは左2,481、右5,469画素を維持。重なりは各層の不透明度185超で集計。

[正面](audit-v12/front.png) ／ [左前](audit-v12/left45.png) ／ [左側面](audit-v12/left90.png) ／ [左後ろ](audit-v12/left135.png) ／ [背面](audit-v12/back.png) ／ [右後ろ](audit-v12/right135.png) ／ [右側面](audit-v12/right90.png) ／ [右前](audit-v12/right45.png)

各高さの左右外幅を立ち絵／v11／v12の順にpxで示す。髪や左右の空間も含む外幅なので、片袖や片脚の太さと区別する。

|方向|袖付近 y761|ソックス y1250|靴 y1508|
|---|---:|---:|---:|
|正面|389/426/426|185/208/208|173/198/198|
|左前|338/337/337|176/176/176|221/217/217|
|左側面|217/166/167|76/81/81|166/166/166|
|左後ろ|278/281/281|130/130/130|188/187/187|
|背面|388/426/426|183/223/223|169/198/198|
|右後ろ|280/282/282|134/136/136|184/184/184|
|右側面|213/162/162|76/81/81|166/173/173|
|右前|335/348/348|182/182/182|223/226/226|

関節中心160点が表示素体内。肩・肘・手首48点がシャツ内、足首16点がソックス内、足先16点が靴・ソックス内。袖口の横差は可視14か所の測定断面で0px。足の肌色検査帯で完全透明0、左側面のソックスの縁に半透明2画素。身頃8枚はv11と同一。腰中心の帯上端606、裾746、差140px。腕を除く腰中心±130、y640〜763の136,841画素でスカート外0。スカートの高さ298、正背幅312、側面245〜246、斜め285〜286pxも維持。

[32枚の位置・長さ・幅](audit-v12/parts-comparison.csv) ／ [関節160点](audit-v12/checks-comparison.csv) ／ [断面](audit-v12/sections-comparison.csv) ／ [腰帯・裾](audit-v12/hem-comparison.csv) ／ [重なり](audit-v12/overlap.csv) ／ [高さ別輪郭](audit-v12/contours.csv) ／ [足元の被覆](audit-v12/coverage.csv)

[測定基準](../uniform-model-v1/audit-v1/README.md)を継承。素体の投影を含む29枚を更新。右後ろのシャツ以外の3枚はv11と同一。側面の完全に隠れた袖口は測定対象外。断面の一致は輪郭全体の一致を保証しない。足の肌色帯は不透明度ゼロの箇所なし。別の差分検査（sections）では左後ろ靴に下絵と同色の候補1画素が残る。奥行きは静止画の前後関係から推定。JDK 25で audit-v12 内から java Audit.java、原画フォルダーから java audit-v12/Verify.java で測定。

## 原画の読み方

- 長袖シャツの身頃・袖・カフスは本人右が青系、左が赤系。後ろ身頃は藤色。前立てとボタン、淡黄の襟、黄の結び目、青緑と桃の輪、紫と黄緑の垂れを分けた。シャツの裾は腰帯を越えて骨盤まで伸ばした。裾比較図の上段が単独、下段がスカート着用時。透過素材には素体を含めない。
- 腰帯は紺紫。プリーツは16色を周方向に割り当て、方向ごとに2面ずつずらした。ソックスは履き口・脚・足・つま先、靴は甲・踵・つま先・金色のベルト・濃紺の底を識別する。背面や側面の不可視部は省略し、立ち絵の髪に隠れた背中の縫製などは推定した。
- [関節座標](joints.csv)は全身原画から新規に目測した頭、首、胸、腰、左右の肩、肘、手首、手、股、膝、足首、足先の20点。左上が原点で単位はpx。中心点、接続域の円、中心を結ぶ線を別画像で用意。青が本人右、赤が本人左、黄が体軸。破線は奥側の推定。円は接続の目安。指関節や立体骨格の確定は別工程。
- 確認画面はフォルダーごと保存し、ローカルで開く。全32枚とガイドは992×1586。全方向の配色、袖と腕、裾の重なり、足元を一覧で目視確認。下絵の輪郭に残る微小な色や、斜め方向の袖・靴の局所的な合いは今後の精査対象。動作、物理的な干渉、Cubismへの接続は未検査。
- JDK 25で Uniform.java に引数8を渡し、その後 Sheet.java で一覧を作成。個別の衣装図は原画資料であり、リグ用の分割済みデータとは区別する。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。参照は上記の同作品の原画。
