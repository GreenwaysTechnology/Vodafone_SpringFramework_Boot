#!/bin/sh
# Copies each <name>.yaml in this folder to the Consul key config/<name>/data.
# Run it again after editing a file: docker compose exec consul sh consul-config/load.sh
set -e
until consul kv get -keys / >/dev/null 2>&1; do sleep 1; done

# "application" goes last: the consul health check waits for that key.
for name in employee-service department-service auth-service notification-service api-gateway application; do
  consul kv put "config/$name/data" "@/consul-config/$name.yaml"
done
