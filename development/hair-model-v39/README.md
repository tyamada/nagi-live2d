# 凪ヘアーモデル 待機原画 v39

[立ち絵と全40枚](audit-v39/all.png) ／ [立ち絵・v38・v39](v38-v39.png) ／ [拡大比較](audit-v39/detail.png) ／ [毛束別表示](audit-v39/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v38](../hair-model-v38/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv38からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 右前45度で頬の奥を通る長い横髪の上部と後頭部の幅を調整。[頬の51断面](audit-v39/cheek.csv)で立ち絵の右端（不透明度50%以上）より外に出る量は最大17→10 px、総和140→41 px。y=280では9→2 px。従来の紺色抽出による[横幅の平均絶対差](audit-v39/summary.csv)は右前25.60→25.46 px、全方向1,768断面で10.02→9.98 px。暗部を含めるとy=260の参照右端は470から579に変わる。この行では右端が580から574へ移動し、暗部との差は1→5 pxに増える。肌で髪が隠れる行では反対側の髪を拾うため、色だけで輪郭を決めない。
2. 左右の斜め後ろで短い横髪S2・S4の先端を各2 px移し、直前の曲がりを補正。[対向方向の最大残差](audit-v39/rotation.csv)は3→1 px。先端の推定奥行きは49.4→49.1 px相当、回転への当てはめ誤差は10.2→9.8 px。
3. 側面の長い横髪の主束と細束の曲率を調整。[右側面の毛先から22 px上](audit-v39/pair-fit.csv)で主束の外端差2→1 px、細束込み4→3 px。主束10 px、細束1 px、隙間1 pxを維持。14断面の平均絶対差1.21→1.14 px。左右側面のy=520も主束12 px、細束3 px、隙間2 pxを維持。

## 検査範囲

- [24束×8方向](audit-v39/locks-audit.csv)の根元から先端までの[断面](audit-v39/profiles.csv)、[先端30 pxの角度](audit-v39/tails.csv)、[長さ・幅・重なり](audit-v39/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大5.0 px、最大幅の変化は最大1 px。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v39/occlusion.csv)で各色の差は最大4/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.33→7.32 px、先端6.25→6.22 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v39/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v39/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v39/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v39 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v38から作成。
