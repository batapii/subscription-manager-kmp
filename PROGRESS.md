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
- 下書きがアプリ終了で消える問題の対策
- 月末に日付がズレる問題の修正
- どちらも、このGitHub構成のコードを見てから小さい方を1つ

## マージ待ち
- このコピーの `work/2026-12-14-github-base` は起点の記録用。TaiのOKまで main に入れない。
