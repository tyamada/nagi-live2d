# 瀬尾凪　制服モデル待機原画 v2

[制作計画](plan-v1.md) ／ [確認画面](gallery.html) ／ [正面](front.png) ／ [全32枚](turn.png) ／ [関節あり](turn-joints.png) ／ [裾の重なり](hem.png)

髪なしの[半袖・パンツ姿の正面原画](../base-body-v1/front-v1/idle.png)と[7方向の原画](../base-body-v1/idle-v1/)を下絵にした。立ち絵の長袖シャツ、胸元のリボン、腰帯とプリーツ、膝下ソックス、ローファーを参照。[v1の検査](../uniform-model-v1/audit-v1/README.md)を基に衣装の曲線と関節推定を変更。旧骨格・リグ・分割パーツは不使用。方向名は画面の向き、左右の部位名は本人基準。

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

## 変更と再検査

1. 斜め後ろの足先3点を素体の内側へ置き直し、甲とつま先を足の向きに沿って丸め、踵と底の高低差を調整。左後ろの画面左右の下端差は17→6px。右後ろは6→0px。画面の両半分で測った値で、個々の接地位置とは異なる。
2. 左後ろの手前の肘を素体の中心寄りへ移し、接続円の内包率65.3→100%。袖は曲線でつなぎ、斜めの肘幅を手前67、奥59〜60pxにした。カフス中心と手首の横差は最大5→3px。素体の腕の配置は固定。
3. ソックスの履き口とふくらはぎの断面を調整。正面の片脚幅は90→74px（立ち絵63）。靴とソックスに共通の足先輪郭を使用。
4. 側面の襟元でリボンの輪と垂れを別色・別形状にした。腰帯直上に布の折り返しを入れ、外側のひだを狭くした。身頃だけの透過素材を[確認画面](gallery.html)に追加。腕を除いた腰中心で帯上端606、裾746、差140pxを全方向で維持。腰中心±130、y=640〜763の136,841画素中、スカート外0。

### 方向別の再比較

数値は立ち絵／v1／v2の順。各行のリンクは立ち絵・素体・制服・ガイドの比較。左右を含む外幅をpxで測定し、腕や髪の遮蔽も含む。袖付近はy=761、脚は1250、靴は1508。スカートは腕を除き全方向で高さ298、幅は正背312、側面245〜246、斜め285〜286pxを維持。

|方向|袖付近|ソックス|靴|観察|
|---|---:|---:|---:|---|
|[正面](audit-v2/front.png)|389/443/426|185/227/208|173/198/198|足間と袖の広がりに差が残る|
|[左前](audit-v2/left45.png)|338/391/371|176/192/176|221/235/217|脚幅が一致、甲の丸みを追加|
|[左側面](audit-v2/left90.png)|217/166/166|76/90/81|166/182/166|靴幅が一致、腕は腰帯の手前|
|[左後ろ](audit-v2/left135.png)|278/402/373|130/199/190|188/227/227|足先2点が素体内。奥の靴が広く見える|
|[背面](audit-v2/back.png)|388/443/426|183/227/223|169/198/198|配色が左右反転。踵が広い|
|[右後ろ](audit-v2/right135.png)|280/375/361|134/197/189|184/229/240|足先の露出は改善。靴の外幅差は11px増加|
|[右側面](audit-v2/right90.png)|213/162/162|76/91/81|166/182/173|甲の傾きとリボンを調整|
|[右前](audit-v2/right45.png)|335/366/348|182/180/169|223/222/226|袖幅は改善。両脚の外幅は13px狭い|

[部位32件](audit-v2/parts.csv) ／ [関節160点](audit-v2/checks.csv) ／ [断面](audit-v2/sections.csv) ／ [裾](audit-v2/hem.csv) ／ [高さ別輪郭](audit-v2/contours.csv) ／ [足の被覆](audit-v2/coverage.csv)

[v1と同じ測定条件](../uniform-model-v1/audit-v1/README.md)で全32枚を比較。160点とも中心は素体内で、肩・肘・手首48点はシャツ内、足首16点はソックス内、足先16点は靴・ソックス内。接続円が全て収まるわけではなく、右側面の奥の膝79.7%、足先79.2%。遮蔽を含む投影検査。奥行きは重なりからの推定であり、3D実測は行っていない。

足の肌色候補は左後ろ23・右後ろ332からソックス各0、靴各1。靴の2点は (464,1474) と (492,1459) の踵の明色線。画像合成前の被覆を別途検査し、y=1450〜1549で完全透明0、半透明は左側面ソックス2、左後ろソックス1・靴1。別測定の再現は本フォルダーで JDK 25 の java audit-v2/Verify.java を実行。その他は audit-v2 内で java Audit.java を実行。

次は素体の姿勢を固定する範囲を決め、斜め後ろの腕・脚間隔と靴の重なり、右前の脚の外幅、側面の接続円を順に精査する。

## 原画の読み方

- 長袖シャツの身頃・袖・カフスは本人右が青系、左が赤系。後ろ身頃は藤色。前立てとボタン、淡黄の襟、黄の結び目、青緑と桃の輪、紫と黄緑の垂れを分けた。シャツの裾は腰帯を越えて骨盤まで伸ばした。裾比較図の上段が単独、下段がスカート着用時。透過素材には素体を含めない。
- 腰帯は紺紫。プリーツは16色を周方向に割り当て、方向ごとに2面ずつずらした。ソックスは履き口・脚・足・つま先、靴は甲・踵・つま先・金色のベルト・濃紺の底を識別する。背面や側面の不可視部は省略し、立ち絵の髪に隠れた背中の縫製などは推定した。
- [関節座標](joints.csv)は全身原画から新規に目測した頭、首、胸、腰、左右の肩、肘、手首、手、股、膝、足首、足先の20点。左上が原点で単位はpx。中心点、接続域の円、中心を結ぶ線を別画像で用意。青が本人右、赤が本人左、黄が体軸。破線は奥側の推定。円は接続の目安。指関節や立体骨格の確定は別工程。
- 確認画面はフォルダーごと保存し、ローカルで開く。全32枚とガイドは992×1586。全方向の配色、袖と腕、裾の重なり、足元を一覧で目視確認。下絵の輪郭に残る微小な色や、斜め方向の袖・靴の局所的な合いは今後の精査対象。動作、物理的な干渉、Cubismへの接続は未検査。
- JDK 25で Uniform.java に引数8を渡し、その後 Sheet.java で一覧を作成。個別の衣装図は原画資料であり、リグ用の分割済みデータとは区別する。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。参照は上記の同作品の原画。