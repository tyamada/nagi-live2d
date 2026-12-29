# 凪ヘアーモデル 待機原画 v50

[立ち絵と全40枚](audit-v50/all.png) ／ [立ち絵・v49・v50](v49-v50.png) ／ [拡大比較](audit-v50/detail.png) ／ [毛束別表示](audit-v50/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v49](../hair-model-v49/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv49からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 右後ろ45度の長い横髪L1は中腹の中心を3 px、細束L2は2〜6 px内側へ寄せた。[y=310の横幅](audit-v50/outline.csv)は立ち絵171 pxに対して185→181 px。超過14→10 px。[221行の平均絶対差](audit-v50/summary.csv)は4.869→4.543 px。L1の可視率は48.24→43.85%。主に覆う束は同じ。
2. 右前45度の原画で[従来の暗色判定](audit-v50/cheek.csv)がy=265〜284で反対側へ飛んでいた。Track.java で [頬の外側51行](audit-v50/temple-edge.csv)をx=550〜610に限定し、不透明度80/255以上、青と緑の差、赤み、前行からの距離9 px以内を併用した。51行で候補があり、最大段差6 px。y=284は半透明の細い毛先から頬の輪郭へ移る可能性がある。右端の平均絶対差は10.43 px。y=100〜320でこの51行のみ立ち絵の右端をtrackedEdgeに置換すると横幅の平均絶対差は9.23 px。従来の暗色判定では13.68 px。両版の右前の絵は同一で、測定法による差。影や輪郭線との完全な分離は未確定。
3. 左側面L1と右側面L3の隠れた主束はy=429・492の中心を各8・6 px移動。投影長は左474.1→476.7 px、右474.2→476.8 px。両方とも合成では隠れたまま。左前45度S2の毛先9画素と左右側面の補助原画6枚は維持。全40枚中34枚が同一。8方向の横幅の平均絶対差は従来の標準判定で9.025→8.984 px。

### 側面の毛先の別レイヤー

[右の合成](audit-v50/right90-pair-8x.png) ／ [主束](audit-v50/right90-main-8x.png) ／ [細束](audit-v50/right90-fine-8x.png)
[左の合成](audit-v50/left90-pair-8x.png) ／ [主束](audit-v50/left90-main-8x.png) ／ [細束](audit-v50/left90-fine-8x.png)

Tips.java を edge.cjs 実行後に使用。384×384の透過PNG。元の右側面で左上(545,500)、左側面は中心線x=496で反転し左上(400,500)。右側面の断面と立ち絵の目標位置から共通の滑らかな曲線を作り、左右別に識別色を付けた。[検査表](audit-v50/tips8.csv)は左右とも外側を正にした右側面のローカル座標。主束384行と細束248行の各行で幅があり、前後の行と8近傍で連結。元のy=518.5と526.5の上下の行で位置を確認した。

## 検査範囲

- [24束×8方向](audit-v50/locks-audit.csv)の根元から先端までの[断面](audit-v50/profiles.csv)、[先端30 pxの角度](audit-v50/tails.csv)、[長さ・幅・重なり](audit-v50/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大3.6 px。各束の最大幅と見える割合を方向別に記録。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v50/occlusion.csv)で各色の差は最大4/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.250→7.230 px、先端5.924→5.924 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v50/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v50/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v50/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v50 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java、Track.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v49から作成。
