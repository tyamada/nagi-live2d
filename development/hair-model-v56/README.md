# 凪ヘアーモデル 待機原画 v56

[立ち絵と全40枚](audit-v56/all.png) ／ [立ち絵・v55・v56](v55-v56.png) ／ [拡大比較](audit-v56/detail.png) ／ [毛束別表示](audit-v56/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v55](../hair-model-v55/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv55からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 右前45度の長い横髪L3・L4と後ろ髪B1・B2を肩の高さで画面左へ寄せた。[外縁](audit-v56/outline.csv)のy=300〜320の21行で立ち絵との平均絶対差は左端8.38→5.71 px、右端9.71→7.05 px。横幅差1.33 px、頬の51行の幅差6.61 pxを維持。両端とも右へのずれが残る。
2. L3の肩下の外縁を広げ、L4との重なりを調整。右前の可視面積1635→1699画素、可視率16.51→17.04%。L4も49.36→49.42%。B1は62.17→62.26%。
3. B9・B10の中腹の曲線を分けた。右前B10は1026→1079画素、5.03→5.29%。v54の5.54%には届かず、B9の可視率は6.14→5.39%に減った。右後ろは変更なし。

[幅の比較](audit-v56/width-compare.csv)は右前y=235〜285のみtrackedEdgeを採用。8方向1768行の平均絶対差は6.619→6.618 px。[透明度別の輪郭](audit-v56/alpha-check.csv)と[両版の差](audit-v56/verified-width.csv)も再検査。40枚のうち右前の長い横髪・後ろ髪・合成の3枚を変更。

### 側面の毛先の別レイヤー

[右の合成](audit-v56/right90-pair-8x.png) ／ [主束](audit-v56/right90-main-8x.png) ／ [細束](audit-v56/right90-fine-8x.png)
[左の合成](audit-v56/left90-pair-8x.png) ／ [主束](audit-v56/left90-main-8x.png) ／ [細束](audit-v56/left90-fine-8x.png)

Tips.java を edge.cjs 実行後に使用。384×384の透過PNG。元の右側面で左上(555,500)、左側面は中心線x=496で反転し左上(400,500)。右側面の断面と立ち絵の目標位置から共通の滑らかな曲線を作り、左右別に識別色を付けた。[検査表](audit-v56/tips8.csv)は左右とも外側を正にした右側面のローカル座標。主束384行と細束248行の各行で幅があり、前後の行と8近傍で連結。元のy=518.5と526.5の上下の行で位置を確認した。

## 検査範囲

- [24束×8方向](audit-v56/locks-audit.csv)の根元から先端までの[断面](audit-v56/profiles.csv)、[先端30 pxの角度](audit-v56/tails.csv)、[長さ・幅・重なり](audit-v56/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大0.9 px。各束の最大幅と見える割合を方向別に記録。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v56/occlusion.csv)で各色の差は最大3/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.176→7.176 px、先端5.924→5.924 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v56/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v56/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v56/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v56 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java、Tips.java、Track.java、幅比較表作成、Edge56.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v55から作成。
