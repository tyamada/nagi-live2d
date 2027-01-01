# 凪 正面顔メッシュ・リグ v29 FREE版

[編集用モデル](NagiFace-v29-FREE.cmo3) ／ [Viewer用モデル](runtime/NagiFace-v29-FREE.model3.json) ／ [割り当て一覧](bindings.csv) ／ [v28との差](diff.csv)

[正面顔v28](../trio-face-mesh-v28/README.md)のFREE版を基にした顔単体の開発版。全層版、全身の骨格と待機姿勢、各モデルと合成確認版には変更なし。

## 変更

FaceTurn（ParamAngleX）の下に8×8のワープデフォーマを2個追加。FringeVisibilityに前髪表示（ParamFringe）、IrisVisibilityに左右の虹彩・瞳孔・光の計12メッシュの目の開きに応じた不透明度（ParamEyeOpen）を移した。前髪の角度と毛先の遅れ、虹彩の角度と視線は各メッシュで制御。パラメータは全体で8個。保存後の直接割り当ては0個が29件、1個が33件、2個が41件で、メッシュ100個とデフォーマ3個を確認した。

## 実機確認

Cubism Editor 5.3.05 FREE版で別名保存し、SDK 5.3向けにmoc3、2048角のテクスチャ1枚、モデル設定、表示情報を書き出した。モデル設定にv28のモーション参照を追加。Cubism Viewer (for OW) 5.3.05でruntime内のmodel3.jsonを開き、motionsから各ファイルを選択して再生。

- turn では正面から画面左、右、正面への復帰を確認。
- mouth では閉眼時と開眼時の開口、終了時の閉口を確認。
- hair-turn でも両方向で前髪を表示。側頭部・後ろ髪を含む全身合成は対象外。

実機では再生中の代表姿勢を目視した。横向きで遠い目の周囲の陰影が強く見える。Viewerの全コマの画素一致やF72の肌色8画素は未検証。

## 保存後のデータ検査

v28と同じ制作環境と入力で、nagi.Faceの引数にdevelopment、free、保存済みcmo3を指定して読み直す。BIND行をbindings.csvに記録。controls.csvの左右往復97コマと口の開閉63コマを評価し、v28 FREE版のmotion.binと比較。前髪の親は非表示と表示をそれぞれ確認し、表示時に比較。虹彩は親の不透明度を乗算。頂点成分の差は最大0.00006104px、不透明度差は最大0.000000179、乗算色差は0。turn-000は全項目で差0。三角形の頂点順は一致。Editor保存後のUVは画像寸法を64単位で切り上げて画素換算し最大差0.000031px。mesh.csvのtextureDiffは元の画素とアトラスの差で、全100行の値はv28と同じ。SDKは同梱しない。

© 2026 こまいろ日和（Komairo Hiyori）／校内くらし試作部。[凪](https://github.com/tyamada/nagi-live2d)の[正面顔パーツv2](../trio-face-parts-v2/README.md)と正面顔v28を使用・改訂。[CC BY 4.0](../../LICENSE.md)。
