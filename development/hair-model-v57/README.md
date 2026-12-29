# 凪ヘアーモデル 待機原画 v57

[立ち絵と全40枚](audit-v57/all.png) ／ [立ち絵・v56・v57](v56-v57.png) ／ [拡大比較](audit-v57/detail.png) ／ [毛束別表示](audit-v57/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v56](../hair-model-v56/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv56からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 右前45度で肩にかかるL3・L4とB1・B2の位置を調整。[原画との差](audit-v57/outline.csv)はy=300〜320の21行で左端5.71→3.90 px、右端7.05→5.00 px。横幅差1.33→1.10 px、頬の51行は6.61 px。右寄りの傾向は残る。
2. B10の中腹と手前の長い横髪の曲線を肩下で調整。右前B10の可視面積1079→1140画素、可視率5.29→5.59%。長い横髪L3は17.04→17.34%、L4は49.42→49.42%。
3. B9の中腹をB8の陰から出し、B10との境界を調整。右前B9の可視面積1193→1306画素、可視率5.39→5.90%。B1は62.26→62.28%。可視率は合成で見える画素の比率。立ち絵から各束の正確な面積を直接測れるわけではない。

[幅の比較](audit-v57/width-compare.csv)は右前y=235〜285のみtrackedEdgeを採用。8方向1768行の平均絶対差は6.618→6.617 px。[透明度別の輪郭](audit-v57/alpha-check.csv)と[両版の差](audit-v57/verified-width.csv)も再検査。40枚のうち右前の長い横髪・後ろ髪・合成の3枚を変更。

### 側面の毛先の別レイヤー

[右の合成](audit-v57/right90-pair-8x.png) ／ [主束](audit-v57/right90-main-8x.png) ／ [細束](audit-v57/right90-fine-8x.png)
[左の合成](audit-v57/left90-pair-8x.png) ／ [主束](audit-v57/left90-main-8x.png) ／ [細束](audit-v57/left90-fine-8x.png)

Tips.java を edge.cjs 実行後に使用。384×384の透過PNG。元の右側面で左上(555,500)、左側面は中心線x=496で反転し左上(400,500)。右側面の断面と立ち絵の目標位置から共通の滑らかな曲線を作り、左右別に識別色を付けた。[検査表](audit-v57/tips8.csv)は左右とも外側を正にした右側面のローカル座標。主束384行と細束248行の各行で幅があり、前後の行と8近傍で連結。元のy=518.5と526.5の上下の行で位置を確認した。

## 検査範囲

- [24束×8方向](audit-v57/locks-audit.csv)の根元から先端までの[断面](audit-v57/profiles.csv)、[先端30 pxの角度](audit-v57/tails.csv)、[長さ・幅・重なり](audit-v57/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大1.9 px。各束の最大幅と見える割合を方向別に記録。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v57/occlusion.csv)で各色の差は最大3/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.176→7.186 px、先端5.924→5.924 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v57/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v57/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v57/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v57 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java、Tips.java、Track.java、幅比較表作成、Edge57.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v56から作成。
