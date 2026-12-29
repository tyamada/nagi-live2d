# 公開元移行計画 v1

基準は [旧公開元の固定版](https://github.com/tyamada/manga-prompt-kit/tree/113e50cfac9921575b2caa190121fb169c07a99a/live2d/nagi)。この時点の公開ファイルを保存します。旧Git履歴は旧公開元に残ります。

1. 主要版、原画、利用条件を掲載。main の docs/ で紹介・比較動画・検索用索引を公開し、旧ページの凪の見出し124か所を引き継ぎます。[移行台帳](MIGRATION.csv) の copied は同一、adapted は案内を編集、original は旧版参照です。ハッシュはすべて移行前の値です。
2. [移行資料のプレリリース](https://github.com/tyamada/nagi-live2d/releases/tag/archive-113e50cf) に旧版全体を43分割して収録します。[GitHubの容量指針](https://docs.github.com/en/repositories/creating-and-managing-repositories/repository-limits)を考慮し、重複する実体を一度だけ収録します。開発中の記録を含みます。
3. INDEX.csv の path が復元先、part が nagi-NNN.zip の番号、entry がZIP内の項目です。必要なフォルダーで絞り込み、指定された項目を元のパスにコピーして bytes と sha256 を照合します。復元先には空のフォルダーを使用してください。LFS対象も実体を収録します。
4. 全分割の照合、復元試験、公開ページと配布先の確認後、索引・旧ページのリンクを順次更新します。切替確認まで旧公開元を維持します。未公開の作業データは公開対象と分けて管理します。

## 旧版の復元

[全版索引](https://tyamada.github.io/nagi-live2d/catalog.html) で対象のフォルダーを探し、[INDEX.csv](https://github.com/tyamada/nagi-live2d/releases/download/archive-113e50cf/INDEX.csv) と必要な番号のZIPを archive フォルダーに保存してください。リポジトリ直下で Python 3.10 以降の標準機能だけで復元できます。次は全身版 v17 の例です。

~~~sh
python restore.py archive restored --prefix development/nagi-fullbody-temple-v17 --list
python restore.py archive restored --prefix development/nagi-fullbody-temple-v17
~~~

1行目で必要な分割番号を確認し、2行目で新しい restored フォルダーに復元します。既存の出力先は上書きしません。全件を復元する場合は全43個を用意し、--prefix とその引数を省きます。展開後は約76 GBです。ZIPを単に展開しただけでは重複箇所が欠落します。

[分割ごとの照合表](https://github.com/tyamada/nagi-live2d/releases/download/archive-113e50cf/ARCHIVE-SHA256SUMS) と復元時のファイル照合を併用できます。旧版の参照経路も残しています。
