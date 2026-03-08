### Start etcd as below on powershell
docker rm -f etcd

docker run --rm -d `
  --name etcd `
  -p 2379:2379 `
  -p 2380:2380 `
  quay.io/coreos/etcd:v3.5.21 `
  /usr/local/bin/etcd `
   --name node1 `
  --data-dir /etcd-data `
  --listen-client-urls http://0.0.0.0:2379 `
  --advertise-client-urls http://127.0.0.1:2379 `
  --listen-peer-urls http://0.0.0.0:2380 `
  --initial-advertise-peer-urls http://127.0.0.1:2380

### Inspect the container startup command and logs
docker ps
docker logs etcd
docker inspect etcd
docker port etcd

### Test from inside the container
docker exec -it etcd /usr/local/bin/etcdctl --endpoints=http://127.0.0.1:2379 endpoint health
docker exec etcd /usr/local/bin/etcdctl --endpoints=http://127.0.0.1:2379 endpoint health
docker exec etcd /usr/local/bin/etcdctl --endpoints=http://127.0.0.1:2379 put foo1 bar1
docker exec etcd /usr/local/bin/etcdctl --endpoints=http://127.0.0.1:2379 get foo1

### /readyz is the documented readiness endpoint
curl -L http://127.0.0.1:2379/metrics
curl -L http://127.0.0.1:2379/livez
curl -L http://127.0.0.1:2379/readyz?verbose

## Some debugging steps
mvn dependency:tree "-Dscope=runtime" "-Dverbose=true" "-Dincludes=io.etcd,io.vertx,io.netty,io.grpc" -s E:\MavenRepo\settings.xml
mvn help:effective-pom -s E:\MavenRepo\settings.xml
### To stop powershell from mangling the paths and by adding MSYS_NO_*
MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL="*" docker exec etcd /usr/local/bin/etcdctl --endpoints=http://127.0.0.1:2379 endpoint health
MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL="*" docker exec etcd /usr/local/bin/etcdctl --endpoints=http://127.0.0.1:2379 put foo/1 bar11
MSYS_NO_PATHCONV=1 MSYS2_ARG_CONV_EXCL="*" docker exec etcd /usr/local/bin/etcdctl --endpoints=http://127.0.0.1:2379 get foo/1

### Reboot etc safely
docker restart etcd1
(wait healthy)

docker restart etcd2
(wait healthy)

docker restart etcd3

### To run etcd in HA mode
docker run -d --name etcd1 \
-p 2379:2379 -p 2380:2380 \
quay.io/coreos/etcd:v3.5.21 \
/usr/local/bin/etcd \
--name etcd1 \
--initial-advertise-peer-urls http://etcd1:2380 \
--listen-peer-urls http://0.0.0.0:2380 \
--listen-client-urls http://0.0.0.0:2379 \
--advertise-client-urls http://etcd1:2379 \
--initial-cluster \
etcd1=http://etcd1:2380,etcd2=http://etcd2:2380,etcd3=http://etcd3:2380 \
--initial-cluster-state new

=> Repeat this for etcd2 and etcd3

### How to check cluster health
etcdctl endpoint status --cluster

etcdctl endpoint health # From any node


### Run docker compose in HA mode like this...
docker compose up -d

### Check health from host
docker exec etcd1 etcdctl --endpoints=http://etcd1:2379,http://etcd2:2379,http://etcd3:2379 endpoint health --cluster
