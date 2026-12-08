# Terraform implementation placeholder: infra/terraform/environments/staging/main.tf
module "asset_exchange" {
  source = "../.."

  aws_region        = var.aws_region
  project_name      = var.project_name
  environment       = "staging"

  vpc_cidr           = var.vpc_cidr
  availability_zones = var.availability_zones

  database_name           = var.database_name
  database_username       = var.database_username
  database_password       = var.database_password
  database_instance_class = var.database_instance_class

  redis_node_type = var.redis_node_type

  kafka_instance_type = var.kafka_instance_type
  kafka_broker_count  = var.kafka_broker_count

  opensearch_instance_type  = var.opensearch_instance_type
  opensearch_instance_count = var.opensearch_instance_count

  enable_database   = true
  enable_redis      = true
  enable_kafka      = true
  enable_opensearch = true
}

variable "aws_region" {
  type = string
}

variable "project_name" {
  type = string
}

variable "vpc_cidr" {
  type = string
}

variable "availability_zones" {
  type = list(string)
}

variable "database_name" {
  type = string
}

variable "database_username" {
  type = string
}

variable "database_password" {
  type      = string
  sensitive = true
}

variable "database_instance_class" {
  type = string
}

variable "redis_node_type" {
  type = string
}

variable "kafka_instance_type" {
  type = string
}

variable "kafka_broker_count" {
  type = number
}

variable "opensearch_instance_type" {
  type = string
}

variable "opensearch_instance_count" {
  type = number
}