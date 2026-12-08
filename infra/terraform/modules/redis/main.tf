# Terraform implementation placeholder: infra/terraform/modules/redis/main.tf
resource "aws_elasticache_subnet_group" "this" {
  count = var.enabled ? 1 : 0

  name       = "${var.project_name}-${var.environment}-redis"
  subnet_ids = var.subnet_ids
}

resource "aws_elasticache_replication_group" "this" {
  count = var.enabled ? 1 : 0

  replication_group_id = "${var.project_name}-${var.environment}"
  description          = "Redis cache for Real-Time Asset Exchange"

  engine         = "redis"
  node_type      = var.node_type
  port           = 6379
  parameter_group_name = "default.redis7"

  num_cache_clusters = var.environment == "dev" ? 1 : 2

  subnet_group_name  = aws_elasticache_subnet_group.this[0].name
  security_group_ids = var.security_group_ids

  at_rest_encryption_enabled = true
  transit_encryption_enabled = true

  automatic_failover_enabled = var.environment != "dev"
  multi_az_enabled           = var.environment != "dev"

  snapshot_retention_limit = var.environment == "dev" ? 0 : 7

  apply_immediately = var.environment == "dev"

  tags = {
    Name = "${var.project_name}-${var.environment}-redis"
  }
}