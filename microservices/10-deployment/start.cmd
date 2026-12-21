@echo off
rem Step 10: creates the cluster "ems", builds the images, loads them and starts everything.
rem Can be run again at any time. Stop step 9 first: its containers use the same ports.
cd /d "%~dp0"

echo === 1. Cluster
minikube start -p ems --driver=docker --cpus=4 --memory=8g ^
  --ports=127.0.0.1:8090:30090 ^
  --ports=127.0.0.1:8500:30500 ^
  --ports=127.0.0.1:8086:30086 ^
  --ports=127.0.0.1:3000:30300 ^
  --ports=127.0.0.1:9090:30091 ^
  --ports=127.0.0.1:9411:30411 || goto failed
kubectl config use-context ems || goto failed
kubectl config set-context ems --namespace=ems || goto failed

echo === 2. Images
docker compose build || goto failed
docker save -o images.tar ems/api-gateway:1.0 ems/auth-service:1.0 ems/employee-service:1.0 ems/department-service:1.0 ems/notification-service:1.0 || goto failed
minikube -p ems image load images.tar || goto failed
del images.tar

echo === 3. Start
kubectl apply -k . || goto failed
echo.
echo Started. Watch the pods with: kubectl get pods --watch
exit /b 0

:failed
echo.
echo Stopped, see the message above. "port is already allocated" means that another step is still running:
echo run "docker compose down" in its folder, then "minikube delete -p ems", and start again.
exit /b 1
