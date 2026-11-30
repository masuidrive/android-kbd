# 実装と検証メモ

## Checklist

- [x] キャンバス一覧のサムネイル枠を正方形にし、新規ページの形と見た目を一致させる。
- [x] ペンと消しゴムの選択状態を色でも見分けられるようにし、Androidとモックを揃える。
- [x] 修正をv0.16.3の直接APKと製品ページへ反映し、再取得した成果物と公開画面を確認する。

v0.16.3追加修正: 新規ページの保存・描画・PNGは既に正方形だったが、一覧は3列の横長50dpタイルだった。枠だけ正方形にし、旧5:2画像も`contain`相当で比率を保つ。選択中のペンは既存の青、消しゴムは赤系に分けた。Android focused testは成功。実IMEのペン・消しゴム・正方形一覧を`evidence/drawing-*-native.png`へ撮影。モックは412pxで111px角、840pxタブレットで244px角を測定し、Light/Darkの消しゴム色を確認した。Kotlinの重複検出は`similarity-generic`がKotlin非対応のため実行不能だった。
最終コードSHA `8b81cc08f4d180c8cfd1ccd4a5339d03371cbe4d`で`ANDROID_HOME`と`JAVA_HOME`を指定した`scripts/test-all.sh --parallel --connected`は3/3 PASS、エミュレータ接続テスト36件成功。実IMEの画面確認はエミュレータで、物理端末では未確認。
v0.16.3のGitHub Releaseは直接APK1件。再取得APKは38,928,309バイト、SHA-256 `6c13e43bed51675dae671ba3cae1888893c3414edc75dc9888c0e5deb6657b03`でローカルと`cmp`一致。package `com.masuidrive.gestureime`、versionCode 59/versionName 0.16.3、arm64-v8a、minSdk 28、権限はRECORD_AUDIOと自動生成DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION。製品サイトcommit `df81a3be5b7ea57a51ce1198a70fd0963f117040`をPages APIが`built`と返し、公開4ファイルはコミットとbyte一致。公開モックは412pxで`あ`タップ・上フリック`う`、正方形90px角、ペン青・消しゴム赤系、840pxタブレットで正方形228px角・かなタップ成功。両幅に横はみ出し・欠落画像・page errorなし。PDHの人間による実機検収待ちなのでticket closeは行わない。

- [x] ＋長押しで直接一覧を開き、キャンバス長押しで削除確認を出す。削除後も最低1枚を残す。
- [x] Darkの選択中「全」を黒文字にし、消しゴムパレットをアイコンの高さへ揃える。
- [x] 画像送信ボタンを上矢印にし、画面と説明の表記を揃える。
- [x] 最新変更を検証し、APKと製品ページを本番公開して再取得・公開面を確認する。

正方形ページのレビューで、白いキャンバス外の余白から描き始めると座標が端に丸められて線が保存される問題を発見。Androidとブラウザモックの両方で、描画領域外からの開始を拒否する。Androidには実ViewへのMotionEvent回帰テストを追加した。
`DrawingPanelGestureTest` のfocused実行は成功。ブラウザの261×261pxページを344×261px領域に表示した状態で、ページ外の左余白をpointerdown/upしても保存データが変化しないことを確認した。
最終コード `823090f` の `scripts/test-all.sh --parallel --connected` は3/3 PASS。初回はこのcheckoutで`ANDROID_HOME`未設定のためAndroid gateが起動前に停止し、SDK環境変数を指定して再実行した。直前のコードSHA `0b9233b` では接続テストの既存フレーク1件が初回失敗・同SHA再実行成功。修正コミットの独立レビューはCritical/Majorなし。エミュレータの実IMEで描画画面、＋長押しの一覧、サムネイル長押しの削除確認を撮影した（`evidence/v0162-native-*.png`）。実機確認ではない。
GitHub Release `v0.16.2` へ直接APKを公開。再取得APKは39,003,491バイト、SHA-256 `24c05d0fb34729e174e083284ec3da6dd6b3f3f3d09445f4709b7af3a0b68e88` でローカル成果物と`cmp`一致。package `com.masuidrive.gestureime`、versionCode 58/versionName 0.16.2、arm64-v8a、minSdk 28、権限はRECORD_AUDIOと自動生成DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION。ソースbranchは`5c098d5`までpush。
製品サイトcommit `377e5d435a3b69351243c6dc6e379a266c9aeb47`。公開前に4ファイルを`site/`とbyte比較し、Pages APIが同SHAを`built`と返した後、公開index/mock/manual/stylesをbyte比較して一致。公開モックは412pxでかなタップ`あ`・上フリック`う`、840pxでかなタップ`あ`。両幅で横はみ出し・欠落画像・page errorなし。PDH独立判定と人間による実機検収は別途保留のためticket closeは行わない。

- [x] 新規ページの保存・表示を正方形にし、旧5:2ページを維持する。
- [x] ペンと色指定消しゴムの先端に選択色を表示し、minimapに薄い枠を表示する。
- [x] 画面のスクリーンショットを作り、正方形と選択色を目視確認する。

- [x] 承認された縦ツールバー案に使うAndroidのアイコン部品を用意し、既存のアイコン資産・ライブラリの有無を確認する。
- [x] ペン長押しで使う6色と4段階の太さを、既存の保存済み7色の読み込みを壊さない形で部品化する。
- [x] 承認されたサンプルから、操作と既存データとの互換条件を仕様へ整理する。
- [x] ＋長押しのキャンバス一覧、Undo長押しのRedo、ペン・消しゴム選択、右上の×、描画中に隠れる右下ミニマップをAndroidへ統合する。
- [x] 同じ配置と操作をブラウザモックへ統合し、マニュアルと製品ページを更新する。
- [x] v0.16.1でビルドし、ネイティブ・モック・仕様を一致させて実機経路を検証する。
- [x] 公開承認後、製品ページのAPKリンクと版表示をv0.16.1へ同期する。候補版の間は公開済みv0.15.40へのリンクであることを明記する。

## 追加の判断

- 利用者は縦ツールバー、6色と4段階の太さ、長押し操作、白い描画領域への×とミニマップの重ね表示、キャンバス一覧の画面案を承認した。前回の依頼では最初に部品を用意し、次の依頼で画面統合とビルドを承認した。
- 既存のAndroid UIに汎用アイコンライブラリはなく、4個のベクター資産とTextViewの記号を使う。サンプルの線アイコンは独自SVG。外部依存を増やさず、Androidベクター資産を共通部品として追加する。
- 部品は `DrawingControlParts.kt` と7個の新しい `ic_drawing_*.xml`、既存のペンアイコン `ic_drawing.xml`。色選択は保存データの色番号0/1/2/4/5/6を表示し、従来の黄（番号3）は読み込み可能なまま残す。太さは0.0045/0.009/0.017/0.028の4段階で、従来の太さ0.009を既定にする。
- `JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.17/libexec/openjdk.jdk/Contents/Home ANDROID_HOME=/Users/masuidrive/Library/Android/sdk ./gradlew :app:testDebugUnitTest --tests 'com.masuidrive.gestureime.drawing.DrawingControlPartsTest' --no-daemon` → `BUILD SUCCESSFUL in 11s`。2件の部品テストでアイコン読み込み、長押しラベル、保存色番号、太さの順を確認。
- 利用者は新画面で旧「ページ全消去」を廃止すると回答。通常の全色消しゴムと色別消しゴムは残す。これは過去のACからページ全消去を削除する明示の再合意として記録する。
- 2026-11-30: 利用者がサンプル案の実装を指示し、最初に仕様整理を要求。保存画像の5:2比率を変えず、表示領域は白で埋める表示方式を採用する。これにより古い絵の縦横比と色番号を維持し、余白の暗い帯を出さずにパン・ズームとミニマップで全域を見られる。旧「ページ全消去」は廃止する回答を受けた。
- AC読み手はWhat冒頭とAC全件だけで完成像を復元できると判定。6色の選択と7色の保存履歴は移行互換として理解可能と報告した。
- 新UIの focused Robolectric test 10件が成功。親Viewのhit-testを通す実 `MotionEvent` で＋、ペン、消しゴム、Undoのタップと長押しを検証。長押し後のタップ重複、2本指の残り1指による誤描画、旧黄色(index 3)の表示と6色選択のみの両立を確認した。
- 2026-11-30 12:34: v0.16.1 debug APKをAndroidエミュレーターへインストール。412dp相当で通常キーボードから描画面へ切り替え、＋長押し→一覧を観察。840dp相当で描画面、ペン長押しの6色・4太さを観察。両幅ともキーボードの高さを維持し、画面下にはみ出していない。物理端末の証拠ではない。ローカルWebは412/840pxで描画面278px、通常キーボード278px、横はみ出しなし。右上×で復帰を実操作した。
- 840dp相当の実IME描画面へADBのスワイプを送り、キャンバスと右下ミニマップの両方に同じ線が現れた。画像入力テスト欄への貼り付け後、テストアプリに「画像を受信: 1024×409 PNG」と表示された。検証用スクリーンショットは `/private/tmp/md-kbd-native-stroke-840.png` と `/private/tmp/md-kbd-native-paste-result-840.png`。エミュレーター証拠であり物理端末証拠ではない。
- 独立コードレビューはCritical 0、Major 4件。nativeの一時UIが再表示時に残る、複数の長押し入口が重なる、一覧表示中もtoolbarが操作できて内容が古くなる、サイト説明の版表示が公開版と混ざる。修正後に同じ再現手順を検証する。
- 既知4件を修正し、独立レビュアーの再検査でCritical/Majorなし。nativeは閉じる/再表示時の一時UIを消し、長押し入口を排他化、一覧をパネル全体の前面に配置した。サイトは次期v0.16.1候補と現行の公開v0.15.40を明記した。一覧中に背後の貼り付けボタンを押すMotionEventテストへ `onPaste` 呼び出し回数0の照合を追加し、描画focused test 11件が成功した。
- 全体試験1回目は既存の `ImeHideBarTest.privateEditorSwitchesToItsDedicatedEmptyPickerWithoutReusingPublicPicker` が1件失敗（line 203）。同テスト単独の再実行は成功。2回目はAndroidのunitと接続テストが進んだが、新規 `DrawingToolButton` の `AppCompatCustomView` lint errorで失敗した。`AppCompatImageButton` へ変更し、同じ条件で再実行する。
- 製品SHA `1fc4ac0e0b6844cf17703b0a86310829aa78bb21` の `ANDROID_HOME=/Users/masuidrive/Library/Android/sdk scripts/test-all.sh --parallel --connected` はfast-checks、PDH skill links、Android unit/lint/APK/connectedの3ゲート全件成功。接続試験36件を含む。旧絵文字ピッカーの単発失敗は再現せず、結果は初回fail・最終passとして残す。
- v0.16.1の試験対応を `tests/coverage.tsv`、観察を `evidence.md`、画像7枚を `evidence/v0161-*.png` に記録。正式PDH検収は `OPENAI_API_KEY` 未設定で未実施。前候補版の `coverage-results.json` と `suite-pass` は新候補への検収結果ではないため、正式検収前に収集・更新する。物理Fold実機は未接続。検証用エミュレーターとローカルWebサーバーは停止した。
- Kotlin変更に対する `similarity-generic` は、環境にある実装の対応言語が Go/Java/C/C++/C#/Ruby に限られ、Kotlinを受け付けないため実行できない。Androidの重複と一貫性は別のコードレビューで確認する。

- 変更範囲: Android app、IME service、custom view UI、unit tests、テスト用入力画面、仕様、ブラウザモック、マニュアル。
- 描画は正規化座標の線と消去操作で保存。7色のレイヤーを固定順で合成し、ペンの不透明度は約88%。色別消去は指定レイヤーだけを消す。貼り付け時に白背景のPNGへ変換する。
- 履歴は新規作成で先頭へ置き、11枚目で最後を削除。選択だけでは順序を変えず、編集で先頭へ戻す。
- Android単体テスト391件は成功。画像貼り付けはエミュレーターの画像対応テスト欄で「画像を受信: 1024×409 PNG」を確認し、実際に渡したPNGに保存済みの線があることを目視照合した。物理端末の観察は未実施。
- 412dp相当のネイティブ表示と840dp相当の表示、ブラウザモックの412pxと840pxの配置を確認。サイトのソースと保存用モックは同一に保つ。
- 現時点の残作業: PDH正式検収とhuman review。物理Fold実機は未接続。
- 実IMEで7色の線を描画したところ、標準の消しゴム色PopupMenuは選択直後にIMEのフォーカスを変え、描画面を閉じた。色選択をツール行内の「全」+7色へ変更し、同じ画面内で選べるようにした。エミュレーターで長押し後も描画面が残り、赤だけを消して残り6色が残ることを確認した。証拠は `evidence/seven-colors.png`、`evidence/eraser-choices.png`、`evidence/red-erased.png`。

## 2026/11/30 公開指示

利用者が、OPENAI_API_KEYを要するPDH独立判定を実行せずに本番APKを公開するよう明示指示。独立判定と実機での人間レビューは保留と明記し、ticketはcloseしない。すでに完了した全テスト、review、emulator/browser観察を公開の根拠とする。

## 2026/11/30 公開結果

- GitHub Release: https://github.com/masuidrive/android-kbd/releases/tag/v0.16.1
- 直接APK: https://github.com/masuidrive/android-kbd/releases/download/v0.16.1/gesture-ime-v0.16.1.apk
- 再ダウンロード済みAPK: `/private/tmp/md-kbd-v0.16.1-download/gesture-ime-v0.16.1.apk`、38,979,020 bytes、SHA-256 `44bf3858c0e37607bd87da02d8080c019548158e1bb96a21fb53f5f34e50a68f`、ローカルビルドとcmp一致。package `com.masuidrive.gestureime`、versionCode 57 / versionName 0.16.1、arm64-v8a、Android 9+、`RECORD_AUDIO`。
- 製品サイト: `masuidrive/masuidrive.jp` の `5b0b79c7bdc8240719913b0dc7c80b3474f7d6a9`。Pages APIは同SHAをbuiltと表示。公開index/manual/mock/stylesをコミットとbyte比較して一致。
- 公開モック: 412pxで「あ」タップ→「あ」、上フリック→「あう」、Enter確定、お絵描き画面表示を確認。840pxで描画画面から戻り、両幅で横はみ出し・resource errorなし。
- PDH独立判定と実機人間レビューは保留。ticket closeは行わない。

## 2026/11/30 追加の画面修正

利用者が新規ページを正方形にすることを明示指定。旧5:2ページは保存データに比率がないため5:2として読み込み、新規ページは比率1として保存する。選択色をペン・色指定消しゴムの先端に表示し、ミニマップの輪郭を薄く表示する。
- focused Android単体テスト `DrawingDocumentTest` / `DrawingControlPartsTest` は成功。Browserモックで＋を押した直後の保存比率は1、画面キャンバス261×261px、ミニマップ82×82px。赤を選んだペン・消しゴムの先端と枠付きミニマップを `tickets/261129-131337-drawing-layer/evidence/drawing-square-preview.png` に撮影。
- 最終変更で `DrawingDocumentTest`、`DrawingControlPartsTest`、`DrawingPanelGestureTest` のfocused test 12件が成功。正方形の外側はキーボード背景色になるため、minimap非表示の旧テストを実際の背景色と表示色の差を検証する形へ更新した。

## 2026/11/30 アイコンの選択色調整

利用者の指示で色丸を半径3.5dpから5dpへ拡大し、Androidでは画像の描画前、モックではSVG pathの前に置く。線が色丸の手前に出る見え方を確認する。

## 2026/11/30 v0.16.2 追加変更

- 利用者が＋長押しで一覧へ直行、一覧のサムネイル長押しで削除確認、Darkの選択中「全」の黒文字、消しゴムパレットの縦位置調整、画像送信ボタンの上矢印化を指示し、完了後の本番公開を承認した。最後のページを削除すると新しい正方形の白紙を作り、描画画面を空にしない。
- Androidの `DrawingDocumentTest` / `DrawingControlPartsTest` / `DrawingPanelGestureTest` はfocused testで成功。実ViewへのMotionEventで＋長押し、サムネイル長押し、削除確認のキャンセル・削除・最後の白紙作成、Darkの全消去文字色とパレット位置を確認。
- ブラウザモックは＋長押しで一覧へ直行しページ数不変、サムネイル長押しで確認表示、キャンセル時は保存維持、最後の1枚を削除後は比率1の白紙1枚。Darkで「全」はrgb(0,0,0)、パレット上端と消しゴムキー上端は一致。画像送信は上矢印SVG。証拠 `evidence/dark-eraser-palette.png` と `evidence/drawing-delete-confirmation.png`。
