# 凪ヘアーモデル 待機原画 v43

[立ち絵と全40枚](audit-v43/all.png) ／ [立ち絵・v42・v43](v42-v43.png) ／ [拡大比較](audit-v43/detail.png) ／ [毛束別表示](audit-v43/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v42](../hair-model-v42/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv42からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 右前45度の前髪F4の曲線を調整し、F5の見える面積の割合を58.65→66.53%にした。F4は84.54→79.64%、最大幅は30→28 px。F6の最大幅41 pxと見える割合59.08%は同じ。[頬の51断面](audit-v43/cheek.csv)で立ち絵の外周を越えた量は各行ともv42と同じで最大2 px。[方向別の横幅と重なり](audit-v43/summary.csv)には立ち絵の暗部が紺色として検出されない行も含む。
2. 短い横髪S2・S4の毛先を斜め前と反対側の斜め後ろで各1 px移し、手前の曲線を修正。右前では前髪の下のS4も調整。[8方向での回転推定](audit-v43/rotation.csv)で毛先の奥行き49.3→49.0 px相当、誤差8.0→7.7 px。対向方向の最大残差は1 pxを維持。[斜めの投影差](audit-v43/tip-fit.csv)は左前S2・右前S4とその反対方向で11.00→10.51 px。
3. 側面の長い横髪は主束と細束を一緒に内側へ寄せた。[右側面の14断面](audit-v43/pair-fit.csv)で細束込みの外端の平均絶対差は0.79→0.64 px。毛先から30 px上と22 px上では主束幅13・10 px、細束幅と隙間は各1 pxを保ち、合成外端の差はどちらも2→1 px。主束の外端だけを見ると一致していた位置から1 px内側に移る。

## 検査範囲

- [24束×8方向](audit-v43/locks-audit.csv)の根元から先端までの[断面](audit-v43/profiles.csv)、[先端30 pxの角度](audit-v43/tails.csv)、[長さ・幅・重なり](audit-v43/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大1.1 px。各束の最大幅と見える割合を方向別に記録。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v43/occlusion.csv)で各色の差は最大4/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.289→7.301 px、先端6.065→6.036 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v43/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v43/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v43/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v43 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v42から作成。
