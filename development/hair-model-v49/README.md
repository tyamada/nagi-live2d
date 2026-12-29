# 凪ヘアーモデル 待機原画 v49

[立ち絵と全40枚](audit-v49/all.png) ／ [立ち絵・v48・v49](v48-v49.png) ／ [拡大比較](audit-v49/detail.png) ／ [毛束別表示](audit-v49/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v48](../hair-model-v48/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv48からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 左前45度のS2は輪郭を維持し、素体と接する先端だけを手前に出した。[毛先半径6 pxの識別色](audit-v49/tip-fit.csv)は2→9画素。合成PNGを面積平均で50%に縮小すると(206,122)の色は #94725F → #A76E38。橙色が残るが、縮小時の線は細く、背景と倍率で見え方が変わる。
2. 右後ろ45度は長い横髪L1・L2の中腹を5 pxずつ内側へ移した。[横幅の平均絶対差](audit-v49/summary.csv)は6.005→4.869 px。[外周](audit-v49/outline.csv)のy=310で19→14 pxの超過。L1の可視率は53.08→48.24%。左右側面の補助原画6枚はv48と同一。
3. 右前45度は前髪F6と後ろ髪の外側の曲線を調整。F6最大幅37→35 px。横幅の平均絶対差はy=100〜160で3.54→2.97 px、y=100〜320で22.78→22.42 px。[y=235〜285の右端](audit-v49/cheek.csv)をshadowRightで置き換えて同じ221行を再集計すると14.63→13.68 px。暗色判定には影が含まれ得るほか、y=265〜284では検出位置が左へ飛ぶため実際の毛先の差とは断定できない。全方向の従来値は9.213→9.025 px。

### 側面の毛先の別レイヤー

[右の合成](audit-v49/right90-pair-8x.png) ／ [主束](audit-v49/right90-main-8x.png) ／ [細束](audit-v49/right90-fine-8x.png)
[左の合成](audit-v49/left90-pair-8x.png) ／ [主束](audit-v49/left90-main-8x.png) ／ [細束](audit-v49/left90-fine-8x.png)

Tips.java を edge.cjs 実行後に使用。384×384の透過PNG。元の右側面で左上(545,500)、左側面は中心線x=496で反転し左上(400,500)。右側面の断面と立ち絵の目標位置から共通の滑らかな曲線を作り、左右別に識別色を付けた。[検査表](audit-v49/tips8.csv)は左右とも外側を正にした右側面のローカル座標。主束384行と細束248行の各行で幅があり、前後の行と8近傍で連結。元のy=518.5と526.5の上下の行で位置を確認した。

## 検査範囲

- [24束×8方向](audit-v49/locks-audit.csv)の根元から先端までの[断面](audit-v49/profiles.csv)、[先端30 pxの角度](audit-v49/tails.csv)、[長さ・幅・重なり](audit-v49/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大5.2 px。各束の最大幅と見える割合を方向別に記録。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v49/occlusion.csv)で各色の差は最大4/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.239→7.250 px、先端5.924→5.924 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v49/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v49/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v49/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v49 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v48から作成。
