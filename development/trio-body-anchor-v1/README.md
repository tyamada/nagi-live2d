# 瀬尾凪　素体基準の合成確認版 v1

[6モーション連続](all.mp4) ／ [抜粋9コマ](check.png) ／ [コマ別の基準位置と裏面検査](surface.csv)

[あいさつ](wave.mp4) ・ [説明](explain.mp4) ・ [お礼](bow.mp4) ・ [左右の重心移動](shift.mp4) ・ [顔の左右往復](turn.mp4) ・ [口の開閉](mouth.mp4)

正面、1920×1080、30fps、無音。左は全身、右は同じコマの上半身拡大。部位の重なりを追えるように素体と制服の識別色を残した。右の拡大枠から外れる手先や足元は左で確認できる。

## 位置と表示

- [素体メッシュv21](../base-mesh21-motion-v1/README.md)の正面投影を基準にした。素体の姿勢と関節位置には制服側から補正を加えていない。
- [ヘアー確認版v4](../hair-pre-common-preview-v4/README.md)の頭部移動を素体の頭部移動に合わせ、後ろ髪と手前の髪の間に人物を描画した。
- [制服確認版v3](../uniform-pre-common-preview-v3/README.md)の正面メッシュで、左右の袖を素体の肘と手首に合わせ、ソックスの履き口をすねの中心に寄せた。おじぎで顔が襟より手前に来るようにした。
- 制服の各三角形は投影後の頂点の並びで表裏を判定し、裏向きと面積ゼロを除外した。さらにスカート内のシャツ裾左右、隠れる前立てとボタン2個を描画対象から外した。元の裾の長さと各モデルのデータは変更していない。

## 確認範囲

全511コマで素体と制服の動作名・コマ番号を照合。surface.csv の座標は拡大縮小前の1184×1586画素、左上原点。頭は待機からの変位、手首は絶対位置。culledTriangles は裏向きまたは面積ゼロで除外した制服の三角形数、hiddenPixels は非表示指定の5層が描画マスクに残った画素数。全コマで後者は0。個別動画の復号画像を連続動画の該当区間と全コマ照合した。

正面からの合成確認用。奥行きは部位ごとの重なり順で近似している。肘の内側や手首の境界に折れや段差が残る。実機用モデルの更新や他方向の判定は含まない。

## 制作環境

制作作業用の HairCheck 内に専用フォルダを作り、ヘアー確認版v4の Hair、Update、Response、Temple と guides.txt、nodes.txt、fit.csv、制服確認版v3の Inspect、Follow、素体メッシュv21の transforms.txt を使用。本版の Java と motions.csv を配置する。元の ModelAudit/Mesh21 の source.bin と project.txt、UniformMesh6 の描画用データ、HairMotion3 と HairMotion15 の draw.txt が必要。Java 21でコンパイルし、Render に development のパスを渡して実行後、Pythonで film.py を実行。FFmpeg とメイリオ使用。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[出典](https://github.com/tyamada/nagi-live2d)・[CC BY 4.0](../../LICENSE.md)。同作品の素体・髪・制服のデータおよび描画処理を使用し、位置と表示順を調整して合成確認映像を制作。
