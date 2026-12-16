### Java 課題共通雛形リポジトリ

1. このリポジトリを研修用のフォルダにクローンする

```
git clone https://github.com/YuYoshida7211/java-basic.git
```

2. mvn のインストール
3. java のインストール
4. docker コンテナを立ち上げる

```
// dockerビルド
docker compose build

// dockerをバックグラウンドで起動
docker compose up -d

```

### Swagger UI で API を確認する

アプリ起動後、ブラウザーで以下を開きます。

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI 定義: http://localhost:8080/v3/api-docs

PostgreSQL は新しいデータベースとして起動します。既存の MySQL データは自動では移行されません。
アプリケーションのデータベースアクセスには MyBatis を使用し、SQL は Mapper インターフェースに記述します。

### PostgreSQL に接続する

```
docker exec -it postgres-container psql -U postgres -d demo
```

### コードの修正後以下コマンドでコンテナを立ち上げ直して、レスポンスを確認する

```

docker compose restart app

```

### テーブルを作成する

```
CREATE TABLE users(id int, name varchar(10));
```

データ挿入

```

INSERT INTO users VALUES (1, 'Yamada');

```

dump する方法

```

docker exec postgres-container pg_dump -U postgres demo > dump.sql

```
