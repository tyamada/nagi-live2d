# 凪ヘアーモデル 待機原画 v44

[立ち絵と全40枚](audit-v44/all.png) ／ [立ち絵・v43・v44](v43-v44.png) ／ [拡大比較](audit-v44/detail.png) ／ [毛束別表示](audit-v44/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v43](../hair-model-v43/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv43からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 右前45度でF4の内側とF3の境界を調整。F4の最大幅は28→30 px、見える割合は79.64→81.97%。F3の最大幅は29→26 px。F5とF6の見える割合は66.53%、59.08%を維持。[頬の51断面](audit-v44/cheek.csv)のはみ出しは各行でv43と同じで最大2 px。[方向別の比較](audit-v44/summary.csv)の横幅は紺色の影を抽出できない行を含む。
2. 斜め方向の短い横髪S2・S4は毛先を1 px動かし、根元から中間の曲がりを見直した。[8方向への当てはめ](audit-v44/depth.csv)で中間9点の二乗平均平方根誤差の平均は6.34→5.93 px。[回転推定](audit-v44/rotation.csv)の毛先の奥行き49.0→48.6 px相当、誤差7.7→7.3 px。対向方向の最大残差は1 pxを維持。[個別の投影差](audit-v44/tip-fit.csv)も併記した。
3. 側面の長い横髪は細束を固定し、主束の外側の曲線を立ち絵側に戻した。右側面の毛先から30 px上と22 px上で、[曲線の右端](audit-v44/edge.csv)はそれぞれ574.60→574.95、571.35→571.85 px。高さは行中央、横は0.05 px刻みで測定。[整数画素の比較](audit-v44/pair-fit.csv)では主束が1 px内側、合成外端が1 px外側。主束と合成外端の間に細束と隙間が各1 pxあり、同一の参照外端に対する最大差は最小でも1 px。主束幅13・10 pxを保ち、整数画素ではこの配置を維持した。

## 検査範囲

- [24束×8方向](audit-v44/locks-audit.csv)の根元から先端までの[断面](audit-v44/profiles.csv)、[先端30 pxの角度](audit-v44/tails.csv)、[長さ・幅・重なり](audit-v44/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大1.9 px。各束の最大幅と見える割合を方向別に記録。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v44/occlusion.csv)で各色の差は最大4/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.301→7.278 px、先端6.036→6.008 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v44/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v44/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v44/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v44 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v43から作成。
