# Terraform implementation placeholder: infra/terraform/outputs.tf
output "vpc_id" {
  description = "Application VPC ID."
  value       = module.network.vpc_id
}

output "private_subnet_ids" {
  description = "Private subnet IDs."
  value       = module.network.private_subnet_ids
}

output "database_endpoint" {
  description = "PostgreSQL endpoint."
  value       = module.database.endpoint
}

output "database_port" {
  description = "PostgreSQL port."
  value       = module.database.port
}

output "redis_endpoint" {
  description = "Redis endpoint."
  value       = module.redis.endpoint
}

output "kafka_bootstrap_brokers" {
  description = "Kafka bootstrap broker endpoints."
  value       = module.kafka.bootstrap_brokers
}

output "opensearch_endpoint" {
  description = "OpenSearch endpoint."
  value       = module.opensearch.endpoint
}