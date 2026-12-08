# Terraform implementation placeholder: infra/terraform/modules/kafka/main.tf
resource "aws_msk_cluster" "this" {
  count = var.enabled ? 1 : 0

  cluster_name           = "${var.project_name}-${var.environment}"
  kafka_version          = "3.7.x"
  number_of_broker_nodes = var.broker_count

  broker_node_group_info {
    instance_type = var.instance_type

    client_subnets = var.subnet_ids

    security_groups = [
      var.security_group_id
    ]

    storage_info {
      ebs_storage_info {
        volume_size = var.environment == "dev" ? 20 : 100
      }
    }
  }

  client_authentication {
    unauthenticated = false

    sasl {
      iam = true
    }
  }

  encryption_info {
    encryption_in_transit {
      client_broker = "TLS"
      in_cluster    = true
    }
  }

  enhanced_monitoring = "PER_BROKER"

  tags = {
    Name = "${var.project_name}-${var.environment}-kafka"
  }
}