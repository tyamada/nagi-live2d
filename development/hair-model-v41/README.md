# 凪ヘアーモデル 待機原画 v41

[立ち絵と全40枚](audit-v41/all.png) ／ [立ち絵・v40・v41](v40-v41.png) ／ [拡大比較](audit-v41/detail.png) ／ [毛束別表示](audit-v41/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v40](../hair-model-v40/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv40からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 右前45度では頬に沿う長い横髪を固定し、外側の前髪F6の根元と毛先の間の曲線を調整。[立ち絵との横幅の平均絶対差](audit-v41/summary.csv)は右前26.04→23.45 px、全1,768断面では10.05→9.71 px。F6の最大幅は41→35 px、見える面積の割合は58.18→45.38%。[頬の51断面](audit-v41/cheek.csv)で外周を越える量は各行とも同じで最大2 px。y=260は暗部を含む参照右端579に対して578。従来の紺色抽出では470となるため、横幅の差には暗い髪の検出漏れも含まれる。
2. 左右側面の短い横髪S2・S4は先端手前の位置を保ち、先端を前方へ3 px移した。[8方向の回転への当てはめ](audit-v41/rotation.csv)で先端の推定奥行き48.2→49.7 px相当、誤差9.0→8.4 px。対向方向での最大残差は1 pxを維持。斜め方向で前髪が新たに露出したり短い束が隠れたりしないよう、斜めの原画はこの調整から除いた。
3. 左右側面の長い横髪は細束の外側を調整。[右側面の14断面](audit-v41/pair-fit.csv)で細束込みの外端の平均絶対差は0.93→0.86 px。毛先から30 px上は主束13 px、細束3→2 px、隙間1 pxで主束の外端は立ち絵と一致し、細束込みの差は4→3 px。22 px上では主束10 px、細束1 px、隙間1 px、外端差2 pxを維持。

## 検査範囲

- [24束×8方向](audit-v41/locks-audit.csv)の根元から先端までの[断面](audit-v41/profiles.csv)、[先端30 pxの角度](audit-v41/tails.csv)、[長さ・幅・重なり](audit-v41/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大4.7 px。最大幅の変化はF6の6 pxのみ。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v41/occlusion.csv)で各色の差は最大4/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.317→7.300 px、先端6.14→6.09 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v41/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v41/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v41/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v41 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v40から作成。
