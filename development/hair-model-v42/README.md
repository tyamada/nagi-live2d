# 凪ヘアーモデル 待機原画 v42

[立ち絵と全40枚](audit-v42/all.png) ／ [立ち絵・v41・v42](v41-v42.png) ／ [拡大比較](audit-v42/detail.png) ／ [毛束別表示](audit-v42/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v41](../hair-model-v41/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv41からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 右前45度のF6の内側と隣のF5の重なりを変更。F6の最大幅は35→41 px、合成時に見える割合は45.38→59.08%（v40は41 px、58.18%）。一方でF5は最大幅37→35 px、見える割合79.30→58.65%となり、F4の下に隠れる部分が増えた。F5の見える量は引き続き比較対象。[頬の51断面](audit-v42/cheek.csv)は立ち絵の外周を越える量が全行でv41と一致し、最大2 px。[紺色抽出による横幅の平均絶対差](audit-v42/summary.csv)は右前23.45→23.43 px、全1,768断面で9.715→9.709 px。髪色抽出は影を拾えない行を含む。
2. 短い横髪S2・S4の毛先を斜め前と反対側の斜め後ろでそれぞれ1 px移し、毛先手前の曲がりを調整。[8方向での回転推定](audit-v42/rotation.csv)で先端の推定奥行き49.7→49.3 px相当、当てはめ誤差8.4→8.0 px。対向方向の最大残差は1 pxを維持。[個別の投影差](audit-v42/tip-fit.csv)は左前S2・右前S4とその反対方向で11.50→11.00 px。
3. 側面の長い横髪の細束は外側の曲線だけを調整。[右側面の14断面](audit-v42/pair-fit.csv)で細束込みの外端差の絶対値平均は0.86→0.79 px。毛先から30 px上の差は3→2 px。主束13 px、隙間1 pxを維持し細束を2→1 pxにした。ここからさらに詰めると、主束の位置、細束、隙間のいずれかに影響する。22 px上の主束10 px、細束1 px、隙間1 px、外端差2 pxは同じ。

## 検査範囲

- [24束×8方向](audit-v42/locks-audit.csv)の根元から先端までの[断面](audit-v42/profiles.csv)、[先端30 pxの角度](audit-v42/tails.csv)、[長さ・幅・重なり](audit-v42/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大8.2 px。最大幅の変化はF5とF6のみ。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v42/occlusion.csv)で各色の差は最大4/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.300→7.289 px、先端6.094→6.065 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v42/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v42/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v42/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v42 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v41から作成。
