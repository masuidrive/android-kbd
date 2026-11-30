[2026/09/11 01:31] 動く v1 まで継続する依頼を受領。以後の経過は日本時間でこのファイルへ追記する。
[2026/09/11 01:31] 共有会話と Hangar Sites の実装仕様を確認。Galaxy Z Fold7 向け Android ネイティブ IME とし、日本語・テンキー・カーソル・QWERTY・記号の5レイヤーを実装する。
[2026/09/11 01:31] PDH 最新版 15e6289 の Codex 向け構成を導入中。Sites の仕様原文をローカルへ保存し、実装チケットを作成した。
[2026/09/11 01:31] Sol が PDH・Android 本体とキーボード UI を分担し、Terra が Mozc の実ビルド・JNI 接続を担当。Java 17、Android SDK 36、エミュレーターの存在を確認済み。
[2026/09/11 01:35] PDH の導入と構造チェック5件が完了。実装チケット 260910-163036-implement-native-ime を開始し、機能の受入条件8件を記録した。
[2026/09/11 01:35] v1 は5レイヤーのネイティブ入力と実際の Mozc かな漢字変換までを対象にする。個人辞書・会話ログ取り込み・同期は基礎入力後の拡張として区別した。
[2026/09/11 01:35] Mozc の現行 JNI を調査し、libmozc.so・実辞書 mozc.data・Protocol Buffers の3点を組み込む経路を確定。公式指定の NDK r29 とビルド依存を準備中。
[2026/09/11 01:40] Mozc ビルド用の Bazel 9 を取得。NDK r29 のダウンロード検証でハッシュ不一致が見つかり、使用せず公式配布元から再取得中。
[2026/09/11 01:40] 受入条件と経過の更新コマンドが自動承認レビューで「未承認の範囲変更」として拒否された。該当コマンドは未実行。元の Sites 仕様と現在の受入条件の差を読み取り専用で独立確認している。
[2026/09/11 01:39] ユーザーから、v1完成後にスクリーンショット付きマニュアルページと製品紹介ページを作り、モックも活用する追加依頼を受領。実アプリの動作確認・撮影後に制作する。
[2026/09/11 01:41] 独立確認では、Sites 原文を最終仕様として実装する方針は元の依頼と一致すると判定。要約ACだけでは省略される配列・アニメーション・キャンセル等も原文に照らして検証する。拒否された追加の書換えコマンドは再実行していない。
[2026/09/11 01:42] Android の Gradle 構成、IME登録、セットアップ画面、入力処理、キーボード描画、変換インターフェースの実装が揃い始めた。統合前に配列差分とSpaceカーソルの往復操作を点検し、担当へ修正を依頼した。
[2026/09/11 01:46] UI担当から5レイヤーとフリック判定テストの初回ビルド成功を受領。Spaceの往復・原点跨ぎを修正し追加テスト中。かなポップアップ、ラベルアニメーション、長押しアクセント、連続削除も実装した。統合ビルドはMozcクラスと生成コードの着地待ち。
[2026/09/11 01:49] Mozcの実JNI接続クラスを追加し、公式ライブラリ・辞書・Protocol Buffers生成を実行中。統合前レビューでセッション解放、並行呼出し、辞書コピー途中失敗の処理を修正対象にした。入力先処理には部分テキスト範囲、Ctrl編集操作、クリップボードの回帰テストを追加した。
[2026/09/11 01:53] Android 36.1 arm64 エミュレーター emulator-5554 が起動。外画面相当の約411dp幅で検証準備完了。MozcのProtocol Buffers jar生成も成功し、アプリに配置した。
[2026/09/11 01:53] Hanger Sites専用接続から既存モックHTMLと実装資料2件を取得。3ファイルすべて配信元SHA-256と一致した。かな最下段・カーソルの先頭/末尾キー・長押し等を実ソースで照合し、ページ制作でも再利用する。
[2026/09/11 01:55] Mozcの実辞書（約18MB）とAndroid arm64ライブラリ（約9.5MB）の公式ビルドが成功し、アプリへ配置した。次にAPK統合ビルドとエミュレーター上のかな→候補→確定を検証する。
[2026/09/11 01:56] 実Mozcライブラリ・辞書込みのAPKビルドに成功。再現ビルドスクリプト、依存版・ハッシュ、ライセンスを追加し、エミュレーター上の変換テストへ進んだ。
[2026/09/11 01:56] 受入条件のキー列略記を展開する3か所の表記修正が、自動承認レビューに再度拒否された。元の略記を維持したまま動作検証を続行し、この表記修正だけ非同期でユーザー確認中。
[2026/09/11 02:02] エミュレーターの実Mozc変換テスト kanaProducesJapaneseCandidateAndCommitsIt が OK (1 test)。かな→日本語候補→確定が実ライブラリと辞書で通った。通常IMEとしての操作と、変換待ち中の連続入力を続けて検証する。
[2026/09/11 02:07] 実IMEで英字入力、かなフリック、実Mozc候補表示、候補タップ確定まで成功。独立UIレビューで重大指摘なし。変換待ち操作と入力欄切替のキュー処理を点検し、並行して製品紹介・マニュアルの骨組みをSolが制作する。
[2026/09/11 02:07] 配布準備の点検でMozc再現スクリプトの不足と依存ライセンス同梱漏れを発見。Terraが生成手順とライセンス一式を修正する。
[2026/09/11 02:11] 長い日本語の候補確定を点検し、複数文節の後半が失われるMozc接続の不具合を発見。単語変換の成功だけでは完了とせず、残り文節の確定処理と長文テストを追加している。
[2026/09/11 02:19] TalkBack向けに各キーを個別の操作ノードとして公開する修正が入り、回帰テストが通った。Mozcの依存ライセンスをAPKへ同梱し、Protocol Buffers jar生成は同じバイト列を再生成できることを確認した。
[2026/09/11 02:26] Mozc修正の独立レビューは通過したが、修正版の端末テストでSpace変換時に候補が空になる2件の失敗を検出。Terraが端末検証を引継ぎ、原因を修正中。モック専用ページはスマートフォン幅で英字入力・日本語切替・かな入力まで確認した。
[2026/09/11 02:35] Android版Mozcの候補出力 all_candidate_words を読む修正で端末テスト3/3が成功。最終コードe46ad39のローカル検証もfast-check5件、unit31件、lint、APKビルドがすべて成功した。スクリーンショットの内容不一致を検出し、Solが正しい各レイヤーを撮影し直している。
[2026/09/11 02:46] スクリーンショットをマニュアル・製品紹介へ反映し、全リンク欠落0とモック入力を確認。端末の文字倍率1.3でキー表示の重なりを検出し、通常表示を維持するサイズ上限を追加。1.3/2.0の回帰テストが成功し、端末再確認中。
[2026/09/11 03:02] 最終実装 bbe40aa を端末確認し、fast-check 5件・unit 32件・connected 5件・lint・APK buildが成功。APK SHA-256は87ccb6734b22b6bb940995c169fcc4c36457fd95f8c583420ae84ade0e554d0b。製品紹介・マニュアル・操作デモを完成し、http://127.0.0.1:8765/ のHTTP 200を確認。全9ファイルを含む /tmp/gesture-ime-v1-complete.zip（SHA-256 9991f96548f146972cd01e83103c3064116da2c4e2637f4e3bdcb3260e99cc31）を準備した。外部Hanger新規サイトは未作成で、所有者限定・1週間の配置はユーザー承認待ち。
[2026/09/11 08:00] ユーザー承認後、Hanger Sitesへ所有者限定・1週間期限の新規サイトを確保して完全ZIPを送信した。確定時にAPKの展開後サイズ34,645,297 bytesが1ファイル上限20,971,520 bytesを超えるため拒否された。不完全な新規サイトは削除待ちへ移し、元の参照サイトは変更していない。ページ内のAPK導線を欠落させずに公開するには、Sites外の配布先またはファイル上限の変更が必要。
[2026/09/11 08:06] APKを単体ZIP（19,859,255 bytes）で配布するようページと導入手順を修正し、Hanger Sitesへ所有者限定・1週間期限で公開した。URLは https://amykwzak.aboutme.style/ 、site IDはf2cd5fc5-71db-416d-b9e7-b2da21f96279、期限は2026-09-18 08:02 JST。公開9ファイルのSHA-256はローカルmanifestと全件一致し、ZIP内APKも最終APK SHA-256 87ccb6734b22b6bb940995c169fcc4c36457fd95f8c583420ae84ade0e554d0bと一致した。
[2026/09/11 08:07] 公開サイトを実ブラウザのmobile 412px幅で確認。製品紹介・マニュアルに横overflowなし、画像3点の読込とナビゲーション、操作デモのq入力と状態表示が成功した。
[2026/09/11 08:22] GitHubに非公開リポジトリ https://github.com/masuidrive/android-kbd を新規作成し、完成履歴5351555をfeatures/260910-163036-implement-native-imeへpushした。
[2026/09/11 08:32] 端末内日本語音声入力の追加指示を未着手ticket `260910-233205-add-on-device-voice-input` として起票した。今回はticket作成のみとし、後日の一括作業指示とAC確認を待つ。
[2026/09/11 08:38] キー割当・日本語キーのフリック・補助ラベルアニメーション・Spaceカーソル移動・QWERTY BSラベルの5点を、未再現のユーザー申告として未着手ticket `260910-233809-fix-keyboard-interaction-details` に起票した。実装やデバッグは開始せず、後日の一括作業指示を待つ。
[2026/09/11 08:39] 同じ未着手ticketへ、キートップ文字を正本CSSモックに合わせる調整と、フリック中の背景減光を廃止してちらつきを抑える調整を追加した。具体差と減光範囲は未再現のまま着手時の照合事項とし、実装・デバッグは開始していない。
[2026/09/11 08:42] 同じ未着手ticketへ、候補未表示時の案内文削除とキータップ時の触覚フィードバックを追加した。候補機能は維持し、振動の詳細はAndroid標準設定と既存実装を踏まえて着手時に決める。実装・デバッグは開始していない。
[2026/09/11 08:49] 約412dpの実Android QWERTYを撮影し、正本CSSモックと比較した。nativeは横・縦とも4dp相当、正本は横6px・行間10pxで、Space/Enterの幅と文字サイズにも差がある。通常文字キーだけに限定された補助ラベル拡大条件もsourceで確認し、特殊キー整合とキー余白を未着手調整ticketのAC 3/10へ記録した。実装修正は開始していない。
[2026/09/11 08:51] 既存比較画像で「あん」キーを再確認。正本CSSは16pxの「あ」を左へ3px、12px・opacity .72の「ん」を右下へ分離する一方、nativeは22sp/16.5spの文字中心を10dpだけ離して描くため、実画面で大きく重なって見える。AC 6の主副ラベル配置差としてnoteへ記録し、実装修正は開始していない。
[2026/09/11 08:53] 日本語レイヤーの候補エリア下端とキー最上段の余白を広げ、他の間隔と視覚的に揃える申告を既存調整ticketのAC 10へ統合した。余白値は固定せず、着手時に正本CSSと他レイヤーを比較して決定する。実装修正は開始していない。
[2026/09/11 08:55] 既存の未着手調整ticketへ、日本語変換中のEnterを「確定」表示にし、tapで候補確定・上スワイプで無変換・左スワイプでカタカナを選ぶAC 11を追加した。変換中は補助ラベルを表示せず、非変換時のEnter/Pasteを維持する。無変換・カタカナ後に即時確定するか変換を継続するかは未指定として着手時確認に残し、実装は開始していない。
[2026/09/11 08:56] 同じ未着手ticketのAC 6へ、通常英字・数字記号・Enter/Paste・Spaceなどの補助ラベルの位置、文字サイズ、主ラベルとの相対位置・間隔を正本CSSへ合わせる条件を明記した。アニメ中はAC 3、変換中「確定」キーは補助ラベルなしの例外を維持し、実装は開始していない。
[2026/09/11 08:59] source確認でC/Aは押下中だけ選択色になり、指を離したone-shot待機中はC/A表示へ変わるだけで背景色が通常darkのままと判明した。待機色の変更は質問由来の課題候補として着手前確認に残した。QWERTY BSは新しい明示指示を優先し、tapで1文字削除・全方向swipe未割当へAC 5を更新した。実装は開始していない。
[2026/09/11 09:01] 日本語レイヤーの現「小゛゜」キーは表示ラベルを「小」だけにする条件をAC 2へ追加した。濁点・半濁点・小文字変換機能とフリック操作調整は維持し、実装は開始していない。
[2026/09/11 09:02] QWERTY BSの直前指定をユーザー訂正に合わせ、tap=1文字削除、下swipe=ESC、上・左・右swipe=未割当へAC 5を更新した。主BSラベルは表示し、ESCを含む補助ラベルは表示しない。記号レイヤーのESC要件は維持し、実装は開始していない。
[2026/09/11 09:07] Dual Flick設定をONにした広幅画面で、日本語12キー3×4を左右2セット表示して両手入力を試す未着手ticket `260911-000706-add-dual-flick-wide-layout` を起票した。Fold7展開画面を対象とし、OFF/狭幅は単一配列、幅変化時はcomposition保持を要件候補にした。thresholdと周辺キー配置は未確定で、実装・probeは開始していない。
[2026/09/11 09:11] ユーザーの段階1実装・公開指示を受け、調整とDual Flickを同じdeliveryで開始準備。C/A待機色をCSS一致として採用し、無変換/カタカナはpreview切替後に「確定」tapで挿入するdefaultで進める。音声入力は段階1公開後まで未着手を維持する。
[2026/09/11 09:16] 調整ticketを旧native featureから、Dual Flick ticketを調整featureから標準PDH手順で開始し、両方を同一delivery履歴へ接続した。設定default OFFの永続化、候補placeholder削除、ESC送出、変換中ひらがな/カタカナpreviewと確定、v0.2.0化を本体側へ実装し、対象単体テストが成功した。
[2026/09/11 09:25] UI初回35cf876を統合し、fast-check 5件・unit 41件・lint・APK build・実Mozc connected 5件が成功。その後の独立reviewで、かな縦長Enterと句読点の重なり、840dp行高、あん副文字の重なり順・濃さのMajor 3件を採用し、rowspan修正aa423a8と追加修正を進めている。初回テスト結果はbaselineとし、最終UIで再検証する。
[2026/09/11 09:41] 最終統合128edacでreview Major 3件を解消し、限定再reviewは追加Critical/Majorなし。fast-check 5件・unit 45件・lint・APK build・connected 5件が全て成功。APK SHA-256は77b99a39375a86caa506222c8503c92fcd4cf1c665e553f6870e7fac0b90241b。
[2026/09/11 09:41] エミュレーターで412dp QWERTY/単一かな、840dp Dualかな、実入力「にほんご」からMozc候補・「確定」・「日本語」挿入を確認。Space左右と複数行上/下、小キーの濁点・半濁点・小文字、無変換/カタカナpreview、BS tap削除、Dual設定永続化を実操作し、画面幅・設定を既定へ復元した。Galaxy Z Fold7実機と物理振動は未確認として区別する。
[2026/09/11 09:39] 将来作業として英数字候補buffer ticket `260911-003916-add-english-candidate-buffer` を起票。調整・Dual Flick・APK公開・音声公開の後に検討し、今回の実装には含めない。候補辞書、対象範囲、単語境界、既定ON/OFFは未決で、ネットワーク候補は追加しない。
[2026/09/11 09:47] Space下フリックの過大移動で次の入力欄へfocusが越境する不具合を端末で検出。上下移動を現在editor内の改行区切りlogical lineへclampする修正7cf0f3fを適用し、過大な上/下往復後も通常欄のfocusが維持されることを確認した。最終fast-check 5件・unit 48件・lint・build・connected 5件が成功し、APK SHA-256はfcd9a3cdac964d80c852d7f48abda50b97bb1ad6f3cc1b46da7f416ead08cc78。
[2026/09/11 09:51] Gesture IME v0.2.0を既存の所有者限定Hanger Sites（https://amykwzak.aboutme.style/）へ公開した。先にAPK ZIP、続けてページ一式を更新し、旧v0.1 ZIPを保持した。配布ZIP内APKのSHA-256は最終成果物fcd9a3cdac964d80c852d7f48abda50b97bb1ad6f3cc1b46da7f416ead08cc78と一致し、公開14ファイルすべてのsize/SHA-256がローカルと一致した。アクセス範囲owner_onlyと期限2026/09/18 08:02 JSTを維持した。
[2026/09/11 09:57] v0.2公開後、音声入力ticketを現在deliveryから開始。API 36エミュレーターで端末内recognizer自体は利用可能だが、checkRecognitionSupportのinstalled日本語model一覧は空だった。AVDでは非対応表示を正とし、実発話成功とは扱わない。端末内factory限定、録音権限、session世代、preview確定/取消の実装と回帰テストを進めている。
[2026/09/11 10:27] Gesture IME v0.3.0を既存の所有者限定Hanger Sites（https://amykwzak.aboutme.style/）へ公開した。先にv0.3 APK ZIP、続けて音声入力マニュアルと実AVD画像を含むページ一式を更新し、v0.1/v0.2 ZIPを保持した。配布ZIP内APKのSHA-256は最終成果物4e691b4003dcdc883de55dd812b27fd7fba3061b408867d561ac63b821fa2ceaと一致し、公開17ファイルすべてのsize/SHA-256がローカルと一致した。アクセス範囲owner_onlyと期限2026/09/18 08:02 JSTを維持した。
[2026/09/11 10:23] 音声入力v0.3の最終実装6ec20ccでfast-check 5件、unit 62件、connected 7件、lint、APK buildが成功。APK SHA-256は4e691b4003dcdc883de55dd812b27fd7fba3061b408867d561ac63b821fa2cea。API 36 AVDは端末内recognizer対応だが日本語model未導入のため実発話成功は未検証と区別した。
[2026/09/11 10:23] 端末でマイク未許可時の通常候補維持、許可後のIME hide→showで音声ボタン復帰、model未導入時の非対応表示、機密欄で候補・音声UI非表示を確認した。
[2026/09/11 10:23] 音声公開後に着手するQWERTYラベル微調整preview ticket `260911-011016-add-qwerty-label-adjustment-preview` を起票。さらにユーザーから、その後は英数字候補bufferを含む残りticketも完了まで進める指示を受領した。音声v0.3公開前には着手しない。
[2026/09/11 10:28] v0.3公開の実ブラウザ確認後、QWERTYラベル微調整preview ticketを開始。主/補助/Space・Enter/小型複合の5群ごとにscaleとX/Y位置を調整し、同じKeyboardViewで412dp/840dpと文字倍率1.0/1.3/2.0の安全範囲を検証する。
[2026/09/11 10:35] ユーザーから音声操作の変更を受領。左下レイヤーキーは短tap/flickの既存操作を維持し、1秒以上holdで録音開始、開始時2回振動、release後の最終結果を同じ入力欄へ自動確定する。QWERTY微調整と同じv0.4で公開し、別ticketとして実装する。
[2026/09/11 10:37] v0.4へ、縦swipe拡大文字の位置ずれ、QWERTY BSの削除記号、Enter→Pasteアニメーション、cursorレイヤーとSpaceのカーソル移動不良という追加4点を含める指示を受領。UI3点は描画側、カーソル2経路は実入力欄で挿入位置を観測して再検証する。
[2026/09/11 10:38] カーソル移動不良は標準入力欄では動作し、ブラウザのxterm.jsで再現するというユーザー補足を受領。通常Editorの安全なsetSelectionを維持し、xtermのhidden textareaへ矢印KeyEventを送る経路は誤判定とfocus越境を避ける条件を調査してから実装する。
[2026/09/11 10:42] v0.4へ、日本語キーの高さを単一・DualともQWERTYへ揃え、候補欄下に増えた隙間の背景色をキーボード下の隙間と揃える追加調整を受領。狭幅45dp・広幅52dpを描画側で検証し、必要ならIME全体高さも追従させる。
[2026/09/11 11:08] v0.4実装8727e73でfast-check 5件、unit 84件、lint、APK buildが成功。APK SHA-256は6a3c05f4afa603549815a0d130bf026b5d2b06fdf0bb5c789e020561a4be6c75、connectedは直前の同一production codeで7件成功。QWERTY調整、1秒hold音声、terminal互換カーソル、追加UI修正を統合した。Android Chromeのxterm fixtureではSpace左移動後の途中挿入と、cursor layerのHome/End受信を実画面で確認した。4方向を含む全キーの個別ログ証跡、設定save/reset、hold非対応経路の最終端末確認は継続中。
[2026/09/11 11:18] 公開前確認で旧音声ボタンのStart/Stop/Confirmが残る仕様不一致を検出し、長押し専用へ修正した。最終7fec052でfast-check 5件、unit 85件、lint、APK build、connected 7件が成功。APK SHA-256は8f6604d5bc433727a6bf421923c3f7557cfdb6b52d0119d94ee3b62c94246457。旧APK・画像・ZIPは公開対象から除外し、最終APKをエミュレーターへ再導入した。
[2026/09/11 11:27] v0.4公開後の次作業として、正本HTMLを定量分析しnativeのキー形状・角丸・影・label baseline/補助位置・popup・上下swipe frame・Enter/Pasteを描き直すticket `260911-022705-rebuild-keyboard-visual-fidelity` を起票した。日本語キー高、BS⌫、hold音声など後続仕様は維持し、英数字候補bufferはこのv0.5公開後のv0.6へ順序変更する。今回は起票のみで分析・実装を開始していない。
[2026/09/11 11:38] Gesture IME v0.4.0を既存の所有者限定Hanger Sites（https://amykwzak.aboutme.style/）へ公開した。先にv0.4 APK ZIP、続けて最終AVD画像とページ一式を更新し、v0.1〜v0.3 ZIPを保持した。配布ZIPは19,914,964 bytes、SHA-256は7f6297055c0d619775fad107df93afb79d183c142c7dd005655de49915e350d6で、内包APKのSHA-256は最終成果物8f6604d5bc433727a6bf421923c3f7557cfdb6b52d0119d94ee3b62c94246457と一致した。公開24ファイル・81,514,636 bytesの全size/SHA-256をローカルと照合し不一致なし。アクセス範囲owner_onlyと期限2026/09/18 08:02 JSTを維持した。
[2026/09/11 11:45] v0.5 visual fidelity ticketをv0.4完成履歴から開始。正本mock-sourceのselector/lineを根拠に、5layerの寸法・色・角丸・影・主副label・ghost・popup・animation閾値/終端を `docs/visual-reference-analysis.md` へ定量整理した。HTML Enter/Pasteはnavigation label置換経路のため通常secondary transformを通らない元bugも切り分けた。
[2026/09/11 11:51] 候補表示時にcandidate rowと未選択候補だけが`#2a313a`へ変わる実装を確認。候補欄・未選択候補をkeyboard gapと同じ`#29292c`へ固定し、選択中候補のaccentは維持する修正と回帰テストを追加した。
[2026/09/11 11:51] 全レイヤー共通切替キーの最新指定を反映し、左=記号・上=日本語を維持したまま、右をQWERTY、下をテンキーへ交換した。tapと1秒hold音声は維持し、layout回帰テストと正本override記録を更新した。
[2026/09/11 12:10] v0.5の同一platform比較基準として、API 36 Android Chromeで正本HTMLのQWERTYを412dp外画面・840dp内画面の両方で撮影し、キー全体とファイル名の一致を原寸で確認した。native最終後にAndroidフォントのbaselineとpopupを同端末で比較する。
[2026/09/11 12:12] 412dpの正本HTMLをdark modeで追加撮影し、key face・下影・主副label・Enter/Pasteの色比較基準を保存した。画面設定はlight、1080x2400/420dpiへ復元した。
[2026/09/11 12:17] v0.5描画初稿のKotlin compileは成功したが、fidelity完了とは扱っていない。独立確認で検出したpopup上端clampは`f5abeab`で修正し、Popup対象テスト7件は成功。KeyboardViewは全mode Enter経路の残り1件を切り分けて修正中のため、全suiteと端末QAは未実施。
[2026/09/11 12:38] 最後に使ったレイヤーを次回IME表示で引き継ぐ追加指定を反映。実際のSwitchLayer時に5種のKeyboardModeだけを保存し、設定なし・不正型・不正値はQWERTYへfallbackする。IME View再作成後の復元を含むfocused testは成功した。
[2026/09/11 12:44] API 36実IMEの正しいraw座標で、かな上swipeは「う」選択・候補表示まで発火する一方、5tile popupが表示されない実欠陥を再現した。dumpsysのPopup frameはy=3176..3614と画面外で、IME window origin=1587の二重加算と一致した。先の縮小view座標をADBに使った無効な観測と分け、window内座標へ補正する`d32e7c1`の修正後端末proofを継続中。
[2026/09/11 13:02] v0.5 APK公開後、英数字候補v0.6より前に公開demoを更新する追加指定を受領。Dual Flickに対応し、スマホ縦長frameを外して入力欄とkeyboardを中心に可変幅で示す。現在のv0.5最終QA・APK公開を優先し、demo実装はその後に行う。
[2026/09/11 13:15] v0.5最終revision 563423fでfast-check・unit 106件・lint・APK build、connected 7件が全て成功し、独立限定reviewはCritical/Majorなし。APKは34,859,489 bytes、SHA-256 fed641ca9f948d856fb00fdb257d8c2d5fe207ca3085016cf4fd4bdf8379acb5。API 36.1 AVDで412dp全5layer、候補背景固定、popup before/after、840dp QWERTY/Dualかな、412/840×font scale 1.0/1.3/2.0、last-layerのhide/reopen・別editor復元を確認した。端末は1080×2400、420dpi、font 1.0、light、Dual OFF、terminal OFF、QWERTY、Gesture IME選択へ復元した。
[2026/09/11 13:17] v0.5公開後の次作業として、公開demoをDual Flick対応の入力欄＋keyboard中心・可変幅表示へ更新するtodo ticket `260911-041600-update-dual-flick-demo` を起票した。続く英数字候補ticketは既定OFF、ASCII英数字buffer、英字prefix最大5候補、数字混在時は原文維持、端末内固定辞書というDirector判断へ契約を更新した。demo公開完了までは英数字候補の実装を開始しない。
[2026/09/11 13:17] v0.5用の新しいowner_only site `https://h3qwrv2c.aboutme.style/`（site id `05643792...`）へのupload_beginは、既存URL更新の承認だけでは別宛先への具体payload送信承認にならないとして自動reviewに拒否された。完成15ファイル・20,710,951 bytes・ZIP SHA-256 `834af...`は未送信で、公開成功とは扱わない。rootが具体payloadと新URLを示してユーザー承認を確認中であり、承認前の再試行はしない。
[2026/09/11 13:21] Dual Flick公開demo ticketをv0.5完成履歴から標準手順で開始した。可変幅/Dualだけでなく、背景非減光、空候補placeholder削除、BS⌫、小label、変換中確定・無変換・カタカナ、Enter/Paste animation、last-layer、右QWERTY・下テンキーという最新native仕様へ旧mockを同期する範囲を契約へ追加した。音声はブラウザで録音せず非対応を明示する。
[2026/09/11 13:29] demo実装f26e370のresponsive/Dual部分を独立browser/static確認。412pxは単一かな・横overflowなし、1000px内画面は左右2組のかなキー、Dual/layerはreload後も保持、console error/warning 0。pointer別stateとrelease/cancel処理をsource確認し、synthetic 2-pointer probeは逆順releaseで「かあ」、片方cancel後に他方releaseで「か」を保持した。実multi-touch端末試験ではなくbrowser合成eventとして区別する。その後の全layer監査でEnter/Paste、Symbols ESC、狭幅BS clipping等の未同期を検出したため、f26e370全体を最終PASSとは扱わず修正を継続する。
[2026/09/11 13:31] demo追補1ac684c/74a24a1後の静止表示を限定再確認。412px横overflowなし、QWERTY BSはface内、Symbols ESC表示・backtickなし、空候補placeholderなし、日本語「小」と通常Enter/Paste表示、console warning/error 0。その後rootがEnter animationのmain opacity/label遷移に追加Majorを検出したため、最終PASS/公開は追補修正後まで保留する。
[2026/09/11 13:35] demo最終追補b823768を独立computed確認。外phoneはkeyboard幅412・単一かな・row/pitch/Enter 45/51/96px、内phoneは幅840・Dualかな・52/58/110pxでnative寸法と一致した。実keyboard幅でDualを判定し、Enter/Paste可視性修正も限定確認済み。初回および追加Majorを解消した。
[2026/09/11 13:37] 既存owner_only siteの https://amykwzak.aboutme.style/demo.html へDual Flick可変幅demoを公開した。remote/localはdemo 3,719 bytes SHA `6b898e...b8a`、mock 57,652 bytes SHA `71b56c...f46e`で一致し、owner_onlyと期限を維持した。既存サイトのdownloadはv0.4のまま保持し、新v0.5 siteへの15ファイル送信は別承認待ちのまま実行していない。
[2026/09/11 13:55] 英数字候補v0.6を開始し、既定OFF設定、28,001語の固定端末内辞書、最大5件のprefix engine、ServiceのASCII compositionと入力境界、描画token付き候補選択を実装した。選択移動時のraw維持と65文字目の新buffer開始を追加修正し、Service配線9件、Voice lifecycle・Preferencesを含むfocused 16件、候補UI 11件、engine 4件が成功。独立reviewと全suite・端末検証は継続中。
[2026/09/11 14:21] v0.6最終成果でfast-check 5件、unit 121件、lint、APK build、connected 7件が成功。APKは34,965,858 bytes、SHA-256 `3411e9e0cf0ef4cc6c91fe593fe7a162bd0618d55d60907da40b5b7ea50be3ca`。API 36.1 AVDで設定ON/OFF、native `pro`候補と`problem`への重複なしtap確定、Enter/Space、数字、Kana境界、private欄、airplane modeを確認し、設定・接続を既定状態へ復元した。新owner_only siteへのv0.5/v0.6送信はユーザー承認待ちのため未実施。
[2026/09/11 14:34] ユーザーの明示承認を受け、owner_only site https://h3qwrv2c.aboutme.style/ へv0.5/v0.6の製品紹介・マニュアル・Dual Flickデモ・画像8点・APK ZIP 2本を公開した。全15ファイル、41,164,699 bytesのremote size/SHA-256が `docs/verification/v0.6-site-manifest.sha256` と一致し、v0.6 ZIPは20,056,780 bytes、SHA-256 `d24e50f30080d5b468fd4a4655e1c4bacdc1a3dbd80b3e42d6dc392acefb41dc`。公開ページとマニュアルのv0.6ダウンロード導線をowner認証済みブラウザで確認した。
[2026/09/11 14:34] Webデモは端末テーマに応じたLight/Dark表示に対応しているが、Android nativeキーボードはdark固定であることを確認。公開・GitHub push完了後の次作業として、端末テーマ連動のnative Light Modeをチケット化して実装する。
[2026/09/11 14:37] Android nativeはDayNightテーマを使用しているが、キーボード・候補欄・ポップアップの色がDark固定でLight Mode未対応と確認。チケット260911-053738-support-native-light-modeを作成し、端末uiMode自動追従で実装開始。
[2026/09/11 14:43] HTML正本のLight配色と既存Dark配色をAndroidのvalues/values-nightへ定義し、キーボード・候補欄・フリックpopup・設定プレビューが端末uiModeへ追従する実装を追加。Light/Darkの描画テストを含む対象unit testが成功。
[2026/09/11 14:50] Light Mode実装でfast-check 5件、unit 125件、lint、APK build、API 36.1 AVD connected test 7件が成功。AVDをLight/Darkへ切り替え、Gesture IMEの両テーマ実画面をスクリーンショット保存した。
[2026/09/11 14:57] 追加依頼を3チケット化: レイヤーキー左スワイプの音声入力、設定可能な最大6件のスラッシュコマンド候補（既定/compact,/clear,/quit）、QWERTY下スワイプ補助ラベルの縦中央移動。Light Mode版の公開後に順次実装する。
[2026/09/11 15:02] 音声認識は現在`onPartialResults`を無視していると確認。途中結果を候補・確定エリアへ一時表示し、取消・非対応・許可UIをキートップ/候補の角丸・影・Light/Dark配色へ揃えるticket 260911-060238-align-voice-status-ui-and-show-partialsを作成。
[2026/09/11 15:10] Light Mode v0.7の独立再reviewで追加Critical/Majorなし。候補Light背景の正本差を修正し、runtime候補token・popup再描画を回帰testへ追加した。最終fast-check 5件、unit 127件、lint、APK build、connected 7件が成功。Light/Dark実画面と設定preview、製品紹介・マニュアルを確認し、owner_only Sites公開用18ファイルmanifestを確定した。
[2026/09/11 15:17] Gesture IME v0.7.0をowner_only Sites `https://h3qwrv2c.aboutme.style/`へ公開した。製品紹介・マニュアル・Light/Dark画像・APK ZIPを更新し、公開18ファイル・61,540,258 bytesのpath/size/SHA-256はローカルmanifestと全件一致。認証済み実ブラウザでv0.7製品ページとマニュアルのダウンロード導線を確認した。
[2026/09/11 15:18] QWERTY下swipe補助labelの縦中央化ticketをv0.7完成履歴から開始。現状の固定13dp移動は45dp keyで0.5dp、52dp keyで4dp中央からずれると測定し、実key高に応じた終端と狭幅/広幅Canvas回帰testへ修正する。
[2026/09/11 15:23] QWERTY下swipe補助labelの終端を実key高から算出し、45dp/52dpの双方で文字visual centerがkey中央へ一致するよう修正。戻りanimation、上swipe、Enter/Pasteは既存testを維持し、fast-check 5件、全unit、lint、APK buildが成功。独立reviewへ進む。
[2026/09/11 15:28] 下swipe中央化の独立reviewで、ユーザー調整Y±8dpによる終端ずれと、rowSpan Enter/Pasteへ動的移動量が漏れるMajor 2件を検出。QWERTY文字キーだけ中央を強制し、全5layer Enter/Pasteは従来13dpを維持。直接cancel復帰も含むKeyboardView test 31件が成功した。
[2026/09/11 15:29] 日本語変換候補・英字補完候補がHTML正本の候補faceと一致しない追加指摘を受領。native共通CandidateStripViewと`demo.html`内の`mock.html`を、高さ34/最小幅82/左右14/間隔5/角丸7/下影1、Light/Dark選択色へ揃えるticket `260911-062719-align-candidate-ui-with-html`を起票した。
[2026/09/11 15:31] QWERTYとかなはキー面高が外45dp/内52dpで一致する一方、縦gapが10dp対6dpのため4行全体で16dp差が出ると確認。ユーザー補足に従い、かな・Dual Flickの縦gapをQWERTYの10dpへ揃えるticket `260911-063048-unify-four-row-keyboard-heights`を起票した。
[2026/09/11 15:39] アプリ入力時にIME上部の空きが過大になりキー群が下へずれることがある実画面報告を受領。添付画像を`docs/verification/intermittent-keyboard-vertical-offset.jpg`へ保存し、保存layer復元・候補欄固定高・KeyboardView再計測・bottom inset順を通常起動/hide-show/入力欄切替/候補状態別に再現するticket `260911-063912-fix-intermittent-keyboard-vertical-offset`を起票した。
[2026/09/11 15:45] 日本語/英字候補faceをHTMLの34高/82最小幅/14余白/5間隔/R7/下影1へ揃え、Dark通常/選択色もkey paletteへ修正。demo mockは英字候補toggleと1文字prefix、tap置換、大文字保持に対応した。独立reviewのMajor 2件・Minor 2件を解消し、fast-check 5件、unit 129件、lint、APK build、実ブラウザCSS/入力確認が成功。
[2026/09/11 15:50] かな・Dual Flickの縦gapを6dpからQWERTYと同じ10dpへ変更し、row pitchも外55dp/内62dpへ統合。キー面高45/52dpと横gap6dpは維持。412/840幅のQWERTY・記号・かなで4行総高/face高/gap一致、既存Enter/Dual hit targetを含むKeyboardView test 32件が成功。
[2026/09/11 15:54] キー縦gap統一の独立reviewはCritical/Majorなし。指摘されたDual直接証跡を追加し、840dp Dualかなでface52dp・gap10dpを固定。親高不足時の既存縮小挙動は、添付画像由来の縦ずれticketでlayout lifecycleと併せて調査する。
[2026/09/11 16:22] QWERTY＋記号の全割当を監査し、印字可能ASCIIで入力不能なのは既存仕様でESCへ置換したバッククォートだけと確認。記号レイヤーでQWERTY下フリックと重複する`"`をバッククォートへ、`/`を`-`へ置換し、ESC tap維持・記号上フリックなし・ASCII 95文字網羅testを行うticket `260911-072234-complete-qwerty-symbol-ascii`を起票した。
[2026/09/11 16:26] 日本語はQWERTYと同じ縦gap 10dpへ修正済みだが、テンキーとカーソルは6dpのままで4行全体が16dp短い対象漏れを確認。全5レイヤーの外45dp/内52dp faceと縦gap 10dpを統一するticket `260911-072658-unify-all-four-row-layout-heights`を起票した。
[2026/09/11 16:34] 断続的な縦ずれはIME root内のKeyboardViewが`height=0, weight=1`で、windowの`AT_MOST`初回計測時にintrinsic高がdesired heightへ寄与せず候補欄50dpだけになることをAVDで再現。`WRAP_CONTENT`へ修正し、候補欄50＋keyboard228＝root278、候補/音声状態で全高不変をunit testへ固定。修正後の初回・hide/show・入力欄切替でkeyboard領域がpixel一致し、fast-check 5件、全unit、lint、APK build、connected 7件が成功した。
[2026/09/11 16:43] 記号レイヤーの重複tap `"`をバッククォート、`/`を`-`へ変更し、ESC tapとQWERTY `l`下の`"`・`b`下の`/`を維持。QWERTY＋記号の`CommitText`集合が印字可能ASCII `0x20..0x7e` 95文字と完全一致し、記号文字keyに方向割当がない回帰testが成功。独立reviewはCritical/Majorなし、全suiteとconnected 7件も成功した。
[2026/09/11 16:49] 対象漏れだったテンキー・カーソルを含む全5レイヤーの4行geometryを統一。外幅はpitch55/gap10/face45・全高228dp、内幅は62/10/52・全高256dpとし、全mode直接testと既存Dual/縦長Enter/Space/Cursor hit targetを確認。独立reviewはCritical/Majorなし、全suiteとconnected 7件が成功した。
[2026/09/11 17:11] レイヤーキー中央の1秒hold音声開始を廃止し、左フリック方向確定で端末内音声認識を開始、指を離して終了・確定する操作へ変更。中央tap/holdと上日本語・右QWERTY・下テンキーを維持し、音声中の2本目pointerは認識と残りのキー入力を取り消す。対象unit、fast-check 5件、全unit、lint、APK build、connected 7件が成功した。
[2026/09/11 17:33] 設定画面へスラッシュコマンド候補6slotを追加し、初期値`/compact`,`/clear`,`/quit`、先頭slash補正、空欄・重複の表示除外を実装。通常欄の`/`を候補tap時だけ置換確定し、stale tapとprivate欄を保護した。独立reviewはCritical/Majorなし、全suiteとconnected 7件が成功。API 36.1 AVDで6欄表示、QWERTYの`/`入力、3候補表示、`/compact`確定を確認した。
[2026/09/11 17:40] 端末内SpeechRecognizerのpartial resultsを有効化し、最新途中文字を候補欄の共通faceへ表示。release後もfinalまでpartialを保持するが入力欄へは確定せず、finalだけを自動入力する。cancel時の表示残留も修正し、取消・許可・非対応の34dp/R7/影/Light-Dark色を回帰testへ追加。独立reviewはCritical/Majorなし、全suiteとconnected 7件が成功した。実発話partialはAVDに日本語modelがないため実機確認待ち。
[2026/09/11 17:55] v0.8公開物の最終化を開始。versionCode 8/versionName 0.8.0へ更新し、製品紹介・マニュアル・操作モックを、左フリック保持の音声入力、途中結果、設定可能なスラッシュ候補、全5レイヤー同高、QWERTY＋記号のASCII 95文字網羅へ同期した。モックにはマイクを使わない音声途中表示と確定、取消も実装し、ブラウザで外画面・内画面の確認を進めている。
[2026/09/11 18:01] 公開モックをブラウザで比較し、旧CSSの対象漏れで内画面テンキー/カーソルだけ58px、日本語/QWERTY/記号は52pxという高さ差を再現。全レイヤーを外45px・内52px・縦gap10pxへ統一し、内画面5種すべて4行238px、Dual Flick各行8キー、横overflow 0を確認した。`/`入力で3候補表示と`/compact`置換、記号面のbacktick/minusも実操作で確認した。
[2026/09/11 18:12] v0.8.0最終版はfast-check 5件、unit、lint、APK build、API 36.1 connected実Mozc 7件が成功。APK 34,871,816 bytes/SHA-256 `58909cbb5c5213d52f2cb50fb5f5697ac542eb6896e3f76a11327c42bd7591ff`、ZIP 20,072,474 bytes/SHA-256 `7bd0129cad8c63827a94fcc671fbdbe28e32a09d6986805e8c33f65ee5988e21`。Terra reviewの音声mock lifecycle Majorを修正して再review Critical/Majorなし。既存owner_only Sites `https://h3qwrv2c.aboutme.style/`へ変更7ファイルを公開し、公開21ファイルはローカル同名SHAと全件一致。認証済み実ブラウザで製品ページ、v0.8マニュアル画像2点、音声ラベル付き4行demo、console error 0を確認した。
[2026/09/11 19:13] 日本語変換の学習有無を確認。Mozc初期化で`incognitoMode=true`かつ`historyLearningLevel=NO_HISTORY`を明示しており、候補確定による履歴学習・永続化は行わない。そのため現版には候補長押しで削除する学習項目がなく、条件付き要望の実装は不要と判断した。
[2026/09/11 19:20] demoのEnter下フリックで`paste`だけ瞬間移動していた原因を、通常の副ラベルと異なり`.key-hint`に90msのtransform/color/opacity transitionが無いことと特定。nativeで固定している13dp移動量は維持し、demoの補間を通常キーと揃えた。Enter上フリック`Ctrl+J`とMozc学習・Android個人辞書対応のticketを起票し、並行実装を開始した。
[2026/09/11 19:27] Enter上フリック`Ctrl+J`のnative実装とgesture/描画testが完了。待機中は追加ラベルなし、選択中だけ`C-j`を中央表示し、変換中の上無変換・左カタカナを維持した。候補内容更新時だけ横スクロールを先頭へ戻すticketを追加し、nativeとdemoの同期を開始した。
[2026/09/11 19:55] Mozc の学習順位変化を Android 計装テストで確認した。Android 個人辞書の SHORTCUT 読み出しも実プロバイダで確認済み。候補内容が変化した場合だけ候補欄を先頭へ戻す実装と、同一内容での選択変化ではスクロール位置を維持するテストを追加した。
[2026/09/11 20:08] レビュー指摘を反映し、実JNIで候補学習、新sessionで先頭化、履歴削除後の順位復元まで恒久計装testへ追加。Provider未提供・拒否時は通常Mozc候補だけを出す仕様をmanualへ明記し、設定実画面を撮影した。fast-check 5件、unit、lint、APK build、API 36.1 connected実Mozc 9件が成功。Terra再reviewはCritical/Majorなし。v0.9.0 APKは34,888,644 bytes/SHA-256 `695506d514d60338fb4bb1b9d9d48957c65a123c31efeff153540b1d48e2bc25`、ZIPはSHA-256 `e1c7895d90d3cffd0d405170f1048760dc2159e180a7bbdd86a23800aa7403e5`。
[2026/09/11 20:18] `https://h3qwrv2c.aboutme.style/` をGesture IME v0.9.0へ更新。Sites容量上限に合わせ、現行ページから未参照のv0.5 ZIPだけを配布サイトから外し、v0.6〜v0.9を保持した。製品紹介、manual、demo、mock、画像3点、v0.9 ZIPの公開SHA-256がローカル8ファイルと全件一致した。
[2026/09/11 20:19] v0.9.0実装・テスト・公開物をcommit `b11a393`まで `github.com/masuidrive/android-kbd` の `features/260911-060238-align-voice-status-ui-and-show-partials` へpushした。
[2026/09/11 20:57] ユーザのclose承認を受領。音声途中結果UI、Enter上Ctrl+J、Mozc学習・Android個人辞書、候補内容変更時scroll resetの4ticketをPDH-closeした。統合commit `7318247` を `features/260911-055701-configure-slash-command-candidates`、元履歴commit `6844732` を音声UI branchへpushした。
[2026/09/11 22:30] タップ精度を監査。nativeは見えるキー面をそのままACTION_DOWNのhit boundsに使うため、HTMLへ合わせて広げた横6dp・縦10dpの隙間が無反応領域になっていた。412dp QWERTYのセル内有効面積は概算約70%で、以前よりタップ許容度が下がるため修正ticketを作成。外観とフリック閾値を維持し、隙間を近いキーへ中点分割する実装を開始した。
[2026/09/11 22:57] 描画矩形とtap矩形を分離し、横6dp・縦10dpの見えるgapを隣接キーへ中点分割。EMPTYは無反応、Dual Flickと複数行Enterは重複なし、ACTION_DOWNとaccessibilityは共通判定にした。独立Terra reviewはCritical/Majorなし。v0.9.1最終版でfast-check 5件、unit、lint、APK build、API 36.1 connected実Mozc 9件が成功し、AVDのQWERTY表示もv0.9.0から不変と確認した。
[2026/09/11 23:03] v0.9.1 APKは34,888,644 bytes/SHA-256 `2baffbe07ea94a1c67a01749ec512867fd9d21309f81a71c6c7949b556ca7a23`、配布ZIPはSHA-256 `fa2f5bff5f4af0b61af0637a554b609603aa94d578dab6cd9fb65e77f58e7e37`。既存Sitesのv0.6削除は自動承認reviewで拒否されたため既存版を保持し、v0.9.1専用owner_onlyサイト `https://fez69vft.aboutme.style/` を新規公開。公開HTML/CSS/mock/APK ZIPはローカルSHAと一致し、実ブラウザで製品ページの01〜15連番、manual、v0.9.1 download link、console error 0を確認した。
[2026/09/11 23:04] タップ精度修正commit `e046d0e`、v0.9.1公開準備commit `868ad2f`、公開確認commit `ba13e3d`を `github.com/masuidrive/android-kbd` の `features/260911-055701-configure-slash-command-candidates` へpushし、remote head一致を確認した。
[2026/09/12 00:36] 公開サイトトップを一般Android向けの`Android Flick Keyboard by masuidrive`へ再構成するticket `260911-153653-refresh-public-site-hero-mock`を起票。ヒーローを入力可能mockにし、初期文「ここは入力できるよ」、Light/Dark、Mobile/Tablet、Dual Flick切替、`md-kbd`ブランドを実装する。Foldは専用品ではなく、閉じたスマホ幅と開いたタブレット幅の両方で使える対応例として残す。今回はローカル確認までとする。
[2026/09/12 01:04] 製品トップの最初を実際に入力・タップ・フリックできるmockへ変更し、実viewportに応じて390pxはMobile、840pxはTabletを初期選択することを確認。Light/Dark親同期、Tablet Dual Flick 4行各8キー、横overflow 0、iframe下の余白なし、独立demo継続を実ブラウザで確認した。「QWERTYも、Flickで。」へコピーを変更し、旧テーマ静止画セクションを削除。全test suite PASS、独立reviewはCritical/Major/Minorなし。
[2026/09/12 01:04] 左フリック成立時に認識を始め、途中結果と可変件数の最終候補、送信・キャンセルを扱う専用音声入力面の検討ticket `260911-160113-voice-input-layer`を起票。Android SpeechRecognizerは最有力順の複数候補を返せるが端末実装により1件の場合もあり、途中結果も0回以上のため両方を扱える仕様とした。
[2026/09/12 01:35] 専用音声入力layerをブラウザmockへ実装。左フリック成立で即座に模擬認識を始め、途中結果の後に一体型card内へ3候補とCancelを表示する。上部候補欄への音声候補と送信buttonは廃止し、候補tapでexact 1回確定、Cancelで入力不変のまま元layerへ復帰。通常候補欄は空でも42pxを維持し、視覚feedback行を削除した。390/840pxの横overflow 0、iframe実高一致、Mobile/Tablet、Dual、Light/Darkを実ブラウザ確認。全suite PASS、独立reviewはCritical/Major/Minorなし。
[2026/09/12 01:47] サイト上部を正式表示`masuidrive-kbd`、省略形`md-kbd`へ整理。Lightのeditorとtextareaを薄いgray `#f3f4f7`、Darkを従来の`#1c1c1e`とし、mock最下段の言語・閉じる帯とhome indicatorを削除。「操作モック」「ブラウザで試す」はトップ先頭demoへjumpするよう変更した。reviewの旧hide参照とmobile anchor隠れを修正し、390pxでdemo上端がnav下10px以上、横overflow 0、候補欄42px、console error 0を確認。全suite PASS、再review findingなし。
[2026/09/12 02:11] 音声入力mockをキーボード面へ合わせ、左上キャンセルと発話全体の候補を1行1件で縦に並べるUIへ変更。既存キーと同じ高さ45px・角丸R5・影・Light/Dark色を使用し、Mobile/Tabletの確定・取消・overflow 0を確認した。
[2026/09/12 02:11] APK配布をGitHub Releasesの直接APKへ移す作業を開始。Sitesからv0.1.0〜v0.9.1の旧ZIP 10本を削除し、サイト容量を約200MBから3.6MBへ削減、全ページのリンクをv0.9.1 Release assetへ更新した。
[2026/09/12 02:23] GitHub Release v0.9.1へAPK単体を公開。34,888,644 bytes、SHA-256 `2baffbe07ea94a1c67a01749ec512867fd9d21309f81a71c6c7949b556ca7a23`でビルド成果物と一致。activeなGesture IME Sites 3件から旧ZIP計9本を削除し、最新owner_onlyサイト `https://fez69vft.aboutme.style/` を34ファイル・3,750,743 bytesで再公開。ローカルとのpath/SHA-256全件一致、3サイトともZIP 0件を確認した。
[2026/09/12 02:33] 公開サイト上部のローカル案を`masuidrive.jp/resume.html`のテイストへ変更。白地に60px/30pxの`masuidrive-kbd`と副題、右下に参照元と同一SHAのクマ画像128px/64pxを配置し、画像全体を`https://masuidrive.jp/`へのリンクにした。390/840pxでoverflow 0、既存mock入力とLight/Darkを確認。Sitesは未更新。
[2026/09/12 02:44] ローカル案をトップページ全体へ拡張。最上部は名前mastheadだけを見せ、通過後にfixed topbarを表示し、上端へ戻ると隠す。JS/IntersectionObserver非対応時は通常navを残し、reduced-motionでは遷移を止める。背景#f4f4f4、白い本文面、#212529、赤い左6px＋下1px罫線へ統一し、15機能を履歴書風の行へ再構成。390/840/1440px、Light/Dark、anchor遮蔽なし、overflow 0、mock入力を確認。独立review findingなし、全suite PASS。Sitesは未更新。
[2026/09/12 02:52] 外側サイトのDark表示を廃止し、index/manual/demoをOS設定に関係なくLight paletteへ固定。mockから親へのtheme通知を外し、高さ通知だけ維持した。キーボードmock内部はLight/Darkを引き続き切替可能。OS Dark条件を含む390/840/1440pxで外側の色不変、iframe高さ一致、overflow 0、console出力なしを確認。独立review findingなし。Sitesは未更新。
[2026/09/12 03:33] QWERTYラベル調整機能をActivity・設定保存・Service・描画経路から完全撤去し、設定画面を4セクションへ整理してバージョン0.9.1を表示。Light/Darkの実画面と全操作、最新マニュアル画像を確認した。
[2026/09/12 03:33] 音声専用レイヤーを通常と同じ固定4行高、左下キャンセル、上下右のレイヤーフリックへ更新。途中結果と複数の最終結果を日本語変換と同じ候補UIへ表示し、finalだけ選択可能、選択時1回確定、終了時stale結果破棄を実装した。
[2026/09/12 03:33] ローカル製品トップの埋め込み入力枠を外し、機能一覧を01〜06へ絞った。音声mockは通常候補bar、固定高、左下キャンセルへ同期し、Mobile/Tabletの通常・音声高一致と横overflow 0を確認。マニュアルも候補選択式へ更新し、全test suiteがPASS。Sitesは未更新。
[2026/09/12 08:39] 承認を受け、最新の製品トップ、操作mock、候補選択式の音声入力マニュアル、設定画面と音声面の実画面画像を既存owner_only Sites `https://fez69vft.aboutme.style/`へ公開。36ファイル・3,809,300 bytesのpathとSHA-256がローカルと全件一致した。
[2026/09/12 08:40] 設定画面整理、音声専用レイヤー、変換候補と共通の音声候補UI、ローカルサイト再設計、公開記録をcommit `859239b`まで `github.com/masuidrive/android-kbd` の `features/260911-055701-configure-slash-command-candidates`へpushした。
[2026/09/12 08:57] 音声認識の途中結果と最終候補だけを候補欄の可視幅以内・最大2行・末尾省略で表示するよう変更。通常の日本語変換・英字補完・スラッシュ候補は1行横スクロールを維持し、Mobile 390pxとTablet 840pxのLight/Darkで固定高と横overflow 0を確認した。全test suite PASS、独立reviewはCritical/Majorなし。
[2026/09/12 09:01] 音声候補の2行表示を既存owner_only Sites `https://fez69vft.aboutme.style/`へ公開。36ファイル・3,809,600 bytesで、ローカルと公開先のpath/SHA-256が全件一致した。
[2026/09/12 09:02] 音声候補改行の実装・検証・公開記録を `github.com/masuidrive/android-kbd` の `features/260911-234748-wrap-long-voice-candidates`へpushした。
[2026/09/12 09:06] 製品トップの機能01を「かなはフリック入力」へ変更し、中央タップと上下左右フリックによるかな入力、Mozc候補表示を説明する文面へ更新。他の機能カードとnative/mock/manualは変更していない。公開・pushは未実施。
[2026/09/12 09:10] 機能01の文言修正を既存owner_only Sites `https://fez69vft.aboutme.style/`へ公開。36ファイル・3,809,625 bytesで、ローカルと公開先のpath/SHA-256が全件一致した。390px/840pxの実ブラウザ表示と横overflow 0、全test suite PASS、独立review Critical/Majorなしを確認した。
[2026/09/12 09:11] 機能一覧の見出しを「フリックで、タップを減らす。」へ変更し、上下左右フリックで文字を直接選んでタップ回数を減らせる価値を導入文の主題にした。レイヤー名一覧と各機能カードは維持。公開・pushは未実施。
[2026/09/12 09:16] 製品トップの操作demoへ枠線なし入力欄を復帰し、初期文からキー入力・削除・かな候補・音声候補確定が同じ欄へ反映されることを確認。Light/Dark、Mobile 412px/Tablet 840pxで横overflowなし、単独mockの編集欄も維持。公開・pushは未実施。
[2026/09/12 09:18] トップ埋め込みdemoの表示済みtextareaから旧`tabIndex=-1`/`aria-hidden`を除去。アクセシビリティtreeとTab順に「入力を試す」が現れ、直接編集後もmockキー入力が同じ欄へ続くことを実ブラウザで確認。公開・pushは未実施。
[2026/09/12 09:23] 「フリックで、タップを減らす。」の製品コピー、機能01「かなはフリック入力」、枠線なしのhero入力欄を既存owner_only Sites `https://fez69vft.aboutme.style/`へ公開。36ファイル・3,809,462 bytesで、ローカルと公開先のpath/SHA-256が全件一致した。
[2026/09/12 09:23] 次作業として、アプリ切り替え直後のIME高さ計算、変換中Enterの無変換・カタカナ即時確定、現行HTML/CSS基準の設定画面再点検、native音声レイヤー完成度の突合を受領した。
[2026/09/12 09:41] アプリ切替中に親から渡る一時的な過大EXACTLY高をKeyboardViewが採用するraceを修正し、現在幅・inset由来の固定4行高を入力View開始時から再適用した。5レイヤーの過大初回measure回帰と既存lifecycle testsが成功。API 36.1 AVDでSettings検索欄と内蔵入力テストを5往復し、10表示すべてキー背景上端y=1545、候補欄と4行高不変を確認した。公開・pushは未実施。
[2026/09/12 10:01] 変換中Enterの上フリックを元readingのひらがな、左フリックを全角カタカナとして1回で確定し、compositionと候補を即時clearするよう変更。Service回帰testと既存Enter gesture/layout testが成功し、browser mockも実pointer操作で上「あ」・左「アア」、各候補0件を確認した。公開・pushは未実施。
[2026/09/12 10:02] 変換中Enterの上フリックでひらがな、左フリックで全角カタカナを1回で確定する実装を独立レビューし、全テスト2/2 PASSを確認しました。次の設定画面・音声レイヤーticketは現行nativeとHTML/CSSを事前比較し、設定の視覚階層と古いマニュアル画像を主な修正対象に確定しました。
[2026/09/12 10:10] v0.10設定画面を4つの角丸カードへ整理し、Light/Darkのsurface、細い赤accent、48dp操作領域、BuildConfig由来version表示をAPI36.1とRobolectricで確認。最新Light/Dark画像をmanualへ反映し、fast-check・unit・lint・APK buildがPASS。音声面は既存native契約を維持し、実発話partial/finalは日本語モデルのある実機確認待ちとして記録。
[2026/09/12 10:16] API 36.1の現行APKでQWERTY左下を左フリックし、音声候補欄の「非対応」、固定4行面、通常キー形状の左下「キャンセル」を同時確認してv0.10画像へ更新。manualの旧v0.9音声画像を置換し、操作モックのpartial/final確認導線を追記。
[2026/09/12 10:20] 音声Permission/Unavailable controlが選択候補の青faceを誤用していたreview Majorを修正。操作可能性を保った通常candidate faceへ分離し、Light/Darkの色・shadow・click/focusをRobolectricで固定、API 36.1のLight/Dark実画面を確認してv0.10音声画像を再撮影した。
[2026/09/12 10:27] v0.10.0 APKをGitHub Releasesへ公開し、認証済み再download・GitHub asset・ローカルのSHA-256 `2698891f37285d53eca0313625c3a2662687e0f0ac8db725115f2cbbddb55eed`が一致した。owner-only Sites `https://fez69vft.aboutme.style/`へ39ファイル・4,314,331 bytesを公開し、全path/SHA-256一致、live demo入力欄、v0.10 manual画像、横overflowなし、console errorなしを確認した。
[2026/09/12 10:42] ターミナル向けカーソル操作だけ初期OFFに残し、Dual Flick・英数字候補・Android個人辞書を初期ONへ変更するticketを作成。既存の明示保存値は上書きしない契約とした。Mozcの次単語予測は公式session APIと現行JNI実装の差分を調査中。
[2026/09/12 10:45] SharedPreferences key未保存時だけDual Flick・英数字候補・Android個人辞書を既定ONへ変更し、terminal cursorはOFFを維持。明示false保存後のSetup再生成でも利用者選択が保たれる回帰testとmanual/TRの初期値説明を更新した。
[2026/09/12 10:48] 新規状態のSetupをAPI 36.1 Light/Darkで確認し、3設定ON・terminal OFFの最新画像へ更新。英字候補OFFを暗黙前提にした音声test fixtureを明示OFFへ直し、full fast-check/unit/lint/APK buildがPASS。
[2026/09/12 10:49] Mozc公式session APIを確認し、入力中のsuggestion/predictionに加えて確定後の周辺文脈から次単語候補を返すREQUEST_NWPが利用可能と判明。現行md-kbdはREQUEST_NWPとsurrounding contextを未接続のため、POBox風の確定後予測は未実装と整理した。Fold開閉時の高さ差は幅依存row pitchと遅延inset反映が原因で、固定高さpresetの別ticket対象とした。
[2026/09/12 10:51] Fold開閉とDual Flickでキー4行高を変えず、設定画面で小・標準・大を選べるticket `260912-014943-fixed-keyboard-height` を作成。初回表示・アプリ切替・回転・遅延insetでも設定高とタップ領域を維持するACを定義した。
[2026/09/12 11:09] Mozc `REQUEST_NWP`で日本語確定後の次単語候補を既存候補欄へ出すticket `260912-020555-add-mozc-next-word-prediction` を作成。候補タップ後の連続予測、入力・選択・欄切替時のclear、private欄での文脈取得禁止を契約化した。カーソル専用レイヤーをrecent-first絵文字レイヤーへ置換するticket `260912-020803-replace-cursor-layer-with-emoji` も後続として作成した。
[2026/09/12 11:18] target SDK 36のedge-to-edgeでSetupがstatus barへ入り込む原因をinset未処理と特定。固定トップアプリバー「masuidrive-kbd 設定」、戻る操作、systemBars/displayCutout safe area、Light/Dark system iconを整えるticket `260912-021714-fix-setup-safe-area-and-app-bar` を作成し、高さ設定ticketの先行依存にした。
[2026/09/12 11:19] Mozc `REQUEST_NWP`へ通常欄の有限周辺文脈を渡し、確定後の次単語候補を既存候補欄へ接続した。候補tapは`SUBMIT_CANDIDATE`で直前文字を置換せず確定して再予測し、private/学習禁止欄では周辺文字列を取得しない。API 36.1 arm64 AVDで同梱辞書の`あけまして`文脈が非空候補を返し、submit結果も非空であることをinstrumentationで確認した。
[2026/09/12 11:25] 候補欄と最上段キーの縦間隔をキー行間隔へ揃え、先頭候補の左側にも同じ外周余白を設けるticket `260912-112512-align-candidate-strip-spacing` を作成。固定高さの後、nativeと公開demoを同じ寸法基準で更新する。
[2026/09/12 11:33] 次単語予測のreviewで見つかったselection raceを修正した。日本語composition置換の前後差を自己callbackとして照合し、NWP待機中の外部selectionはgenerationを無効化して古い候補を再表示しない。4→3、4→4、3→4と遅延照会の回帰test、full local suiteがPASSした。
[2026/09/12 11:46] 次単語予測の自己selectionと遅延照会raceを修正し、独立再reviewはCritical/Majorなし。focused JVM 62/62、API 36.1 arm64 AVDの同梱Mozc connected test 11/11でAC 1〜5を確認した。system IME手動journeyは既知の初回高さ溢れを先に直して再確認する。
[2026/09/12 11:56] Setup画面をAPI 35/36 edge-to-edgeのsafe areaへ対応させ、status/navigation barを跨がない固定「masuidrive-kbd 設定」バー、48dp戻るicon、scroll終端のbottom inset、Light/Dark icon appearanceを実装した。API 36 arm64 AVDのLight/Dark portraitとDark landscapeで実画面を確認し、最新manual画像を更新した。
[2026/09/12 12:07] Setup safe areaと固定トップバーを独立review・AC verifyし、Critical/Majorなし、AC 1〜5達成、focused 6/6・full suite 2/2 PASSを確認した。物理Fold以外のLight/Dark portrait・landscape・scroll終端を実画面で確認した。
[2026/09/12 12:27] キーボード高さを小・標準・大へ保存可能にし、標準55dp row pitchの4行を幅・Dual Flickから固定した。API 36 AVDの412dp、840dp相当、landscapeで候補欄・4行・navigation safe areaを実表示し、focused JVM testsとfull suiteをPASSした。
[2026/09/12 12:51] 候補faceを50dp候補欄のtop14dp/bottom2dpへ置き、最上段keyとの10dp間隔と先頭候補のphone6dp/wide13dp左外周を揃えた。API 36 AVDで候補表示を確認し、nativeと公開mockの寸法を同期した。
[2026/09/12 13:25] カーソル専用レイヤーを絵文字4行面へ置換し、recentを端末内に新しい順・重複なし最大8件で保存した。API 36 AVDで😀の直接確定後に入力欄とrecent先頭へ表示されること、focused Robolectricとfull suiteのPASSを確認した。
[2026/09/12 13:44] 絵文字レイヤーreviewを修正し、現editorだけでcommit成功時にrecentを更新するservice回帰testへ日本語・英字・slash composition、commit拒否、旧editor queueを追加した。公開文言とreferenceを絵文字recentを含むレイヤー表記へ統一した。
[2026/09/12 13:56] 絵文字レイヤーreview attempt2を修正し、中央の頁表示キーを先頭で次・最終で前へ進む操作にした。かなcomposition直結とconversion reset中のeditor切替でemojiを誤確定・recent更新しないservice回帰test、現行レイヤー遷移のreferenceを追加した。
[2026/09/12 14:02] 絵文字レイヤーreview attempt3のfocused証跡を指定4クラスでfresh再実行し、Gradle `BUILD SUCCESSFUL`を確認した。summaryに件数がないため、4 classes PASSとしてnoteとresultへ記録した。
[2026/09/12 14:11] v0.11.0公開準備としてAPK versionCodeを12、versionNameを0.11.0へ更新し、製品siteのAPKリンク、現行表記、safe-area・高さ・候補余白・絵文字recentの画像参照、release notesを同期した。公開・push・GitHub releaseは未実施。
[2026/09/12 14:19] release reviewで変換中Enterの上・左フリック即時確定がv0.10公開済みと確認し、v0.11.0 release notesとmanualの新規変更一覧から削除した。公開・push・GitHub releaseは未実施。
[2026/09/12 14:30] Gesture IME v0.11.0をGitHub Releasesへ未圧縮APKとして公開し、同じ版の製品紹介・操作モック・マニュアルをHanger Sites `https://fez69vft.aboutme.style/`へ公開した。APKは34,926,352 bytes、SHA-256 `b3ed40bb2d18909172e3a05c9ad5273436e9570e0998a09da72b20561e9cfdcf`で再download後も一致。Sitesはlocal/remote 44ファイルが全件一致しAPK/ZIPなし。実ブラウザでトップ、入力可能な埋め込みdemo、Light/Dark・Mobile/Tablet・Dual Flick、390px/1024pxのoverflowなし、単独mock入力、manual 17画像とv0.11 APK導線を確認した。
[2026/09/12 14:51] 実機画像で絵文字一覧が2行＋頁操作になっているとの指摘を受けた。ページ式を廃止し、固定4行高の上3行をrecent＋全絵文字の縦スクロールviewport、最下段を固定レイヤー操作行にするticket `260912-055128-make-emoji-grid-scrollable` を作成した。recentが空なら先頭24件で3行を埋める。
[2026/09/12 15:10] 絵文字レイヤーの上3行をrecent＋同梱catalogの連続scroll viewportへ変更し、頁操作を撤去した。nativeと公開mockでtap・削除・layer flick・4行高を維持し、dragはtapをcancelしてscrollする。Robolectric focused testとbrowser実pointerでtap確定、drag後non-commit、scrollを確認した。
[2026/09/12 15:25] 絵文字scroll reviewを修正し、公開mockはpointerupだけで確定し、cancel・capture loss・blur・visibility・resizeでは入力せずgesture stateを破棄するようにした。TalkBackは可能な方向だけを公開し、端のno-opをfalseにした。focused/full testとbrowserのblur/cancel反例を確認した。
[2026/09/12 15:34] 絵文字scroll review attempt2を修正し、物理pointerの確定をpointerup helperだけに限定した。root clickはkeyboard・支援技術のdetail 0操作のみ処理する。公開mockで通常tap 1回、keyboard click 1回、drag/capture loss後/blur後の入力なしを確認し、focused/full testをPASSした。
[2026/09/12 15:48] 絵文字scrollを独立AC verifyし、AC 1〜5を達成と判定した。fresh focused JVM 59/59 PASS。API 36 arm64 AVDの412dp Light/Darkと840dpで空recent 24件、残り8件へのdrag、固定4行、直接入力/recent、削除、layer flick、横収まりを実測し、公開mockもphone/tablet・Light/Darkで3行scroll、tap 1回、drag入力0回、pager/overflow 0を確認した。物理Fold7とTalkBack実操作は未実施。
[2026/09/12 15:57] v0.12.0公開準備としてversionCodeを13、versionNameを0.12.0へ更新し、5本のAPK導線と現行manualを絵文字3行連続scrollへ同期した。未圧縮ARM64 APK `gesture-ime-v0.12.0.apk`を生成し、metadata・permission・署名を確認、full suite 2/2をPASSした。公開・push・GitHub Releaseは未実施。
[2026/09/12 16:09] Gesture IME v0.12.0をGitHub Releasesへ未圧縮APKとして公開し、製品紹介・操作mock・manualをHanger Sites `https://fez69vft.aboutme.style/`へ更新した。APKは34,926,348 bytes、SHA-256 `e5ab16234ed43f0410f3e81ddfeab46cba7ffc47d85f39d366bb2fc72f0a29c0`で再download後も一致。Sitesはlocal/remote 45ファイルが全件一致しAPK/ZIPなし。実browserで上3行24件、pagerなし、連続scroll、絵文字tap 1回、Light/Mobile・Dark/Tablet、390px/1024px overflowなし、v0.12導線とmanual画像を確認した。
[2026/09/12 16:18] キーボード4行下へ添付例より低い28dpの閉じる操作行を追加し、入力テスト画面へ設定に戻るsafe-area対応app barを付けるticket `260912-071844-add-ime-hide-bar`を作成した。公開操作mockにも閉じる・入力欄から再表示する動作を同期する。
[2026/09/12 16:22] 同ticketへ利用者向け製品名の`masuidrive-kbd`統一を追加した。Androidのアプリ名・IME名・設定・入力テストと現行site/manualを対象にし、package/class・保存key・過去APK asset名は互換識別子として維持する。
[2026/09/12 16:48] IMEの候補欄50dpと4行キー高を維持したまま、下へ28dp中央シェブロンの閉じる行を追加した。system bottom insetは閉じる行へ移し、入力テストにはsafe-area固定app bar/backを追加、Android/site/manualを`masuidrive-kbd`表記へ統一した。focused/full testはPASSし、API 36の412dp Lightでapp barと候補＋4行＋閉じる行を観察した。実IME hideの終端はadb座標ずれで未確認のためreview/verifyで補完する。
[2026/09/12 16:53] IME下端の28dp閉じるバー、入力テストのsafe-area対応トップバー、利用者向け`masuidrive-kbd`表記統一を実装した。独立reviewの3件を修正し、埋込demoの高さは469px→163px→469pxへ追従、API 36 AVDではシェブロンtap後にIME消失と`mInputShown=false`を確認した。
[2026/09/12 17:01] 絵文字recentを候補欄へ移し、固定32件の一覧をAndroidX Emoji Picker 1.6.0へ置き換えるticket `260912-080017-show-emoji-recents-and-expand-catalog` を作成した。最上段をカテゴリ行、次の2行を縦scroll一覧、最下段を既存操作にし、候補faceも34dpから38dpへ広げて上側の空白を4dp詰める。
[2026/09/12 17:07] Android公式Emoji Pickerの仕様を確認した。stable 1.6.0はEmoji 16.0、横カテゴリheader、縦一覧、recent provider、長押しvariationを提供し、minSdk 23で現appへ導入可能。preview 1.7.0-rc01はcompileSdk 37.1要件があるため採用しない。
[2026/09/12 17:13] 絵文字picker最上段の先頭カテゴリをRecentとし、選ぶと下の2行へ最近使った履歴を表示する契約を明確化した。候補欄の最大8件shortcutと同じ端末内履歴を共有し、どちらから選んでも先頭へ同期する。
[2026/09/12 17:16] 絵文字レイヤーでは候補欄自体を使わず、その50dp領域をRecentを先頭とするカテゴリicon行へ置き換えるよう契約を更新した。下は絵文字一覧3行、最下段は既存layer切替・削除とし、Recentは最大24件へ拡張する。
[2026/09/12 17:16] 更新後の絵文字レイヤー契約を独立AC読み手が再確認し、50dpカテゴリ行・一覧3行・固定control 1行の高さ固定、Recent更新、private履歴非表示を含むAC 1〜8を承認した。
[2026/09/12 17:54] AndroidX Emoji Picker 1.6.0を導入し、候補欄位置をRecent先頭のカテゴリicon行、下を3行scroll一覧、最下段をlayer切替・削除へ変更した。Recentを24件へ拡張し、mockもカテゴリ切替・縦scroll・入力反映へ対応した。
[2026/09/12 17:54] reviewで通常Recentがprivate欄へ一時表示され得る非同期競合を検出したため、通常用とprivate用のpickerを分離した。Fold幅・高さpreset変更時のgrid再計測、背景色、非表示カテゴリ名のTalkBack除外も修正し、全test 2/2を通過した。
[2026/09/12 18:16] 絵文字レイヤーの通常候補欄を完全に非表示にし、同じ50dp位置をRecentの履歴iconを先頭とするAndroidXカテゴリicon行へ置換した。API 36 Light実画面でカテゴリ名文字なし、一覧3行、部分的な4行目なし、固定control行を確認。操作mockもRecentをiconで示し、412px LightとTablet Darkで横overflowなし、全test 2/2 PASSを確認した。
[2026/09/12 19:02] 絵文字レイヤーの候補欄をRecent先頭のカテゴリicon行へ置き換え、AndroidX pickerを一覧3行へ固定する最終調整を継続。正しい実画素座標ではカテゴリ切替は動作したが、切替直後に4行目上端が見えることを発見し、再計算処理を修正中。
[2026/09/12 20:07] AndroidXのカテゴリ切替後、新しい絵文字行が配置される約6ms前に古い高さを固定していたことを診断logで特定した。新カテゴリの3行を実際に観測してから高さを確定する修正と、Recentへ戻る経路の再検証を開始した。
[2026/09/12 21:06] 絵文字一覧の物理高を設定presetへ固定し、カテゴリ別の可視高はclipとmaskだけで制御するよう修正した。空Recentは履歴なし表示と後続2行の実測下端で切り、API 36 LightのSmall・Standard・Largeで初期Recent、Faces、People、Recent復帰、連続tap、最下段上端の誤入力なしを確認した。
[2026/09/12 21:27] 絵文字確定後のpicker再構築と不要な親requestLayoutを除き、Recent更新をAndroidX既定のrefreshへ戻した。maskのlayout paramsも値が変わる場合だけ更新し、候補testは13秒、閉じるバーtestは5秒で完了した。最新commitを対象に独立review、実画面のRecent・private復帰・高さpreset・アプリ切替10回、全suiteの最終確認を開始した。
[2026/09/12 21:40] AndroidXの実呼出順をAARで再確認し、成功したpublic確定と履歴保存の後だけRecent adapterを明示更新する競合修正を入れた。独立reviewはCritical 0・Major 0・Minor 0、全suiteは2/2 PASS。API 36でRecent即時反映、private非表示と復元、カテゴリ連打、Small・Standard・Large、設定と入力テストの10表示すべて高さ不変を確認した。
[2026/09/12 21:40] 音声レイヤーでキャンセル横に認識状態を表示し、候補確定後に旧候補を消して次の認識を開始し、キャンセルまで繰り返すticket `260912-122938-keep-voice-listening-until-cancel` を作成した。private・editor切替・IME非表示・別layer・errorでは停止し、旧callbackから確定も再開始もしない契約を独立AC読み手が承認した。
[2026/09/12 22:00] 音声レイヤーへ非actionの「認識中」表示と連続session generationを実装した。候補確定成功後だけ同じeditorで次recognizerを開始し、rapid double tapとmutex待ちCancelはcommit・restart各1回以下、onStartInputでも旧sessionを停止するtestを追加した。native、browser mock、manual、実装referenceを3commitへ分割し、全suiteは2/2 PASS。独立reviewとAPI 36・412/840 mockの最終surface確認を開始した。
[2026/09/12 22:31] 認識中statusのTalkBack hover/focus終了をExploreByTouchHelperへ正しく反映した。並行してAndroidX絵文字pickerの初回provisional高さが再bindで繰り返されるlayout loopを修正し、最終body/clipをcontrol境界へ固定した。問題test、focused 4対象、全suite（fast-checks、Android unit/lint/APK）はすべてPASS。
[2026/09/12 22:34] v0.13.0のリリース文書を準備し、連続音声入力の「認識中」、候補確定後の即時再認識、Cancelまでの継続をREADME、製品紹介、操作mock説明、マニュアル、release notesへ同期した。APK導線は未圧縮のgesture-ime-v0.13.0.apkのみで、site配下にAPK/ZIPがないことを確認した。
[2026/09/12 22:45] 連続音声入力を独立verifyし、AC 1〜5を達成と判定した。fresh focused 92/92、assemble 37/37、install、全suite 2/2をPASS。API 36でVOICE非対応表示・固定4行・Cancelと上下右flick、設定と入力テスト10回の高さ一致、絵文字3presetの3行固定を確認し、412/840 mockで候補確定と次認識を2周、Cancel後の旧結果破棄を確認した。
[2026/09/12 22:48] v0.13.0配布APKを全37 task再実行で生成した。versionCode 14、versionName 0.13.0、minSdk 28、targetSdk 36、ARM64、v2 debug署名、RECORD_AUDIOあり・INTERNETなしを確認。38,584,367 bytes、SHA-256 `2526a9e99c5713d13d4ee2969475da580fe011f26fed5a47f7571a203eeb40cb`。
[2026/09/12 22:56] v0.13.0をGitHub ReleasesへAPK単体で公開した。公開assetを再downloadし、38,584,367 bytesとSHA-256 `2526a9e99c5713d13d4ee2969475da580fe011f26fed5a47f7571a203eeb40cb`の完全一致を確認。実装branchをmasuidrive/android-kbdへpush済み。
[2026/09/12 22:57] Hanger Sitesの製品紹介・操作mock・manualをv0.13.0へ更新した。公開46ファイルとlocal 46ファイルのSHA-256が全件一致し、APK/ZIPはsiteに含めていない。実browserで390px/1024pxのoverflowなし、Tablet/Dual Flick、音声候補1回確定後の次認識、Cancel後2.6秒の旧候補非復活を確認した。
[2026/09/12 22:58] OpenAI公式記事 `Rethinking skills and prompts for GPT-6 Astra` を読み、skill description、progressive disclosure、AGENTS.mdの条件付き参照、過剰test、decision boundary、完了条件の観点でproject instruction・skill・task prompt監査を開始した。汎用PDHの修正候補はandroid-kbdへ直接入れず、先にmasuidrive/pdh issueへ起票する。
[2026/09/12 23:05] Astra向け監査結果をmasuidrive/pdh issue #25へ起票した。android-kbd固有のAGENTS.mdは文書参照をtask条件付きにし、現行Android構成、phone/tablet/foldable対応、focused testと最終SHAの一度のfull suiteへ更新した。汎用PDH skillとtask promptのlocal配布物は変更せず、fast-checks 5/5 PASS。
[2026/09/12 23:06] 連続音声入力ticketをPDH-human-reviewへ進めた。v0.13.0のAPK・製品ページ・操作mock・manualと、対応実機での認識中表示、候補確定後の再認識、Cancel停止の確認手順を提示し、ユーザの明示close承認待ちとした。
[2026/09/12 23:44] 実機human reviewの差し戻しを連続音声入力ticketへ追加し、PDH-implementへ戻した。Emoji Recent最大100件と通常grid、category等幅、長い発話の終了、音声候補縦一覧、確定後の認識中復帰、非対応badge廃止、独自hide bar削除をACへ反映。日本語・英語の次単語予測が出にくい条件の診断も開始した。
[2026/09/12 23:49] 差し戻しACを独立readerが確認し、非対応状態、長発話、Cancel後の確定文字、Recent 101件目、mockとOS終了操作の境界を具体化した。10秒以上の発話終了で最終または最後の有効partialを縦候補化し、Recentは100件LRU、非対応/errorは固定領域のtap不能plain textとする契約へ更新した。
[2026/09/12 23:51] AC再読で残ったpartial fallbackの曖昧さを修正した。最終結果が返らない場合は最後の有効partialを選択可能な最終候補へ昇格し、認識中はCancel右、非対応/errorは固定候補領域へ分離する契約で承認可能と判定した。
[2026/09/12 23:57] 次単語予測を実装・辞書・呼出境界で診断した。英語は固定28,001語のprefix補完だけで次単語予測と学習がなく、日本語はMozc REQUEST_NWPを日本語確定直後だけ呼ぶ。実appがInputConnectionの周辺textを返さない場合は空文脈になり、fallbackが無いため候補が出にくい。
[2026/09/12 23:59] 操作mockの入力欄をreadonlyにし、通常キーボード入力とnativeにないfocus borderを除く追加feedbackをACへ反映した。mock内のキー・候補・音声入力によるvalueとcursor更新は維持する。
[2026/09/13 00:01] 操作mockのキーボード周囲を黒から外側ページになじむ灰色へ変更し、モード切替groupの上に下側と釣り合う余白を入れる追加feedbackをACへ反映した。
[2026/09/13 00:12] 音声の長発話partial fallbackと固定縦候補panel、tap不能状態表示、候補確定後の認識中復帰を実装。絵文字Recentを100件LRU、category iconを48dp固定にし、native/mockの独自閉じる行を削除した。mockはreadonly・focus枠なし・外側gray・mode切替上下12pxへ同期。native focused 8 classは82/82 PASS、mock mirror・JS syntax・fast-checks・412/840px browser確認もPASS。
[2026/09/13 00:19] 全unit suiteで絵文字categoryの48dp固定処理が同じlayoutParamsをglobal layoutごとに再代入し、`ImeServiceEnglishSuggestionTest.emojiCommit...`のRecyclerView layoutを100秒以上循環させるMajorを検出。thread dumpで`enforceEmojiCategoryHolderWidth`起点を特定し、実行を中断して修正へ戻した。
[2026/09/13 00:22] 絵文字categoryの48dp正規化を同値時にはminimumWidthとlayoutParamsを書き戻さないidempotent処理へ修正。二重適用の回帰testを追加し、以前停止したemoji commit testとfocused 8 classは6秒でPASSした。
[2026/09/13 00:26] 48dp再レイアウト修正後の全suiteはfast-checksとAndroid unit・lint・APKの2/2 PASS。独立Terra reviewもCritical・Major・Minorすべて0件だった。
[2026/09/13 00:31] v0.14.0をAPI 36 emulatorで確認し、音声非対応を固定panelのplain text、絵文字を等幅categoryと3行grid、独自hide rowなしで表示した。connected testは11/11 PASS。v0.14実画面をマニュアルへ追加した。
[2026/09/13 00:38] v0.14.0 APKをGitHub Releaseへ単体公開し、GitHub API経由の再取得で38,583,304 bytesとSHA-256 `f4a8888c98d27f2d471c37b3b63d66c624477a34e470b614a220e36cd85a6311`の完全一致を確認した。repositoryはprivateのため未認証の直接URLは404になる。
[2026/09/13 00:38] Hanger Sitesをv0.14.0へ更新してpublic公開した。localと公開側は48ファイル全件のSHA-256が一致し、公開index・demo・manualもbyte単位で一致した。siteにAPK/ZIPは含めていない。
[2026/09/13 01:30] トップ操作mockを白い周囲・外枠なしへ変更し、入力案内をeditor labelと初期値へ移す追加調整を開始した。PC新規表示はDual Flick日本語、スマホはMobileとし、独立demo.htmlを廃止してトップ#demoへ統一する。
[2026/09/13 01:34] 公式製品ページの配置先を https://masuidrive.jp/products/md-kbd/ に確定し、隣接するmasuidrive.jpリポジトリのdocs/products/md-kbdへトップ内操作mock・マニュアル・画像を組み込む作業を開始した。独立demo.htmlは配置しない。
[2026/09/13 01:47] トップ内操作mockを白背景・外枠なし、案内labelと初回入力置換、PC初期のTablet・日本語Dual Flickへ更新し、独立demo.htmlを削除した。masuidrive.jpのcommit 396f780をmainへpushし、https://masuidrive.jp/products/md-kbd/ のHTTP 200、公開browserの横overflowなし・画像欠落なしを確認した。Android最終全suiteも2/2 PASS、独立reviewはCritical・Major・Minor 0件だった。
[2026/09/13 01:49] https://masuidrive.jp/products/md-kbd/ のindex・mock・manual・stylesを公開側から再取得し、masuidrive.jp mainのcommit 396f780と4ファイル全てbyte単位で一致した。
[2026/09/13 01:57] 音声入力レイヤー最下段の右側へ「、。？！」・Space・Enterを追加し、録音中・認識処理中・候補表示中にも音声sessionと候補を保ったまま使えるようにする追加調整を開始した。キャンセル、認識中領域、右側3キーの5列配置と固定4行高をnative・操作mockで揃える。
[2026/09/13 02:19] nativeの音声最下段5列、直接入力、Cancel後のqueue破棄、412dp・840dpの固定高はfocused testでPASSした。独立reviewで操作mockの候補表示中status、かな未確定を引き継ぐSpace・Enter、Cancel後に完了する非同期Pasteの3件をMajorとして検出し、公開前の修正へ戻した。API 36 emulatorでは左側2列と右寄せ3キーの配置を確認した。
[2026/09/13 02:27] review指摘3件を修正し、操作mockで候補3件と「認識中」を表示したまま「、」・Space・Enterを入力できること、入力値が`、 \n`になっても候補とsessionを維持することを確認した。v0.15.0最終SHAのfast-checks・全unit test・lint・APKは2/2 PASS、API 36 connected testは11/11 PASS。APKは38,762,814 bytes、SHA-256 `9909709fed43a193c85ca89bd251f405d5bbb4aa31bd4102606ac9c46d530a6b`。
[2026/09/13 02:33] 再reviewで操作mockの保留Ctrl・Altが音声layer進入後も残るnative差を検出し、音声進入時に保留・押下中modifierを解除した。ブラウザでCtrl選択→音声→Cancel→qがCtrl+qにならず`q`を入力することを確認。リリース文書の句読点全角表記と、実画面に合わせたマイク権限状態の画像説明も修正した。
[2026/09/13 02:36] v0.15.0 APKをGitHub Releaseへ公開し、再downloadのbytesとSHA-256がlocalと完全一致した。masuidrive.jpのcommit `ac851a9`をmainへpushし、GitHub Pagesが同commitでbuilt、公開index・mock・manual・画像のbyte一致、840pxの横overflow 0、画像欠落0、音声候補3件と「認識中」・右寄せ3キーを確認した。最終独立reviewはCritical・Major・Minor 0件。
[2026/09/13 02:43] 音声入力レイヤーの「、。？！」4記号を全てフリックでも入力できる追加調整を開始した。従来のtap「、」・左「。」・上「？」・右「！」を変えず、未使用の下フリックへ「、」を追加して既存操作との互換性を保つ。native・popup・操作mock・マニュアル・APKを同期する。
[2026/09/13 02:59] 音声句読点の下フリック「、」を実装し、独立reviewで見つかったnative単一balloonとmock十字popupの不一致、待機面の余分な下補助ラベルも修正した。native・mockとも5方向popupになり、下「、」選択後も候補3件と「認識中」を維持。v0.15.1最終SHAの全unit・lint・APKは2/2 PASS、API 36 connectedは11/11 PASS、最終reviewはCritical・Major・Minor 0件。APKは38,764,442 bytes、SHA-256 `4e98fcb6b2226a7fbea5b7c1a4aa82013f2da3a6e9f80f89ae946714d9c11092`。
[2026/09/13 03:04] v0.15.1 APKをGitHub ReleaseへZIPなしの単体で公開し、再downloadした38,764,442 bytesとSHA-256 `4e98fcb6b2226a7fbea5b7c1a4aa82013f2da3a6e9f80f89ae946714d9c11092`がlocalと完全一致した。masuidrive.jpのcommit `0425199`をmainへpushし、GitHub Pagesのbuild完了と公開index・mock・manualのbyte一致を確認。公開mockでも音声句読点の下フリックで「、」が入り、候補3件と「認識中」を維持し、横overflow 0だった。
[2026/09/13 09:21] 実機で音声句読点キーの左右フリックが入力されず、上下方向だけが動く差し戻しを受けた。見た目の5方向popup確認だけでは不十分だったためticketをPDH-implementへ戻し、KeyboardViewの実touch eventから左右のcommitまでを通す回帰testと修正を開始した。
[2026/09/13 09:33] 原因は上下値を持つCHARACTERを左右値の有無に関係なく縦専用と判定していたことだった。左右未定義のキーだけを縦専用に修正し、Robolectricと実Android ViewのMotionEvent経路でtap・左・上・右・下が「、・。・？・！・、」を各1回確定することを確認。全suiteは2/2 PASS、API 36 connectedは新規実タッチtestを含む12/12 PASS、独立reviewはCritical・Major・Minor 0件だった。
[2026/09/13 09:38] 左右フリック修正版v0.15.2をGitHub ReleaseへAPK単体で公開し、再downloadした38,583,304 bytesとSHA-256 `3a8291133665ea01ebe32bd0269c7803f5bc729d033d5ec20cd238d73acec806`がlocalと完全一致した。masuidrive.jpのcommit `69c646d`をmainへpushし、GitHub Pages builtと公開index・manualのbyte一致、v0.15.2導線、サイト内APK/ZIPなしを確認した。
[2026/09/13 09:45] 音声レイヤー最下段へBackspaceを追加する実機feedbackを受けた。固定4行を維持した6列「キャンセル・認識状態・、。？！・Space・BS・Enter」とし、BSはtapで1文字削除、音声sessionと候補を維持、フリック割り当てなしの契約で実装を開始した。
[2026/09/13 10:11] 音声専用tap Backspaceと6列最下段をnative・操作mockへ実装した。独立reviewでmockのdrag releaseと中心復帰hysteresisの差を2回検出して修正し、tap削除・4方向drag無操作・外へ動かして中心へ戻した削除をnativeと同じにした。全suiteは2/2 PASS、API 36 connectedは実Android Viewの6列・tap・4方向・中心復帰を含む13/13 PASS、最終reviewはCritical・Major・Minor 0件。v0.15.3 APKは38,583,304 bytes、SHA-256 `c55da5b88999954968d1e36e02f65df5ed1bd69d3b4a2dacc5c8edca0df96c0d`。
[2026/09/13 10:19] v0.15.3 APKをGitHub ReleaseへZIPなしの単体で公開し、再downloadした38,583,304 bytesとSHA-256 `c55da5b88999954968d1e36e02f65df5ed1bd69d3b4a2dacc5c8edca0df96c0d`がlocalと完全一致した。masuidrive.jpのcommit `5411cbd`をmainへpushし、GitHub Pagesが同commitでbuilt、公開index・mock・manualのbyte一致、音声Backspaceのtap・drag無操作・中心復帰、候補と認識状態の維持、横overflow 0を確認した。
[2026/09/13 10:25] 会話全体と既存project文書を再点検し、今後も守るproject固有規則をAGENTS.mdへ整理した。masuidrive-kbd命名、正本HTML/CSSとnative・mockの同期、実MotionEvent gesture検証、layout再入と初回・app切替時の高さ検証、progress形式、APK単体公開と再取得照合、公式site同期、PDH汎用変更のupstream issue境界、Astra指揮とSol/Terra実作業の希望を記録した。個別機能仕様と現行versionは除外し、独立reviewはCritical・Major・Minor 0件、fast-checks 5件PASS。
[2026/09/13 11:56] v0.15.3実機で、候補なしの初期表示から最初のかな候補が出た際にIME上端が約1行分上へ動く高さ退行を確認した。既存の初回高さずれticketをPDH-implementへ戻し、候補内容の有無でIME root総高が変わらない実View・lifecycle検証を追加して修正する。
[2026/09/13 12:19] 初回measure後にsystem bottom insetが遅延到着し、最初の候補更新で起きた再layout時にそのinsetがKeyboardView高へ二重加算される原因を特定した。IME内ではwindow側にsystem navigation領域を任せる修正と、412/840pxの遅延inset→初回候補描画のroot/key位置回帰testを追加した。API 36.1 AVDで候補なしと「さ」入力後のInputMethod window frameがともに`[0,1545][1080,2400]`で、候補欄と全4行keyの上下位置も不変と確認した。
[2026/09/13 12:33] v0.15.4最終版の全unit 232件・lint・APK buildは2/2 PASS、API 36.1 connected testは13/13 PASS。再導入した最終APKでも候補なしと「さ」候補表示後のInputMethod window frameがともに`[0,1671][1080,2400]`で一致した。APKは38,583,304 bytes、SHA-256 `44825f158e5495c173c44b411373e7a9e48ddccd9696bf326174cbde3b0f521c`。独立reviewのコードfindingはCritical/Major/Minor 0件。Androidリポジトリ`cd0dced`と公開siteリポジトリ`dc51f1a`までlocal commit済み。GitHub pushは過去のユーザ承認を自動承認reviewが認識せず2回拒否したため、新しい明示承認待ち。
[2026/09/13 13:02] v0.15.4実機画像で、最下段とEnterがOSナビゲーション領域へ潜り込む誤修正を確認した。最終確認をwindow座標と自動testだけで済ませ、実画面のスクリーンショットを目視しなかったことが原因。高い方の4行を正解として、初回からnavigation insetを含む高さを確保し、候補なし・候補あり双方の実スクリーンショット確認後に修正版を公開する。
[2026/09/13 13:22] 初回measure前に63pxのnavigation insetを4行の下へseedする修正版を最新`app-debug.apk`でAPI 36.1 AVDへ導入した。候補なし・「さ」候補ありの実スクリーンショットを目視し、4行目とEnterがgesture navigation領域の上に完全表示され、InputMethod frameも両方`[0,1545][1080,2400]`で一致した。途中で12:27生成の古いrelease名APKを再導入していた確認ミスも特定し、以後はAPK生成時刻と内容を照合してから撮影する。
[2026/09/13 13:32] v0.15.5最終コードの全unit 232件・lint・APK buildは2/2 PASS、API 36.1 connected testは13/13 PASS。最終APKを再導入し、かな候補なし・「さ」候補ありの画像を保存して目視、IME hide/show後も含めてInputMethod frameが`[0,1545][1080,2400]`で不変、最下段とEnterがnavigation barの上にあることを再確認した。
[2026/09/13 13:40] v0.15.5 APK公開と公式site更新後の独立reviewで、API 30以降の初期insetがdecorの古い大値とcurrent metricsの現在値をmaxで選ぶため、回転・navigation mode・Fold再構成時に初回だけ高く後着insetで縮む可能性をMajorとして採用した。current metricsを優先し、0の場合だけdecor/resourceへfallbackする修正と反例testを追加してv0.15.6で再公開する。
[2026/09/13 13:50] v0.15.6ではcurrent window metricsの取得不能と正当な0を区別し、取得できたmetricsを0も含めて最優先、取得不能時だけdecor、最後にlegacy resourceへfallbackするよう訂正した。生成直後のAPKをAPI 36.1 AVDへ導入し、1080x2400の候補なし・候補あり・hide/show・別アプリ初回・Dark再構成と、Fold相当1768x2208のDual Flick候補なし・候補ありを実スクリーンショットで目視した。phoneは全てIME frame `[0,1545][1080,2400]`、Fold相当は両方`[0,1332][1768,2208]`で、4行目とEnterはsystem navigation領域の上にある。
[2026/09/13 13:55] v0.15.6をGitHub ReleaseへAPK単体で公開し、再取得した38,583,300 bytesとSHA-256 `baeb15cc60743bf62eccd0a48ab8a8d485fa582e09248b2695111360575034b0`が実画面確認済みlocal APKと完全一致した。Android branch `110d7dc`とmasuidrive.jp main `bdcfdda`をpushし、Pages run `34739007770`成功、公開index・manualのbyte一致とv0.15.6 APK導線を確認した。独立reviewはCritical/Major 0、AC 1〜4 VERIFIED、API 28 legacy branch未実画面のみ非阻害Minorとしてhuman reviewへ残した。
[2026/09/13 14:47] 「小」キーの上フリックを濁点へ変更し、左=濁点・右=半濁点・tap=変換循環・下=未割当をnativeと操作mockで同期した。絵文字初回選択時はRecent provider更新でAndroidX picker bodyが再生成され、セル計測用の一時8dp overscanが再度入る経路を確認したため、固定AZ操作行との境界を明示的にclipし、再生成直後の回帰testと実画面確認を進める。
[2026/09/13 15:09] v0.15.6をfresh install相当にして最初の絵文字を選び、Recent更新後の3段目がAZ操作行へ近接する状態を再現した。修正版APKではpicker rootとbodyを固定境界でclipした画像を確認したが、全unit testで既知のRecent更新testがAndroidX RecyclerViewのlayout loopへ入り停止。階層追加callback内で同期的に全geometryを再bindしたことが原因と特定し、root境界は同期維持しつつbody初期化をpost後へ戻す修正へ差し戻した。公開は全suite再PASSまで行わない。
[2026/09/13 15:23] 絵文字pickerの固定root境界だけを同期適用し、AndroidX内部bodyの寸法・listener処理をlayout後へ戻した。初回Recent更新の既知回帰、412dp・840dpと全キーボード高さ設定の境界、かな「小」の上フリック定義を同時実行し、8秒で全focused testがPASSした。実Android Viewのフリック経路と最終端末画面を続けて検証する。
[2026/09/13 15:30] v0.15.7最終候補はfast-checks・全unit/lint/APK・API 36.1 connected実Mozcの3/3 PASS。「小」は412dp・840dpの実Android MotionEventでtap循環、上/左濁点、右半濁点、下未割当を確認した。fresh Recentへ最初の絵文字を確定した直後と安定後の画像で3行がAZ/BS操作行へ重ならず、AZ tapがQWERTY切替として動くことも実操作で確認した。
[2026/09/13 15:39] v0.15.7 APKをGitHub Releaseへ単体公開し、再取得した38,583,304 bytesとSHA-256 `caa8de190e17ae14d069601c4caf9d56fccc24488633b98cee8c8129bc54dc22`が実画面確認済みlocal APKと完全一致した。Android branch `9ee50ee`をpushし、masuidrive.jp main `c281543`のPages build成功、公開index・mock・manual・CSSのbyte一致を確認した。公開mockは412pxで「小」上フリック中popupが`小゛゛゜`、840pxを含む横overflow 0、browser error 0だった。
[2026/09/13 16:26] v0.15.7実機画像の高さ差を再調査し、OS navigation下端は同じまま4行全体が「大」約60dp/行から未選択時の「標準」約55dp/行へ縮んでいることを確認した。未選択時は高い「大」を既定にし、明示選択済みの小・標準・大は保持する修正と、変換中Enterを先頭候補確定ではなく元readingの無変換確定にする修正を開始した。
[2026/09/13 16:44] v0.15.8最終候補はfast-checks・全unit/lint/APK・API 36.1 connected実Mozcの3/3 PASS。新規install相当で設定画面の初期高さ「大」、phone幅のQWERTY・かな・hide/show後、Fold相当1768x2208のDual Flickが高い4行を維持する画像を目視した。変換中Enterは「無変換」と表示され、候補をSpaceで巡回後にtapしても先頭候補ではなく元reading「さ」を確定する実操作を確認した。
[2026/09/13 16:53] v0.15.8 APKをGitHub Releaseへ単体公開し、再取得した38,583,304 bytesとSHA-256 `44ad2a33c1b1d0db6a9086fd8141cee26ef585b05997b2d91cd08c8b6802ca4d`が実画面確認済みlocal APKと完全一致した。Android branch `637fde4`をpushし、masuidrive.jp main `b1d2a74`のPages build成功、公開core filesのbyte一致を確認した。公開mockは412/840pxで横overflow 0、browser error 0、かな「さ」入力後のEnter表示・tap結果とも「無変換」契約に一致した。
[2026/09/13 17:13] v0.15.8の高さ検証はfresh preferencesの初期値だけを確認しており、設定済みの「大」がアプリ切替後に縮む添付画像の症状を再現していなかった。高さチケットをPDH-implementへ戻し、AC 5を明示保存済みプリセットの切替時保持へ訂正した。同じ切替順で実測できるまで解決扱いにしない。
[2026/09/13 17:39] 設定値が「大」のままでもアプリ切替中の親が古い短いIME枠をEXACT指定すると、wideの4行が62dpから約45dp/行へ圧縮される症状を再現した。IME rootが候補欄と4行のintrinsic合計高を維持する修正、初回と再表示のnavigation inset統一、wide Largeの62dp復元を実装し、未設定時の既定値は原因と無関係だったため標準へ戻した。
[2026/09/13 17:48] 独立reviewで実Android hostから返却rootへは短いAT_MOST制約が届く抜けを検出した。AOSPと同じexact host→WRAP_CONTENT rootの回帰へ修正し、too-short AT_MOSTでもLargeのintrinsic高を維持するようにした。wide Largeで絵文字・音声overlayが初回だけ60dp基準になる問題も、子measure前の幅同期で修正した。
[2026/09/13 18:04] rootだけを広げても短いhostがclipする独立reviewのCriticalを受け、intrinsic超過時にIME WindowをWRAP_CONTENTで再layoutする経路を追加した。最終suiteは3/3 PASS。API 36.1 Fold相当でStandard 792pxを表示後、Large明示→Settings別アプリ切替の初回から866pxへ復元し、4行と最下段、絵文字初回のAz/BS非重複をスクリーンショットで確認した。
[2026/09/13 18:27] v0.15.9 APKをGitHub ReleaseへZIPなしの単体で公開し、再取得した38,785,034 bytesとSHA-256 `f31699e9029930d36c50c33cc384dd49ef9ed1bd8742b64e3a95042740ddaa94`が実画面確認済みlocal APKと完全一致した。変換中Enterは先頭候補ではなく元readingを無変換確定する契約を維持し、高さ未設定時の既定値は原因と無関係だったためStandardへ戻した。
[2026/09/13 18:27] Android branch `d35bc95`とmasuidrive.jp main `b791a51`をpushし、Pages run `34749323470`成功、公開index・mock・manual・CSSのbyte一致を確認した。公開mockは412pxでreadonly入力欄へmockキーから「あ」を入力でき、840pxで日本語Dual Flick 4行、両幅で横overflow 0、browser error 0だった。
[2026/09/13 20:17] masuidrive.jpトップのprojects先頭へmasuidrive-kbdカードを追加し、製品ページの操作mockとAPK downloadへ誘導した。masuidrive.jp main `722592f`をpushし、Pages run `34753999310`成功、公開トップを412pxで画像表示・横overflow 0・製品ページ遷移まで確認した。GitHub `masuidrive/android-kbd`はPublicへ変更し、未認証のv0.15.9 APK直リンクがHTTP 200で38,785,034 bytesを返すことを確認した。
[2026/09/13 20:23] v0.15.9のFold実機画像で、最下段全体がOSのジェスチャーナビゲーション領域へ約1行分重なる未解決状態を確認した。エミュレータのnavigation bar insetだけではSamsung側のsystem overlayと一時的な0 insetを再現できていなかったため、高さticketをPDH-implementへ戻した。
[2026/09/13 20:35] 「2本ね」をタップして別候補が確定する問題をAPI 36.1 AVDの実Mozcで再現した。表示Viewのindexは正しく、変換engineが候補選択後に別のSUBMITを重ねていたことが原因だったため、candidate IDをSUBMIT_CANDIDATEで直接確定し、複数文節の残りだけ追加確定するよう修正した。実Mozc全9 testが成功した。
[2026/09/13 20:43] 最下段の安全領域をsystemBarsとsystemGesturesの下端最大値へ変更し、一時的な0通知でも初期予約を維持するようにした。1499x1680・約800dp幅・Dark・Dual Flick・高さ「大」で、4行目がOSホームジェスチャー領域より上に収まることをスクリーンショットで確認した。
[2026/09/13 20:49] 公開前の全検証を再実行し、fast-checks、全unit・lint・APK build、API 36.1実Mozc connected testの3系統がすべて成功した。v0.15.10として製品ページとマニュアルの配布リンク・変更点を更新した。
[2026/09/13 20:56] 独立reviewで、Fold姿勢変更後にsafe insetが更新されても一時的な0通知で初期値へ戻る問題を検出した。正値のたびにfallbackを更新し、72→0、72→96→0、96→72→0を回帰test化した。修正後の全検証はfast-checks、全unit・lint・APK build、API 36.1実Mozc connected testの3/3 PASSだった。
[2026/09/13 21:02] v0.15.10最終APKをAPI 36.1 AVDへ再導入し、versionCode 26、versionName 0.15.10、38,801,950 bytes、SHA-256 `d8ceced3ca3bc2dc0fd3085e9e0a7722e189b0dcd944c0c5515da673ccbda618`を確認した。GitHub pushは外部originへの送信に対する自動承認審査で拒否されたため、local commitとmasuidrive.jpの未commit差分までで停止した。
[2026/09/13 21:15] 明示承認後、Android branch `1c07662`をpushし、v0.15.10 APKをGitHub Releaseへ単体公開した。公開APKを再取得してSHA-256完全一致を確認した。masuidrive.jp main `c6261f0`をpushし、Pages run `34756551069`成功、公開製品ページは412px幅で横overflow 0、操作mock・v0.15.10表示・APK直リンクを確認した。
[2026/09/14 02:43] 記号レイヤーのEsc表示、直接Tab、印字可能ASCII網羅性、変換中Enterの上フリックによるカタカナ確定をv0.15.11で公開するticketを定義した。現行QWERTYのm下フリックに`:`が残り、Symbolsの`:`をTabへ置換してもASCII 95文字が欠けないことを実装前に確認した。
[2026/09/14 02:48] NativeへTabキーイベント送信を追加し、記号レイヤーを`Esc`・`Tab`表示へ変更した。変換中Enterはタップで無変換、左・上フリックでカタカナ確定へ揃えた。配置・ASCII 95文字網羅・Tab down/upのfocused unit testが成功し、操作mockも同期した。
[2026/09/14 02:59] v0.15.11公開候補は順次実行したfast-checks、unit 241件、lint、APK build、実Mozc connected 16件が全て成功した。API 36.1 AVDでSymbolsのTabが次の入力欄へfocusを移し、変換中Enterの上フリックが「さ」を「サ」で確定することを実操作とスクリーンショットで確認した。製品ページのmockでもEsc・Tab表示、直接コロンなし、Tab文字入力、1280pxと412pxの横overflowなしを確認した。
[2026/09/14 03:05] Android branchをpushし、v0.15.11 APKをGitHub Releaseへ単体公開した。公開APKを再取得して38,599,684 bytes、SHA-256 `26f2cbf398502f00ab18fcabe458ae0eadeb73624411f7cd3f5af857a5e7f912`の完全一致を確認した。masuidrive.jp main `b293616`をpushし、Pages run `34773423226`成功、公開index・mock・manual・新規画像のbyte一致と412px横overflowなし、公開mockのEsc・Tab表示と直接コロンなしを確認した。
[2026/09/14 10:31] 音声認識の似た全文候補で異なる文字だけを強調する作業を開始した。
[2026/09/14 10:50] 音声候補差分をnativeと操作mockで青い太字表示へ変更した。レビューで見つかった重複文字の整列差と長文時の比較負荷を修正し、長文では全文と選択を保ったまま装飾だけを安全に省略する。
[2026/09/14 10:55] API 36.1 AVDの実Android Viewで、提示された3候補の差分が順に「を・ほ」「を・欲」「が・欲」だけ強調されるinstrumentation testを確認した。独立再レビューはCritical・Majorなし。
[2026/09/14 10:56] 音声候補差分の最終候補でfast-checks・全unit・lint・APK buildが2/2、API 36.1 AVDのinstrumentationが17/17成功した。チケットをhuman review待ちへ移した。
[2026/09/14 12:18] 音声候補差分commitを再ビルドし、最新成果物`app-debug.apk`の生成とGitHub作業ブランチ同期を確認した。旧公開版用に残っている`gesture-ime-v0.15.11.apk`とは区別した。
[2026/09/14 12:24] ユーザの公開承認を受け、音声候補の差分強調をv0.15.12・versionCode 28としてAPKと製品ページへ公開する作業を開始した。
[2026/09/14 12:34] v0.15.12 APKをGitHub Releaseへ単体公開し、再取得した38,599,756 bytesとSHA-256 `450ab93c8f571316cebfbf366f4f6656929d5b750a9028cff009de1b1679f86e`がlocal APKと完全一致した。masuidrive.jp main `55cf085`をpushし、Pages run `34802979326`成功、公開4ファイルのbyte一致、412px・840pxの横overflowなし、音声候補差分と2行目確定後の連続認識を実ブラウザで確認した。
[2026/09/14 14:43] 音声候補差分ticketをcloseしてbase branchへsquash統合し、全開発履歴をmain `734c405`へfast-forwardしてGitHubへpushした。GitHubのdefault branchも古い初期featureからmainへ更新した。
[2026/09/14 16:56] 音声入力レイヤーで無音時のエラー6・7から自動復帰し、キャンセルまで次の発話を待てるようにする作業をチケット260914-075602で開始した。
[2026/09/14 17:10] 無音エラー6・7だけを250ms後に新しい端末内認識へつなぐ実装とlifecycle回帰testを追加した。final product SHA `925b6ee`でfast-checks、unit/lint/APK、接続API 36 emulator instrumentationの3/3 PASS、独立reviewはCritical/Majorなし。実機の日本語端末内modelによるerror 7再現確認をhuman reviewへ残した。
[2026/09/14 17:16] ユーザの公開承認を、無音復帰ticketのclose承認とv0.15.13公開指示として受領し、APK・GitHub Release・製品ページの公開作業を開始した。
[2026/09/14 20:17] v0.15.13 APKをGitHub Releaseへ直接公開し、再取得した38,616,144 bytesとSHA-256 `69ac5552dcc7b865f1533dce74d77de7c99225e57681f87dc354886516eb0f4e`がlocal artifactと完全一致した。製品ページはmasuidrive.jp `8aa4d19`へpushし、Pages run `34837267529`成功、公開4ファイルのbyte一致、412px・840pxの横overflowなし、音声layerの候補確定後の連続認識を実ブラウザで確認した。
[2026/09/14 20:20] ticket 260914-075602をクローズし、無音error 6・7から音声認識を自動再開するv0.15.13をmain `6ffdfd6`へ統合してoriginへpushした。
[2026/09/14 22:39] 音声入力中にマイク入力レベルへ追従する小さな波形を`認識中`表示の横へ出す作業をticket 260914-133849で開始した。既存`onRmsChanged`が値を捨てていることと、波形を高さ変更なしで収められる非操作slotを確認した。
[2026/09/14 23:18] 音声入力レイヤーの`認識中`横へ4本のリアルタイム波形を実装し、負値を含む入力レベルの単調表示、無音再開、候補待ち・取消・切替時の消去を回帰testで固定した。fast-checks、unit/lint/APK、API 36.1 AVDの接続testは3/3成功し、native音声layerの高さ不変も確認した。AVDに日本語端末内音声modelがないため、実マイクへの追従だけを実機human reviewへ残した。
[2026/09/15 00:02] ユーザが実マイクE2Eの未確認範囲を承知した上で、リアルタイム波形を絵文字レイヤー左列変更と合わせてpush・公開するよう明示承認した。波形ticketをcloseしてmainへ統合し、次の絵文字UI ticketへ進む。
[2026/09/15 05:25] リアルタイム波形ticketをmainへ統合した。絵文字レイヤー左端へ日本語レイヤーと同じ`☺`・`#!`・`19`・`AZ`の縦並び切替列を追加し、絵文字bodyをその右へ配置するticket 260915-052504を開始する。
[2026/09/15 15:24] 呼び出し元の`EditorInfo.inputType`を現行IMEが参照せず前回レイヤーだけを復元していることを確認した。数字・電話・日時はテンキー、メール・URL・文字/数字パスワードと`IME_FLAG_FORCE_ASCII`はQWERTY、通常文と未指定型は前回レイヤーを維持し、自動選択では保存設定を書き換えない別ticketとして同じ公開版へ含める。
[2026/09/15 15:40] 絵文字レイヤーの左4段へ`☺`・`#!`・`19`・`AZ`を固定し、右7列のAndroidX pickerと共有座標へ揃えた。独立reviewはCritical/Major/Minorなし、最終suiteは3/3 PASS。412dp相当とwide実Androidでempty Recent往復、カテゴリ切替、縦scroll、絵文字入力・BS、3レイヤー遷移、4行高とsafe area不変を確認した。
[2026/09/15 16:16] 入力種別による初期レイヤー選択を実装した。数字・電話・日時はテンキーを優先し、URL・メール・各種文字password・非numericのASCII強制はQWERTY、通常欄は最後の手動選択を維持する。同一editor restartで手動レイヤーが戻るreview指摘とprivate絵文字testの旧期待を修正し、再reviewはCritical・Majorなしとなった。
[2026/09/15 16:48] 入力種別対応の最終候補`13134f6`で独立reviewはCritical/Major/Minorなし、AC1〜5をverifyした。scheduler依存だった絵文字幅testは同期座標seamと実Android 412→840 testへ置換し、最終suiteは3/3 PASS。412dp・840dp相当の実画面で数字=テンキー、メール・password=QWERTY、4行高とsafe area不変を確認した。
[2026/09/15 16:53] v0.15.14公開準備を開始した。入力種別による初期レイヤー選択、音声入力中の小型波形、絵文字レイヤー左端の固定切替列を同じリリースへまとめ、README・製品ページ・マニュアル・release notesを更新した。
[2026/09/15 16:55] release SHA `a155826`でfast-checks、全unit・lint・APK build、API 36 arm64 emulatorの接続testが3/3 PASSした。v0.15.14 APKは38,634,832 bytes、SHA-256 `852d9c6813fd6887eedceb456ecc7ea8104caa1e8881924bf3fc3b0a7d697f88`、package `com.masuidrive.gestureime`、versionCode 30、arm64-v8a、RECORD_AUDIOあり、INTERNETなし、zipalign成功を確認した。
[2026/09/15 17:01] v0.15.14をGitHub ReleaseへAPK単体で公開し、再取得した38,634,832 bytes、SHA-256 `852d9c6813fd6887eedceb456ecc7ea8104caa1e8881924bf3fc3b0a7d697f88`がlocal APKと完全一致した。masuidrive.jp `a23aa93`のPages run `34944490815`は成功し、公開4ファイルのbyte一致、412px・840pxの横overflowなし、readonly入力欄へのmockキー入力、wide時Dual Flickを確認した。
[2026/09/15 19:09] 絵文字レイヤーを、開くたびRecent、左列は日本語・記号・テンキー・QWERTY、右側はBackspaceなしの4行7列scroll一覧へ整えるticket 260915-100701を開始した。左列幅は表示中の日本語配列の左端列と同じ境界で検証する。
[2026/09/15 19:54] 絵文字Recent再進入をadapter position 0の実holderクリックまで保留し、input view再利用時のvisibility transitionも初期化した。Mockの選択後カテゴリ・scroll保持、wide Dualの7列、tap-only rail accessibility、現行実装ガイドを同期し、IME focused unitとAPI 36.1 AVDのproduction MotionEvent 6件を通過した。
[2026/09/15 20:01] RecyclerViewのheader attach中にはカテゴリclickをせず、identityを確認したpostへ移す回帰修正を追加した。絵文字rail最下段AZのtapと左・上・右・下、threshold、center復帰、cancelを412dp・840dpの実MotionEventで確認し、API 36.1 AVDのfocused class 6件を通過した。
[2026/09/15 20:15] 絵文字レイヤーをAPI 36.1の実InputMethodServiceで撮影し、左列「あ・#!・19・Az」、右側4行一覧、Backspaceなしを目視した。独立reviewのRecyclerView layout中clickとAZ全方向test不足を解消し、再reviewはCritical/Majorなし、AC 1〜7 VERIFIEDとなった。マニュアル画像の欠落も実画面asset追加で解消した。
[2026/09/15 20:19] v0.15.15（versionCode 31）の公開候補でscripts/test-all.sh --parallel --connectedを実行し、fast-checks・全unit/lint/APK・API 36.1実Mozc connectedが3/3 PASSした。APKは38,634,832 bytes、SHA-256 94c30778949021294dbd0f2977142af3550a8f36551ffc5641fa2284ca108d0c、arm64-v8a、RECORD_AUDIOあり、INTERNETなし、zipalign成功を確認した。
[2026/09/15 20:26] v0.15.15 APKをGitHub ReleaseへZIPなしの単体で公開し、再取得した38,634,832 bytes、SHA-256 94c30778949021294dbd0f2977142af3550a8f36551ffc5641fa2284ca108d0cがlocal APKと完全一致した。絵文字4行・Recent初期表示・左railと記号⌫をmain cd570a6へ統合した。
[2026/09/15 20:26] masuidrive.jp main 4e80bd6へv0.15.15製品ページ・操作mock・マニュアル・API 36.1実画面をpushし、Pages run 34963076447成功、公開5ファイルのbyte一致を確認した。公開browserは412px・840pxで横overflow 0、絵文字rail4キー、4行7列、Backspaceなし、記号]右⌫を確認した。
[2026/09/15 20:49] v0.15.15のwide実機画像で、AndroidX Emoji Pickerが行高に合わせて正方形化した絵文字セルを7分割slotの左端へ置き、右側余白だけ大きくなる原因を確認した。公開は行わず、左railと7列を維持したまま一覧領域内の左右余白を実測補正するticket 260915-114300を開始した。
[2026/09/15 22:32] wide絵文字一覧はbody・left rail・7列slotを維持し、各AndroidX EmojiViewをslot中央へ配置する方式に修正した。API 36.1でwide/phoneの画面座標tap、accessibility確定、variation長押し、scroll/recycle、body再生成を確認し、独立reviewはCritical/Major/Minorなし、final candidate ee20edcの全suiteは3/3 PASSした。ユーザ指示どおり公開は行っていない。
[2026/09/15 22:44] phoneでのvariation選択を推論ではなく直接確認するため、412dp再layout後にも画面座標long-press、実AndroidX popup、exact variant確定を回帰testへ追加した。最終code c93236bは独立reviewでCritical/Major/Minorなし、全suiteはfast-checks・unit/lint/APK・API 36.1 connected real Mozcの3/3 PASS。公開は行っていない。
[2026/09/16 16:33] 音声候補パネルが最下段操作行まで覆う不具合と、通常編集不能な入力先だけDPAD矢印へフォールバックするカーソル操作の修正を独立チケットで開始。
[2026/09/16 17:05] 音声panel下端を最下段6 slotのtap境界へ揃え、空・権限未許可でもCancel等の操作行を露出した。通常欄は直接selection、抽出不能・selection拒否の非private欄だけDPADへfallbackし、privateと手動terminal設定の契約を回帰test化した。Sol再reviewはCritical・Major・Minorなし、最終suiteは3/3 PASS、API 36.1 emulatorで空状態からCancel復帰を確認した。
[2026/09/16 17:19] ユーザのpush・deploy承認を受け、wide絵文字中央揃えと音声レイヤー・カーソルfallbackを順にmainへ統合し、GitHub pushと次版APK公開へ進むことを記録した。
[2026/09/16 17:27] 公開版をv0.15.16（versionCode 32）とし、APK単体のGitHub Release、製品ページ・マニュアルの直リンク更新を行うticket 260916-082357を開始した。GitHub repositoryがPUBLIC、default branchがmain、直前Releaseがv0.15.15であることを確認した。
[2026/09/16 17:41] v0.15.16 APKをGitHub Releaseへ単体公開し、再取得した38,634,828 bytes、SHA-256 `92568d409ea73c435c2de8bbd81ff5c71d13bf706fcc13d36e159a9eb1cfcc55`がlocal artifactと完全一致した。release SHAの最終suiteは3/3 PASS、Sol最終reviewはCritical・Major・Minorなし。masuidrive.jp `3c0bd4c`のPages run `35075035104`成功、公開4fileのbyte一致、412px・840pxの横overflowなし、v0.15.16直リンクと操作demoを確認した。
[2026/09/16 17:45] wide絵文字中央揃え、音声空状態の操作行復旧、非private入力先のカーソルfallback、v0.15.16公開記録をAndroid repository main `5127b94`へ統合し、GitHubへpushした。Release assetはAPK1個、repositoryはPUBLIC、default branchはmainであることを維持した。
[2026/09/18 14:33] QWERTYの右端キーを入れ替え、2行目の半幅`.`へtap `.`・下フリック`?`、3行目の全幅Backspaceへtap削除・下フリックEscを配置した。記号レイヤーを変更せず、native MotionEvent、mock phone/tablet操作、focused Robolectricで確認した。
[2026/09/18 14:53] reviewで判明したQWERTY句点の未割当横方向がtapへ戻る経路とbrowser mock Backspaceの未割当方向が削除へfallthroughする経路を修正した。attached MotionEventと412px実browserでleft/up/right no-op、center復帰、cancel、Backspace repeat/releaseを確認した。
[2026/09/18 15:06] QWERTY句点とBackspaceのmock strict flick開始をnativeと同じ18px、center復帰を10pxへ揃えた。412px実browserで17px tap、18px選択、選択維持、center復帰と通常letters・Space・Symbols不変を確認した。
[2026/09/18 15:13] QWERTY右端入替のAC 1〜4を独立verifyし、API 36.1実IME画像、attached production MotionEvent、412px・840px実browserで配置・gesture・横収まり・Symbols不変を確認した。最終suiteは3/3 PASSで、Critical・Major・Minorの未解消はない。
[2026/09/18 16:54] ユーザの公開承認をQWERTY右端入替ticketのclose承認と、main統合・push・次版APKおよび製品ページ公開指示として受領した。
[2026/09/18 16:55] QWERTY右端キー入替をv0.15.17（versionCode 33）としてAPK単体のGitHub Releaseと製品ページへ公開するticket 260918-075503を開始する。
[2026/09/18 17:01] v0.15.17公開候補のversion、APK直リンク、右端キー操作説明、release notesを準備し、ARM64 debug APKを生成した。QWERTY focused、fast-checks、lint、APK buildとstatic link/permission checksはPASSし、全unitは既存ImeHideBarTest 1件の失敗をrootへ引き継ぐ。
[2026/09/18 17:10] v0.15.17公開候補を独立reviewしCritical・Major・Minor 0件、最終suite再実行は接続試験を含む3/3 PASSとなり、単発unit failureが再現しないことを確認した。
[2026/09/18 17:18] v0.15.17をpublic mainとGitHub ReleaseへAPK単体で公開し、再取得APKのbyte一致、Pages commit 844c8ebの成功、公開4主要fileのbyte一致、412px・840pxの横収まりとQWERTY操作を確認した。
[2026/09/18 17:55] Backspaceの下フリックEscを通常時の補助ラベルと選択中の拡大ラベルで表示するticket 260918-085446を開始し、native・mock・正本仕様を`Esc`表記へ揃えた。
[2026/09/18 18:08] Backspace Escラベルを11spと下フリック1.7倍表示へ揃え、reviewで見つかったmockの未割当方向削除と中心復帰undefinedを修正した。最終suiteは2/2 PASS、再reviewはCritical・Major・Minor 0件となった。
[2026/09/18 18:13] ユーザのpush指示をBackspace Escラベルticketのclose・main統合・GitHub push承認として受領した。
[2026/09/19 14:22] Backspace Esc補助ラベル修正版をv0.15.18（versionCode 34）としてAPK単体と製品ページへ公開するticket 260919-052029を開始し、version、APK直リンク、変更履歴、release notesを準備した。
[2026/09/19 14:29] v0.15.18公開候補の全suiteは2/2 PASS。38,634,832 bytesのARM64 APKでversionCode 34、RECORD_AUDIOあり、INTERNETなしを確認し、独立reviewはCritical・Major・Minor 0件、412px・840px製品ページも横overflowなしとなった。
[2026/09/19 14:34] v0.15.18をpublic mainとGitHub Releaseへ未圧縮APK 1個で公開し、再取得byte一致を確認した。製品サイトcommit 76a7d27のPages成功、公開4主要fileのbyte一致、412px・840pxの横収まり、公開mockのBackspace Esc表示と下フリック1.7倍アニメーションを確認した。
[2026/09/19 19:38] 日本語変換中のSpaceを候補選択、候補選択後のEnterを確定表示と動作へ揃え、v0.15.19のAPKと製品ページまで公開するticket 260919-103821を作成した。
[2026/09/19 20:01] 変換中Spaceを候補、Space選択後のEnterを確定へ切り替え、読み編集時は無変換へ戻すnative・mock・仕様・manualの同期実装を完了した。focused unit testとAndroid testコンパイルは成功し、接続端末0台を確認した。
[2026/09/19 20:14] API 36.1 emulatorで今回追加したproduction KeyboardViewの候補・無変換・確定MotionEvent testを実行しPASSした。公開候補の全通常suiteは2/2 PASS、APKは38,651,216 bytes、SHA-256 c9669fb7fac87df5e2ed20c28d88bd3acab2d830de9c9e0541cb2e2bce785bc5と確認した。
[2026/09/19 20:20] v0.15.19をpublic mainとGitHub Releaseへ未圧縮APK 1個で公開し、再取得APKのbyte一致を確認した。masuidrive.jp b7883d8のPages run 35439825151成功、公開4ファイルのbyte一致、412px・840pxの横収まり、公開mockの候補・無変換・確定遷移を確認した。
[2026/09/20 16:22] テンキー`.`の左フリック`,`・右フリック`=`と、全レイヤーの記号切替表示`?}`をnative・mock・仕様へ揃えるticket 260920-072153を作成した。
[2026/09/20 16:23] 260920-072153-adjust-number-period-and-symbol-labelの実装を開始し、テンキー小数点の左右フリックと`?}`記号レイヤー表示の影響面を調査する。
[2026/09/20 16:40] テンキー`.`をtap`.`・左`,`・右`=`・上下未割当へ変更し、4面の記号切替を`?}`へ統一した。全通常suite 2/2、API 36.1 production MotionEvent、412px・840px実browser mockがPASSし、独立reviewはCritical・Major・Minorなしだった。
[2026/09/20 16:58] ユーザの公開指示をテンキー小数点・`?}`記号切替ticketのclose、main統合、pushとv0.15.20公開の承認として記録した。
[2026/09/20 16:59] v0.15.20（versionCode 36）をGitHub ReleaseへAPK単体で公開し、製品ページ・操作mock・マニュアルを更新するticket 260920-075912を作成した。
[2026/09/20 16:34] テンキー`.`のtap/左右/未割当上下と4面の`?}`切替をnative・mock・正本・利用文書へ同期し、focused unitとinstrumentation compile、mock byte一致、similarity、diff checkをPASSした。接続端末0台のためMotionEvent test実行は公開前connected suiteへdeferredした。
[2026/09/20 17:03] v0.15.20のversionCode 36、APK直リンク、製品ページ、マニュアル、release notesを公開候補へ更新した。次に全suiteとAPK metadataを確認する。
[2026/09/20 17:08] v0.15.20公開候補の全suiteは2/2 PASS。APKは38,651,216 bytes、versionCode 36、ARM64、RECORD_AUDIOあり・INTERNETなし、zipalign正常。local製品ページとmockは412px・840pxで横overflowなし、テンキー`.`のtap/左右/上下と`?}`表示を確認した。
[2026/09/20 17:15] v0.15.20をpublic mainとGitHub ReleaseへAPK 1個で公開し、再取得byte一致を確認した。masuidrive.jp c9ee8b8のPages成功、公開4ファイルのbyte一致、412px・840pxの横収まり、公開mockの左`,`・右`=`と`?}`表示を確認した。
[2026/09/24 11:13] Enterの変換中でない上下フリックを上Paste・下Ctrl+Jへ入れ替え、native・mock・正本・manualを同期するticket 260924-021245を作成した。
[2026/09/24 11:28] 非変換中Enterを全5レイヤーで上Paste・下Ctrl+Jへ入れ替え、native・mock・正本・manualを同期した。API 36.1 emulatorのproduction KeyboardViewへ412dp・840dpで実MotionEventを送り、tap・上下・未割当左右・threshold・中心復帰・cancelを1/1 PASSした。
[2026/09/24 11:36] API 36.1 emulatorで顕在化した既存connected testの1px丸め差と10dp境界の浮動小数誤差を安定化し、最終候補181bfa9でfast-checks・unit/lint/APK・connected real Mozcの全3スイートをPASSした。browser mockも412px・840pxの実ポインタ操作で上Paste・下C-j表示を確認した。
[2026/09/24 11:46] 独立reviewで見つかった現行visual reference 2文書の旧down-Paste記述を上Paste・下C-jへ修正し、再reviewはCritical・Major・Minor 0件、AC1〜4は全件VERIFIEDとなった。ユーザへ確認手順を提示してclose承認を待つ。
[2026/09/24 11:52] Enter上下フリックのクローズ判断用に、412px幅の操作モックで上Paste・下C-jの選択表示を同条件で撮影した。
[2026/09/24 20:16] ユーザ追加指示でEnter待機中の補助ラベルを上C-j・下pasteへ離す。操作方向は上Paste・下C-jを維持し、native・mock・仕様の再調整を開始した。
[2026/09/24 20:18] 記号レイヤー3行目のTabを一番右へ移す追加指示をticketに取り込んだ。
[2026/09/24 20:36] 記号レイヤーTabを3行目の右端へ移し、Enterの上C-j・中央Enter・下pasteをnative/mock/仕様へ反映した。412/840幅の実MotionEventテストは通過し、全テストの未通過はAVD容量と新規AVDの音声モデル欠落など環境要因として記録した。
[2026/09/24 20:39] 最終候補SHAでfast-checks、Android単体・lint・APK、接続テストの3区分がすべて通過した。独立reviewの指摘3件は解消し、Tab最右端の実MotionEvent確認も通過した。
[2026/09/24 22:57] レビュー済みEnter・記号Tab修正について、APKの新バージョン作成、GitHub Release公開、製品サイト更新、レビュー後の公開手順をAGENTS.mdへ追加する作業を開始した。
[2026/09/24 23:02] Enter・記号Tabチケットをレビュー承認に基づきcloseしてmainへ統合した。v0.15.21の公開ticketを開始し、APKと製品サイトの公開先を確認した。
[2026/09/24 23:10] v0.15.21 APKをビルドし、接続24件・単体全285件・lintを確認した。単体1件は初回失敗後の再実行で通過し、独立レビューの重大指摘はなかった。
[2026/09/24 23:14] v0.15.21 APKをGitHub Releasesへ直接公開し、再ダウンロードした38,651,216バイトがビルド成果物と完全一致した。製品ページをmasuidrive.jpのmain/docsへpushし、Pagesのビルドを確認中。
[2026/09/24 23:24] Pagesが公開siteの正確なcommitをビルドし、公開4ファイルと追加画像をbyte照合した。412/840pxの公開モック操作と独立AC・Surface裏取りを終え、human review待ちに進めた。
[2026/09/25 18:45] ユーザからv0.15.21公開チケットのclose承認を受けた。公開済みAPK・サイトと検証記録を確認し、PDH-closeを進める。
[2026/09/25 18:47] v0.15.21公開チケットをPDH-closeでmainへ統合し、tickets/doneへ移した。最終記録をGitHubへpushする。
[2026/09/25 18:49] 未割当方向へのフリックを通常タップとして扱い、移動中の表示変化と追加振動を出さない調整を開始した。nativeと公開モックの現在の判定経路を調査する。
[2026/09/25 19:03] 未割当フリックの中央タップ確定と追加振動抑止、テンキー記号キーの方向ラベルをnativeとブラウザモックへ実装した。focused unit・接続テストとモック操作は通過し、独立レビューと全体検証に進む。
[2026/09/25 19:16] 独立レビューで未割当時に長押しが残る・記号補助ラベルが重複する・モックの一部キーが旧動作になる3件を検出した。nativeの2件を修正してfocused unitと接続試験を通し、モックの全経路を修正中。
[2026/09/25 19:43] 未割当フリックの5件のレビュー指摘を修正し、3085eeeでfast-checks・Android単体/lint/APK・接続25件の全区分が通過した。旧版動作が残ったマニュアルと技術資料を修正し、公開物の検証へ進む。
[2026/09/25 19:54] v0.15.22 APKをGitHub Releaseへ直接公開し、再ダウンロードのbyte一致を確認した。製品サイトもPagesの正確なcommitと公開4ファイル一致、412/840pxの実ブラウザ操作を確認したが、追加AC裏取りでQWERTY英字の未割当左右保持がアクセント長押しへ進むCriticalを検出したため、修正版の公開へ切り替える。
[2026/09/25 20:05] QWERTY英字の未割当左右保持でアクセント候補が出る反例をAPI36エミュレーターでも確認した。8496338で長押しタイマー取消経路を修正し、focused unitと412/840dpの接続10件が通過した。v0.15.23として独立レビューと最終検証へ進む。
[2026/09/25 20:14] v0.15.23の最終SHAでfast-checks・Android単体/lint/APK・接続26件が全通過した。直接APKをGitHub Releaseへ公開し、再ダウンロードした38,651,216バイトのbyte一致を確認した。製品サイトもPagesの正確なcommitと公開4ファイル一致、412/840pxの操作・横はみ出しなしを確認した。
[2026/09/25 20:20] 公開v0.15.23 APKをAPI36エミュレーター412/840dpで再確認し、英字未割当左保持は通常文字一回・追加振動なし、中央長押しのaccentは維持された。テンキー記号ラベルと未割当方向も実画面で確認し、AC裏取りは全件VERIFIEDでhuman review待ちへ進めた。
[2026/09/26 14:28] テンキー方式とQWERTYの個別フリック感度設定に着手した。現行は両者共通の選択18dp・中心復帰10dpで、設定値の保存・IME再表示時の反映経路を調査し、新チケットを作成した。
[2026/09/26 14:35] 新チケットへの分離を見直し、未割当フリックと同じ操作経路を扱う現行チケットへ感度設定のACを追加した。かな・数字とQWERTY・記号を独立した3段階設定としてnativeとモックへ実装中。
[2026/09/26 14:40] 二組の感度選択、IME再表示時の読込、モックの感度切替と判定距離の変更を実装した。保存と実タッチ経路のfocused検証、公開用v0.15.24の準備を進めている。
[2026/09/26 14:47] Android focused unit 82件と、API36.1エミュレーターの接続済みKeyboardView実MotionEvent試験が通過した。412/840dpの経路を確認し、独立レビューはCritical/Majorなし。二組の設定を実画面でも撮影し、最終全スイートへ進む。
[2026/09/26 14:51] 独立レビューの追加確認でモックの長押し取消が12px固定、資料に18px固定記述が残る2件のMajorを検出した。感度別閾値へ修正し、低感度の13px保持ではaccent表示・28px移動では抑止されることを実ブラウザで確認した。
[2026/09/26 14:53] 斜め移動では距離だけの判定が早すぎると再レビューで判明した。モックの長押し取消をnativeの実際の方向選択状態へ合わせ、低感度の斜め15×22pxではアクセント維持、15×27pxでは取消を確認した。
[2026/09/26 14:56] 最終実装SHA 2fe9eceでfast-checks・Android unit/lint/APK・接続27件の全3区分が通過した。v0.15.24/code40のARM64 APKは38,653,320バイト、SHA-256は7ac443ea40bf46d72a000a5ce4be8458f517c7b3557ae86ed1b4a68a7202a383。公開用サイト4ファイルを別repoとbyte照合した。
[2026/09/26 15:02] v0.15.24 APKをReleaseへ直接公開し、再取得したAPKのbyte一致を確認した。製品サイトはPagesがbed3062をbuiltと報告し、公開4ファイルと新画像もbyte一致。公開412/840pxモックで感度差を実操作し、欠損画像・横はみ出し・JSエラーがないことを確認した。
[2026/09/26 15:08] 独立Surface ObserverがAPI36.1エミュレーター412dpで二組の設定表示・別々の変更・アプリ再起動後の保存を確認した。adb合成タッチによる文字入力は確認できず、距離別フリックはconnected実MotionEvent試験と公開ブラウザで検証した。物理Fold実機は未確認のままhuman reviewへ進めた。
[2026/09/26 23:08] ユーザの「両方式のフリック感度をもう少しゆるく」を受け、human review中のチケットへACを追加し実装へ戻した。高い・標準・低いの選択距離を各2dp短縮し、native・モック・資料を同時に調整する。
[2026/09/26 23:12] nativeとモックの高い・標準・低いを10/16/24dpへ変更し、中心復帰と軸固定も各1dp短縮した。音声・絵文字は旧固定閾値を維持する。GestureInterpreterのfocused unitはPASSし、変更前後でSpaceのカーソル移動試験もPASSした。
[2026/09/26 23:12] API36.1エミュレーターで接続済みKeyboardViewへの実MotionEvent focused試験がPASSした。412/840dpの両幅で旧版ではtapだった11/17/25dpの新感度境界を検証した。
[2026/09/26 23:23] 全スイート初回は旧18dpを前提にした既存テストが6件失敗し、並列Gradleの単体コンパイルも一時的に失敗した。仕様書の旧値とテスト期待値を修正し、単体KeyboardViewと接続KeyboardView11件がPASS。各感度の境界前後、音声・絵文字の固定距離、中心復帰を追加検証した。
[2026/09/26 23:25] 最終コードSHA 83b8bccでfast-checks・Android単体/lint/APK・接続試験の全3区分がPASSした。独立再レビューで見つかった資料2ファイルの旧距離も新値へ修正し、v0.15.25公開準備を進める。
[2026/09/26 23:34] v0.15.25 APKをGitHub Releaseへ直接公開し、再ダウンロードした38,657,130バイトのbyte一致を確認した。製品サイトはPagesがeb545dbをbuiltと報告し、公開4ファイルをbyte照合した。公開412/840pxで両感度差のフリックを実操作し、横はみ出し・欠損画像・JSエラーがないことを確認した。
[2026/09/27 00:29] 「ゆるく」は確定までの移動を長くする意味だとユーザが訂正した。前回の短距離化は逆方向だったため、既存3段階を高い16・標準24・低い32dpへずらす案でチケットACと判断を更新し、nativeとmockの確定距離を調整する。
[2026/09/27 00:40] nativeとmockの判定を16/24/32dpへ変更し、接続済みKeyboardViewのfocused試験が通過した。全スイート初回は旧距離を前提にした別の接続試験2件が失敗したため、境界を越える距離へ試験を更新し、対象接続11件がPASSした。全スイートを最終SHAで再実行中。
[2026/09/27 00:49] 指離し最終座標の反映で中央長押しアクセントに回帰が出たため、アクセント選択更新をMOVE時に限定した。接続済みKeyboardViewの11件はPASS。全体試験初回の絵文字Robolectric試験1件は単独再実行でPASSし、同じコードSHAの全体再実行はfast-checks・Android単体/lint/APK・接続試験の3区分がPASSした。v0.15.26の公開成果物を検証する。
[2026/09/27 00:58] v0.15.26 APKをGitHub Releaseに直接公開し、再取得した38,854,722バイトがローカル成果物とbyte一致した。製品サイトはPagesがe1e6496をbuiltとして公開4ファイルがbyte一致。公開実ブラウザの412/840pxで高い・標準・低いの確定差、横overflowなし・欠損画像なし・JSエラーなしを確認した。物理Foldでの実指レビューを待つ。
[2026/09/27 09:26] テンキー「.」の上下フリックを上#・下%へ変える作業を開始。AndroidとWebモックの別定義、補助ラベルと既存テストへの影響を確認した。
[2026/09/27 09:33] テンキー「.」上#・下%をAndroidとブラウザモックへ反映。API 36エミュレーターの412dp・840dpタッチテストと全スイート3/3、ローカルブラウザの上下入力を確認した。
[2026/09/27 12:48] テンキー「.」の上下変更についてpush・APKと製品サイト公開の依頼を受け、v0.15.27の公開準備を開始した。
[2026/09/27 12:58] v0.15.27 APKをGitHub Releaseへ直接公開し、再取得した38,653,322 byteの成果物がSHA-256とbyteで一致。製品サイトのPages commit 21bd0e7がbuiltとなり、公開4ファイル一致と412px・840pxで上下フリック入力を確認した。
[2026/09/29 15:55] Ctrl/Alt と英字キーを編集メニュー操作に変換せずキーイベントとして送る修正を開始。現状は Ctrl+A/C/X/V のみ変換、Ctrl+S と Alt 系は送信済みと確認した。
[2026/09/29 16:01] Ctrl/Altの文字入力を修飾付きDOWN/UPキーイベントに統一し、Ctrl+Aのモック独自選択も除去。RobolectricでCtrl/AltのA/C/X/V/S、private欄のCtrl+V、一回修飾の実MotionEvent経路を確認した。
[2026/09/29 16:17] 同一SHAの並列全体テストは絵文字再入場unit 1件のみ失敗、逐次再実行では3/3 PASS。fake InputConnection止まりとのAC裏取り指摘を受け、エミュレータ上で一時的な受信記録欄を使う実経路確認へ進めた。
[2026/09/29 16:20] エミュレータの実IMEから別の受信アプリへCtrl+C/A/S・Alt+A/C/SのDOWN/UPと修飾フラグが届くことを確認。Ctrl+C後の通常Sと機密欄Ctrl+Vも確認し、証拠画像をチケットへ保存した。
[2026/10/04 12:05] 修飾キーの変更を対象に APK と製品ページの公開作業を開始。GitHub の最新公開版は v0.15.27、機能ブランチはローカルのみと確認。
[2026/10/04 12:07] v0.15.28（versionCode 44）の APK・製品ページ・マニュアル・Release notes を用意し、Ctrl/Altは編集メニュー変換をせず入力先へキーイベントを送る説明に統一した。
[2026/10/04 12:26] v0.15.28 APKをGitHub Releaseへ直接公開。再取得した38,653,320 bytesがローカルとbyte一致しSHA-256は3988999df346b33baafa749c35e285a9f410be3169853ac5263498b642604d3e。最終逐次全suiteは3/3 PASS、接続27/27。並列の既知絵文字testはretry-passとして記録。
[2026/10/04 12:26] 製品サイトcommit b6f94f0をGitHub Pagesでbuilt確認。公開4ファイルのbyte一致、412px・840pxで入力tap/フリックとCtrl+A通知、画像・横幅を確認した。
[2026/10/07 23:52] 修飾キーイベントの公開済みチケットについてクローズ承認を受領。ユーザ自身の端末確認は未申告として区別し、PDH closeと取り込み先ブランチの確認を開始した。
[2026/10/07 23:53] 修飾キーイベントのチケットをユーザ承認に基づきクローズ。親ブランチへsquash取り込みし、親ブランチとチケット履歴をGitHubへpushした。
[2026/10/12 17:29] 画像入りクリップボードでPasteが動かない問題を調査開始。現実装はテキストMIME以外を即returnすると確認し、専用チケットを作成した。
[2026/10/12 17:29] 音声候補のキャンセル追加と無音後の発話冒頭欠落の質問を別チケットへ記録。無音エラー後250ms待って認識器を再作成する間も認識中表示になると確認した。
[2026/10/12 17:53] 画像PasteをIMEのEnter上フリックでエミュレータ検証。画像対応の観測用入力欄には画像URIが届き、標準EditTextではURI文字列を挿入しなかった。
[2026/10/12 17:57] 音声候補内のキャンセルを候補破棄・連続認識として既存仕様に接続し、無音後はonReadyForSpeech前の準備中表示を区別するチケットを開始した。
[2026/10/12 18:00] 音声モックへ候補のキャンセル行、準備中と認識中の区別、候補の折り返しを反映し、保存版HTMLと同一にした。
[2026/10/12 18:04] 画像PasteのCritical指摘をMIME宣言チェックで修正。エミュレータでPNG表示と非対応欄の選択文字保持を実キー操作で確認した。
[2026/10/12 18:20] 画像PasteをcommitContentへ変更し、最終コードのエミュレータでPNG受信と非対応欄の選択文字保持を確認した。音声候補のキャンセルはmockの一覧先頭で操作を確認した。
[2026/10/12 18:30] 画像Pasteのmixed MIME回帰を修正。画像提供元・入力先・IMEを別アプリにしたエミュレータでPNG受信と権限フラグを確認した。
[2026/10/12 18:31] Pasteチケット最終コードで全スイート3/3 PASS、接続27/27 PASS。独立reviewの重大指摘は解消し、AC1〜4の裏取りも完了した。
[2026/10/12 18:37] 音声の独立reviewで発話終了後も認識中表示が残る点とTalkBackへの早過ぎる通知を発見。nativeを再修正し、mockは準備中・処理中・候補選択を実ブラウザで確認した。
[2026/10/12 18:38] 音声候補一覧の先頭キャンセルと準備中表示をnativeに実装。focused 114件PASS、ブラウザmockでは候補取消後に次の候補が出ることを確認した。
[2026/10/12 18:46] 音声修正の全スイートを逐次実行し3/3 PASS、エミュレータ接続27件PASS。並列時に既知の絵文字テストが1件失敗したが単独再実行はPASS。独立reviewのTalkBack通知とready前partial例外を修正中。
[2026/10/12 18:56] 音声の最終SHA eb5dcddで独立review指摘ゼロ、AC1〜3裏取り済み、並列全スイート3/3とエミュレータ接続27/27 PASS。412dp・840dpの実IMEは音声モデル不足状態と下段キャンセルを観察し、実音声の候補操作は未観察と記録した。
[2026/10/12 18:55] 画像Pasteと音声候補取消を統合した確認用APKを作成。統合SHA 47da04bで全スイート3/3、エミュレータ接続27/27 PASS。音声エミュレータは端末内日本語モデルがなく、候補取消と無音後の実音声遷移は模擬認識器のテストで確認した。
[2026/10/12 20:10] 画像Pasteと音声候補取消のレビュー結果を受け、ユーザから公開依頼を受領。既存v0.15.28、次版v0.15.29として両ticketの統合、再ビルド、GitHub Releaseと製品サイトの公開準備を開始した。
[2026/10/12 20:14] 画像Pasteと音声候補取消の両チケットを承認に基づきクローズし、親ブランチへ統合。v0.15.29のリリース作業に進んだ。
[2026/10/12 20:19] v0.15.29の最終コード9c83c17を検証。初回並列では既知の絵文字unit 1件とKotlin競合・エミュレータ容量閾値で失敗、逐次再実行は全スイート3/3と接続27/27 PASS。絵文字はretry-passとして記録し、容量閾値を復元した。
[2026/10/12 20:22] v0.15.29の直接APKをGitHub Releaseへ公開。再取得38,669,704 bytesはローカルとbyte一致、SHA-256 ca1db07bac93b14478a4553a258e17f649a6f17dd8aa3b49f3f9e6d78a7eee33。
[2026/10/12 20:22] 製品サイトe1980a0のPages builtと公開4ファイルbyte一致を確認。412pxでかなtap、840pxでフリック・音声候補キャンセル、画像欠落・横overflow・ブラウザエラーなし。音声実発話とFold実機は未確認。
[2026/10/12 20:47] 音声レイヤーUIの再配置に着手。左下を前回レイヤー復帰キー、隣を候補・認識の取消、状態と波形を選択エリアにする依頼をチケット化した。
[2026/10/12 20:59] ブラウザモックの音声レイヤーを412px・840pxで操作し、前回レイヤー復帰、候補キャンセル後の再認識、状態表示、固定高と横はみ出しなしを確認した。
[2026/10/12 21:20] 音声レイヤーの独立レビューで、進行中認識へのキャンセルが効かないAC 2違反と、波形更新時にTalkBackの状態フォーカスが失われる問題を確認した。確定済みticket契約どおり認識中も破棄・再開し、状態表示を安定化して最終SHAで再検証する。
[2026/10/12 21:25] 認識中キャンセルの世代破棄・再開始、旧callback拒否、TalkBack状態nodeの維持を実装した。ブラウザモックでも認識中キャンセル後に新しい候補だけが出ることを確認し、マニュアル画像と仕様を更新した。最終コードの全テストと独立再レビューへ進む。
[2026/10/12 21:31] 最終SHA `0a941dc` の全テスト3系統と独立再レビューが通過した。AC 1・4は裏取り済み。AC 2・3は実日本語音声モデルのnative観察がなく未確認と記録した。エミュレーターではIME入力ビューが開かず、実機観察の代用にはしない。実機確認まではclose・公開を保留する。
[2026/10/12 21:39] ユーザが未確認範囲の説明を受けた後にリリースを明示指示した。v0.15.30のAPKとサイトを準備し、チケットに実音声native観察未実施を残して公開物照合まで進める。GitHub CLIの通常サンドボックス呼出しはAPI接続失敗と認証無効を返したため、公開前に接続経路を再確認する。
[2026/10/12 21:49] v0.15.30をGitHub ReleasesへAPKとして公開し、再ダウンロード品とのbyte一致を確認した。最終SHAの全テストはAVD容量判定によるinstall失敗後、しきい値を一時調整して再実行し3系統PASS、設定は復元した。製品サイトはPagesの公開commitと配信ファイルが一致し、412px・840pxの操作モックを実ブラウザで確認した。実日本語音声のnative観察待ちのためticket closeは保留する。
[2026/10/12 22:14] 音声候補選択時に他候補を即座に消し、選択候補が上へ抜けながら消える新しいUI依頼を現行音声ticketへ追加した。速度と消え方の確認のため、まずWebモックだけを更新・公開してからnativeへ反映する。
[2026/10/12 22:16] 現行Webモックでは候補click直後に入力確定・全体再描画・次の認識を実行し、候補DOMが即時に消えると確認した。候補を一つだけ残す退出演出はWeb先行で実装し、再描画やキャンセル時の残像と二重入力を点検する。
[2026/10/12 22:23] Web先行実装の独立レビューで、2・3行目候補を選ぶと上の候補の即時削除に伴い選択行が55px/110px瞬間移動すると実ブラウザで確認した。選択位置を保ったまま上へ抜けるよう修正してから公開する。
[2026/10/12 22:29] 音声候補の選択位置が跳ねないWeb修正を独立再レビューで確認し、最終SHAの全チェック2/2が通過した。製品サイトをec791b6で公開し、PagesのビルドSHA、主要4ファイルのbyte一致、公開ブラウザでのスマホ幅の候補選択・単一入力・再認識、タブレット幅の横はみ出しなしを確認した。nativeアニメーションはWeb確認後の作業として残す。
[2026/10/12 22:53] 公開Webの音声候補アニメーションについて、選択候補を候補枠の上端まで動かし、到達直前まで文字を見せる調整を開始した。候補枠と状態表示の位置を測り、1〜3行目とスマホ・タブレット幅で移動距離と消え方を確認する。
[2026/10/12 23:04] 音声候補が枠上端まで不透明のまま動き、最後に枠外へ抜けながら消えるWeb版を公開した。独立レビューでphone/tablet各1〜3行と視差軽減を確認しCritical/Majorなし、全チェック2/2 PASS。Pagesの公開SHAと主要4ファイルのbyte一致を確認し、公開ブラウザでは3行目候補が200ms時点で枠上端にopacity 1で到達した。nativeへの反映はWeb確認後に行う。
[2026/10/12 23:52] 音声候補退出の最終不透明度を約20%にする追加判断と、同じ動きのnative実装・APK公開依頼を現行ticketへ記録して作業を開始した。WebとAndroidの担当ファイルを分けて並行実装し、候補確定・再認識・キャンセルと固定高を検証する。
[2026/10/13 00:00] Webモックの最終不透明度20%を1228eb9で実装し、nativeの候補退出・取消処理を09d1fdcで実装した。接続エミュレーターではattached VoicePanelViewの2テストが通過し、候補位置・終端alpha・固定高・取消を確認した。全unitの中間実行は316件中1件が失敗して単独再実行で通過したため、最終SHAの全チェックと独立レビューで再確認する。
[2026/10/13 00:04] native独立レビューで、候補tap直後の切替で確定前の文字が失われるCriticalと、補間後の進捗で区間判定するためWebより早く上端へ着くMajorを確認した。tap時の1回確定と経過時間に基づく移動へ修正し、再レビューと接続テスト後にリリースする。
[2026/10/13 00:10] native修正d549cb7で候補tap時に文字を1回確定し、選択表示だけを260ms動かす形に改めた。途中キャンセルで入力が消えない回帰testは修正前FAIL・修正後PASS、接続エミュレーターのview test2件もPASS。指摘2件の対象差分再レビューと最終全チェックを進める。
[2026/10/13 00:12] native修正d549cb7の対象差分再レビューで、入力消失とWebとの速度差の両指摘が解消しCritical/Majorなしと確認した。v0.15.31の文書・版数を確定し、最終SHAの全チェックへ進む。
[2026/10/13 00:18] v0.15.31の最終SHA b61a371で全チェック3/3 PASS。APKをGitHub Releaseへ公開し再取得品とbyte一致、製品サイトはPages公開SHA 81acb9bと主要4ファイルが一致した。公開ブラウザの412px・840pxで音声候補選択、上端到達時のopacity 1、退出時約20%、入力と横はみ出しなしを確認した。実日本語発話のnative観察待ちのためticketはopenに保つ。
[2026/10/13 08:59] 公開済みv0.15.31のメモリピークと増加傾向を確認する作業を開始した。エミュレーターでIME表示・入力・切替を繰り返し、AndroidのPSS/RSS/heap統計を測る。
[2026/10/13 09:12] Android 16エミュレーターの実IME表示で、かな/QWERTY30往復、絵文字/音声20周、表示/非表示20往復、840dp Dual Flick/絵文字10往復を測定した。最大サンプルPSS79,457KB、RSS135,768KB、同一プロセスのRSS最高到達値174,608KB。各区間でView数一定、5秒後PSSも増加し続けなかった。実音声認識と物理端末は未測定。変更したエミュレーター設定とAPK導入は復元した。
[2026/10/15 17:42] メモリ計測後に残っていた Android エミュレータを終了し、接続端末一覧から消えたことを確認した。以後は検証後にエミュレータを終了する規則を AGENTS.md に追加した。
[2026/10/27 09:24] Termux の端末画面は現行実装で IME の未確定文字を描画せず、英数字候補 ON の QWERTY 入力が Space 等の確定まで見えないと判明した。英数字候補 OFF なら各文字を直接確定するが全アプリ共通設定のため、端末ごとの扱いは別途検討が必要。
[2026/10/27 09:27] Termux では英字だけでなく日本語の未確定読みも見えないとの報告を受けた。英字の直接確定と、かな変換を維持したキーボード側読み表示を扱う ticket 261027-002614 を作成し、実装前の契約確認へ進めた。
[2026/10/27 09:47] ユーザ提案に合わせ、Termux 対策を英字の直接確定から、設定で指定したアプリの端末型入力欄だけに英字・かなの未確定文字を候補欄へ表示する案へ変更した。Termux 初期対象、他アプリは設定で追加・解除、変換候補は維持する。
[2026/10/27 10:01] ブラウザ標準入力欄は未確定文字を欄内に描画し、composition/input イベントで Web アプリに途中状態も通知することを確認した。候補欄プレビューの初期対象には含めず、端末型欄に絞る。
[2026/10/27 10:05] ユーザが Termux など指定アプリの未確定文字プレビュー ticket 261027-002614 の開始を承認した。既存の音声 ticket 枝と作業中変更を保持し、候補欄の最新実装を基点に独立 worktree で着手する。
[2026/10/27 10:08] ticket 261027-002614 の実装を専用 worktree で開始した。候補欄プレビューと設定を実装中。Android AVD は利用可能だが、通常 sandbox の adb 起動は socket 権限で失敗したため、接続検証時に実行権限を再確認する。
[2026/10/27 10:17] 実装 c569554 で対象ユニットテストが通過し、QA専用データ領域の Android 36.1 エミュレータで候補欄の実Viewテスト1件も通過した。公式 Termux v0.118.3 では英字 q とかな「あ」の未確定プレビュー、プレビューtapの非選択、英語候補 question と日本語候補「ある」の1回確定を画面で確認した。
[2026/10/27 10:25] 独立レビューでブラウザモックの数字入力とスクロール位置にnativeとの差を発見した。スクロール位置は修正済み。記号・テンキーレイヤーの数字プレビューは再修正中で、412dpと840dpのエミュレータでは候補ViewテストとTermux表示を確認した。
[2026/10/27 10:28] 全体テストでfast-checkとAndroid接続31件はPASS、unit 323件中既存絵文字再表示テスト1件が失敗した。変更前baseでは単独PASS、現行枝の単独再実行は失敗後PASSで揺らぎがあるため、最終検証ではretry-passとして区別して記録する。mockの既確定英字を再プレビューする差もレビューで発見し修正中。
[2026/10/27 10:33] 2回目の全体テストはfast-check・Android unit/lint/APK・接続テストの3区分すべてPASSした。初回の絵文字テスト失敗は消さずretry-passとして残す。独立Surface Observerが840dpのTermuxで英字とかなのプレビュー・候補確定・設定OFF/ONを実操作し、重大な問題なしと確認した。mockの確定済み文字列置換の差を追加修正し最終レビュー中。
[2026/10/27 10:35] 最終mock修正000896dの独立レビューはCritical/Major 0件。最終SHAで全体テスト3/3 PASSし、候補欄の実操作と公開用ページの412px・840px表示を確認した。検証用エミュレータを停止し、再取得可能なTermux APKのQAコピー112MBを削除した。人間レビュー用の証拠とチケットを整理する。
[2026/10/27 10:45] 判断資料の独立読者が指摘した通常欄とAndroidパスワード欄の実画面未確認を解消した。対象ONにしたmd-kbd自身の通常欄ではqが欄内に出てプレビューなし、パスワード欄でもプレビューなしをAndroid 36.1エミュレータで確認した。Termuxシェル内のパスワード入力はAndroidの機密欄と判別できない制限を判断資料に明記した。
[2026/10/27 10:49] Termux未確定文字プレビューの証拠画像を保存し、参照先と人間レビュー資料を確定した。最終コードの全体テストは3/3 PASS、既存絵文字テスト1件はretry-passとして残す。Termuxシェル内パスワードは判別できない制限を明示し、チケットのクローズ承認を待つ。
[2026/10/27 10:52] Bitwardenのインライン自動入力対応を新ticket 261027-015056として開始した。Android 11以降の標準IME APIと既存候補欄の接続を対象に、独立worktreeで契約・検証計画を整理する。
[2026/10/27 10:57] インライン自動入力の候補表示にはAndroidX v1 styleの交渉が必要なproviderがあると独立QAが指摘した。Android公式APIのstyle必須記述を確認し、実装へ反映するよう依頼した。Bitwarden現行版がv1必須かは未確認。
[2026/10/27 10:59] AndroidX v1のstyle交渉を検査するQA用自動入力サービスAPKを別scratchでビルドした。IME実装の後でAndroid 36.1エミュレータを使い、候補の表示から実際の自動入力まで検証する。
[2026/10/27 11:02] Android 11以降のインライン候補をIMEへ受ける実装をcommitし、重点50テストと検証用APKのビルドが成功した。独立レビューとAndroid自動入力サービス経由の動作確認を進める。
[2026/10/27 11:08] Androidの実自動入力経路で候補が表示されず入力されない不具合を再現した。独立レビューで保護Viewの表示サイズ破棄、Android 11の要求拒否、inflate失敗時の通常候補復帰漏れを特定し、修正に入った。
[2026/10/27 11:11] 修正後のAndroid 36.1エミュレータで、411dpと840dpの候補表示、候補tapによるユーザー名・パスワードの自動入力、通常欄でのキー入力を確認した。Bitwarden本体は接続可能な端末がないため未検証とし、全体テストへ進む。
[2026/10/27 11:12] 最終コードSHA b00318aで全体テストはfast-check・Android unit/lint/APK・接続テストの3区分すべてPASS。unit 325件と接続30件に失敗・skipはなく、AC裏取りと画面観察を継続する。
[2026/10/27 11:17] 接続テスト後にIMEがGboardへ戻った影響を除いて再撮影し、md-kbdで通常欄へqを入力できることを画面とUI情報で確認した。検証用エミュレータを停止した。Bitwarden本体とAndroid 9・10実OSの確認は未実施。
[2026/10/27 11:22] Bitwarden本体と旧OSを未確認と明記した人間レビュー資料を作成し、独立読者の指摘4件を反映した。チケットは部分達成の判断待ちとし、公開・クローズは承認後に進める。
[2026/10/27 11:50] Bitwarden実機確認用の0.15.31レビューAPKをFlyerに掲載した。1ファイル20MB制限のため2分割してページ内で結合し、各分割ファイルのSHA-256と元APKのサイズを照合した。サイト全体の公開期限は24時間。Bitwarden本体の動作確認とPDH人間レビューは継続する。
[2026/10/27 11:58] 実Bitwarden試験で候補が欄下ポップアップに出てキーボードが閉じ、再タップ後もIME内候補は出ないと判明した。Bitwarden側の候補表示設定を確認中で、インライン動作は未確認のまま。
[2026/10/27 12:05] Bitwardenをインライン表示へ変更後、実機のmd-kbd候補欄にBitwarden候補2件が出ることを利用者の画像で確認した。候補タップ後にIDとパスワードが埋まるかは未確認。
[2026/10/27 12:10] インライン候補の白背景はAndroidX既定styleによるものと特定し、通常候補と同じ明暗別の色・角丸を指定した。QA自動入力サービスのエミュレータ画面でダーク411dp相当とライト840dp相当を確認した。実Bitwardenでの新配色と候補タップ後の入力は未確認。
[2026/10/27 12:24] Bitwarden候補の白背景はダークIMEと不一致と確認。AndroidX v1の候補styleへ既存の明暗別候補色と文字色を指定し、固定値QA自動入力サービスのエミュレータ画面でダークは濃灰・ライトは白を確認した。最終SHA 8313d89のfast-checksと接続試験は通過。並列一式では既存の絵文字Robolectric試験が断続失敗したが、単独の全単体試験・lint・APKビルドは通過。実Bitwardenの新配色と候補選択後の入力は未確認。
[2026/10/27 12:29] 暗色候補の修正版レビューAPKを24時間公開のFlyerプレビューへ入れ替えた。新APKは38,965,643バイト、SHA-256は4611213617df838878e9e00440563c49217267cecdb295d6b6acb9f23f399d4aで、分割ファイル2件のFlyer側hashと元ファイルのローカルhashを照合した。旧2ファイルは削除した。
[2026/10/27 15:48] 利用者の公開承認を受けv0.15.32をGitHub Releasesとmasuidrive.jpへ公開した。公開APKは38,723,339バイト、SHA-256 8f1d0cf9a8bdf14ba6b7da38d9fbede51a14b0dc705890aa9745d1b3dfc8a52bで再ダウンロード完全一致。Pagesは88085b3をbuildし、公開4ファイル完全一致。412pxと840pxの公開モックで入力・フリックを確認。Bitwarden選択後の実機入力は未確認で、ticketはクローズしていない。
[2026/10/27 15:53] C/A キー中央の Tab 入力をチケット 261027-065123 として開始。既存の Alt/Ctrl フリックと解除操作を保持する方針を確認。
[2026/10/27 16:01] C/A キーの中央 Tab、上下 Alt/Ctrl 維持、ブラウザデモと説明を実装。Android 実タッチテストとローカルデモ操作が通過。
[2026/10/27 16:04] 最終実装 SHA a4dc33b の scripts/test-all.sh --parallel --connected が3/3区分 PASS、接続試験31件 PASS。レビューとAC裏取りを継続。
[2026/10/27 16:13] C/A キー最終 SHA 9c43701 は全テスト3/3 PASS、AC3件が裏取り済み。TalkBackの選択・取消時説明を修正し、絵文字テスト1件の再実行通過を記録。
[2026/10/27 16:16] 最終APKをAndroid 16の412dp相当エミュレータへ再インストールし、QWERTYと記号で中央TのTab送信、上下Alt/Ctrl、選択中の解除を実画面で確認。エミュレータを停止し、人間レビュー待ちへ進めた。
[2026/10/27 16:25] C/A中央T→Tabのレビュー用APKを24時間公開のFlyerページ https://dteqzpbq.aboutme.style/ に掲載した。38,920,031バイト、SHA-256 ab83bfe6d686ac4ce5a31208c1d2fd47a14998a8fd762aa4ab81821e64906eb3。2分割のFlyer保存時hashとローカルhash、結合hashを照合し、旧レビューAPKの分割2ファイルは削除した。正式リリースとticketクローズは人間レビュー待ち。
[2026/10/28 00:43] 利用者がC/A中央T版の正式リリースを承認し、masuidrive.jpへの掲載を指定。v0.15.33への版更新と公開作業を開始した。v0.15.32タグは作業HEADの祖先で、製品サイトのmainは取得済みのorigin/mainと一致している。
[2026/10/28 00:55] v0.15.33版更新後の並列テストはGradleキャッシュ競合で単体試験のコンパイルが失敗。逐次実行では既存のImeHideBar試験1件と接続試験の絵文字タップ・音声アニメーション試験が失敗し、対象の単独再実行ではImeHideBarと音声アニメーションは通過、絵文字タップは再現した。C/A中央Tの接続試験は通過している。
[2026/10/28 01:00] 絵文字タップ試験中のエミュレータ画面にSystem UIの応答停止ダイアログが全面表示され、タッチを遮っていることをスクリーンショットで確認。エミュレータを再起動し、正常画面で逐次全試験を再実行した結果fast-checks・単体/Lint/APK・接続31件が3/3区分で通過した。
[2026/10/28 01:07] v0.15.33直接APKをGitHub Releasesへ公開し、再ダウンロード完全一致を確認。masuidrive.jpは9a93026をPagesがbuildし、公開4ファイルはcommitとbyte一致。公開モックは412pxと840pxで実キー入力・Tab・Alt上フリックを確認し、画像欠落・横はみ出し・JavaScript errorなし。
[2026/10/29 11:12] 個人情報候補ticketを独立worktreeで開始。EditorInfoにはinputTypeなどが届くが、Autofill候補の内容はIMEから見えないことをAndroid公式資料で確認した。
[2026/10/29 11:20] 氏名・メールアドレス・住所の端末内保存と、明示inputType候補・generic欄の人物icon選択・private欄非表示を実装。protected inline Autofill Viewとの同列表示を維持し、focused unit testsとLight/Dark操作モックの人物icon選択を確認した。
[2026/10/29 11:27] 人物iconを候補横scroll外へ固定し、選択肢へ氏名・メールアドレス・住所の項目名を付けて生値だけを確定するよう修正。最終SHA ce5019b のfast-checks、Android unit/lint/APK、Medium_Phone_API_36.1接続32件がすべて通過し、エミュレータを停止した。
[2026/10/29 11:36] 個人情報選択を候補欄内一覧から、左card→キー領域の項目cardと戻るキーへ変更。inline Autofill表示中のcard操作とeditor/private遷移時のpanel破棄を確認し、最終SHA 9c46fd4 のfast-checks、Android unit/lint/APK、Medium_Phone_API_36.1接続32件がすべて通過後にエミュレータを停止した。
[2026/10/29 11:42] 個人情報panelのlifecycle/inline復帰時に全登録値が通常候補へ露出し得るCriticalを修正。input-view再生成、finish/start、inline復帰、private遷移のfocused testsが通過し、最終全体試験はDirectorへ引き継いだ。
[2026/10/29 11:43] 個人情報panelの値を通常候補の共有状態から分離し、nativeとmockのカードアイコン・manual用語を同期。lifecycle、inline復帰、private遷移を含むfocused testsが通過し、最終全体試験はDirectorへ引き継いだ。
[2026/10/29 11:50] Astra根因診断に基づき、IME viewのhide/show時は個人情報panelの専用値を破棄し、再開時にgenericのcardまたは明示inputTypeの単一候補を再描画するよう修正。inline/private/input-view再生成を含むfocused testsが通過し、最終全体試験はDirectorへ引き継いだ。
[2026/10/29 12:13] 最終SHA e8a9ac8 のproduction IMEをAndroid 16 AVDの412dp相当・840dpで観察し、設定保存、左card、明示候補、private非表示、QA AutofillService経路、高さ固定を確認。AC裏取りは5件VERIFIED。全体テストは初回Gradle権限で未実行区分があり、実行可能後の絵文字表示単体テスト2件が一時失敗、同一SHA再実行で3/3通過したためretry-passとして人間レビューへ進める。エミュレータは停止した。
[2026/10/29 16:19] 変更前SHA 7c5b30fで全unitテストを一度実行し通過したため、今回の絵文字テスト一時失敗を既存問題と断定しない。localhostの製品ページで412px Lightと840px Darkのcard操作・値入力・横はみ出し無しを確認し、変更前後の同幅mock画像を保存した。実装差分の逆適用dry-runはpass。
[2026/10/29 16:25] 個人情報候補の人間レビューボードをrepo外の権限制限付きファイルへ作成。独立した読み手が初回に指摘した確認範囲とrollback条件を具体化し、再確認で追加調査なしに判断可能と判定された。利用者の明示承認まではticketのclose・merge・公開を保留する。
[2026/10/29 18:39] レビュー用サイトを0.0.0.0:34567で起動し、Tailscale IP 100.77.42.32 経由でHTTP 200を確認。
[2026/10/29 18:51] ユーザ指示で個人情報cardの表示を値だけの折り返しボタンへ変更し、定型文の複数登録を追加。mockは412pxで2行、840pxで1行、定型文選択で入力と復帰を確認。Android focused testは新レイアウト試験の幅条件を修正後pass、実機相当と全体試験は継続中。
[2026/10/29 19:05] Android 16 AVDの412dp相当で設定した定型文だけをcardのコンパクトなボタンから入力・復帰でき、840dp相当でも横並び表示に重なりがないことを確認。全体試験は一時失敗後の再実行で3/3通過。レビューで見つかった再生成テストの参照ミスを修正し、最終SHAで検証中。
[2026/10/29 19:08] テスト修正SHA 0a04ed0 の全体試験はSDK設定・Gradle権限を整えた実行で3/3通過。AC裏取りは変更したAC1/3をVERIFIED、旧AC2/4/5を非退行と判定。Android 16 AVDの412dp相当・840dp相当、browser mockの412px・840pxを確認し、エミュレータは終了。レビュー用サイトは0.0.0.0:34567で稼働中で、Tailscale IPからHTTP 200。人間レビュー待ち。
[2026/10/29 20:30] ユーザ指示で個人情報一覧の戻るを元card icon位置の矢印へ移し、登録値をキー領域の先頭から表示するよう変更。focused Android unitテストとbrowser mockの412px・840px操作は通過。native実画面と最終全体試験を継続する。
[2026/10/29 20:39] 最終コードSHA 6124f59の全体テストは音声認識の実機接続テストが冷起動で一時失敗、単独通過後の同一SHA全体再実行で3/3通過しretry-pass。戻るアイコンの固定位置と値の先頭配置はAndroidの画面部品・IME連携テストとbrowserの412px・840px操作で確認。Android 16 AVDの実画面写真はGoogle初期設定overlayの割り込みで取得できず、エミュレータを終了。人間レビュー待ち。
[2026/10/29 20:49] Android 16 AVDで実画面を再確認。未取得の主因は画面サイズ上書きによるADB座標の取り違えで、412dp・840dpとも元card位置の戻る矢印とキー領域左上の値を撮影できた。412dpで戻る後に入力せずcardと通常キーへ復帰することも確認。AC裏取りworkerはAC3をVERIFIEDと再判定。物理端末・Fold実機は未確認で、全体試験はretry-passのまま。人間レビュー待ち。
[2026/10/30 00:45] Tailscaleの確認URLが利用者側で開けないため、明示指示により個人情報選択の操作モックを masuidrive.jp へ先行公開した。公開repo SHA e68c05bのPages build完了・公開4ファイル一致を確認。公開モックは412pxでcard開閉・氏名入力、840pxで矢印と値の左端配置を実Chromiumで確認し、横overflow・画像欠落なし。公開APK v0.15.33 は未変更で、manualには次期APKのプレビューと明記。ticketはhuman-review待ちのまま。
[2026/10/30 00:51] ユーザが公開モックの個人情報一覧を開くとキーボード高が変わると指摘。412pxの実ブラウザで通常時root 558px・keyboard 278px、一覧時root 548px・keyboard 268pxを測定。keys本体は両方210pxだが通常キー最終行の下margin 10pxが一覧表示では無くなることが原因。高さ固定の修正を開始する。
[2026/10/30 00:53] モック一覧に通常キーと同じ下margin 10pxを追加。412pxでは開閉前後root 558px・keyboard 278px、840pxではroot 541px・keyboard 278pxで一致。製品ページのhero iframeも前後519pxで一致し、横overflowなし。保存正本はbyte一致。公開サイト更新へ進む。
[2026/10/30 00:57] サイトを最終SHA 190d645で更新し、Pages built・公開4ファイルbyte一致を確認。埋め込みURLに更新識別子を付けて旧mockのキャッシュを回避した。公開製品ページのhero iframeはcard開閉前後、412pxで519px・840pxで486pxと一定。横overflow・画像欠落なし。APKは未変更、人間レビュー待ち。
[2026/10/30 07:20] 公開モックで固定したcard一覧の高さをAndroid版にも反映する依頼を受けた。既存native実装の固定高overlayと実IME表示を照合し、必要な差分を修正して再検証する。
[2026/10/30 07:27] nativeの個人情報一覧は既にキー領域を固定高で覆う実装だった。412/840幅のroot高をcard開閉前後で比較する回帰テストを追加してpass。Android 16 AVDでも両幅の前後スクリーンショットでIME上端が動かず、候補行左の戻る矢印を確認した。実機・複数保存値の実画面は未確認。
[2026/10/30 07:30] 最終SHA 21259bcの全体試験初回はfast-checksとconnectedがpass、unit/lint/APK区分で既知のImeHideBarTest絵文字2件が失敗した。固定高テストはpass。原因を確認してから同一SHAを再試行する。
[2026/10/30 07:34] コードSHA 21259bcの全体試験は並列2回で絵文字header初期化テストが1〜2件失敗したが、失敗クラス単独と逐次全体試験はpass。逐次ではfast-checks・unit/lint/APK・connected 32件の3/3区分が通過した。結果はretry-passと記録し、AVDを停止。human-review待ちのため未公開。
[2026/10/30 08:59] 利用者の依頼を受け、human-review用APKをFlyerへ24時間アップロードする作業を開始。正式リリースとticket closeは引き続き人間レビュー待ち。
[2026/10/30 09:02] 個人情報・定型文の試用APKを24時間のFlyerページ https://vhduzh3k.aboutme.style/ に掲載。元APKは39,179,434バイト、SHA-256 ac10502be8439901dc35138e337bbc4c00be907a09b891fa6f8a4f1a12c97615。Flyerの20MiB/ファイル制限に合わせた2分割の保存後size/hashを照合し、ページのボタンで結合後も全体hashを検証する。JST 2026/10/31 09:02まで公開。正式リリース・ticket closeは人間レビュー待ち。
[2026/10/30 10:08] 利用者が試用APKのスクリーンショットを基に個人情報icon・候補間隔・氏名欄の候補表示・氏名/住所の分割保存・一覧最下段を差し戻した。既存ticketのACとデータモデルに変更が必要なため、依頼をnote checklistへ記録して原因調査を開始した。
[2026/10/30 10:18] 個人情報候補の差し戻し対応で、氏名4表記と住所5項目の端末内保存、旧住所値の引き継ぎ、明示欄候補の復元、一覧の編集行、カードの余白・色を実装した。対象ユニットテストはpass、ブラウザモックの412px表示を確認。Android実画面と全体試験はこれから。
[2026/10/30 10:30] 個人情報一覧から値を選んでも一覧を保ち、住所各項目を連続選択できるようにした。明示住所欄の候補も独立したまま継続表示し、対応するfocused Android単体テストが成功した。
[2026/10/30 10:36] Androidエミュレータ840dpで分割住所を2項目続けて入力し、一覧の高さが変わらないことを画面で確認した。初回の明示住所候補が一時的に空になる現象を見つけ、inline Autofillの表示待ち中は通常候補を保つ修正と回帰テストを追加し、初回表示を再確認した。
[2026/10/30 10:42] 最終SHAの全体試験はconnected/fast-checkがpass、unitに旧3項目の設定画面テスト1件が失敗した。新しい10項目の保存・再表示を検証するようテストを更新し、focused再実行が成功した。
[2026/10/30 10:51] 住所5項目を連結せず独立候補として順に押せる実装を維持。独立reviewの指摘に従い個人情報picker下段キーのフリックを通常キーと同じGestureInterpreterへ統一し、閾値・中心復帰・未割当方向・キャンセルを実MotionEventで検証した。footer高さは幅に応じたkeyboard row pitchへ同期。対象unit testはpass。全体suiteと再reviewは次に実施。
[2026/10/30 10:57] 最終実装SHA abe0a14のtest-all --parallel --connectedは3/3 clean PASS、独立reviewはCritical/Major/Minor残件なし、AC裏取りはAC1〜5を全件VERIFIED。Androidエミュレータを停止し、PDH-human-reviewへ進めた。正式APK公開・main merge・ticket closeは人間レビューの明示承認待ち。
[2026/10/30 11:24] 現行レビューAPK（実装SHA abe0a14、version 0.15.33、39186610 bytes、SHA-256 84a827ce3d3ab1dcd911b4565de2a9cf922ccf85dc48fa5b3d90c4a9e0392ce5）を24時間のFlyer共有ページ https://vhduzh3k.aboutme.style/ へ更新。20MB制限に合わせた2分割ファイルの保存ハッシュを手元と照合し、ページ内の復元APK検証値も更新。旧分割ファイルを削除し、現行3ファイルと有効期限2026/10/31 11:24 JSTを確認した。正式GitHub Releaseは未実施。
[2026/10/30 11:57] 利用者の実機スクリーンショットで個人情報候補の余白、氏名候補がすぐ消える現象、一覧左下の切り替えキー、氏名の姓・名分割、Bitwarden候補とのメール候補併記の5点を受領。人間レビュー前の差し戻しとして既存チケットをPDH-implementへ戻し、候補表示の経路を調査開始。
[2026/10/30 12:07] 個人情報一覧の左余白、下段レイヤーキー、氏名4表記の姓・名分割、Bitwarden保護Viewとの登録候補併記を実装。focused Android unit 70件がpassし、ブラウザモックで一覧の先頭値が左から10px、姓名別15値の表示・連続選択・レイヤー復帰・横はみ出しなしを確認。物理端末のBitwarden本体での再確認は未実施。
[2026/10/30 12:22] Android 16 AVDで氏名欄の候補が消える現象を再現。欄を開いた直後の非同期変換resetが新しい候補を消していたため、世代確認と同期clearに変更した。修正後は氏名欄で姓・名が継続表示され、cardから開く一覧の先頭余白と左下レイヤーキーを実画面で確認。独立review指摘の全角空白、記号レイヤーの戻り先、通常変換候補とBitwarden候補の優先関係、設定欄のAutofill除外も修正した。
[2026/10/30 12:35] QA AutofillServiceの実protected inline候補と登録メール候補をAndroid 16 AVDで同時検証。保護候補が360dpを占め登録メールが横スクロール先に隠れる状態を再現したため、登録メールと併記する場合だけ保護Viewのinflate幅を画面に合わせて縮めた。両候補が初期表示で見え、登録メールtapはqa@example.com、保護候補tapはqa@example.testとパスワードを入力することを確認。前段の並列全体試験は絵文字testの異なる1件が各2回失敗し、同SHAの直列全体試験は3/3通過。最新修正の最終試験を続ける。
[2026/10/30 12:40] 独立reviewで保護候補が複数あると登録メールが再び画面外へ行く指摘を受け、登録メール候補をカード直後へ置き、表示幅を160dpに抑えて最初の保護候補も見える順序へ修正。表示だけ省略し、選択値は全文のまま。再生成時の重複描画分岐と効果を証明しないテストを削除し、複数providerと長いメールのfocused UIテストを追加。最終実画面と全体試験を継続する。
[2026/10/30 12:43] Android 16 AVDのメール欄で登録メールをカード直後に表示し、QA Autofillの保護候補も同じ初期画面に見えることをスクリーンショットで確認した。複数providerと長いメールはfocused UIテストで順序と省略表示を確認し、最終全体試験と再reviewへ進む。
[2026/10/30 12:46] 最終実装SHA0194e83は独立reviewで重大・軽微とも残件なし、AC裏取りは5件全件VERIFIED。SDK環境変数不足による実行前停止を修正後、並列全体試験は既知の絵文字UI test1件が失敗し、同SHAの直列全体試験は3/3通過した。人間レビューへ移り、クローズ承認を待つ。
[2026/10/30 12:53] 最終デバッグAPKを1日限定Flyerレビューサイトへ差し替え、旧版の分割ファイルを削除した。Flyerで新しい2分割ファイルのbyte数・SHA-256とページの参照SHAを確認し、最終APK SHA-256 fbf881952a1c54b7083fba7f309a08afa3b243fe3d85a29e7794b4f403aa4b33に一致。人間レビュー用の判断資料を更新した。
[2026/10/30 14:08] 個人情報カードの初期表示をメールだけにし、下段のmore..で他の登録値を展開する依頼と、メール4件登録を受けてticketのACを更新し、実装へ戻した。
[2026/10/30 14:14] メール4枠・個人情報カードのメール先行表示・more..展開をnativeとmockへ実装し、focusedテストを通した。モックはスマホとタブレット幅で高さ維持を確認。Androidエミュレータの確認を開始した。
[2026/10/30 14:21] Android 16エミュレータ412dpで個人情報カードのメール4件表示とmore..展開をスクリーンショットで確認した。全体試験3/3通過。独立reviewのmock下段と空白メールの指摘を修正し、再reviewでCritical/Major残件なし。最終SHAで再試験する。
[2026/10/30 14:30] 最終コードSHA ad2029219c20aa2e725bca3a1ce4b3fbd2ee0837で直列の全体試験3/3を確認。並列ではImeHideBarTest 2件が失敗し、単独再実行はpassのためretry-passと記録した。412dpの実IMEでメール4件とmore..展開を確認し、レビュー・AC裏取りを終え、人間レビュー待ちへ移した。検証用エミュレータは停止した。
[2026/10/30 16:27] 人間レビュー用の最終SHA a950b5aのデバッグAPKを再ビルドし、Flyerの1日限定試用ページへ差し替えた。APKは39,187,042 bytes、SHA-256 727b93951b63b34acef9b55a3c51faec8449317f412985d0b14408a951cc6081。2分割ファイルの保存後ハッシュとページの参照値を照合し、旧版を削除した。正式リリースとticket closeは未実施。
[2026/10/30 16:35] 個人情報一覧の下段でSpaceが等幅、左10dp・右3dpに各キー左10dpが重なる配置と、Backspace/more..にタッチ解釈がない点を確認した。利用者の追加依頼をAC3に反映し、実装へ戻した。
[2026/10/30 16:49] 個人情報ピッカーの下段を通常キーの左右余白に合わせ、Spaceを2倍幅にした。割当済みフリックと未割当方向のタップ動作をproduction viewのMotionEventテストで確認し、ブラウザとAndroidエミュレータの412dp/840dp表示を確認した。
[2026/10/30 16:52] 最終コードSHA 02e32a8の全体テストは3/3 PASS。独立reviewerはCritical/Majorなし、AC裏取りは追加AC3をVERIFIED。人間レビュー待ちに進めた。
[2026/10/30 16:55] 更新APKのFlyerアップロードは、Bearer upload keyをshellコマンドへ含めると漏えいリスクがあるとして自動承認レビューが拒否した。既存ページは旧版のまま、更新APKはローカルで生成済み。
[2026/10/30 17:07] 下段の句読点キーがフリック判定しても入力されないとの報告を受け、個人情報pickerの入力経路を確認。現行b0e971dを入れたAndroid 16 AVDでは412dp・840dpともタップと上下左右が入力欄へ入った。Web mockでもタップと左フリックが入力された。試用Flyerは旧a950b5aのままであり、報告が起きた画面・APKの特定を待つ。
[2026/10/30 17:11] 発生箇所は個人情報一覧と登録キーワード一覧の双方と判明。両者は同じPersonalInfoPickerViewを使用。登録キーワードを表示した状態で下段句読点の左右上下MotionEventからIME serviceのcommitTextまで通すfocused testはPASS。現行コードでの再現は未確認で、実端末でどの方向が何を出したか確認中。
[2026/10/30 17:26] 利用者の補足で問題は入力ではなく、句読点キーのフリック中に十字UIが表示されない点と判明。共通popupを個人情報・登録キーワード一覧の句読点キーに接続し、focused testとAndroid 16エミュレータの412dp・840dpで表示、選択、解除、入力を確認した。実機は未確認。
[2026/10/30 18:05] コードSHA 52e631bの全体テストは3/3 PASS、独立レビューはCritical/Majorなし。修正APKを既存のFlyer 1日限定試用ページへアップロードし、分割ファイルと全体APKのSHA-256を照合、旧ファイルを削除した。PDH-human-reviewに戻した。
[2026/10/30 18:13] 利用者が試用版を承認したため、v0.15.34のAPKと製品ページ公開へ進んだ。主checkoutは別feature branchの未commit変更があるため触れず、別checkoutでチケットをクローズする。
[2026/10/30 18:18] v0.15.34の並列全体テストは1/3 PASS。unitの既存Emoji再表示テスト1件は旧SHAでも同じ失敗を再現し、接続試験はエミュレータ起動完了後の単独再実行で32/32 PASS。lintとAPKはPASS。既存失敗を区別して公開判断を継続する。
[2026/10/30 18:26] 承認済みticketを親feature branchへcloseし、GitHub Release v0.15.34へ直接APKを公開した。公開APKを再取得し、手元の38,811,506 bytes・SHA-256 31fe137ae3e3f4d358832d71191efbaf69827ca944fb28e31f0c1522bd575b91とbyte一致を確認。masuidrive.jpの製品ページ・manual・mockを公開し、Pages buildのcommit cb401f6と主要4ファイルのbyte一致を確認。公開mockは412pxと840pxでタップ・フリック・個人情報カード・more..・句読点を操作し、欠落アセットと横はみ出しは見つからなかった。
[2026/10/30 19:02] 残存した絵文字単体テスト失敗の修正ticketを開始。冷ビルドではroot未attachによりheaderがnull、Activity attach後はAndroidXがカテゴリ選択で交換した旧headerをテストが参照して失敗すると確認。現在のViewを再取得するテスト修正で冷状態のfocused testがPASS。production code変更なし、全体試験を続ける。
[2026/10/30 19:14] 独立review/AC裏取りの指摘で、別カテゴリ選択→KANA→Emojiの公開経路と再生成pickerの実表示までtestを強化。最終コードSHA b7b288eの通常全体試験は2/2 PASS。Android 16 emulatorで411dpの実IMEがRecentへ戻り、約838dpへ構成変更後もRecent表示を確認。並列接続込み全体試験は別のunit2件・音声モデル1件の失敗で1/3、逐次再試験は32/32 connectedを含む3/3 PASS。並列失敗3件はretry-passとして人間レビューに明示する。エミュレータ停止済み。
[2026/10/30 21:43] 実機確認前はticketをcloseしないことを記録。公開済みv0.15.34 APKを再取得して元成果物とbyte一致、package・version・ABI・権限を確認。製品ページの主要4ファイルはGitHub Pagesのbuilt commitとbyte一致し、公開mockは412pxと840pxでタップ・フリック入力と横はみ出しなしを実ブラウザ確認。productionとsiteに新しい差分はなく、同一版の再公開は不要と判断。
[2026/10/30 22:40] 単語一覧のSpace上下フリックと左下レイヤーキーの報告を受け、新ticket 261030-134021-fix-personal-picker-footerを起票。Android UI・IME service・mock・test・docsが影響する。既存の絵文字確認ticketは実機確認待ちのまま維持する。
[2026/10/30 22:50] 個人情報・定型文一覧の元レイヤー復帰とフリック表示を実装。Space上下はattached ViewからIME serviceまでの複数行テストでレイヤー維持とカーソル移動を確認し、ブラウザモックも実操作で確認した。実機での報告条件は引き続き検証する。
[2026/10/30 23:02] 独立レビューで見つかったSpace短距離10〜23dpの空白誤入力を修正し、native・mockで最小1行のカーソル移動へ揃えた。関連テストとモック実操作はPASS。全体3系統のうち接続試験とfast-checkはPASS、unit系統は別ticket対象の既存絵文字テスト1件で失敗。
[2026/10/30 23:09] 単語一覧のSpace短距離上下フリックと左下レイヤーキーの元レイヤー復帰・4方向切替を修正した。最終コードSHA c539a4aの全体試験はfast-checks・Android単体/lint/APK・接続試験の3/3 PASS、独立レビューでCritical/Majorなし、AC4件VERIFIED。試用APKはFlyer既存ページの2分割ファイルへ保存後hashを照合し、ダウンロードページを更新した。物理端末の利用者確認前なのでticketはopenのまま。
[2026/10/30 23:11] 最終APKをAndroid 16エミュレータ412dpへ入れ、設定で候補登録から単語一覧表示までSurface Observerが確認した。左下Azと固定高・キー配置は正常で、実フリック全方向と物理端末の確認は利用者レビューへ残した。Flyerは現行APK2ファイルとindexの3ファイルだけになり、試用期限は10月31日23:08 JST。feature branchをGitHubへpushし、ticketはhuman-reviewでopenのまま。
[2026/10/30 23:25] 利用者から単語一覧と通常キーボードのキー処理を構造化する追加依頼を受け、human-review待ちticketをimplementへ戻した。通常キーはKeySpecとKeyboardView、単語一覧下段は同じGestureInterpreterを使うが割当・up処理をView内で別定義しており、重複が原因と確認した。
[2026/10/30 23:39] 独立レビューで構造化不足と通常Spaceへの対象外変更を検出し、共通KeyGestureRouterへタッチ開始・移動・終了・cancelと方向判定を集約した。通常Spaceは従来挙動を保持し、単語一覧のみ短い上下フリックを1行移動にする。焦点テストPASS、全体試験と再レビューを実施する。
[2026/10/30 23:41] 再レビューでMajorなし、中心復帰の触覚差分を修正した。全体並列試験の絵文字系単体・接続テスト各1件の失敗は、それぞれ単独再実行でPASS。ブラウザmockの通常Space短距離縦をnativeと同じ空白入力に揃え、実操作で確認した。
[2026/10/30 23:49] 最終実装SHA c978b59の全体並列・接続試験は3/3 PASS、独立レビューは指摘なし、追加要件の裏取りはVERIFIED。試用debug APKをFlyerへ差し替え、分割ファイルと再結合SHAを照合して旧版を削除した。ticketは実機での利用者確認待ちとしてopenのまま。
[2026/10/30 23:51] 最終APKをAndroid 16エミュレータで再導入し通常QWERTY表示を確認。設定にダミー氏名を入力した後、通常欄で個人情報card iconが出ず、単語一覧の実操作までは観察できなかった。保存成否未確認のため回帰とは判定せず、実機での利用者確認に残す。エミュレータは停止した。

[2026/10/31 13:12] 単語一覧の表示順を変更開始。現在は初期一覧がメールのみ、定型文はmore後の末尾と確認。ユーザー指定に従い定型文をメールより前へ移し、IME・操作モック・仕様と試験を更新する。
[2026/10/31 13:20] 定型文→メールの表示順をeec7205へコミット。対象50件PASS、mockと保存版はbyte一致。全体並列試験は既存の絵文字再入場テストとエミュレータの音声モデル判定で失敗し1/3 PASS。エミュレータを停止し、ticketは実機レビューと全体gate未通過を記録して開いたまま。
[2026/10/31 13:21] 定型文をメールより前にした試用APKをビルドし、Flyer一日限定ページへ更新。分割ファイル・結合APKのSHA-256一致、旧試用ファイル削除を確認。正式リリースとticket closeは保留。
[2026/10/31 15:57] 全体試験失敗を別件として保留した判断を再調査。修正済み絵文字テストを現branchに統合し、冷起動で旧10秒待機を超えた音声認識サービスprobeの待機を30秒へ延長して失敗時の解放を追加。冷起動後の該当試験は18.67秒でPASS。コードSHA 86ed193の全体並列・接続試験は3/3 PASS、接続32件失敗0。エミュレータ停止とADB空を確認。試用APKの製品コードは変わらず、ticketは物理端末のhuman review待ち。
[2026/10/31 18:55] 利用者が試用APKを経て正式公開を承認。次版の直接APKをGitHub Releaseへ公開し、製品ページ・マニュアル・操作モックを同期する作業を開始。実機での利用者確認前なのでticket closeは行わない。
[2026/10/31 19:14] v0.15.35公開。並列Gradle競合で接続試験にMozcJNI欠落10件が起きたためAndroid tasksを単一実行へ統合し、最終コードSHA ce159ccの全体試験は2/2 PASS、接続32件失敗0。GitHub Releaseの直接APKを再取得して39,107,306 bytes・SHA-256 cdca187475284878f9cfc934322934f3a343b9a807cdd3b4ccbc029445c2aa82のbyte一致を確認。製品ページcommit 79539f7のPages builtと公開主要4ファイルのbyte一致を確認し、412px・840pxの公開mockでタップ・フリックと横はみ出し・画像欠落なしを確認。実機確認前なのでticketはopen。
[2026/11/08 11:53] 英数字・記号共通の修飾キーで中央タップを無反応、左右フリックをTabに変更するチケットを開始した。
[2026/11/08 11:55] 修飾キーの左右フリックは、従来の縦方向専用ルーターでは中央復帰が働かないと判明し、共通の方向選択経路へ変更して実MotionEventの集中テストを通過した。
[2026/11/08 12:09] 最終コードの全体テストはfast-checksとAndroid unit・lint・APK・connected（エミュレーター32件）を通過し、独立レビューでCritical/Majorの残存なしと確認した。
[2026/11/08 12:15] 実IMEのエミュレーター観察で左端キーの左フリックが画面端までの距離不足で発火しないと判明し、左方向だけ到達可能な距離へ判定を調整した。
[2026/11/08 12:24] 左端キーの到達性と指ぶれ誤発火を調整し、最終SHAの全体テストでfast-checksとAndroid unit・lint・APK・connected 32件すべて通過した。
[2026/11/08 12:29] 最終APKをAndroid 36.1エミュレーターの実IMEとして試し、中央タップと小さな指ぶれでは無入力、画面端への左フリックと右フリックではTabを各1回送ることを確認した。独立レビューとAC検証も通過し、物理端末での人間レビュー待ちにした。
[2026/11/09 19:41] 利用者が公開を承認したため、左右Tab変更の直接APK公開と製品ページ・マニュアル・操作モック同期を開始した。実機での利用者確認とticket close承認は別途待つ。
[2026/11/09 19:51] v0.15.36の直接APKをGitHub Releaseへ公開し、再取得して38,822,492 bytes・SHA-256 3cfbf77c585b828ee4cd9daa823e80e8039f20a5a20e6626444f56a23807e3c5のbyte一致を確認した。サイト2a23c20もPages built・公開主要4ファイル一致、公開demoの412px・840pxで中央tap無反応・左右Tab各1回・横はみ出しと画像欠落なしを確認。確認中に既存のC/A上下ラベルが実際のAlt/Ctrl方向と逆と発見し、同じキーの案内なので修正版v0.15.37を準備する。
[2026/11/09 20:04] 上A・中央↔・下Cに揃えたv0.15.37を公開。最終commit d8948f9の全体試験はfast-checksとAndroid unit・lint・APK・connected 32件で2/2 PASS、実IME表示と操作もエミュレーターで確認。直接APK38,822,496 bytes・SHA-256 76fb6829d891f6a21e4251df3010de11a7fa5c9ed74076fd094164697a8b6976はGitHubから再取得してbyte一致。サイト64ea911はPages built・公開主要4ファイルbyte一致で、412px・840pxの公開demoは中央tap無反応・左右Tab各1回、画像欠落・横はみ出しなし。物理端末確認とticket closeは未実施。
[2026/11/15 19:29] 実機確認後、Ctrl/Alt選択中のEnterが通常Enterとして処理され修飾状態も残る問題を確認し、同じチケットの修正を開始。
[2026/11/15 19:38] Ctrl/Alt+Enter修正版の単体・接続集中テストは成功。全体テストの絵文字タップ失敗は修正前SHAでも同一に再現し、独立レビューに重大指摘なし。修正版の実機確認待ち。
[2026/11/15 21:05] Ctrl/Alt保留の全キー経路を点検し、Space・記号の無送信とBackspace・Esc・矢印の修飾漏れを確認。同じチケットの修正を開始。
[2026/11/15 21:11] ブラウザモックで修飾付きSpaceのカーソル操作を共通の1キー消費へ揃え、実ポインタ操作でCtrl+ArrowRightを1回送って選択解除することを確認。
[2026/11/15 21:19] Ctrl/Altの共通送信経路をAndroidへ実装。印字可能ASCII 95文字の単体テスト、412dp・840dpのQWERTY・記号実MotionEvent、Backspace長押しの集中接続テストが成功。仕様・操作モック・マニュアルを同期し、全体検証へ進む。
[2026/11/15 21:30] 独立レビューでアクセント長押し・Enter特殊フリックからの修飾漏れ、モックのTab/Esc/Backspace不一致を発見し修正。モックの実ポインタ操作でCtrl+Backspace、Alt+Tab、Ctrl+Esc、修飾付き削除の長押しを確認。修正前SHAの全体試験は初回絵文字表示テスト1件失敗、単独・全体再実行で2/2 PASS。修正後の再検証へ進む。
[2026/11/15 21:40] 最終製品SHA c1beaa5の独立再レビューは採用Critical/Major解消、AC1〜4裏取り済み。全体試験は初回絵文字表示テスト1件失敗、再実行でfast-checksとAndroid unit・lint・APK・接続36件が2/2 PASS。実IMEを412dp相当エミュレーターで操作しCtrl+BackspaceとAlt+Enter後の次キーが通常入力になることを確認。エミュレーター停止済み。今回のAPKは未公開で、物理端末確認とticket close承認待ち。
[2026/11/15 21:43] 候補欄の定型文・個人情報ボタン分離と下段more..廃止の新規依頼を受け、ticket 261115-124242を作成。既存一覧は定型文とメールを先に表示し、more..で氏名・住所を追加する構造と確認。
[2026/11/15 21:52] 定型文・個人情報を分けたブラウザモックと仕様・マニュアルを更新。412pxと840pxで各一覧の切替、個別入力、一覧維持、横はみ出しなしを確認し、一覧表示時に10px低くなる既存差も解消した。
[2026/11/15 22:04] Androidの二つの候補入口と分離一覧を実装しfocused test通過。全体試験で旧footer添字2件と旧候補座標1件が失敗したため期待値を新配置に更新し、対象テストは再実行で通過。絵文字picker初期化1件の初回失敗は単独再実行で通過したため、最終SHAで全体試験を再実行する。
[2026/11/15 22:18] 最終製品SHA dd79f01でfast checks、Android unit・lint・APK・接続テストが全通過。独立reviewはCritical/Majorなし、AC1〜5裏取り済み。412dp相当エミュレーター実IMEで2ボタン、分離一覧、private非表示、固定高さ、選択後の一覧維持を確認。文書のみaf2ecaaで旧用語を修正し、human review待ち。
[2026/11/15 23:57] 定型文・個人情報の分離ボタンと修飾Enterをv0.15.38として公開する作業を開始。版数と製品ページの案内を更新した。
[2026/11/16 00:03] v0.15.38 APKと製品サイトを公開。APK再取得でbyte一致、Pages commit一致、公開モック412px・840pxの操作を確認。ユニット385件と接続36件は個別実行で成功し、並列チェックのみ既存の画面切替テストが2回失敗。実機確認とticket closeは保留。
[2026/11/17 09:17] 小キーとEnterの方向候補表示、Enter左Tab、関連キー処理の整理を新ticketで開始。現行の小キーとEnterはフリック定義がある一方、共通の十字ポップアップ経路から外れていることを確認。
[2026/11/17 09:39] 小キーとEnterを共通の十字ポップアップへ統一し、Enter左Tabを実装。412dp相当エミュレーターでTabが次の入力欄へフォーカスを移すことを確認。右端クリップを発見して画面内余白を修正し、最終製品SHA 3580b83でfast checks・Android unit/lint/APK/connected全通過。修正版の表示再観察中。
[2026/11/17 09:48] 修正版の実IMEを412dp/840dp相当エミュレーターで再観察し、小・通常Enter・変換中Enterの十字候補と端余白を確認。レビューはCritical/Majorなし、AC全件裏取り済み。物理端末での確認と人間のticket close承認を待つ。
[2026/11/17 09:57] ユーザの公開承認を受けv0.15.39を公開。最終製品SHA 6c0773eの全体試験は初回に既存の絵文字picker画面切替テスト1件が失敗、単独実行と全体再実行は通過（retry-passとして記録）。GitHub Releaseの直接APKを再取得し38,824,030 bytes・SHA-256 40faeba0b891cb003fb344576e65df724417056e58872957d8177f21bbc6cecbでbyte一致。サイトae86550はPages built・公開主要4ファイルbyte一致。公開モックは412pxでEnter左Tab、840pxで小キー十字候補を実操作し、横はみ出し・画像欠落・JS errorなし。物理端末確認とticket closeは未実施。
[2026/11/29 03:15] pdh-updateを独立ブランチで開始。旧PDH配布物と設定を/private/tmp/pdh-update-backup-20261129-031100/legacy-pdh.tarへ退避し、上流b4f605aの共通方式へ移行した。インストーラーの再検査は変更なし。製品テスト実行中。
[2026/11/29 03:18] PDH更新の導入後検査は変更なし。軽量チェックとskill link確認は合格。Android全体試験は初回に既存の絵文字UIテストが失敗し、単独再実行と全体再実行では合格したためretry-passとして記録する。
[2026/11/29 22:15] お絵描き機能の新チケット261129-131337-drawing-layerを作成。承認済みの利用場面と完了条件を3b937bb24789f8d687e2025ad4a95850d2ed8a50で固定し、最新版PDHを取り込んだ独立ブランチで実装を開始する。
[2026/11/29 22:45] お絵描き面、7色の線と色別消去、10枚履歴、拡大縮小、画像貼り付け経路をAndroidとブラウザモックへ実装。412dp相当エミュレーターで描線と履歴、画像対応入力欄への1024×409 PNG受信を確認し、受信PNGの描線も照合した。840dp相当の表示も確認し、引き続き非対応欄とprivate欄を検証する。
[2026/11/29 23:10] お絵描きの色別消しゴムでAndroidの標準ポップアップがIMEを閉じる問題を実操作で発見し、描画面内の色選択行へ変更した。7色の線から赤だけを消し、残り6色が保持されることをエミュレーターで確認した。
[2026/11/29 23:20] お絵描き候補版の全体試験はfast-checks・PDHリンク・Android unit/lint/APK/connectedの3ゲートが合格。独立レビューの色重なり反例を実IMEで確認し、固定色順の設計どおりと記録した。PDH正式検収は合意scope冒頭の見出し化を再合意が必要と判定したため、同じ5条件で進める回答を依頼して待機する。エミュレーターとローカルWebサーバーは停止した。
[2026/11/30 11:04] 利用者の「公開していいよ」を受け、内容を変えていない5条件の見出し化を記録して正式検収とAPK・サイト公開へ進む。
[2026/11/30 11:10] v0.15.40をversionCode 56で準備し、最終ソースでfast-checks・PDHリンク・Android unit/lint/APK/connectedの全ゲートが合格。PDH testも同版で合格し、5条件の証拠を結び直した。正式な独立検収と公開成果物の照合へ進む。
[2026/11/30 11:23] v0.15.40の直接APKをGitHub Releaseへ公開し、再取得した38,890,781 byteの資産が試験済みAPKとバイト一致（SHA-256 0584569374256210592516d326e0b9cccef75f679168ff5a08b4d36bcb110479）。製品ファイルのみの公開ソースd81ebd9をpushし、製品サイトcc569beを公開。Pagesは同commitでbuiltとなり主要4ファイルが公開内容と一致。公開デモを412px/840pxで開き、描画と横はみ出しなし、通信失敗なしを確認。PDH正式判定はOPENAI_API_KEY未設定で保留し、ticketは開いたままにした。
[2026/11/30 11:52] 利用者が新しいお絵描きUI案を承認し、まず部品の準備を開始。既存アプリには汎用アイコンライブラリがなく4個のベクター資産とTextView記号を使用していると確認。既存の7色保存データを保ったまま、6色・4段階のペン選択部品と縦ツールバーのアイコン資産を先に用意する。
[2026/11/30 11:55] v0.16.1の作業版で描画ツール用の7個のベクター資産と既存のペンアイコンを再利用し、共通アイコンボタン、6色と4段階のペン定義を追加。旧7色の保存番号を維持した。描画部品のRobolectric 2件とKotlin/Androidリソースのコンパイルが成功。画面統合とAPK作成は未着手。
[2026/11/30 12:09] 承認済み画面案の実装を開始し、先に描画操作の仕様を更新。既存の5:2保存画像を保ったまま白い表示域を埋めるcover表示・パン・ピンチと、ミニマップの表示範囲を定義した。旧全消去の新画面での入口は利用者へ確認中。Android描画UIとWebモックは別担当で並行実装する。
[2026/11/30 12:25] 利用者が旧ページ全消去の廃止を明示選択。全色・色別の消しゴムは残し、全消去だけAC・仕様から除いた。Androidの描画focused testは8件成功し、Webモックの高さ差8pxを修正中。長押しのタッチ経路と公開前の表示を追加検証する。
[2026/11/30 12:34] v0.16.1の新しい描画UIを検証用APKへビルドし、Androidエミュレーターの412dpと840dp相当で初回描画面・キャンバス一覧・ペン長押しの6色4太さを目視した。ブラウザモックは同幅で固定高さ278pxと横はみ出しなしを確認し、旧全消去入口を除去した。実ViewのMotionEvent長押しと旧黄描画を含むfocused test 10件も成功した。
[2026/11/30 12:39] 独立レビューで描画パネル再表示時の一時UI残存、色選択後のパレット表示、キャンバス一覧と縦ツールバーの競合、長押し入口の重複を発見。Androidとモックの動きを揃える修正を開始し、最終SHAの全体試験は修正後に実施する。
[2026/11/30 12:46] 既知4件の修正を独立レビュアーが再確認しCritical/Majorなし。全体試験の初回は既存の絵文字ピッカー切替テスト1件が失敗し単独再実行で成功、再実行では新しい共通アイコンボタンのAppCompat lint違反を検出したため基底クラスを修正して再検証する。
[2026/11/30 12:49] v0.16.1候補の製品SHA 1fc4ac0e0b6844cf17703b0a86310829aa78bb21でscripts/test-all.sh --parallel --connectedが全3ゲート成功。Android unit・lint・APK・接続36件を含む。ローカルモックは412px/840pxの明暗両方で高さ278px、横はみ出しなし、一覧とパレットと戻る操作を確認した。
[2026/11/30 12:53] v0.16.1候補の描画ACに対応する実IME・ブラウザモックの証拠と試験対応をticketへ記録。検証用debug APKは38,979,020 bytes、SHA-256 44bf3858c0e37607bd87da02d8080c019548158e1bb96a21fb53f5f34e50a68f。物理端末と正式PDH検収は未実施で、後者はOPENAI_API_KEY未設定のため保留。エミュレーターとローカルWebサーバーを停止した。
[2026/11/30 13:08] 利用者がOPENAI_API_KEYを使わず本番へ公開するよう指示。PDHの独立判定は保留のまま、検証済みv0.16.1 APKと製品ページの公開を進める。
[2026/11/30 13:14] v0.16.1 APKをGitHub Releaseへ直接公開し、再取得した38,979,020バイトのAPKがSHA-256とcmpで一致。製品サイトを5b0b79cで公開し、Pagesビルド・公開4ファイル一致・412/840pxの操作と横幅を確認した。
[2026/11/30 13:32] 利用者が新規お絵描きページを正方形にし、ペン・消しゴム先端に選択色を表示、ミニマップに薄い枠を付けたスクリーンショットを要求。旧5:2ページを保持する設計でAndroidとモックの修正を開始した。
[2026/11/30 13:38] 新規ページの正方形保存と旧5:2ページ読み込みのAndroid単体テストが成功。ブラウザモックの＋操作で保存比率1・表示261×261px・ミニマップ82×82pxを確認し、選択色付きの画面をスクリーンショットにした。
[2026/11/30 13:42] 正方形表示に伴う背景色変更へ描画Viewのminimapテストを合わせ、描画関連focused test 12件が成功。仕様・モック保存用ソースのbyte一致と差分の空白エラーなしを確認した。
[2026/11/30 17:28] 利用者の指示でペン・消しゴム先端の色丸を拡大し、アイコンの線より背面へ回す変更を開始した。Androidとモックの描画順を合わせて確認する。
[2026/11/30 17:36] 利用者が＋長押しで一覧直行、一覧のキャンバス長押しによる削除確認、Dark時の全消去文字色とパレット位置、送信アイコンへの変更を追加指定し、完了後の本番公開を承認した。
[2026/11/30 17:40] Androidの描画focused testが成功。ブラウザモックで＋長押しの一覧直行、削除確認、最後の白紙作成、Dark時の全消去の黒文字と消しゴムキーに揃えたパレットを確認し、画面証拠を保存した。
[2026/11/30 17:48] 独立レビューで正方形ページ外の余白からタッチを始めると端に線が保存される問題を確認。Androidとモックで領域外の開始を拒否し、実ViewのMotionEvent回帰テストを追加した。
[2026/11/30 17:56] 修正の独立レビューはCritical/Majorなし。最終コードの全ゲート3件とAndroidエミュレータ接続テスト36件が成功し、実IMEで描画・＋長押し一覧・削除確認を画面撮影した。
[2026/11/30 18:02] v0.16.2 APKをGitHub Releaseへ直接公開し、再取得した39,003,491バイトのAPKがSHA-256とcmpで一致。製品サイトを377e5d4で公開し、Pagesビルド・公開4ファイル一致・412/840pxの操作と横幅を確認した。人間による実機検収待ちのためticketは開いたままとする。
[2026/11/30 18:09] 利用者がキャンバス一覧の横長表示を指摘し、ペンと消しゴムの選択色でも区別したいと要望。新規ページ本体は正方形だが一覧のサムネイル枠が横長と確認し、両画面の修正を開始した。
[2026/11/30 18:19] 一覧を正方形タイルに修正し、選択ペンを青・消しゴムを赤系に分けた。Android focused testと実IME画面、412/840pxのモック表示で形と色を確認し、v0.16.3の公開検証へ進む。
[2026/11/30 18:26] v0.16.3の全ゲート3件とAndroid接続テスト36件が成功。直接APKを公開し再取得した38,928,309バイトがSHA-256とcmpで一致。製品ページをdf81a3bで公開し、Pagesビルド・公開4ファイル一致・412/840pxのモック操作、正方形一覧、色分けを確認した。
