# 瀬尾凪　制服モデル待機原画 v6

[制作計画](plan-v1.md) ／ [確認画面](gallery.html) ／ [正面](front.png) ／ [全32枚](turn.png) ／ [関節あり](turn-joints.png) ／ [裾の重なり](hem.png)

髪なしの[半袖・パンツ姿の正面原画](../base-body-v1/front-v1/idle.png)と[7方向の原画](../base-body-v1/idle-v1/)を下絵にした。立ち絵の長袖シャツ、胸元のリボン、腰帯とプリーツ、膝下ソックス、ローファーを参照。[v5の検査](../uniform-model-v5/README.md)を基に衣装の曲線と関節推定を変更。旧骨格・リグ・分割パーツは不使用。方向名は画面の向き、左右の部位名は本人基準。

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

## v6 の修正と再検査

1. 右後ろの手前の袖口を手首中心の周りに回し、y790で横ずれを3→0pxに修正。幅45→44px。奥側もy783で横ずれ0を維持。
2. [左後ろ](projection/left135.png)の両脚の投影をふくらはぎで各2px内側に寄せ、ソックスの外側の曲線を調整。内側の曲線は固定。y1250で外幅137→130px、中点508→506.5px。左右端442・571が立ち絵と一致。左右ソックスの重なり5,833画素は不変。素体と近い色の4点 (522,1219)、(521,1226)、(508,1287)、(508,1288) は左右を別々に描いて両層の不透明度255を確認。線の色が近く、塗りの欠落はない。
3. [右後ろ](projection/right135.png)の奥側の手首周囲の素体投影を最大7px外に寄せ、接続円の被覆率を90.8→100%に修正。中心(602,796)、半径17px。全関節座標はv5と同一。両方向とも元の素体ファイルを保全し、補正後の投影と衣装を重ねる。立ち絵の位置と倍率は固定。

左右斜め後ろで手を含む幅はy841で302・299px。靴底は手前1529、奥1523で両靴の重なりは左2,481、右5,469画素を維持。重なりは各層の不透明度185超で集計。

[正面](audit-v6/front.png) ／ [左前](audit-v6/left45.png) ／ [左側面](audit-v6/left90.png) ／ [左後ろ](audit-v6/left135.png) ／ [背面](audit-v6/back.png) ／ [右後ろ](audit-v6/right135.png) ／ [右側面](audit-v6/right90.png) ／ [右前](audit-v6/right45.png)

各高さの左右外幅を立ち絵／v5／v6の順にpxで示す。髪や左右の空間も含む外幅なので、片袖や片脚の太さと区別する。

|方向|袖付近 y761|ソックス y1250|靴 y1508|
|---|---:|---:|---:|
|正面|389/426/426|185/208/208|173/198/198|
|左前|338/371/371|176/176/176|221/217/217|
|左側面|217/166/166|76/81/81|166/166/166|
|左後ろ|278/281/281|130/137/130|188/187/187|
|背面|388/426/426|183/223/223|169/198/198|
|右後ろ|280/282/282|134/136/136|184/184/184|
|右側面|213/162/162|76/81/81|166/173/173|
|右前|335/348/348|182/182/182|223/226/226|

関節中心160点が表示素体内。肩・肘・手首48点がシャツ内、足首16点がソックス内、足先16点が靴・ソックス内。袖口の横差は最大3px。足の肌色検査帯で完全透明0、左側面のソックスの縁に半透明2画素。身頃8枚はv5と同一。腰中心の帯上端606、裾746、差140px。腕を除く腰中心±130、y640〜763の136,841画素でスカート外0。スカートの高さ298、正背幅312、側面245〜246、斜め285〜286pxも維持。

[32枚の位置・長さ・幅](audit-v6/parts-comparison.csv) ／ [関節160点](audit-v6/checks-comparison.csv) ／ [断面](audit-v6/sections-comparison.csv) ／ [腰帯・裾](audit-v6/hem-comparison.csv) ／ [重なり](audit-v6/overlap.csv) ／ [高さ別輪郭](audit-v6/contours.csv) ／ [足元の被覆](audit-v6/coverage.csv)

[測定基準](../uniform-model-v1/audit-v1/README.md)を継承。斜め後ろ8枚を更新。他24枚はv5と同一。袖付近の幅の差は左+3、右+2px。左後ろの袖口中心の差は手前+2、奥−3px。奥の手首の接続円は98.6%が素体内。断面の一致は輪郭全体の一致を保証しない。足の肌色帯は不透明度ゼロの箇所なし。別の差分検査（sections）では左後ろ靴に下絵と同色の候補1画素が残る。奥行きは静止画の前後関係から推定。JDK 25で audit-v6 内から java Audit.java、原画フォルダーから java audit-v6/Verify.java で測定。

## 原画の読み方

- 長袖シャツの身頃・袖・カフスは本人右が青系、左が赤系。後ろ身頃は藤色。前立てとボタン、淡黄の襟、黄の結び目、青緑と桃の輪、紫と黄緑の垂れを分けた。シャツの裾は腰帯を越えて骨盤まで伸ばした。裾比較図の上段が単独、下段がスカート着用時。透過素材には素体を含めない。
- 腰帯は紺紫。プリーツは16色を周方向に割り当て、方向ごとに2面ずつずらした。ソックスは履き口・脚・足・つま先、靴は甲・踵・つま先・金色のベルト・濃紺の底を識別する。背面や側面の不可視部は省略し、立ち絵の髪に隠れた背中の縫製などは推定した。
- [関節座標](joints.csv)は全身原画から新規に目測した頭、首、胸、腰、左右の肩、肘、手首、手、股、膝、足首、足先の20点。左上が原点で単位はpx。中心点、接続域の円、中心を結ぶ線を別画像で用意。青が本人右、赤が本人左、黄が体軸。破線は奥側の推定。円は接続の目安。指関節や立体骨格の確定は別工程。
- 確認画面はフォルダーごと保存し、ローカルで開く。全32枚とガイドは992×1586。全方向の配色、袖と腕、裾の重なり、足元を一覧で目視確認。下絵の輪郭に残る微小な色や、斜め方向の袖・靴の局所的な合いは今後の精査対象。動作、物理的な干渉、Cubismへの接続は未検査。
- JDK 25で Uniform.java に引数8を渡し、その後 Sheet.java で一覧を作成。個別の衣装図は原画資料であり、リグ用の分割済みデータとは区別する。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。参照は上記の同作品の原画。
