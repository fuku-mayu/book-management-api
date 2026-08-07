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