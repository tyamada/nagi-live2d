# 瀬尾凪　原画着色版 6モーション確認動画 v1

[通し版](Nagi-6motions.mp4)　[あいさつ](wave.mp4)　[説明](explain.mp4)　[お礼](bow.mp4)　[左右の重心移動](shift.mp4)　[顔の左右往復](turn.mp4)　[口の開閉](mouth.mp4)

左前45度、正面、右前45度を本人基準で並べた開発用の確認動画。1920×1080、30fps、無音、計511コマ（約17.03秒）。右上は各動作の0始まりのコマ番号と最終コマ番号。各開始位置は[一覧](motions.csv)に記録。全7本の解像度、フレームレート、コマ数と、通し版と各個別動画の復号画素が全コマで一致することを確認した。

[原画着色版・8方向v2](../trio-angles-v2/README.md)の素体・ヘアー・制服の合成映像を同期して再編集。正面は[原画着色版v7](../trio-preview-v7/README.md)由来。各方向は独自描画で、袖や手の位置に方向差がある。制服の色分け比較原画v11や境界の補助案は未反映。Cubismでの実機再生は未検証。配布モデルに変更なし。

再作成は Windows、メイリオ、FFmpeg、ffprobe、Python を使用。出力先で python render.py D を実行する。D は development の絶対パス。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[出典](https://github.com/tyamada/nagi-live2d)・[CC BY 4.0](../../LICENSE.md)。同作品の映像に方向名、動作名、コマ番号を追加。
