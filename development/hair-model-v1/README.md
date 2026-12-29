# 瀬尾凪 ヘアーモデル用待機原画 v1

[立ち絵と新作の比較](compare.png) ／ [正面5種](front.png) ／ [全8方向](turn.png) ／ [制作計画](plan-v1.md)

[確認画面](gallery.html) はこのフォルダーのままブラウザーで開く。上半身への拡大、髪の種類と方向の選択、関節の中心・接続範囲・接続線の個別表示が可能。左は参照立ち絵、右は新作。左・右の方向名は参照画像に合わせ、関節名の R と L は本人基準。

[半袖シャツとパンツの正面全身図](../base-body-v1/front-v1/idle.png) と [他7方向の全身図](../base-body-v1/idle-v1/) をそのまま体の基準とした。下記の立ち絵を目視で参照し、新たに曲線で描いた。以前の骨格・リグ・メッシュ・分割済みパーツを使用していない。関節ガイドも全身図から新規に推定した。

|方向|立ち絵|前髪|短い横髪|長い横髪|後ろ髪|髪あり|参考色|
|---|---|---|---|---|---|---|---|
|正面|[参照](../nagi-fullbody-new-art-v3/art/idle.png)|[PNG](art/front/fringe.png)|[PNG](art/front/short.png)|[PNG](art/front/long.png)|[PNG](art/front/back.png)|[PNG](art/front/full.png)|[紺](tone/front.png)|
|左前45°|[参照](../fullbody-rebuild-v1/artwork/N0278/v4/idle-left45.png)|[PNG](art/left45/fringe.png)|[PNG](art/left45/short.png)|[PNG](art/left45/long.png)|[PNG](art/left45/back.png)|[PNG](art/left45/full.png)|[紺](tone/left45.png)|
|左側面|[参照](../fullbody-rebuild-v1/artwork/N0278/v5/idle-left90.png)|[PNG](art/left90/fringe.png)|[PNG](art/left90/short.png)|[PNG](art/left90/long.png)|[PNG](art/left90/back.png)|[PNG](art/left90/full.png)|[紺](tone/left90.png)|
|左後ろ45°|[参照](../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-left.png)|[PNG](art/left135/fringe.png)|[PNG](art/left135/short.png)|[PNG](art/left135/long.png)|[PNG](art/left135/back.png)|[PNG](art/left135/full.png)|[紺](tone/left135.png)|
|背面|[参照](../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back.png)|[PNG](art/back/fringe.png)|[PNG](art/back/short.png)|[PNG](art/back/long.png)|[PNG](art/back/back.png)|[PNG](art/back/full.png)|[紺](tone/back.png)|
|右後ろ45°|[参照](../nagi-fullbody-new-art-v3-phase-3-v1/psd-arm-fold/preview/frame-audit/arms/idle-8views/back-right.png)|[PNG](art/right135/fringe.png)|[PNG](art/right135/short.png)|[PNG](art/right135/long.png)|[PNG](art/right135/back.png)|[PNG](art/right135/full.png)|[紺](tone/right135.png)|
|右側面|[参照](../fullbody-rebuild-v1/artwork/N0278/v5/idle-right90.png)|[PNG](art/right90/fringe.png)|[PNG](art/right90/short.png)|[PNG](art/right90/long.png)|[PNG](art/right90/back.png)|[PNG](art/right90/full.png)|[紺](tone/right90.png)|
|右前45°|[参照](../fullbody-rebuild-v1/artwork/N0278/v3/idle-right45.png)|[PNG](art/right45/fringe.png)|[PNG](art/right45/short.png)|[PNG](art/right45/long.png)|[PNG](art/right45/back.png)|[PNG](art/right45/full.png)|[紺](tone/right45.png)|

## 毛束と関節

正面は分け目から目の間に流れる前髪、耳の前で頬に沿う短い束、胸元で内側へ戻る長い束、腰まで広がる後ろ髪を基準とした。側面はこめかみが抜けないよう前髪の内縁を延長。斜め前は頭頂から後頭部に向けて丸めた。背面は中央を長くし、左右の毛先に段差をつけた。

- [毛束表](locks.csv) は F1〜6 が前髪、S1〜4 が短い横髪、L1〜4 が長い横髪、B1〜10 が後ろ髪。根元と毛先は左上を原点とする画素座標。24色を全方向で共通にした。陰影で実際の色は変化する。各単独図にも体を含むため、合成には描画順を指定した全束版を使う。
- [関節表](joints.csv) と [透過ガイド](guides/) は各方向73点、親への接続72本。頭頂、顎先、耳、指先などの目印を含む。指や奥側など見えない点は推定で、円は接続部の目安。立体骨格や可動域は未確定。

## v1 の確認範囲

[画像検査表](check.csv) の対象は 992×1586 px の8方向×5種。全40枚で y=800 以降の素体との可視画素差は0。全束の不透明度50%超の最上端は y=77〜78。全束と紺色の同一曲線での描画では半透明の縁に方向ごと0〜3画素のアルファ差がある。比較図は各画像の高さをそろえた。目・顎・肩・腰・膝・足元は素体の位置を維持。立ち絵とは衣装・体の幅や顔の比率が異なり、特に斜め後ろの長い束と背面の毛先は輪郭を簡略化した。各方向の隠れた根元や束の奥行きは今後の立体検証対象。

再出力はこのディレクトリで JDK 25 の `java Hair.java 8`、`java Sheets.java`、Node.js の `node guide.cjs` の順。確認画面はスクリプトの構文まで検査。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[CC BY 4.0](../../LICENSE.md)。上記の同作品の全身原画を基に髪の描画と色分け、関節ガイドを追加した開発資料。
