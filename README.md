### 飲食店リアルタイム空席確認アプリ API

Spring Boot + MyBatis + PostgreSQL で作る API です。

### 起動する

```
// docker のビルド
docker compose build

// バックグラウンドで起動
docker compose up -d
```

コンテナにはビルドしたときの `src` がコピーされています。
手元で `src` を変更したら、ビルドし直して起動します（`restart` だけでは反映されません）。

```
docker compose up -d --build
```

### Swagger UI で API を確認する

アプリ起動後、ブラウザーで以下を開きます。

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI 定義: http://localhost:8080/v3/api-docs

### データベース

- テーブル作成: `src/main/resources/db/init/01_schema.sql`
- 初期データ: `src/main/resources/db/init/02_data.sql`

この2つは、データベースを最初に作るときだけ自動で実行されます。
SQL を変更したときは、データを消してから起動し直します（今のデータはすべて消えます）。

```
docker compose down -v
docker compose up -d
```

SQL は `src/main/resources/mapper/` の XML に書きます。

### PostgreSQL に接続する

```
docker compose exec db psql -U app -d vacancy
```

dump する方法

```
docker compose exec db pg_dump -U app vacancy > dump.sql
```
