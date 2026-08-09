### 手順

1. リポジトリをクローンします

```bash
   git clone https://github.com/fuku-mayu/book-management-api.git
   cd book-management-api
```

2. `.env.example` を `.env` にコピーします

```bash
   cp .env.example .env
```

3. PostgreSQLコンテナを起動します

```bash
   docker compose up -d
```

4. Flywayのマイグレーションを実行し、DBにテーブルを作成します

```bash
   ./gradlew flywayMigrate
```

5. jOOQのコードを生成します（DBにテーブルが作成された後に実行する必要があるため、この順序が必要です。以降のビルドでは `./gradlew build` 実行時に自動で行われます）

```bash
   ./gradlew jooqCodegen
```

6. アプリケーションを起動します

```bash
   ./gradlew bootRun
```

アプリケーションは `http://localhost:8080` で起動します

## API一覧

### 著者

| メソッド | パス | 説明 |
|---|---|---|
| POST | `/authors` | 著者を登録する |
| PUT | `/authors/{id}` | 著者を更新する |
| GET | `/authors/{id}/books` | 著者に紐づく書籍一覧を取得する |

### 書籍

| メソッド | パス | 説明 |
|---|---|---|
| POST | `/books` | 書籍を登録する（著者との紐付けを含む） |
| PUT | `/books/{id}` | 書籍を更新する |

## 動作確認（curlサンプル）

アプリ起動後、以下を順に実行することで一連の流れを試せます。

### 1. 著者を登録する

```bash
curl -X POST http://localhost:8080/authors \
  -H "Content-Type: application/json" \
  -d '{"name": "著者A", "birthDate": "1900-02-01"}'
```

レスポンス例:
```json
{"id":1,"name":"著者A","birthDate":"1900-02-01"}
```

### 2. 著者を更新する

```bash
curl -X PUT http://localhost:8080/authors/1 \
  -H "Content-Type: application/json" \
  -d '{"name": "著者B", "birthDate": "1900-02-01"}'
```

### 3. 書籍を登録する（著者IDを紐付ける）

```bash
curl -X POST http://localhost:8080/books \
  -H "Content-Type: application/json" \
  -d '{"title": "タイトルA", "price": 800, "authorIds": [1]}'
```

レスポンス例:
```json
{"id":1,"title":"タイトルA","price":800.00,"authors":[{"id":1,"name":"著者A","birthDate":"1900-02-01"}],"publicationStatus":"UNPUBLISHED"}
```

`publicationStatus` は省略可能です（省略時は `UNPUBLISHED`）。

### 4. 著者に紐づく書籍一覧を取得する

```bash
curl http://localhost:8080/authors/1/books
```

レスポンス例:
```json
[{"id":1,"title":"タイトルA","price":800.00,"publicationStatus":"UNPUBLISHED"}]
```

### 5. 書籍を更新する（出版済みにする）

```bash
curl -X PUT http://localhost:8080/books/1 \
  -H "Content-Type: application/json" \
  -d '{"title": "タイトルA", "price": 800, "authorIds": [1], "publicationStatus": "PUBLISHED"}'
```

### 6. 出版済みの書籍を未出版に戻そうとする（エラーになることを確認）

```bash
curl -X PUT http://localhost:8080/books/1 \
  -H "Content-Type: application/json" \
  -d '{"title": "タイトルA", "price": 800, "authorIds": [1], "publicationStatus": "UNPUBLISHED"}'
```

レスポンス例（409 Conflict）:
```json
{"status":409,"message":"出版済みの書籍を未出版に戻すことはできません","timestamp":"2026-08-07T14:39:52.972127"}
```

## 実装方針・工夫した点

要件を過不足なく満たすことを最優先し、過剰な抽象化や実務的な作り込みは意図的に避けています。判断の背景を以下にまとめます。

### アーキテクチャ

- Controller → Service → Repository のシンプルな3層構成にしています。UseCase層やFacade層などの追加レイヤーは導入していません
- RepositoryからDTO（Response）を直接生成しています。一般的にはRepositoryがEntityを返し、Service層でレスポンス形式に変換するのが責務分離の観点で望ましいですが、今回は著者・書籍という2つのシンプルな集約のみで、ドメインロジックもService層で完結する規模のため、Entity層は設けていません。要件が拡大しドメインロジックが複雑化する場合は、Entity層の導入を検討すべきタイミングだと考えています

### データモデル・DB設計

- 書籍と著者の多対多の関係は `book_authors` 中間テーブルで表現しています
- 書籍は必ず著者（最低1人）を持つという要件から、書籍登録時は既存の著者IDを指定して紐付ける設計にしています。著者が未登録の状態で書籍だけを先に登録することはできません（存在しない著者IDを指定した場合は404エラーを返します）
- 出版状況の不可逆ルール（出版済み→未出版への変更不可）は、DB制約だけでは表現できないため、Service層でDBの現在状態と更新後の値を比較するビジネスロジックとして実装しています

### テスト

- 単体テストはMockKを使い、Repository層をモック化してService層のロジック（存在確認、出版状況の遷移ルールなど）を検証しています
- Bean Validationによる入力チェック（価格0以上、著者最低1人、生年月日が現在日以前など）は、`@WebMvcTest` を使ったController層のテストで検証しています
