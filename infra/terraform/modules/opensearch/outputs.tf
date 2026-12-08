# Terraform implementation placeholder: infra/terraform/modules/opensearch/outputs.tf
output "endpoint" {
  value = try(
    aws_opensearch_domain.this[0].endpoint,
    null
  )
}

output "domain_id" {
  value = try(
    aws_opensearch_domain.this[0].domain_id,
    null
  )
}

output "arn" {
  value = try(
    aws_opensearch_domain.this[0].arn,
    null
  )
}