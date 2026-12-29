# 凪ヘアーモデル 待機原画 v38

[立ち絵と全40枚](audit-v38/all.png) ／ [立ち絵・v37・v38](v37-v38.png) ／ [拡大比較](audit-v38/detail.png) ／ [毛束別表示](audit-v38/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v37](../hair-model-v37/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv37からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 斜め前の額側の前髪、後頭部の外側の束と左前の奥側の長い横髪を調整。束の中心と幅に分けて外周を広げ、頭頂部では広がりを抑えた。[横幅の平均絶対差](audit-v38/summary.csv)は左前45度24.49→12.91 px、右前45度27.21→25.60 px。全方向の[1,768断面](audit-v38/outline.csv)では11.70→10.02 px。立ち絵の紺色と合成上で見える毛束の両端をy=100〜320で比較した。右前のy=260では立ち絵で抽出した幅110 pxに対し198 px。頬の高さで抽出できる髪が片側に偏るため、幅だけを頼りに顔を覆う形にはしていない。
2. 短い横髪S2・S4の中間の曲がりと奥側の先端を調整。左前のS2は右へ1 px、右前のS4は左へ1 px。[8方向での回転推定](audit-v38/depth.csv)からのずれは中間9断面平均7.33→6.37 px、先端10.38→10.22 px。先端の推定奥行きは49.6→49.4 px相当。[向かい合う方向の最大残差](audit-v38/rotation.csv)は2→3 pxに増えた。側面のS1・S3の見える割合は約8ポイント増え、重なりの相手は変わらない。
3. 側面の長い横髪の主束と細束の[曲線](audit-v38/edge.csv)を調整。右側面の立ち絵と先端を合わせ、[毛先から22 px上](audit-v38/pair-fit.csv)で主束の外端差3→2 px、細束を含めた差5→4 px。主束10 px、細束1 px、隙間1 pxを維持。14断面の平均絶対差1.29→1.21 px。左右側面のy=520も主束12 px、細束3 px、隙間2 pxを維持。

## 検査範囲

- [24束×8方向](audit-v38/locks-audit.csv)の根元から先端までの[断面](audit-v38/profiles.csv)、[先端30 pxの角度](audit-v38/tails.csv)、[長さ・幅・重なり](audit-v38/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大2.2 px、最大幅の変化は最大1 px。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v38/occlusion.csv)で各色の差は最大4/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.35→7.33 px、先端6.26→6.25 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v38/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v38/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v38/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v38 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v37から作成。
