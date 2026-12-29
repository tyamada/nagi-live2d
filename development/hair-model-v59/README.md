# 凪ヘアーモデル 待機原画 v59

[立ち絵と全40枚](audit-v59/all.png) ／ [立ち絵・v58・v59](v58-v59.png) ／ [拡大比較](audit-v59/detail.png) ／ [毛束別表示](audit-v59/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v58](../hair-model-v58/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv58からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 右前45度の肩に沿ってL3・L4とB1・B2を調整。[立ち絵との左右端の平均絶対差](audit-v59/outline.csv)はy=300〜320の21行で左3.10→2.14 px、右3.43→2.48 px。横幅差0.71 px、頬の51行は6.61 pxを維持。
2. 頭部・胴体の陰に入る後ろ髪B5〜B9の制御点を調整。[8方向の推定位置と誤差](audit-v59/depth.csv)を再計算。右前B9の可視率6.16→6.19%、B10は5.62→5.67%、L3は17.43→17.59%、L4は49.55→49.57%。
3. 右前の長い横髪の下のB10を肩の上まで補完。長い横髪4束の根元を固定し、各制御点の高さに比例して横にずらした。毛先±3、±6 pxで8方向32条件を各版に適用。[v58](audit-v59/sway-v58.csv)と[v59](audit-v59/sway.csv)を比較。右前で右へ3 px、6 px移動時の内部透過候補は6→0、32→0画素。左移動は両版0。残る7方向は両版で各列一致。

### 露出の判定と限界

Sway.java は静止原画の描画試験。v58の比較には同じ横移動処理だけを一時コピーに追加。変位ゼロで各版の合成PNGと検査範囲が一致することを確認した。x=250〜739、y=60〜719で不透明度128以上から128未満になった画素を、上下左右で背景につながる外縁と内部に分けた。内部は既存の隙間の拡大も含む。肩列はy=300〜380。左前45度・左後ろ45度・右横・右後ろ45度の内部候補は各方向最大263・222・167・98画素。自然な分離の可能性があり塗り抜けと断定しない。背面は長い横髪が隠れ変化なし。実際のLive2D変形と物理演算は未検証。

[幅の比較](audit-v59/width-compare.csv)は右前y=235〜285のみtrackedEdgeを採用。8方向1768行で6.612→6.611 px。[透明度別の輪郭](audit-v59/alpha-check.csv)と[両版の差](audit-v59/verified-width.csv)も再検査。40枚中右前の長い横髪・後ろ髪・合成の3枚を変更。

### 側面の毛先の別レイヤー

[右の合成](audit-v59/right90-pair-8x.png) ／ [主束](audit-v59/right90-main-8x.png) ／ [細束](audit-v59/right90-fine-8x.png)
[左の合成](audit-v59/left90-pair-8x.png) ／ [主束](audit-v59/left90-main-8x.png) ／ [細束](audit-v59/left90-fine-8x.png)

Tips.java を edge.cjs 実行後に使用。384×384の透過PNG。元の右側面で左上(555,500)、左側面は中心線x=496で反転し左上(400,500)。右側面の断面と立ち絵の目標位置から共通の滑らかな曲線を作り、左右別に識別色を付けた。[検査表](audit-v59/tips8.csv)は左右とも外側を正にした右側面のローカル座標。主束384行と細束248行の各行で幅があり、前後の行と8近傍で連結。元のy=518.5と526.5の上下の行で位置を確認した。

## 検査範囲

- [24束×8方向](audit-v59/locks-audit.csv)の根元から先端までの[断面](audit-v59/profiles.csv)、[先端30 pxの角度](audit-v59/tails.csv)、[長さ・幅・重なり](audit-v59/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大2.0 px。各束の最大幅と見える割合を方向別に記録。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v59/occlusion.csv)で各色の差は最大3/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.171→7.162 px、先端5.924→5.924 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v59/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v59/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v59/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v59 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java、Tips.java、Track.java、幅比較表作成、Edge59.java、Sway.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v58から作成。
