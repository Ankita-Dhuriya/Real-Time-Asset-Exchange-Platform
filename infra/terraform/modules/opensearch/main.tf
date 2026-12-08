# Terraform implementation placeholder: infra/terraform/modules/opensearch/main.tf
resource "aws_opensearch_domain" "this" {
  count = var.enabled ? 1 : 0

  domain_name = "${var.project_name}-${var.environment}"

  engine_version = "OpenSearch_2.17"

  cluster_config {
    instance_type  = var.instance_type
    instance_count = var.instance_count

    dedicated_master_enabled = var.environment != "dev"
    dedicated_master_type    = var.environment != "dev" ? "t3.small.search" : null
    dedicated_master_count   = var.environment != "dev" ? 3 : 0

    zone_awareness_enabled = var.environment != "dev"

    dynamic "zone_awareness_config" {
      for_each = var.environment != "dev" ? [1] : []

      content {
        availability_zone_count = 2
      }
    }
  }

  ebs_options {
    ebs_enabled = true
    volume_type = "gp3"
    volume_size = var.environment == "dev" ? 20 : 100
  }

  encrypt_at_rest {
    enabled = true
  }

  node_to_node_encryption {
    enabled = true
  }

  domain_endpoint_options {
    enforce_https       = true
    tls_security_policy = "Policy-Min-TLS-1-2-2019-07"
  }

  vpc_options {
    subnet_ids         = var.environment == "dev" ? [var.subnet_ids[0]] : slice(var.subnet_ids, 0, min(length(var.subnet_ids), 2))
    security_group_ids = var.security_group_ids
  }

  access_policies = jsonencode({
    Version = "2012-10-17"

    Statement = [
      {
        Effect    = "Allow"
        Principal = "*"
        Action    = "es:*"
        Resource  = "*"
      }
    ]
  })

  tags = {
    Name = "${var.project_name}-${var.environment}-opensearch"
  }
}