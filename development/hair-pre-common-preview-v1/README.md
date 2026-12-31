# 瀬尾凪　共通座標導入前のヘアーモデル確認動画 v1

[髪のみ](all.mp4) ／ [原画着色と毛束の色分けを比較](compare.mp4) ／ [代表コマ](check.png)

[原画着色版 v2](../trio-color-review-v2/) の正面描画で素体と制服を非表示にした開発用プレビュー。髪の動作v19と部位補正用のImageGen原画v22を使用。共通座標の補正は適用していない。顔や胴体で隠れていた後ろ髪も見える。Cubism実機での収録や新規の物理演算は行っていない。

|動作|コマ数|圧縮前の異なる画像数|
|---|---:|---:|
|[あいさつ](wave.mp4)|82|1|
|[説明](explain.mp4)|85|1|
|[お礼](bow.mp4)|81|80|
|[左右の重心移動](shift.mp4)|103|101|
|[顔の左右往復](turn.mp4)|97|96|
|[口の開閉](mouth.mp4)|63|1|

あいさつ・説明・口の開閉では頭の基準位置が動かず、元の Hair.java の bend が変形前の輪郭をそのまま返すため、髪だけでは静止する。比較版の F は各動作で0から始まる。

全511コマ、30 fps、無音。全コマで24束の描画記録を確認し、両配色で[外接範囲](front.csv)が一致し画面内に収まること、通し版と個別版の全復号画像が一致することを検査した。毛束同士の遮蔽で全束の全域が見えるとは限らない。

再出力には Windows、メイリオ、JDK、Python、FFmpeg と制作時の中間データが必要。作業用フォルダに原画着色版v2の Hair.java と guides.py で出力した guides.txt、nodes.txt を置き、2階層上に HairMotion3 と HairMotion15 の draw.txt を各フォルダ内に配置。javac -encoding UTF-8 Hair.java Angle.java Update.java の後、java Angle front、java Angle front colors、python film.py の順で実行する。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[出典](https://github.com/tyamada/nagi-live2d)・[CC BY 4.0](../../LICENSE.md)。同作品の描画処理から髪を単独で出力し、比較版に動作名とコマ番号を追加した。
