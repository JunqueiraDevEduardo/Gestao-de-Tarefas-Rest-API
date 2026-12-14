➜  ~ javac --version
javac 27.0.1.1
➜  ~ 
Já te pacotes Esse código compila porque usa a biblioteca servlet-api.jar fornecida pelo Tomcat (ou pelo seu IDE/gestor de projeto), e não pelo JDK 27.

https://dbdiagram.io/d/6b04bfe86514799802e5b05b
https://drive.google.com/file/d/1r79JVlt6nKnhzMiRoAQOSb67hfAkc3c7/view?usp=drive_link


mysql -h 127.0.0.1 -P 3306 -u gestao-tarefas-api -p'Tjx4qGIDad' -e "SELECT 'MYSQL_OK', DATABASE();" gestao_de_tarefas_base_dados

cd ~/Documents/GitHub/JavaFX/tarefas-api && ./mvnw spring-boot:run
