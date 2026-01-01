ELK Integration (External VM)

ELK VM:
- Elasticsearch : 9200
- Logstash      : 5044
- Kibana        : 5601

Kubernetes:
- Filebeat runs as DaemonSet
- Ships container logs to Logstash

Namespace:
- kube-system
