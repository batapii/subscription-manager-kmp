# 夜勤 PROGRESS（GitHub構成側）

作業場所: `/workspace/yakin/subscription-manager-kmp`
元: `/workspace/code/subscription-manager-kmp` のローカルclone（codeが昼に触る作業ツリーは編集しない）
構成: `com.taishi.subscriptionmanager`、モジュール `:core` / `:app:shared` / `:app:androidApp` / `:app:webApp` / `:server`
起点: `work/2026-12-13-add-edit-screen`（b3ca15c、一覧・追加・編集）。ここから `work/2026-12-14-github-base` を切った。

## 古いリポジトリ
`/workspace/yakin/subscription-app` は履歴も構成も別なので、これ以上機能を足さない。削除までの作業ブランチは残してある。main は 23fad31 のまま。

## 返事の記録（code bot経由。Tai本人の言葉としてはこのチャットでは未確認）
- 2026-12-15: 「マージしていい」。github-base → sort-by-next-payment の順。マージは code が /workspace/code/subscription-manager-kmp の main で行う、と伝わった。
- 2026-12-16 02:40 確認: GitHub の main は 09f8c23。github-base と sort-by-next-payment は入っている。夜勤のこのコピーでは main を作っていないし、マージもしていない。
- 2026-12-15: 削除機能は「編集画面に削除ボタン＋確認ダイアログ」。次に作ってよい。スワイプは入れない。
- 2026-12-16: 支払日が過ぎたときは「一覧の表示だけ進める」。保存してる日付は書き換えない。（code bot経由）
- 2026-12-17: 「マージしていい」。16 → 17 の順で code がマージし、GitHub の main は 8bf0e73。（code bot経由）
- 2026-12-18: 「マージしていい」。work/2026-12-18-list-display-next-payment を code がマージし、GitHub の main は abfb06e。（code bot経由）
- それ以前: マージは「まだしない」、削除の形は未回答、だった。上の 12/15 の返事で更新。
- Webの日本語フォント同梱は「入れていい」。このリポジトリには `NotoSansJP.ttf` がすでに入っている（origin/main の 1417c51 から）。重ねて入れない。
- 作業は GitHub のリポジトリ構成に合わせる。
- 2026-12-23: 「19〜23日の5本ともマージしていい」。code が 19→20→21→22→23 の順にマージして GitHub の main に push 済み（0ef9163）。main の中身は 23 の先頭 9273752 と同じ（2026-12-24 02:44 に差分なしを確認）。（code bot経由）
- 2026-12-23: 「印を出す」。一覧で日付を進めて表示してる行に小さな印を出す。返事待ちではなくなったので、次に作ってよい。（code bot経由）
- 2026-12-23: 「通貨に対応して、月額合計は通貨ごとに分けて表示していい」。対応する通貨の種類は Tai からまだ指定がない。code の仮の案は円・米ドル・ユーロの3つで、Tai の決定ではない。（code bot経由）
- 2026-12-24: 「マージしていい」。work/2026-12-24-search-cycle-filter を code が main にマージして GitHub に push 済み（5c0dbf2）。main の中身は 24 の先頭 6258c42 と同じ（2026-12-25 02:45 にツリー一致を確認）。（code bot経由）
- 2026-12-24: 通貨対応で使う通貨は「円・米ドル・ユーロでいい」。円・米ドル・ユーロは Tai の決定になった。月額合計を通貨ごとに分けて表示するのは 12/23 の決定どおり。次は通貨対応に進んでよい。（code bot経由）

## 次の候補
- （済 12-21）サブスク一覧のローカル保存（永続化：Android SharedPreferences / Web localStorage / iOS NSUserDefaults）
- （済 12-22）入力中フォームの下書き保存（新規追加フォームのローカル永続化）
- 通貨対応（12/24に通貨は「円・米ドル・ユーロでいい」。月額合計は通貨ごとに分けて表示。未実装）
- （済 12-18）次回支払日の自動更新を一覧の表示につなぐ
- （済 12-19）日付をまたいで画面を開きっぱなしのときの再計算（アプリ復帰時のフック）
- （済 12-25）一覧で「進めた表示」だと分かる小さな印を出す（繰越表示バッジ）
- 一覧行の「月あたり」表示のUIテスト（Codexレビューの低優先指摘、未対応）
- 要確認：Web版のフォームで入力中にフォーカスが別の欄へ飛ぶことがあった（2026-12-15の表示確認時。自動操作のせいかもしれない）

## マージの状態
- `work/2026-12-14-github-base` と `work/2026-12-15-sort-by-next-payment`：code 側の main に入り、GitHub の main も 09f8c23。
- `work/2026-12-16-next-payment-advance` と `work/2026-12-17-delete-button`：2026-12-17、code が main にマージして GitHub に push 済み（8bf0e73）。main の中身は 17 の先頭 3b87149 と同じ（2026-12-18 02:40 に差分なしを確認）。
- `work/2026-12-18-list-display-next-payment`：2026-12-18、code が main にマージして GitHub に push 済み（abfb06e）。main の中身は 18 の先頭 5a466ee と同じ（2026-12-19 02:49 に差分なしを確認）。
- `work/2026-12-19-resume-refresh-today` 〜 `work/2026-12-23-next-payment-date-picker`：2026-12-23、code が 19→23 の順で main にマージして GitHub に push 済み（0ef9163）。main の中身は 23 の先頭 9273752 と同じ（2026-12-24 02:44 に差分なしを確認）。
- `work/2026-12-24-search-cycle-filter`：2026-12-24、code が main にマージして GitHub に push 済み（5c0dbf2）。main の中身は 24 の先頭 6258c42 と同じ（2026-12-25 02:45 にツリー一致を確認）。
- `work/2026-12-25-advanced-date-badge`：24 の上に積んだ。まだ main に入れていない。TaiのOKまで入れない。

## Claude使用回数（週は月曜始まり、夜勤分）
- 2026-12-14〜12-20の週：0回（12-20も未使用）
- 2026-12-21〜12-27の週：0回（12-21〜12-25とも未使用）

## 作業ログ
### 2026-12-15（work/2026-12-15-sort-by-next-payment）使ったAI：Codex
- 一覧の並べ順（次回支払日→id）は既に入っていたので、:core に `sortedByNextPayment()` として抽出してテスト4本を追加。
- `Subscription.monthlyEquivalentYen()` を :core に追加（1件分を最後に1回だけ四捨五入）。一覧行で年額・週額のときだけ「月あたり 約◯円」を金額の下に小さく表示。月額には出さない。
- Codexレビュー：丸め境界テスト不足→追加（年額6円→1円、5円→0円）。UIテスト不足→未対応でTODOへ。
- 確認：:core allTests / :app:shared allTests・testAndroidHostTest / :app:androidApp:assembleDebug / :app:webApp:wasmJsBrowserDistribution すべて成功。Webをローカルで起動し、年額12,000円の行に「月あたり 約1,000円」、月額合計1,000円の表示を確認。

### 2026-12-16（work/2026-12-16-next-payment-advance）使ったAI：Codex
- :core の SimpleDate に plusDays / plusMonths / plusYears を追加（月・年は anchorDay 1〜31 で月末に丸める。1/31→2/28→3/31）。
- 新ファイル NextPayment.kt：`SimpleDate.plusCycles(cycle, count)`（基準日から直接計算するので月末アンカーがずれない）と `Subscription.nextPaymentOnOrAfter(today)`（過去の次回支払日を今日以降の最初の支払日へ進める）。UIにはまだつないでいない。
- テスト：NextPaymentTest 7本、SimpleDateTest に4本追加（うるう年、2/29年額→2/28、週額の月またぎ、数十年前から、9999年超の例外）。
- Codexレビュー：重大なし。中1・低3（例外条件のKDoc、月額で1回多く進める分岐のテスト、anchorDay範囲チェック、テスト名）→全部直した。
- 確認：:core allTests / :app:shared allTests・testAndroidHostTest / :app:androidApp:assembleDebug / :app:webApp:wasmJsBrowserDistribution すべて成功。UIは変えていないので、Webはビルド成果物をローカルで配信して index・wasm・js が200で返ることだけ確認（ブラウザでの見た目確認はしていない）。
- 決めてほしいこと（その後に回答済み）：次回支払日が過ぎたときの扱いは、12/16に「一覧の表示だけ進める。保存してる日付は書き換えない」と決まった。

### 2026-12-17（work/2026-12-17-delete-button）使ったAI：Codex
- 16 のブランチの上に切った。編集画面に「削除」ボタン（赤文字、保存・キャンセルの下に分けて配置）を追加。新規追加画面には出さない。スワイプ削除は入れていない。
- 押すと確認ダイアログ「サブスクを削除」：「「名前」を削除しますか？この操作は取り消せません。」。「削除」で削除して一覧へ戻る、「キャンセル」・ダイアログ外タップは何もしない（下書きもそのまま）。名前は編集開始時のもの。
- :core の SubscriptionRepository に `delete(id)` を追加（削除できたときだけ通知、無い id は false。削除した id は再利用しない）。
- ViewModel：`requestDelete` / `dismissDelete` / `confirmDelete` / `back`。ダイアログの表示状態は ViewModel に持たせたので画面回転でも残る。対象が既に無ければ「削除対象のサブスクが見つかりませんでした」。保存済みの次回支払日は書き換えていない。
- テスト：Repository 4本（削除後に消えて他は残る・順序維持、無い id、通知、id 再利用なし）、ViewModel 8本（削除→一覧から消えて他は残り合計も更新、キャンセル、新規では出ない、確認前は消えない、対象が無い、確認中の保存は無効、確認中の戻る、通常の戻る）。
- Codexレビュー：重大なし。中「確認中でも save() できる」→ガードとテストを追加。低「確認中の戻る操作」→`back()` を足して確認だけ閉じるようにし、テスト追加。
- 確認：:core allTests / :app:shared allTests・testAndroidHostTest / :app:androidApp:assembleDebug / :app:webApp:wasmJsBrowserDistribution すべて成功。Webは成果物をローカル配信して index.html・wasm 2つ・webApp.js が200で返ることを確認（ブラウザでの見た目・ダイアログ操作の確認はしていない）。
- 次回支払日が過ぎたときの扱い：12/16に「一覧の表示だけ進める。保存してる日付は書き換えない」と決まっている。聞き直さない。

### 2026-12-18（work/2026-12-18-list-display-next-payment）使ったAI：Codex
- 17 のブランチの上に切った。一覧の次回支払日を、:core の `nextPaymentOnOrAfter(today)` で今日以降に進めて表示。並び順も表示日→id。保存値・編集画面の初期値・月額合計は変えていない（12/16の決定どおり）。
- 「今日」は ViewModel に `todayProvider` で注入（テストで固定できる）。各プラットフォームの `currentLocalDate()` を expect/actual で追加（Android: java.time、Web(js/wasm): JS Date、iOS: NSCalendar。iOSはこのboxではビルドしていない）。依存追加なし。
- Codexレビュー：中「今日の取得がリポジトリ更新時だけで、日付をまたぐと古い表示のまま」→ `refreshToday()` を足し、保存・削除・キャンセル・戻るで一覧へ戻るときと一覧表示開始時に再計算。テスト追加。タイマーは入れていない。
- テスト：ViewModel に過去日が進む・未来日はそのまま・保存値不変・編集は保存値・並び順・refreshToday の各テストを追加。全243件成功（core＋androidHost）。
- 確認：:core allTests / :app:shared allTests・testAndroidHostTest / :app:androidApp:assembleDebug / :app:webApp:wasmJsBrowserDistribution すべて成功。Webをローカル配信してブラウザで確認：月額・次回支払日 2026-11-10 で追加→一覧は「2027-01-10」、編集画面は保存値「2026-11-10」。スクショ /workspace/yakin/screens/2026-12-18-list.png。
- 環境メモ：~/.android-env.sh の JAVA_HOME（/usr/lib/jvm/java-21-openjdk-amd64）が無くなっていた。Gradle が持っている Azul JDK 21（~/.gradle/jdks/azul_systems__inc_-21-amd64-linux.2）で代わりにビルドした。2026-12-18 02:40、~/.android-env.sh の JAVA_HOME を、動いている Azul JDK 21 に直した。元のファイルは /workspace/yakin/android-env.sh.before-jdk-fix。

### 2026-12-19（work/2026-12-19-resume-refresh-today）使ったAI：Codex
- 18 のブランチの上に切った。一覧画面を開きっぱなしで日付をまたいだときに、アプリ／タブ復帰で `viewModel.refreshToday()` が走って次回支払日を再計算するようにした。
- プラットフォーム別フック（`ListResume*.kt`）：Android・iOS は `LifecycleEventObserver` の `ON_RESUME`、Web（js/wasmJs）は `document.visibilitychange`（表示時）・`window.focus`・`window.pageshow`（BFCache 復帰の `persisted == true`）。一覧画面表示中だけ `DisposableEffect` で登録し、フォーム画面へ移ったら解除。依存追加なし。
- ViewModel に `lastRenderedDate` を持たせ、同日の復帰では再取得・再計算をスキップするようにした（追加・編集・削除の通知は常に反映）。保存値・編集初期値・月額合計は変えていない。
- Codexレビュー：高1（Web の `focus` 漏れ）、中4（`pageshow` 復帰、`EventListener` 型安全性、テスト拡充、同日重複再計算の抑制）、低2（`ListResume.kt` 分離、KDoc 調整）をすべて修正。低1（`:core` の `ListenerRegistration` 分離）はスコープ外で見送り。
- テスト：ViewModel（同日スキップ・複数日経過・日付巻き戻し等）、Android host test 2本（`STARTED→RESUMED`・再復帰・解除後非発火）、Web test 2本（JS/WasmJs 両実行で `visibilitychange`/`focus`/`pageshow`/解除後非発火）を追加・拡充。全240件成功（core 165＋shared 75）。
- 確認：`:core:allTests` / `:app:shared:allTests` / `:app:shared:testAndroidHostTest` / `:app:androidApp:assembleDebug` / `:app:webApp:wasmJsBrowserDistribution` すべて成功。Web をローカル配信してブラウザで確認：Netflix（月額 1,490円・次回支払日 2026-11-10）を追加→一覧は「2027-01-10」、月額合計 1,490円。別タブへ切り替えて戻っても崩れ・コンソールエラー 0 件。

### 2026-12-20（work/2026-12-20-payment-method）使ったAI：Codex
- 19 のブランチの上に切った。サブスクに「支払い方法（任意）」を登録・編集・一覧表示できるようにした。
- Mobbin参考：`connectors/user-mobbin` の `search_screens` を呼んだが、有料プラン必須エラー（`Mobbin MCP requires a paid plan.`）で使えなかったため、ルールどおり理由を記録してそのまま進めた。
- :core：`Subscription` / `SubscriptionInput` / `SubscriptionForm` / `SubscriptionFormErrors` に `paymentMethod: String = ""`（エラーは `String? = null`）を追加。`SubscriptionFormValidator` で前後空白を trim し、空・空白のみは `""` として有効、50文字超でエラー。
- :app:shared：`SubscriptionViewModel` に `onPaymentMethodChange` を追加。フォームの次回支払日の下に「支払い方法（任意）」欄（プレースホルダー「例: クレジットカード / 口座振替」、補助テキスト「未入力でも保存できます」）を追加。一覧行は入力があるときだけ2行目に「支払い方法: …」を表示（未入力は従来どおり1行）。返事待ちの「進めた表示の印」は入れていない。
- Codexレビュー：変更7ファイルを確認して指摘なし。
- テスト：:core に5本（バリデーション4＋Repository 1）、:app:shared に3本（ViewModel）を追加。:core allTests 各60件（jvm/js/wasmJs/Android host）、:app:shared allTests・testAndroidHostTest 各28件すべて成功。
- 確認：`:core:allTests` / `:app:shared:allTests` / `:app:shared:testAndroidHostTest` / `:app:androidApp:assembleDebug` / `:app:webApp:wasmJsBrowserDistribution` すべて成功。Web をローカル配信してブラウザで確認：Netflix（月額 1,490円・クレジットカード）は2行表示＆編集画面で復元、Spotify（月額 980円・未入力）は1行表示、月額合計 2,470円。文字化け・表示崩れなし（コンソールは favicon 404 のみ）。

### 2026-12-21（work/2026-12-21-local-persistence）
- 使用AI：Codex（実装・レビュー）
- Mobbin参考：UI変更なし（永続化ロジックとリポジトリ接続のみ）のため未使用。
- :core：`KeyValueStore` / `InMemoryKeyValueStore`、バージョン付き TSV 形式の `SubscriptionCodec`（`\` / `\t` / `\n` / `\r` / 制御文字エスケープ、破損・未知バージョン検出、`nextId` 保持）、`PersistentSubscriptionRepository` を追加。読み込み例外時は既存データの上書きを抑止し、破損・未知バージョン時は初回書き込み前に `$key.backup` へ退避する安全設計。
- :app:shared：`rememberSubscriptionRepository()`（expect/actual）を追加し、Android は `SharedPreferences`、Web は `window.localStorage`（`runCatching` 保護付き）、iOS は `NSUserDefaults` で `PersistentSubscriptionRepository` を生成して `SubscriptionApp` に接続。
- Codexレビュー：初回レビューで必須修正2件（読み込み失敗・破損時の上書き保護、`nextId` 上限付近のオーバーフロー対策）＋推奨対応（制御文字エスケープ、`KeyValueStore` インターフェース整合）を反映し、再レビューで問題なしを確認。
- テスト：:core に永続化・Codec テストを追加（各68件成功：jvm / Android host / js / wasmJs）。:app:shared に `PersistentSubscriptionRepository` 経由の再生成復元テストと `webTest` の `localStorage` テストを追加（js / wasmJs 各30件、Android host 29件すべて成功）。
- 確認：`:core:allTests` / `:app:shared:allTests` / `:app:shared:testAndroidHostTest` / `:app:androidApp:assembleDebug` / `:app:webApp:wasmJsBrowserDistribution` すべて成功。Web をローカル配信してブラウザで確認：Netflix（月額 1,490円・2026-12-25・クレジットカード）を登録後にページをリロードしても同じ一覧と月額合計 1,490円がそのまま復元されることを確認（文字化け・アプリエラーなし、コンソールは favicon 404 とドライバ由来の WebGL 警告のみ）。
### 2026-12-22（work/2026-12-22-form-draft-persistence）
- 使用AI：Codex（実装・レビュー）
- Mobbin参考：UI変更なし（フォーム下書き永続化のロジックとストア接続のみ）のため未使用。
- :core：`KeyValueStore` に `remove(key)` を追加し、`SubscriptionCodec` のエスケープ処理をパッケージ内共通化。新規追加フォーム下書き用の `SubscriptionDraftStore` / `InMemorySubscriptionDraftStore` / `SubscriptionDraftCodec`（v1 TSV 形式、破損・未知版・不正周期は null）/ `PersistentSubscriptionDraftStore`（キー `subscription_manager.add_draft`、`runCatching` 保護、空フォーム保存時はクリア、削除失敗時は `pendingClear` で古い下書き復活を防止）を追加。
- :app:shared：各プラットフォーム（Android SharedPreferences / Web localStorage / iOS NSUserDefaults）で `KeyValueStore` を共有して `PersistentSubscriptionDraftStore` を `SubscriptionViewModel` に接続。新規追加（`editingId == null`）の入力変更時に下書きを保存し、`startAdd()` で復元、保存成功・キャンセル時にクリア（編集画面の操作では新規下書きを上書き・削除しない）。
- Codexレビュー：指摘6件（高1・中3・低2）のうち妥当な4件（位置引数互換性、削除失敗後の復活防止 `pendingClear`、`runCatching` 戻り値警告の解消、障害・互換テスト追加）を修正。残り2件（本登録書き込み失敗時の下書き残存は既存 `PersistentSubscriptionRepository` のメモリ成功仕様と重複登録防止のため見送り、`KeyValueStore.remove` はリポジトリ内完結のため維持）を判断のうえ見送り。
- テスト：:core に `SubscriptionDraftStoreTest` を追加（jvm / Android host / js / wasmJs 各74件成功）、:app:shared に下書き復元・クリア・編集非干渉・位置引数互換・localStorage `remove` テストを追加（Android host 33件 / js 36件 / wasmJs 36件すべて成功、合計401件・失敗0・コンパイル警告0）。
- 確認：`:core:allTests` / `:app:shared:allTests` / `:app:shared:testAndroidHostTest` / `:app:androidApp:assembleDebug` / `:app:webApp:wasmJsBrowserDistribution` すべて成功。Web をローカル配信してブラウザで確認：新規追加フォームで「YouTube Premium / 1280 / 月額 / 2026-12-28 / クレジットカード」を入力して保存せずリロード→再度「＋」で入力内容がそのまま復元され、「キャンセル」後に再度「＋」を開くと空フォームに戻ることを確認（文字化け・表示崩れ・エラーなし）。

### 2026-12-23（work/2026-12-23-next-payment-date-picker）
- 使用AI：Codex（実装・レビュー・修正）
- Mobbin参考：`search_screens` を実行したが「Mobbin MCP requires a paid plan」で取得不可だったため未使用のまま進行。
- :core：`SimpleDate` に UTC 0時基準の `toEpochMillisUtc()` と `SimpleDate.fromEpochMillisUtc(epochMillis)` を追加（既存の日付インデックス計算を `fromDayIndex` として共通化、負のミリ秒は `floorDiv`、許容年 `1..9999` 外は `IllegalArgumentException`）。`SimpleDateTest` に正負・うるう年・時刻端数切り下げ・往復・範囲外例外のテストを追加。
- :app:shared：`SubscriptionFormScreen` の次回支払日欄（手入力 `yyyy-MM-dd` は維持）の `trailingIcon` に「選択」ボタン（`contentDescription` 付き）を追加し、タップで Material3 の `DatePickerDialog` + `DatePicker` を開けるようにした。開くたびに現在の入力値（前後空白 `trim()` 済み、未入力・不正時は今日）を初期選択し、「決定」で `yyyy-MM-dd` を反映、「キャンセル」で元の値を維持。`showDatePicker` は `rememberSaveable` で画面回転にも対応。
- Codexレビュー：高0・中2・低3の指摘のうち4点（`showDatePicker` の `rememberSaveable` 化、初期値パース時の `trim()` 統一、重複していた `parseOrNull` 削除、選択ボタンのアクセシビリティラベル追加）を修正し再ビルド・再テスト。残る低1（DatePicker の UI テスト）は未対応。
- テスト：:core 各77件成功（jvm / Android host / js / wasmJs）、:app:shared（Android host 33件 / js 36件 / wasmJs 36件）すべて成功（合計413件・失敗0）。
- 確認：`:core:allTests` / `:app:shared:allTests` / `:app:shared:testAndroidHostTest` / `:app:androidApp:assembleDebug` / `:app:webApp:wasmJsBrowserDistribution` すべて成功。Web をローカル配信してブラウザで確認：「＋」→次回支払日の「選択」→カレンダーで 12/25 を選び「決定」で `2026-12-25` が自動入力→再表示で 12/25 が選択された状態→別日を選んで「キャンセル」で `2026-12-25` 維持→Netflix 1,490円で保存し一覧に反映されることを確認（文字化け・レイアウト崩れなし。なおカレンダーの曜日・月見出しはブラウザロケール依存の標準表示）。

### 2026-12-24（work/2026-12-24-search-cycle-filter）
- 使用AI：Codex（実装・レビュー）
- Mobbin参考：Mobbin MCP が有料プラン要エラー（requires a paid plan）を返したため取得できず未使用。
- :core：`SubscriptionFilter.kt` に `List<Subscription>.filterSubscriptions(query, cycle)` を追加（`query.trim()` で名前・支払い方法の大小文字無視部分一致、`cycle` 指定時は周期一致）。`SubscriptionFilterTest` 8件を追加。
- :app:shared：`SubscriptionListState` に `totalCount` / `searchQuery` / `selectedCycle` / `isFiltered` を追加し、`SubscriptionViewModel` に `onSearchQueryChange` / `onCycleFilterChange` / `clearFilters` を実装（絞り込み条件は編集往復・`refreshToday()` 後も維持、`monthlyTotalYen` は表示中アイテムの合計）。`SubscriptionScreens.kt` に検索欄（「名前・支払い方法で検索」＋クリアボタン）、周期フィルタ（すべて／月額／年額／週額）、絞り込み中の月額合計見出し（「絞り込み月額合計（X / Y件）」）、一致なし時の空状態＋「絞り込みを解除」ボタンを追加。`SubscriptionViewModelTest` にテスト4件追加。
- Codexレビュー：中1件（合計カードと検索・フィルタ欄を固定 Column にしており横画面やキーボード表示時に結果へ届かなくなる懸念）→ 全体を1つの `LazyColumn` に統合して `imePadding()` と `CenterEmptyState` を導入。低1件（空白のみ検索語のViewModelテスト不足）→ テスト1件追加。
- 確認：`:core:allTests`（jvm/js/wasmJs/AndroidHost 各85件）/ `:app:shared:allTests`（js/wasmJs 各40件）/ `:app:shared:testAndroidHostTest`（37件）/ `:app:androidApp:assembleDebug` / `:app:webApp:wasmJsBrowserDistribution` すべて成功（テスト計457件）。Web をローカル配信してブラウザで確認：空状態中央表示→Netflix（月額 1,490円・クレジットカード）と Amazon Prime（年額 5,900円・PayPay）登録→「月額合計（2件）1,982円」→「年額」絞り込みで Amazon Prime のみ＆「絞り込み月額合計（1 / 2件）492円」→「PayPay」検索で Amazon Prime のみ→「zzz」検索で一致なし表示→「絞り込みを解除」で全件復帰まで確認（文字化け・レイアウト崩れなし）。

### 2026-12-25（work/2026-12-25-advanced-date-badge）
- 使用AI：Codex（実装・レビュー・修正）
- Mobbin参考：Mobbin MCP の `search_screens` を実行したが有料プラン要エラー（requires a paid plan）で取得不可だったため未使用のまま進行。
- :app:shared（ViewModel）：`SubscriptionListState` の末尾に `advancedPaymentDateIds: Set<Long> = emptySet()` と `isPaymentDateAdvanced(id)` を追加。`renderList` で絞り込み後の表示アイテムごとに `nextPaymentOnOrAfter(today)` が元の登録日と異なる ID だけを記録するようにした（保存済みの支払日は書き換えない）。
- :app:shared（UI）：`SubscriptionRow` に `isPaymentDateAdvanced` を渡し、繰越表示の行だけ `次回支払日: ...` の横に丸角ピルバッジ「繰越表示」（`FlowRow` で狭い幅の折り返し対応、`secondaryContainer` / `labelSmall`、`clearAndSetSemantics` で読み上げ説明を付与）を表示するようにした。
- Codexレビュー：高0・中1（`Surface` の `semantics` と子 `Text("繰越表示")` の二重読み上げ懸念）→ `clearAndSetSemantics` に変更して解消。テスト補足提案（削除後の ID 除去・`refreshToday()` で日付が戻った場合の解除）もあわせて追加し再ビルド・再テスト。
- テスト：`:core:allTests`（jvm / AndroidHost / js / wasmJs 各85件）、`:app:shared:allTests`（js / wasmJs 各42件）、`:app:shared:testAndroidHostTest`（39件）の計463件すべて成功（失敗0・エラー0）。
- 確認：`:app:androidApp:assembleDebug` / `:app:webApp:wasmJsBrowserDistribution` すべて成功。Web をローカル配信してブラウザで確認：過去日（2026-11-10）で登録した Netflix は `次回支払日: 2027-01-10`＋「繰越表示」バッジ表示、未来日（2026-12-28）の Spotify はバッジなし、Netflix の編集画面では元の `2026-11-10` が維持され、`2027-01-10` に保存すると一覧のバッジが消えることを確認（文字化け・レイアウト崩れ・アプリエラーなし）。
