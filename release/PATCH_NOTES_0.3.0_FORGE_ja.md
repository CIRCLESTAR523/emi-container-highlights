# EMI Highlights Plus 0.3.0 Forge版 パッチノート

- リリース種別：Stable（公開候補・未公開）
- 公開日：未公開（公開時に確定）
- 前version：0.2.1（NeoForge 1.21.1向け。Forge版は初回）
- 対応Minecraft：1.20.1
- 対応Loader：Forge 47.4.0（検証済み）
- 対応Java：17

## 追加

- `ADD-001` Minecraft 1.20.1 Forgeクライアント版を追加し、Sophisticated Storage／Backpacks、ProjectE Table／Tablet、AE2 Terminal／Wireless Terminal、Refined Storage Crafting Grid／Wireless Grid画面でEMIの必要素材ハイライトを利用可能にしました。

- `ADD-002` ProjectEで必要素材を優先表示し、グループ内のEMC順を維持します。AE2・RSでも必要素材を優先表示します。

## 変更

- `CHG-001` Forge README、security対応範囲、CHANGELOG、CI buildをMinecraft 1.20.1／Forge／Java 17へ整合しました。
- `CHG-002` Forge metadataをMinecraft 1.20.1に限定し、採用した任意連携の設定を登録しました。
- `CHG-003` Forge JARへMITライセンス本文を追加しました。

- `CHG-004` 各任意連携の通常の実行時例外を連携単位で隔離します。JVMの致命的エラーや全Mod競合への耐性を保証するものではありません。

## 修正

- なし

## 削除

- なし。

## 互換性と依存関係

- `COMPAT-001` Minecraft 1.20.1、Forge 47.4.0以降、Java 17、クライアント側EMI 1.1.24以降が必要です。Sophisticated Core／Storage／Backpacksは各対応画面で使う場合だけの任意依存です。専用サーバーは非対応・未検証です。

## 設定とデータ

- `DATA-001` Forge版client configには全体有効化、Sophisticated Storage／Backpacks、ProjectE、AE2、RS連携、debug logの設定を登録します。ワールドデータは変更しません。

## 破壊的変更と移行

- なし。Forge版の初回リリースです。ワールドデータの移行は不要です。

## 既知の問題

- `KNOWN-001` Project Expansionは対象外です。固定版制限と本Modとの関係未確定の断続的Zeta起動障害はKnown Issuesを参照してください。
- `KNOWN-002` 専用サーバーへの導入・動作は非対応・未検証です。

## 成果物

- ファイル：`emi_highlights_plus-forge-1.20.1-0.3.0.jar`
- サイズ：77,234 bytes
- SHA-256：`3FF33EBB11CA36C7C84A630302EC2B9ED7EFE88629DD5DD21D638C786F20AC02`
