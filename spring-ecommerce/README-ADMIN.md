Admin setup & local troubleshooting

This file contains quick steps to get the application running with an external MySQL DB and how to resolve Maven dependency issues for the MySQL connector if Maven can't download it.

1) Create the MySQL database

   mysql -u root -p
   CREATE DATABASE spring_ecommerce CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

2) Configure connection in `src/main/resources/application.properties`

   spring.datasource.url=jdbc:mysql://localhost:3306/spring_ecommerce?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.username=your_user
   spring.datasource.password=your_password

3) If Maven fails to download `mysql-connector-j`, install the jar into your local Maven repo manually:

   # Download the connector jar from https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/
   # Then run (PowerShell example):
   mvn org.apache.maven.plugins:maven-install-plugin:3.1.0:install-file -Dfile=path\to\mysql-connector-j-8.0.33.jar -DgroupId=com.mysql -DartifactId=mysql-connector-j -Dversion=8.0.33 -Dpackaging=jar

   After that re-run:
   mvn -DskipTests package

4) Flyway migrations

   When the app starts, Flyway will run migrations from `classpath:db/migration` and create tables and an admin user. Ensure the configured MySQL user has permissions to create schemas/tables.

5) Admin login

   The project includes migrations to create an admin user. Check the migrations in `src/main/resources/db/migration` for the inserted admin username and password. Use the credentials from the migration (password is bcrypt-hashed; see migration comments for readable passwords used during development).

6) Troubleshooting

   - If you get permission issues, ensure your MySQL user has CREATE/ALTER privileges.
   - If Flyway doesn't run, check app logs for DB connection errors.
   - If Spring fails because of missing dependencies, ensure Maven central access or install required jars into the local repo as shown above.

If you want, I can also add a Gradle wrapper or vendor the connector into `lib/` and reference it directly, but the recommended pattern is to fix Maven access or install the jar locally.
