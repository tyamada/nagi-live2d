# 凪ヘアーモデル 待機原画 v58

[立ち絵と全40枚](audit-v58/all.png) ／ [立ち絵・v57・v58](v57-v58.png) ／ [拡大比較](audit-v58/detail.png) ／ [毛束別表示](audit-v58/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v57](../hair-model-v57/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv57からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 右前45度で肩付近のL3・L4とB1・B2を調整。[立ち絵との差](audit-v58/outline.csv)はy=300〜320の21行で左端3.90→3.10 px、右端5.00→3.43 px。横幅差1.10→0.71 px。頬の51行は6.61 px。両端とも少し右寄り。
2. B9とB10の境界を肩下で調整。右前B9の可視面積1306→1362画素、可視率5.90→6.16%。B10は5.59→5.62%、L3は17.34→17.43%、L4は49.42→49.55%、B1は62.28→62.28%。可視率は合成で見える画素の割合であり、立ち絵が毛束別の正解値を示すわけではない。
3. 頭部や胴体で隠れる後ろ髪B5〜B9は、8方向の投影から推定した位置へ中間の制御点を寄せた。根元と毛先の座標を固定し、[奥行きの推定値と投影誤差](audit-v58/depth.csv)を再計算。

[幅の比較](audit-v58/width-compare.csv)は右前y=235〜285のみtrackedEdgeを採用。8方向1768行の平均絶対差は6.617→6.612 px。[透明度別の輪郭](audit-v58/alpha-check.csv)と[両版の差](audit-v58/verified-width.csv)も再検査。40枚のうち右前の長い横髪・後ろ髪・合成の3枚を変更。

### 側面の毛先の別レイヤー

[右の合成](audit-v58/right90-pair-8x.png) ／ [主束](audit-v58/right90-main-8x.png) ／ [細束](audit-v58/right90-fine-8x.png)
[左の合成](audit-v58/left90-pair-8x.png) ／ [主束](audit-v58/left90-main-8x.png) ／ [細束](audit-v58/left90-fine-8x.png)

Tips.java を edge.cjs 実行後に使用。384×384の透過PNG。元の右側面で左上(555,500)、左側面は中心線x=496で反転し左上(400,500)。右側面の断面と立ち絵の目標位置から共通の滑らかな曲線を作り、左右別に識別色を付けた。[検査表](audit-v58/tips8.csv)は左右とも外側を正にした右側面のローカル座標。主束384行と細束248行の各行で幅があり、前後の行と8近傍で連結。元のy=518.5と526.5の上下の行で位置を確認した。

## 検査範囲

- [24束×8方向](audit-v58/locks-audit.csv)の根元から先端までの[断面](audit-v58/profiles.csv)、[先端30 pxの角度](audit-v58/tails.csv)、[長さ・幅・重なり](audit-v58/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大1.1 px。各束の最大幅と見える割合を方向別に記録。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v58/occlusion.csv)で各色の差は最大3/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.186→7.171 px、先端5.924→5.924 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v58/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v58/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v58/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v58 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java、Tips.java、Track.java、幅比較表作成、Edge58.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v57から作成。
