# bookapi
tools used: 
- Java JDK 21
- MySQL 8.0
- Git
- Docker Desktop (for HTTP Client CLI)

# repo clone
git clone https://github.com/zen1612/bookapi.git
cd bookapi

cd $HOME\Desktop\bookapi
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p

CREATE DATABASE IF NOT EXISTS bookdb;

CREATE USER IF NOT EXISTS 'bookapp'@'localhost' IDENTIFIED BY 'book1234';

GRANT ALL PRIVILEGES ON bookdb.* TO 'bookapp'@'localhost';
FLUSH PRIVILEGES;

USE bookdb;

SOURCE src/main/resources/reset.sql;
SOURCE src/main/resources/schema.sql;
SOURCE src/main/resources/data.sql;

SELECT id, title, total_copies FROM book;
SELECT id, username, role FROM app_user;
SELECT id, book_id, owner_id, returned FROM loan;

EXIT;


# run in mysql command line
CREATE DATABASE IF NOT EXISTS bookdb;

CREATE USER IF NOT EXISTS 'bookapp'@'localhost'
IDENTIFIED BY 'book1234';

GRANT ALL PRIVILEGES ON bookdb.* TO 'bookapp'@'localhost';

USE bookdb;

SOURCE src/main/resources/reset.sql;
SOURCE src/main/resources/schema.sql;
SOURCE src/main/resources/data.sql;

EXIT;



# Run test
$env:DB_PASSWORD="book1234"
$env:JWT_SECRET=[guid]::NewGuid().ToString("N") + [guid]::NewGuid().ToString("N")
.\gradlew.bat clean test

Start-Process .\build\reports\tests\test\index.html

# Start server 
.\gradlew.bat bootRun

jwebserver -p 5500

# With docker desktop

docker run --rm -v "${PWD}:/workdir" jetbrains/intellij-http-client -D --private-env-file http-client.private.env.json --env local api.http

# Use of AI
AI was used in this project to make api.html, fixing syntax errors, and fixing index.html issues.
