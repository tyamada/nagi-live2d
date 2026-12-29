# 凪ヘアーモデル 待機原画 v47

[立ち絵と全40枚](audit-v47/all.png) ／ [立ち絵・v46・v47](v46-v47.png) ／ [拡大比較](audit-v47/detail.png) ／ [毛束別表示](audit-v47/index.html) ／ [関節ガイド](gallery.html)

[立ち絵の出典とv1](../hair-model-v1/README.md)から[v46](../hair-model-v46/README.md)までの既存ファイルを照合表で確認。正面・背面10枚と関節表はv46からバイト単位で一致。前髪6束、短い横髪4束、長い横髪4束、後ろ髪10束を各群と合成で8方向に描画した。識別色は毛束を追うためのもの。

## 修正内容

1. 短い横髪S2・S4の斜め前と反対側の斜め後ろで毛先を1 pxずつ内側へ移し、先端へ続くカーブを調整。[最大投影差](audit-v47/tip-fit.csv)は9.01→8.50 px、[回転の当てはめ](audit-v47/rotation.csv)で毛先の誤差6.7→6.3 px、推定奥行き47.9→47.6 px相当。[中間9点](audit-v47/depth.csv)の二乗平均平方根誤差の平均は5.731→5.652 px。左前45度のS2は毛先半径6 pxの識別色が2→1画素で、縮小時の視認性に注意。
2. 左側面S2・右側面S4は隠れる部分の制御点を前方に4・8 px移した。投影長は182.9→177.1 px。[対象側面を除く7方向の推定](audit-v47/hidden-fit.csv)に対する中間9点の二乗平均平方根誤差は左5.69→2.79 px、右5.43→2.49 px。根元と先端の高さを10等分し、各断面の両端の中点を使った。各方向の中心からの水平変位と方位角の正弦の積を合計し、残る7方向の正弦の二乗和3で割り、対象側面の正弦を掛けて予測した。
3. 右後ろ45度で長い横髪L1・L2の中腹を内側へ寄せ、主束と細束の間隔を調整。[立ち絵との合成横幅の平均絶対差](audit-v47/summary.csv)は221行で9.195→7.557 px、全方向で9.698→9.488 px。L1の可視率は53.60→57.14%。[外周](audit-v47/outline.csv)のy=310ではまだ26 px広い。右前45度の平均差23.43 pxは変化なし。[側面の主束と細束](audit-v47/pair-fit.csv)とv46の8倍補助原画6枚を維持し、補助原画は通常40枚には合成していない。

### 側面の毛先の別レイヤー

[右の合成](audit-v47/right90-pair-8x.png) ／ [主束](audit-v47/right90-main-8x.png) ／ [細束](audit-v47/right90-fine-8x.png)
[左の合成](audit-v47/left90-pair-8x.png) ／ [主束](audit-v47/left90-main-8x.png) ／ [細束](audit-v47/left90-fine-8x.png)

Tips.java を edge.cjs 実行後に使用。384×384の透過PNG。元の右側面で左上(545,500)、左側面は中心線x=496で反転し左上(400,500)。右側面の断面と立ち絵の目標位置から共通の滑らかな曲線を作り、左右別に識別色を付けた。[検査表](audit-v47/tips8.csv)は左右とも外側を正にした右側面のローカル座標。主束384行と細束248行の各行で幅があり、前後の行と8近傍で連結。元のy=518.5と526.5の上下の行で位置を確認した。

## 検査範囲

- [24束×8方向](audit-v47/locks-audit.csv)の根元から先端までの[断面](audit-v47/profiles.csv)、[先端30 pxの角度](audit-v47/tails.csv)、[長さ・幅・重なり](audit-v47/changes.csv)を比較。根元座標と毛先高さが一致。中心線の投影長の変化は最大6.0 px。各束の最大幅と見える割合を方向別に記録。完全に隠れる36組、毛先半径6 pxで見えない74組と主な遮蔽物は同じ。奥の長い束を外した[再描画比較](audit-v47/occlusion.csv)で各色の差は最大4/255。
- 根元・中間9点・先端の計264点を8方向へ当てはめた。全24束の二乗平均平方根誤差の平均は根元0.01 px、中間7.267→7.244 px、先端5.951→5.924 px。隠れた輪郭と奥行きは推定。投影長と水平幅は実寸ではない。
- [各束の塗り](audit-v47/continuity.csv)で最初から最後の塗り行の間に全幅が抜けた行は0。[後ろ髪](audit-v47/back-gaps.csv)もy=110〜430の束間欠落行0。左右側面の[下端](audit-v47/lower-edge.csv)の最大段差2 px、傾き変化合計は左44・右39を維持。自然な毛先の分離は対象外。
- JDK 25、Node.jsで Hair.java 8、guide.cjs、Sheets.java、Side.java、audit-v47 内の check、depth、occlusion、regression、chest、lower-edge、continuity、edge の各cjs、Curve.java、pair-fit、bulge、bend、tip-fit の各cjs、Continuity.java、Focus.java、Detail.java、Cheek.java の順に実行。静止原画の検査。実ブラウザーとLive2Dの動作は未検証。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。同作品の立ち絵と素体・待機原画v46から作成。
