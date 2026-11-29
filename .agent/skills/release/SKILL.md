---
name: release
description: Ghost Mod プロジェクト（Mod / Server / FakeClient）のリリース準備（差分調査、バージョン確定、CHANGELOG・ドキュメント更新、フルビルド検証）および Git タグ付け・公開（Auto Release トリガー）を行うスキル。リリースの作成・準備・バージョン確定・タグ付けを依頼された際に使用する。
---

# リリース作成スキル

本プロジェクトにおける **Mod (`ghost-mod`)**・**Server (`ghost-server`)**・**FakeClient (`ghost-fake_client`)** のリリース準備から Git タグ付与・自動公開までの標準手順を定義します。

---

## 前提知識：リリースの仕組みと注意事項

### コンポーネントと Git タグの対応
各コンポーネントのバージョンは設定ファイルへのハードコードではなく、`buildSrc` の `VersionResolver` によって Git タグから自動解決されます。また、以下のタグが GitHub に push されると `.github/workflows/auto-release.yml` が起動し、自動でビルド・公開が行われます。

| コンポーネント | タグ形式 | GitHub Release 名 | 外部サイトへの自動公開 |
|---|---|---|---|
| **Mod** (`ghost-mod`) | `mod/v<version>` | `[Mod] v<version>` | **あり**（Modrinth / CurseForge へ全対応 MC バージョンを一括公開） |
| **Server** (`ghost-server`) | `server/v<version>` | `[Server] v<version>` | なし（GitHub Releases のみ） |
| **FakeClient** (`ghost-fake_client`) | `client/v<version>` | `[FakeClient] v<version>` | なし（GitHub Releases のみ） |

### プレリリース判定（`auto-release.yml` / `publishMods` 連動）
- `-alpha*` を含む場合: GitHub Pre-release = `true` / Modrinth・CurseForge = `ALPHA`
- `-beta*` または `-rc*` を含む場合: GitHub Pre-release = `true` / Modrinth・CurseForge = `BETA`
- サフィックスなし（`vX.Y.Z`）: GitHub Pre-release = `false` / Modrinth・CurseForge = `STABLE`

> [!CAUTION]
> **タグ付け順序に関する最重要注意**
> CI（`auto-release.yml`）は**タグが指すコミット時点のファイル**をチェックアウトしてビルド・公開します。
> 特に Mod リリース時は `ghost-mod/CHANGELOG.md` の全文がそのまま Modrinth / CurseForge の更新履歴として投稿されるため、**`CHANGELOG.md` や関連ドキュメントの更新は必ずタグ付与前（安定版の場合は `main` へのマージ前）にコミット・反映を完了させてください。**

---

## リリース手順

### フェーズ 1: 現状調査と変更差分の収集

1. **作業ツリーとブランチの確認**:
   - IDE の `git_status` を実行し、現在のブランチ（`dev` / `main` 等）および未コミット変更の有無を確認する。
2. **前回リリースタグと変更履歴の確認**:
   - 各コンポーネントの最新タグ（`mod/v*`, `server/v*`, `client/v*`）を確認する。
   - 前回タグから現在までのコミット履歴・マージ済み PR を対象ディレクトリ別に確認する:
     - **Mod 影響範囲**: `ghost-mod/`, `ghost-network/`, `ghost-api/`
     - **Server 影響範囲**: `ghost-server/`, `ghost-network/`, `ghost-api/`
     - **FakeClient 影響範囲**: `ghost-fake_client/`, `ghost-network/`, `ghost-api/`
   - `ghost-api` 内の `ProtoConverter.PROTOCOL_VERSION` や `.proto` 定義に前回リリースからの変更があるかを確認する。

---

### フェーズ 2: 対象コンポーネントとバージョンの確定

`.agent/rules/versioning-policy.md` に基づき、次期バージョンを算出して**ユーザーへ提示・確認**します。

1. **バージョン番号の判定基準**:
   - **メジャー (`X`)**: 抜本的な設計刷新など特別な節目のみ（自己判断で上げない）。
   - **マイナー (`Y`)**: **通信プロトコルに非互換な変更がある場合**（`ProtoConverter.PROTOCOL_VERSION` の更新を伴う変更など、Mod・Server の同時更新が必須となる場合）に `Y` をインクリメントし `Z` を `0` にする。原則として **Mod と Server（必要に応じて FakeClient）の `X.Y` を揃えた同時リリース**を提案する。
   - **パッチ (`Z`)**: **通信プロトコルの互換性を維持するすべての変更**で `Z` をインクリメントする（バグ修正・最適化のほか、新 Minecraft バージョン対応、`wss://` 対応、UI/UX 刷新、単体オプション追加などの機能追加もすべてパッチ更新）。変更のあったコンポーネント単体でリリース可能。
2. **ユーザーへの確認事項**:
   - リリース対象コンポーネント（Mod / Server / FakeClient のどれを出すか）
   - 確定するバージョン文字列（安定版 `vX.Y.Z` か、プレリリース `-alpha.1` / `-beta.1` / `-rc.1` 等か）

---

### フェーズ 3: CHANGELOG・ドキュメント・事前チェックの実施

対象コンポーネントに応じて、以下のファイル更新と点検を行います。

#### 1. `ghost-mod/CHANGELOG.md` の更新（Mod リリース時は必須）
- Modrinth / CurseForge 公開用のため、過去バージョンの履歴は残さず**今回リリース分の変更内容のみを英語で記載**する。
- ユーザー確認用に日本語版の更新履歴もチャット上で併記する。
- 記載フォーマット:
  ```markdown
  # Changelog
  ## vX.Y.Z (YYYY/MM/DD)
  ### feat
  - ... (#PR番号)

  ### fix
  - ...

  ### perf
  - ...

  ## ⚠️ IMPORTANT NOTICE

  * **Server Compatibility:** Requires **Ghost Mod Server `vX.Y.x`**. Mod and Server must share the same `X.Y` version (not compatible with `vX.(Y-1).x` or earlier).
  ```
  - ※マイナーバージョン（`X.Y`）を更新する破壊的変更リリースの場合は、`IMPORTANT NOTICE` を `Breaking Change` および `Action Required`（サーバー側の更新を促す警告）の文面にする。
  - ※不要な見出し（該当変更がない場合の `### perf` 等）は省略する。

#### 2. 関連ドキュメント・ライセンス・セキュリティの確認（その他必要なこと）
変更内容に該当するものがある場合、漏れなく確認・更新する:
- **マイナーバージョン (`X.Y`) 更新時**:
  - `README.md`、`README_en.md`、`MODRINTH_DESCRIPTION.md` 内のバージョン互換性アナウンス例（例: `v1.7.x` 表記）を新世代の `vX.Y.x` に更新する。
- **対応 Minecraft バージョン追加時**:
  - `README.md` / `README_en.md` の「対応バージョン」「動作環境（Java バージョン要件）」が最新か確認する。
  - 追加バージョンの `ghost-mod/versions/<mc_ver>/gradle.properties` の `mod.mc_targets`（Modrinth/CurseForge 公開対象バージョン）と `mod.mc_dep` が正しいか確認する。
- **使い方・起動引数・設定項目の変更時**:
  - `README.md` / `README_en.md`（および必要に応じて `MODRINTH_DESCRIPTION.md`）の手順説明と齟齬がないか確認する。
- **依存ライブラリ（`gradle/libs.versions.toml` 等）の追加・変更時**:
  - `THIRD_PARTY_LICENSES.txt` の更新が必要か確認する。
- **公開前セキュリティチェック**:
  - 追加・変更された Git 管理対象ファイルに、秘密鍵・証明書実体・API トークン・ローカル個人パス等の非公開情報が含まれていないか確認する。

---

### フェーズ 4: フルビルド検証とコミット

1. **フルビルド・テストの実行**:
   - `.agent/rules/build-command.md` に従い、IDE の実行構成 **`ghost-project [build]`**（`execute_run_configuration`）を実行する。
   - 全対応 Minecraft バージョンの Mod JAR、Server / FakeClient の ShadowJar、および全単体テストがエラーなく成功（`exitCode: 0`）することを確認する。
2. **リリース準備コミットの確認**:
   - `git_status` で未コミットの変更（更新した `CHANGELOG.md` やドキュメント等）を確認する。
   - 未コミット変更がある場合はコミットを作成（またはユーザーによるコミットを確認）し、リモートブランチへ反映する。

---

### フェーズ 5: ブランチ検証・ローカルタグ作成・Push 案内

> [!WARNING]
> リモートへのタグ push（`git push origin <tag_name>`）は GitHub Releases および Modrinth / CurseForge への**自動公開を即時発火**させます。
> 一連の作業では**ローカルでのタグ作成まで**を行い、**タグのリモート push はユーザーが手動で行うか、ユーザーから明示的に push を許可された場合にのみ実行してください。**

1. **タグ付与対象ブランチの検証**:
   - **安定版リリース（`vX.Y.Z`）の場合**:
     - タグは**必ず `main` ブランチ上**で付与する。
     - 現在 `dev` 等の作業ブランチにいる場合は、先に `dev` → `main` への PR 作成・マージをユーザーに案内し、ローカルで `main` ブランチをチェックアウト＆最新化（`git pull --ff-only origin main`）して、`CHANGELOG.md` 等の更新が含まれていることを確認してからタグ作成へ進む。
   - **プレリリース（`-alpha*` / `-beta*` / `-rc*`）の場合**:
     - `main` ブランチのほか、`dev` 等の作業ブランチ上でのタグ付与も許容する。
     - ただし、タグを付与するコミットに未コミット差分がないこと、および対象コミットがリモートブランチにも push されていることを確認する。
2. **ローカルでの注釈付きタグ作成（一連の作業内で実行）**:
   ブランチ条件とコミット同期を確認したら、対象コミットに対して注釈付きタグを作成する:
   ```powershell
   git tag -a <tag_name> -m "Release <tag_name>"
   ```
   - 複数コンポーネントを同時リリースする場合（例: `mod/v1.8.0` と `server/v1.8.0`）は、合意した各タグを作成する。
3. **完了報告とタグ Push の案内（または許可後の Push 実行）**:
   ローカルタグ作成完了後、以下の情報をユーザーに報告して待機する:
   - 作成済みのローカルタグ名（例: `mod/v1.7.1-beta1`）
   - タグが付与されたブランチ名と対象コミット（ハッシュ・コミットメッセージ）
   - 手動で公開する場合のコマンド（`git push origin <tag_name>`）および Push 時に起動する自動公開処理（GitHub Releases 作成、Mod の場合は Modrinth / CurseForge 公開）
   - ※ユーザーから「タグの push まで行ってよい」と明示的に許可された場合にのみ `git push origin <tag_name>` を実行し、GitHub Actions（**Auto Release**）の起動を案内する。

---

## リリースチェックリスト

- [ ] 前回タグ以降の変更差分と `ProtoConverter.PROTOCOL_VERSION` の変更有無を確認した
- [ ] `versioning-policy.md` に沿ってバージョン番号を決定し、ユーザーと合意した
- [ ] （Mod リリース時）`ghost-mod/CHANGELOG.md` を英語で更新し、互換性案内を記載した
- [ ] `README.md` / `README_en.md` / `MODRINTH_DESCRIPTION.md` / `THIRD_PARTY_LICENSES.txt` の更新要否を確認した
- [ ] 非公開情報（秘密鍵・トークン・個人パス等）が含まれていないことを確認した
- [ ] `ghost-project [build]` で全モジュール・全 MC バージョンのビルドとテストが成功した
- [ ] すべての更新がコミット＆リモートブランチへ push 済みであり、ブランチ条件（安定版は `main` のみ、プレリリースは作業ブランチ可）を満たしている
- [ ] ローカルで注釈付きタグ（`git tag -a`）を作成し、リモート push はユーザー手動または明示的な許可後のみとした
