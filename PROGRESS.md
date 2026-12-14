# 夜勤 PROGRESS（GitHub構成側）

作業場所: `/workspace/yakin/subscription-manager-kmp`
元: `/workspace/code/subscription-manager-kmp` のローカルclone（codeが昼に触る作業ツリーは編集しない）
構成: `com.taishi.subscriptionmanager`、モジュール `:core` / `:app:shared` / `:app:androidApp` / `:app:webApp` / `:server`
起点: `work/2026-12-13-add-edit-screen`（b3ca15c、一覧・追加・編集）。ここから `work/2026-12-14-github-base` を切った。

## 古いリポジトリ
`/workspace/yakin/subscription-app` は履歴も構成も別なので、これ以上機能を足さない。削除までの作業ブランチは残してある。main は 23fad31 のまま。

## 返事の記録（code bot経由。Tai本人の言葉としてはこのチャットでは未確認）
- マージは「まだしない」。main には入れない。
- 削除機能の形は未回答。削除は作り始めない。スワイプも入れない。
- Webの日本語フォント同梱は「入れていい」。このリポジトリには `NotoSansJP.ttf` がすでに入っている（origin/main の 1417c51 から）。重ねて入れない。
- 作業は GitHub のリポジトリ構成に合わせる。

## 次の候補（削除は返事待ちなのでやらない）
- 下書きがアプリ終了で消える問題の対策（保存の仕組みが要るので少し大きめ）
- 月末に日付がズレる問題：このGitHub構成には日付を進める処理がまだ無いので、今は対象なし。次回支払日を自動で進める機能を作るときに月末の丸めも入れる
- 一覧行の「月あたり」表示のUIテスト（Codexレビューの低優先指摘、未対応）
- 要確認：Web版のフォームで入力中にフォーカスが別の欄へ飛ぶことがあった（2026-12-15の表示確認時。自動操作のせいかもしれない）

## マージ待ち（TaiのOKまで main に入れない）
- `work/2026-12-14-github-base`：起点の記録用
- `work/2026-12-15-sort-by-next-payment`：14-github-base の上。一覧の並べ替え関数の抽出＋年額・週額の「月あたり 約◯円」表示

## Claude使用回数（週は月曜始まり、夜勤分）
- 2026-12-14〜12-20の週：0回

## 作業ログ
### 2026-12-15（work/2026-12-15-sort-by-next-payment）使ったAI：Codex
- 一覧の並べ順（次回支払日→id）は既に入っていたので、:core に `sortedByNextPayment()` として抽出してテスト4本を追加。
- `Subscription.monthlyEquivalentYen()` を :core に追加（1件分を最後に1回だけ四捨五入）。一覧行で年額・週額のときだけ「月あたり 約◯円」を金額の下に小さく表示。月額には出さない。
- Codexレビュー：丸め境界テスト不足→追加（年額6円→1円、5円→0円）。UIテスト不足→未対応でTODOへ。
- 確認：:core allTests / :app:shared allTests・testAndroidHostTest / :app:androidApp:assembleDebug / :app:webApp:wasmJsBrowserDistribution すべて成功。Webをローカルで起動し、年額12,000円の行に「月あたり 約1,000円」、月額合計1,000円の表示を確認。
