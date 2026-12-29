# 凪ヘアーモデル 待機原画 v53

[立ち絵と全40枚](audit-v53/all.png) ／ [立ち絵・v52・v53](v52-v53.png) ／ [拡大比較](audit-v53/detail.png) ／ [毛束別表示](audit-v53/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v52](../hair-model-v52/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv52からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 右後ろ45度の後ろ髪を調整し、y=310の左右端を383・554から立ち絵と同じ384・554にした。横幅は172→171 px。y=300〜320の横幅の平均絶対差は3.95→3.57 px、221行では3.98→3.70 px。
2. 右前45度は後ろ髪と頬に沿う長い横髪の外縁を調整し、毛先では元の輪郭へ戻した。[幅の比較表](audit-v53/width-compare.csv)では各方向y=100〜320のうち右前y=235〜285の51行だけ[原画の半透明の毛先](audit-v53/temple-edge.csv)を含む右端trackedEdgeを使用。参照位置は両版で同一。最後の2行は低い不透明度からの推定。頬付近51行の平均絶対差は21.29→14.59 px、右前221行は8.14→6.41 px、8方向全1768行は7.130→6.877 px。毛先を取りこぼす[従来判定](audit-v53/summary.csv)では右前22.833→24.149 px、全方向8.966→9.095 pxと増加。
3. 右後ろ45度のB8・B9とB10の間隔を調整し、B10の可視面積は3587→3974画素、可視率26.14→28.94%。L2の中腹を広げ、奥の長い横髪も投影位置を調整。左前S2の毛先と左右側面の補助原画6枚を維持。

### 側面の毛先の別レイヤー

[右の合成](audit-v53/right90-pair-8x.png) ／ [主束](audit-v53/right90-main-8x.png) ／ [細束](audit-v53/right90-fine-8x.png)
[左の合成](audit-v53/left90-pair-8x.png) ／ [主束](audit-v53/left90-main-8x.png) ／ [細束](audit-v53/left90-fine-8x.png)

Tips.java を edge.cjs 実行後に使用。384×384の透過PNG。元の右側面で左上(545,500)、左側面は中心線x=496で反転し左上(400,500)。右側面の断面と立ち絵の目標位置から共通の滑らかな曲線を作り、左右別に識別色を付けた。[検査表](audit-v53/tips8.csv)は左右とも外側を正にした右側面のローカル座標。主束384行と細束248行の各行で幅があり、前後の行と8近傍で連結。元のy=518.5と526.5の上下の行で位置を確認した。

## 検査範囲

- [24束×8方向](audit-v53/locks-audit.csv)の根元から先端までの[断面](audit-v53/profiles.csv)、[先端30 pxの角度](audit-v53/tails.csv)、[長さ・幅・重なり](audit-v53/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大1.7 px。各束の最大幅と見える割合を方向別に記録。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v53/occlusion.csv)で各色の差は最大3/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.216→7.215 px、先端5.924→5.924 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v53/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v53/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v53/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v53 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java、Track.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v52から作成。
