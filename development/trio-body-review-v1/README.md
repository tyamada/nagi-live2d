# 瀬尾凪　素体正面動画 v1

[全6動作](all.mp4) ／ [代表コマ](six.png)

[共通座標v5](../trio-common-v5/README.md)の顔と表情を使用。髪と制服を外し、部位別の色、半袖シャツ、パンツ、裸足を表示した開発用の独自描画。骨格やモデルの既存版に変更なし。Cubismでの実機検査は含まない。

|動作|通し開始コマ（0起点）|コマ数|
|---|---:|---:|
|[あいさつ](wave.mp4)|0|82|
|[説明](explain.mp4)|82|85|
|[お礼](bow.mp4)|167|81|
|[左右の重心移動](shift.mp4)|248|103|
|[顔の左右往復](turn.mp4)|351|97|
|[口の開閉](mouth.mp4)|448|63|

1184×1586、30fps、無音。6本と通し版で復号後の全511コマが順に一致。各動作の代表コマを目視確認。v5の作業コピーでBare.javaを本版に差し替え、コンパイル後 java -Dbare=true Wardrobe D/uniform-skeleton-v16 front を実行し、python check.py で連結・照合する。Dはdevelopmentの絶対パス。制作中間入力はv5と同じ。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[出典](https://github.com/tyamada/nagi-live2d)・[CC BY 4.0](../../LICENSE.md)。同作品の共通座標v5から素体のみを描画。
