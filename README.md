# IntranetV3

### Ejecutar el proyecto
```
mvn clean
mvn package
java -jar intranet-back\target\spring-vue.war
```

# docker build -t intranet-v3 .

docker-compose --env-file ./dev/.env up -d

docker-compose --env-file .env up -d
