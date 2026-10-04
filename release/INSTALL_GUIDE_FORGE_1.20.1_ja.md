# EMI Highlights Plus — Forge 1.20.1 導入ガイド

## 対応環境

- Minecraft Java Edition 1.20.1
- Minecraft Forge 47.4.0（このリリースで検証）
- Java 17
- EMI 1.1.24（必須、クライアント側）
- Sophisticated Storage／Sophisticated Backpacks連携を使う場合：Sophisticated Coreと、利用する画面に対応したStorageまたはBackpacks Mod
- ファイル名：`emi_highlights_plus-forge-1.20.1-0.3.0.jar`

このリリースはMinecraftクライアント向けです。専用サーバーへの導入・動作はサポートしておらず、検証もしていません。Forge 47.4.0以外のLoader版や他のMod構成は、対応を確認したものとして扱わないでください。

## 導入

1. CurseForge等のランチャーでMinecraft 1.20.1／Forgeの利用profileを開きます。
2. EMIを同じクライアントprofileへ導入します。
3. Sophisticatedの収納画面で使う場合は、Sophisticated Coreと該当するSophisticated StorageまたはBackpacksも同じprofileへ導入します。これらは本Mod全体の必須依存ではありません。
4. リリースJARをそのprofileの`mods`フォルダーへ入れ、ゲームを起動します。別Loader版や同Modの重複JARを同時に入れないでください。

EMI Crafting Modeでレシピの必要素材を表示してから、対応するSophisticated StorageまたはBackpacksの画面を開きます。不足している必要素材が水色で強調されます。収納画面に表示されているアイテムを、プレイヤーの所持品として二重計上しない方式です。

## 設定

初回起動後、`config/emi_highlights_plus-client.toml`が生成されます。

- `[client] enabled = true`：本Modのハイライトを有効化（既定値）。`false`にすると対応画面の全スロットで本Modのハイライトを停止します。
- `sophisticatedStorageEnabled`：Sophisticated Storage画面の連携を切り替えます。
- `sophisticatedBackpacksEnabled`：Sophisticated Backpacks画面の連携を切り替えます。

## 対応範囲と注意

このForge 1.20.1版に含まれる画面連携はSophisticated Storage／Backpacksです。ProjectE（PE1.0.1）、Applied Energistics 2（15.4.9）、Refined Storage（1.12.4）の画面連携を含みます。Project Expansionは対象外です。専用サーバーには導入しないでください。未解決事項と制約は[Known Issues](KNOWN_ISSUES_FORGE_1.20.1_ja.md)を参照してください。

任意連携の固定版：ProjectE PE1.0.1、AE2 15.4.9、Refined Storage 1.12.4。`projectEEnabled`、`ae2Enabled`、`refinedStorageEnabled`で個別に切り替えます。Minecraftを終了してからJARの導入・更新・削除を行ってください。更新時は旧JARを取り除き、本ModのJARを1個だけ残します。削除してもワールドデータの移行は不要です。旧版へのダウングレードは未検証です。
