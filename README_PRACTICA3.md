# Practica 3 - Guia paso a paso

Esta carpeta contiene la API REST de ingesta clinica, el Dockerfile y los manifiestos de Kubernetes de la practica.

## 1. Preparar Ubuntu

Ejecuta estos comandos dentro de tu maquina virtual Ubuntu:

```bash
sudo apt update && sudo apt upgrade -y
sudo apt install -y docker.io curl unzip git
sudo systemctl enable --now docker
sudo usermod -aG docker $USER
```

Cierra sesion y vuelve a entrar para que Docker funcione sin `sudo`.

Verifica:

```bash
docker --version
docker run hello-world
```

## 2. Instalar Java 17 y Maven

```bash
sudo apt install -y openjdk-17-jdk maven
java -version
mvn -version
```

## 3. Instalar kubectl y kind

```bash
curl -LO "https://dl.k8s.io/release/$(curl -L -s https://dl.k8s.io/release/stable.txt)/bin/linux/amd64/kubectl"
sudo install -o root -g root -m 0755 kubectl /usr/local/bin/kubectl

curl -Lo ./kind https://kind.sigs.k8s.io/dl/latest/kind-linux-amd64
sudo install -o root -g root -m 0755 kind /usr/local/bin/kind

kind create cluster --name clinica
kubectl get nodes
```

El nodo debe aparecer en estado `Ready`.

## 4. Entrar al proyecto

Si copiaste este repositorio a la VM, entra a:

```bash
cd ingesta-clinica
```

## 5. Ejecutar la API localmente

```bash
mvn spring-boot:run
```

Deja esa terminal abierta. En otra terminal prueba una lectura valida:

```bash
curl -i -X POST http://localhost:8080/api/v1/mediciones \
  -H "Content-Type: application/json" \
  -H "X-API-Key: clinica-2026-7A-Xk93f" \
  -d '{
    "idPaciente": "PAC-0001",
    "idDispositivo": "MON-VITAL-07",
    "tipoMedicion": "frecuencia_cardiaca",
    "valor": 82,
    "unidad": "lpm",
    "fechaHora": "2026-06-15T09:45:30Z"
  }'
```

Debe responder `200 OK` y un JSON con `"estado":"registrado"`.

Consulta lo recibido:

```bash
curl -i -H "X-API-Key: clinica-2026-7A-Xk93f" http://localhost:8080/api/v1/mediciones
```

Prueba sin API Key:

```bash
curl -i -X POST http://localhost:8080/api/v1/mediciones \
  -H "Content-Type: application/json" \
  -d '{ "idPaciente": "PAC-0001" }'
```

Debe responder `401 No autorizado`.

## 6. Construir la imagen Docker

Deten la app local con `Ctrl+C` y ejecuta:

```bash
docker build -t ingesta-clinica:1.0 .
docker run --rm -p 8080:8080 -e APP_API_KEY=clinica-2026-7A-Xk93f ingesta-clinica:1.0
```

En otra terminal repite el `curl` valido del paso 5. Debe responder `200 OK`.

## 7. Desplegar en Kubernetes

Deten el contenedor con `Ctrl+C`. Luego carga la imagen en kind:

```bash
kind load docker-image ingesta-clinica:1.0 --name clinica
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
kubectl get pods
```

Deben aparecer 3 pods de `ingesta-clinica` en estado `Running`.

## 8. Probar el Service y el balanceo

En una terminal:

```bash
kubectl port-forward service/ingesta-clinica-svc 8080:8080
```

En otra terminal envia varias lecturas:

```bash
for i in {1..10}; do
  curl -s -X POST http://localhost:8080/api/v1/mediciones \
    -H "Content-Type: application/json" \
    -H "X-API-Key: clinica-2026-7A-Xk93f" \
    -d "{\"idPaciente\":\"PAC-0001\",\"idDispositivo\":\"MON-VITAL-07\",\"tipoMedicion\":\"frecuencia_cardiaca\",\"valor\":$((70+i)),\"unidad\":\"lpm\",\"fechaHora\":\"2026-06-15T09:45:30Z\"}"
  echo
done
```

Revisa los logs:

```bash
kubectl logs -l app=ingesta-clinica --prefix --tail=50
```

Para una captura mas clara, tambien puedes abrir logs en vivo:

```bash
kubectl logs -l app=ingesta-clinica --prefix --tail=20 -f
```

## 9. Escalar replicas

```bash
kubectl scale deployment ingesta-clinica --replicas=5
kubectl get pods
kubectl get deployment ingesta-clinica
```

Deben verse 5 pods. El Service incluye automaticamente las nuevas replicas.

## 10. Evidencias que debes entregar

- Captura de la respuesta `200 OK` con API Key valida.
- Captura de la respuesta `401 No autorizado` sin API Key.
- Captura de `docker build` terminado correctamente.
- Captura del contenedor respondiendo con `docker run`.
- Captura de `kubectl get pods` con 3 pods `Running`.
- Captura de logs donde se vea mas de un pod recibiendo lecturas.
- Captura de `kubectl scale` y `kubectl get pods` con 5 pods.
- Enlace del repositorio GitHub con el codigo, Dockerfile y YAML.

## 11. Subir a GitHub

Desde la raiz del repositorio:

```bash
git add ingesta-clinica
git commit -m "Practica 3: ingesta de dispositivo clinico con Docker y Kubernetes"
git branch -M main
git remote add origin https://github.com/USUARIO/ingesta-clinica.git
git push -u origin main
```

Si ya existe un remoto, revisa con:

```bash
git remote -v
```

## 12. Detener el entorno

```bash
kubectl delete -f k8s/service.yaml -f k8s/deployment.yaml -f k8s/secret.yaml
kind delete cluster --name clinica
```

## 13. Conclusion breve sugerida

El balanceo de carga y la orquestacion son importantes en un sistema clinico porque permiten que las lecturas de los dispositivos no dependan de una sola instancia del servicio. Kubernetes mantiene varias replicas disponibles, distribuye las solicitudes y facilita escalar cuando aumenta la cantidad de pacientes o dispositivos conectados. En un entorno real, esto mejora la disponibilidad, reduce el riesgo de interrupciones y ayuda a que la informacion clinica llegue de forma continua y segura a la plataforma.
