# Terraform implementation placeholder: infra/terraform/modules/kafka/outputs.tf
output "bootstrap_brokers" {
  value = try(
    aws_msk_cluster.this[0].bootstrap_brokers_sasl_iam,
    null
  )
}

output "bootstrap_brokers_tls" {
  value = try(
    aws_msk_cluster.this[0].bootstrap_brokers_tls,
    null
  )
}

output "cluster_arn" {
  value = try(
    aws_msk_cluster.this[0].arn,
    null
  )
}

output "cluster_name" {
  value = try(
    aws_msk_cluster.this[0].cluster_name,
    null
  )
}