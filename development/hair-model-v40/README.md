# 凪ヘアーモデル 待機原画 v40

[立ち絵と全40枚](audit-v40/all.png) ／ [立ち絵・v39・v40](v39-v40.png) ／ [拡大比較](audit-v40/detail.png) ／ [毛束別表示](audit-v40/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v39](../hair-model-v39/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv39からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 右前45度の長い横髪L3・L4を頬の上と下で別々に調整。[51断面](audit-v40/cheek.csv)で立ち絵の外周（不透明度50%以上）から右へ出る量は最大10→2 px、合計41→5 px。y=260の暗部を含む右端との差は5→1 px。従来の紺色抽出による[横幅の平均絶対差](audit-v40/summary.csv)は右前25.46→26.04 px、全方向1,768断面で9.98→10.05 pxと増加。y=260では従来の右端470に対し暗部込み579、今回の描画578。頬の下では暗部込みでも反対側の髪を拾う行があり、色抽出と外周を別々に判定した。
2. 短い横髪S2・S4の毛先を斜め前で2 px、反対側の斜め後ろで3 px調整。前髪が新たに露出しないよう先端手前の曲がりも調整。[8方向の回転推定](audit-v40/rotation.csv)からの先端のずれは9.8→9.0 px、対向方向の最大残差は1 pxを維持。推定奥行きは49.1→48.2 px相当。
3. 側面の長い横髪で主束・細束の曲がりを調整。[右側面の14断面](audit-v40/pair-fit.csv)で細束を含む外端の平均絶対差は1.14→0.93 px。先端から30 px上で6→4 px、22 px上で3→2 px。両断面とも主束の外端は立ち絵と一致し、細束との隙間は1 px。左右側面のy=520は主束12 px、細束3 px、隙間2 pxを維持。

## 検査範囲

- [24束×8方向](audit-v40/locks-audit.csv)の根元から先端までの[断面](audit-v40/profiles.csv)、[先端30 pxの角度](audit-v40/tails.csv)、[長さ・幅・重なり](audit-v40/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大3.2 px、各束の最大幅は一致。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v40/occlusion.csv)で各色の差は最大4/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.321→7.317 px、先端6.22→6.14 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v40/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v40/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v40/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v40 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v39から作成。
