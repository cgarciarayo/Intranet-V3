#Levantar intranet con docker en local
###Construir la imagen
```
#En la carpeta raiz del proyecto:
docker build -t intranetv3-intranet .

#En la carpeta ./deploy
docker-compose -f docker-compose-local.yml --env-file ./local/.env up
```

###Es necesario tener creada una carpeta "Ofertas" en la siguiente ruta:
```
C:/Users/%USERNAME%/Ofertas
```