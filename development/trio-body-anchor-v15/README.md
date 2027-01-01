# 凪 合成確認版v15　工程4

[6モーション通し](all.mp4) ／ [全身と上半身](sheet.png) ／ [頭部抜粋](heads.png)

正面、1920×1080、30fps、制服は部位色。素体基準の検証用描画。既存の骨格・待機姿勢・素材と制服の裏面非表示を維持。Cubism実機と他方向は対象外。

|動画|コマ数|区間数|側頭部の確認|
|---|---:|---:|---|
|[あいさつ](wave.mp4)|82|81|頭部基準点固定、腕を上げたときの遮蔽|
|[説明](explain.mp4)|85|84|頭部基準点固定、腕との重なり|
|[お礼](bow.mp4)|81|80|最大45度前傾。頭頂の補正・輪郭検査値はv13と一致|
|[左右の重心移動](shift.mp4)|103|102|頭部移動に追従。隣接最大3.95px|
|[顔の左右往復](turn.mp4)|97|96|T2はF1〜47、T1はF49〜95。F0・48・96は両方非表示|
|[口の開閉](mouth.mp4)|63|62|頭部基準点固定、発話中の遮蔽|

## 検査範囲

- [全511コマ](all-frames.csv)と[505区間](steps.csv)を機械照合し、代表コマを目視。モーションの境目は集計外。各動画を復号してコマ数を確認。個別版は通し版から再圧縮したため画素照合は圧縮前に実施。
- [追跡](track.csv)は左右各17点の投影範囲による遮蔽推定。boneErrorは前傾回転前後のYZ平面の節間距離差。全身骨長の再推定は行っていない。skinCandidateは追加描画前の耳より上の指定頭部面で前景に隠れない肌色候補。頭頂や耳全域は含まない。
- 横回転のない414コマは候補0、v8制御の表示量0、追加描画0。前傾は検査範囲に反映し、専用の新規髪形状は加えていない。[重なり・前後差](review.csv)はこの5動作でv13と一致。[素体・制服接続](surface.csv)は全511コマでv13と一致、裏面露出0。
- 横回転時は推定値より[実描画](frames.csv)・[遮蔽](mask.csv)を優先。v14の圧縮前画像ハッシュと97件一致。旧補完面を併用せず各束最大1回。検査対象の隙間、目・眉・耳の保護領域変更、毛束内への侵入は0。補完前の肌色候補は最終的な隙間ではない。[表示面積の変化](turn-steps.csv)は最大T1でF56→57の247画素、T2でF14→15の112画素。v8の変化を維持。

## 再現

制作時のコンパイル済みTrio13、Trio14の作業資料、TempleBone14、TempleParts2などの中間資料と同じ階層に新しい作業フォルダーを用意し、本版のTrack.javaとPythonファイルを配置。DEVはdevelopmentの絶対パス。

~~~powershell
python prepare.py
javac -encoding UTF-8 -cp ".;../Trio13" -sourcepath . Mix.java Root.java Check.java Controller.java PanelsT.java Temple14.java Track.java
java -Xmx2600m -cp ".;../Trio13" Render "$DEV" sample
python review.py "$DEV"
python clips.py
~~~

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[作品](https://github.com/tyamada/nagi-live2d)・[CC BY 4.0](../../LICENSE.md)。同作品の3モデル、描画処理、OpenAI ImageGen由来の着色素材を使用。
