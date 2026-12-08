# Terraform implementation placeholder: infra/terraform/modules/database/outputs.tf
output "endpoint" {
  value = try(aws_db_instance.this[0].address, null)
}

output "port" {
  value = try(aws_db_instance.this[0].port, null)
}

output "database_name" {
  value = try(aws_db_instance.this[0].db_name, null)
}

output "username" {
  value     = try(aws_db_instance.this[0].username, null)
  sensitive = true
}

output "arn" {
  value = try(aws_db_instance.this[0].arn, null)
}