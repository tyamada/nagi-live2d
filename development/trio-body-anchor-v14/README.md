# 凪｜合成確認版 v14　顔の左右往復

[全身と顔の拡大動画](turn.mp4)（1920×1080、30fps、97コマ）／ [抜粋](sheet.png)（F0・24・47・49・72・96）。素体基準の正面合成。制服はv13の部位別配色と裏側非表示を維持。独自描画による開発確認版。Cubismへの組み込みとほかの5モーションは検査対象外。

## 工程3

[合成v13](../trio-body-anchor-v13/README.md)の旧側頭部補完面をRootから削除。後ろ髪、素体と制服、T1・T2、頭頂補正、長い横髪、短い横髪、前髪の順で描画。独立リグv1の輪郭と[原画着色パーツv8](../trio-temple-parts-v8/README.md)の制御を使用。既存3モデルと合成v1〜13、側頭部原画v1〜5、骨格v1〜14、独立リグv1、着色v1〜8は変更せず、待機姿勢と骨長を維持。

v8が旧面から参照していた耳の保護判定は[保護画素](earMask.csv)に事前記録。顔領域の左上は(442,40)、indexは幅300での行優先番号。再生時には旧面も旧画像も重ねない。検査用にTなしの別バッファで遮蔽を測り、本描画に同じ画像を二重に加算しない。手前の髪の内側を保護し、T2の縁だけv7の肌色残留補正を維持。

## 結果

- [全97コマ](frames.csv) で挿入箇所は1回。F1〜47はT2、F49〜95はT1を各1回、F0・48・96は追加描画なし。両束の同時描画・同一束の重複描画は0。F24のT2は1172画素、F72のT1は3095画素。面積はTなしとの色差が生じた画素数。F0とF96の顔領域は一致。
- 圧縮前の顔領域300×300を[v8の照合値](reference.csv)と比較し全コマ一致。領域外への描画差、保護対象の耳・目・眉の変更、検査範囲の肌色の隙間は0。[遮蔽](mask.csv) はv8と一致。frontEdgeは手前の髪との境界に沿う色補正で延べ798画素、毛束内部の変更は0。全ての半透明画素の見た目を保証する検査ではない。
- [耳・前髪・横髪](ear.csv) と[頭部位置・制服裏面](surface.csv) はv13と一致。[モデル間の重なり](review.csv) は初期化用のwave-000を除いて照合。髪と頭部、髪と制服、制服と素体の重なりを維持。visibleHairは従来の毛束の所有画素で、Tの寄与はframes.csvで別集計。
- [96区間](steps.csv) はTの面積差・輝度差総和の変化をv8と照合。最大面積差はF56→57の247画素。全身の連続画像間の平均RGB差について、v13との差は最大0.00226未満。全数を数値検査し動画の代表6コマを目視確認。

## 再現

制作時のTrio13（コンパイル済み）、TempleParts2、TempleParts8と中間資料を維持し、これらと同じ階層に空の作業フォルダーを用意。prepare.pyをそこで実行し、Root.java、Check.java、verify.pyを本版からコピー。Referenceは耳保護とv8照合値を作る事前検査専用。描画は本版のクラスをTrio13より優先する。以下のDEVはdevelopmentの絶対パス。

~~~powershell
javac -encoding UTF-8 Reference.java Controller.java
java Reference
javac -encoding UTF-8 -cp ".;../Trio13" -sourcepath . Mix.java Root.java Check.java Controller.java PanelsT.java Temple14.java
java -Xmx2400m -cp ".;../Trio13" Render "$DEV" sample
python verify.py "$DEV"
~~~

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[作品](https://github.com/tyamada/nagi-live2d)・[CC BY 4.0](../../LICENSE.md)。同作品の3モデル、描画処理、OpenAI ImageGen由来の着色素材を使用。
