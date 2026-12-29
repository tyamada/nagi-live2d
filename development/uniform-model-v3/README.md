# 瀬尾凪　制服モデル待機原画 v3

[制作計画](plan-v1.md) ／ [確認画面](gallery.html) ／ [正面](front.png) ／ [全32枚](turn.png) ／ [関節あり](turn-joints.png) ／ [裾の重なり](hem.png)

髪なしの[半袖・パンツ姿の正面原画](../base-body-v1/front-v1/idle.png)と[7方向の原画](../base-body-v1/idle-v1/)を下絵にした。立ち絵の長袖シャツ、胸元のリボン、腰帯とプリーツ、膝下ソックス、ローファーを参照。[v2の検査](../uniform-model-v2/README.md)を基に衣装の曲線と関節推定を変更。旧骨格・リグ・分割パーツは不使用。方向名は画面の向き、左右の部位名は本人基準。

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

## v3 の修正と再検査

1. [左後ろ](projection/left135.png)と[右後ろ](projection/right135.png)では原画ファイルを固定し、表示時に両腕と脚を中心側へ寄せた。作図座標300×480で腕は高さ168から238までに最大8、脚は284から352までに最大8、左後ろの足首側は6に戻す。手前の腕がスカートを覆い、奥の手が裾に隠れる順を確認。元の素体と完全に重ねるにはこの2方向で同じ投影が必要。
2. 右前のソックスは履き口からふくらはぎへの曲線を広げた。高さ1250で両脚外幅169→182px、立ち絵182px。外縁中点は472.5pxで立ち絵より1px右。靴の画像は固定。
3. 右側面の奥側（本人左）は接続円の半径を維持。膝を(509,1054)から(493,1054)、足先を(582,1510)から(572,1507)へ移した。素体内の円面積は膝79.7→100%、足先79.2→100%。側面で隠れるため投影上の推定。

[正面](audit-v3/front.png) ／ [左前](audit-v3/left45.png) ／ [左側面](audit-v3/left90.png) ／ [左後ろ](audit-v3/left135.png) ／ [背面](audit-v3/back.png) ／ [右後ろ](audit-v3/right135.png) ／ [右側面](audit-v3/right90.png) ／ [右前](audit-v3/right45.png)

各高さの左右外幅を立ち絵／v2／v3の順にpxで示す。髪や左右の空間も含む外幅なので、片袖や片脚の太さと区別する。

|方向|袖付近 y761|ソックス y1250|靴 y1508|
|---|---:|---:|---:|
|正面|389/426/426|185/208/208|173/198/198|
|左前|338/371/371|176/176/176|221/217/217|
|左側面|217/166/166|76/80/80|166/166/166|
|左後ろ|278/373/320|130/190/137|188/227/187|
|背面|388/426/426|183/223/223|169/198/198|
|右後ろ|280/361/308|134/189/136|184/240/187|
|右側面|213/162/162|76/80/80|166/173/173|
|右前|335/348/348|182/169/182|223/226/226|

両靴の重なりは左右の靴を独立に描き、不透明度185超の共通範囲を集計。左後ろ258→2,473画素、右後ろ1,252→5,706画素。靴単体の最下端は左後ろ手前1529・奥1523、右後ろ手前1529・奥1533でv2を維持。立ち絵の隠れた靴の形は直接測れない。左右の重なり量の差と右後ろで奥の靴底が4px低い点は引き続き確認対象。

関節中心160点が表示素体内。肩・肘・手首48点がシャツ内、足首16点がソックス内、足先16点が靴・ソックス内。袖口の横差は最大3px。足の肌色検査帯で完全透明0、左側面のソックスの縁に半透明2画素。身頃8枚はv2と同一。腰中心の帯上端606、裾746、差140px。腕を除く腰中心±130、y640〜763の136,841画素でスカート外0。スカートの高さ298、正背幅312、側面245〜246、斜め285〜286pxも維持。

[32枚の位置・長さ・幅](audit-v3/parts-comparison.csv) ／ [関節160点](audit-v3/checks-comparison.csv) ／ [断面](audit-v3/sections-comparison.csv) ／ [腰帯・裾](audit-v3/hem-comparison.csv) ／ [重なり](audit-v3/overlap.csv) ／ [高さ別輪郭](audit-v3/contours.csv) ／ [足元の被覆](audit-v3/coverage.csv)

[測定基準](../uniform-model-v1/audit-v1/README.md)を継承。比較表のv2側の列名にあるv1は旧集計の列名で、値はv2。全32枚のうち斜め後ろ8枚と右前ソックスを更新し、残り23枚はv2と同一。袖付近の外幅は斜め後ろで左42、右28px広い。左後ろの靴の中点は約11px右に残る。奥行きと接続は静止投影の推定。動作と3D干渉は未検査。JDK 25で audit-v3 内から java Audit.java、原画フォルダーから java audit-v3/Verify.java で測定。

## 原画の読み方

- 長袖シャツの身頃・袖・カフスは本人右が青系、左が赤系。後ろ身頃は藤色。前立てとボタン、淡黄の襟、黄の結び目、青緑と桃の輪、紫と黄緑の垂れを分けた。シャツの裾は腰帯を越えて骨盤まで伸ばした。裾比較図の上段が単独、下段がスカート着用時。透過素材には素体を含めない。
- 腰帯は紺紫。プリーツは16色を周方向に割り当て、方向ごとに2面ずつずらした。ソックスは履き口・脚・足・つま先、靴は甲・踵・つま先・金色のベルト・濃紺の底を識別する。背面や側面の不可視部は省略し、立ち絵の髪に隠れた背中の縫製などは推定した。
- [関節座標](joints.csv)は全身原画から新規に目測した頭、首、胸、腰、左右の肩、肘、手首、手、股、膝、足首、足先の20点。左上が原点で単位はpx。中心点、接続域の円、中心を結ぶ線を別画像で用意。青が本人右、赤が本人左、黄が体軸。破線は奥側の推定。円は接続の目安。指関節や立体骨格の確定は別工程。
- 確認画面はフォルダーごと保存し、ローカルで開く。全32枚とガイドは992×1586。全方向の配色、袖と腕、裾の重なり、足元を一覧で目視確認。下絵の輪郭に残る微小な色や、斜め方向の袖・靴の局所的な合いは今後の精査対象。動作、物理的な干渉、Cubismへの接続は未検査。
- JDK 25で Uniform.java に引数8を渡し、その後 Sheet.java で一覧を作成。個別の衣装図は原画資料であり、リグ用の分割済みデータとは区別する。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。参照は上記の同作品の原画。