# EMI Highlights Plus 0.3.0 — Forge版リリースノート

- リリース種別：Stable
- 公開日：2026-10-04
- 前version：0.2.1（NeoForge 1.21.1向け。Loader別の成果物です）

## 概要

Minecraft 1.20.1／Forgeで、Sophisticated Storage／Backpacks、ProjectE Table／Tablet、AE2 Terminal／Wireless Terminal、Refined Storage Crafting Grid／Wireless Grid画面にEMI Recipe Tree／Crafting Modeの必要素材ハイライトを追加するForge版です。

## 主な変更

- 対応するSophisticated Storage／Backpacks、ProjectE Table／Tablet、AE2 Terminal／Wireless Terminal、Refined Storage Crafting Grid／Wireless Grid画面で必要素材を水色表示します。
- 収納画面に見えているアイテムを、プレイヤーの所持品として数えません。

## 対応環境

- Minecraft：1.20.1
- Loader：Forge 47.4.0（検証済み。metadataは47.4.0以降を受け付けます）
- Java：17
- Side：クライアント専用
- 検証済み環境：Minecraft 1.20.1、Forge 47.4.0、Java 17、EMI 1.1.24、Sophisticated Storage／Backpacks
- 追加連携の受入済み版：ProjectE PE1.0.1、AE2 15.4.9、Refined Storage 1.12.4。

## 依存関係

- Required：EMI 1.1.24以降（クライアント側）
- Optional：Sophisticated Core＋Storage／Backpacks、ProjectE PE1.0.1、AE2 15.4.9、Refined Storage 1.12.4。利用する連携だけを導入してください。後三者の連携は固定版限定です。

## 更新を推奨する対象

Minecraft 1.20.1／Forgeの利用者向けです。NeoForge 1.21.1版を使っている場合は、そのprofileでは既存のNeoForge版を継続してください。

## 導入・更新方法

1. Minecraft 1.20.1／Forgeのクライアントprofileに必須のEMIを導入します。
2. 利用する対応画面の任意Modだけを導入します。
3. `emi_highlights_plus-forge-1.20.1-0.3.0.jar`をprofileの`mods`フォルダーへ入れます。専用サーバーには導入しないでください。
4. EMI Crafting Modeでレシピを表示してから、対応画面を開きます。

## 破壊的変更と移行

Forge版としての初回リリースです。Sophisticated、ProjectE、AE2、Refined Storageごとの有効化設定を登録します。ワールドデータの移行は不要です。

## 既知の問題

- 検証中に一度Zetaイベント登録で起動失敗が発生しました。同一候補の再起動後は全画面を受け入れ済みですが、本Modとの関係は未確定です。詳細と対応はKnown Issuesを参照してください。

- ProjectE（PE1.0.1）、Applied Energistics 2（15.4.9）、Refined Storage（1.12.4）の画面連携を含みます。Project Expansionは対象外です。
- 専用サーバーへの導入・動作はサポート対象外かつ未検証です。
- 上記の検証済み環境以外は個別検証していません。詳細は[Known Issues](KNOWN_ISSUES_FORGE_1.20.1_ja.md)を参照してください。

## ダウンロードとサポート

- ダウンロード：https://github.com/CIRCLESTAR0523/emi-highlights-plus/releases/tag/v0.3.0
- Issue・サポート：https://github.com/CIRCLESTAR0523/emi-highlights-plus/issues
- 成果物：`emi_highlights_plus-forge-1.20.1-0.3.0.jar`
- サイズ：77,234 bytes
- SHA-256：`3FF33EBB11CA36C7C84A630302EC2B9ED7EFE88629DD5DD21D638C786F20AC02`

## 謝辞

EMI Highlights PlusはEMI非公式アドオンです。MojangまたはMicrosoftの承認・提携を受けていません。
