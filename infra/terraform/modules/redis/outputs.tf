# Terraform implementation placeholder: infra/terraform/modules/redis/outputs.tf
output "endpoint" {
  value = try(
    aws_elasticache_replication_group.this[0].primary_endpoint_address,
    null
  )
}

output "port" {
  value = try(
    aws_elasticache_replication_group.this[0].port,
    null
  )
}

output "arn" {
  value = try(
    aws_elasticache_replication_group.this[0].arn,
    null
  )
}