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
- それ以前: マージは「まだしない」、削除の形は未回答、だった。上の 12/15 の返事で更新。
- Webの日本語フォント同梱は「入れていい」。このリポジトリには `NotoSansJP.ttf` がすでに入っている（origin/main の 1417c51 から）。重ねて入れない。
- 作業は GitHub のリポジトリ構成に合わせる。

## 次の候補
- 削除：編集画面に削除ボタン＋確認ダイアログ（12/15に形が決まった。まだ未実装）
- 下書きがアプリ終了で消える問題の対策（保存の仕組みが要るので少し大きめ）
- 次回支払日の自動更新を画面につなぐ：:core の `nextPaymentOnOrAfter(today)` はできた（12-16）。「今日」の取り方（各プラットフォームの時計）と、一覧表示だけ進めるか保存値も更新するかが未定
- 一覧行の「月あたり」表示のUIテスト（Codexレビューの低優先指摘、未対応）
- 要確認：Web版のフォームで入力中にフォーカスが別の欄へ飛ぶことがあった（2026-12-15の表示確認時。自動操作のせいかもしれない）

## マージの状態
- `work/2026-12-14-github-base` と `work/2026-12-15-sort-by-next-payment`：code 側の main に入り、GitHub の main も 09f8c23。
- `work/2026-12-16-next-payment-advance`：まだ main に入れていない。TaiのOKまで入れない。

## Claude使用回数（週は月曜始まり、夜勤分）
- 2026-12-14〜12-20の週：0回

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
- 決めてほしいこと：次回支払日が過ぎたとき、一覧の表示だけ進める？それとも保存してある日付も書き換える？
