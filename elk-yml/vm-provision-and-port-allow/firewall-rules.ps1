gcloud compute firewall-rules create elk-allow `
  --direction=INGRESS `
  --priority=1000 `
  --network=default `
  --action=ALLOW `
  --rules="tcp:22,tcp:5601,tcp:9200,tcp:5044" `
  --target-tags=elk-server
