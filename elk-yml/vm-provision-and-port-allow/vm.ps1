gcloud compute instances create elk-vm `
  --zone asia-south1-a `
  --machine-type e2-medium `
  --image-family ubuntu-2204-lts `
  --image-project ubuntu-os-cloud `
  --boot-disk-size 50GB `
  --tags elk-server
